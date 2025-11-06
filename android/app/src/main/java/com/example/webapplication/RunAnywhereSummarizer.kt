package com.example.webapplication

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object RunAnywhereSummarizer {

    suspend fun init() = withContext(Dispatchers.IO) {
        // TODO: RunAnywhere SDK init code will come here later
    }

    // ✅ Temporary summarize function using SimpleSummarizer
    suspend fun summarize(text: String): String {
        // TODO: Replace once SDK works
        return SimpleSummarizer.summarize(text)
    }
}
