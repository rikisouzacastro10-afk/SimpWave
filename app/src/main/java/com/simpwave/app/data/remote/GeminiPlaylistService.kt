package com.simpwave.app.data.remote

import com.simpwave.app.data.local.SettingsStore
import com.simpwave.app.model.SearchFilter
import com.simpwave.app.model.Track
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json

@Serializable
data class AiPlaylistDraft(
    val name: String,
    val description: String = "",
    val tracks: List<AiTrackSuggestion> = emptyList()
)

@Serializable
data class AiTrackSuggestion(
    val title: String,
    val artist: String
)

data class GeneratedAiPlaylist(
    val name: String,
    val description: String,
    val tracks: List<Track>
)

/**
 * Generates playlists using Gemini 2.5 Flash when a Gemini API Key is present,
 * or automatically falls back to native InnerTube Mixes/Radios when no key is configured.
 */
class GeminiPlaylistService(
    private val geminiApi: GeminiApi,
    private val innerTubeClient: InnerTubeClient,
    private val streamAndSearchClient: StreamAndSearchClient,
    private val settingsStore: SettingsStore,
    private val json: Json
) {

    suspend fun generatePlaylist(prompt: String): Result<GeneratedAiPlaylist> = withContext(Dispatchers.IO) {
        val apiKey = settingsStore.settings.value.geminiApiKey
        if (apiKey.isBlank()) {
            return@withContext innerTubeClient.generateNativeRadioPlaylist(prompt)
        }

        val geminiResult = runCatching {
            val instruction = """
                Crie uma playlist musical personalizada para o pedido do usuário: "$prompt".
                Retorne EXCLUSIVAMENTE um objeto JSON válido com este formato exato:
                {
                  "name": "Nome criativo e curto da playlist",
                  "description": "Descrição breve do clima/estilo em português",
                  "tracks": [
                    { "title": "Nome da música", "artist": "Artista principal" }
                  ]
                }
                Inclua entre 8 e 10 músicas reais e bem alinhadas ao pedido.
            """.trimIndent()

            val response = geminiApi.generateContent(
                model = "gemini-2.5-flash",
                apiKey = apiKey,
                body = GeminiRequest(
                    contents = listOf(GeminiContent(parts = listOf(GeminiPart(instruction)))),
                    generationConfig = GeminiGenerationConfig(
                        responseMimeType = "application/json",
                        temperature = 0.75f
                    )
                )
            )

            val rawJson = response.candidates.firstOrNull()
                ?.content?.parts?.firstOrNull()?.text
                ?.trim()
                ?.removePrefix("```json")
                ?.removePrefix("```")
                ?.removeSuffix("```")
                ?.trim()
                ?: error("Resposta vazia do Gemini 2.5 Flash.")

            val draft = json.decodeFromString<AiPlaylistDraft>(rawJson)
            require(draft.tracks.isNotEmpty()) { "O Gemini não retornou faixas na playlist." }

            val resolvedTracks = coroutineScope {
                draft.tracks.map { suggestion ->
                    async {
                        val query = "${suggestion.title} ${suggestion.artist}"
                        val match = streamAndSearchClient.search(query, SearchFilter.SONGS)
                            .tracks.firstOrNull()
                        match ?: Track(
                            id = "ai_${query.hashCode()}",
                            title = suggestion.title,
                            artist = suggestion.artist
                        )
                    }
                }.awaitAll()
            }

            GeneratedAiPlaylist(
                name = draft.name.ifBlank { "SimpAI Mix" },
                description = draft.description,
                tracks = resolvedTracks.distinctBy { it.id }
            )
        }

        if (geminiResult.isSuccess) geminiResult else innerTubeClient.generateNativeRadioPlaylist(prompt)
    }
}
