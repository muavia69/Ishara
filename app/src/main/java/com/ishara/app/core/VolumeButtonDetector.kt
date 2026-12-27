package com.ishara.app.core

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import android.support.v4.media.session.MediaSessionCompat
import android.support.v4.media.session.PlaybackStateCompat
import androidx.media.VolumeProviderCompat

/**
 * Feature 2: Volume Button Gestures (ONLY while screen is OFF).
 * Uses a MediaSessionCompat + VolumeProviderCompat while the screen is off
 * so Android dispatches hardware volume key adjustments to this app.
 * Releases the session immediately when the screen turns ON so normal
 * volume controls behave 100% natively.
 */
class VolumeButtonDetector(
    private val context: Context,
    private val onDoubleUp: () -> Unit,
    private val onDoubleDown: () -> Unit,
    private val onLongUp: () -> Unit,
    private val onLongDown: () -> Unit
) {

    private val powerManager = context.getSystemService(Context.POWER_SERVICE) as PowerManager
    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private val handler = Handler(Looper.getMainLooper())

    private var isEnabled = false
    private var isSessionActive = false
    private var mediaSession: MediaSessionCompat? = null
    private var silentTrack: AudioTrack? = null
    private var receiverRegistered = false

    // Press sequence tracking
    private var lastDir = 0
    private var lastPressMs = 0L
    private var rapidCount = 0
    private var longTriggered = false
    private var singleVolumeSteps = 0

    private val pendingSingleOrDouble = Runnable {
        if (!longTriggered && singleVolumeSteps > 0) {
            val dir = lastDir
            if (dir != 0) {
                runCatching {
                    audioManager.adjustStreamVolume(AudioManager.STREAM_MUSIC, dir, 0)
                }
            }
        }
        resetPressState()
    }

    private val screenReceiver = object : BroadcastReceiver() {
        override fun onReceive(ctx: Context?, intent: Intent?) {
            if (!isEnabled) return
            when (intent?.action) {
                Intent.ACTION_SCREEN_OFF -> activateScreenOffSession()
                Intent.ACTION_SCREEN_ON -> deactivateSession()
            }
        }
    }

    fun start() {
        if (isEnabled) return
        isEnabled = true
        registerScreenReceiver()
        if (!powerManager.isInteractive) {
            activateScreenOffSession()
        }
    }

    fun stop() {
        if (!isEnabled) return
        isEnabled = false
        unregisterScreenReceiver()
        deactivateSession()
    }

    private fun registerScreenReceiver() {
        if (receiverRegistered) return
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_OFF)
            addAction(Intent.ACTION_SCREEN_ON)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.registerReceiver(screenReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            context.registerReceiver(screenReceiver, filter)
        }
        receiverRegistered = true
    }

    private fun unregisterScreenReceiver() {
        if (!receiverRegistered) return
        runCatching { context.unregisterReceiver(screenReceiver) }
        receiverRegistered = false
    }

    private fun activateScreenOffSession() {
        if (isSessionActive || !isEnabled) return
        isSessionActive = true
        resetPressState()

        val volumeProvider = object : VolumeProviderCompat(
            VOLUME_CONTROL_RELATIVE,
            100,
            50
        ) {
            override fun onAdjustVolume(direction: Int) {
                if (direction == 0 || !isEnabled || powerManager.isInteractive) return
                handler.post { handleVolumeAdjust(direction) }
            }
        }

        val session = MediaSessionCompat(context, "IsharaVolumeGestures").apply {
            setPlaybackState(
                PlaybackStateCompat.Builder()
                    .setActions(PlaybackStateCompat.ACTION_PLAY or PlaybackStateCompat.ACTION_PAUSE)
                    .setState(PlaybackStateCompat.STATE_PLAYING, 0L, 1.0f)
                    .build()
            )
            setPlaybackToRemote(volumeProvider)
            isActive = true
        }
        mediaSession = session
        startSilentKeepAliveTrack()
    }

    private fun deactivateSession() {
        isSessionActive = false
        handler.removeCallbacks(pendingSingleOrDouble)
        resetPressState()
        stopSilentKeepAliveTrack()
        runCatching {
            mediaSession?.isActive = false
            mediaSession?.release()
        }
        mediaSession = null
    }

    private fun handleVolumeAdjust(direction: Int) {
        val now = System.currentTimeMillis()
        val normDir = if (direction > 0) 1 else -1
        val delta = now - lastPressMs

        // Same direction sustained repeat (typically 70-260ms apart when holding button down)
        if (normDir == lastDir && delta in 1..LONG_REPEAT_GAP_MS) {
            rapidCount++
            lastPressMs = now
            if (!longTriggered && rapidCount >= LONG_PRESS_REPEAT_THRESHOLD) {
                longTriggered = true
                handler.removeCallbacks(pendingSingleOrDouble)
                HapticHelper.tick(context, 45L, 190)
                if (normDir > 0) onLongUp() else onLongDown()
            }
            handler.removeCallbacks(pendingSingleOrDouble)
            handler.postDelayed(pendingSingleOrDouble, LONG_RELEASE_RESET_MS)
            return
        }

        // Two distinct quick presses in the same direction => Double press
        if (normDir == lastDir && delta in (LONG_REPEAT_GAP_MS + 1)..DOUBLE_PRESS_WINDOW_MS && !longTriggered) {
            handler.removeCallbacks(pendingSingleOrDouble)
            resetPressState()
            HapticHelper.doublePulse(context)
            if (normDir > 0) onDoubleUp() else onDoubleDown()
            return
        }

        // First press of a new sequence
        handler.removeCallbacks(pendingSingleOrDouble)
        lastDir = normDir
        lastPressMs = now
        rapidCount = 1
        longTriggered = false
        singleVolumeSteps = 1
        handler.postDelayed(pendingSingleOrDouble, DOUBLE_PRESS_WINDOW_MS)
    }

    private fun resetPressState() {
        lastDir = 0
        rapidCount = 0
        longTriggered = false
        singleVolumeSteps = 0
    }

    /**
     * Plays a silent looped PCM track while screen is off so Android routes
     * hardware volume key events to our MediaSession even when no music is playing.
     */
    private fun startSilentKeepAliveTrack() {
        stopSilentKeepAliveTrack()
        runCatching {
            val sampleRate = 8000
            val bufferSize = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(sampleRate)

            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setTransferMode(AudioTrack.MODE_STATIC)
                .setBufferSizeInBytes(bufferSize)
                .build()

            val zeros = ByteArray(bufferSize)
            track.write(zeros, 0, zeros.size)
            track.setLoopPoints(0, bufferSize / 2, -1)
            track.setVolume(0f)
            track.play()
            silentTrack = track
        }
    }

    private fun stopSilentKeepAliveTrack() {
        runCatching {
            silentTrack?.pause()
            silentTrack?.flush()
            silentTrack?.release()
        }
        silentTrack = null
    }

    companion object {
        private const val LONG_REPEAT_GAP_MS = 230L
        private const val LONG_PRESS_REPEAT_THRESHOLD = 3
        private const val LONG_RELEASE_RESET_MS = 380L
        private const val DOUBLE_PRESS_WINDOW_MS = 480L
    }
}
