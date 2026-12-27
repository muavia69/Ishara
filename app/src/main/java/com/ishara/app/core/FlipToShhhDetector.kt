package com.ishara.app.core

import android.app.NotificationManager
import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.media.AudioManager
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import com.ishara.app.data.FlipMode
import com.ishara.app.data.RuntimeState
import kotlin.math.sqrt

/**
 * Feature 3: Flip to Shhh.
 * When phone is placed face down on a surface for 2 seconds, switches ringer
 * to Silent or Vibrate (user choice) with a gentle vibration.
 * When picked up face up, restores the previous ringer mode.
 */
class FlipToShhhDetector(
    private val context: Context
) : SensorEventListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val accelSensor: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    private val proximitySensor: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_PROXIMITY)
    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    private val handler = Handler(Looper.getMainLooper())

    @Volatile
    private var flipMode: FlipMode = FlipMode.VIBRATE
    private var isRunning = false
    private var isProximityNear = false
    private var isFaceDownNow = false
    private var hasActivated = false
    private var previousRingerMode: Int? = null
    private var lastZ = 9.8f

    private val activateRunnable = Runnable {
        if (!isRunning || hasActivated) return@Runnable
        if (!isFaceDownNow) return@Runnable
        val proximityOk = proximitySensor == null || isProximityNear
        if (!proximityOk) return@Runnable

        activateShhh()
    }

    fun setFlipMode(mode: FlipMode) {
        flipMode = mode
    }

    fun start() {
        if (isRunning) return
        isRunning = true
        accelSensor?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL)
        }
        proximitySensor?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL)
        }
    }

    fun stop() {
        if (!isRunning) return
        isRunning = false
        handler.removeCallbacks(activateRunnable)
        sensorManager.unregisterListener(this)
        if (hasActivated) {
            restorePreviousMode()
        }
        isFaceDownNow = false
        isProximityNear = false
        RuntimeState.setFlipSilenced(false)
    }

    override fun onSensorChanged(event: SensorEvent?) {
        event ?: return
        when (event.sensor.type) {
            Sensor.TYPE_PROXIMITY -> {
                val maxRange = proximitySensor?.maximumRange ?: 5f
                val threshold = kotlin.math.min(maxRange, 5f)
                isProximityNear = event.values[0] < threshold
                evaluate()
            }
            Sensor.TYPE_ACCELEROMETER -> {
                val ax = event.values[0]
                val ay = event.values[1]
                val az = event.values[2]
                lastZ = az
                val lateral = sqrt(ax * ax + ay * ay)
                isFaceDownNow = az < -7.5f && lateral < 4.5f
                evaluate()
            }
        }
    }

    private fun evaluate() {
        val proximityOk = proximitySensor == null || isProximityNear
        if (!hasActivated) {
            if (isFaceDownNow && proximityOk) {
                if (!hasPendingActivation) {
                    hasPendingActivation = true
                    handler.postDelayed(activateRunnable, HOLD_DURATION_MS)
                }
            } else {
                cancelPendingActivation()
            }
        } else {
            // Restore when picked up face up
            val pickedUpFaceUp = lastZ > 3.2f && !isFaceDownNow
            val liftedClear = !isFaceDownNow && (proximitySensor == null || !isProximityNear) && lastZ > 1.2f
            if (pickedUpFaceUp || liftedClear) {
                restorePreviousMode()
            }
        }
    }

    private var hasPendingActivation = false

    private fun cancelPendingActivation() {
        if (hasPendingActivation) {
            hasPendingActivation = false
            handler.removeCallbacks(activateRunnable)
        }
    }

    private fun activateShhh() {
        hasPendingActivation = false
        val current = audioManager.ringerMode
        val target = when (flipMode) {
            FlipMode.SILENT -> {
                if (notificationManager.isNotificationPolicyAccessGranted) {
                    AudioManager.RINGER_MODE_SILENT
                } else {
                    handler.post {
                        Toast.makeText(
                            context,
                            "خاموش موڈ کے لیے DND اجازت دیں (وائبریٹ استعمال ہو رہا ہے) / Grant DND for Silent",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                    AudioManager.RINGER_MODE_VIBRATE
                }
            }
            FlipMode.VIBRATE -> AudioManager.RINGER_MODE_VIBRATE
        }

        if (current != target) {
            previousRingerMode = current
            runCatching {
                audioManager.ringerMode = target
                hasActivated = true
                RuntimeState.setFlipSilenced(true)
                HapticHelper.tick(context, durationMs = 60L, amplitude = 170)
            }
        }
    }

    private fun restorePreviousMode() {
        val prev = previousRingerMode
        hasActivated = false
        previousRingerMode = null
        RuntimeState.setFlipSilenced(false)
        if (prev != null) {
            runCatching {
                if (prev == AudioManager.RINGER_MODE_SILENT &&
                    !notificationManager.isNotificationPolicyAccessGranted
                ) {
                    return@runCatching
                }
                audioManager.ringerMode = prev
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    companion object {
        private const val HOLD_DURATION_MS = 2000L
    }
}
