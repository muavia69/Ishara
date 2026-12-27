package com.ishara.app.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.ishara.app.MainActivity
import com.ishara.app.R
import com.ishara.app.core.ActionExecutor
import com.ishara.app.core.BackTapDetector
import com.ishara.app.core.ChargeAlertManager
import com.ishara.app.core.FlipToShhhDetector
import com.ishara.app.core.HapticHelper
import com.ishara.app.core.PocketDetector
import com.ishara.app.core.SideDeckOverlayManager
import com.ishara.app.core.VolumeButtonDetector
import com.ishara.app.data.IsharaSettings
import com.ishara.app.data.RuntimeState
import com.ishara.app.data.SettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

/**
 * Foreground service hosting all Ishara gesture detectors and overlays.
 * Runs ONLY while the master switch ("سب اشارے چالو / All Gestures") is ON.
 */
class IsharaService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private lateinit var repository: SettingsRepository
    private lateinit var actionExecutor: ActionExecutor
    private lateinit var pocketDetector: PocketDetector
    private lateinit var backTapDetector: BackTapDetector
    private lateinit var flipToShhhDetector: FlipToShhhDetector
    private lateinit var volumeButtonDetector: VolumeButtonDetector
    private lateinit var chargeAlertManager: ChargeAlertManager
    private lateinit var sideDeckManager: SideDeckOverlayManager

    private var settingsJob: Job? = null
    private var currentSettings: IsharaSettings = IsharaSettings()

    override fun onCreate() {
        super.onCreate()
        createNotificationChannels()

        repository = SettingsRepository(applicationContext)
        actionExecutor = ActionExecutor(applicationContext)

        pocketDetector = PocketDetector(applicationContext) { _ ->
            // Back Tap & Side Deck query pocketDetector.isInPocket() directly in real time.
        }

        backTapDetector = BackTapDetector(
            context = applicationContext,
            isBlockedByPocket = {
                pocketDetector.isInPocket() || pocketDetector.isProximityCovered()
            },
            onDoubleTap = { peakG ->
                if (RuntimeState.isTestModeActive.value) {
                    HapticHelper.doublePulse(applicationContext)
                    RuntimeState.emitTestTap(2, peakG)
                } else {
                    HapticHelper.tick(applicationContext, 35L, 160)
                    actionExecutor.execute(
                        currentSettings.backDoubleTapAction,
                        currentSettings.backDoubleTapApp
                    )
                }
            },
            onTripleTap = { peakG ->
                if (RuntimeState.isTestModeActive.value) {
                    HapticHelper.triplePulse(applicationContext)
                    RuntimeState.emitTestTap(3, peakG)
                } else {
                    HapticHelper.doublePulse(applicationContext)
                    actionExecutor.execute(
                        currentSettings.backTripleTapAction,
                        currentSettings.backTripleTapApp
                    )
                }
            }
        )

        flipToShhhDetector = FlipToShhhDetector(applicationContext)

        volumeButtonDetector = VolumeButtonDetector(
            context = applicationContext,
            onDoubleUp = {
                actionExecutor.execute(
                    currentSettings.volUpDoubleAction,
                    currentSettings.volUpDoubleApp
                )
            },
            onDoubleDown = {
                actionExecutor.execute(
                    currentSettings.volDownDoubleAction,
                    currentSettings.volDownDoubleApp
                )
            },
            onLongUp = {
                actionExecutor.execute(
                    currentSettings.volUpLongAction,
                    currentSettings.volUpLongApp
                )
            },
            onLongDown = {
                actionExecutor.execute(
                    currentSettings.volDownLongAction,
                    currentSettings.volDownLongApp
                )
            }
        )

        chargeAlertManager = ChargeAlertManager(applicationContext)

        sideDeckManager = SideDeckOverlayManager(
            context = applicationContext,
            actionExecutor = actionExecutor,
            isBlockedByPocket = { pocketDetector.isInPocket() }
        )

        startForegroundSafely()
        RuntimeState.setServiceRunning(true)

        // Start pocket detection continuously while master service is active
        pocketDetector.start()
        chargeAlertManager.startMonitoring()

        observeSettings()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP_SERVICE -> {
                serviceScope.launch {
                    repository.setMasterEnabled(false)
                    shutdownCompletely()
                }
                return START_NOT_STICKY
            }
            ACTION_STOP_CHARGE_ALERT -> {
                chargeAlertManager.stopAlertByUser()
            }
            ACTION_REFRESH_OVERLAY -> {
                applySettings(currentSettings)
            }
        }
        return START_STICKY
    }

    private fun observeSettings() {
        settingsJob?.cancel()
        settingsJob = serviceScope.launch {
            repository.settingsFlow.collectLatest { settings ->
                currentSettings = settings
                if (!settings.masterEnabled) {
                    shutdownCompletely()
                } else {
                    applySettings(settings)
                }
            }
        }
    }

    private fun applySettings(s: IsharaSettings) {
        // Feature 1: Back Tap
        backTapDetector.setSensitivity(s.backTapSensitivity)
        if (s.backTapEnabled) {
            backTapDetector.start()
        } else {
            backTapDetector.stop()
        }

        // Feature 2: Volume Button Gestures (screen off only)
        if (s.volumeGesturesEnabled) {
            volumeButtonDetector.start()
        } else {
            volumeButtonDetector.stop()
        }

        // Feature 3: Flip to Shhh
        flipToShhhDetector.setFlipMode(s.flipMode)
        if (s.flipToShhhEnabled) {
            flipToShhhDetector.start()
        } else {
            flipToShhhDetector.stop()
        }

        // Feature 4: Full Charge Alert
        chargeAlertManager.updateConfig(
            enabled = s.chargeAlertEnabled,
            target = s.chargeTargetLevel,
            sound = s.chargeSound
        )

        // Feature 5: Side Deck
        sideDeckManager.updateConfig(
            enabled = s.sideDeckEnabled,
            edge = s.sideDeckEdge,
            widthDp = s.sideDeckWidthDp,
            sensitivity = s.sideDeckSensitivity,
            apps = s.sideDeckApps
        )
    }

    private fun startForegroundSafely() {
        val openIntent = Intent(this, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        }
        val openPending = PendingIntent.getActivity(
            this,
            100,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopIntent = Intent(this, IsharaService::class.java).apply {
            action = ACTION_STOP_SERVICE
        }
        val stopPending = PendingIntent.getService(
            this,
            101,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(this, CHANNEL_SERVICE)
            .setSmallIcon(R.drawable.ic_stat_ishara)
            .setContentTitle("اشارہ فعال ہے • Ishara Active")
            .setContentText("تمام منتخب اشارے کام کر رہے ہیں / Gestures running offline")
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setOngoing(true)
            .setShowWhen(false)
            .setContentIntent(openPending)
            .addAction(0, "بند کریں / Off", stopPending)
            .build()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private fun createNotificationChannels() {
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val serviceChannel = NotificationChannel(
            CHANNEL_SERVICE,
            getString(R.string.notif_channel_service_name),
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = getString(R.string.notif_channel_service_desc)
            setShowBadge(false)
        }

        val chargeChannel = NotificationChannel(
            CHANNEL_CHARGE,
            getString(R.string.notif_channel_charge_name),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = getString(R.string.notif_channel_charge_desc)
            enableVibration(true)
        }

        nm.createNotificationChannel(serviceChannel)
        nm.createNotificationChannel(chargeChannel)
    }

    private fun shutdownCompletely() {
        stopAllDetectors()
        RuntimeState.setServiceRunning(false)
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun stopAllDetectors() {
        pocketDetector.stop()
        backTapDetector.stop()
        flipToShhhDetector.stop()
        volumeButtonDetector.stop()
        chargeAlertManager.stopAll()
        sideDeckManager.stop()
    }

    override fun onDestroy() {
        settingsJob?.cancel()
        stopAllDetectors()
        actionExecutor.release()
        RuntimeState.setServiceRunning(false)
        serviceScope.cancel()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        const val CHANNEL_SERVICE = "ishara_service_channel"
        const val CHANNEL_CHARGE = "ishara_charge_channel"
        const val NOTIFICATION_ID = 4001

        const val ACTION_STOP_SERVICE = "com.ishara.app.ACTION_STOP_SERVICE"
        const val ACTION_STOP_CHARGE_ALERT = "com.ishara.app.ACTION_STOP_CHARGE_ALERT"
        const val ACTION_REFRESH_OVERLAY = "com.ishara.app.ACTION_REFRESH_OVERLAY"

        fun start(context: Context) {
            val intent = Intent(context, IsharaService::class.java)
            ContextCompat.startForegroundService(context, intent)
        }

        fun stop(context: Context) {
            val intent = Intent(context, IsharaService::class.java)
            context.stopService(intent)
        }

        fun refreshOverlay(context: Context) {
            if (!RuntimeState.isServiceRunning.value) return
            val intent = Intent(context, IsharaService::class.java).apply {
                action = ACTION_REFRESH_OVERLAY
            }
            runCatching { context.startService(intent) }
        }
    }
}
