package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Surface
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.LocalKorakaStrings
import java.util.Calendar
import java.util.Locale
import kotlin.math.min

data class DailyStreakTier(
    val level: Int,
    val title: String,
    val rangeLabel: String,
    val minDays: Int,
    val maxDays: Int?,
    val paletteSummary: String,
    val description: String,
    val colors: List<Color>
)

val dailyStreakTiers = listOf(
    DailyStreakTier(
        level = 1,
        title = "Percikan",
        rangeLabel = "1d",
        minDays = 1,
        maxDays = 29,
        paletteSummary = "Amber • Oranye Hangat • Emas Muda",
        description = "Ritme harian pertama untuk menjaga kebiasaan mendengarkan musik.",
        colors = listOf(Color(0xFFD97706), Color(0xFFF59E0B), Color(0xFFFCD34D))
    ),
    DailyStreakTier(
        level = 2,
        title = "Bara",
        rangeLabel = "30d",
        minDays = 30,
        maxDays = 89,
        paletteSummary = "Tembaga • Oranye Senja • Amber",
        description = "Nyala hangat yang konsisten selama sebulan penuh.",
        colors = listOf(Color(0xFFC2410C), Color(0xFFEA580C), Color(0xFFFDBA74))
    ),
    DailyStreakTier(
        level = 3,
        title = "Nyala",
        rangeLabel = "90d",
        minDays = 90,
        maxDays = 145,
        paletteSummary = "Crimson • Koral Hangat • Emas",
        description = "Api merah tembaga yang matang dan stabil.",
        colors = listOf(Color(0xFFBE123C), Color(0xFFE11D48), Color(0xFFFDA4AF))
    ),
    DailyStreakTier(
        level = 4,
        title = "Pijar",
        rangeLabel = "146d",
        minDays = 146,
        maxDays = 199,
        paletteSummary = "Indigo Senja • Violet Halus • Lavender",
        description = "Pijar tenang bernuansa senja untuk pendengar setia.",
        colors = listOf(Color(0xFF4F46E5), Color(0xFF7C3AED), Color(0xFFC4B5FD))
    ),
    DailyStreakTier(
        level = 5,
        title = "Abadi",
        rangeLabel = "200d",
        minDays = 200,
        maxDays = null,
        paletteSummary = "Perunggu • Emas Cair • Gading",
        description = "Pencapaian tertinggi: kilau emas hangat yang abadi.",
        colors = listOf(Color(0xFFB45309), Color(0xFFEAB308), Color(0xFFFEF08A))
    )
)

fun resolveDailyStreakTier(days: Int): DailyStreakTier {
    val safe = days.coerceAtLeast(1)
    return dailyStreakTiers.lastOrNull { safe >= it.minDays } ?: dailyStreakTiers.first()
}

fun formatDailyStreakBracket(days: Int): String {
    val safe = days.coerceAtLeast(1)
    return when {
        safe == 1 -> "1d"
        safe in 2..7 -> "2d-7d"
        else -> {
            val start = ((safe - 1) / 7) * 7 + 1
            "$start-${start + 6}d"
        }
    }
}

data class FriendStreakTier(
    val level: Int,
    val title: String,
    val targetDays: Int,
    val label: String,
    val paletteSummary: String,
    val colors: List<Color>
)

val friendStreakMilestones = listOf(
    FriendStreakTier(
        level = 1,
        title = "Hangat",
        targetDays = 3,
        label = "3d",
        paletteSummary = "Amber • Oranye Hangat • Emas Muda",
        colors = listOf(Color(0xFFD97706), Color(0xFFF59E0B), Color(0xFFFCD34D))
    ),
    FriendStreakTier(
        level = 2,
        title = "Akrab",
        targetDays = 10,
        label = "10d",
        paletteSummary = "Tembaga • Oranye Senja • Persik",
        colors = listOf(Color(0xFFC2410C), Color(0xFFEA580C), Color(0xFFFDBA74))
    ),
    FriendStreakTier(
        level = 3,
        title = "Setia",
        targetDays = 30,
        label = "30d",
        paletteSummary = "Laut Tenang • Biru Halus • Langit",
        colors = listOf(Color(0xFF0369A1), Color(0xFF0284C7), Color(0xFF7DD3FC))
    ),
    FriendStreakTier(
        level = 4,
        title = "Erat",
        targetDays = 60,
        label = "60d",
        paletteSummary = "Sage Tua • Zamrud • Mint Lembut",
        colors = listOf(Color(0xFF047857), Color(0xFF10B981), Color(0xFF6EE7B7))
    ),
    FriendStreakTier(
        level = 5,
        title = "Harmoni",
        targetDays = 100,
        label = "100d",
        paletteSummary = "Indigo Senja • Violet • Lavender",
        colors = listOf(Color(0xFF4F46E5), Color(0xFF7C3AED), Color(0xFFC4B5FD))
    ),
    FriendStreakTier(
        level = 6,
        title = "Abadi",
        targetDays = 200,
        label = "200d",
        paletteSummary = "Perunggu • Emas Cair • Gading",
        colors = listOf(Color(0xFFB45309), Color(0xFFEAB308), Color(0xFFFEF08A))
    )
)

