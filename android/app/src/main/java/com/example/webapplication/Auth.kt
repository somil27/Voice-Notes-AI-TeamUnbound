package com.example.webapplication

import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.tasks.await

object Auth {
    // Anonymous sign-in; returns the current user's UID
    suspend fun ensureUser(): String {
        val auth = Firebase.auth
        if (auth.currentUser == null) {
            auth.signInAnonymously().await()
        }
        return auth.currentUser!!.uid
    }
}
