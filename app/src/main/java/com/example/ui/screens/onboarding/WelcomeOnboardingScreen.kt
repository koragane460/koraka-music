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
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SettingsBrightness
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import com.example.ui.auth.PuzzleSlideCaptcha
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ui.components.KorakaAppIconBadge
import com.example.ui.components.KorakaLegalDialog
import com.example.ui.components.KorakaLegalDoc
import com.example.ui.theme.DmSansFontFamily
import com.example.ui.theme.IbmPlexMonoFontFamily
import com.example.ui.theme.KorakaAccentPalette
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
    accountState: AccountUiState,
    onLanguageSelect: (String) -> Unit,
    onThemeSelect: (String) -> Unit,
    onSurfaceSelect: (String) -> Unit,
    onAccentSelect: (String) -> Unit,
    onGoogleSignIn: () -> Unit,
    onEmailSignIn: (email: String, password: String, isRegister: Boolean) -> Unit = { _, _, _ -> },
    onComplete: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val strings = LocalKorakaStrings.current
    var step by remember { mutableIntStateOf(0) } // 0: Welcome, 1: Language, 2: Appearance, 3: Mandatory Google Sign-In

    // Advance automatically when Google authentication succeeds
    LaunchedEffect(accountState.user) {
        if (step == 3 && accountState.user != null) {
            onComplete()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(cs.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Balanced top header with optically centered step indicator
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

                // Centered animated step pills
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(4) { idx ->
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
                                        else -> cs.outlineVariant
                                    }
                                )
                        )
                    }
                }

                // Symmetric empty box so progress pills stay dead center
                Box(modifier = Modifier.size(48.dp))
            }

            // Centered step body (spacious, un-cramped layout across all steps)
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
                    .fillMaxWidth(),
                label = "onboarding_step"
            ) { currentStep ->
                when (currentStep) {
                    0 -> CenteredWelcomeStep(
                        tagline = strings.onboardingTagline,
                        subtitle = strings.onboardingSub,
                        ctaLabel = strings.actionNext,
                        onNext = { step = 1 }
                    )
                    1 -> CenteredLanguageStep(
                        title = strings.onboardingLangTitle,
                        subtitle = strings.onboardingLangSub,
                        ctaLabel = strings.actionNext,
                        selectedCode = selectedLanguageCode,
                        onSelect = onLanguageSelect,
                        onNext = { step = 2 }
                    )
                    2 -> CenteredAppearanceStep(
                        title = strings.onboardingLookTitle,
                        subtitle = strings.onboardingLookSub,
                        ctaLabel = strings.actionNext,
                        selectedTheme = selectedThemeMode,
                        selectedSurface = selectedSurfaceStyle,
                        selectedAccent = selectedAccentPalette,
                        onThemeSelect = onThemeSelect,
                        onSurfaceSelect = onSurfaceSelect,
                        onAccentSelect = onAccentSelect,
                        onNext = { step = 3 }
                    )
                    else -> CenteredGoogleSignInStep(
                        accountState = accountState,
                        ctaEnterLabel = strings.onboardingSkipHome,
                        onGoogleSignIn = onGoogleSignIn,
                        onEmailSignIn = onEmailSignIn,
                        onEnterApp = onComplete
                    )
                }
            }
        }
    }
}

