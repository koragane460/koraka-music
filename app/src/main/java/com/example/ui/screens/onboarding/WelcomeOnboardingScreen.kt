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
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Search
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
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.ui.draw.clipToBounds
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
    initialStep: Int = 0,
    onComplete: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val isDark = LocalIsKorakaDark.current
    val strings = LocalKorakaStrings.current
    // 0: Welcome, 1: Language, 2: Appearance, 3: App Permissions, 4: Google Sign-In
    var step by remember(initialStep) { mutableIntStateOf(initialStep.coerceIn(0, 4)) }

    LaunchedEffect(accountState.user) {
        if (step == 4 && accountState.user != null) {
            onComplete()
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
                        onGoogleSignIn = onGoogleSignIn,
                        onEnterApp = onComplete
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

/**
 * Final Step — Clean Unboxed Editorial Native Google Sign-In Screen.
 * Zero boxed rainbow tiles, zero fake counters: just the floating Koraka emblem,
 * delicate open ambient waveform bars, an open 2x2 typographic feature index,
 * and a tactile native Google Sign-In button with hover lift.
 */
@Composable
private fun FullscreenGoogleSignInStep(
    accountState: AccountUiState,
    ctaEnterLabel: String,
    onGoogleSignIn: () -> Unit,
    onEnterApp: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val strings = LocalKorakaStrings.current
    val isDark = LocalIsKorakaDark.current
    val isIndo = strings.actionClose.equals("Tutup", ignoreCase = true)
    val user = accountState.user
    var activeLegalDoc by remember { mutableStateOf<KorakaLegalDoc?>(null) }

    val waveTransition = rememberInfiniteTransition(label = "login_open_wave")
    val wavePhase by waveTransition.animateFloat(
        initialValue = 0f,
        targetValue = (Math.PI * 2).toFloat(),
        animationSpec = infiniteRepeatable(tween(2600, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "wave_phase"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(top = 12.dp, bottom = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Spacer(modifier = Modifier.height(4.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 500.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Unboxed floating Koraka official logo
            Image(
                painter = painterResource(id = R.drawable.koraka_app_icon),
                contentDescription = "Koraka Logo",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(76.dp)
                    .korakaFloatingHover(amplitude = 3.dp, durationMs = 3100)
                    .clip(RoundedCornerShape(20.dp))
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = strings.onboardingGoogleTitle,
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontFamily = SoraFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = cs.onBackground,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = if (isIndo) {
                    "Semua lagu favorit, lirik, dan teman tersimpan otomatis."
                } else {
                    "Your favorites, lyrics, and friends stay synced automatically."
                },
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = DmSansFontFamily,
                    lineHeight = 20.sp
                ),
                color = cs.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(18.dp))

            // Open unboxed ambient soundwave ribbon sitting straight on the canvas
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(24.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val barCount = 19
                repeat(barCount) { idx ->
                    val centerDist = kotlin.math.abs(idx - (barCount - 1) / 2f) / ((barCount - 1) / 2f)
                    val envelope = (1f - centerDist * 0.72f).coerceIn(0.22f, 1f)
                    val wave = 0.5f + 0.5f * kotlin.math.sin(wavePhase + idx * 0.55f)
                    val barHeight = (5f + 17f * envelope * wave).dp
                    Box(
                        modifier = Modifier
                            .width(2.5.dp)
                            .height(barHeight)
                            .clip(CircleShape)
                            .background(
                                cs.primary.copy(alpha = (0.24f + 0.58f * envelope * wave).coerceIn(0.18f, 0.85f))
                            )
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Open, unboxed 2x2 editorial feature index (zero boxes, zero fake numbers, clean hairline grid)
            HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.28f))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(20.dp)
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
            HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.22f))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(20.dp)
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
            HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.28f))

            Spacer(modifier = Modifier.height(22.dp))

            if (user != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (user.photoUrl != null) {
                        AsyncImage(
                            model = user.photoUrl,
                            contentDescription = user.displayName,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(cs.primary.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AccountCircle,
                                contentDescription = null,
                                tint = cs.primary
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = user.displayName ?: strings.settingsAccount,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = SoraFontFamily,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = cs.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = user.email.orEmpty(),
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = DmSansFontFamily),
                            color = cs.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = cs.primary
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = onEnterApp,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = cs.primary,
                        contentColor = cs.onPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .korakaHoverScale(hoverScale = 1.02f, liftOffset = 2.dp)
                        .testTag("onboarding_google_btn")
                ) {
                    Text(
                        text = ctaEnterLabel,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = SoraFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp
                        )
                    )
                }
            } else {
                Surface(
                    onClick = onGoogleSignIn,
                    enabled = !accountState.isAuthLoading,
                    color = Color.White,
                    shape = CircleShape,
                    border = BorderStroke(1.dp, if (isDark) Color.White.copy(alpha = 0.22f) else Color(0xFFDADCE0)),
                    shadowElevation = if (isDark) 2.dp else 4.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .korakaHoverScale(hoverScale = 1.02f, liftOffset = 2.dp)
                        .testTag("onboarding_google_btn")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (accountState.isAuthLoading) {
                            CircularProgressIndicator(
                                color = Color(0xFF1F1F1F),
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = strings.onboardingConnecting,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = DmSansFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 15.sp
                                ),
                                color = Color(0xFF1F1F1F)
                            )
                        } else {
                            GoogleGLogo(size = 20.dp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = strings.onboardingGoogleBtn,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = DmSansFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 15.sp
                                ),
                                color = Color(0xFF1F1F1F),
                                maxLines = 1
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))

                TextButton(
                    onClick = onEnterApp,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("onboarding_skip_login_btn")
                ) {
                    Text(
                        text = if (isIndo) "Nanti dulu, dengarkan musik" else "Skip for now, listen to music",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = DmSansFontFamily,
                            fontWeight = FontWeight.Medium
                        ),
                        color = cs.onSurfaceVariant
                    )
                }
            }

            if (accountState.isError && !accountState.syncMessage.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                SelectionContainer {
                    Text(
                        text = accountState.syncMessage,
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = DmSansFontFamily),
                        color = cs.error,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .padding(horizontal = 8.dp)
                            .testTag("login_error_message")
                    )
                }
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(top = 18.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = null,
                    tint = cs.onSurfaceVariant.copy(alpha = 0.72f),
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = if (isIndo) "Tersimpan aman di akun Google" else "Synced securely with Google",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = DmSansFontFamily),
                    color = cs.onSurfaceVariant.copy(alpha = 0.85f),
                    maxLines = 1
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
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
                        .padding(horizontal = 6.dp, vertical = 14.dp)
                        .testTag("onboarding_privacy_link")
                )
                Text(
                    text = "·",
                    style = MaterialTheme.typography.labelSmall,
                    color = cs.outline
                )
                Text(
                    text = strings.onboardingTermsLink,
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = DmSansFontFamily),
                    color = cs.onSurfaceVariant,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable { activeLegalDoc = KorakaLegalDoc.TERMS_OF_SERVICE }
                        .padding(horizontal = 6.dp, vertical = 14.dp)
                        .testTag("onboarding_terms_link")
                )
            }
        }
    }

    activeLegalDoc?.let { doc ->
        KorakaLegalDialog(doc = doc, onDismiss = { activeLegalDoc = null })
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
