package com.example

import android.content.Intent
import android.os.Looper
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.core.app.ApplicationProvider
import com.example.ui.island.KorakaDynamicIslandService
import com.example.ui.island.KorakaPlaybackBridge
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class KorakaStartupCrashTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun mainActivity_bootsPastSplash_withoutCrashing() {
        composeRule.mainClock.autoAdvance = false
        composeRule.waitForIdle()
        composeRule.mainClock.advanceTimeBy(1800)
        composeRule.waitForIdle()
        shadowOf(Looper.getMainLooper()).idle()
        assertTrue(true)
    }

    @Test
    fun mainActivity_backgroundTransitionWithActiveTrack_doesNotCrash() {
        KorakaPlaybackBridge.updateSnapshot {
            it.copy(
                hasTrack = true,
                trackId = "t1",
                title = "Test Track",
                artist = "Test Artist",
                isPlaying = true
            )
        }
        composeRule.waitForIdle()
        composeRule.activityRule.scenario.moveToState(androidx.lifecycle.Lifecycle.State.STARTED)
        composeRule.activityRule.scenario.moveToState(androidx.lifecycle.Lifecycle.State.CREATED)
        shadowOf(Looper.getMainLooper()).idle()
        KorakaPlaybackBridge.clearTrack()
    }

    @Test
    fun dynamicIslandService_handlesShowAndHide_withoutCrashing() {
        val context = ApplicationProvider.getApplicationContext<KorakaApplication>()
        KorakaPlaybackBridge.updateSnapshot {
            it.copy(
                hasTrack = true,
                trackId = "t2",
                title = "Island Track",
                artist = "Island Artist",
                isPlaying = true
            )
        }
        val controller = Robolectric.buildService(
            KorakaDynamicIslandService::class.java,
            Intent(context, KorakaDynamicIslandService::class.java).apply {
                action = KorakaDynamicIslandService.ACTION_SHOW
            }
        )
        controller.create().startCommand(0, 0)
        shadowOf(Looper.getMainLooper()).idle()

        val hideIntent = Intent(context, KorakaDynamicIslandService::class.java).apply {
            action = KorakaDynamicIslandService.ACTION_HIDE
        }
        controller.withIntent(hideIntent).startCommand(0, 0)
        controller.destroy()
        shadowOf(Looper.getMainLooper()).idle()
        KorakaPlaybackBridge.clearTrack()
    }
}
