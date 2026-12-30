package com.example.ui.screens.onboarding

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.ui.auth.KORAKA_COUNTRY_CODES
import com.example.ui.auth.KorakaCountryCode
import com.example.ui.theme.KorakaSurfaceStyle
import com.example.ui.theme.LocalKorakaSurfaceStyle
import kotlinx.coroutines.delay
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.auth.KorakaAuthValidation
import com.example.ui.components.KorakaLegalDialog
import com.example.ui.components.KorakaLegalDoc
import com.example.ui.components.korakaFloatingHover
import com.example.ui.components.korakaHoverScale
import com.example.ui.theme.DmSansFontFamily
import com.example.ui.theme.IbmPlexMonoFontFamily
import com.example.ui.theme.LocalIsKorakaDark
import com.example.ui.theme.LocalKorakaStrings
import com.example.ui.theme.SoraFontFamily
import com.example.ui.theme.supportedLanguages
import com.example.ui.viewmodel.AccountUiState

@Composable
fun WelcomeOnboardingScreen(
    selectedLanguageCode: String,
    selectedThemeMode: String,
    selectedSurfaceStyle: String,
    selectedAccentPalette: String,
    posterGlassEffect: Boolean = true,
    compactTrackDensity: Boolean = false,
    lyricsFontScale: String = "Normal",
    lyricSweepEffect: Boolean = true,
    dynamicIslandEnabled: Boolean = true,
    accountState: AccountUiState,
    onLanguageSelect: (String) -> Unit,
    onThemeSelect: (String) -> Unit,
    onSurfaceSelect: (String) -> Unit,
    onAccentSelect: (String) -> Unit,
    onPosterGlassChange: (Boolean) -> Unit = {},
    onCompactDensityChange: (Boolean) -> Unit = {},
    onLyricsFontScaleChange: (String) -> Unit = {},
    onLyricSweepChange: (Boolean) -> Unit = {},
    onDynamicIslandChange: (Boolean) -> Unit = {},
    onGoogleSignIn: () -> Unit,
    onEmailSignIn: (email: String, password: String) -> Unit = { _, _ -> },
    onEmailRegister: (email: String, password: String, confirmPassword: String) -> Unit = { _, _, _ -> },
    onSendPhoneOtp: (e164Phone: String, onCodeSent: (verificationId: String) -> Unit) -> Unit = { _, _ -> },
    onVerifyPhoneOtp: (verificationId: String, smsCode: String) -> Unit = { _, _ -> },
    onRequestPasswordReset: (email: String, onSuccess: () -> Unit) -> Unit = { _, _ -> },
    onVerifyEmailCode: (enteredCode: String, expectedCode: String, onVerifiedSuccess: () -> Unit) -> Unit = { _, _, _ -> },
    onCheckEmailVerifiedOnResume: (onVerified: () -> Unit) -> Unit = {},
    initialStep: Int = 0,
    onComplete: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val isDark = LocalIsKorakaDark.current
    val strings = LocalKorakaStrings.current
    val isIndo = strings.actionClose.equals("Tutup", ignoreCase = true)
    // 0: Welcome, 1: Language, 2: Appearance, 3: App Permissions, 4: Google Sign-In
    var step by remember(initialStep) { mutableIntStateOf(initialStep.coerceIn(0, 4)) }
    var awaitingEmailCode by remember { mutableStateOf(false) }
    var isEnteringApp by remember { mutableStateOf(false) }

    LaunchedEffect(isEnteringApp) {
        if (isEnteringApp) {
            delay(550L)
            onComplete()
        }
    }

    LaunchedEffect(accountState.user, step, awaitingEmailCode) {
        if (step == 4 && accountState.user != null && !awaitingEmailCode && !isEnteringApp) {
            isEnteringApp = true
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(cs.background)
    ) {
        KorakaOnboardingAmbientBackdrop(
            step = step,
            isDark = isDark,
            primary = cs.primary
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 22.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Balanced top header with optically centered 5-step indicator
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier.size(48.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (step > 0) {
                        IconButton(
                            onClick = { step -= 1 },
                            modifier = Modifier.testTag("onboarding_back_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ChevronLeft,
                                contentDescription = strings.actionBack,
                                tint = cs.onBackground,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(5) { idx ->
                        val active = idx == step
                        val done = idx < step
                        val barWidth by animateDpAsState(
                            targetValue = if (active) 28.dp else 8.dp,
                            animationSpec = tween(280, easing = FastOutSlowInEasing),
                            label = "step_pill_$idx"
                        )
                        Box(
                            modifier = Modifier
                                .height(4.dp)
                                .width(barWidth)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        active -> cs.primary
                                        done -> cs.primary.copy(alpha = 0.45f)
                                        else -> cs.outlineVariant.copy(alpha = 0.8f)
                                    }
                                )
                        )
                    }
                }

                Box(modifier = Modifier.size(48.dp))
            }

            AnimatedContent(
                targetState = step,
                transitionSpec = {
                    if (targetState > initialState) {
                        (slideInHorizontally(tween(280)) { it / 4 } + fadeIn(tween(240))) togetherWith
                            (slideOutHorizontally(tween(220)) { -it / 5 } + fadeOut(tween(180)))
                    } else {
                        (slideInHorizontally(tween(280)) { -it / 4 } + fadeIn(tween(240))) togetherWith
                            (slideOutHorizontally(tween(220)) { it / 5 } + fadeOut(tween(180)))
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clipToBounds(),
                label = "onboarding_step"
            ) { currentStep ->
                when (currentStep) {
                    0 -> FullscreenWelcomeStep(
                        tagline = strings.onboardingTagline,
                        subtitle = strings.onboardingSub,
                        ctaLabel = strings.actionNext,
                        onNext = { step = 1 }
                    )
                    1 -> FullscreenLanguageStep(
                        title = strings.onboardingLangTitle,
                        ctaLabel = strings.actionNext,
                        selectedCode = selectedLanguageCode,
                        onSelect = onLanguageSelect,
                        onNext = { step = 2 }
                    )
                    2 -> OnboardingAppearanceStep(
                        title = strings.onboardingLookTitle,
                        ctaLabel = strings.actionNext,
                        selectedTheme = selectedThemeMode,
                        selectedSurface = selectedSurfaceStyle,
                        selectedAccent = selectedAccentPalette,
                        posterGlassEffect = posterGlassEffect,
                        compactTrackDensity = compactTrackDensity,
                        lyricsFontScale = lyricsFontScale,
                        lyricSweepEffect = lyricSweepEffect,
                        dynamicIslandEnabled = dynamicIslandEnabled,
                        onThemeSelect = onThemeSelect,
                        onSurfaceSelect = onSurfaceSelect,
                        onAccentSelect = onAccentSelect,
                        onPosterGlassChange = onPosterGlassChange,
                        onCompactDensityChange = onCompactDensityChange,
                        onLyricsFontScaleChange = onLyricsFontScaleChange,
                        onLyricSweepChange = onLyricSweepChange,
                        onDynamicIslandChange = onDynamicIslandChange,
                        onNext = { step = 3 }
                    )
                    3 -> OnboardingPermissionsStep(
                        ctaLabel = strings.actionNext,
                        onNext = { step = 4 }
                    )
                    else -> FullscreenGoogleSignInStep(
                        accountState = accountState,
                        ctaEnterLabel = strings.onboardingSkipHome,
                        awaitingEmailCode = awaitingEmailCode,
                        onAwaitingEmailCodeChange = { awaitingEmailCode = it },
                        onGoogleSignIn = onGoogleSignIn,
                        onEmailSignIn = onEmailSignIn,
                        onEmailRegister = onEmailRegister,
                        onSendPhoneOtp = onSendPhoneOtp,
                        onVerifyPhoneOtp = onVerifyPhoneOtp,
                        onRequestPasswordReset = onRequestPasswordReset,
                        onVerifyEmailCode = onVerifyEmailCode,
                        onCheckEmailVerifiedOnResume = onCheckEmailVerifiedOnResume,
                        onEnterApp = { isEnteringApp = true },
                        onSkipNow = onComplete
                    )
                }
            }
        }

        // Smooth animated circular spinner overlay when finishing authentication / verification
        AnimatedVisibility(
            visible = isEnteringApp,
            enter = fadeIn(tween(220)),
            exit = fadeOut(tween(180))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(cs.background.copy(alpha = 0.92f)),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    CircularProgressIndicator(
                        color = cs.primary,
                        strokeWidth = 3.2.dp,
                        modifier = Modifier.size(44.dp)
                    )
                    Text(
                        text = if (isIndo) "Memasuki Koraka…" else "Entering Koraka…",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = SoraFontFamily,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = cs.onBackground
                    )
                }
            }
        }
    }
}

/**
 * Welcome Screen 1: Fullscreen atmospheric hero with large unboxed Koraka app icon.
 */
@Composable
private fun FullscreenWelcomeStep(
    tagline: String,
    subtitle: String,
    ctaLabel: String,
    onNext: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val strings = LocalKorakaStrings.current
    val breath = rememberInfiniteTransition(label = "welcome_logo_float")
    val iconScale by breath.animateFloat(
        initialValue = 0.98f,
        targetValue = 1.03f,
        animationSpec = infiniteRepeatable(tween(2800, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "icon_float"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 540.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(id = R.drawable.koraka_app_icon),
                contentDescription = "Koraka Logo",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(128.dp)
                    .scale(iconScale)
                    .clip(RoundedCornerShape(30.dp))
            )

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = "KORAKA",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = IbmPlexMonoFontFamily,
                    letterSpacing = 6.sp,
                    fontWeight = FontWeight.SemiBold
                ),
                color = cs.primary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = tagline,
                style = MaterialTheme.typography.displayMedium.copy(
                    fontFamily = SoraFontFamily,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 46.sp
                ),
                color = cs.onBackground,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontFamily = DmSansFontFamily,
                    lineHeight = 25.sp
                ),
                color = cs.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 10.dp)
            )

            Spacer(modifier = Modifier.height(34.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(18.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf(
                    strings.onboardingChipLyrics,
                    strings.onboardingChipSocial,
                    strings.onboardingChipStudio
                ).forEachIndexed { idx, label ->
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = DmSansFontFamily,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = cs.onBackground.copy(alpha = 0.85f),
                        maxLines = 1
                    )
                    if (idx < 2) {
                        Box(
                            modifier = Modifier
                                .size(4.dp)
                                .clip(CircleShape)
                                .background(cs.primary)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(44.dp))

            Button(
                onClick = onNext,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = cs.primary,
                    contentColor = cs.onPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("onboarding_next_btn")
            ) {
                Text(
                    text = ctaLabel,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = SoraFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp
                    )
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.Rounded.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

/**
 * Welcome Screen 2: Language selector sitting openly on the fullscreen ambient backdrop.
 */
@Composable
private fun FullscreenLanguageStep(
    title: String,
    ctaLabel: String,
    selectedCode: String,
    onSelect: (String) -> Unit,
    onNext: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val strings = LocalKorakaStrings.current
    var filter by remember { mutableStateOf("") }
    val list = remember(filter) {
        if (filter.isBlank()) supportedLanguages
        else supportedLanguages.filter {
            it.name.contains(filter, ignoreCase = true) ||
                it.nativeName.contains(filter, ignoreCase = true) ||
                it.country.contains(filter, ignoreCase = true)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp)
                .weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = strings.onboardingBadgeLanguage,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = IbmPlexMonoFontFamily,
                    letterSpacing = 3.sp
                ),
                color = cs.primary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontFamily = SoraFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = cs.onBackground,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(18.dp))

            OutlinedTextField(
                value = filter,
                onValueChange = { filter = it },
                placeholder = {
                    Text(
                        strings.settingsLanguageSearch,
                        color = cs.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = cs.onSurfaceVariant
                    )
                },
                singleLine = true,
                shape = CircleShape,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = cs.surfaceVariant.copy(alpha = 0.65f),
                    unfocusedContainerColor = cs.surfaceVariant.copy(alpha = 0.45f),
                    focusedBorderColor = cs.primary,
                    unfocusedBorderColor = cs.outlineVariant.copy(alpha = 0.55f)
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(14.dp))

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(bottom = 12.dp)
            ) {
                items(list, key = { it.code }) { lang ->
                    val isSelected = lang.code.equals(selectedCode, ignoreCase = true)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (isSelected) cs.primary.copy(alpha = 0.14f) else Color.Transparent)
                            .clickable { onSelect(lang.code) }
                            .padding(horizontal = 14.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = lang.flag, fontSize = 24.sp)
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = lang.nativeName,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = DmSansFontFamily,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold
                                ),
                                color = if (isSelected) cs.primary else cs.onBackground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = lang.country,
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = DmSansFontFamily),
                                color = cs.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (isSelected) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(cs.primary),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = cs.onPrimary,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                    }
                    HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.25f))
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Button(
            onClick = onNext,
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = cs.primary,
                contentColor = cs.onPrimary
            ),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp)
                .height(56.dp)
                .testTag("onboarding_next_btn")
        ) {
            Text(
                text = ctaLabel,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = SoraFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp
                )
            )
            Spacer(modifier = Modifier.width(8.dp))
            Icon(Icons.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
        }
        Spacer(modifier = Modifier.height(8.dp))
    }
}

