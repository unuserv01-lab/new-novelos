package com.example.domain

object SecretRedactor {
    fun redact(message: String?, vararg secrets: String): String {
        if (message.isNullOrBlank()) return "Unknown error."
        var sanitized: String = message
        for (secret in secrets) {
            val trimmed = secret.trim()
            if (trimmed.length >= 4) {
                sanitized = sanitized.replace(trimmed, "[REDACTED_KEY]")
            }
        }
        // Also redact common key patterns like AIza... or sk-or-...
        sanitized = sanitized.replace(Regex("AIza[0-9A-Za-z_-]{12,}"), "[REDACTED_GEMINI_KEY]")
        sanitized = sanitized.replace(Regex("sk-or-[0-9A-Za-z_-]{8,}"), "[REDACTED_OPENROUTER_KEY]")
        return sanitized
    }

    fun maskForDisplay(secret: String): String {
        val t = secret.trim()
        if (t.isEmpty()) return "Not configured"
        if (t.length <= 8) return "••••••••"
        return "${t.take(4)}••••${t.takeLast(4)}"
    }
}
