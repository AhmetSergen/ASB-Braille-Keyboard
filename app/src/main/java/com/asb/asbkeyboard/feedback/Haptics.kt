package com.asb.asbkeyboard.feedback

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

/** Vibration patterns. Each kind of event feels different, so the user can tell them apart without sound. */
class Haptics(context: Context) {
    enum class Kind { TAP, COMMIT, WORD_DELETED, MODE, ERROR }

    private val vibrator: Vibrator? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            context.getSystemService(VibratorManager::class.java)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }

    var enabled = true

    fun play(kind: Kind) {
        val vibrator = vibrator ?: return
        if (!enabled || !vibrator.hasVibrator()) return
        vibrator.vibrate(effectFor(kind))
    }

    private fun effectFor(kind: Kind): VibrationEffect = when (kind) {
        // Same lengths as the original keyboard: 10 ms per touch, 100 ms per character.
        Kind.TAP -> VibrationEffect.createOneShot(10, VibrationEffect.DEFAULT_AMPLITUDE)
        Kind.COMMIT -> VibrationEffect.createOneShot(100, VibrationEffect.DEFAULT_AMPLITUDE)
        // One long buzz, so a whole word gone feels unlike a single character deleted.
        Kind.WORD_DELETED -> VibrationEffect.createOneShot(250, VibrationEffect.DEFAULT_AMPLITUDE)
        Kind.MODE -> VibrationEffect.createWaveform(longArrayOf(0, 40, 60, 40), -1)
        Kind.ERROR -> VibrationEffect.createWaveform(longArrayOf(0, 60, 70, 60, 70, 60), -1)
    }
}
