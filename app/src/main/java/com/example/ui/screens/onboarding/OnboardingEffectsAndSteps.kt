package com.example.ui.screens.onboarding

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SettingsBrightness
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import com.example.ui.theme.DmSansFontFamily
import com.example.ui.theme.IbmPlexMonoFontFamily
import com.example.ui.theme.KorakaAccentPalette
import com.example.ui.theme.LocalKorakaStrings
import com.example.ui.theme.SoraFontFamily
import kotlin.math.PI
import kotlin.math.sin

/**
 * Cinema-grade fullscreen ambient aurora backdrop shared across Welcome 1-4 and Login.
 * Uses multi-stop seamless radial light washes (zero hard circular banding), a gentle
 * diagonal glass sheen, floating micro-dust motes, and a faint breathing soundbar horizon.
 */
@Composable
fun KorakaOnboardingAmbientBackdrop(
    step: Int,
    isDark: Boolean,
    primary: Color,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "onboarding_aurora")
    val drift by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(9000, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "aurora_drift"
    )
    val floatPhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(14000, easing = LinearEasing), RepeatMode.Restart),
        label = "dust_phase"
    )
    val shimmer by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing), RepeatMode.Restart),
        label = "eq_shimmer"
    )

    val secondary = if (isDark) Color(0xFF4F87A8) else Color(0xFF7CB49E)
    val warmTint = if (isDark) Color(0xFF7FA992) else Color(0xFFB5D6C7)
    val peakAlpha = if (isDark) 0.22f else 0.14f

    // Pre-seeded floating mote coordinates (deterministic, silky, zero allocation per frame)
    val motes = remember {
        listOf(
            Triple(0.12f, 0.18f, 2.0f),
            Triple(0.28f, 0.72f, 1.5f),
            Triple(0.41f, 0.34f, 2.2f),
            Triple(0.58f, 0.15f, 1.6f),
            Triple(0.73f, 0.44f, 2.4f),
            Triple(0.86f, 0.28f, 1.7f),
            Triple(0.19f, 0.52f, 1.4f),
            Triple(0.64f, 0.78f, 2.1f),
            Triple(0.82f, 0.66f, 1.5f),
            Triple(0.35f, 0.88f, 1.8f),
            Triple(0.91f, 0.84f, 1.9f),
            Triple(0.08f, 0.38f, 1.6f)
        )
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        val (c1x, c1y) = when (step) {
            0 -> (0.25f + drift * 0.16f) to (0.16f + drift * 0.05f)
            1 -> (0.18f + drift * 0.12f) to (0.14f + drift * 0.04f)
            2 -> (0.76f - drift * 0.14f) to (0.18f + drift * 0.05f)
            3 -> (0.28f + drift * 0.15f) to (0.22f + drift * 0.05f)
            else -> (0.50f + (drift - 0.5f) * 0.18f) to (0.18f + drift * 0.04f)
        }
        val (c2x, c2y) = when (step) {
            0 -> (0.82f - drift * 0.12f) to (0.38f - drift * 0.06f)
            2 -> (0.22f + drift * 0.14f) to (0.54f - drift * 0.05f)
            else -> (0.78f - drift * 0.12f) to (0.74f - drift * 0.06f)
        }

        // Layer 1: Seamless diagonal light wash from top corner
        drawRect(
            brush = Brush.linearGradient(
                0.0f to primary.copy(alpha = if (isDark) 0.11f else 0.07f),
                0.42f to Color.Transparent,
                0.78f to Color.Transparent,
                1.0f to secondary.copy(alpha = if (isDark) 0.09f else 0.05f),
                start = Offset(0f, 0f),
                end = Offset(w, h)
            )
        )

        // Layer 2: Primary diffused aurora bloom (drawRect avoids clipped hard circle edges!)
        drawRect(
            brush = Brush.radialGradient(
                0.0f to primary.copy(alpha = peakAlpha),
                0.30f to primary.copy(alpha = peakAlpha * 0.55f),
                0.62f to primary.copy(alpha = peakAlpha * 0.16f),
                1.0f to Color.Transparent,
                center = Offset(w * c1x, h * c1y),
                radius = maxOf(w, h) * 0.62f
            )
        )

        // Layer 3: Secondary counter-hue diffused mesh bloom for chromatic depth
        drawRect(
            brush = Brush.radialGradient(
                0.0f to secondary.copy(alpha = peakAlpha * 0.72f),
                0.35f to warmTint.copy(alpha = peakAlpha * 0.34f),
                0.68f to secondary.copy(alpha = peakAlpha * 0.08f),
                1.0f to Color.Transparent,
                center = Offset(w * c2x, h * c2y),
                radius = maxOf(w, h) * 0.58f
            )
        )

        // Layer 4: Diagonal soft glass light beam gliding gently near the top
        val beamStartX = w * (-0.15f + drift * 0.25f)
        drawRect(
            brush = Brush.linearGradient(
                0.0f to Color.Transparent,
                0.46f to primary.copy(alpha = if (isDark) 0.045f else 0.03f),
                0.50f to Color.White.copy(alpha = if (isDark) 0.055f else 0.08f),
                0.54f to primary.copy(alpha = if (isDark) 0.035f else 0.02f),
                1.0f to Color.Transparent,
                start = Offset(beamStartX, 0f),
                end = Offset(beamStartX + w * 0.72f, h * 0.55f)
            )
        )

        // Layer 5: Floating micro starlight motes drifting smoothly upward
        motes.forEachIndexed { idx, (bx, by, radiusDp) ->
            val offsetT = (by - floatPhase * (0.28f + (idx % 3) * 0.08f) + 2f) % 1f
            val swayX = sin(floatPhase * 2f * PI.toFloat() + idx * 0.9f) * 14.dp.toPx()
            val edgeFade = sin(offsetT * PI.toFloat()).coerceIn(0f, 1f)
            val alpha = (if (isDark) 0.32f else 0.22f) * edgeFade
            if (alpha > 0.02f) {
                drawCircle(
                    color = if (idx % 2 == 0) primary.copy(alpha = alpha) else Color.White.copy(alpha = alpha * 0.7f),
                    radius = radiusDp.dp.toPx(),
                    center = Offset(w * bx + swayX, h * offsetT)
                )
            }
        }

        // Layer 6: Ultra-subtle minimalist ambient equalizer shimmer anchored cleanly at bottom edge
        if (step == 0 || step == 4) {
            val barCount = 24
            val stepW = w / (barCount + 1)
            val barW = 2.6.dp.toPx()
            val maxBarH = 44.dp.toPx()
            for (i in 1..barCount) {
                val norm = i / (barCount + 1f)
                val envelope = sin(norm * PI.toFloat()).coerceIn(0f, 1f)
                val wave = 0.28f + 0.72f * ((sin(shimmer + i * 0.55f) + 1f) * 0.5f)
                val barH = maxBarH * envelope * wave
                val barAlpha = (if (isDark) 0.14f else 0.11f) * envelope
                val x = i * stepW
                drawLine(
                    brush = Brush.verticalGradient(
                        0.0f to primary.copy(alpha = 0f),
                        1.0f to primary.copy(alpha = barAlpha),
                        startY = h - barH,
                        endY = h
                    ),
                    start = Offset(x, h - barH),
                    end = Offset(x, h),
                    strokeWidth = barW,
                    cap = androidx.compose.ui.graphics.StrokeCap.Round
                )
            }
        }
    }
}

