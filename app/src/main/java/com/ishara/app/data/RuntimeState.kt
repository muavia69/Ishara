package com.ishara.app.data

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Shared in-process state bridging IsharaService sensors/detectors and the Compose UI.
 */
object RuntimeState {
    private val _isServiceRunning = MutableStateFlow(false)
    val isServiceRunning: StateFlow<Boolean> = _isServiceRunning.asStateFlow()

    private val _isInPocket = MutableStateFlow(false)
    val isInPocket: StateFlow<Boolean> = _isInPocket.asStateFlow()

    private val _isProximityNear = MutableStateFlow(false)
    val isProximityNear: StateFlow<Boolean> = _isProximityNear.asStateFlow()

    private val _lightLux = MutableStateFlow(100f)
    val lightLux: StateFlow<Float> = _lightLux.asStateFlow()

    private val _isFlatFaceUp = MutableStateFlow(false)
    val isFlatFaceUp: StateFlow<Boolean> = _isFlatFaceUp.asStateFlow()

    private val _isFlipSilenced = MutableStateFlow(false)
    val isFlipSilenced: StateFlow<Boolean> = _isFlipSilenced.asStateFlow()

    private val _batteryLevel = MutableStateFlow(0)
    val batteryLevel: StateFlow<Int> = _batteryLevel.asStateFlow()

    private val _isCharging = MutableStateFlow(false)
    val isCharging: StateFlow<Boolean> = _isCharging.asStateFlow()

    private val _isChargeAlertActive = MutableStateFlow(false)
    val isChargeAlertActive: StateFlow<Boolean> = _isChargeAlertActive.asStateFlow()

    private val _isTestModeActive = MutableStateFlow(false)
    val isTestModeActive: StateFlow<Boolean> = _isTestModeActive.asStateFlow()

    private val _testTapEvents = MutableSharedFlow<TapEvent>(extraBufferCapacity = 16)
    val testTapEvents: SharedFlow<TapEvent> = _testTapEvents.asSharedFlow()

    fun setServiceRunning(running: Boolean) {
        _isServiceRunning.value = running
    }

    fun setPocketState(inPocket: Boolean, proximityNear: Boolean, lux: Float) {
        _isInPocket.value = inPocket
        _isProximityNear.value = proximityNear
        _lightLux.value = lux
    }

    fun setFlatFaceUp(flat: Boolean) {
        _isFlatFaceUp.value = flat
    }

    fun setFlipSilenced(silenced: Boolean) {
        _isFlipSilenced.value = silenced
    }

    fun setBatteryState(level: Int, charging: Boolean) {
        _batteryLevel.value = level
        _isCharging.value = charging
    }

    fun setChargeAlertActive(active: Boolean) {
        _isChargeAlertActive.value = active
    }

    fun setTestModeActive(active: Boolean) {
        _isTestModeActive.value = active
    }

    fun emitTestTap(tapCount: Int, peakG: Float) {
        _testTapEvents.tryEmit(
            TapEvent(
                tapCount = tapCount,
                timestampMs = System.currentTimeMillis(),
                peakG = peakG
            )
        )
    }
}
