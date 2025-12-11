package com.example.upispeaker

import android.content.Context
import android.speech.tts.TextToSpeech
import android.util.Log
import java.util.Locale
import java.util.concurrent.atomic.AtomicBoolean

object TtsSingleton {

    private var tts: TextToSpeech? = null
    private val ready = AtomicBoolean(false)

    private fun ensureInit(context: Context) {
        if (tts == null) {
            tts = TextToSpeech(context.applicationContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    tts?.language = Locale("en", "IN")
                    ready.set(true)
                    Log.d("TtsSingleton", "TTS initialized")
                } else {
                    Log.e("TtsSingleton", "TTS init failed: $status")
                }
            }
        }
    }

    fun speak(context: Context, text: String) {
        ensureInit(context)
        tts?.speak(
            text,
            TextToSpeech.QUEUE_ADD,
            null,
            "UPI_${System.currentTimeMillis()}"
        )
    }
}