/**
 * Rich, unboxed Appearance configuration step (Welcome Screen 3) with a live interactive
 * mini player preview and real persisted display, surface, accent, lyrics, and overlay toggles.
 */
@Composable
fun OnboardingAppearanceStep(
    title: String,
    ctaLabel: String,
    selectedTheme: String,
    selectedSurface: String,
    selectedAccent: String,
    posterGlassEffect: Boolean,
    compactTrackDensity: Boolean,
    lyricsFontScale: String,
    lyricSweepEffect: Boolean,
    dynamicIslandEnabled: Boolean,
    onThemeSelect: (String) -> Unit,
    onSurfaceSelect: (String) -> Unit,
    onAccentSelect: (String) -> Unit,
    onPosterGlassChange: (Boolean) -> Unit,
    onCompactDensityChange: (Boolean) -> Unit,
    onLyricsFontScaleChange: (String) -> Unit,
    onLyricSweepChange: (Boolean) -> Unit,
    onDynamicIslandChange: (Boolean) -> Unit,
    onNext: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val strings = LocalKorakaStrings.current
    val isIndo = strings.actionClose.equals("Tutup", ignoreCase = true)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(top = 6.dp, bottom = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = strings.onboardingBadgeLook,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = IbmPlexMonoFontFamily,
                        letterSpacing = 3.sp
                    ),
                    color = cs.primary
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
            }

            // Live Interactive Mini Koraka Preview (updates immediately with all toggles)
            LiveOnboardingPlayerPreview(
                selectedTheme = selectedTheme,
                selectedSurface = selectedSurface,
                selectedAccent = selectedAccent,
                posterGlassEffect = posterGlassEffect,
                compactTrackDensity = compactTrackDensity,
                lyricSweepEffect = lyricSweepEffect,
                lyricsFontScale = lyricsFontScale
            )

            // 1. Mode Tema
            SectionLabel(label = strings.onboardingThemeLabel)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                listOf(
                    Triple("Gelap", strings.themeDark, Icons.Rounded.DarkMode),
                    Triple("Terang", strings.themeLight, Icons.Rounded.LightMode),
                    Triple("Otomatis", strings.themeSystem, Icons.Rounded.SettingsBrightness)
                ).forEach { (value, label, icon) ->
                    val active = selectedTheme == value
                    val bg by animateColorAsState(
                        if (active) cs.primary else cs.surfaceVariant.copy(alpha = 0.55f),
                        label = "theme_bg_$value"
                    )
                    val fg by animateColorAsState(
                        if (active) cs.onPrimary else cs.onSurfaceVariant,
                        label = "theme_fg_$value"
                    )
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(CircleShape)
                            .background(bg)
                            .clickable { onThemeSelect(value) }
                            .padding(horizontal = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(imageVector = icon, contentDescription = null, tint = fg, modifier = Modifier.size(17.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = DmSansFontFamily,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = fg,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // 2. Warna Aksen (open glowing circular swatches — zero boxy cards!)
            SectionLabel(label = strings.onboardingAccentLabel)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                KorakaAccentPalette.entries.forEach { palette ->
                    val active = selectedAccent.equals(palette.label, ignoreCase = true)
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onAccentSelect(palette.label) }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .border(
                                    width = if (active) 2.5.dp else 1.dp,
                                    color = if (active) palette.darkPrimary else cs.outlineVariant.copy(alpha = 0.6f),
                                    shape = CircleShape
                                )
                                .padding(5.dp)
                                .clip(CircleShape)
                                .background(palette.darkPrimary),
                            contentAlignment = Alignment.Center
                        ) {
                            if (active) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = palette.label,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = palette.label,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = DmSansFontFamily,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Normal
                            ),
                            color = if (active) cs.onBackground else cs.onSurfaceVariant
                        )
                    }
                }
            }

            // 3. Gaya Permukaan
            SectionLabel(label = strings.onboardingSurfaceLabel)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                listOf(
                    "Liquid Glass" to strings.surfaceGlass,
                    "Default" to strings.surfaceDefault,
                    "Normal" to strings.surfaceNormal
                ).forEach { (value, label) ->
                    val active = selectedSurface == value
                    val bg by animateColorAsState(
                        if (active) cs.primaryContainer.copy(alpha = 0.78f) else cs.surfaceVariant.copy(alpha = 0.45f),
                        label = "surf_bg_$value"
                    )
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(bg)
                            .border(
                                width = if (active) 1.5.dp else 0.75.dp,
                                color = if (active) cs.primary else Color.Transparent,
                                shape = RoundedCornerShape(14.dp)
                            )
                            .clickable { onSurfaceSelect(value) }
                            .padding(horizontal = 8.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = DmSansFontFamily,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (active) cs.onSurface else cs.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // 4. Ukuran Lirik
            SectionLabel(label = if (isIndo) "Ukuran Lirik" else "Lyrics Size")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                listOf("Normal", "Besar", "Ekstra").forEach { sizeOption ->
                    val active = lyricsFontScale == sizeOption
                    val displayLabel = when (sizeOption) {
                        "Besar" -> if (isIndo) "Besar" else "Large"
                        "Ekstra" -> if (isIndo) "Ekstra" else "Extra"
                        else -> "Normal"
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(CircleShape)
                            .background(if (active) cs.primary else cs.surfaceVariant.copy(alpha = 0.45f))
                            .clickable { onLyricsFontScaleChange(sizeOption) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = displayLabel,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = DmSansFontFamily,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (active) cs.onPrimary else cs.onSurfaceVariant
                        )
                    }
                }
            }

            // 5. Open hairline switches (zero nested card clutter!)
            Column(modifier = Modifier.fillMaxWidth()) {
                HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.45f))
                InlineToggleRow(
                    icon = Icons.Rounded.Tune,
                    label = if (isIndo) "Efek Kaca Poster" else "Poster Glass Glow",
                    checked = posterGlassEffect,
                    onCheckedChange = onPosterGlassChange
                )
                HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.35f))
                InlineToggleRow(
                    icon = Icons.Rounded.TextFields,
                    label = if (isIndo) "Sapuan Lirik Aktif" else "Live Lyric Sweep",
                    checked = lyricSweepEffect,
                    onCheckedChange = onLyricSweepChange
                )
                HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.35f))
                InlineToggleRow(
                    icon = Icons.Rounded.Layers,
                    label = if (isIndo) "Dynamic Island" else "Dynamic Island",
                    checked = dynamicIslandEnabled,
                    onCheckedChange = onDynamicIslandChange
                )
                HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.35f))
                InlineToggleRow(
                    icon = Icons.Rounded.Tune,
                    label = if (isIndo) "Daftar Lagu Ringkas" else "Compact Track Rows",
                    checked = compactTrackDensity,
                    onCheckedChange = onCompactDensityChange
                )
                HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.45f))
            }

            Spacer(modifier = Modifier.height(4.dp))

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
                Icon(Icons.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
private fun SectionLabel(label: String) {
    Text(
        text = label,
        style = MaterialTheme.typography.titleSmall.copy(
            fontFamily = SoraFontFamily,
            fontWeight = FontWeight.SemiBold
        ),
        color = MaterialTheme.colorScheme.onBackground,
        modifier = Modifier.padding(top = 2.dp)
    )
}

@Composable
private fun InlineToggleRow(
    icon: ImageVector,
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val cs = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (checked) cs.primary else cs.onSurfaceVariant,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge.copy(
                fontFamily = DmSansFontFamily,
                fontWeight = FontWeight.Medium
            ),
            color = cs.onBackground,
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = cs.onPrimary,
                checkedTrackColor = cs.primary
            )
        )
    }
}

