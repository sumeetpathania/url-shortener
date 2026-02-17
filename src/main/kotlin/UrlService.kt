package com.example

import java.util.UUID

object UrlService {

    fun generateUniqueShortCode(repository: UrlRepository): String {
        repeat(5) {
            val code = UUID.randomUUID().toString().substring(0, 8)
            if (!repository.codeExists(code)) {
                return code
            }
        }
        throw IllegalStateException("Failed to generate unique short code")
    }

    fun sanitizeUrl(url: String): String {
        val trimmed = url.trim()
        return if (!trimmed.startsWith("http://") && !trimmed.startsWith("https://")) {
            "https://$trimmed"
        } else {
            trimmed
        }
    }

    fun validateUrl(url: String): String? {
        val trimmed = url.trim()
        if (trimmed.isBlank()) return "URL cannot be empty"
        if (trimmed.length > 2048) return "URL too long"
        return null
    }
}