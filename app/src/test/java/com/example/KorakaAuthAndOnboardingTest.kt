package com.example

import android.content.Context
import android.os.Looper
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.example.ui.auth.AMBIGUOUS_CANCEL_THRESHOLD_MS
import com.example.ui.auth.isGenuineUserCancel
import com.example.ui.auth.resolveCancellationMessage
import com.example.ui.auth.shouldAttemptAccountPickerFallback
import com.example.ui.auth.signInWithGoogleInteractive
import com.example.ui.components.KorakaSplashOverlay
import com.example.ui.screens.onboarding.WelcomeOnboardingScreen
import com.example.ui.theme.KorakaStrings
import com.example.ui.theme.KorakaTheme
import com.example.ui.theme.korakaStringsFor
import com.example.ui.viewmodel.AccountUiState
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h915dp-xxhdpi")
class KorakaAuthAndOnboardingTest {

    @get:Rule
    val composeRule = createComposeRule()

    // --- POSITIVE TESTS ---

    @Test
    fun onboarding_traversesAllFiveSteps_toNativeLoginScreen() {
        composeRule.setContent {
            KorakaTheme(languageCode = "id") {
                WelcomeOnboardingScreen(
                    selectedLanguageCode = "id",
                    selectedThemeMode = "Gelap",
                    selectedSurfaceStyle = "Obsidian",
                    selectedAccentPalette = "Koraka Sage",
                    accountState = AccountUiState(),
                    onLanguageSelect = {},
                    onThemeSelect = {},
                    onSurfaceSelect = {},
                    onAccentSelect = {},
                    onGoogleSignIn = {},
                    onComplete = {}
                )
            }
        }

        // Step 0 -> 1 -> 2 -> 3 -> 4 (Login)
        repeat(4) { stepIndex ->
            val btn = composeRule.onNodeWithTag("onboarding_next_btn")
            if (stepIndex == 2 || stepIndex == 3) {
                btn.performScrollTo()
            }
            btn.assertIsDisplayed().performClick()
            composeRule.mainClock.advanceTimeBy(400)
            composeRule.waitForIdle()
        }

        // Login step shows all 4 open unboxed editorial feature items and native Google Sign-In button
        composeRule.onNodeWithTag("login_item_cloud_sync").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("login_item_friends").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("login_item_poster").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("login_item_ai_music").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("onboarding_google_btn").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun loginScreen_googleButton_invokesNativeSignInCallback() {
        var clicked = 0
        composeRule.setContent {
            KorakaTheme(languageCode = "id") {
                WelcomeOnboardingScreen(
                    selectedLanguageCode = "id",
                    selectedThemeMode = "Gelap",
                    selectedSurfaceStyle = "Obsidian",
                    selectedAccentPalette = "Koraka Sage",
                    accountState = AccountUiState(),
                    initialStep = 4,
                    onLanguageSelect = {},
                    onThemeSelect = {},
                    onSurfaceSelect = {},
                    onAccentSelect = {},
                    onGoogleSignIn = { clicked++ },
                    onComplete = {}
                )
            }
        }

        composeRule.onNodeWithTag("onboarding_google_btn").performScrollTo().assertIsDisplayed().performClick()
        assertEquals(1, clicked)
    }

    @Test
    fun splashOverlay_tapInvokesOnFinishedCallback() {
        var finished = false
        composeRule.setContent {
            KorakaSplashOverlay(onFinished = { finished = true })
        }

        composeRule.onNodeWithTag("koraka_splash_overlay").performClick()
        composeRule.waitForIdle()
        assertTrue(finished)
    }

    // --- NEGATIVE TESTS ---

    @Test
    fun loginScreen_certificateError_neverExposesSha1OrManualWebButtons() {
        composeRule.setContent {
            KorakaTheme(languageCode = "id") {
                WelcomeOnboardingScreen(
                    selectedLanguageCode = "id",
                    selectedThemeMode = "Gelap",
                    selectedSurfaceStyle = "Obsidian",
                    selectedAccentPalette = "Koraka Sage",
                    accountState = AccountUiState(
                        isError = true,
                        syncMessage = "Layanan login Google sedang disiapkan. Silakan coba lagi beberapa saat."
                    ),
                    initialStep = 4,
                    onLanguageSelect = {},
                    onThemeSelect = {},
                    onSurfaceSelect = {},
                    onAccentSelect = {},
                    onGoogleSignIn = {},
                    onComplete = {}
                )
            }
        }

        composeRule.onNodeWithTag("login_error_message").performScrollTo().assertIsDisplayed()
        assertTrue(composeRule.onAllNodesWithTag("copy_sha1_btn").fetchSemanticsNodes().isEmpty())
        assertTrue(composeRule.onAllNodesWithTag("open_manual_web_auth_btn").fetchSemanticsNodes().isEmpty())
        assertTrue(composeRule.onAllNodesWithTag("onboarding_google_web_btn").fetchSemanticsNodes().isEmpty())
    }

    @Test
    fun loginScreen_whileAuthLoading_disablesGoogleButton() {
        var clicks = 0
        composeRule.setContent {
            KorakaTheme(languageCode = "id") {
                WelcomeOnboardingScreen(
                    selectedLanguageCode = "id",
                    selectedThemeMode = "Gelap",
                    selectedSurfaceStyle = "Obsidian",
                    selectedAccentPalette = "Koraka Sage",
                    accountState = AccountUiState(isAuthLoading = true),
                    initialStep = 4,
                    onLanguageSelect = {},
                    onThemeSelect = {},
                    onSurfaceSelect = {},
                    onAccentSelect = {},
                    onGoogleSignIn = { clicks++ },
                    onComplete = {}
                )
            }
        }

        composeRule.onNodeWithTag("onboarding_google_btn").performScrollTo().assertIsDisplayed().assertIsNotEnabled()
        assertEquals(0, clicks)
    }

    @Test
    fun loginScreen_errorWithNullOrBlankMessage_doesNotCrashOrShowErrorBanner() {
        composeRule.setContent {
            KorakaTheme(languageCode = "id") {
                WelcomeOnboardingScreen(
                    selectedLanguageCode = "id",
                    selectedThemeMode = "Gelap",
                    selectedSurfaceStyle = "Obsidian",
                    selectedAccentPalette = "Koraka Sage",
                    accountState = AccountUiState(isError = true, syncMessage = "   "),
                    initialStep = 4,
                    onLanguageSelect = {},
                    onThemeSelect = {},
                    onSurfaceSelect = {},
                    onAccentSelect = {},
                    onGoogleSignIn = {},
                    onComplete = {}
                )
            }
        }

        assertTrue(composeRule.onAllNodesWithTag("login_error_message").fetchSemanticsNodes().isEmpty())
    }

    @Test
    fun loginScreen_invalidThemeAndLanguageStrings_renderSafely() {
        composeRule.setContent {
            KorakaTheme(
                themeMode = "",
                surfaceStyle = "INVALID_SURFACE",
                accentPalette = "NO_SUCH_COLOR",
                languageCode = "zz_ZZ"
            ) {
                WelcomeOnboardingScreen(
                    selectedLanguageCode = "zz_ZZ",
                    selectedThemeMode = "",
                    selectedSurfaceStyle = "INVALID_SURFACE",
                    selectedAccentPalette = "NO_SUCH_COLOR",
                    accountState = AccountUiState(),
                    initialStep = 99, // out-of-bounds clamped to 4
                    onLanguageSelect = {},
                    onThemeSelect = {},
                    onSurfaceSelect = {},
                    onAccentSelect = {},
                    onGoogleSignIn = {},
                    onComplete = {}
                )
            }
        }

        composeRule.onNodeWithTag("onboarding_google_btn").performScrollTo().assertIsDisplayed()
        shadowOf(Looper.getMainLooper()).idle()
    }

    @Test
    fun signInWithGoogleInteractive_withNonActivityContext_returnsFailure() = runTest {
        val appContext = ApplicationProvider.getApplicationContext<Context>()
        val result = signInWithGoogleInteractive(appContext)
        assertFalse(result.isSuccess)
        assertTrue(result.isFailure)
        assertTrue(!result.exceptionOrNull()?.message.isNullOrBlank())
    }

    @Test
    fun korakaStrings_missingKey_fallsBackToEnglishSafelyWithoutCrashing() {
        val empty = KorakaStrings(emptyMap())
        assertEquals("Continue with Google", empty.onboardingGoogleBtn)
        val fallback = korakaStringsFor("unknown_lang_code")
        assertTrue(fallback.onboardingGoogleBtn.isNotBlank())
    }

    @Test
    fun loginScreen_backButtonAtStepFour_returnsToPermissionsStep() {
        composeRule.setContent {
            KorakaTheme(languageCode = "id") {
                WelcomeOnboardingScreen(
                    selectedLanguageCode = "id",
                    selectedThemeMode = "Gelap",
                    selectedSurfaceStyle = "Obsidian",
                    selectedAccentPalette = "Koraka Sage",
                    accountState = AccountUiState(),
                    initialStep = 4,
                    onLanguageSelect = {},
                    onThemeSelect = {},
                    onSurfaceSelect = {},
                    onAccentSelect = {},
                    onGoogleSignIn = {},
                    onComplete = {}
                )
            }
        }

        composeRule.onNodeWithTag("onboarding_back_btn").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        assertTrue(composeRule.onAllNodesWithTag("onboarding_google_btn").fetchSemanticsNodes().isEmpty())
    }

    @Test
    fun authCancellationClassifier_distinguishesReauthAndSystemErrorsFromUserDismiss() {
        // Genuine user dismissals
        assertTrue(isGenuineUserCancel(""))
        assertTrue(isGenuineUserCancel("activity is cancelled by the user."))
        assertTrue(isGenuineUserCancel("Sign-in canceled by user"))

        // Play Services reauth/system errors falsely wrapped in cancellation
        assertFalse(isGenuineUserCancel("[16] Account reauth failed."))
        assertFalse(isGenuineUserCancel("DEVELOPER_ERROR 10: certificate hash mismatch"))
        assertFalse(isGenuineUserCancel("Error 28444 getting credential"))
        assertFalse(isGenuineUserCancel("Network timeout while exchanging token"))
    }

    @Test
    fun cancellationMessageAndFallback_handleLoadingAbortAndPreventInfiniteLoop() {
        // Quick dismiss keeps concise cancellation text
        assertEquals("Login dibatalkan.", resolveCancellationMessage("activity is cancelled by the user.", 250L))

        // Sheet closing after loading spinner does not mislead user with "Login dibatalkan."
        val afterLoadingMsg = resolveCancellationMessage(
            "activity is cancelled by the user.",
            AMBIGUOUS_CANCEL_THRESHOLD_MS + 400L,
            "AA:BB:CC:DD"
        )
        assertFalse(afterLoadingMsg == "Login dibatalkan.")
        assertTrue(afterLoadingMsg.contains("SHA-1"))
        assertTrue(afterLoadingMsg.contains("AA:BB:CC:DD"))

        // Explicit errors always map accurately regardless of duration
        val reauthMsg = resolveCancellationMessage("[16] Account reauth failed.", 120L)
        assertTrue(reauthMsg.contains("disegarkan"))

        // Fallback allowed once for system/reauth errors, never on genuine cancel or second attempt
        assertTrue(shouldAttemptAccountPickerFallback("[16] Account reauth failed.", hasTriedFallback = false))
        assertFalse(shouldAttemptAccountPickerFallback("[16] Account reauth failed.", hasTriedFallback = true))
        assertFalse(shouldAttemptAccountPickerFallback("activity is cancelled by the user.", hasTriedFallback = false))
        assertFalse(shouldAttemptAccountPickerFallback("", hasTriedFallback = false))
    }

    @Test
    fun loginScreen_skipButton_invokesOnCompleteToListenImmediately() {
        var entered = 0
        composeRule.setContent {
            KorakaTheme(languageCode = "id") {
                WelcomeOnboardingScreen(
                    selectedLanguageCode = "id",
                    selectedThemeMode = "Gelap",
                    selectedSurfaceStyle = "Obsidian",
                    selectedAccentPalette = "Koraka Sage",
                    accountState = AccountUiState(
                        isError = true,
                        syncMessage = "Gagal memverifikasi akun Google setelah dipilih."
                    ),
                    initialStep = 4,
                    onLanguageSelect = {},
                    onThemeSelect = {},
                    onSurfaceSelect = {},
                    onAccentSelect = {},
                    onGoogleSignIn = {},
                    onComplete = { entered++ }
                )
            }
        }

        composeRule.onNodeWithTag("onboarding_skip_login_btn").performScrollTo().assertIsDisplayed().performClick()
        assertEquals(1, entered)
    }
}
