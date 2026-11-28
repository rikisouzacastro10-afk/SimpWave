package com.simpwave.app.data.remote

import com.simpwave.app.data.local.SettingsStore
import java.security.MessageDigest

/**
 * SimpMusic-style Google/YouTube Music session helper:
 * - Stores cookies captured from WebView CookieManager (SAPISID, HSID, SSID, APISID, SID)
 *   and visitorData in DataStore.
 * - Generates SAPISIDHASH (SHA-1 of "<timestamp> <SAPISID> <origin>") for InnerTube requests.
 */
class GoogleAuthManager(
    private val settingsStore: SettingsStore
) {

    fun isLoggedIn(): Boolean = settingsStore.settings.value.isGoogleLoggedIn

    fun getCookie(): String = settingsStore.settings.value.googleCookie

    fun getVisitorData(): String = settingsStore.settings.value.googleVisitorData

    fun buildAuthHeaders(origin: String = "https://music.youtube.com"): Map<String, String> {
        val current = settingsStore.settings.value
        val headers = mutableMapOf<String, String>()

        if (current.googleCookie.isNotBlank()) {
            headers["Cookie"] = current.googleCookie
            headers["X-Goog-AuthUser"] = "0"
            extractSapisid(current.googleCookie)?.let { sapisid ->
                headers["Authorization"] = computeSapisidHash(sapisid, origin)
            }
        }
        if (current.googleVisitorData.isNotBlank()) {
            headers["X-Goog-Visitor-Id"] = current.googleVisitorData
        }
        return headers
    }

    fun saveWebSession(rawCookie: String, visitorData: String): Result<String> {
        val cleaned = rawCookie.trim().replace("\n", "; ").replace("\r", "")
        if (cleaned.isBlank()) {
            return Result.failure(IllegalArgumentException("Cookies da sessão Google vazios."))
        }
        val hasSapisid = extractSapisid(cleaned) != null
        val label = if (hasSapisid) {
            "YouTube Music (SAPISID ativo)"
        } else {
            "YouTube Music (Sessão salva)"
        }
        settingsStore.saveGoogleWebSession(cleaned, visitorData, label)
        return Result.success(label)
    }

    fun updateVisitorData(visitorData: String) {
        settingsStore.saveVisitorData(visitorData)
    }

    fun logout() {
        settingsStore.clearGoogleSession()
    }

    companion object {
        private val SESSION_COOKIE_KEYS = setOf(
            "SAPISID", "__Secure-3PAPISID", "__Secure-1PAPISID",
            "HSID", "SSID", "APISID", "SID", "__Secure-3PSID", "__Secure-1PSID",
            "LOGIN_INFO", "VISITOR_INFO1_LIVE", "PREF"
        )

        fun hasRequiredAuthCookies(rawCookie: String): Boolean {
            return extractSapisid(rawCookie) != null
        }

        fun mergeCookies(vararg cookieStrings: String?): String {
            val map = linkedMapOf<String, String>()
            cookieStrings.filterNotNull().forEach { raw ->
                raw.split(";").forEach { part ->
                    val idx = part.indexOf('=')
                    if (idx > 0) {
                        val name = part.substring(0, idx).trim()
                        val value = part.substring(idx + 1).trim()
                        if (name in SESSION_COOKIE_KEYS || name.isNotBlank()) {
                            map[name] = value
                        }
                    }
                }
            }
            return map.entries.joinToString("; ") { "${it.key}=${it.value}" }
        }

        fun extractSapisid(cookie: String): String? {
            return cookie.split(";")
                .map { it.trim() }
                .firstNotNullOfOrNull { part ->
                    when {
                        part.startsWith("SAPISID=") -> part.substringAfter("SAPISID=")
                        part.startsWith("__Secure-3PAPISID=") -> part.substringAfter("__Secure-3PAPISID=")
                        part.startsWith("__Secure-1PAPISID=") -> part.substringAfter("__Secure-1PAPISID=")
                        else -> null
                    }
                }
                ?.takeIf { it.isNotBlank() }
        }

        fun computeSapisidHash(sapisid: String, origin: String = "https://music.youtube.com"): String {
            val timestamp = System.currentTimeMillis() / 1000L
            val input = "$timestamp $sapisid $origin"
            val digest = MessageDigest.getInstance("SHA-1").digest(input.toByteArray(Charsets.UTF_8))
            val hex = digest.joinToString("") { "%02x".format(it) }
            return "SAPISIDHASH ${timestamp}_$hex"
        }
    }
}
