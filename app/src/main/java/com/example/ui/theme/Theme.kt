package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.unit.dp

enum class KorakaSurfaceStyle(val label: String) {
    LIQUID_GLASS("Liquid Glass"),
    NORMAL("Normal"),
    DEFAULT("Default");

    companion object {
        fun fromLabel(raw: String): KorakaSurfaceStyle =
            entries.firstOrNull { it.label.equals(raw, ignoreCase = true) } ?: LIQUID_GLASS
    }
}

enum class KorakaAccentPalette(
    val key: String,
    val label: String,
    val darkPrimary: Color,
    val darkOnPrimary: Color,
    val darkContainer: Color,
    val lightPrimary: Color,
    val lightOnPrimary: Color,
    val lightContainer: Color
) {
    SAGE("Sage", "Sage", KorakaSageDark, Color(0xFF0E1B16), KorakaSageContainerDark, KorakaSageLight, Color(0xFFF6FBF9), KorakaSageContainerLight),
    SLATE("Slate", "Slate", KorakaSlateDark, Color(0xFF0F1822), KorakaSlateContainerDark, KorakaSlateLight, Color(0xFFF4F7FB), KorakaSlateContainerLight),
    BRASS("Brass", "Brass", KorakaBrassDark, Color(0xFF1F180D), KorakaBrassContainerDark, KorakaBrassLight, Color(0xFFFDFBF7), KorakaBrassContainerLight),
    INK("Ink", "Ink", KorakaInkDark, Color(0xFF141517), KorakaInkContainerDark, KorakaInkLight, Color(0xFFF6F5F0), KorakaInkContainerLight);

    companion object {
        fun fromKey(raw: String): KorakaAccentPalette =
            entries.firstOrNull { it.key.equals(raw, ignoreCase = true) } ?: SAGE
    }
}

val LocalKorakaSurfaceStyle = compositionLocalOf { KorakaSurfaceStyle.LIQUID_GLASS }
val LocalIsKorakaDark = compositionLocalOf { true }
val LocalKorakaAccent = compositionLocalOf { KorakaAccentPalette.SAGE }
val LocalKorakaHasWallpaper = compositionLocalOf { false }

private fun buildDarkScheme(accent: KorakaAccentPalette): ColorScheme = darkColorScheme(
    primary = accent.darkPrimary,
    onPrimary = accent.darkOnPrimary,
    primaryContainer = accent.darkContainer,
    onPrimaryContainer = accent.darkPrimary,
    secondary = KorakaSlateDark,
    onSecondary = Color(0xFF111821),
    secondaryContainer = KorakaSlateContainerDark,
    onSecondaryContainer = KorakaSlateDark,
    tertiary = KorakaBrassDark,
    onTertiary = Color(0xFF1D170E),
    tertiaryContainer = KorakaBrassContainerDark,
    onTertiaryContainer = KorakaBrassDark,
    error = KorakaDangerDark,
    background = KorakaGraphiteBg,
    onBackground = KorakaTextPrimary,
    surface = KorakaGraphiteSurface,
    onSurface = KorakaTextPrimary,
    surfaceVariant = KorakaGraphiteCard,
    onSurfaceVariant = KorakaTextSecondary,
    surfaceContainerLowest = Color(0xFF0D0E10),
    surfaceContainerLow = KorakaGraphiteSurface,
    surfaceContainer = KorakaGraphiteCard,
    surfaceContainerHigh = KorakaGraphiteElevated,
    surfaceContainerHighest = Color(0xFF2D3138),
    outline = KorakaGraphiteOutline,
    outlineVariant = KorakaGraphiteHairline
)

