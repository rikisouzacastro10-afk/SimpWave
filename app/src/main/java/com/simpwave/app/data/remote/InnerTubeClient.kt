package com.simpwave.app.data.remote

import com.simpwave.app.model.AudioQuality
import com.simpwave.app.model.HomeSection
import com.simpwave.app.model.SearchFilter
import com.simpwave.app.model.SearchResults
import com.simpwave.app.model.Track
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonObject
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody

/**
 * Um stream de áudio já resolvido.
 *
 * [userAgent] e [headers] são os cabeçalhos exatos do cliente InnerTube que gerou a URL
 * (`ANDROID_VR` ou `IOS`). googlevideo.com valida a assinatura contra esses valores, então
 * qualquer divergência (ou Cookie/Auth da sessão web) resulta em HTTP 403.
 */
data class ResolvedStream(
    val url: String,
    val userAgent: String,
    val headers: Map<String, String> = emptyMap(),
    val clientName: String = "",
    val bitrateKbps: Int = 0,
    val mimeType: String = "",
    val codecLabel: String = ""
)

class LoginRequiredException(message: String) : Exception(message)

/**
 * 100% InnerTube REST client (zero API Key required).
 * - WEB_REMIX (Home/Busca/Biblioteca/Playlists): envia Cookie + SAPISIDHASH da sessão web.
 * - /youtubei/v1/player (streaming): SOMENTE clientes móveis ANDROID_VR/IOS, SEM Cookie e SEM
 *   Authorization — apenas X-Goog-Visitor-Id quando existir. YouTube invalida a URL e devolve
 *   403 se a sessão web for misturada com um cliente móvel.
 * - A resolução retorna uma lista ORDENADA (ANDROID_VR -> IOS) para o PlaybackController
 *   trocar de cliente automaticamente quando a primeira URL falhar.
 */
