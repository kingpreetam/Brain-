package com.example.audio

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

/**
 * Lightweight, zero-bloat audio and haptic feedback engine optimized for budget devices.
 */
class SoundHapticManager(private val context: Context) {

    @Volatile var soundEnabled: Boolean = true
    @Volatile var musicEnabled: Boolean = true
    @Volatile var vibrationEnabled: Boolean = true

    private val toneGenerator: ToneGenerator? by lazy {
        try {
            ToneGenerator(AudioManager.STREAM_MUSIC, 55)
        } catch (_: Exception) {
            null
        }
    }

    private fun playTone(tone: Int, durationMs: Int) {
        if (!soundEnabled) return
        try {
            toneGenerator?.startTone(tone, durationMs)
        } catch (_: Exception) {
        }
    }

    private fun vibrateMs(ms: Long) {
        if (!vibrationEnabled) return
        try {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vm?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            } ?: return

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(ms)
            }
        } catch (_: Exception) {
        }
    }

    fun playTap() {
        playTone(ToneGenerator.TONE_PROP_BEEP, 45)
        vibrateMs(14)
    }

    fun playCorrect() {
        playTone(ToneGenerator.TONE_PROP_ACK, 160)
        vibrateMs(30)
    }

    fun playWrong() {
        playTone(ToneGenerator.TONE_PROP_NACK, 180)
        vibrateMs(65)
    }

    fun playVictory() {
        playTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 240)
        vibrateMs(45)
    }

    fun playHint() {
        playTone(ToneGenerator.TONE_PROP_PROMPT, 110)
        vibrateMs(20)
    }

    fun release() {
        try {
            toneGenerator?.release()
        } catch (_: Exception) {
        }
    }
}