fun resolveFriendStreakTier(days: Int): FriendStreakTier {
    val safe = days.coerceAtLeast(3)
    return friendStreakMilestones.lastOrNull { safe >= it.targetDays } ?: friendStreakMilestones.first()
}

fun calculateConsecutiveChatDaysStreak(timestampsMs: List<Long>): Int {
    if (timestampsMs.isEmpty()) return 0
    val cal = Calendar.getInstance()
    val todayDay = ((cal.timeInMillis + cal.timeZone.getOffset(cal.timeInMillis)) / 86_400_000L)
    val uniqueDays = timestampsMs
        .filter { it > 0L }
        .map { ms ->
            val c = Calendar.getInstance().apply { timeInMillis = ms }
            (c.timeInMillis + c.timeZone.getOffset(c.timeInMillis)) / 86_400_000L
        }
        .distinct()
        .sortedDescending()
    if (uniqueDays.isEmpty()) return 0
    val newest = uniqueDays.first()
    if (todayDay - newest > 1L) return 0
    var streak = 1
    var prev = newest
    for (i in 1 until uniqueDays.size) {
        val d = uniqueDays[i]
        if (prev - d == 1L) {
            streak++
            prev = d
        } else {
            break
        }
    }
    return streak
}

@Composable
fun KorakaTieredFlame(
    colors: List<Color>,
    level: Int,
    size: Dp = 28.dp,
    animated: Boolean = true,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "flame_pulse")
    val flicker by transition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (level >= 4) 1050 else 1420, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "flame_flicker"
    )
    val pulse = if (animated) flicker else 1f
    val c1 = colors.getOrElse(0) { Color(0xFFEF4444) }
    val c2 = colors.getOrElse(1) { c1 }
    val c3 = colors.getOrElse(2) { c2 }

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val cx = w * 0.5f

            if (level >= 2) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(c2.copy(alpha = 0.36f * pulse), c1.copy(alpha = 0.14f), Color.Transparent),
                        center = Offset(cx, h * 0.58f),
                        radius = min(w, h) * 0.56f * pulse
                    ),
                    radius = min(w, h) * 0.56f * pulse,
                    center = Offset(cx, h * 0.58f)
                )
            }
            if (level >= 4) {
                drawCircle(
                    color = c3.copy(alpha = 0.28f),
                    radius = min(w, h) * 0.45f,
                    center = Offset(cx, h * 0.54f),
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = w * 0.038f, cap = StrokeCap.Round)
                )
            }

            // Sculpted multi-stop outer flame path
            val outerFlame = Path().apply {
                moveTo(cx, h * 0.07f)
                cubicTo(w * 0.72f, h * 0.24f, w * 0.88f, h * 0.46f, w * 0.82f, h * 0.68f)
                cubicTo(w * 0.78f, h * 0.86f, w * 0.64f, h * 0.94f, cx, h * 0.94f)
                cubicTo(w * 0.34f, h * 0.94f, w * 0.20f, h * 0.84f, w * 0.18f, h * 0.64f)
                cubicTo(w * 0.16f, h * 0.45f, w * 0.30f, h * 0.32f, w * 0.36f, h * 0.26f)
                cubicTo(w * 0.34f, h * 0.38f, w * 0.42f, h * 0.42f, w * 0.45f, h * 0.32f)
                cubicTo(w * 0.47f, h * 0.22f, w * 0.46f, h * 0.14f, cx, h * 0.07f)
                close()
            }
            drawPath(
                path = outerFlame,
                brush = Brush.verticalGradient(
                    colors = listOf(c3, c2, c1),
                    startY = h * 0.07f,
                    endY = h * 0.94f
                )
            )
            // Radial blend overlay for lush multi-tone flame depth
            drawPath(
                path = outerFlame,
                brush = Brush.radialGradient(
                    colors = listOf(c2.copy(alpha = 0.42f), Color.Transparent),
                    center = Offset(w * 0.62f, h * 0.42f),
                    radius = w * 0.5f
                )
            )

            // Secondary bright inner tongue
            val innerFlame = Path().apply {
                moveTo(cx, h * 0.36f)
                cubicTo(w * 0.64f, h * 0.48f, w * 0.68f, h * 0.66f, w * 0.62f, h * 0.79f)
                cubicTo(w * 0.57f, h * 0.88f, w * 0.43f, h * 0.88f, w * 0.38f, h * 0.79f)
                cubicTo(w * 0.33f, h * 0.68f, w * 0.37f, h * 0.50f, cx, h * 0.36f)
                close()
            }
            drawPath(
                path = innerFlame,
                brush = Brush.verticalGradient(
                    colors = listOf(Color.White.copy(alpha = 0.94f), c3.copy(alpha = 0.92f)),
                    startY = h * 0.36f,
                    endY = h * 0.88f
                )
            )

            if (level >= 3) {
                drawCircle(color = c3, radius = w * 0.055f, center = Offset(w * 0.22f, h * 0.26f * (2f - pulse)))
                drawCircle(color = c2, radius = w * 0.048f, center = Offset(w * 0.80f, h * 0.22f * pulse))
            }
            if (level >= 5) {
                drawCircle(color = Color.White.copy(alpha = 0.95f), radius = w * 0.045f, center = Offset(cx, h * 0.05f))
                drawCircle(color = c1, radius = w * 0.04f, center = Offset(w * 0.84f, h * 0.44f))
            }
        }
    }
}

