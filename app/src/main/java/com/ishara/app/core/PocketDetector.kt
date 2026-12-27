package com.ishara.app.core

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import com.ishara.app.data.RuntimeState
import kotlin.math.min

/**
 * Feature 6: Pocket Detection.
 * Treats the phone as "in pocket" when the proximity sensor is covered AND
 * the light sensor reads dark (< 10 lux). If no light sensor exists, falls
 * back to proximity covered alone.
 */
class PocketDetector(
    context: Context,
    private val onPocketChanged: (inPocket: Boolean) -> Unit
) : SensorEventListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val proximitySensor: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_PROXIMITY)
    private val lightSensor: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT)

    private var isRunning = false
    private var isProximityNear = false
    private var lastLux = 100f
    private var lastReportedPocket = false

    fun start() {
        if (isRunning) return
        isRunning = true
        proximitySensor?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL)
        }
        lightSensor?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL)
        }
        if (proximitySensor == null) {
            RuntimeState.setPocketState(inPocket = false, proximityNear = false, lux = lastLux)
        }
    }

    fun stop() {
        if (!isRunning) return
        isRunning = false
        sensorManager.unregisterListener(this)
        isProximityNear = false
        lastReportedPocket = false
        RuntimeState.setPocketState(inPocket = false, proximityNear = false, lux = lastLux)
    }

    fun isInPocket(): Boolean = lastReportedPocket
    fun isProximityCovered(): Boolean = isProximityNear

    override fun onSensorChanged(event: SensorEvent?) {
        event ?: return
        when (event.sensor.type) {
            Sensor.TYPE_PROXIMITY -> {
                val maxRange = proximitySensor?.maximumRange ?: 5f
                val threshold = min(maxRange, 5f)
                isProximityNear = event.values[0] < threshold
            }
            Sensor.TYPE_LIGHT -> {
                lastLux = event.values[0]
            }
        }
        evaluate()
    }

    private fun evaluate() {
        val isDark = if (lightSensor != null) lastLux <= DARK_LUX_THRESHOLD else true
        val inPocket = isProximityNear && isDark
        RuntimeState.setPocketState(
            inPocket = inPocket,
            proximityNear = isProximityNear,
            lux = lastLux
        )
        if (inPocket != lastReportedPocket) {
            lastReportedPocket = inPocket
            onPocketChanged(inPocket)
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    companion object {
        private const val DARK_LUX_THRESHOLD = 10f
    }
}