@Composable
private fun CenteredWelcomeStep(
    tagline: String,
    subtitle: String,
    ctaLabel: String,
    onNext: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val breath = rememberInfiniteTransition(label = "welcome_logo_breath")
    val ringScale by breath.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.09f,
        animationSpec = infiniteRepeatable(tween(2600, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "ring_scale"
    )
    val ringAlpha by breath.animateFloat(
        initialValue = 0.28f,
        targetValue = 0.08f,
        animationSpec = infiniteRepeatable(tween(2600, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "ring_alpha"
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
            // Centered emblem with calm breathing halo ring
            Box(
                modifier = Modifier.size(144.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(130.dp)
                        .scale(ringScale)
                        .clip(RoundedCornerShape(34.dp))
                        .border(1.2.dp, cs.primary.copy(alpha = ringAlpha), RoundedCornerShape(34.dp))
                )
                KorakaAppIconBadge(
                    size = 102.dp,
                    cornerRatio = 0.25f
                )
            }

            Spacer(modifier = Modifier.height(26.dp))

            Text(
                text = "KORAKA",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = IbmPlexMonoFontFamily,
                    letterSpacing = 5.sp,
                    fontWeight = FontWeight.Medium
                ),
                color = cs.primary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = tagline,
                style = MaterialTheme.typography.displaySmall.copy(
                    fontFamily = SoraFontFamily,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 40.sp
                ),
                color = cs.onBackground,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontFamily = DmSansFontFamily,
                    lineHeight = 24.sp
                ),
                color = cs.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 6.dp)
            )

            Spacer(modifier = Modifier.height(28.dp))

            // Open centered feature chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf("Lirik Sinkron", "AI Kurasi", "Studio Poster").forEach { chip ->
                    Surface(
                        color = cs.surfaceVariant.copy(alpha = 0.85f),
                        shape = CircleShape,
                        border = BorderStroke(0.75.dp, cs.outlineVariant)
                    ) {
                        Text(
                            text = chip,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = DmSansFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 12.sp
                            ),
                            color = cs.onSurface,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(38.dp))

            // Full-width spacious primary action button
            Button(
                onClick = onNext,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = cs.primary,
                    contentColor = cs.onPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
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

@Composable
private fun CenteredLanguageStep(
    title: String,
    subtitle: String,
    ctaLabel: String,
    selectedCode: String,
    onSelect: (String) -> Unit,
    onNext: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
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
                text = "BAHASA",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = IbmPlexMonoFontFamily,
                    letterSpacing = 2.6.sp
                ),
                color = cs.primary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontFamily = SoraFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = cs.onBackground,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium.copy(fontFamily = DmSansFontFamily),
                color = cs.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = filter,
                onValueChange = { filter = it },
                placeholder = {
                    Text(
                        "Cari bahasa atau negara...",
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
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = cs.surfaceVariant,
                    unfocusedContainerColor = cs.surfaceVariant,
                    focusedBorderColor = cs.primary,
                    unfocusedBorderColor = cs.outlineVariant
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(list, key = { it.code }) { lang ->
                    val isSelected = lang.code.equals(selectedCode, ignoreCase = true)
                    Surface(
                        color = if (isSelected) cs.primaryContainer.copy(alpha = 0.72f) else cs.surfaceVariant,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(
                            if (isSelected) 1.25.dp else 0.75.dp,
                            if (isSelected) cs.primary else cs.outlineVariant
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onSelect(lang.code) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = lang.flag, fontSize = 22.sp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = lang.nativeName,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = DmSansFontFamily,
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = cs.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${lang.name} · ${lang.country}",
                                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = DmSansFontFamily),
                                    color = cs.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (isSelected) {
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(cs.primary),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = cs.onPrimary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                    }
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
                .height(54.dp)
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

@Composable
private fun CenteredAppearanceStep(
    title: String,
    subtitle: String,
    ctaLabel: String,
    selectedTheme: String,
    selectedSurface: String,
    selectedAccent: String,
    onThemeSelect: (String) -> Unit,
    onSurfaceSelect: (String) -> Unit,
    onAccentSelect: (String) -> Unit,
    onNext: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "TAMPILAN",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = IbmPlexMonoFontFamily,
                        letterSpacing = 2.6.sp
                    ),
                    color = cs.primary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFamily = SoraFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = cs.onBackground,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium.copy(fontFamily = DmSansFontFamily),
                    color = cs.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }

            // Live interactive preview card
            Surface(
                color = cs.surfaceVariant,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(0.9.dp, cs.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    KorakaAppIconBadge(size = 44.dp, cornerRatio = 0.25f)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Pratinjau Koraka",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = SoraFontFamily,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = cs.onSurface
                        )
                        Text(
                            text = "$selectedTheme · $selectedSurface · $selectedAccent",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = IbmPlexMonoFontFamily),
                            color = cs.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(cs.primary)
                    )
                }
            }

            // Theme Mode
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Mode Tema",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = DmSansFontFamily,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = cs.onBackground
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    ThemeTile("Gelap", Icons.Rounded.DarkMode, selectedTheme == "Gelap", { onThemeSelect("Gelap") }, Modifier.weight(1f))
                    ThemeTile("Terang", Icons.Rounded.LightMode, selectedTheme == "Terang", { onThemeSelect("Terang") }, Modifier.weight(1f))
                    ThemeTile("Otomatis", Icons.Rounded.SettingsBrightness, selectedTheme == "Otomatis", { onThemeSelect("Otomatis") }, Modifier.weight(1f))
                }
            }

            // Surface style
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Gaya Permukaan",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = DmSansFontFamily,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = cs.onBackground
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    listOf(
                        "Liquid Glass" to "Liquid",
                        "Default" to "Default",
                        "Normal" to "Normal"
                    ).forEach { (value, shortLabel) ->
                        val selected = selectedSurface == value
                        Surface(
                            color = if (selected) cs.primaryContainer.copy(alpha = 0.72f) else cs.surfaceVariant,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(
                                if (selected) 1.25.dp else 0.75.dp,
                                if (selected) cs.primary else cs.outlineVariant
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onSurfaceSelect(value) }
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 13.dp, horizontal = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = shortLabel,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFamily = DmSansFontFamily,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    color = if (selected) cs.onSurface else cs.onSurfaceVariant,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            // Accent Palette
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Warna Aksen",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = DmSansFontFamily,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = cs.onBackground
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    KorakaAccentPalette.entries.forEach { palette ->
                        val selected = selectedAccent.equals(palette.label, ignoreCase = true)
                        Surface(
                            color = if (selected) cs.primaryContainer.copy(alpha = 0.72f) else cs.surfaceVariant,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(
                                if (selected) 1.25.dp else 0.75.dp,
                                if (selected) cs.primary else cs.outlineVariant
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onAccentSelect(palette.label) }
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 11.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(18.dp)
                                        .clip(CircleShape)
                                        .background(palette.darkPrimary)
                                        .border(0.75.dp, cs.outlineVariant, CircleShape)
                                )
                                Text(
                                    text = palette.label,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = DmSansFontFamily,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    color = cs.onSurface
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Button(
                onClick = onNext,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = cs.primary,
                    contentColor = cs.onPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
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
        }
    }
}

@Composable
private fun ThemeTile(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    Surface(
        color = if (selected) cs.primaryContainer.copy(alpha = 0.72f) else cs.surfaceVariant,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(if (selected) 1.25.dp else 0.75.dp, if (selected) cs.primary else cs.outlineVariant),
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) cs.primary else cs.onSurfaceVariant,
                modifier = Modifier.size(19.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontFamily = DmSansFontFamily),
                color = if (selected) cs.onSurface else cs.onSurfaceVariant,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                maxLines = 1
            )
        }
    }
}

/**
 * Spacious, unboxed Google Sign-In gate directly on the clean theme canvas.
 */
@Composable
private fun CenteredGoogleSignInStep(
    accountState: AccountUiState,
    ctaEnterLabel: String,
    onGoogleSignIn: () -> Unit,
    onEmailSignIn: (email: String, password: String, isRegister: Boolean) -> Unit,
    onEnterApp: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val isDark = LocalIsKorakaDark.current
    val user = accountState.user
    var activeLegalDoc by remember { mutableStateOf<KorakaLegalDoc?>(null) }
    var showEmailDialog by remember { mutableStateOf(false) }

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
            KorakaAppIconBadge(
                size = 86.dp,
                cornerRatio = 0.25f
            )

            Spacer(modifier = Modifier.height(26.dp))

            Text(
                text = "Masuk ke Koraka",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontFamily = SoraFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = cs.onBackground,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Simpan lagu favorit, playlist, dan rekomendasi pribadimu di satu akun.",
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontFamily = DmSansFontFamily,
                    lineHeight = 23.sp
                ),
                color = cs.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 8.dp)
            )

            Spacer(modifier = Modifier.height(32.dp))

            if (user != null) {
                Surface(
                    color = cs.primaryContainer.copy(alpha = 0.65f),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, cs.primary.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (user.photoUrl != null) {
                            AsyncImage(
                                model = user.photoUrl,
                                contentDescription = user.displayName,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(cs.primary),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AccountCircle,
                                    contentDescription = null,
                                    tint = cs.onPrimary
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = user.displayName ?: "Akun Google",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = SoraFontFamily,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = cs.onSurface,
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
                        .height(54.dp)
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
                // Full-width unboxed Google Identity pill button sitting cleanly on the canvas
                Surface(
                    color = Color.White,
                    shape = CircleShape,
                    border = BorderStroke(1.dp, if (isDark) Color.White.copy(alpha = 0.25f) else Color(0xFFDADCE0)),
                    shadowElevation = if (isDark) 0.dp else 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .clip(CircleShape)
                        .clickable(
                            enabled = !accountState.isAuthLoading,
                            onClick = onGoogleSignIn
                        )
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
                                text = "Menghubungkan...",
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
                                text = "Lanjutkan dengan Google",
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

                Spacer(modifier = Modifier.height(12.dp))

                // SHA-1-free alternative: Email/Password guarded by interactive Puzzle Slide CAPTCHA
                OutlinedButton(
                    onClick = { showEmailDialog = true },
                    enabled = !accountState.isAuthLoading,
                    shape = CircleShape,
                    border = BorderStroke(1.dp, cs.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("onboarding_email_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Email,
                        contentDescription = null,
                        tint = cs.primary,
                        modifier = Modifier.size(19.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Masuk Email + Puzzle (Tanpa SHA-1)",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = DmSansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        ),
                        color = cs.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (accountState.isError && !accountState.syncMessage.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(16.dp))
                SelectionContainer {
                    Text(
                        text = accountState.syncMessage,
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = DmSansFontFamily),
                        color = cs.error,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Kebijakan Privasi",
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = DmSansFontFamily),
                color = cs.onSurfaceVariant,
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .clickable { activeLegalDoc = KorakaLegalDoc.PRIVACY_POLICY }
                    .padding(horizontal = 6.dp, vertical = 6.dp)
                    .testTag("onboarding_privacy_link")
            )
            Text(
                text = "·",
                style = MaterialTheme.typography.labelSmall,
                color = cs.outline
            )
            Text(
                text = "Ketentuan Layanan",
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = DmSansFontFamily),
                color = cs.onSurfaceVariant,
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .clickable { activeLegalDoc = KorakaLegalDoc.TERMS_OF_SERVICE }
                    .padding(horizontal = 6.dp, vertical = 6.dp)
                    .testTag("onboarding_terms_link")
            )
        }
    }

    activeLegalDoc?.let { doc ->
        KorakaLegalDialog(doc = doc, onDismiss = { activeLegalDoc = null })
    }

    if (showEmailDialog) {
        EmailPuzzleAuthDialog(
            isLoading = accountState.isAuthLoading,
            onDismiss = { showEmailDialog = false },
            onSubmit = { email, password, isRegister ->
                onEmailSignIn(email, password, isRegister)
                showEmailDialog = false
            }
        )
    }
}

@Composable
private fun EmailPuzzleAuthDialog(
    isLoading: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (email: String, password: String, isRegister: Boolean) -> Unit
) {
    val cs = MaterialTheme.colorScheme
    var isRegister by remember { mutableStateOf(false) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var puzzleVerified by remember { mutableStateOf(false) }

    val canSubmit = email.contains("@") && password.length >= 6 && puzzleVerified && !isLoading

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = cs.surface,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = if (isRegister) "Daftar Akun Koraka" else "Masuk dengan Email",
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Aman tanpa sidik jari SHA-1 — selesaikan puzzle dulu.",
                    style = MaterialTheme.typography.bodySmall,
                    color = cs.onSurfaceVariant
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(false to "Masuk", true to "Daftar Baru").forEach { (regMode, label) ->
                        val active = isRegister == regMode
                        Surface(
                            color = if (active) cs.primary else cs.surfaceVariant,
                            shape = CircleShape,
                            modifier = Modifier
                                .weight(1f)
                                .clip(CircleShape)
                                .clickable { isRegister = regMode }
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (active) cs.onPrimary else cs.onSurfaceVariant,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email") },
                    leadingIcon = { Icon(Icons.Rounded.Email, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("email_auth_email_input")
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Kata sandi (min. 6 karakter)") },
                    leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
                    trailingIcon = {
                        IconButton(onClick = { showPassword = !showPassword }) {
                            Icon(
                                imageVector = if (showPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                contentDescription = if (showPassword) "Sembunyikan sandi" else "Lihat sandi"
                            )
                        }
                    },
                    visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("email_auth_password_input")
                )

                PuzzleSlideCaptcha(
                    verified = puzzleVerified,
                    onVerifiedChange = { puzzleVerified = it }
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(email.trim(), password, isRegister) },
                enabled = canSubmit,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = cs.primary,
                    contentColor = cs.onPrimary
                ),
                modifier = Modifier.testTag("email_auth_submit_btn")
            ) {
                Text(if (isRegister) "Daftar & Masuk" else "Masuk")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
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

        // Blue right & lower-right arc
        drawArc(
            color = Color(0xFF4285F4),
            startAngle = -14f,
            sweepAngle = 60f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
        )
        // Green bottom arc
        drawArc(
            color = Color(0xFF34A853),
            startAngle = 44f,
            sweepAngle = 100f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
        )
        // Yellow left arc
        drawArc(
            color = Color(0xFFFBBC05),
            startAngle = 142f,
            sweepAngle = 82f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
        )
        // Red top arc
        drawArc(
            color = Color(0xFFEA4335),
            startAngle = 222f,
            sweepAngle = 98f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
        )
        // Blue horizontal crossbar of the "G"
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
