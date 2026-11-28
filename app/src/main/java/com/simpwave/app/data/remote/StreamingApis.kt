package com.simpwave.app.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.http.Url

// --- YouTube Data API v3 ---
interface YouTubeDataApi {
    @GET("search")
    suspend fun searchVideos(
        @Query("part") part: String = "snippet",
        @Query("type") type: String = "video",
        @Query("videoCategoryId") videoCategoryId: String = "10",
        @Query("maxResults") maxResults: Int = 20,
        @Query("q") query: String,
        @Query("key") apiKey: String
    ): YouTubeSearchResponse

    @GET("videos")
    suspend fun getVideoDetails(
        @Query("part") part: String = "contentDetails,snippet",
        @Query("id") ids: String,
        @Query("key") apiKey: String
    ): YouTubeVideosResponse
}

@Serializable
data class YouTubeSearchResponse(
    val items: List<YouTubeSearchItem> = emptyList()
)

@Serializable
data class YouTubeSearchItem(
    val id: YouTubeId = YouTubeId(),
    val snippet: YouTubeSnippet = YouTubeSnippet()
)

@Serializable
data class YouTubeId(
    val videoId: String? = null
)

@Serializable
data class YouTubeVideosResponse(
    val items: List<YouTubeVideoItem> = emptyList()
)

@Serializable
data class YouTubeVideoItem(
    val id: String = "",
    val snippet: YouTubeSnippet = YouTubeSnippet(),
    val contentDetails: YouTubeContentDetails = YouTubeContentDetails()
)

@Serializable
data class YouTubeSnippet(
    val title: String = "",
    val channelTitle: String = "",
    val thumbnails: YouTubeThumbnails = YouTubeThumbnails()
)

@Serializable
data class YouTubeThumbnails(
    val high: YouTubeThumbnail? = null,
    val medium: YouTubeThumbnail? = null,
    val default: YouTubeThumbnail? = null
)

@Serializable
data class YouTubeThumbnail(
    val url: String = ""
)

@Serializable
data class YouTubeContentDetails(
    val duration: String = ""
)

// --- Piped API (Dynamic Base URL via @Url) ---
interface PipedApi {
    @GET
    suspend fun getStreams(@Url url: String): PipedStreamsResponse

    @GET
    suspend fun search(@Url url: String): PipedSearchResponse
}

@Serializable
data class PipedStreamsResponse(
    val title: String = "",
    val uploader: String = "",
    val duration: Long = 0L,
    val thumbnailUrl: String? = null,
    val audioStreams: List<PipedAudioStream> = emptyList()
)

@Serializable
data class PipedAudioStream(
    val url: String = "",
    val mimeType: String = "",
    val bitrate: Int = 0,
    val codec: String? = null,
    val format: String? = null
)

@Serializable
data class PipedSearchResponse(
    val items: List<PipedSearchItem> = emptyList()
)

@Serializable
data class PipedSearchItem(
    val url: String = "",
    val type: String = "",
    val title: String = "",
    val uploaderName: String = "",
    val thumbnail: String? = null,
    val duration: Long = 0L
)

// --- Invidious API (Dynamic Base URL via @Url) ---
interface InvidiousApi {
    @GET
    suspend fun getVideo(@Url url: String): InvidiousVideoResponse

    @GET
    suspend fun search(@Url url: String): List<InvidiousSearchItem>
}

@Serializable
data class InvidiousVideoResponse(
    val title: String = "",
    val author: String = "",
    val lengthSeconds: Long = 0L,
    val adaptiveFormats: List<InvidiousAdaptiveFormat> = emptyList()
)

@Serializable
data class InvidiousAdaptiveFormat(
    val url: String = "",
    val type: String = "",
    val bitrate: String = "0"
)

@Serializable
data class InvidiousSearchItem(
    val type: String = "",
    val videoId: String? = null,
    val title: String = "",
    val author: String = "",
    val lengthSeconds: Long = 0L,
    val videoThumbnails: List<InvidiousThumbnail> = emptyList()
)

@Serializable
data class InvidiousThumbnail(
    val url: String = "",
    val width: Int = 0
)

// --- LRCLIB API ---
interface LrcLibApi {
    @GET("api/get")
    suspend fun getLyrics(
        @Query("track_name") trackName: String,
        @Query("artist_name") artistName: String,
        @Query("duration") durationSeconds: Long? = null
    ): LrcLibEntry

    @GET("api/search")
    suspend fun searchLyrics(
        @Query("q") query: String
    ): List<LrcLibEntry>
}

@Serializable
data class LrcLibEntry(
    @SerialName("trackName") val trackName: String = "",
    @SerialName("artistName") val artistName: String = "",
    @SerialName("plainLyrics") val plainLyrics: String? = null,
    @SerialName("syncedLyrics") val syncedLyrics: String? = null
)

// --- Gemini 2.5 Flash API ---
interface GeminiApi {
    @retrofit2.http.POST("v1beta/models/{model}:generateContent")
    suspend fun generateContent(
        @Path("model") model: String = "gemini-2.5-flash",
        @Query("key") apiKey: String,
        @Body body: GeminiRequest
    ): GeminiResponse
}

@Serializable
data class GeminiRequest(
    val contents: List<GeminiContent>,
    val generationConfig: GeminiGenerationConfig
)

@Serializable
data class GeminiContent(
    val role: String = "user",
    val parts: List<GeminiPart>
)

@Serializable
data class GeminiPart(
    val text: String
)

@Serializable
data class GeminiGenerationConfig(
    val responseMimeType: String = "application/json",
    val temperature: Float = 0.7f
)

@Serializable
data class GeminiResponse(
    val candidates: List<GeminiCandidate> = emptyList()
)

@Serializable
data class GeminiCandidate(
    val content: GeminiContent? = null
)