@Composable
private fun LiveOnboardingPlayerPreview(
    selectedTheme: String,
    selectedSurface: String,
    selectedAccent: String,
    posterGlassEffect: Boolean,
    compactTrackDensity: Boolean,
    lyricSweepEffect: Boolean,
    lyricsFontScale: String
) {
    val cs = MaterialTheme.colorScheme
    val transition = rememberInfiniteTransition(label = "preview_eq")
    val barPulse by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(650, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "preview_bar"
    )
    val lyricSp = when (lyricsFontScale) {
        "Ekstra" -> 16.sp
        "Besar" -> 14.5.sp
        else -> 13.sp
    }

    val containerBg = when (selectedSurface) {
        "Liquid Glass" -> Brush.linearGradient(
            listOf(
                cs.primary.copy(alpha = if (posterGlassEffect) 0.24f else 0.10f),
                cs.surfaceVariant.copy(alpha = 0.72f)
            )
        )
        "Normal" -> Brush.linearGradient(listOf(cs.surface, cs.surface))
        else -> Brush.linearGradient(listOf(cs.surfaceVariant, cs.surfaceVariant.copy(alpha = 0.85f)))
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(containerBg)
            .border(
                width = if (selectedSurface == "Liquid Glass") 1.dp else 0.75.dp,
                color = if (selectedSurface == "Liquid Glass") cs.primary.copy(alpha = 0.45f) else cs.outlineVariant.copy(alpha = 0.5f),
                shape = RoundedCornerShape(24.dp)
            )
            .padding(if (compactTrackDensity) 14.dp else 18.dp),
        verticalArrangement = Arrangement.spacedBy(if (compactTrackDensity) 10.dp else 14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = painterResource(id = R.drawable.koraka_app_icon),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(if (compactTrackDensity) 44.dp else 52.dp)
                    .clip(RoundedCornerShape(12.dp))
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Midnight Echoes",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = SoraFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = cs.onSurface,
                    maxLines = 1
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
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(cs.primary),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = null,
                    tint = cs.onPrimary,
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        // Mini lyric line preview reflecting lyric size + sweep style
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "“Let the night fade into sound…”",
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = DmSansFontFamily,
                    fontSize = lyricSp,
                    fontWeight = if (lyricSweepEffect) FontWeight.Bold else FontWeight.Normal
                ),
                color = if (lyricSweepEffect) cs.primary else cs.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(2.5.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.height(14.dp)
            ) {
                listOf(barPulse, 1f - barPulse * 0.55f, barPulse * 0.85f).forEach { frac ->
                    Box(
                        modifier = Modifier
                            .width(3.dp)
                            .height((14f * frac.coerceIn(0.28f, 1f)).dp)
                            .clip(CircleShape)
                            .background(cs.primary)
                    )
                }
            }
        }
    }
}

