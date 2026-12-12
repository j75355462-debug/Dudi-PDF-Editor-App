package com.example.nativecore

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import java.util.Locale

class PdfToSpeechEngine(
    context: Context,
    private val onInitCompleted: (Boolean) -> Unit,
    private val onSpeechCompleted: () -> Unit = {}
) {

    private var tts: TextToSpeech? = null
    private var isInitialized = false

    init {
        tts = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.setLanguage(Locale.US)
                tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {}
                    override fun onDone(utteranceId: String?) {
                        onSpeechCompleted()
                    }
                    override fun onError(utteranceId: String?) {
                        onSpeechCompleted()
                    }
                })
                isInitialized = true
                onInitCompleted(true)
            } else {
                onInitCompleted(false)
            }
        }
    }

    fun speak(text: String, langCode: String = "en", speechRate: Float = 1.0f) {
        if (isInitialized && text.isNotBlank()) {
            val locale = when (langCode.lowercase()) {
                "hi" -> Locale("hi", "IN")
                "ru" -> Locale("ru", "RU")
                "es" -> Locale("es", "ES")
                "fr" -> Locale.FRANCE
                else -> Locale.US
            }
            tts?.setLanguage(locale)
            tts?.setSpeechRate(speechRate)
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "DUDI_TTS_UTILITY")
        }
    }

    fun stop() {
        tts?.stop()
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
    }
}
