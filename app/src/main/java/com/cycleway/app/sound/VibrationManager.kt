package com.cycleway.app.sound

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

class VibrationManager(context: Context) {

    enum class HapticEvent {
        TURN_UPCOMING,
        TURN_NOW,
        BACK_ON_TRACK,
        PROXIMITY_NEAR,
        ARRIVED
    }

    private var vibrationEnabled = true
    private val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager)
            .defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
    }

    private val patterns = mapOf(
        HapticEvent.TURN_UPCOMING to VibrationEffect.createWaveform(
            longArrayOf(0, 80),
            intArrayOf(0, 160),
            -1
        ),
        HapticEvent.TURN_NOW to VibrationEffect.createWaveform(
            longArrayOf(0, 100, 60, 100),
            intArrayOf(0, 220, 0, 220),
            -1
        ),
        HapticEvent.BACK_ON_TRACK to VibrationEffect.createWaveform(
            longArrayOf(0, 60, 40, 60, 40, 60),
            intArrayOf(0, 140, 0, 160, 0, 180),
            -1
        ),
        HapticEvent.PROXIMITY_NEAR to VibrationEffect.createWaveform(
            longArrayOf(0, 150),
            intArrayOf(0, 130),
            -1
        ),
        HapticEvent.ARRIVED to VibrationEffect.createWaveform(
            longArrayOf(0, 200, 100, 200, 100, 400),
            intArrayOf(0, 200, 0, 200, 0, 255),
            -1
        )
    )

    fun vibrate(event: HapticEvent) {
        if (!vibrationEnabled) return
        val effect = patterns[event] ?: return
        vibrator.vibrate(effect)
    }

    fun setVibrationEnabled(enabled: Boolean) {
        vibrationEnabled = enabled
    }
}
