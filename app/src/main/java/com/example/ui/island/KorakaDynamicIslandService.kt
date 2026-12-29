package com.example.ui.island

import android.animation.ValueAnimator
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.WindowManager
import android.view.animation.OvershootInterpolator
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL
import kotlin.math.abs

/**
 * Foreground media-playback service keeping Koraka audio alive in the background,
 * hosting system MediaStyle notification controls, AND rendering the floating Dynamic Island.
 */
class KorakaDynamicIslandService : Service(), LifecycleOwner, ViewModelStoreOwner, SavedStateRegistryOwner {

    companion object {
        const val ACTION_SHOW = "com.aistudio.koraka.action.SHOW_ISLAND"
        const val ACTION_HIDE = "com.aistudio.koraka.action.HIDE_ISLAND"
        const val ACTION_PREV = "com.aistudio.koraka.action.MEDIA_PREV"
        const val ACTION_PLAY_PAUSE = "com.aistudio.koraka.action.MEDIA_PLAY_PAUSE"
        const val ACTION_NEXT = "com.aistudio.koraka.action.MEDIA_NEXT"
        private const val CHANNEL_ID = "koraka_dynamic_island"
        private const val NOTIF_ID = 2409
    }

    private val lifecycleRegistry = LifecycleRegistry(this)
    private val store = ViewModelStore()
    private val savedStateRegistryController = SavedStateRegistryController.create(this)
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var snapshotCollectorJob: Job? = null
    private var artworkFetchJob: Job? = null
    private var cachedArtUrl: String = ""
    private var cachedArtBitmap: Bitmap? = null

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
        observePlaybackSnapshotForNotification()
    }

    private fun observePlaybackSnapshotForNotification() {
        snapshotCollectorJob?.cancel()
        snapshotCollectorJob = serviceScope.launch {
            KorakaPlaybackBridge.snapshot
                .map { Triple(it.trackId, it.artworkUrl, it.isPlaying to it.title) }
                .distinctUntilChanged()
                .collect { (_, artUrl, _) ->
                    if (artUrl.isNotBlank() && artUrl != cachedArtUrl) {
                        fetchArtworkAsync(artUrl)
                    }
                    if (KorakaPlaybackBridge.snapshot.value.hasTrack) {
                        refreshNotification()
                    }
                }
        }
    }

    private fun fetchArtworkAsync(artUrl: String) {
        artworkFetchJob?.cancel()
        artworkFetchJob = serviceScope.launch {
            val bmp = withContext(Dispatchers.IO) {
                runCatching {
                    val conn = (URL(artUrl).openConnection() as HttpURLConnection).apply {
                        connectTimeout = 7_000
                        readTimeout = 7_000
                        instanceFollowRedirects = true
                    }
                    conn.inputStream.use { stream ->
                        BitmapFactory.decodeStream(stream)
                    }?.let { raw ->
                        val maxSide = 256
                        val scale = minOf(
                            maxSide.toFloat() / raw.width.coerceAtLeast(1),
                            maxSide.toFloat() / raw.height.coerceAtLeast(1),
                            1f
                        )
                        if (scale < 0.99f) {
                            Bitmap.createScaledBitmap(
                                raw,
                                (raw.width * scale).toInt().coerceAtLeast(1),
                                (raw.height * scale).toInt().coerceAtLeast(1),
                                true
                            )
                        } else raw
                    }
                }.getOrNull()
            }
            if (bmp != null) {
                cachedArtUrl = artUrl
                cachedArtBitmap = bmp
                refreshNotification()
            }
        }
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
        when (intent?.action) {
            ACTION_HIDE -> {
                KorakaPlaybackBridge.onStopTotal?.invoke()
                removeOverlay()
                moveLifecycleTo(Lifecycle.State.CREATED)
                runCatching { stopForeground(STOP_FOREGROUND_REMOVE) }
                stopSelf()
                return START_NOT_STICKY
            }
            ACTION_PREV -> {
                KorakaPlaybackBridge.onPrevious?.invoke()
                refreshNotification()
                return START_NOT_STICKY
            }
            ACTION_PLAY_PAUSE -> {
                KorakaPlaybackBridge.onPlayPause?.invoke()
                refreshNotification()
                return START_NOT_STICKY
            }
            ACTION_NEXT -> {
                KorakaPlaybackBridge.onNext?.invoke()
                refreshNotification()
                return START_NOT_STICKY
            }
        }

        val notif = buildForegroundNotification()
        val fgStarted = try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                startForeground(NOTIF_ID, notif, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK)
            } else {
                startForeground(NOTIF_ID, notif)
            }
            true
        } catch (e: Exception) {
            false
        }
        if (!fgStarted) {
            try {
                stopSelf()
            } catch (_: Exception) {}
            return START_NOT_STICKY
        }

        val snap = KorakaPlaybackBridge.snapshot.value
        if (snap.artworkUrl.isNotBlank() && snap.artworkUrl != cachedArtUrl) {
            fetchArtworkAsync(snap.artworkUrl)
        }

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

    private fun refreshNotification() {
        runCatching {
            val mgr = getSystemService(NotificationManager::class.java) ?: return
            mgr.notify(NOTIF_ID, buildForegroundNotification())
        }
    }

    private fun dpToPx(dp: Float): Int = (dp * resources.displayMetrics.density).toInt()

    private fun screenWidthPx(): Int = resources.displayMetrics.widthPixels
    private fun screenHeightPx(): Int = resources.displayMetrics.heightPixels

    private fun overlayWindowWidthPx(): Int =
        minOf(dpToPx(368f), (screenWidthPx() - dpToPx(16f)).coerceAtLeast(dpToPx(240f)))

    private fun safeHorizontalBoundPx(): Int =
        ((screenWidthPx() - dpToPx(268f)) / 2 - dpToPx(12f)).coerceAtLeast(0)

    private fun safeBottomBoundPx(windowHeightPx: Int): Int =
        (screenHeightPx() - windowHeightPx - dpToPx(56f)).coerceAtLeast(dpToPx(160f))

    private fun applyWindowBounds(expandedBounds: Boolean) {
        val wm = windowManager ?: return
        val view = overlayView ?: return
        val params = overlayParams ?: return
        val targetW = overlayWindowWidthPx()
        val targetH = if (expandedBounds) dpToPx(264f) else dpToPx(64f)
        if (params.width != targetW || params.height != targetH) {
            params.width = targetW
            params.height = targetH
            val maxX = safeHorizontalBoundPx()
            val minY = dpToPx(6f)
            val maxY = safeBottomBoundPx(targetH)
            params.x = params.x.coerceIn(-maxX, maxX)
            params.y = params.y.coerceIn(minY, maxY)
            restX = restX.coerceIn(-maxX, maxX)
            restY = restY.coerceIn(minY, maxY)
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
            overlayWindowWidthPx(),
            dpToPx(64f),
            type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
            x = restX.coerceIn(-safeHorizontalBoundPx(), safeHorizontalBoundPx())
            y = restY.coerceIn(dpToPx(6f), safeBottomBoundPx(dpToPx(64f)))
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
                            .fillMaxWidth()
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
                                val maxX = safeHorizontalBoundPx()
                                val minY = dpToPx(6f)
                                val maxY = safeBottomBoundPx(p.height)
                                p.x = (p.x + dx.toInt()).coerceIn(-maxX, maxX)
                                p.y = (p.y + dy.toInt()).coerceIn(minY, maxY)
                                runCatching { windowManager?.updateViewLayout(this@apply, p) }
                            },
                            onDragRelease = { totalDx, totalDy ->
                                val p = overlayParams ?: return@KorakaDynamicIslandCard
                                val shouldDismiss = totalDy <= -125f || abs(totalDx) >= 220f
                                if (!shouldDismiss) {
                                    val maxX = safeHorizontalBoundPx()
                                    val minY = dpToPx(6f)
                                    val maxY = safeBottomBoundPx(p.height)
                                    val clampedX = p.x.coerceIn(-maxX, maxX)
                                    val clampedY = p.y.coerceIn(minY, maxY)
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
                "Koraka Media & Dynamic Island",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Media playback controls & background Dynamic Island"
                setShowBadge(false)
            }
            mgr.createNotificationChannel(channel)
        }
    }

    private fun serviceActionPendingIntent(action: String, reqCode: Int): PendingIntent {
        val intent = Intent(this, KorakaDynamicIslandService::class.java).apply {
            this.action = action
        }
        return PendingIntent.getService(
            this,
            reqCode,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
    }

    private fun buildForegroundNotification(): Notification {
        val snap = KorakaPlaybackBridge.snapshot.value
        val openIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val playPauseIcon = if (snap.isPlaying) android.R.drawable.ic_media_pause else android.R.drawable.ic_media_play
        val playPauseTitle = if (snap.isPlaying) "Pause" else "Play"

        val builder = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_koraka_notif)
            .setContentTitle(snap.title.ifBlank { "Koraka Music" })
            .setContentText(snap.artist.ifBlank { "Koraka" })
            .setSubText(snap.currentLyricLine.takeIf { it.isNotBlank() })
            .setContentIntent(openIntent)
            .setOngoing(snap.isPlaying)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .addAction(
                android.R.drawable.ic_media_previous,
                "Previous",
                serviceActionPendingIntent(ACTION_PREV, 101)
            )
            .addAction(
                playPauseIcon,
                playPauseTitle,
                serviceActionPendingIntent(ACTION_PLAY_PAUSE, 102)
            )
            .addAction(
                android.R.drawable.ic_media_next,
                "Next",
                serviceActionPendingIntent(ACTION_NEXT, 103)
            )
            .addAction(
                android.R.drawable.ic_menu_close_clear_cancel,
                "Stop",
                serviceActionPendingIntent(ACTION_HIDE, 104)
            )
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText(snap.currentLyricLine.takeIf { it.isNotBlank() } ?: snap.artist.ifBlank { "Koraka" })
            )

        if (cachedArtUrl == snap.artworkUrl && cachedArtBitmap != null) {
            builder.setLargeIcon(cachedArtBitmap)
        }

        return builder.build()
    }

    override fun onDestroy() {
        snapshotCollectorJob?.cancel()
        artworkFetchJob?.cancel()
        serviceScope.cancel()
        removeOverlay()
        moveLifecycleTo(Lifecycle.State.DESTROYED)
        runCatching { store.clear() }
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}

