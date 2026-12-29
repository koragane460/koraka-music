package com.example.ui.island

import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.compose.runtime.Immutable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

@Immutable
data class DynamicIslandStyleConfig(
    val enabled: Boolean = true,
    val backgroundHex: String = "#08090B",
    val accentHex: String = "#6FA888",
    val sizePreset: String = "Normal", // Kecil, Normal, Besar
    val spinSpeed: String = "Normal",  // Lambat, Normal, Cepat
    val showTime: Boolean = true,
    val opacity: Float = 0.99f
)

@Immutable
data class DynamicIslandSnapshot(
    val hasTrack: Boolean = false,
    val trackId: String = "",
    val title: String = "",
    val artist: String = "",
    val artworkUrl: String = "",
    val currentLyricLine: String = "",
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val hasError: Boolean = false,
    val style: DynamicIslandStyleConfig = DynamicIslandStyleConfig()
)

object KorakaPlaybackBridge {
    private val _snapshot = MutableStateFlow(DynamicIslandSnapshot())
    val snapshot: StateFlow<DynamicIslandSnapshot> = _snapshot.asStateFlow()

    @Volatile var isAppInForeground: Boolean = true
    @Volatile var onPlayPause: (() -> Unit)? = null
    @Volatile var onRetry: (() -> Unit)? = null
    @Volatile var onNext: (() -> Unit)? = null
    @Volatile var onPrevious: (() -> Unit)? = null
    @Volatile var onStopTotal: (() -> Unit)? = null

    fun updateSnapshot(block: (DynamicIslandSnapshot) -> DynamicIslandSnapshot) {
        _snapshot.update(block)
    }

    fun clearTrack() {
        _snapshot.update {
            it.copy(
                hasTrack = false,
                trackId = "",
                title = "",
                artist = "",
                artworkUrl = "",
                currentLyricLine = "",
                positionMs = 0L,
                durationMs = 0L,
                isPlaying = false,
                isBuffering = false,
                hasError = false
            )
        }
    }

    fun canDrawOverlay(context: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.M || Settings.canDrawOverlays(context)

    fun syncOverlayService(context: Context, showWhenBackgrounded: Boolean) {
        val snap = _snapshot.value
        val canShowOverlay = snap.style.enabled && canDrawOverlay(context)
        val shouldShow = showWhenBackgrounded &&
            snap.hasTrack &&
            (snap.isPlaying || canShowOverlay)

        try {
            if (shouldShow) {
                val intent = Intent(context, KorakaDynamicIslandService::class.java).apply {
                    action = KorakaDynamicIslandService.ACTION_SHOW
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    try {
                        context.startForegroundService(intent)
                    } catch (e: Exception) {
                        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
                            context.startService(intent)
                        }
                    }
                } else {
                    context.startService(intent)
                }
            } else {
                context.stopService(Intent(context, KorakaDynamicIslandService::class.java))
            }
        } catch (_: Exception) {}
    }
}
