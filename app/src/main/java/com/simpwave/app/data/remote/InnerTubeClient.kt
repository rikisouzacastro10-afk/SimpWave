package com.simpwave.app.data.remote

import com.simpwave.app.model.AudioQuality
import com.simpwave.app.model.HomeSection
import com.simpwave.app.model.SearchFilter
import com.simpwave.app.model.SearchResults
import com.simpwave.app.model.Track
import kotlinx.coroutines.Dispatchers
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

data class ResolvedStream(
    val url: String,
    val userAgent: String,
    val headers: Map<String, String> = emptyMap()
)

class LoginRequiredException(message: String) : Exception(message)

/**
 * 100% InnerTube REST client (zero API Key required).
 * - Sends Cookie + SAPISIDHASH (when logged in via WebView) or visitorData (anonymous).
 * - Cascading player resolution: ANDROID_VR (1.56.21) -> IOS (19.29.1) -> ANDROID_MUSIC.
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
     * POSTs to https://music.youtube.com/youtubei/v1/player cascading:
     * 1) IOS (19.29.1)
     * 2) ANDROID_VR (1.56.21)
     * 3) ANDROID_MUSIC (7.16.53)
     * Sends Cookie + SAPISIDHASH if logged in, or visitorData if anonymous.
     */
    suspend fun resolveStreamUrl(videoId: String, quality: AudioQuality): Result<ResolvedStream> =
        withContext(Dispatchers.IO) {
            runCatching {
                val visitor = ensureVisitorData()
                val attempts = listOf(
                    // 1º ANDROID_VR: retorna streamingData.adaptiveFormats com url direta
                    PlayerAttempt(
                        url = "$YTM_BASE_URL/player?prettyPrint=false",
                        clientName = "ANDROID_VR",
                        clientVersion = "1.56.21",
                        userAgent = "com.google.android.apps.youtube.vr.oculus/1.56.21 (Linux; U; Android 12L; eureka-user Build/SQ3A.220605.009.A1) gzip",
                        osName = "Android",
                        osVersion = "12L",
                        clientIdHeader = "28"
                    ),
                    // 2º IOS: fallback com url direta e bitrate alto
                    PlayerAttempt(
                        url = "$YTM_BASE_URL/player?prettyPrint=false",
                        clientName = "IOS",
                        clientVersion = "19.29.1",
                        userAgent = "com.google.ios.youtube/19.29.1 (iPhone16,2; U; CPU iOS 17_5_1 like Mac OS X)",
                        osName = "iPhone",
                        osVersion = "17.5.1.21F90",
                        clientIdHeader = "5"
                    ),
                    PlayerAttempt(
                        url = "$YTM_BASE_URL/player?prettyPrint=false",
                        clientName = "ANDROID_MUSIC",
                        clientVersion = "7.16.53",
                        userAgent = "com.google.android.apps.youtube.music/7.16.53 (Linux; U; Android 14) gzip",
                        osName = "Android",
                        osVersion = "14",
                        clientIdHeader = "21"
                    )
                )

                var sawLoginRequired = false
                var lastError: Throwable? = null

                for (attempt in attempts) {
                    val result = runCatching {
                        val payload = buildJsonObject {
                            putJsonObject("context") {
                                putJsonObject("client") {
                                    put("clientName", attempt.clientName)
                                    put("clientVersion", attempt.clientVersion)
                                    put("hl", "pt")
                                    put("gl", "BR")
                                    put("osName", attempt.osName)
                                    put("osVersion", attempt.osVersion)
                                    visitor?.let { put("visitorData", it) }
                                }
                            }
                            put("videoId", videoId)
                            put("contentCheckOk", true)
                            put("racyCheckOk", true)
                        }
                        val root = postInnerTube(
                            url = attempt.url,
                            body = payload,
                            userAgent = attempt.userAgent,
                            origin = ORIGIN_MUSIC,
                            extraHeaders = mapOf(
                                "X-YouTube-Client-Name" to attempt.clientIdHeader,
                                "X-YouTube-Client-Version" to attempt.clientVersion
                            )
                        )

                        val playability = root["playabilityStatus"] as? JsonObject
                        val status = (playability?.get("status") as? JsonPrimitive)?.content.orEmpty()
                        val reason = (playability?.get("reason") as? JsonPrimitive)?.content.orEmpty()
                        if (status.equals("LOGIN_REQUIRED", ignoreCase = true) ||
                            reason.contains("Sign in", ignoreCase = true) ||
                            reason.contains("confirm you", ignoreCase = true)
                        ) {
                            sawLoginRequired = true
                            throw LoginRequiredException(
                                reason.ifBlank { "O YouTube solicitou login na conta Google para reproduzir esta faixa." }
                            )
                        }

                        val streamUrl = InnerTubeParser.selectBestAudioStream(root, quality)
                            ?: error("Stream indisponível em ${attempt.clientName}")

                        val streamHeaders = authManager.buildAuthHeaders(ORIGIN_MUSIC).toMutableMap()
                        // Repassa o MESMO visitorData usado no /player para o googlevideo.com
                        visitor?.takeIf { it.isNotBlank() }?.let {
                            streamHeaders["X-Goog-Visitor-Id"] = it
                        }
                        ResolvedStream(
                            url = streamUrl,
                            userAgent = attempt.userAgent,
                            headers = streamHeaders
                        )
                    }
                    if (result.isSuccess) {
                        return@runCatching result.getOrThrow()
                    }
                    lastError = result.exceptionOrNull()
                }

                if (sawLoginRequired && !authManager.isLoggedIn()) {
                    throw LoginRequiredException("Conecte sua conta Google para liberar o áudio desta faixa.")
                }
                throw lastError ?: IllegalStateException("Não foi possível obter o áudio no momento.")
            }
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
                origin = ORIGIN_MUSIC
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
        origin: String,
        extraHeaders: Map<String, String> = emptyMap()
    ): JsonObject {
        val requestBody = body.toString().toRequestBody(JSON_MEDIA_TYPE)
        val builder = Request.Builder()
            .url(url)
            .post(requestBody)
            .header("User-Agent", userAgent)
            .header("Content-Type", "application/json")
            .header("Origin", origin)
            .header("Referer", "$origin/")
            .header("X-Goog-Api-Format-Version", "2")
            .header("Accept-Language", "pt-BR,pt;q=0.9,en;q=0.8")

        authManager.buildAuthHeaders(origin).forEach { (k, v) -> builder.header(k, v) }
        extraHeaders.forEach { (k, v) -> builder.header(k, v) }

        httpClient.newCall(builder.build()).execute().use { response ->
            if (!response.isSuccessful) {
                if (response.code == 401 || response.code == 403) {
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
        val url: String,
        val clientName: String,
        val clientVersion: String,
        val userAgent: String,
        val osName: String,
        val osVersion: String,
        val clientIdHeader: String
    )

    private companion object {
        const val YTM_BASE_URL = "https://music.youtube.com/youtubei/v1"
        const val ORIGIN_MUSIC = "https://music.youtube.com"
        const val USER_AGENT_WEB =
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/132.0.0.0 Safari/537.36"
        val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()
    }
}
