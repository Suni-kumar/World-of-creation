package com.sepfol.app.ui.flashcards.revision

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import java.util.Locale

class SpeechSynthesisHelper(
    context: Context,
    private val onInitComplete: ((Boolean) -> Unit)? = null
) : TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = TextToSpeech(context.applicationContext, this)
    private var isInitialized = false

    init {
        tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {}
            override fun onDone(utteranceId: String?) {
                activeOnDoneCallback?.invoke()
                activeOnDoneCallback = null
            }
            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                activeOnDoneCallback?.invoke()
                activeOnDoneCallback = null
            }
        })
    }

    private var activeOnDoneCallback: (() -> Unit)? = null

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val result = tts?.setLanguage(Locale.US)
            isInitialized = result != TextToSpeech.LANG_MISSING_DATA && result != TextToSpeech.LANG_NOT_SUPPORTED
            tts?.setSpeechRate(0.95f)
            tts?.setPitch(1.0f)
            onInitComplete?.invoke(isInitialized)
        } else {
            isInitialized = false
            onInitComplete?.invoke(false)
        }
    }

    fun speak(text: String, onDone: (() -> Unit)? = null) {
        if (!isInitialized || text.isBlank()) {
            onDone?.invoke()
            return
        }
        activeOnDoneCallback = onDone
        val utteranceId = "utterance_${System.currentTimeMillis()}"
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
    }

    fun stop() {
        tts?.stop()
        activeOnDoneCallback = null
    }

    fun release() {
        try {
            tts?.stop()
            tts?.shutdown()
        } catch (_: Exception) {}
        tts = null
        isInitialized = false
        activeOnDoneCallback = null
    }
}

@Composable
fun rememberSpeechSynthesizer(): SpeechSynthesisHelper {
    val context = LocalContext.current
    val speechHelper = remember(context) {
        SpeechSynthesisHelper(context)
    }

    DisposableEffect(speechHelper) {
        onDispose {
            speechHelper.release()
        }
    }

    return speechHelper
}
