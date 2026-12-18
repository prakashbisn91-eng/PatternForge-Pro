package com.patternforge.app.utils

import android.media.AudioManager
import android.media.ToneGenerator

object SoundFx {
    fun playCorrect(enabled: Boolean) {
        if (!enabled) return
        try {
            val tg = ToneGenerator(AudioManager.STREAM_MUSIC, 65)
            tg.startTone(ToneGenerator.TONE_PROP_ACK, 120)
        } catch (_: Exception) {
        }
    }

    fun playWrong(enabled: Boolean) {
        if (!enabled) return
        try {
            val tg = ToneGenerator(AudioManager.STREAM_MUSIC, 65)
            tg.startTone(ToneGenerator.TONE_PROP_NACK, 160)
        } catch (_: Exception) {
        }
    }
}