/**
 * Unboxed organic Home Daily Streak row:
 * Animated multi-color flame directly on screen + unboxed bracket text ("1d" / "2d-7d") + slim gradient progress track + Info icon.
 * No outer card box, no pill boxes, no tier subtitle clutter.
 */
@Composable
fun DailyStreakHomeBanner(
    streakDays: Int,
    onOpenGuide: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    val safeDays = streakDays.coerceAtLeast(1)
    val tier = resolveDailyStreakTier(safeDays)
    val nextTier = dailyStreakTiers.firstOrNull { it.minDays > safeDays }
    val bracketLabel = formatDailyStreakBracket(safeDays)
    val tierProgress = if (nextTier != null) {
        val span = (nextTier.minDays - tier.minDays).coerceAtLeast(1)
        ((safeDays - tier.minDays).toFloat() / span.toFloat()).coerceIn(0.08f, 1f)
    } else 1f

    Surface(
        color = cs.surfaceVariant.copy(alpha = 0.62f),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(0.9.dp, tier.colors.first().copy(alpha = 0.34f)),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onOpenGuide)
            .testTag("home_daily_streak_banner")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            tier.colors.first().copy(alpha = 0.14f),
                            Color.Transparent,
                            tier.colors.last().copy(alpha = 0.06f)
                        )
                    )
                )
                .padding(start = 14.dp, end = 6.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(tier.colors.first().copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                KorakaTieredFlame(
                    colors = tier.colors,
                    level = tier.level,
                    size = 30.dp,
                    animated = true
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = tier.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = cs.onSurface,
                            fontWeight = FontWeight.Bold
                        )
                        Surface(
                            color = tier.colors.first().copy(alpha = 0.18f),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = bracketLabel,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = JetBrainsMono,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = tier.colors.last(),
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(
                        text = if (nextTier != null) "→ ${nextTier.rangeLabel}" else "Maks",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono),
                        color = cs.onSurfaceVariant
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(CircleShape)
                        .background(cs.outlineVariant.copy(alpha = 0.42f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(tierProgress)
                            .height(7.dp)
                            .clip(CircleShape)
                            .background(Brush.horizontalGradient(tier.colors))
                    )
                }
            }

            IconButton(
                onClick = onOpenGuide,
                modifier = Modifier.testTag("daily_streak_info_btn")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Info,
                    contentDescription = LocalKorakaStrings.current.streakGuideTitle,
                    tint = cs.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DailyStreakGuideSheet(
    currentDays: Int,
    onDismiss: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val strings = LocalKorakaStrings.current
    val safeDays = currentDays.coerceAtLeast(1)
    val activeTier = resolveDailyStreakTier(safeDays)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = cs.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    KorakaTieredFlame(
                        colors = activeTier.colors,
                        level = activeTier.level,
                        size = 82.dp,
                        animated = true
                    )
                    Text(
                        text = String.format(Locale.getDefault(), strings.streakDailyTitleFmt, safeDays),
                        style = MaterialTheme.typography.headlineSmall,
                        color = cs.onSurface,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = strings.streakDailySub,
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Sleek horizontal dashed milestone chain: 1d — 30d — 90d — 146d — 200d
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = strings.streakGuideTitle,
                        style = MaterialTheme.typography.labelLarge,
                        color = cs.onSurfaceVariant,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        dailyStreakTiers.forEachIndexed { idx, tier ->
                            val reached = safeDays >= tier.minDays
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                KorakaTieredFlame(
                                    colors = if (reached) tier.colors else tier.colors.map { it.copy(alpha = 0.42f) },
                                    level = tier.level,
                                    size = if (activeTier.level == tier.level) 34.dp else 26.dp,
                                    animated = activeTier.level == tier.level
                                )
                                Text(
                                    text = tier.rangeLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = JetBrainsMono,
                                        fontWeight = if (reached) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    color = if (reached) tier.colors.last() else cs.onSurfaceVariant.copy(alpha = 0.72f)
                                )
                            }
                            if (idx < dailyStreakTiers.lastIndex) {
                                Box(
                                    modifier = Modifier
                                        .height(34.dp)
                                        .padding(bottom = 14.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "—",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = cs.onSurfaceVariant.copy(alpha = 0.55f),
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                    HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.4f))
                    dailyStreakTiers.forEach { tier ->
                        val reached = safeDays >= tier.minDays
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            KorakaTieredFlame(
                                colors = tier.colors,
                                level = tier.level,
                                size = 24.dp,
                                animated = false
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${tier.rangeLabel} · ${tier.title}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (reached) tier.colors.last() else cs.onSurface,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = tier.paletteSummary,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = cs.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FriendStreakBadgePill(
    days: Int,
    showStarterProgress: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (days < 3 && !showStarterProgress) return
    val isActive = days >= 3
    val tier = if (isActive) resolveFriendStreakTier(days) else friendStreakMilestones.first()
    val colors = if (isActive) tier.colors else listOf(Color(0xFF94A3B8), Color(0xFFCBD5E1), Color(0xFFE2E8F0))

    Row(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 2.dp)
            .testTag("friend_streak_pill"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        KorakaTieredFlame(
            colors = colors,
            level = if (isActive) tier.level.coerceAtMost(5) else 1,
            size = 16.dp,
            animated = isActive
        )
        Text(
            text = if (isActive) "${days}d" else "${days}/3",
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = JetBrainsMono,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp
            ),
            color = if (isActive) tier.colors.last() else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FriendStreakGuideSheet(
    friendName: String,
    currentDays: Int,
    onDismiss: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val strings = LocalKorakaStrings.current
    val safeDays = currentDays.coerceAtLeast(0)
    val isActive = safeDays >= 3
    val activeTier = if (isActive) resolveFriendStreakTier(safeDays) else friendStreakMilestones.first()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = cs.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    KorakaTieredFlame(
                        colors = if (isActive) activeTier.colors else listOf(Color(0xFF94A3B8), Color(0xFFCBD5E1), Color(0xFFE2E8F0)),
                        level = if (isActive) activeTier.level.coerceAtMost(5) else 1,
                        size = 78.dp,
                        animated = isActive
                    )
                    Text(
                        text = String.format(Locale.getDefault(), strings.streakFriendTitleFmt, safeDays),
                        style = MaterialTheme.typography.headlineSmall,
                        color = cs.onSurface,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = String.format(Locale.getDefault(), strings.streakFriendSub, friendName),
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Sleek horizontal dashed milestone chain: 3d — 10d — 30d — 60d — 100d — 200d
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = strings.streakGuideTitle,
                        style = MaterialTheme.typography.labelLarge,
                        color = cs.onSurfaceVariant,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        friendStreakMilestones.forEachIndexed { idx, milestone ->
                            val reached = safeDays >= milestone.targetDays
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                KorakaTieredFlame(
                                    colors = if (reached) milestone.colors else milestone.colors.map { it.copy(alpha = 0.4f) },
                                    level = milestone.level.coerceAtMost(5),
                                    size = if (isActive && activeTier.targetDays == milestone.targetDays) 32.dp else 24.dp,
                                    animated = isActive && activeTier.targetDays == milestone.targetDays
                                )
                                Text(
                                    text = milestone.label,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = JetBrainsMono,
                                        fontWeight = if (reached) FontWeight.Bold else FontWeight.Medium,
                                        fontSize = 10.sp
                                    ),
                                    color = if (reached) milestone.colors.last() else cs.onSurfaceVariant.copy(alpha = 0.72f)
                                )
                            }
                            if (idx < friendStreakMilestones.lastIndex) {
                                Text(
                                    text = "—",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = cs.outlineVariant,
                                    modifier = Modifier.padding(bottom = 14.dp)
                                )
                            }
                        }
                    }
                    HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.4f))
                    friendStreakMilestones.forEach { milestone ->
                        val reached = safeDays >= milestone.targetDays
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            KorakaTieredFlame(
                                colors = milestone.colors,
                                level = milestone.level.coerceAtMost(5),
                                size = 22.dp,
                                animated = false
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${milestone.label} · ${milestone.title}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (reached) milestone.colors.last() else cs.onSurface,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = milestone.paletteSummary,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = cs.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
