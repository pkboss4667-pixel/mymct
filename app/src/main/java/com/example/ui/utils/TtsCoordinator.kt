package com.example.ui.utils

import android.content.Context
import android.speech.tts.TextToSpeech
import android.util.Log
import java.util.Locale

class TtsCoordinator(private val context: Context, private val onReady: () -> Unit) {
    private var tts: TextToSpeech? = null
    var isInitialized = false
        private set

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                isInitialized = true
                Log.d("MymchT", "Native Text-To-Speech initialized successfully.")
                
                // Attempt setting language
                val hiResult = tts?.setLanguage(Locale("hi", "IN"))
                if (hiResult == TextToSpeech.LANG_MISSING_DATA || hiResult == TextToSpeech.LANG_NOT_SUPPORTED) {
                    Log.w("MymchT", "Hindi voice data missing, defaulting to English.")
                    tts?.setLanguage(Locale.US)
                }
                
                onReady()
            } else {
                Log.e("MymchT", "Native Text-To-Speech initialization failed with status: $status")
            }
        }
    }

    fun speak(text: String, voiceStyle: String) {
        if (!isInitialized) {
            Log.w("MymchT", "TTS not ready yet")
            return
        }

        // Apply preset dynamic curves depending on the user's selected mood voice
        when (voiceStyle.lowercase()) {
            "romantic" -> {
                tts?.setPitch(0.82f)
                tts?.setSpeechRate(0.78f) // Slow, deep, warm
            }
            "funny" -> {
                tts?.setPitch(1.55f)
                tts?.setSpeechRate(1.30f) // Squeaky, fast-paced
            }
            "motivational" -> {
                tts?.setPitch(1.10f)
                tts?.setSpeechRate(1.12f) // Confident, energetic, swift
            }
            "emotional" -> {
                tts?.setPitch(0.88f)
                tts?.setSpeechRate(0.70f) // Slower pacing, gentle cadence
            }
            else -> { // Professional or default
                tts?.setPitch(1.00f)
                tts?.setSpeechRate(0.98f) // Refined, balanced speed
            }
        }

        // Detect Devanagari script for local language alignment
        val containsDevanagari = text.any { it.code in 0x0900..0x097F }
        if (containsDevanagari) {
            tts?.setLanguage(Locale("hi", "IN"))
        } else {
            tts?.setLanguage(Locale.US)
        }

        val params = android.os.Bundle()
        params.putString(TextToSpeech.Engine.KEY_PARAM_UTTERANCE_ID, "mymcht_speak_id")
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, params, "mymcht_speak_id")
    }

    fun stop() {
        if (isInitialized) {
            tts?.stop()
        }
    }

    fun shutdown() {
        if (isInitialized) {
            try {
                tts?.stop()
                tts?.shutdown()
            } catch (e: Exception) {
                Log.e("MymchT", "Error shutting down TextToSpeech", e)
            }
        }
    }
}
