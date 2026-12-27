package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.ui.KorakaApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure Firebase App Check before UI, ViewModels, or Firebase operations
        configureAppCheck(this, intent)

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
}
