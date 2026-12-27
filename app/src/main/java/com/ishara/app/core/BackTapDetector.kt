package com.ishara.app.core

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Handler
import android.os.Looper
import com.ishara.app.data.RuntimeState
import com.ishara.app.data.SensitivityLevel
import kotlin.math.abs
import kotlin.math.sqrt

/**
 * Feature 1: Back Tap detector.
 * Detects double tap and triple tap on the back of the phone via accelerometer
 * impulse analysis (using TYPE_LINEAR_ACCELERATION when available, otherwise
 * high-pass filtered TYPE_ACCELEROMETER).
 *
 * Ignores taps when:
 * - Phone is in pocket (proximity sensor covered)
 * - Phone is lying flat face up on a table
 */
class BackTapDetector(
    context: Context,
    private val isBlockedByPocket: () -> Boolean,
    private val onDoubleTap: (peakG: Float) -> Unit,
    private val onTripleTap: (peakG: Float) -> Unit
) : SensorEventListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val linearAccelSensor: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_LINEAR_ACCELERATION)
    private val accelSensor: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    private val handler = Handler(Looper.getMainLooper())

    @Volatile
    private var sensitivity: SensitivityLevel = SensitivityLevel.MEDIUM
    private var isRunning = false

    // High-pass filter state (used when falling back to raw accelerometer)
    private val gravity = FloatArray(3)
    private var gravityInitialized = false

    // Current orientation state from raw accelerometer
    private var isFlatFaceUp = false
    private var lastFlatUpdate = 0L

    // Tap state machine
    private var tapCount = 0
    private var lastTapTimeMs = 0L
    private var lastTriggerTimeMs = 0L
    private var maxPeakInSequence = 0f

    private val finalizeRunnable = Runnable {
        val count = tapCount
        val peak = maxPeakInSequence
        resetSequence()
        if (count == 2) {
            lastTriggerTimeMs = System.currentTimeMillis()
            onDoubleTap(peak)
        } else if (count >= 3) {
            lastTriggerTimeMs = System.currentTimeMillis()
            onTripleTap(peak)
        }
    }

    fun setSensitivity(level: SensitivityLevel) {
        sensitivity = level
    }

    fun start() {
        if (isRunning) return
        isRunning = true
        gravityInitialized = false
        resetSequence()
        // Always listen to raw accelerometer for flat-on-table check (and fallback tap detection)
        accelSensor?.let {
            val rate = if (linearAccelSensor == null) SensorManager.SENSOR_DELAY_FASTEST else SensorManager.SENSOR_DELAY_GAME
            sensorManager.registerListener(this, it, rate)
        }
        linearAccelSensor?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_FASTEST)
        }
    }

    fun stop() {
        if (!isRunning) return
        isRunning = false
        handler.removeCallbacks(finalizeRunnable)
        sensorManager.unregisterListener(this)
        resetSequence()
        RuntimeState.setFlatFaceUp(false)
    }

    private fun resetSequence() {
        tapCount = 0
        maxPeakInSequence = 0f
    }

    override fun onSensorChanged(event: SensorEvent?) {
        event ?: return
        val now = System.currentTimeMillis()

        if (event.sensor.type == Sensor.TYPE_ACCELEROMETER) {
            val ax = event.values[0]
            val ay = event.values[1]
            val az = event.values[2]

            // Flat face-up detection (~9.81 m/s^2 on +Z, minimal lateral tilt)
            val lateral = sqrt(ax * ax + ay * ay)
            val currentlyFlat = az > 8.6f && lateral < 2.2f
            if (currentlyFlat != isFlatFaceUp || now - lastFlatUpdate > 400L) {
                isFlatFaceUp = currentlyFlat
                lastFlatUpdate = now
                RuntimeState.setFlatFaceUp(currentlyFlat)
            }

            // Use raw accelerometer for tap impulse ONLY if linear accel sensor is absent
            if (linearAccelSensor == null) {
                if (!gravityInitialized) {
                    gravity[0] = ax
                    gravity[1] = ay
                    gravity[2] = az
                    gravityInitialized = true
                    return
                }
                val alpha = 0.8f
                gravity[0] = alpha * gravity[0] + (1 - alpha) * ax
                gravity[1] = alpha * gravity[1] + (1 - alpha) * ay
                gravity[2] = alpha * gravity[2] + (1 - alpha) * az
                val lx = ax - gravity[0]
                val ly = ay - gravity[1]
                val lz = az - gravity[2]
                processLinearImpulse(lx, ly, lz, now)
            }
        } else if (event.sensor.type == Sensor.TYPE_LINEAR_ACCELERATION) {
            processLinearImpulse(event.values[0], event.values[1], event.values[2], now)
        }
    }

    private fun processLinearImpulse(lx: Float, ly: Float, lz: Float, now: Long) {
        if (now - lastTriggerTimeMs < COOLDOWN_MS) return

        // Ignore taps when in pocket or lying flat face up on a table
        if (isBlockedByPocket() || isFlatFaceUp) {
            if (tapCount > 0) {
                handler.removeCallbacks(finalizeRunnable)
                resetSequence()
            }
            return
        }

        val threshold = when (sensitivity) {
            SensitivityLevel.LOW -> 9.8f
            SensitivityLevel.MEDIUM -> 6.4f
            SensitivityLevel.HIGH -> 3.9f
        }

        val zImpulse = abs(lz)
        val totalMag = sqrt(lx * lx + ly * ly + lz * lz)

        // A back tap produces a crisp spike predominantly along the phone's Z-axis
        val zDominant = zImpulse >= threshold && zImpulse >= totalMag * 0.55f
        if (!zDominant) return

        // Refractory period prevents one physical tap's ring/bounce from counting twice
        if (now - lastTapTimeMs < REFRACTORY_MS) return

        val delta = now - lastTapTimeMs
        lastTapTimeMs = now

        if (tapCount == 0 || delta > MAX_TAP_GAP_MS) {
            tapCount = 1
            maxPeakInSequence = zImpulse / SensorManager.GRAVITY_EARTH
            handler.removeCallbacks(finalizeRunnable)
            handler.postDelayed(finalizeRunnable, SEQUENCE_TIMEOUT_MS)
        } else {
            tapCount++
            val g = zImpulse / SensorManager.GRAVITY_EARTH
            if (g > maxPeakInSequence) maxPeakInSequence = g
            handler.removeCallbacks(finalizeRunnable)
            if (tapCount >= 3) {
                // Triple tap confirmed — fire right away
                handler.post(finalizeRunnable)
            } else {
                // Wait briefly after 2nd tap to allow a 3rd tap
                handler.postDelayed(finalizeRunnable, TRIPLE_WAIT_MS)
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    companion object {
        private const val REFRACTORY_MS = 115L
        private const val MAX_TAP_GAP_MS = 520L
        private const val SEQUENCE_TIMEOUT_MS = 560L
        private const val TRIPLE_WAIT_MS = 380L
        private const val COOLDOWN_MS = 650L
    }
}