/**
 * Welcome Screen 4 — App Permissions step.
 * Open, unboxed rows separated by fine hairlines with real Android permission launchers
 * and direct Settings deep-links ("teleport") plus live ON_RESUME state refresh.
 */
@Composable
fun OnboardingPermissionsStep(
    ctaLabel: String,
    onNext: () -> Unit
) {
    val context = LocalContext.current
    val cs = MaterialTheme.colorScheme
    val strings = LocalKorakaStrings.current
    val isIndo = strings.actionClose.equals("Tutup", ignoreCase = true)

    var notifGranted by remember { mutableStateOf(checkNotificationGranted(context)) }
    var overlayGranted by remember { mutableStateOf(checkOverlayGranted(context)) }
    var batteryExempt by remember { mutableStateOf(checkBatteryExempt(context)) }
    var locationGranted by remember { mutableStateOf(checkCoarseLocationGranted(context)) }

    fun refreshPermissions() {
        notifGranted = checkNotificationGranted(context)
        overlayGranted = checkOverlayGranted(context)
        batteryExempt = checkBatteryExempt(context)
        locationGranted = checkCoarseLocationGranted(context)
    }

    val notifLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        notifGranted = granted || checkNotificationGranted(context)
        if (!notifGranted) {
            openNotificationSettings(context)
        }
    }

    val locationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        locationGranted = granted || checkCoarseLocationGranted(context)
        if (!locationGranted) {
            openAppDetails(context)
        }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                refreshPermissions()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = if (isIndo) "IZIN APLIKASI" else "PERMISSIONS",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = IbmPlexMonoFontFamily,
                    letterSpacing = 3.sp
                ),
                color = cs.primary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = if (isIndo) "Aktifkan Izin Koraka" else "Enable Koraka Permissions",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontFamily = SoraFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = cs.onBackground,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(28.dp))

            // Open hairline-separated rows (zero boxy nested cards)
            Column(modifier = Modifier.fillMaxWidth()) {
                HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.45f))

                PermissionRow(
                    icon = Icons.Rounded.NotificationsActive,
                    title = if (isIndo) "Notifikasi" else "Notifications",
                    subtitle = if (isIndo) "Kontrol putar & streak" else "Playback controls & streaks",
                    granted = notifGranted,
                    actionLabel = if (isIndo) "Izinkan" else "Allow",
                    grantedLabel = if (isIndo) "Aktif" else "Active",
                    testTag = "perm_notif_btn",
                    onAllowClick = {
                        if (notifGranted) {
                            openNotificationSettings(context)
                        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            openNotificationSettings(context)
                        }
                    }
                )

                HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.35f))

                PermissionRow(
                    icon = Icons.Rounded.Layers,
                    title = if (isIndo) "Tampil di Atas Aplikasi" else "Display Over Apps",
                    subtitle = if (isIndo) "Dynamic Island melayang" else "Floating Dynamic Island",
                    granted = overlayGranted,
                    actionLabel = if (isIndo) "Izinkan" else "Allow",
                    grantedLabel = if (isIndo) "Aktif" else "Active",
                    testTag = "perm_overlay_btn",
                    onAllowClick = { openOverlaySettings(context) }
                )

                HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.35f))

                PermissionRow(
                    icon = Icons.Rounded.BatteryChargingFull,
                    title = if (isIndo) "Baterai Latar Belakang" else "Background Battery",
                    subtitle = if (isIndo) "Musik tetap lancar saat minimize" else "Smooth audio in background",
                    granted = batteryExempt,
                    actionLabel = if (isIndo) "Izinkan" else "Allow",
                    grantedLabel = if (isIndo) "Aktif" else "Active",
                    testTag = "perm_battery_btn",
                    onAllowClick = { openBatterySettings(context) }
                )

                HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.35f))

                PermissionRow(
                    icon = Icons.Rounded.LocationOn,
                    title = if (isIndo) "Lokasi Perkiraan" else "Approximate Location",
                    subtitle = if (isIndo) "Chart & rekomendasi musik lokal" else "Local charts & music discovery",
                    granted = locationGranted,
                    actionLabel = if (isIndo) "Izinkan" else "Allow",
                    grantedLabel = if (isIndo) "Aktif" else "Active",
                    testTag = "perm_location_btn",
                    onAllowClick = {
                        if (locationGranted) {
                            openAppDetails(context)
                        } else {
                            locationLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                        }
                    }
                )

                HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.45f))
            }

            Spacer(modifier = Modifier.height(34.dp))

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
                Icon(Icons.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
private fun PermissionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    granted: Boolean,
    actionLabel: String,
    grantedLabel: String,
    testTag: String,
    onAllowClick: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(
                    if (granted) cs.primary.copy(alpha = 0.16f)
                    else cs.surfaceVariant.copy(alpha = 0.65f)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = if (granted) cs.primary else cs.onSurfaceVariant,
                modifier = Modifier.size(22.dp)
            )
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = SoraFontFamily,
                    fontWeight = FontWeight.SemiBold
                ),
                color = cs.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.copy(fontFamily = DmSansFontFamily),
                color = cs.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.width(10.dp))

        if (granted) {
            Surface(
                color = cs.primary.copy(alpha = 0.16f),
                shape = CircleShape,
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(onClick = onAllowClick)
                    .testTag(testTag)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = grantedLabel,
                        tint = cs.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = grantedLabel,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = DmSansFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = cs.primary
                    )
                }
            }
        } else {
            Button(
                onClick = onAllowClick,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = cs.primary,
                    contentColor = cs.onPrimary
                ),
                modifier = Modifier
                    .height(48.dp)
                    .testTag(testTag)
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = DmSansFontFamily,
                        fontWeight = FontWeight.SemiBold
                    )
                )
            }
        }
    }
}

