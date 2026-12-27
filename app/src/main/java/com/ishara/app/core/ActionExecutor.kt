package com.ishara.app.core

import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import android.view.KeyEvent
import android.widget.Toast
import com.ishara.app.MainActivity
import com.ishara.app.data.GestureAction
import com.ishara.app.service.IsharaAccessibilityService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class ActionExecutor(private val context: Context) {

    private val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private val mainHandler = Handler(Looper.getMainLooper())
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    @Volatile
    private var isTorchOn = false
    private var blinkJob: Job? = null
    private var torchCameraId: String? = findTorchCameraId()

    private val torchCallback = object : CameraManager.TorchCallback() {
        override fun onTorchModeChanged(cameraId: String, enabled: Boolean) {
            if (cameraId == torchCameraId) {
                isTorchOn = enabled
            }
        }
    }

    init {
        runCatching {
            cameraManager.registerTorchCallback(torchCallback, mainHandler)
        }
    }

    fun release() {
        blinkJob?.cancel()
        runCatching { cameraManager.unregisterTorchCallback(torchCallback) }
    }

    fun execute(action: GestureAction, appPackage: String = "") {
        when (action) {
            GestureAction.TORCH -> toggleTorch()
            GestureAction.SCREENSHOT -> triggerScreenshot()
            GestureAction.LOCK_SCREEN -> triggerLockScreen()
            GestureAction.OPEN_CAMERA -> openCamera()
            GestureAction.OPEN_WHATSAPP -> openWhatsApp()
            GestureAction.OPEN_APP -> openChosenApp(appPackage)
            GestureAction.PLAY_PAUSE -> sendMediaKey(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE)
            GestureAction.NEXT_SONG -> sendMediaKey(KeyEvent.KEYCODE_MEDIA_NEXT)
            GestureAction.PREVIOUS_SONG -> sendMediaKey(KeyEvent.KEYCODE_MEDIA_PREVIOUS)
            GestureAction.RINGER_TOGGLE -> cycleRingerMode()
            GestureAction.FLASHLIGHT_BLINK -> blinkTorch()
            GestureAction.OPEN_ISHARA -> openIshara()
            GestureAction.NONE -> Unit
        }
    }

    private fun findTorchCameraId(): String? {
        return runCatching {
            cameraManager.cameraIdList.firstOrNull { id ->
                val chars = cameraManager.getCameraCharacteristics(id)
                val hasFlash = chars.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
                val facingBack =
                    chars.get(CameraCharacteristics.LENS_FACING) == CameraCharacteristics.LENS_FACING_BACK
                hasFlash && facingBack
            } ?: cameraManager.cameraIdList.firstOrNull { id ->
                cameraManager.getCameraCharacteristics(id)
                    .get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            }
        }.getOrNull()
    }

    fun toggleTorch() {
        blinkJob?.cancel()
        val id = torchCameraId ?: findTorchCameraId().also { torchCameraId = it }
        if (id == null) {
            showToast("فلیش دستیاب نہیں / Flash not available")
            return
        }
        runCatching {
            val target = !isTorchOn
            cameraManager.setTorchMode(id, target)
            isTorchOn = target
        }.onFailure {
            showToast("ٹارچ آن نہیں ہو سکی / Could not toggle torch")
        }
    }

    private fun blinkTorch() {
        val id = torchCameraId ?: findTorchCameraId().also { torchCameraId = it }
        if (id == null) {
            showToast("فلیش دستیاب نہیں / Flash not available")
            return
        }
        blinkJob?.cancel()
        val previous = isTorchOn
        blinkJob = scope.launch {
            repeat(4) {
                runCatching { cameraManager.setTorchMode(id, true) }
                delay(180)
                runCatching { cameraManager.setTorchMode(id, false) }
                delay(180)
            }
            if (previous) {
                runCatching { cameraManager.setTorchMode(id, true) }
            }
        }
    }

    fun triggerScreenshot() {
        val service = IsharaAccessibilityService.instance
        if (service == null) {
            showToast("پہلے Accessibility اجازت دیں / Enable Accessibility first")
            PermissionHelper.openAccessibilitySettings(context)
            return
        }
        // Delay slightly so overlay panels (like Side Deck) finish hiding before capture
        mainHandler.postDelayed({
            if (!service.performScreenshot()) {
                showToast("اسکرین شاٹ کے لیے Android 9+ درکار ہے / Screenshot requires Android 9+")
            }
        }, 180)
    }

    fun triggerLockScreen() {
        val service = IsharaAccessibilityService.instance
        if (service == null) {
            showToast("پہلے Accessibility اجازت دیں / Enable Accessibility first")
            PermissionHelper.openAccessibilitySettings(context)
            return
        }
        if (!service.performLockScreen()) {
            showToast("اسکرین لاک کے لیے Android 9+ درکار ہے / Lock Screen requires Android 9+")
        }
    }

    private fun openCamera() {
        val intent = Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
            .onFailure { showToast("کیمرہ ایپ نہیں ملی / Camera app not found") }
    }

    private fun openWhatsApp() {
        val pm = context.packageManager
        val intent = pm.getLaunchIntentForPackage("com.whatsapp")
            ?: pm.getLaunchIntentForPackage("com.whatsapp.w4b")
        if (intent != null) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            runCatching { context.startActivity(intent) }
        } else {
            showToast("واٹس ایپ انسٹال نہیں ہے / WhatsApp is not installed")
        }
    }

    private fun openChosenApp(packageName: String) {
        if (packageName.isBlank()) {
            showToast("کوئی ایپ منتخب نہیں / No app selected")
            return
        }
        val intent = context.packageManager.getLaunchIntentForPackage(packageName)
        if (intent != null) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            runCatching { context.startActivity(intent) }
        } else {
            showToast("منتخب ایپ نہیں ملی / Selected app not found")
        }
    }

    private fun sendMediaKey(keyCode: Int) {
        val down = KeyEvent(KeyEvent.ACTION_DOWN, keyCode)
        val up = KeyEvent(KeyEvent.ACTION_UP, keyCode)
        audioManager.dispatchMediaKeyEvent(down)
        audioManager.dispatchMediaKeyEvent(up)
    }

    private fun cycleRingerMode() {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val hasDnd = nm.isNotificationPolicyAccessGranted
        val next = when (audioManager.ringerMode) {
            AudioManager.RINGER_MODE_NORMAL -> AudioManager.RINGER_MODE_VIBRATE
            AudioManager.RINGER_MODE_VIBRATE -> if (hasDnd) AudioManager.RINGER_MODE_SILENT else AudioManager.RINGER_MODE_NORMAL
            AudioManager.RINGER_MODE_SILENT -> AudioManager.RINGER_MODE_NORMAL
            else -> AudioManager.RINGER_MODE_NORMAL
        }
        runCatching {
            audioManager.ringerMode = next
            val msg = when (next) {
                AudioManager.RINGER_MODE_SILENT -> "خاموش موڈ / Silent Mode"
                AudioManager.RINGER_MODE_VIBRATE -> "وائبریٹ موڈ / Vibrate Mode"
                else -> "رِنگ موڈ / Ring Mode"
            }
            showToast(msg)
        }.onFailure {
            showToast("DND اجازت درکار ہے / DND permission required")
        }
    }

    private fun openIshara() {
        val intent = Intent(context, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        }
        runCatching { context.startActivity(intent) }
    }

    private fun showToast(message: String) {
        mainHandler.post {
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
        }
    }
}