class InnerTubeClient(
    private val httpClient: OkHttpClient,
    private val json: Json,
    private val authManager: GoogleAuthManager
) {
    @Volatile
    private var memoryVisitorData: String? = null

    suspend fun fetchHomeSections(): Result<List<HomeSection>> = withContext(Dispatchers.IO) {
        runCatching {
            val visitor = ensureVisitorData()
            val payload = buildJsonObject {
                putContextWebRemix(visitor)
                put("browseId", "FEmusic_home")
            }
            val root = postInnerTube(
                url = "$YTM_BASE_URL/browse?prettyPrint=false",
                body = payload,
                userAgent = USER_AGENT_WEB,
                origin = ORIGIN_MUSIC
            )
            extractVisitorDataFromResponse(root)?.let {
                memoryVisitorData = it
                authManager.updateVisitorData(it)
            }
            InnerTubeParser.parseHomeSections(root)
        }
    }

    suspend fun search(query: String, filter: SearchFilter): Result<SearchResults> =
        withContext(Dispatchers.IO) {
            runCatching {
                val visitor = ensureVisitorData()
                val payload = buildJsonObject {
                    putContextWebRemix(visitor)
                    put("query", query)
                    filter.innerTubeParams?.let { put("params", it) }
                }
                val root = postInnerTube(
                    url = "$YTM_BASE_URL/search?prettyPrint=false",
                    body = payload,
                    userAgent = USER_AGENT_WEB,
                    origin = ORIGIN_MUSIC
                )
                InnerTubeParser.parseSearchResults(root)
            }
        }

    suspend fun fetchUpNext(videoId: String): Result<List<Track>> = withContext(Dispatchers.IO) {
        runCatching {
            val visitor = ensureVisitorData()
            val payload = buildJsonObject {
                putContextWebRemix(visitor)
                put("videoId", videoId)
                put("playlistId", "RDAMVM$videoId")
                put("isAudioOnly", true)
            }
            val root = postInnerTube(
                url = "$YTM_BASE_URL/next?prettyPrint=false",
                body = payload,
                userAgent = USER_AGENT_WEB,
                origin = ORIGIN_MUSIC
            )
            InnerTubeParser.parseUpNextTracks(root)
        }
    }

    /**
     * Generates a native InnerTube Mix/Radio playlist from a free-text prompt without requiring
     * any Gemini API Key.
     */
    suspend fun generateNativeRadioPlaylist(prompt: String): Result<GeneratedAiPlaylist> =
        withContext(Dispatchers.IO) {
            runCatching {
                val searchRes = search(prompt, SearchFilter.SONGS).getOrNull()
                val seedTracks = searchRes?.tracks.orEmpty()
                val firstTrack = seedTracks.firstOrNull()
                val upNext = if (firstTrack != null) {
                    fetchUpNext(firstTrack.id).getOrDefault(emptyList())
                } else {
                    emptyList()
                }
                val combined = (seedTracks.take(4) + upNext).distinctBy { it.id }.take(12)
                val finalTracks = if (combined.isNotEmpty()) combined else DemoCatalog.search(prompt)

                GeneratedAiPlaylist(
                    name = "Mix: ${prompt.take(32)}",
                    description = "Rádio automática gerada nativamente via InnerTube para \"$prompt\"",
                    tracks = finalTracks
                )
            }
        }

    /**
     * Resolve uma lista ORDENADA de streams tocáveis em /youtubei/v1/player.
     *
     * Regras rígidas:
     * - NUNCA envia Cookie/Authorization da conta Google (só X-Goog-Visitor-Id).
     * - Exige `url` direta no format (itens apenas com `signatureCipher`/`cipher` são descartados).
     * - 1º ANDROID_VR 1.60.19 (Oculus Quest 3) e 2º IOS 20.10.4 (iPhone16,2).
     *
     * O primeiro item é o preferido para tocar; os demais são fallback automático em caso
     * de HTTP 403 / falha de fonte no ExoPlayer.
     */
    @Suppress("UNUSED_PARAMETER")
    suspend fun resolveStreamCandidates(
        videoId: String,
        quality: AudioQuality
    ): Result<List<ResolvedStream>> = withContext(Dispatchers.IO) {
        runCatching {
            val visitor = ensureVisitorData()
            val candidates = mutableListOf<ResolvedStream>()
            val errors = mutableListOf<String>()
            var sawLoginRequired = false

            // Os dois clientes são consultados em paralelo (ordem preservada no resultado):
            // reduz o tempo de "Resolvendo stream..." sem esperar soma dos timeouts.
            val attemptsResult = coroutineScope {
                PLAYER_ATTEMPTS.map { attempt ->
                    async(Dispatchers.IO) {
                        attempt to runCatching { fetchPlayerStream(attempt, videoId, visitor) }
                    }
                }.awaitAll()
            }

            for ((attempt, result) in attemptsResult) {
                result
                    .onSuccess { candidates += it }
                    .onFailure { err ->
                        if (err is LoginRequiredException) sawLoginRequired = true
                        errors += "${attempt.clientName}: ${err.message ?: err.javaClass.simpleName}"
                    }
            }

            if (candidates.isEmpty()) {
                if (sawLoginRequired && !authManager.isLoggedIn()) {
                    throw LoginRequiredException(
                        errors.firstOrNull()
                            ?: "O YouTube solicitou login na conta Google para reproduzir esta faixa."
                    )
                }
                error(
                    errors.joinToString(" | ").ifBlank {
                        "Nenhum stream com URL direta disponível (HTTP 403/LOGIN_REQUIRED)."
                    }
                )
            }
            candidates.distinctBy { it.url }
        }
    }

    /** Compatibilidade: retorna apenas o primeiro cliente (ANDROID_VR). */
    suspend fun resolveStreamUrl(videoId: String, quality: AudioQuality): Result<ResolvedStream> =
        resolveStreamCandidates(videoId, quality).mapCatching { candidates ->
            candidates.firstOrNull() ?: error("Nenhum stream de áudio com URL direta disponível.")
        }

    /**
     * Uma tentativa isolada no /player. Sem Cookie, sem Authorization.
     * Header UA + X-YouTube-Client-* precisam bater exatamente com o `context.client`.
     */
    private fun fetchPlayerStream(
        attempt: PlayerAttempt,
        videoId: String,
        visitor: String?
    ): ResolvedStream {
        val payload = buildJsonObject {
            putJsonObject("context") {
                putJsonObject("client") {
                    put("clientName", attempt.clientName)
                    put("clientVersion", attempt.clientVersion)
                    put("hl", "pt")
                    put("gl", "BR")
                    attempt.deviceMake?.let { put("deviceMake", it) }
                    attempt.deviceModel?.let { put("deviceModel", it) }
                    put("osName", attempt.osName)
                    put("osVersion", attempt.osVersion)
                    visitor?.takeIf { it.isNotBlank() }?.let { put("visitorData", it) }
                }
            }
            put("videoId", videoId)
            put("contentCheckOk", true)
            put("racyCheckOk", true)
        }

        val mobileHeaders = linkedMapOf(
            "X-YouTube-Client-Name" to attempt.clientNameHeader,
            "X-YouTube-Client-Version" to attempt.clientVersion
        )
        visitor?.takeIf { it.isNotBlank() }?.let {
            mobileHeaders["X-Goog-Visitor-Id"] = it
        }

        val root = postInnerTube(
            url = "$YT_PLAYER_BASE_URL/player?prettyPrint=false",
            body = payload,
            userAgent = attempt.userAgent,
            origin = null,
            extraHeaders = mobileHeaders,
            includeAuth = false
        )

        val playability = root["playabilityStatus"] as? JsonObject
        val status = (playability?.get("status") as? JsonPrimitive)?.content.orEmpty()
        val reason = (playability?.get("reason") as? JsonPrimitive)?.content.orEmpty()

        if (status.equals("LOGIN_REQUIRED", ignoreCase = true) ||
            reason.contains("Sign in", ignoreCase = true) ||
            reason.contains("confirm you", ignoreCase = true)
        ) {
            throw LoginRequiredException(
                reason.ifBlank { "O YouTube solicitou login na conta Google (${attempt.clientName})." }
            )
        }
        if (status.isNotBlank() && !status.equals("OK", ignoreCase = true)) {
            error(
                "Status $status em ${attempt.clientName}: " +
                    reason.ifBlank { "sem motivo informado" }
            )
        }

        val audio = InnerTubeParser.selectBestAudioCandidate(root)
            ?: error("Nenhum áudio mp4/webm com url direta em ${attempt.clientName}")

        val streamHeaders = linkedMapOf<String, String>()
        visitor?.takeIf { it.isNotBlank() }?.let {
            streamHeaders["X-Goog-Visitor-Id"] = it
        }

        return ResolvedStream(
            url = audio.url,
            userAgent = attempt.userAgent,
            headers = streamHeaders,
            clientName = attempt.clientName,
            bitrateKbps = (audio.bitrate / 1000L).toInt(),
            mimeType = audio.mimeType,
            codecLabel = audio.codecLabel
        )
    }

    private fun ensureVisitorData(): String? {
        authManager.getVisitorData().takeIf { it.isNotBlank() }?.let { return it }
        memoryVisitorData?.let { return it }
        return runCatching {
            val payload = buildJsonObject { putContextWebRemix(null) }
            val root = postInnerTube(
                url = "$YTM_BASE_URL/visitor_id?prettyPrint=false",
                body = payload,
                userAgent = USER_AGENT_WEB,
                origin = ORIGIN_MUSIC,
                includeAuth = false
            )
            extractVisitorDataFromResponse(root)?.also {
                memoryVisitorData = it
                authManager.updateVisitorData(it)
            }
        }.getOrNull()
    }

    private fun extractVisitorDataFromResponse(root: JsonObject): String? {
        val ctx = root["responseContext"] as? JsonObject ?: return null
        return (ctx["visitorData"] as? JsonPrimitive)?.takeIf { it.isString }?.content
    }

    private fun postInnerTube(
        url: String,
        body: JsonObject,
        userAgent: String,
        origin: String?,
        extraHeaders: Map<String, String> = emptyMap(),
        includeAuth: Boolean = true
    ): JsonObject {
        val requestBody = body.toString().toRequestBody(JSON_MEDIA_TYPE)
        val builder = Request.Builder()
            .url(url)
            .post(requestBody)
            .header("User-Agent", userAgent)
            .header("Content-Type", "application/json")
            .header("X-Goog-Api-Format-Version", "2")
            .header("Accept-Language", "pt-BR,pt;q=0.9,en;q=0.8")

        // Endpoints WEB_REMIX (browse/search/next) levam Origin/Referer + sessão.
        // O /player móvel NÃO leva Origin/Referer: headers mínimos como um app nativo.
        if (origin != null) {
            builder.header("Origin", origin)
            builder.header("Referer", "$origin/")
        }

        // somente WEB_REMIX carrega a sessão; clientes móveis do /player NÃO.
        if (includeAuth) {
            authManager.buildAuthHeaders(origin ?: ORIGIN_MUSIC)
                .forEach { (k, v) -> builder.header(k, v) }
        }
        extraHeaders.forEach { (k, v) -> builder.header(k, v) }

        httpClient.newCall(builder.build()).execute().use { response ->
            if (!response.isSuccessful) {
                if (includeAuth && (response.code == 401 || response.code == 403)) {
                    throw LoginRequiredException("Acesso negado pelo YouTube (${response.code}).")
                }
                error("InnerTube HTTP ${response.code}: ${response.message}")
            }
            val raw = response.body?.string().orEmpty()
            return json.parseToJsonElement(raw).jsonObject
        }
    }

    private fun kotlinx.serialization.json.JsonObjectBuilder.putContextWebRemix(visitorData: String?) {
        putJsonObject("context") {
            putJsonObject("client") {
                put("clientName", "WEB_REMIX")
                put("clientVersion", "1.20250115.01.00")
                put("hl", "pt")
                put("gl", "BR")
                visitorData?.let { put("visitorData", it) }
            }
        }
    }

    private data class PlayerAttempt(
        val clientName: String,
        val clientVersion: String,
        val deviceMake: String?,
        val deviceModel: String?,
        val osName: String,
        val osVersion: String,
        val userAgent: String,
        val clientNameHeader: String
    )

    private companion object {
        const val YTM_BASE_URL = "https://music.youtube.com/youtubei/v1"
        const val YT_PLAYER_BASE_URL = "https://www.youtube.com/youtubei/v1"
        const val ORIGIN_MUSIC = "https://music.youtube.com"
        const val USER_AGENT_WEB =
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/132.0.0.0 Safari/537.36"
        val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()

        /**
         * Ordem fixa exigida para o /player. Valores de cliente/UA precisam ser idênticos
         * entre o `context.client` e os headers X-YouTube-Client-*.
         */
        val PLAYER_ATTEMPTS = listOf(
            PlayerAttempt(
                clientName = "ANDROID_VR",
                clientVersion = "1.60.19",
                deviceMake = "Oculus",
                deviceModel = "Quest 3",
                osName = "Android",
                osVersion = "12L",
                userAgent = "com.google.android.apps.youtube.vr.oculus/1.60.19 (Linux; U; Android 12L; eureka-user Build/SQ3A.220605.009.A1) gzip",
                clientNameHeader = "28"
            ),
            PlayerAttempt(
                clientName = "IOS",
                clientVersion = "20.10.4",
                deviceMake = "Apple",
                deviceModel = "iPhone16,2",
                osName = "iPhone",
                osVersion = "18.3.1.22D72",
                userAgent = "com.google.ios.youtube/20.10.4 (iPhone16,2; U; CPU iOS 18_3_1 like Mac OS X)",
                clientNameHeader = "5"
            )
        )
    }
}
