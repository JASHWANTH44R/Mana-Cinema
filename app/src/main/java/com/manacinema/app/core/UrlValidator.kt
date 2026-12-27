package com.manacinema.app.core

import java.net.InetAddress
import java.net.URI
import java.util.Locale

object UrlValidator {
    private val SENSITIVE_QUERY_KEYS = setOf(
        "key", "api_key", "apikey", "token", "access_token", "auth", "secret", "password", "sig"
    )

    fun isSafeHttpsUrl(rawUrl: String): Boolean {
        if (rawUrl.isBlank()) return false
        return try {
            val uri = URI(rawUrl.trim())
            val scheme = uri.scheme?.lowercase(Locale.US) ?: return false
            if (scheme != "https") return false
            val host = uri.host?.lowercase(Locale.US) ?: return false
            if (host.isBlank()) return false
            if (isBlockedHost(host)) return false
            true
        } catch (_: Exception) {
            false
        }
    }

    fun isSafeExternalUrl(rawUrl: String): Boolean {
        return isSafeHttpsUrl(rawUrl)
    }

    fun isBlockedHost(rawHost: String): Boolean {
        val host = rawHost.lowercase(Locale.US).trim('[', ']')
        if (host == "localhost" || host.endsWith(".localhost") || host.endsWith(".local")) return true
        if (host == "metadata.google.internal" || host == "metadata") return true
        if (host.matches(Regex("^\\d+\\.\\d+\\.\\d+\\.\\d+$"))) {
            return isPrivateIpv4(host)
        }
        if (host == "::1" || host.startsWith("fc") || host.startsWith("fd") || host.startsWith("fe80")) {
            return true
        }
        return false
    }

    fun resolvesToPrivateAddress(rawUrl: String): Boolean {
        return try {
            val uri = URI(rawUrl.trim())
            val host = uri.host ?: return true
            if (isBlockedHost(host)) return true
            val addresses = InetAddress.getAllByName(host)
            addresses.any { addr ->
                addr.isLoopbackAddress ||
                    addr.isSiteLocalAddress ||
                    addr.isLinkLocalAddress ||
                    addr.isAnyLocalAddress ||
                    addr.isMulticastAddress
            }
        } catch (_: Exception) {
            false
        }
    }

    private fun isPrivateIpv4(ip: String): Boolean {
        val parts = ip.split('.').mapNotNull { it.toIntOrNull() }
        if (parts.size != 4) return true
        val (a, b) = parts
        return a == 0 ||
            a == 10 ||
            a == 127 ||
            (a == 100 && b in 64..127) ||
            (a == 169 && b == 254) ||
            (a == 172 && b in 16..31) ||
            (a == 192 && b == 168) ||
            a >= 224
    }

    fun sanitizeForLog(rawUrl: String): String {
        return try {
            val uri = URI(rawUrl)
            val query = uri.rawQuery
            if (query.isNullOrBlank()) {
                return "${uri.scheme ?: "https"}://${uri.host.orEmpty()}${uri.path.orEmpty()}"
            }
            val redacted = query.split('&').joinToString("&") { pair ->
                val idx = pair.indexOf('=')
                if (idx <= 0) pair
                else {
                    val key = pair.substring(0, idx)
                    if (key.lowercase(Locale.US) in SENSITIVE_QUERY_KEYS) "$key=[REDACTED]"
                    else pair
                }
            }
            "${uri.scheme ?: "https"}://${uri.host.orEmpty()}${uri.path.orEmpty()}?$redacted"
        } catch (_: Exception) {
            "[INVALID_URL]"
        }
    }

    fun ensureTrailingSlash(baseUrl: String): String {
        val trimmed = baseUrl.trim()
        return if (trimmed.endsWith('/')) trimmed else "$trimmed/"
    }

    fun sanitizeDocumentId(raw: String, fallbackPrefix: String = "item"): String {
        val cleaned = raw.lowercase(Locale.US)
            .replace(Regex("[^a-z0-9_\\-]+"), "_")
            .trim('_', '-')
            .take(96)
        return if (cleaned.isNotEmpty()) cleaned else "${fallbackPrefix}_${System.currentTimeMillis()}"
    }
}
