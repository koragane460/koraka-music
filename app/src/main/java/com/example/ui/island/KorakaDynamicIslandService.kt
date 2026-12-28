package com.example.ui.island

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.WindowManager
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.example.MainActivity
import com.example.R
import kotlinx.coroutines.delay

/**
 * Foreground media-playback overlay service hosting the smooth floating Dynamic Island.
 * Uses a pre-sized stationary window during expand/collapse transitions to eliminate
 * WindowManager WRAP_CONTENT frame jitter.
 */
class KorakaDynamicIslandService : Service(), LifecycleOwner, SavedStateRegistryOwner {

    companion object {
        const val ACTION_SHOW = "com.aistudio.koraka.action.SHOW_ISLAND"
        const val ACTION_HIDE = "com.aistudio.koraka.action.HIDE_ISLAND"
        private const val CHANNEL_ID = "koraka_dynamic_island"
        private const val NOTIF_ID = 2409
    }

    private val lifecycleRegistry = LifecycleRegistry(this)
    private val savedStateRegistryController = SavedStateRegistryController.create(this)
    private var windowManager: WindowManager? = null
    private var overlayView: ComposeView? = null
    private var overlayParams: WindowManager.LayoutParams? = null

    override val lifecycle: Lifecycle get() = lifecycleRegistry
    override val savedStateRegistry: SavedStateRegistry
        get() = savedStateRegistryController.savedStateRegistry

    override fun onCreate() {
        super.onCreate()
        savedStateRegistryController.performRestore(null)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)
        windowManager = getSystemService(WINDOW_SERVICE) as? WindowManager
        ensureNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_HIDE) {
            removeOverlay()
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
            return START_NOT_STICKY
        }

        val notif = buildForegroundNotification()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(NOTIF_ID, notif, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK)
        } else {
            startForeground(NOTIF_ID, notif)
        }

        if (KorakaPlaybackBridge.canDrawOverlay(this) &&
            KorakaPlaybackBridge.snapshot.value.hasTrack &&
            KorakaPlaybackBridge.snapshot.value.style.enabled
        ) {
            showOverlay()
            lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_START)
            lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)
        } else {
            stopSelf()
        }
        return START_NOT_STICKY
    }

    private fun dpToPx(dp: Float): Int = (dp * resources.displayMetrics.density).toInt()

    private fun applyWindowBounds(expandedBounds: Boolean) {
        val wm = windowManager ?: return
        val view = overlayView ?: return
        val params = overlayParams ?: return
        val targetW = if (expandedBounds) dpToPx(372f) else dpToPx(308f)
        val targetH = if (expandedBounds) dpToPx(248f) else dpToPx(72f)
        if (params.width != targetW || params.height != targetH) {
            params.width = targetW
            params.height = targetH
            runCatching { wm.updateViewLayout(view, params) }
        }
    }

    private fun showOverlay() {
        if (overlayView != null) return
        val wm = windowManager ?: return

        val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }

        val params = WindowManager.LayoutParams(
            dpToPx(308f),
            dpToPx(72f),
            type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS or
                WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
            y = dpToPx(10f)
        }
        overlayParams = params

        val view = ComposeView(this).apply {
            setViewTreeLifecycleOwner(this@KorakaDynamicIslandService)
            setViewTreeSavedStateRegistryOwner(this@KorakaDynamicIslandService)
            setContent {
                val snap by KorakaPlaybackBridge.snapshot.collectAsState()
                var visualExpanded by remember { mutableStateOf(false) }

                // Smoothly shrink window bounds only AFTER spring collapse completes
                LaunchedEffect(visualExpanded) {
                    if (!visualExpanded) {
                        delay(420)
                        applyWindowBounds(expandedBounds = false)
                    }
                }

                if (snap.hasTrack && snap.style.enabled) {
                    Box(
                        modifier = Modifier
                            .wrapContentSize(Alignment.TopCenter)
                            .padding(top = 6.dp, bottom = 10.dp),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        KorakaDynamicIslandCard(
                            snapshot = snap,
                            expanded = visualExpanded,
                            onExpandedChange = { expand ->
                                if (expand) {
                                    // Expand window FIRST so Compose spring runs inside a stationary surface
                                    applyWindowBounds(expandedBounds = true)
                                }
                                visualExpanded = expand
                            },
                            onPlayPause = { KorakaPlaybackBridge.onPlayPause?.invoke() },
                            onRetry = { KorakaPlaybackBridge.onRetry?.invoke() },
                            onNext = { KorakaPlaybackBridge.onNext?.invoke() },
                            onPrevious = { KorakaPlaybackBridge.onPrevious?.invoke() },
                            onStopTotal = {
                                KorakaPlaybackBridge.onStopTotal?.invoke()
                                removeOverlay()
                                stopForeground(STOP_FOREGROUND_REMOVE)
                                stopSelf()
                            },
                            onOpenApp = {
                                val openIntent = Intent(this@KorakaDynamicIslandService, MainActivity::class.java).apply {
                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                                }
                                runCatching { startActivity(openIntent) }
                            }
                        )
                    }
                }
            }
        }

        runCatching {
            wm.addView(view, params)
            overlayView = view
        }
    }

    private fun removeOverlay() {
        val view = overlayView ?: return
        runCatching { windowManager?.removeView(view) }
        overlayView = null
        overlayParams = null
    }

    private fun ensureNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val mgr = getSystemService(NotificationManager::class.java) ?: return
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Koraka Dynamic Island",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Kontrol pemutaran musik mengambang Koraka"
                setShowBadge(false)
            }
            mgr.createNotificationChannel(channel)
        }
    }

    private fun buildForegroundNotification(): Notification {
        val snap = KorakaPlaybackBridge.snapshot.value
        val openIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_koraka_notif)
            .setContentTitle(snap.title.ifBlank { "Koraka Music" })
            .setContentText(snap.artist.ifBlank { "Dynamic Island aktif" })
            .setContentIntent(openIntent)
            .setOngoing(true)
            .setSilent(true)
            .build()
    }

    override fun onDestroy() {
        removeOverlay()
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_PAUSE)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_STOP)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
