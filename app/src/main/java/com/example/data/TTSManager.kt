package com.example.data

import android.content.Context
import android.speech.tts.TextToSpeech
import android.util.Log
import java.util.Locale

class TTSManager(context: Context) : TextToSpeech.OnInitListener {
    private var tts: TextToSpeech? = null
    private var isInitialized = false

    init {
        tts = TextToSpeech(context.applicationContext, this)
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val result = tts?.setLanguage(Locale.US)
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                Log.e("TTSManager", "Language is not supported or missing data")
            } else {
                isInitialized = true
                Log.d("TTSManager", "TTS successfully initialized")
            }
        } else {
            Log.e("TTSManager", "Initialization failed")
        }
    }

    fun speak(text: String, pitch: Float = 1.0f, speed: Float = 1.0f) {
        if (!isInitialized) {
            Log.w("TTSManager", "TTS not initialized yet")
            return
        }
        tts?.apply {
            setPitch(pitch)
            setSpeechRate(speed)
            speak(text, TextToSpeech.QUEUE_FLUSH, null, "HinoyaTTS")
        }
    }

    fun stop() {
        tts?.stop()
    }

    fun shutdown() {
        tts?.shutdown()
        tts = null
    }
}
