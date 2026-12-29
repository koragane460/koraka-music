package com.example.ui.island

import android.animation.ValueAnimator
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
import android.view.animation.OvershootInterpolator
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
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.example.MainActivity
import com.example.R
import kotlinx.coroutines.delay
import kotlin.math.abs

/**
 * Foreground media-playback service keeping Koraka audio alive in the background
 * AND hosting the free-dragging floating Dynamic Island (up/down/left/right).
 */
class KorakaDynamicIslandService : Service(), LifecycleOwner, ViewModelStoreOwner, SavedStateRegistryOwner {

    companion object {
        const val ACTION_SHOW = "com.aistudio.koraka.action.SHOW_ISLAND"
        const val ACTION_HIDE = "com.aistudio.koraka.action.HIDE_ISLAND"
        private const val CHANNEL_ID = "koraka_dynamic_island"
        private const val NOTIF_ID = 2409
    }

    private val lifecycleRegistry = LifecycleRegistry(this)
    private val store = ViewModelStore()
    private val savedStateRegistryController = SavedStateRegistryController.create(this)
    private var windowManager: WindowManager? = null
    private var overlayView: ComposeView? = null
    private var overlayParams: WindowManager.LayoutParams? = null
    private var restX = 0
    private var restY = 0
    private var snapAnimator: ValueAnimator? = null

    override val lifecycle: Lifecycle get() = lifecycleRegistry
    override val viewModelStore: ViewModelStore get() = store
    override val savedStateRegistry: SavedStateRegistry
        get() = savedStateRegistryController.savedStateRegistry

    override fun onCreate() {
        super.onCreate()
        runCatching { savedStateRegistryController.performRestore(null) }
        moveLifecycleTo(Lifecycle.State.CREATED)
        windowManager = getSystemService(WINDOW_SERVICE) as? WindowManager
        restY = dpToPx(12f)
        ensureNotificationChannel()
    }

