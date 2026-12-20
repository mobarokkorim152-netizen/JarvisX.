package com.jarvisx.app.voice

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.jarvisx.app.ai.Lang
import java.util.Locale

class VoiceController(
    private val ctx: Context,
    private val male: () -> Boolean,
    private val onText: (String) -> Unit,
    private val onStatus: (String, Boolean) -> Unit
) {
    private var rec: SpeechRecognizer? = null
    private var tts: TextToSpeech? = null
    private var ready = false

    init {
        tts = TextToSpeech(ctx) { code ->
            ready = code == TextToSpeech.SUCCESS
            if (ready) {
                tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(id: String?) {}
                    override fun onDone(id: String?) = onStatus("Tap the mic to talk", false)
                    @Deprecated("Deprecated in Java")
                    override fun onError(id: String?) = onStatus("Voice playback failed", false)
                })
            }
        }
    }

    fun listen(tag: String) {
        if (!SpeechRecognizer.isRecognitionAvailable(ctx)) {
            onStatus("Speech recognition is not available on this phone", false)
            return
        }
        tts?.stop()
        rec?.destroy()
        rec = SpeechRecognizer.createSpeechRecognizer(ctx).also { r ->
            r.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(p: Bundle?) = onStatus("Listening…", true)
                override fun onBeginningOfSpeech() {}
                override fun onRmsChanged(v: Float) {}
                override fun onBufferReceived(b: ByteArray?) {}
                override fun onEndOfSpeech() = onStatus("Thinking…", true)
                override fun onError(e: Int) = onStatus("Didn't catch that (code $e). Tap and try again.", false)
                override fun onResults(b: Bundle?) {
                    val t = b?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
                    if (t.isNullOrBlank()) onStatus("Didn't catch that. Tap and try again.", false) else onText(t)
                }
                override fun onPartialResults(b: Bundle?) {}
                override fun onEvent(type: Int, b: Bundle?) {}
            })
            r.startListening(Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, tag)
            })
        }
    }

    fun speak(text: String) {
        val t = tts ?: return
        if (!ready) { onStatus("Voice engine is not ready yet", false); return }
        val loc = if (Lang.isBengali(text)) Locale("bn", "BD") else Locale.US
        val r = t.setLanguage(loc)
        if (r == TextToSpeech.LANG_MISSING_DATA || r == TextToSpeech.LANG_NOT_SUPPORTED) {
            onStatus("This voice language isn't installed (Phone Settings → Text-to-speech)", false)
            return
        }
        if (male()) {
            val v = t.voices?.firstOrNull {
                it.locale.language == loc.language &&
                    it.name.contains("male", true) && !it.name.contains("female", true)
            }
            if (v != null) t.voice = v
            t.setPitch(0.8f)
        } else {
            t.setPitch(1.0f)
        }
        t.speak(text, TextToSpeech.QUEUE_FLUSH, null, "jx")
        onStatus("Speaking…", true)
    }

    fun release() {
        rec?.destroy()
        tts?.stop()
        tts?.shutdown()
    }
}
