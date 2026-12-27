package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Refined matte editorial squircle badge (zero neon sheen).
 */
@Composable
fun IosIconBadge(
    icon: ImageVector,
    backgroundColor: Color,
    modifier: Modifier = Modifier,
    iconTint: Color = backgroundColor,
    size: Dp = 32.dp,
    iconSize: Dp = 17.dp,
    contentDescription: String? = null
) {
    val cornerRadius = (size.value * 0.28f).dp
    // Soft tinted container for restrained editorial contrast
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(cornerRadius))
            .background(backgroundColor.copy(alpha = 0.14f))
            .border(0.75.dp, backgroundColor.copy(alpha = 0.28f), RoundedCornerShape(cornerRadius)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (iconTint == Color.White) backgroundColor else iconTint,
            modifier = Modifier.size(iconSize)
        )
    }
}
