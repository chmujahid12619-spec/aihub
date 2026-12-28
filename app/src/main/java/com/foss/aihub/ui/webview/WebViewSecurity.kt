package com.foss.aihub.ui.webview

import android.content.Context
import android.util.Log
import androidx.core.net.toUri
import java.util.Locale
import com.foss.aihub.utils.SettingsManager

object WebViewSecurity {
    private lateinit var settings: SettingsManager
    private lateinit var domains: Set<String>

    fun init(context: Context, domains: HashSet<String>) {
        if (!::settings.isInitialized) {
            settings = SettingsManager(context.applicationContext)
            this.domains = domains.asSequence().map(::normalizeDomain).filter(String::isNotEmpty).toSet()
        }
    }

    fun allowConnectivityForService(url: String): Boolean {
        if (!settings.settingsFlow.value.blockAdsAndTrackers) return true
        if (url.isBlank()) return false

        if (arrayOf("blob:", "about:blank", "data:", "file:", "content:").any(
                url::startsWith
            )
        ) {
            return true
        }

        val uri = url.toUri()
        val scheme = uri.scheme ?: ""
        val host = uri.host ?: ""

        if (host.isEmpty()) return false

        if (scheme != "https") return false

        if (isBlockedHost(host, domains)) {
            return false
        }

        return true
    }

    private fun normalizeDomain(value: String): String =
        value.trim().trimStart('.').trimEnd('.').lowercase(Locale.ROOT)

    internal fun isBlockedHost(host: String, blockedDomains: Set<String>): Boolean {
        var candidate = normalizeDomain(host)
        while (candidate.isNotEmpty()) {
            if (candidate in blockedDomains) return true
            val separator = candidate.indexOf('.')
            if (separator < 0) return false
            candidate = candidate.substring(separator + 1)
        }
        return false
    }
}