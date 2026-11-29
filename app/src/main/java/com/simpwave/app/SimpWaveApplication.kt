package com.simpwave.app

import android.app.Application
import coil.ImageLoader
import coil.disk.DiskCache
import coil.memory.MemoryCache
import com.simpwave.app.data.local.SettingsStore
import com.simpwave.app.data.local.SimpWaveDatabase
import com.simpwave.app.data.remote.GeminiApi
import com.simpwave.app.data.remote.GeminiPlaylistService
import com.simpwave.app.data.remote.GoogleAuthManager
import com.simpwave.app.data.remote.InnerTubeClient
import com.simpwave.app.data.remote.InvidiousApi
import com.simpwave.app.data.remote.LrcLibApi
import com.simpwave.app.data.remote.LyricsClient
import com.simpwave.app.data.remote.PaletteExtractor
import com.simpwave.app.data.remote.PipedApi
import com.simpwave.app.data.remote.StreamAndSearchClient
import com.simpwave.app.data.remote.YouTubeDataApi
import com.simpwave.app.data.repository.MusicRepository
import com.simpwave.app.data.repository.OfflineDownloadManager
import com.simpwave.app.player.AudioEffectsManager
import com.simpwave.app.player.PlaybackController
import com.simpwave.app.ui.theme.ThemeEngine
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.io.File
import java.util.concurrent.TimeUnit

/**
 * Manual, reflection-free dependency container for SimpWave.
 */
class AppContainer(application: Application) {

    val json: Json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
    }

    val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    val imageLoader: ImageLoader = ImageLoader.Builder(application)
        .okHttpClient(okHttpClient)
        .memoryCache {
            MemoryCache.Builder(application)
                .maxSizePercent(0.20)
                .build()
        }
        .diskCache {
            DiskCache.Builder()
                .directory(File(application.cacheDir, "image_cache"))
                .maxSizeBytes(64L * 1024L * 1024L)
                .build()
        }
        .crossfade(true)
        .build()

    private val converterFactory = json.asConverterFactory("application/json".toMediaType())

    private fun buildRetrofit(baseUrl: String): Retrofit = Retrofit.Builder()
        .baseUrl(baseUrl)
        .client(okHttpClient)
        .addConverterFactory(converterFactory)
        .build()

    val database: SimpWaveDatabase = SimpWaveDatabase.create(application)
    val settingsStore: SettingsStore = SettingsStore(application)
    val googleAuthManager: GoogleAuthManager = GoogleAuthManager(settingsStore)

    private val youTubeApi: YouTubeDataApi =
        buildRetrofit("https://www.googleapis.com/youtube/v3/").create(YouTubeDataApi::class.java)
    private val pipedApi: PipedApi =
        buildRetrofit("https://pipedapi.kavin.rocks/").create(PipedApi::class.java)
    private val invidiousApi: InvidiousApi =
        buildRetrofit("https://inv.nadeko.net/").create(InvidiousApi::class.java)
    private val lrcLibApi: LrcLibApi =
        buildRetrofit("https://lrclib.net/").create(LrcLibApi::class.java)
    private val geminiApi: GeminiApi =
        buildRetrofit("https://generativelanguage.googleapis.com/").create(GeminiApi::class.java)

    val innerTubeClient: InnerTubeClient = InnerTubeClient(
        httpClient = okHttpClient,
        json = json,
        authManager = googleAuthManager
    )

    val streamAndSearchClient: StreamAndSearchClient = StreamAndSearchClient(
        youTubeApi = youTubeApi,
        pipedApi = pipedApi,
        invidiousApi = invidiousApi,
        innerTubeClient = innerTubeClient,
        settingsStore = settingsStore
    )

    val lyricsClient: LyricsClient = LyricsClient(lrcLibApi)

    val geminiPlaylistService: GeminiPlaylistService = GeminiPlaylistService(
        geminiApi = geminiApi,
        innerTubeClient = innerTubeClient,
        streamAndSearchClient = streamAndSearchClient,
        settingsStore = settingsStore,
        json = json
    )

    val downloadManager: OfflineDownloadManager = OfflineDownloadManager(
        context = application,
        okHttpClient = okHttpClient,
        dao = database.libraryDao()
    )

    val musicRepository: MusicRepository = MusicRepository(
        dao = database.libraryDao(),
        innerTube = innerTubeClient,
        streamAndSearch = streamAndSearchClient,
        lyricsClient = lyricsClient,
        geminiPlaylistService = geminiPlaylistService,
        downloadManager = downloadManager,
        settingsStore = settingsStore
    )

    val audioEffectsManager: AudioEffectsManager = AudioEffectsManager(settingsStore)

    val playbackController: PlaybackController = PlaybackController(
        context = application,
        repository = musicRepository,
        audioEffectsManager = audioEffectsManager
    )

    val paletteExtractor: PaletteExtractor = PaletteExtractor(
        context = application,
        imageLoader = imageLoader
    )

    val themeEngine: ThemeEngine = ThemeEngine(
        playbackController = playbackController,
        repository = musicRepository,
        settingsStore = settingsStore,
        paletteExtractor = paletteExtractor,
        audioEffectsManager = audioEffectsManager
    )
}

class SimpWaveApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
