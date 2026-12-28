package com.foss.aihub.ui.webview

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WebViewSecurityTest {
    @Test
    fun blocksExactDomainsAndTheirSubdomains() {
        val blocked = setOf("example.com")
        assertTrue(WebViewSecurity.isBlockedHost("example.com", blocked))
        assertTrue(WebViewSecurity.isBlockedHost("ads.example.com", blocked))
        assertTrue(WebViewSecurity.isBlockedHost("deep.ads.example.com", blocked))
    }

    @Test
    fun normalizesCaseAndTrailingDots() {
        assertTrue(WebViewSecurity.isBlockedHost("ADS.Example.COM.", setOf("example.com")))
    }

    @Test
    fun doesNotBlockLookalikeOrParentDomains() {
        val blocked = setOf("example.com")
        assertFalse(WebViewSecurity.isBlockedHost("notexample.com", blocked))
        assertFalse(WebViewSecurity.isBlockedHost("example.com.attacker.test", blocked))
        assertFalse(WebViewSecurity.isBlockedHost("other.test", blocked))
    }
}