private enum class KorakaLoginTab { GOOGLE, EMAIL, PHONE }

/**
 * Final Step — Compact Non-Scrollable Multi-Mode Auth Screen (Google | Email | HP).
 * Zero verticalScroll, zero anonymous sign-in: supports native Google Sign-In,
 * domain-allowlisted Email Login/Register with password confirmation & eye toggles,
 * and +62-normalized Phone OTP with resend cooldown.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FullscreenGoogleSignInStep(
    accountState: AccountUiState,
    ctaEnterLabel: String,
    awaitingEmailCode: Boolean,
    onAwaitingEmailCodeChange: (Boolean) -> Unit,
    onGoogleSignIn: () -> Unit,
    onEmailSignIn: (email: String, password: String) -> Unit,
    onEmailRegister: (email: String, password: String, confirmPassword: String) -> Unit,
    onSendPhoneOtp: (e164Phone: String, onCodeSent: (verificationId: String) -> Unit) -> Unit,
    onVerifyPhoneOtp: (verificationId: String, smsCode: String) -> Unit,
    onRequestPasswordReset: (email: String, onSuccess: () -> Unit) -> Unit,
    onVerifyEmailCode: (enteredCode: String, expectedCode: String, onVerifiedSuccess: () -> Unit) -> Unit,
    onCheckEmailVerifiedOnResume: (onVerified: () -> Unit) -> Unit,
    onEnterApp: () -> Unit,
    onSkipNow: () -> Unit = onEnterApp
) {
    val cs = MaterialTheme.colorScheme
    val strings = LocalKorakaStrings.current
    val isDark = LocalIsKorakaDark.current
    val isLiquidGlass = LocalKorakaSurfaceStyle.current == KorakaSurfaceStyle.LIQUID_GLASS
    val isIndo = strings.actionClose.equals("Tutup", ignoreCase = true)
    val user = accountState.user
    var activeLegalDoc by remember { mutableStateOf<KorakaLegalDoc?>(null) }

    var selectedTab by remember { mutableStateOf(KorakaLoginTab.GOOGLE) }

    // Email auth states
    var isRegisterMode by remember { mutableStateOf(false) }
    var emailInput by remember { mutableStateOf("") }
    var passwordInput by remember { mutableStateOf("") }
    var confirmPasswordInput by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var showConfirmPassword by remember { mutableStateOf(false) }
    var localEmailError by remember { mutableStateOf<String?>(null) }
    var emailCooldownSec by remember { mutableIntStateOf(0) }
    var expectedVerifyCode by remember { mutableStateOf(KorakaAuthValidation.generateVerificationCode7()) }
    var verifyCodeInput by remember { mutableStateOf("") }
    var showForgotPasswordDialog by remember { mutableStateOf(false) }
    var forgotEmailInput by remember { mutableStateOf("") }
    var awaitingPasswordResetReturn by remember { mutableStateOf(false) }

    // Phone OTP + Country Code Picker states
    var selectedCountry by remember { mutableStateOf(KORAKA_COUNTRY_CODES.first()) }
    var showCountrySheet by remember { mutableStateOf(false) }
    var countryQuery by remember { mutableStateOf("") }
    var phoneInput by remember { mutableStateOf("") }
    var otpInput by remember { mutableStateOf("") }
    var verificationId by remember { mutableStateOf<String?>(null) }
    var localPhoneError by remember { mutableStateOf<String?>(null) }
    var otpCooldownSec by remember { mutableIntStateOf(0) }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, awaitingEmailCode, awaitingPasswordResetReturn, emailInput, passwordInput) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                if (awaitingEmailCode) {
                    onCheckEmailVerifiedOnResume {
                        onAwaitingEmailCodeChange(false)
                        onEnterApp()
                    }
                } else if (awaitingPasswordResetReturn && emailInput.isNotBlank() && passwordInput.length >= 6) {
                    awaitingPasswordResetReturn = false
                    onEmailSignIn(emailInput.trim(), passwordInput)
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(emailCooldownSec) {
        if (emailCooldownSec > 0) {
            delay(1000L)
            emailCooldownSec -= 1
        }
    }
    LaunchedEffect(otpCooldownSec) {
        if (otpCooldownSec > 0) {
            delay(1000L)
            otpCooldownSec -= 1
        }
    }

    val waveTransition = rememberInfiniteTransition(label = "login_open_wave")
    val wavePhase by waveTransition.animateFloat(
        initialValue = 0f,
        targetValue = (Math.PI * 2).toFloat(),
        animationSpec = infiniteRepeatable(tween(2600, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "wave_phase"
    )

    // High-contrast surface colors tailored for Liquid Glass dark & light modes
    val glassTrackBg = when {
        isLiquidGlass && isDark -> Color(0xFF1A1E24).copy(alpha = 0.92f)
        isLiquidGlass -> Color.White.copy(alpha = 0.94f)
        else -> cs.surfaceVariant.copy(alpha = 0.72f)
    }
    val glassBorderColor = when {
        isLiquidGlass && isDark -> Color.White.copy(alpha = 0.24f)
        isLiquidGlass -> Color(0xFF1C2026).copy(alpha = 0.16f)
        else -> cs.outlineVariant.copy(alpha = 0.6f)
    }
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = cs.primary,
        unfocusedBorderColor = if (isLiquidGlass) glassBorderColor else cs.outlineVariant,
        focusedTextColor = cs.onBackground,
        unfocusedTextColor = cs.onBackground,
        focusedLabelColor = cs.primary,
        unfocusedLabelColor = cs.onSurface.copy(alpha = 0.78f),
        focusedContainerColor = if (isLiquidGlass) glassTrackBg.copy(alpha = 0.78f) else Color.Transparent,
        unfocusedContainerColor = if (isLiquidGlass) glassTrackBg.copy(alpha = 0.64f) else Color.Transparent
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 4.dp, bottom = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 480.dp)
                .padding(horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Compact Header: floating official logo + title
            Image(
                painter = painterResource(id = R.drawable.koraka_app_icon),
                contentDescription = "Koraka Logo",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(56.dp)
                    .korakaFloatingHover(amplitude = 2.dp, durationMs = 3100)
                    .clip(RoundedCornerShape(16.dp))
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = strings.onboardingGoogleTitle,
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontFamily = SoraFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = cs.onBackground,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = if (isIndo) {
                    "Favorit, lirik & teman tersinkron otomatis."
                } else {
                    "Favorites, lyrics & friends stay synced."
                },
                style = MaterialTheme.typography.bodySmall.copy(fontFamily = DmSansFontFamily),
                color = cs.onSurface.copy(alpha = 0.78f),
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Compact 3-tab Auth Mode Switcher (Google | Email | HP)
            if (user == null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(glassTrackBg)
                        .border(0.9.dp, glassBorderColor, RoundedCornerShape(14.dp))
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    val tabs = listOf(
                        Triple(KorakaLoginTab.GOOGLE, "Google", Icons.Rounded.AccountCircle),
                        Triple(KorakaLoginTab.EMAIL, "Email", Icons.Rounded.Email),
                        Triple(KorakaLoginTab.PHONE, if (isIndo) "HP" else "Phone", Icons.Rounded.PhoneAndroid)
                    )
                    tabs.forEach { (tab, label, icon) ->
                        val active = selectedTab == tab
                        Surface(
                            color = if (active) cs.primary else Color.Transparent,
                            shape = RoundedCornerShape(11.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(11.dp))
                                .clickable {
                                    selectedTab = tab
                                    localEmailError = null
                                    localPhoneError = null
                                }
                                .testTag("login_tab_${tab.name.lowercase()}")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxSize(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = label,
                                    tint = if (active) cs.onPrimary else cs.onSurface.copy(alpha = 0.86f),
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (active) cs.onPrimary else cs.onSurface.copy(alpha = 0.86f),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
            }

            if (user != null && awaitingEmailCode) {
                // 7-char uppercase alphanumeric Email Verification Code Card (e.g., B62AK78)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(glassTrackBg)
                        .border(1.dp, cs.primary.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Rounded.VerifiedUser,
                        contentDescription = null,
                        tint = cs.primary,
                        modifier = Modifier.size(30.dp)
                    )
                    Text(
                        text = if (isIndo) "Masukkan Kode Verifikasi 7 Karakter" else "Enter 7-Character Verification Code",
                        style = MaterialTheme.typography.titleMedium.copy(fontFamily = SoraFontFamily, fontWeight = FontWeight.Bold),
                        color = cs.onBackground,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = if (isIndo) {
                            "Email verifikasi telah dikirim ke ${user.email.orEmpty()}. Masukkan kode 7 huruf kapital & angka (cth: B62AK78), atau klik konfirmasi di emailmu agar terbaca otomatis."
                        } else {
                            "Verification email sent to ${user.email.orEmpty()}. Enter the 7-char uppercase alphanumeric code (e.g. B62AK78), or tap verify in your inbox."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.onSurface.copy(alpha = 0.8f),
                        textAlign = TextAlign.Center
                    )
                    OutlinedTextField(
                        value = verifyCodeInput,
                        onValueChange = { verifyCodeInput = KorakaAuthValidation.normalizeVerificationCode7(it) },
                        label = { Text(if (isIndo) "Kode Verifikasi (7 karakter)" else "7-char Verification Code") },
                        placeholder = { Text("B62AK78") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                        colors = fieldColors,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("login_email_verify_code_input")
                    )
                    Button(
                        onClick = {
                            onVerifyEmailCode(verifyCodeInput, expectedVerifyCode) {
                                onAwaitingEmailCodeChange(false)
                                onEnterApp()
                            }
                        },
                        enabled = !accountState.isAuthLoading && verifyCodeInput.length == 7,
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = cs.primary, contentColor = cs.onPrimary),
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("login_verify_email_code_btn")
                    ) {
                        if (accountState.isAuthLoading) {
                            CircularProgressIndicator(color = cs.onPrimary, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                        } else {
                            Text(if (isIndo) "Verifikasi & Masuk" else "Verify & Enter", fontWeight = FontWeight.Bold)
                        }
                    }
                    TextButton(
                        onClick = {
                            onCheckEmailVerifiedOnResume {
                                onAwaitingEmailCodeChange(false)
                                onEnterApp()
                            }
                        },
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text(
                            text = if (isIndo) "Sudah klik verifikasi di email? Cek otomatis" else "Already verified via email? Check now",
                            color = cs.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            } else if (user != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (user.photoUrl != null) {
                        AsyncImage(
                            model = user.photoUrl,
                            contentDescription = user.displayName,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.size(46.dp).clip(CircleShape)
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(cs.primary.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.AccountCircle, contentDescription = null, tint = cs.primary)
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = KorakaAuthValidation.resolveAccountDisplayName(
                                user = user,
                                fallback = strings.settingsAccount
                            ),
                            style = MaterialTheme.typography.titleSmall.copy(fontFamily = SoraFontFamily, fontWeight = FontWeight.SemiBold),
                            color = cs.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = user.email ?: user.phoneNumber.orEmpty(),
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = DmSansFontFamily),
                            color = cs.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Icon(Icons.Rounded.Check, contentDescription = null, tint = cs.primary)
                }
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = onEnterApp,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = cs.primary, contentColor = cs.onPrimary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("onboarding_google_btn")
                ) {
                    Text(ctaEnterLabel, fontWeight = FontWeight.SemiBold)
                }
            } else {
                when (selectedTab) {
                    KorakaLoginTab.GOOGLE -> {
                        // Ambient soundwave + clean open 2x2 feature index
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(20.dp),
                            horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val barCount = 17
                            repeat(barCount) { idx ->
                                val centerDist = kotlin.math.abs(idx - (barCount - 1) / 2f) / ((barCount - 1) / 2f)
                                val envelope = (1f - centerDist * 0.72f).coerceIn(0.24f, 1f)
                                val wave = 0.5f + 0.5f * kotlin.math.sin(wavePhase + idx * 0.55f)
                                val barHeight = (4f + 14f * envelope * wave).dp
                                Box(
                                    modifier = Modifier
                                        .width(2.5.dp)
                                        .height(barHeight)
                                        .clip(CircleShape)
                                        .background(cs.primary.copy(alpha = (0.24f + 0.56f * envelope * wave).coerceIn(0.18f, 0.85f)))
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.25f))
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            OpenFeatureItem(
                                icon = Icons.Rounded.CloudDone,
                                title = "Cloud Sync",
                                caption = if (isIndo) "Otomatis & aman" else "Auto & secure",
                                testTag = "login_item_cloud_sync",
                                modifier = Modifier.weight(1f)
                            )
                            OpenFeatureItem(
                                icon = Icons.Rounded.Forum,
                                title = if (isIndo) "Teman & Streak" else "Friends & Streak",
                                caption = if (isIndo) "Chat & berbagi lagu" else "Chat & share songs",
                                testTag = "login_item_friends",
                                modifier = Modifier.weight(1f)
                            )
                        }
                        HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.2f))
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            OpenFeatureItem(
                                icon = Icons.Rounded.Palette,
                                title = "Studio Poster",
                                caption = if (isIndo) "Kartu lirik estetik" else "Editorial lyric cards",
                                testTag = "login_item_poster",
                                modifier = Modifier.weight(1f)
                            )
                            OpenFeatureItem(
                                icon = Icons.Rounded.AutoAwesome,
                                title = if (isIndo) "AI Musik" else "AI Music",
                                caption = if (isIndo) "Kurasi sesuai mood" else "Mood-based picks",
                                testTag = "login_item_ai_music",
                                modifier = Modifier.weight(1f)
                            )
                        }
                        HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.25f))
                        Spacer(modifier = Modifier.height(18.dp))

                        Surface(
                            onClick = onGoogleSignIn,
                            enabled = !accountState.isAuthLoading,
                            color = Color.White,
                            shape = CircleShape,
                            border = BorderStroke(1.dp, if (isDark) Color.White.copy(alpha = 0.22f) else Color(0xFFDADCE0)),
                            shadowElevation = if (isDark) 2.dp else 4.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .korakaHoverScale(hoverScale = 1.02f, liftOffset = 2.dp)
                                .testTag("onboarding_google_btn")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (accountState.isAuthLoading) {
                                    CircularProgressIndicator(color = Color(0xFF1F1F1F), strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(strings.onboardingConnecting, color = Color(0xFF1F1F1F), fontWeight = FontWeight.SemiBold)
                                } else {
                                    GoogleGLogo(size = 20.dp)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(strings.onboardingGoogleBtn, color = Color(0xFF1F1F1F), fontWeight = FontWeight.SemiBold, maxLines = 1)
                                }
                            }
                        }
                    }

                    KorakaLoginTab.EMAIL -> {
                        // Login / Register pill toggle with strong contrast on Liquid Glass
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                color = if (!isRegisterMode) cs.primary else glassTrackBg,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(0.9.dp, if (!isRegisterMode) cs.primary else glassBorderColor),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        isRegisterMode = false
                                        localEmailError = null
                                    }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = if (isIndo) "Masuk" else "Sign In",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (!isRegisterMode) cs.onPrimary else cs.onSurface,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Surface(
                                color = if (isRegisterMode) cs.primary else glassTrackBg,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(0.9.dp, if (isRegisterMode) cs.primary else glassBorderColor),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        isRegisterMode = true
                                        localEmailError = null
                                    }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = if (isIndo) "Daftar" else "Register",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (isRegisterMode) cs.onPrimary else cs.onSurface,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = emailInput,
                            onValueChange = {
                                emailInput = it
                                localEmailError = if (it.isNotBlank()) KorakaAuthValidation.validateEmailError(it, isIndo) else null
                            },
                            label = { Text(if (isIndo) "Email resmi (@gmail.com, dll.)" else "Email (@gmail.com, etc.)") },
                            singleLine = true,
                            isError = localEmailError != null && emailInput.isNotBlank(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            trailingIcon = {
                                if (emailInput.isNotEmpty()) {
                                    IconButton(onClick = {
                                        emailInput = ""
                                        localEmailError = null
                                    }) {
                                        Icon(Icons.Rounded.Close, contentDescription = "Hapus email", modifier = Modifier.size(18.dp))
                                    }
                                }
                            },
                            colors = fieldColors,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().testTag("login_email_input")
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = passwordInput,
                            onValueChange = { passwordInput = it },
                            label = { Text(if (isIndo) "Kata sandi (min. 6 karakter)" else "Password (min 6 chars)") },
                            singleLine = true,
                            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            trailingIcon = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (passwordInput.isNotEmpty()) {
                                        IconButton(onClick = { passwordInput = "" }) {
                                            Icon(Icons.Rounded.Close, contentDescription = "Hapus sandi", modifier = Modifier.size(18.dp))
                                        }
                                    }
                                    IconButton(onClick = { showPassword = !showPassword }) {
                                        Icon(
                                            imageVector = if (showPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                            contentDescription = if (showPassword) "Sembunyikan sandi" else "Lihat sandi",
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            },
                            colors = fieldColors,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().testTag("login_password_input")
                        )

                        if (!isRegisterMode) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                TextButton(
                                    onClick = {
                                        forgotEmailInput = emailInput
                                        showForgotPasswordDialog = true
                                    },
                                    modifier = Modifier.height(48.dp).testTag("login_forgot_password_btn")
                                ) {
                                    Text(
                                        text = if (isIndo) "Lupa Password?" else "Forgot Password?",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = cs.primary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        } else {
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = confirmPasswordInput,
                                onValueChange = { confirmPasswordInput = it },
                                label = { Text(if (isIndo) "Ulangi kata sandi" else "Confirm password") },
                                singleLine = true,
                                visualTransformation = if (showConfirmPassword) VisualTransformation.None else PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                trailingIcon = {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        if (confirmPasswordInput.isNotEmpty()) {
                                            IconButton(onClick = { confirmPasswordInput = "" }) {
                                                Icon(Icons.Rounded.Close, contentDescription = "Hapus konfirmasi", modifier = Modifier.size(18.dp))
                                            }
                                        }
                                        IconButton(onClick = { showConfirmPassword = !showConfirmPassword }) {
                                            Icon(
                                                imageVector = if (showConfirmPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                                contentDescription = if (showConfirmPassword) "Sembunyikan" else "Lihat",
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                },
                                colors = fieldColors,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().testTag("login_confirm_password_input")
                            )
                        }

                        localEmailError?.let { err ->
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(err, style = MaterialTheme.typography.labelSmall, color = cs.error, textAlign = TextAlign.Center)
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = {
                                val err = KorakaAuthValidation.validateEmailError(emailInput, isIndo)
                                    ?: if (isRegisterMode) {
                                        KorakaAuthValidation.validatePasswordForRegister(passwordInput, confirmPasswordInput, isIndo)
                                    } else {
                                        KorakaAuthValidation.validatePasswordForLogin(passwordInput, isIndo)
                                    }
                                if (err != null) {
                                    localEmailError = err
                                } else {
                                    localEmailError = null
                                    emailCooldownSec = 3
                                    if (isRegisterMode) {
                                        expectedVerifyCode = KorakaAuthValidation.generateVerificationCode7()
                                        verifyCodeInput = ""
                                        onAwaitingEmailCodeChange(true)
                                        onEmailRegister(emailInput.trim(), passwordInput, confirmPasswordInput)
                                    } else {
                                        onAwaitingEmailCodeChange(false)
                                        onEmailSignIn(emailInput.trim(), passwordInput)
                                    }
                                }
                            },
                            enabled = !accountState.isAuthLoading && emailCooldownSec == 0,
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(containerColor = cs.primary, contentColor = cs.onPrimary),
                            modifier = Modifier.fillMaxWidth().height(52.dp).testTag("login_email_submit_btn")
                        ) {
                            when {
                                accountState.isAuthLoading -> CircularProgressIndicator(color = cs.onPrimary, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                                emailCooldownSec > 0 -> Text(if (isIndo) "Tunggu ${emailCooldownSec}d…" else "Wait ${emailCooldownSec}s…")
                                isRegisterMode -> Text(if (isIndo) "Daftar & Kirim Verifikasi" else "Register & Verify", fontWeight = FontWeight.Bold)
                                else -> Text(if (isIndo) "Masuk dengan Email" else "Sign In with Email", fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    KorakaLoginTab.PHONE -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                color = glassTrackBg,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, glassBorderColor),
                                modifier = Modifier
                                    .height(56.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        countryQuery = ""
                                        showCountrySheet = true
                                    }
                                    .testTag("login_country_picker_btn")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(selectedCountry.flag, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        text = selectedCountry.dialCode,
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = cs.onSurface
                                    )
                                    Icon(
                                        imageVector = Icons.Rounded.KeyboardArrowDown,
                                        contentDescription = "Pilih kode negara",
                                        tint = cs.onSurfaceVariant,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }

                            OutlinedTextField(
                                value = phoneInput,
                                onValueChange = {
                                    phoneInput = it
                                    localPhoneError = null
                                },
                                label = { Text(if (isIndo) "Nomor HP (0812…)" else "Phone number") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                trailingIcon = {
                                    if (phoneInput.isNotEmpty()) {
                                        IconButton(onClick = {
                                            phoneInput = ""
                                            localPhoneError = null
                                        }) {
                                            Icon(Icons.Rounded.Close, contentDescription = "Hapus nomor", modifier = Modifier.size(18.dp))
                                        }
                                    }
                                },
                                colors = fieldColors,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f).testTag("login_phone_input")
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = {
                                val normalized = KorakaAuthValidation.normalizePhoneNumber(phoneInput, selectedCountry.dialCode)
                                if (normalized == null) {
                                    localPhoneError = if (isIndo) "Format nomor HP tidak valid." else "Invalid phone number format."
                                } else {
                                    localPhoneError = null
                                    otpCooldownSec = 30
                                    onSendPhoneOtp(normalized) { vId -> verificationId = vId }
                                }
                            },
                            enabled = !accountState.isAuthLoading && otpCooldownSec == 0,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = cs.primaryContainer, contentColor = cs.onPrimaryContainer),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("login_send_otp_btn")
                        ) {
                            Text(
                                text = when {
                                    otpCooldownSec > 0 -> if (isIndo) "Kirim Ulang (${otpCooldownSec}d)" else "Resend (${otpCooldownSec}s)"
                                    verificationId != null -> if (isIndo) "Kirim Ulang Kode OTP" else "Resend OTP Code"
                                    else -> if (isIndo) "Kirim Kode OTP" else "Send OTP Code"
                                },
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = otpInput,
                            onValueChange = { if (it.length <= 6 && it.all(Char::isDigit)) otpInput = it },
                            label = { Text(if (isIndo) "Kode OTP 6 digit" else "6-digit OTP code") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = fieldColors,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().testTag("login_otp_input")
                        )
                        localPhoneError?.let { err ->
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(err, style = MaterialTheme.typography.labelSmall, color = cs.error, textAlign = TextAlign.Center)
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = {
                                val vid = verificationId
                                when {
                                    vid.isNullOrBlank() -> localPhoneError = if (isIndo) "Kirim kode OTP terlebih dahulu." else "Request an OTP code first."
                                    !KorakaAuthValidation.isValidOtpCode(otpInput) -> localPhoneError = if (isIndo) "Masukkan 6 digit angka OTP." else "Enter the 6-digit OTP code."
                                    else -> {
                                        localPhoneError = null
                                        onVerifyPhoneOtp(vid, otpInput)
                                    }
                                }
                            },
                            enabled = !accountState.isAuthLoading,
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(containerColor = cs.primary, contentColor = cs.onPrimary),
                            modifier = Modifier.fillMaxWidth().height(52.dp).testTag("login_verify_otp_btn")
                        ) {
                            if (accountState.isAuthLoading) {
                                CircularProgressIndicator(color = cs.onPrimary, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                            } else {
                                Text(if (isIndo) "Verifikasi & Masuk" else "Verify & Sign In", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))
                TextButton(
                    onClick = onSkipNow,
                    modifier = Modifier.height(48.dp).testTag("onboarding_skip_login_btn")
                ) {
                    Text(
                        text = if (isIndo) "Nanti dulu, dengarkan musik" else "Skip for now, listen to music",
                        style = MaterialTheme.typography.labelLarge.copy(fontFamily = DmSansFontFamily, fontWeight = FontWeight.Medium),
                        color = cs.onSurface.copy(alpha = 0.85f)
                    )
                }
            }

            if (!accountState.syncMessage.isNullOrBlank() && (accountState.isError || selectedTab != KorakaLoginTab.GOOGLE)) {
                SelectionContainer {
                    Text(
                        text = accountState.syncMessage,
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = DmSansFontFamily),
                        color = if (accountState.isError) cs.error else cs.primary,
                        textAlign = TextAlign.Center,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                            .testTag("login_error_message")
                    )
                }
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(top = 4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = null,
                    tint = cs.onSurfaceVariant.copy(alpha = 0.72f),
                    modifier = Modifier.size(12.dp)
                )
                Text(
                    text = if (isIndo) "Dilindungi Firebase Authentication" else "Secured by Firebase Authentication",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = DmSansFontFamily),
                    color = cs.onSurfaceVariant.copy(alpha = 0.85f),
                    maxLines = 1
                )
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.onboardingPrivacyLink,
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = DmSansFontFamily),
                    color = cs.onSurfaceVariant,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable { activeLegalDoc = KorakaLegalDoc.PRIVACY_POLICY }
                        .padding(horizontal = 6.dp, vertical = 10.dp)
                        .testTag("onboarding_privacy_link")
                )
                Text("·", style = MaterialTheme.typography.labelSmall, color = cs.outline)
                Text(
                    text = strings.onboardingTermsLink,
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = DmSansFontFamily),
                    color = cs.onSurfaceVariant,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable { activeLegalDoc = KorakaLegalDoc.TERMS_OF_SERVICE }
                        .padding(horizontal = 6.dp, vertical = 10.dp)
                        .testTag("onboarding_terms_link")
                )
            }
        }
    }

    activeLegalDoc?.let { doc ->
        KorakaLegalDialog(doc = doc, onDismiss = { activeLegalDoc = null })
    }

    if (showForgotPasswordDialog) {
        AlertDialog(
            onDismissRequest = { showForgotPasswordDialog = false },
            title = {
                Text(
                    text = if (isIndo) "Lupa Kata Sandi" else "Reset Password",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (isIndo) {
                            "Masukkan email akunmu. Kami akan mengirimkan instruksi pemulihan langsung ke kotak masuk tanpa menampilkan tautan di sini."
                        } else {
                            "Enter your account email. We will send recovery instructions directly to your inbox."
                        },
                        style = MaterialTheme.typography.bodySmall
                    )
                    OutlinedTextField(
                        value = forgotEmailInput,
                        onValueChange = { forgotEmailInput = it },
                        label = { Text("Email") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        modifier = Modifier.fillMaxWidth().testTag("forgot_password_email_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val clean = forgotEmailInput.trim()
                        if (KorakaAuthValidation.validateEmailError(clean, isIndo) == null) {
                            awaitingPasswordResetReturn = true
                            onRequestPasswordReset(clean) {
                                showForgotPasswordDialog = false
                            }
                        } else {
                            localEmailError = KorakaAuthValidation.validateEmailError(clean, isIndo)
                            showForgotPasswordDialog = false
                        }
                    }
                ) {
                    Text(if (isIndo) "Kirim Reset" else "Send Reset")
                }
            },
            dismissButton = {
                TextButton(onClick = { showForgotPasswordDialog = false }) {
                    Text(strings.actionClose)
                }
            }
        )
    }

    if (showCountrySheet) {
        val filteredCountries = remember(countryQuery) {
            val q = countryQuery.trim().lowercase()
            if (q.isEmpty()) KORAKA_COUNTRY_CODES
            else KORAKA_COUNTRY_CODES.filter {
                it.name.lowercase().contains(q) ||
                    it.dialCode.contains(q) ||
                    it.iso.lowercase().contains(q)
            }
        }
        ModalBottomSheet(
            onDismissRequest = { showCountrySheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = cs.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = if (isIndo) "Pilih Kode Negara" else "Select Country Code",
                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = SoraFontFamily, fontWeight = FontWeight.Bold),
                    color = cs.onSurface
                )
                OutlinedTextField(
                    value = countryQuery,
                    onValueChange = { countryQuery = it },
                    placeholder = { Text(if (isIndo) "Cari negara atau +kode…" else "Search country or +code…") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("country_search_input")
                )
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(340.dp)
                        .testTag("country_picker_sheet")
                ) {
                    items(filteredCountries, key = { "${it.iso}_${it.dialCode}" }) { country ->
                        val isChosen = country.iso == selectedCountry.iso && country.dialCode == selectedCountry.dialCode
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isChosen) cs.primary.copy(alpha = 0.14f) else Color.Transparent)
                                .clickable {
                                    selectedCountry = country
                                    showCountrySheet = false
                                }
                                .padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(country.flag, style = MaterialTheme.typography.titleLarge)
                            Text(
                                text = country.name,
                                style = MaterialTheme.typography.bodyMedium,
                                color = cs.onSurface,
                                fontWeight = if (isChosen) FontWeight.Bold else FontWeight.Medium,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = country.dialCode,
                                style = MaterialTheme.typography.labelLarge,
                                color = cs.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.3f))
                    }
                }
            }
        }
    }
}

@Composable
private fun OpenFeatureItem(
    icon: ImageVector,
    title: String,
    caption: String,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    Column(
        modifier = modifier
            .korakaHoverScale(hoverScale = 1.03f, liftOffset = 1.dp)
            .testTag(testTag),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = cs.primary,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall.copy(
                fontFamily = SoraFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp
            ),
            color = cs.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = caption,
            style = MaterialTheme.typography.bodySmall.copy(
                fontFamily = DmSansFontFamily,
                fontSize = 12.sp
            ),
            color = cs.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Crisp 4-color official Google "G" mark drawn with exact arcs and horizontal crossbar.
 */
@Composable
private fun GoogleGLogo(
    size: Dp = 20.dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val strokeWidth = w * 0.20f
        val inset = strokeWidth / 2f
        val arcSize = Size(w - strokeWidth, h - strokeWidth)
        val topLeft = Offset(inset, inset)

        drawArc(
            color = Color(0xFF4285F4),
            startAngle = -14f,
            sweepAngle = 60f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
        )
        drawArc(
            color = Color(0xFF34A853),
            startAngle = 44f,
            sweepAngle = 100f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
        )
        drawArc(
            color = Color(0xFFFBBC05),
            startAngle = 142f,
            sweepAngle = 82f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
        )
        drawArc(
            color = Color(0xFFEA4335),
            startAngle = 222f,
            sweepAngle = 98f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
        )
        val barPath = Path().apply {
            moveTo(w * 0.50f, h * 0.42f)
            lineTo(w * 0.99f, h * 0.42f)
            lineTo(w * 0.99f, h * 0.59f)
            lineTo(w * 0.50f, h * 0.59f)
            close()
        }
        drawPath(path = barPath, color = Color(0xFF4285F4))
    }
}
