package com.ishara.app.core

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

object HapticHelper {

    @Suppress("DEPRECATION")
    private fun vibrator(context: Context): Vibrator? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vm?.defaultVibrator
        } else {
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }

    fun tick(context: Context, durationMs: Long = 35L, amplitude: Int = 140) {
        val v = vibrator(context) ?: return
        if (!v.hasVibrator()) return
        runCatching {
            v.vibrate(VibrationEffect.createOneShot(durationMs, amplitude.coerceIn(1, 255)))
        }
    }

    fun doublePulse(context: Context) {
        val v = vibrator(context) ?: return
        if (!v.hasVibrator()) return
        runCatching {
            val timings = longArrayOf(0, 60, 70, 90)
            val amps = intArrayOf(0, 180, 0, 230)
            v.vibrate(VibrationEffect.createWaveform(timings, amps, -1))
        }
    }

    fun triplePulse(context: Context) {
        val v = vibrator(context) ?: return
        if (!v.hasVibrator()) return
        runCatching {
            val timings = longArrayOf(0, 50, 55, 50, 55, 110)
            val amps = intArrayOf(0, 170, 0, 200, 0, 255)
            v.vibrate(VibrationEffect.createWaveform(timings, amps, -1))
        }
    }

    fun chargeAlertPattern(context: Context) {
        val v = vibrator(context) ?: return
        if (!v.hasVibrator()) return
        runCatching {
            val timings = longArrayOf(0, 220, 120, 220, 120, 350)
            val amps = intArrayOf(0, 255, 0, 255, 0, 255)
            v.vibrate(VibrationEffect.createWaveform(timings, amps, -1))
        }
    }
}
