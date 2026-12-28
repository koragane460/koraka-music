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
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.JetBrainsMono
import java.util.Calendar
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
        title = "Nyala Awal",
        rangeLabel = "1–29 hari",
        minDays = 1,
        maxDays = 29,
        paletteSummary = "Merah • Oranye • Kuning",
        description = "Api klasik hangat untuk membangun kebiasaan dengar setiap minggu.",
        colors = listOf(Color(0xFFEF4444), Color(0xFFF97316), Color(0xFFFACC15))
    ),
    DailyStreakTier(
        level = 2,
        title = "Bara Biru",
        rangeLabel = "30–89 hari",
        minDays = 30,
        maxDays = 89,
        paletteSummary = "Merah • Mawar • Biru Elektrik",
        description = "Nyala api lebih panas dengan inti biru elektrik dan aura luar.",
        colors = listOf(Color(0xFFEF4444), Color(0xFFFB7185), Color(0xFF3B82F6))
    ),
    DailyStreakTier(
        level = 3,
        title = "Api Zamrud",
        rangeLabel = "90–145 hari",
        minDays = 90,
        maxDays = 145,
        paletteSummary = "Hijau Tua • Hijau Muda • Emas",
        description = "Api emerald bertingkat dengan percikan emas menawan.",
        colors = listOf(Color(0xFF15803D), Color(0xFF4ADE80), Color(0xFFFDE047))
    ),
    DailyStreakTier(
        level = 4,
        title = "Api Kosmik",
        rangeLabel = "146–199 hari",
        minDays = 146,
        maxDays = 199,
        paletteSummary = "Ungu Royal • Magenta • Sian",
        description = "Nyala kosmik bercahaya neon dengan aura ganda dan partikel energi.",
        colors = listOf(Color(0xFF7C3AED), Color(0xFFEC4899), Color(0xFF22D3EE))
    ),
    DailyStreakTier(
        level = 5,
        title = "Legenda Koraka",
        rangeLabel = "200+ hari",
        minDays = 200,
        maxDays = null,
        paletteSummary = "Emas Prismatik • Kristal • Rose",
        description = "Tingkat tertinggi: mahkota api prismatik berkilau penuh.",
        colors = listOf(Color(0xFFFEF08A), Color(0xFF67E8F9), Color(0xFFF472B6))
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
        title = "Api Hangat",
        targetDays = 3,
        label = "3d",
        paletteSummary = "Mawar • Oranye • Kuning",
        colors = listOf(Color(0xFFFB7185), Color(0xFFF97316), Color(0xFFFACC15))
    ),
    FriendStreakTier(
        level = 2,
        title = "Bara Akrab",
        targetDays = 10,
        label = "10d",
        paletteSummary = "Oranye • Merah • Magenta",
        colors = listOf(Color(0xFFF97316), Color(0xFFF43F5E), Color(0xFFEC4899))
    ),
    FriendStreakTier(
        level = 3,
        title = "Nyala Biru",
        targetDays = 30,
        label = "30d",
        paletteSummary = "Langit • Biru • Indigo",
        colors = listOf(Color(0xFF38BDF8), Color(0xFF3B82F6), Color(0xFF818CF8))
    ),
    FriendStreakTier(
        level = 4,
        title = "Zamrud Emas",
        targetDays = 60,
        label = "60d",
        paletteSummary = "Hijau Tua • Hijau Muda • Emas",
        colors = listOf(Color(0xFF15803D), Color(0xFF4ADE80), Color(0xFFFDE047))
    ),
    FriendStreakTier(
        level = 5,
        title = "Prisma Abadi",
        targetDays = 100,
        label = "100d",
        paletteSummary = "Ungu • Pink • Sian",
        colors = listOf(Color(0xFFA855F7), Color(0xFFEC4899), Color(0xFF22D3EE))
    ),
    FriendStreakTier(
        level = 6,
        title = "Mahkota Legenda",
        targetDays = 200,
        label = "200d",
        paletteSummary = "Emas Prismatik • Sian • Violet",
        colors = listOf(Color(0xFFFEF08A), Color(0xFF67E8F9), Color(0xFFC084FC))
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
            animation = tween(durationMillis = if (level >= 4) 1100 else 1450, easing = FastOutSlowInEasing),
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

            // Higher-tier halo ring & ambient glow
            if (level >= 2) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(c2.copy(alpha = 0.34f * pulse), Color.Transparent),
                        center = Offset(cx, h * 0.58f),
                        radius = min(w, h) * 0.52f * pulse
                    ),
                    radius = min(w, h) * 0.52f * pulse,
                    center = Offset(cx, h * 0.58f)
                )
            }
            if (level >= 4) {
                drawCircle(
                    color = c3.copy(alpha = 0.25f),
                    radius = min(w, h) * 0.44f,
                    center = Offset(cx, h * 0.54f),
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = w * 0.04f, cap = StrokeCap.Round)
                )
            }

            // Main sculpted outer flame path
            val outerFlame = Path().apply {
                moveTo(cx, h * 0.08f)
                cubicTo(w * 0.72f, h * 0.24f, w * 0.88f, h * 0.46f, w * 0.82f, h * 0.68f)
                cubicTo(w * 0.78f, h * 0.86f, w * 0.64f, h * 0.94f, cx, h * 0.94f)
                cubicTo(w * 0.34f, h * 0.94f, w * 0.20f, h * 0.84f, w * 0.18f, h * 0.64f)
                cubicTo(w * 0.16f, h * 0.45f, w * 0.30f, h * 0.32f, w * 0.36f, h * 0.26f)
                cubicTo(w * 0.34f, h * 0.38f, w * 0.42f, h * 0.42f, w * 0.45f, h * 0.32f)
                cubicTo(w * 0.47f, h * 0.22f, w * 0.46f, h * 0.14f, cx, h * 0.08f)
                close()
            }
            drawPath(
                path = outerFlame,
                brush = Brush.verticalGradient(
                    colors = listOf(c3, c2, c1),
                    startY = h * 0.08f,
                    endY = h * 0.94f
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
                    colors = listOf(Color.White.copy(alpha = 0.92f), c3.copy(alpha = 0.90f)),
                    startY = h * 0.36f,
                    endY = h * 0.88f
                )
            )

            // Floating ember sparks for level >= 3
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
        color = cs.surfaceVariant.copy(alpha = 0.85f),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(
            width = 1.dp,
            brush = Brush.horizontalGradient(
                listOf(
                    tier.colors.first().copy(alpha = 0.65f),
                    tier.colors.last().copy(alpha = 0.65f)
                )
            )
        ),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onOpenGuide)
            .testTag("home_daily_streak_banner")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            tier.colors.first().copy(alpha = 0.14f),
                            tier.colors.last().copy(alpha = 0.09f),
                            Color.Transparent
                        )
                    )
                )
                .padding(start = 14.dp, end = 6.dp, top = 12.dp, bottom = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    tier.colors.first().copy(alpha = 0.22f),
                                    tier.colors.last().copy(alpha = 0.22f)
                                )
                            )
                        )
                        .border(0.8.dp, tier.colors.last().copy(alpha = 0.45f), RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    KorakaTieredFlame(
                        colors = tier.colors,
                        level = tier.level,
                        size = 32.dp,
                        animated = true
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = tier.colors.first().copy(alpha = 0.18f),
                            border = BorderStroke(0.75.dp, tier.colors.last().copy(alpha = 0.55f))
                        ) {
                            Text(
                                text = bracketLabel,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = JetBrainsMono,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = tier.colors.last(),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        Text(
                            text = "${safeDays} hari · ${tier.title}",
                            style = MaterialTheme.typography.titleSmall,
                            color = cs.onSurface,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(6.dp)
                                .clip(CircleShape)
                                .background(cs.background.copy(alpha = 0.7f))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(tierProgress)
                                    .height(6.dp)
                                    .clip(CircleShape)
                                    .background(Brush.horizontalGradient(tier.colors))
                            )
                        }
                        Text(
                            text = if (nextTier != null) "Menuju ${nextTier.minDays}d" else "Maksimal",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono),
                            color = cs.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }

                IconButton(
                    onClick = onOpenGuide,
                    modifier = Modifier.testTag("daily_streak_info_btn")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Info,
                        contentDescription = "Panduan api streak harian",
                        tint = cs.onSurfaceVariant,
                        modifier = Modifier.size(21.dp)
                    )
                }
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
    val safeDays = currentDays.coerceAtLeast(1)
    val activeTier = resolveDailyStreakTier(safeDays)
    val nextTier = dailyStreakTiers.firstOrNull { it.minDays > safeDays }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = cs.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Surface(
                    color = cs.surfaceVariant.copy(alpha = 0.75f),
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.dp, activeTier.colors.last().copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        activeTier.colors.first().copy(alpha = 0.16f),
                                        Color.Transparent
                                    )
                                )
                            )
                            .padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        KorakaTieredFlame(
                            colors = activeTier.colors,
                            level = activeTier.level,
                            size = 64.dp,
                            animated = true
                        )
                        Text(
                            text = "Streak Harian Koraka · $safeDays Hari",
                            style = MaterialTheme.typography.titleLarge,
                            color = cs.onSurface,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Rentang Mingguan: ${formatDailyStreakBracket(safeDays)} • Tier ${activeTier.title}",
                            style = MaterialTheme.typography.labelLarge,
                            color = activeTier.colors.last(),
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = if (nextTier != null) {
                                val rem = (nextTier.minDays - safeDays).coerceAtLeast(1)
                                "Putar musik tiap hari! Kurang $rem hari lagi untuk naik ke ${nextTier.title} (${nextTier.rangeLabel})."
                            } else {
                                "Selamat! Kamu sudah membuka evolusi api tertinggi di Koraka."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = cs.onSurfaceVariant
                        )
                    }
                }
            }

            item {
                Text(
                    text = "Evolusi Warna & Tampilan Api Harian",
                    style = MaterialTheme.typography.titleMedium,
                    color = cs.onSurface,
                    fontWeight = FontWeight.Bold
                )
            }

            items(dailyStreakTiers, key = { it.level }) { tier ->
                val unlocked = safeDays >= tier.minDays
                val isCurrent = activeTier.level == tier.level
                val progress = ((safeDays.toFloat() / tier.minDays.toFloat()).coerceIn(0f, 1f))
                Surface(
                    color = if (isCurrent) tier.colors.first().copy(alpha = 0.12f) else cs.surfaceVariant.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(
                        width = if (isCurrent) 1.2.dp else 0.75.dp,
                        color = if (isCurrent) tier.colors.last().copy(alpha = 0.7f) else cs.outlineVariant
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(cs.background.copy(alpha = 0.65f)),
                            contentAlignment = Alignment.Center
                        ) {
                            KorakaTieredFlame(
                                colors = tier.colors,
                                level = tier.level,
                                size = 36.dp,
                                animated = isCurrent
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = tier.rangeLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono),
                                    color = tier.colors.last(),
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = tier.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = cs.onSurface,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = "${tier.paletteSummary} — ${tier.description}",
                                style = MaterialTheme.typography.bodySmall,
                                color = cs.onSurfaceVariant
                            )
                            if (!unlocked) {
                                val rem = (tier.minDays - safeDays).coerceAtLeast(1)
                                Spacer(modifier = Modifier.height(2.dp))
                                LinearProgressIndicator(
                                    progress = { progress },
                                    color = tier.colors.last(),
                                    trackColor = cs.background.copy(alpha = 0.7f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(5.dp)
                                        .clip(CircleShape)
                                )
                                Text(
                                    text = "Kurang $rem hari lagi ($safeDays/${tier.minDays}d)",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono),
                                    color = cs.onSurfaceVariant
                                )
                            }
                        }
                        if (unlocked) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "Terbuka",
                                tint = tier.colors.last(),
                                modifier = Modifier.size(20.dp)
                            )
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

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .testTag("friend_streak_pill"),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = if (isActive) tier.colors.first().copy(alpha = 0.18f) else MaterialTheme.colorScheme.surfaceVariant,
            shape = CircleShape,
            border = BorderStroke(
                0.75.dp,
                if (isActive) tier.colors.last().copy(alpha = 0.6f) else MaterialTheme.colorScheme.outlineVariant
            )
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                KorakaTieredFlame(
                    colors = colors,
                    level = if (isActive) tier.level.coerceAtMost(5) else 1,
                    size = 15.dp,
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
    val safeDays = currentDays.coerceAtLeast(0)
    val isActive = safeDays >= 3
    val activeTier = if (isActive) resolveFriendStreakTier(safeDays) else friendStreakMilestones.first()
    val nextMilestone = friendStreakMilestones.firstOrNull { safeDays < it.targetDays }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = cs.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Surface(
                    color = cs.surfaceVariant.copy(alpha = 0.78f),
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(
                        1.dp,
                        if (isActive) activeTier.colors.last().copy(alpha = 0.55f) else cs.outlineVariant
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        activeTier.colors.first().copy(alpha = if (isActive) 0.16f else 0.06f),
                                        Color.Transparent
                                    )
                                )
                            )
                            .padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        KorakaTieredFlame(
                            colors = if (isActive) activeTier.colors else listOf(Color(0xFF94A3B8), Color(0xFFCBD5E1), Color(0xFFE2E8F0)),
                            level = if (isActive) activeTier.level.coerceAtMost(5) else 1,
                            size = 62.dp,
                            animated = isActive
                        )
                        Text(
                            text = "Streak Chat · $friendName",
                            style = MaterialTheme.typography.titleLarge,
                            color = cs.onSurface,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isActive) {
                                "$safeDays hari chat berturut-turut (${activeTier.title})"
                            } else {
                                "Baru $safeDays dari 3 hari untuk menyalakan Api Streak"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isActive) activeTier.colors.last() else cs.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                        if (nextMilestone != null) {
                            val remaining = (nextMilestone.targetDays - safeDays).coerceAtLeast(1)
                            val prog = (safeDays.toFloat() / nextMilestone.targetDays.toFloat()).coerceIn(0f, 1f)
                            LinearProgressIndicator(
                                progress = { prog },
                                color = nextMilestone.colors.last(),
                                trackColor = cs.background.copy(alpha = 0.7f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(CircleShape)
                            )
                            Text(
                                text = "Kurang $remaining hari lagi menuju ${nextMilestone.label} (${nextMilestone.title})",
                                style = MaterialTheme.typography.bodySmall,
                                color = cs.onSurfaceVariant
                            )
                        } else {
                            Text(
                                text = "Luar biasa! Kamu dan $friendName sudah menembus semua target streak!",
                                style = MaterialTheme.typography.bodySmall,
                                color = cs.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Target & Preview Streak Obrolan (Aktif Mulai 3 Hari)",
                    style = MaterialTheme.typography.titleSmall,
                    color = cs.onSurface,
                    fontWeight = FontWeight.Bold
                )
            }

            items(friendStreakMilestones, key = { it.targetDays }) { milestone ->
                val unlocked = safeDays >= milestone.targetDays
                val progress = (safeDays.toFloat() / milestone.targetDays.toFloat()).coerceIn(0f, 1f)
                val remaining = (milestone.targetDays - safeDays).coerceAtLeast(0)
                Surface(
                    color = if (unlocked) milestone.colors.first().copy(alpha = 0.11f) else cs.surfaceVariant.copy(alpha = 0.58f),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(
                        width = if (unlocked) 1.dp else 0.75.dp,
                        color = if (unlocked) milestone.colors.last().copy(alpha = 0.6f) else cs.outlineVariant
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(13.dp))
                                .background(cs.background.copy(alpha = 0.65f)),
                            contentAlignment = Alignment.Center
                        ) {
                            KorakaTieredFlame(
                                colors = milestone.colors,
                                level = milestone.level.coerceAtMost(5),
                                size = 34.dp,
                                animated = unlocked
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    color = milestone.colors.first().copy(alpha = 0.18f),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = milestone.label,
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono),
                                        color = milestone.colors.last(),
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                                Text(
                                    text = milestone.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = cs.onSurface,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = milestone.paletteSummary,
                                style = MaterialTheme.typography.labelSmall,
                                color = cs.onSurfaceVariant
                            )
                            LinearProgressIndicator(
                                progress = { progress },
                                color = milestone.colors.last(),
                                trackColor = cs.background.copy(alpha = 0.7f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.dp)
                                    .clip(CircleShape)
                            )
                            Text(
                                text = if (unlocked) {
                                    "Tercapai ($safeDays/${milestone.targetDays} hari)"
                                } else {
                                    "Progress $safeDays/${milestone.targetDays} hari • Kurang $remaining hari"
                                },
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono),
                                color = if (unlocked) milestone.colors.last() else cs.onSurfaceVariant
                            )
                        }
                        if (unlocked) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "Tercapai",
                                tint = milestone.colors.last(),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
