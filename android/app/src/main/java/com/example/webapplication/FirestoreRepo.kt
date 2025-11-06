package com.example.webapplication

import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

object FirestoreRepo {
    private val db by lazy { FirebaseFirestore.getInstance() }

    suspend fun saveNote(uid: String, transcript: String, summary: String) {
        val data = hashMapOf(
            "transcript" to transcript,
            "summary" to summary,
            "createdAt" to Timestamp.now()
        )
        db.collection("users").document(uid)
            .collection("notes")
            .add(data)
            .await()
    }
}
