package com.example.webapplication

object SimpleSummarizer {
    // Very basic: first 3 sentences as bullet points
    fun summarize(text: String): String {
        val sentences = text.split(Regex("(?<=[.!?])\\s+")).filter { it.isNotBlank() }
        return sentences.take(3).joinToString("\n• ", prefix = "• ")
    }
}
