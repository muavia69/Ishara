package com.ishara.app.core

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.BatteryManager
import android.os.Build
import android.speech.tts.TextToSpeech
import androidx.core.app.NotificationCompat
import com.ishara.app.MainActivity
import com.ishara.app.R
import com.ishara.app.data.ChargeSound
import com.ishara.app.data.RuntimeState
import com.ishara.app.service.IsharaService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Locale

/**
 * Feature 4: Full Charge Alert.
 * Monitors battery level and charging status. When plugged in and level >= target
 * (80..100, default 100), plays the chosen alert sound + vibration and repeats
 * every 2 minutes until the charger is disconnected or the user taps Stop.
 */
class ChargeAlertManager(private val context: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val notificationManager =
        context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    private var isEnabled = false
    private var receiverRegistered = false
    private var targetLevel = 100
    private var alertSound = ChargeSound.BELL

    private var isAlertLoopRunning = false
    private var dismissedForCurrentCharge = false
    private var alertJob: Job? = null
    private var mediaPlayer: MediaPlayer? = null
    private var tts: TextToSpeech? = null
    private var ttsReady = false

    private val batteryReceiver = object : BroadcastReceiver() {
        override fun onReceive(ctx: Context?, intent: Intent?) {
            when (intent?.action) {
                Intent.ACTION_POWER_DISCONNECTED -> {
                    dismissedForCurrentCharge = false
                    stopAlertLoop()
                    RuntimeState.setBatteryState(RuntimeState.batteryLevel.value, false)
                }
                Intent.ACTION_BATTERY_CHANGED -> {
                    handleBatteryChanged(intent)
                }
            }
        }
    }

    fun updateConfig(enabled: Boolean, target: Int, sound: ChargeSound) {
        val wasEnabled = isEnabled
        isEnabled = enabled
        targetLevel = target.coerceIn(80, 100)
        alertSound = sound

        if (!receiverRegistered) {
            registerReceiver()
        }

        if (!enabled) {
            stopAlertLoop()
            dismissedForCurrentCharge = false
        } else if (!wasEnabled || RuntimeState.isCharging.value) {
            checkCurrentBatteryNow()
        }
    }

    fun startMonitoring() {
        if (!receiverRegistered) registerReceiver()
        checkCurrentBatteryNow()
    }

    fun stopAll() {
        isEnabled = false
        stopAlertLoop()
        dismissedForCurrentCharge = false
        unregisterReceiver()
        releaseAudio()
    }

    fun stopAlertByUser() {
        dismissedForCurrentCharge = true
        stopAlertLoop()
    }

    fun previewSound(sound: ChargeSound) {
        playAlertOnce(sound, vibrate = true)
    }

    private fun registerReceiver() {
        if (receiverRegistered) return
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_BATTERY_CHANGED)
            addAction(Intent.ACTION_POWER_DISCONNECTED)
        }
        val sticky = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.registerReceiver(batteryReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            context.registerReceiver(batteryReceiver, filter)
        }
        receiverRegistered = true
        if (sticky != null) {
            handleBatteryChanged(sticky)
        }
    }

    private fun unregisterReceiver() {
        if (!receiverRegistered) return
        runCatching { context.unregisterReceiver(batteryReceiver) }
        receiverRegistered = false
    }

    private fun checkCurrentBatteryNow() {
        val sticky = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        if (sticky != null) {
            handleBatteryChanged(sticky)
        }
    }

    private fun handleBatteryChanged(intent: Intent) {
        val levelRaw = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100).coerceAtLeast(1)
        val percent = if (levelRaw >= 0) ((levelRaw * 100f) / scale).toInt().coerceIn(0, 100) else 0
        val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
        val plugged = intent.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0)
        val isCharging = plugged != 0 ||
            status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL

        RuntimeState.setBatteryState(percent, isCharging)

        if (!isCharging) {
            dismissedForCurrentCharge = false
            stopAlertLoop()
            return
        }

        if (!isEnabled) {
            stopAlertLoop()
            return
        }

        if (percent >= targetLevel && !dismissedForCurrentCharge) {
            if (!isAlertLoopRunning) {
                startAlertLoop(percent)
            }
        } else if (percent < targetLevel) {
            dismissedForCurrentCharge = false
            stopAlertLoop()
        }
    }

    private fun startAlertLoop(currentPercent: Int) {
        isAlertLoopRunning = true
        RuntimeState.setChargeAlertActive(true)
        showChargeNotification(currentPercent)
        alertJob?.cancel()
        alertJob = scope.launch {
            while (isActive && isAlertLoopRunning && isEnabled) {
                playAlertOnce(alertSound, vibrate = true)
                delay(REPEAT_INTERVAL_MS)
            }
        }
    }

    private fun stopAlertLoop() {
        isAlertLoopRunning = false
        alertJob?.cancel()
        alertJob = null
        RuntimeState.setChargeAlertActive(false)
        notificationManager.cancel(NOTIFICATION_ID)
        stopMediaPlayer()
    }

    private fun playAlertOnce(sound: ChargeSound, vibrate: Boolean) {
        if (vibrate) {
            HapticHelper.chargeAlertPattern(context)
        }
        when (sound) {
            ChargeSound.BEEP -> playRawSound(R.raw.alert_beep)
            ChargeSound.BELL -> playRawSound(R.raw.alert_bell)
            ChargeSound.VOICE -> speakChargingComplete()
        }
    }

    private fun playRawSound(resId: Int) {
        stopMediaPlayer()
        runCatching {
            val mp = MediaPlayer.create(context, resId) ?: return
            mp.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            mp.setOnCompletionListener { player ->
                runCatching { player.release() }
                if (mediaPlayer === player) mediaPlayer = null
            }
            mp.start()
            mediaPlayer = mp
        }
    }

    private fun speakChargingComplete() {
        val currentTts = tts
        if (currentTts != null && ttsReady) {
            val result = currentTts.speak(
                "Charging complete",
                TextToSpeech.QUEUE_FLUSH,
                null,
                "ishara_charge_done"
            )
            if (result == TextToSpeech.ERROR) {
                playRawSound(R.raw.alert_bell)
            }
            return
        }

        // Lazily initialize TTS offline engine; fall back to bell while warming up or unavailable
        if (currentTts == null) {
            tts = TextToSpeech(context) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    val res = tts?.setLanguage(Locale.US)
                    ttsReady = res != TextToSpeech.LANG_MISSING_DATA &&
                        res != TextToSpeech.LANG_NOT_SUPPORTED
                    if (ttsReady) {
                        tts?.speak(
                            "Charging complete",
                            TextToSpeech.QUEUE_FLUSH,
                            null,
                            "ishara_charge_done"
                        )
                    } else {
                        playRawSound(R.raw.alert_bell)
                    }
                } else {
                    ttsReady = false
                    playRawSound(R.raw.alert_bell)
                }
            }
        } else {
            playRawSound(R.raw.alert_bell)
        }
    }

    private fun stopMediaPlayer() {
        runCatching {
            mediaPlayer?.stop()
            mediaPlayer?.release()
        }
        mediaPlayer = null
    }

    private fun releaseAudio() {
        stopMediaPlayer()
        runCatching {
            tts?.stop()
            tts?.shutdown()
        }
        tts = null
        ttsReady = false
    }

    private fun showChargeNotification(percent: Int) {
        val stopIntent = Intent(context, IsharaService::class.java).apply {
            action = IsharaService.ACTION_STOP_CHARGE_ALERT
        }
        val stopPendingIntent = PendingIntent.getService(
            context,
            202,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val openIntent = Intent(context, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        }
        val openPendingIntent = PendingIntent.getActivity(
            context,
            203,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, IsharaService.CHANNEL_CHARGE)
            .setSmallIcon(R.drawable.ic_stat_ishara)
            .setContentTitle("بیٹری $percent% مکمل ہو گئی / Charging complete")
            .setContentText("چارجر ہٹا دیں یا بند کریں / Unplug charger or tap Stop")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setOngoing(true)
            .setContentIntent(openPendingIntent)
            .addAction(0, "بند کریں / Stop", stopPendingIntent)
            .build()

        notificationManager.notify(NOTIFICATION_ID, notification)
    }

    companion object {
        const val NOTIFICATION_ID = 4002
        private const val REPEAT_INTERVAL_MS = 120_000L // Every 2 minutes
    }
}
