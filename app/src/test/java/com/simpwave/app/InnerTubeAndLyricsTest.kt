package com.simpwave.app

import com.simpwave.app.data.remote.GoogleAuthManager
import com.simpwave.app.data.remote.InnerTubeParser
import com.simpwave.app.data.remote.LyricsClient
import com.simpwave.app.data.remote.StreamAndSearchClient
import com.simpwave.app.model.AppUiTheme
import com.simpwave.app.model.AudioQuality
import com.simpwave.app.model.UiCategory
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class InnerTubeAndLyricsTest {

    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun `parseLrc parses synced timestamps and sorts chronologically`() {
        val rawLrc = """
            [00:12.50] Segunda linha
            [00:05.2] Primeira linha
            [01:02.123] Terceira linha
        """.trimIndent()

        val parsed = LyricsClient.parseLrc(rawLrc)
        assertEquals(3, parsed.size)
        assertEquals(5_200L, parsed[0].timestampMs)
        assertEquals("Primeira linha", parsed[0].text)
        assertEquals(12_500L, parsed[1].timestampMs)
        assertEquals("Segunda linha", parsed[1].text)
        assertEquals(62_123L, parsed[2].timestampMs)
        assertEquals("Terceira linha", parsed[2].text)
    }

    @Test
    fun `parseIso8601DurationSeconds parses YouTube Data API v3 durations`() {
        assertEquals(215L, StreamAndSearchClient.parseIso8601DurationSeconds("PT3M35S"))
        assertEquals(3665L, StreamAndSearchClient.parseIso8601DurationSeconds("PT1H1M5S"))
        assertEquals(42L, StreamAndSearchClient.parseIso8601DurationSeconds("PT42S"))
        assertEquals(0L, StreamAndSearchClient.parseIso8601DurationSeconds("INVALID"))
    }

    @Test
    fun `gallery catalog contains 23 UIs across 3 categories`() {
        assertEquals(3, UiCategory.entries.size)
        assertEquals(23, AppUiTheme.entries.size)
        assertEquals(3, AppUiTheme.entries.count { it.category == UiCategory.MODERNO })
        assertEquals(10, AppUiTheme.entries.count { it.category == UiCategory.RETRO })
        assertEquals(10, AppUiTheme.entries.count { it.category == UiCategory.IPOD })
    }

    @Test
    fun `sapisidhash computation formats SHA-1 header properly`() {
        val header = GoogleAuthManager.computeSapisidHash("test_sapisid_token")
        assertTrue(header.startsWith("SAPISIDHASH "))
        assertTrue(header.contains("_"))
    }

    @Test
    fun `selectBestAudioStream respects AudioQuality cap`() {
        val payload = """
            {
              "streamingData": {
                "adaptiveFormats": [
                  {
                    "mimeType": "video/mp4; codecs=\"avc1\"",
                    "bitrate": 1500000,
                    "url": "https://example.com/video"
                  },
                  {
                    "mimeType": "audio/webm; codecs=\"opus\"",
                    "bitrate": 64000,
                    "url": "https://example.com/audio_64"
                  },
                  {
                    "mimeType": "audio/mp4; codecs=\"mp4a.40.2\"",
                    "bitrate": 132000,
                    "url": "https://example.com/audio_132"
                  },
                  {
                    "mimeType": "audio/webm; codecs=\"opus\"",
                    "bitrate": 256000,
                    "url": "https://example.com/audio_256"
                  }
                ]
              }
            }
        """.trimIndent()

        val root = json.parseToJsonElement(payload) as JsonObject

        assertEquals(
            "https://example.com/audio_64",
            InnerTubeParser.selectBestAudioStream(root, AudioQuality.LOW)
        )
        assertEquals(
            "https://example.com/audio_132",
            InnerTubeParser.selectBestAudioStream(root, AudioQuality.MEDIUM)
        )
        assertEquals(
            "https://example.com/audio_256",
            InnerTubeParser.selectBestAudioStream(root, AudioQuality.HIGH)
        )
    }

    @Test
    fun `parseSearchResults extracts tracks from musicShelfRenderer`() {
        val payload = """
            {
              "contents": {
                "tabbedSearchResultsRenderer": {
                  "tabs": [
                    {
                      "tabRenderer": {
                        "content": {
                          "sectionListRenderer": {
                            "contents": [
                              {
                                "musicShelfRenderer": {
                                  "contents": [
                                    {
                                      "musicResponsiveListItemRenderer": {
                                        "playlistItemData": { "videoId": "abc123xyz" },
                                        "flexColumns": [
                                          {
                                            "musicResponsiveListItemFlexColumnRenderer": {
                                              "text": { "runs": [{ "text": "Midnight City" }] }
                                            }
                                          },
                                          {
                                            "musicResponsiveListItemFlexColumnRenderer": {
                                              "text": {
                                                "runs": [
                                                  { "text": "Música" },
                                                  { "text": " • " },
                                                  { "text": "M83" },
                                                  { "text": " • " },
                                                  { "text": "Hurry Up" },
                                                  { "text": " • " },
                                                  { "text": "4:03" }
                                                ]
                                              }
                                            }
                                          }
                                        ],
                                        "thumbnail": {
                                          "musicThumbnailRenderer": {
                                            "thumbnail": {
                                              "thumbnails": [
                                                { "url": "https://lh3.googleusercontent.com/art=w120-h120", "width": 120 }
                                              ]
                                            }
                                          }
                                        }
                                      }
                                    }
                                  ]
                                }
                              }
                            ]
                          }
                        }
                      }
                    }
                  ]
                }
              }
            }
        """.trimIndent()

        val root = json.parseToJsonElement(payload) as JsonObject
        val results = InnerTubeParser.parseSearchResults(root)

        assertEquals(1, results.tracks.size)
        val track = results.tracks.first()
        assertEquals("abc123xyz", track.id)
        assertEquals("Midnight City", track.title)
        assertEquals("M83", track.artist)
        assertEquals("Hurry Up", track.album)
        assertEquals(243L, track.durationSeconds)
        assertNotNull(track.thumbnailUrl)
        assertTrue(track.thumbnailUrl!!.contains("=w544-h544"))
    }
}