private fun buildLightScheme(accent: KorakaAccentPalette): ColorScheme = lightColorScheme(
    primary = accent.lightPrimary,
    onPrimary = accent.lightOnPrimary,
    primaryContainer = accent.lightContainer,
    onPrimaryContainer = accent.lightPrimary,
    secondary = KorakaSlateLight,
    onSecondary = Color.White,
    secondaryContainer = KorakaSlateContainerLight,
    onSecondaryContainer = KorakaSlateLight,
    tertiary = KorakaBrassLight,
    onTertiary = Color.White,
    tertiaryContainer = KorakaBrassContainerLight,
    onTertiaryContainer = KorakaBrassLight,
    error = KorakaDangerLight,
    background = KorakaPaperBg,
    onBackground = Color(0xFF151618),
    surface = KorakaPaperSurface,
    onSurface = Color(0xFF151618),
    surfaceVariant = KorakaPaperCard,
    onSurfaceVariant = Color(0xFF545860),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFAF9F5),
    surfaceContainer = KorakaPaperCard,
    surfaceContainerHigh = KorakaPaperElevated,
    surfaceContainerHighest = Color(0xFFDCD8CF),
    outline = KorakaPaperOutline,
    outlineVariant = KorakaPaperHairline
)

val KorakaShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun KorakaTheme(
    themeMode: String = "Gelap",
    surfaceStyle: String = "Liquid Glass",
    accentPalette: String = "Sage",
    languageCode: String = "en",
    hasCustomWallpaper: Boolean = false,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val useDark = when (themeMode.lowercase()) {
        "terang", "light" -> false
        "otomatis", "system", "auto" -> systemDark
        else -> true
    }
    val style = KorakaSurfaceStyle.fromLabel(surfaceStyle)
    val accent = KorakaAccentPalette.fromKey(accentPalette)
    val strings = korakaStringsFor(languageCode)

    CompositionLocalProvider(
        LocalIsKorakaDark provides useDark,
        LocalKorakaSurfaceStyle provides style,
        LocalKorakaAccent provides accent,
        LocalKorakaStrings provides strings,
        LocalKorakaHasWallpaper provides hasCustomWallpaper
    ) {
        MaterialTheme(
            colorScheme = if (useDark) buildDarkScheme(accent) else buildLightScheme(accent),
            typography = KorakaTypography,
            shapes = KorakaShapes,
            content = content
        )
    }
}

/**
 * Calm, non-neon surface fill respecting Liquid Glass, Normal, and Default surface styles.
 */
@Composable
fun korakaContainerBrush(isAccent: Boolean = false): Brush {
    val style = LocalKorakaSurfaceStyle.current
    val isDark = LocalIsKorakaDark.current
    val scheme = MaterialTheme.colorScheme
    return when {
        isAccent -> SolidColor(scheme.primaryContainer.copy(alpha = if (style == KorakaSurfaceStyle.LIQUID_GLASS) 0.85f else 1f))
        style == KorakaSurfaceStyle.LIQUID_GLASS && isDark -> Brush.verticalGradient(
            listOf(Color.White.copy(alpha = 0.085f), Color.White.copy(alpha = 0.045f))
        )
        style == KorakaSurfaceStyle.LIQUID_GLASS -> Brush.verticalGradient(
            listOf(Color.White.copy(alpha = 0.82f), Color.White.copy(alpha = 0.66f))
        )
        style == KorakaSurfaceStyle.NORMAL -> SolidColor(scheme.surface)
        else -> SolidColor(scheme.surfaceContainer)
    }
}

@Composable
fun korakaBorderBrush(isAccent: Boolean = false): Brush {
    val style = LocalKorakaSurfaceStyle.current
    val isDark = LocalIsKorakaDark.current
    val scheme = MaterialTheme.colorScheme
    return when {
        isAccent -> SolidColor(scheme.primary.copy(alpha = if (isDark) 0.52f else 0.44f))
        style == KorakaSurfaceStyle.LIQUID_GLASS && isDark -> Brush.verticalGradient(
            listOf(Color.White.copy(alpha = 0.22f), Color.White.copy(alpha = 0.07f))
        )
        style == KorakaSurfaceStyle.LIQUID_GLASS -> Brush.verticalGradient(
            listOf(Color.White.copy(alpha = 0.96f), Color(0xFFD5D1C8).copy(alpha = 0.55f))
        )
        else -> SolidColor(scheme.outlineVariant)
    }
}