private fun checkNotificationGranted(context: Context): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
    } else {
        NotificationManagerCompat.from(context).areNotificationsEnabled()
    }
}

private fun checkOverlayGranted(context: Context): Boolean =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) Settings.canDrawOverlays(context) else true

private fun checkCoarseLocationGranted(context: Context): Boolean =
    ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) ==
        PackageManager.PERMISSION_GRANTED

private fun checkBatteryExempt(context: Context): Boolean = runCatching {
    val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager ?: return true
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) pm.isIgnoringBatteryOptimizations(context.packageName)
    else true
}.getOrDefault(false)

private fun openNotificationSettings(context: Context) {
    val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
            putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
        }
    } else {
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", context.packageName, null)
        }
    }
    runCatching { context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
        .onFailure { openAppDetails(context) }
}

private fun openOverlaySettings(context: Context) {
    val intent = Intent(
        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
        Uri.parse("package:${context.packageName}")
    ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    runCatching { context.startActivity(intent) }
        .onFailure { openAppDetails(context) }
}

private fun openBatterySettings(context: Context) {
    val intent = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    runCatching { context.startActivity(intent) }
        .onFailure { openAppDetails(context) }
}

private fun openAppDetails(context: Context) {
    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
        data = Uri.fromParts("package", context.packageName, null)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    runCatching { context.startActivity(intent) }
}
