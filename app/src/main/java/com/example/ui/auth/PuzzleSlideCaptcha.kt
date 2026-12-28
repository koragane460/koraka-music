package com.example.ui.auth

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.random.Random

/**
 * Interactive slide-to-fit jigsaw puzzle verification widget ("tarik puzzle")
 * used to verify real users on Email/Password sign-in without requiring any SHA-1 fingerprint.
 */
@Composable
fun PuzzleSlideCaptcha(
    verified: Boolean,
    onVerifiedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current

    var seed by remember { mutableStateOf(Random.nextInt(1, 10_000)) }
    val targetFraction = remember(seed) { 0.42f + Random(seed).nextFloat() * 0.42f } // 42%..84%
    var sliderFraction by remember(seed) { mutableFloatStateOf(0f) }
    var isFailedFlash by remember(seed) { mutableStateOf(false) }

    val animFraction by animateFloatAsState(
        targetValue = if (verified) targetFraction else sliderFraction,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 360f),
        label = "puzzle_frac"
    )
    val trackColor by animateColorAsState(
        targetValue = when {
            verified -> Color(0xFF22C55E).copy(alpha = 0.22f)
            isFailedFlash -> cs.error.copy(alpha = 0.18f)
            else -> cs.surfaceVariant
        },
        label = "puzzle_track_col"
    )
    val borderColor by animateColorAsState(
        targetValue = when {
            verified -> Color(0xFF22C55E)
            isFailedFlash -> cs.error
            else -> cs.outlineVariant
        },
        label = "puzzle_border_col"
    )

    Surface(
        color = cs.surfaceVariant.copy(alpha = 0.7f),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, borderColor.copy(alpha = 0.75f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = when {
                        verified -> "Verifikasi puzzle berhasil!"
                        isFailedFlash -> "Kurang pas, coba geser lagi"
                        else -> "Tarik puzzle ke kotak kosong"
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = when {
                        verified -> Color(0xFF22C55E)
                        isFailedFlash -> cs.error
                        else -> cs.onSurface
                    },
                    fontWeight = FontWeight.SemiBold
                )
                if (!verified) {
                    IconButton(
                        onClick = {
                            seed = Random.nextInt(1, 10_000)
                            sliderFraction = 0f
                            isFailedFlash = false
                        },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Acak ulang puzzle",
                            tint = cs.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Scenic Canvas with interlocking jigsaw hole & movable puzzle piece
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(104.dp)
                    .clip(RoundedCornerShape(14.dp))
            ) {
                val boxW = with(density) { maxWidth.toPx() }
                val boxH = with(density) { maxHeight.toPx() }
                val pieceSize = with(density) { 44.dp.toPx() }
                val maxTravel = (boxW - pieceSize - with(density) { 12.dp.toPx() }).coerceAtLeast(1f)
                val targetX = with(density) { 6.dp.toPx() } + targetFraction * maxTravel
                val currentX = with(density) { 6.dp.toPx() } + animFraction * maxTravel
                val pieceY = (boxH - pieceSize) / 2f
                val accent = cs.primary

                Canvas(modifier = Modifier.fillMaxSize()) {
                    // Rich geometric gradient art backdrop
                    drawRect(
                        brush = Brush.linearGradient(
                            colors = listOf(Color(0xFF14282E), Color(0xFF203A43), Color(0xFF2C5364)),
                            start = Offset.Zero,
                            end = Offset(size.width, size.height)
                        )
                    )
                    // Subtle decorative sound wave circles
                    drawCircle(
                        color = accent.copy(alpha = 0.25f),
                        radius = size.height * 0.68f,
                        center = Offset(size.width * 0.18f, size.height * 0.9f)
                    )
                    drawCircle(
                        color = Color(0xFF8ECAE6).copy(alpha = 0.16f),
                        radius = size.height * 0.55f,
                        center = Offset(size.width * 0.85f, size.height * 0.18f)
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = 0.08f),
                        radius = size.height * 0.35f,
                        center = Offset(size.width * 0.55f, size.height * 0.62f),
                        style = Stroke(width = 2.dp.toPx())
                    )

                    // Target jigsaw cutout hole
                    val holePath = buildPuzzlePiecePath(targetX, pieceY, pieceSize)
                    drawPath(path = holePath, color = Color.Black.copy(alpha = 0.58f))
                    drawPath(
                        path = holePath,
                        color = if (verified) Color(0xFF22C55E) else Color.White.copy(alpha = 0.72f),
                        style = Stroke(width = if (verified) 2.5.dp.toPx() else 1.5.dp.toPx())
                    )

                    // Draggable puzzle piece
                    val piecePath = buildPuzzlePiecePath(currentX, pieceY, pieceSize)
                    drawPath(
                        path = piecePath,
                        brush = Brush.linearGradient(
                            colors = if (verified) {
                                listOf(Color(0xFF22C55E), Color(0xFF16A34A))
                            } else {
                                listOf(accent, Color(0xFF38BDF8))
                            },
                            start = Offset(currentX, pieceY),
                            end = Offset(currentX + pieceSize, pieceY + pieceSize)
                        )
                    )
                    drawPath(
                        path = piecePath,
                        color = Color.White.copy(alpha = 0.92f),
                        style = Stroke(width = 2.dp.toPx())
                    )
                }
            }

            // Tactile Slider Track
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(trackColor)
                    .border(0.8.dp, borderColor.copy(alpha = 0.55f), RoundedCornerShape(24.dp))
            ) {
                val trackW = with(density) { maxWidth.toPx() }
                val thumbSize = 44.dp
                val thumbPx = with(density) { thumbSize.toPx() }
                val maxDragPx = (trackW - thumbPx - with(density) { 4.dp.toPx() }).coerceAtLeast(1f)

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (verified) "Terverifikasi" else "Geser ke kanan →",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (verified) Color(0xFF22C55E) else cs.onSurfaceVariant
                    )
                }

                // Active filled track behind thumb
                Box(
                    modifier = Modifier
                        .width(with(density) { (thumbPx * 0.5f + animFraction * maxDragPx).toDp() })
                        .height(48.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(
                            if (verified) Color(0xFF22C55E).copy(alpha = 0.25f)
                            else cs.primary.copy(alpha = 0.24f)
                        )
                )

                // Draggable thumb
                Box(
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                x = (with(density) { 2.dp.toPx() } + animFraction * maxDragPx).roundToInt(),
                                y = with(density) { 2.dp.toPx() }.roundToInt()
                            )
                        }
                        .size(thumbSize)
                        .clip(CircleShape)
                        .background(if (verified) Color(0xFF22C55E) else cs.primary)
                        .pointerInput(verified, seed) {
                            if (verified) return@pointerInput
                            detectHorizontalDragGestures(
                                onDragStart = { isFailedFlash = false },
                                onHorizontalDrag = { change, dragAmount ->
                                    change.consume()
                                    val deltaFrac = dragAmount / maxDragPx
                                    sliderFraction = (sliderFraction + deltaFrac).coerceIn(0f, 1f)
                                },
                                onDragEnd = {
                                    if (abs(sliderFraction - targetFraction) <= 0.08f) {
                                        sliderFraction = targetFraction
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        onVerifiedChange(true)
                                    } else {
                                        isFailedFlash = true
                                        sliderFraction = 0f
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    }
                                },
                                onDragCancel = {
                                    sliderFraction = 0f
                                }
                            )
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (verified) Icons.Rounded.Check else Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}

private fun buildPuzzlePiecePath(x: Float, y: Float, size: Float): Path {
    val tab = size * 0.22f
    val r = size * 0.14f
    return Path().apply {
        moveTo(x + r, y)
        lineTo(x + size * 0.36f, y)
        cubicTo(
            x + size * 0.34f, y - tab,
            x + size * 0.66f, y - tab,
            x + size * 0.64f, y
        )
        lineTo(x + size - r, y)
        quadraticTo(x + size, y, x + size, y + r)
        lineTo(x + size, y + size * 0.36f)
        cubicTo(
            x + size + tab, y + size * 0.34f,
            x + size + tab, y + size * 0.66f,
            x + size, y + size * 0.64f
        )
        lineTo(x + size, y + size - r)
        quadraticTo(x + size, y + size, x + size - r, y + size)
        lineTo(x + r, y + size)
        quadraticTo(x, y + size, x, y + size - r)
        lineTo(x, y + r)
        quadraticTo(x, y, x + r, y)
        close()
    }
}
