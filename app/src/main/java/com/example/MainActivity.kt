package com.example

import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.view.WindowCompat
import com.example.ui.KorakaApp
import com.example.ui.island.KorakaPlaybackBridge

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure Firebase App Check before UI, ViewModels, or Firebase operations
        configureAppCheck(this, intent)

        WindowCompat.setDecorFitsSystemWindows(window, false)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            window.attributes = window.attributes.apply {
                layoutInDisplayCutoutMode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
                } else {
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
                }
            }
        }
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT)
        )
        val container = (application as KorakaApplication).container
        setContent {
            KorakaApp(
                repository = container.repository,
                audioSettingsRepository = container.audioSettingsRepository,
                cloudSyncRepository = container.cloudSyncRepository,
                socialChatRepository = container.socialChatRepository,
                aiMusicService = container.aiMusicService,
                gitHubUpdateChecker = container.gitHubUpdateChecker
            )
        }
    }

    override fun onStart() {
        super.onStart()
        KorakaPlaybackBridge.isAppInForeground = true
        KorakaPlaybackBridge.syncOverlayService(this, showWhenBackgrounded = false)
    }

    override fun onResume() {
        super.onResume()
        KorakaPlaybackBridge.isAppInForeground = true
        KorakaPlaybackBridge.syncOverlayService(this, showWhenBackgrounded = false)
    }

    override fun onPause() {
        super.onPause()
        if (!isFinishing && !isChangingConfigurations) {
            KorakaPlaybackBridge.isAppInForeground = false
            KorakaPlaybackBridge.syncOverlayService(this, showWhenBackgrounded = true)
        }
    }

    override fun onStop() {
        super.onStop()
        KorakaPlaybackBridge.isAppInForeground = false
        if (isFinishing && !isChangingConfigurations) {
            KorakaPlaybackBridge.syncOverlayService(this, showWhenBackgrounded = false)
        }
    }
}
