package com.example.webapplication

import android.content.Intent
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.webapplication.databinding.ActivityMainBinding
import kotlinx.coroutines.launch   // ✅ needed for inner launch
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var speechRecognizer: SpeechRecognizer? = null

    // permission launcher
    private val requestAudioPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) startListening()
        else Toast.makeText(this, "Mic permission required.", Toast.LENGTH_SHORT).show()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 🎙️ Record button
        binding.btnRecord.setOnClickListener {
            if (checkSelfPermission(android.Manifest.permission.RECORD_AUDIO)
                == android.content.pm.PackageManager.PERMISSION_GRANTED
            ) {
                startListening()
            } else {
                requestAudioPermission.launch(android.Manifest.permission.RECORD_AUDIO)
            }
        }

        // ⏹ Stop button
        binding.btnStop.setOnClickListener {
            stopListening()
        }

        // 🪄 Summarize button — summarize + save to Firestore
        binding.btnSummarize.setOnClickListener {
            val text = binding.tvTranscript.text.toString().trim()
            if (text.isEmpty()) {
                Toast.makeText(this, "No transcript yet.", Toast.LENGTH_SHORT).show()
            } else {
                lifecycleScope.launchWhenStarted {
                    binding.tvSummary.text = "⏳ Summarizing..."
                    try {
                        val summary = RunAnywhereSummarizer.summarize(text)
                        binding.tvSummary.text = summary

                        // ✅ SAVE TO FIRESTORE (after summary)
                        lifecycleScope.launch {
                            try {
                                val uid = Auth.ensureUser()
                                FirestoreRepo.saveNote(uid, text, summary)
                                Toast.makeText(
                                    this@MainActivity,
                                    "✅ Synced to Web Dashboard",
                                    Toast.LENGTH_SHORT
                                ).show()
                            } catch (e: Exception) {
                                Toast.makeText(
                                    this@MainActivity,
                                    "Firestore save failed: ${e.message}",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }

                    } catch (e: Exception) {
                        binding.tvSummary.text = "⚠️ ${e.message}"
                    }
                }
            }
        }
    }

    // 🔊 Start listening
    private fun startListening() {
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            Toast.makeText(this, "Speech recognition not available.", Toast.LENGTH_SHORT).show()
            return
        }
        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this).apply {
            setRecognitionListener(
                SimpleListener(
                    onResult = { txt -> binding.tvTranscript.text = txt },
                    onErrorText = { err ->
                        Toast.makeText(this@MainActivity, err, Toast.LENGTH_SHORT).show()
                    }
                )
            )
        }

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
            )
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
        }
        speechRecognizer?.startListening(intent)
        Toast.makeText(this, "Listening…", Toast.LENGTH_SHORT).show()
    }

    // ⏹ Stop listening
    private fun stopListening() {
        speechRecognizer?.stopListening()
        speechRecognizer?.destroy()
        speechRecognizer = null
        Toast.makeText(this, "Stopped.", Toast.LENGTH_SHORT).show()
    }

    override fun onDestroy() {
        super.onDestroy()
        speechRecognizer?.destroy()
    }
}
