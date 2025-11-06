package com.example.webapplication

import android.app.Application
import kotlinx.coroutines.*

class MyApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // lightweight init so it never crashes app start
        CoroutineScope(Dispatchers.IO).launch {
            RunAnywhereSummarizer.init() // हमारी temp init खाली है, safe है
        }
    }
}