    private fun moveLifecycleTo(target: Lifecycle.State) {
        runCatching {
            val current = lifecycleRegistry.currentState
            if (current == target) return
            if (current == Lifecycle.State.DESTROYED) return
            if (current == Lifecycle.State.CREATED && target == Lifecycle.State.RESUMED) {
                lifecycleRegistry.currentState = Lifecycle.State.STARTED
            } else if (current == Lifecycle.State.RESUMED && target == Lifecycle.State.DESTROYED) {
                lifecycleRegistry.currentState = Lifecycle.State.STARTED
                lifecycleRegistry.currentState = Lifecycle.State.CREATED
            }
            lifecycleRegistry.currentState = target
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_HIDE) {
            removeOverlay()
            moveLifecycleTo(Lifecycle.State.CREATED)
            runCatching { stopForeground(STOP_FOREGROUND_REMOVE) }
            stopSelf()
            return START_NOT_STICKY
        }

        val notif = buildForegroundNotification()
        val fgStarted = runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                startForeground(NOTIF_ID, notif, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK)
            } else {
                startForeground(NOTIF_ID, notif)
            }
        }.isSuccess
        if (!fgStarted) {
            stopSelf()
            return START_NOT_STICKY
        }

        val snap = KorakaPlaybackBridge.snapshot.value
        val showOverlayNow = snap.hasTrack && snap.style.enabled && KorakaPlaybackBridge.canDrawOverlay(this)
        if (showOverlayNow) {
            moveLifecycleTo(Lifecycle.State.STARTED)
            showOverlay()
            if (overlayView != null) {
                moveLifecycleTo(Lifecycle.State.RESUMED)
            } else if (!snap.isPlaying) {
                runCatching { stopForeground(STOP_FOREGROUND_REMOVE) }
                stopSelf()
            }
        } else if (!snap.hasTrack || !snap.isPlaying) {
            runCatching { stopForeground(STOP_FOREGROUND_REMOVE) }
            stopSelf()
        }
        return START_NOT_STICKY
    }

    private fun dpToPx(dp: Float): Int = (dp * resources.displayMetrics.density).toInt()

    private fun screenWidthPx(): Int = resources.displayMetrics.widthPixels
    private fun screenHeightPx(): Int = resources.displayMetrics.heightPixels

    private fun applyWindowBounds(expandedBounds: Boolean) {
        val wm = windowManager ?: return
        val view = overlayView ?: return
        val params = overlayParams ?: return
        val targetW = if (expandedBounds) dpToPx(368f) else dpToPx(296f)
        val targetH = if (expandedBounds) dpToPx(264f) else dpToPx(72f)
        if (params.width != targetW || params.height != targetH) {
            params.width = targetW
            params.height = targetH
            val maxX = ((screenWidthPx() - targetW) / 2).coerceAtLeast(0)
            params.x = params.x.coerceIn(-maxX, maxX)
            restX = restX.coerceIn(-maxX, maxX)
            runCatching { wm.updateViewLayout(view, params) }
        }
    }

    private fun animatePositionTo(targetX: Int, targetY: Int) {
        val wm = windowManager ?: return
        val view = overlayView ?: return
        val params = overlayParams ?: return
        snapAnimator?.cancel()
        val startX = params.x
        val startY = params.y
        snapAnimator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 280L
            interpolator = OvershootInterpolator(0.95f)
            addUpdateListener { anim ->
                val f = anim.animatedValue as Float
                params.x = (startX + (targetX - startX) * f).toInt()
                params.y = (startY + (targetY - startY) * f).toInt()
                runCatching { wm.updateViewLayout(view, params) }
            }
            start()
        }
    }

    private fun showOverlay() {
        if (overlayView != null) return
        if (!KorakaPlaybackBridge.canDrawOverlay(this)) return
        val wm = windowManager ?: return

        val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }

        val params = WindowManager.LayoutParams(
            dpToPx(296f),
            dpToPx(72f),
            type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS or
                WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
            x = restX
            y = restY
        }
        overlayParams = params

        val view = ComposeView(this).apply {
            setViewTreeLifecycleOwner(this@KorakaDynamicIslandService)
            setViewTreeViewModelStoreOwner(this@KorakaDynamicIslandService)
            setViewTreeSavedStateRegistryOwner(this@KorakaDynamicIslandService)
            setContent {
                val snap by KorakaPlaybackBridge.snapshot.collectAsState()
                var visualExpanded by remember { mutableStateOf(false) }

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
                                if (expand) applyWindowBounds(expandedBounds = true)
                                visualExpanded = expand
                            },
                            onPlayPause = { KorakaPlaybackBridge.onPlayPause?.invoke() },
                            onRetry = { KorakaPlaybackBridge.onRetry?.invoke() },
                            onNext = { KorakaPlaybackBridge.onNext?.invoke() },
                            onPrevious = { KorakaPlaybackBridge.onPrevious?.invoke() },
                            onDragDelta = { dx, dy ->
                                snapAnimator?.cancel()
                                val p = overlayParams ?: return@KorakaDynamicIslandCard
                                val maxX = ((screenWidthPx() - p.width) / 2 + dpToPx(64f)).coerceAtLeast(dpToPx(40f))
                                val maxY = (screenHeightPx() - p.height - dpToPx(40f)).coerceAtLeast(dpToPx(180f))
                                p.x = (p.x + dx.toInt()).coerceIn(-maxX, maxX)
                                p.y = (p.y + dy.toInt()).coerceIn(dpToPx(-60f), maxY)
                                runCatching { windowManager?.updateViewLayout(this@apply, p) }
                            },
                            onDragRelease = { totalDx, totalDy ->
                                val p = overlayParams ?: return@KorakaDynamicIslandCard
                                val shouldDismiss = totalDy <= -125f || abs(totalDx) >= 220f
                                if (!shouldDismiss) {
                                    // Keep user's chosen comfortable resting position (free top/mid/side placement!)
                                    val maxX = ((screenWidthPx() - p.width) / 2).coerceAtLeast(0)
                                    val maxY = (screenHeightPx() - p.height - dpToPx(80f)).coerceAtLeast(dpToPx(220f))
                                    val clampedX = p.x.coerceIn(-maxX, maxX)
                                    val clampedY = p.y.coerceIn(dpToPx(10f), maxY)
                                    restX = clampedX
                                    restY = clampedY
                                    animatePositionTo(clampedX, clampedY)
                                }
                            },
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
        }.onFailure {
            overlayView = null
            overlayParams = null
        }
    }

    private fun removeOverlay() {
        snapAnimator?.cancel()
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
                description = "Kontrol pemutaran musik latar belakang & Dynamic Island"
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
            .setContentText(snap.artist.ifBlank { "Diputar di latar belakang" })
            .setContentIntent(openIntent)
            .setOngoing(true)
            .setSilent(true)
            .build()
    }

    override fun onDestroy() {
        removeOverlay()
        moveLifecycleTo(Lifecycle.State.DESTROYED)
        runCatching { store.clear() }
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
