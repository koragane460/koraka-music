package com.example.ui.screens.music

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.local.AudioSettings
import com.example.ui.island.DynamicIslandSnapshot
import com.example.ui.island.DynamicIslandStyleConfig
import com.example.ui.island.KorakaDynamicIslandCard
import com.example.ui.island.KorakaPlaybackBridge
import com.example.ui.island.parseSafeColor
import com.example.ui.theme.JetBrainsMono

private val islandBgPresets = listOf(
    "#08090B" to "Black",
    "#0D1B2A" to "Navy",
    "#0E1E19" to "Forest",
    "#1E1024" to "Plum",
    "#F4F5F7" to "Light"
)

private val islandAccentPresets = listOf(
    "#6FA888" to "Sage",
    "#FF6B6B" to "Coral",
    "#4ECDC4" to "Cyan",
    "#EAB308" to "Gold",
    "#A78BFA" to "Violet"
)

private val islandSizeOptions = listOf("Kecil", "Normal", "Besar")
private val islandSpinOptions = listOf("Lambat", "Normal", "Cepat")

@Composable
internal fun DynamicIslandSubPage(
    audioSettings: AudioSettings,
    actions: SettingsActions
) {
    val cs = MaterialTheme.colorScheme
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var hasOverlayPermission by remember { mutableStateOf(KorakaPlaybackBridge.canDrawOverlay(context)) }
    var previewExpanded by remember { mutableStateOf(false) }
    var previewDismissed by remember { mutableStateOf(false) }
    var previewPlaying by remember { mutableStateOf(true) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasOverlayPermission = KorakaPlaybackBridge.canDrawOverlay(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val sampleLyrics = remember {
        listOf(
            "I like you and you like me too",
            "Dancing softly under midnight glow",
            "Keep this melody close tonight"
        )
    }
    var previewLyricIdx by remember { mutableStateOf(0) }
    androidx.compose.runtime.LaunchedEffect(previewPlaying, previewExpanded) {
        if (previewPlaying && previewExpanded) {
            while (true) {
                kotlinx.coroutines.delay(3200)
                previewLyricIdx = (previewLyricIdx + 1) % sampleLyrics.size
            }
        }
    }

    val liveSnapshot = remember(audioSettings, previewPlaying, previewLyricIdx) {
        val current = KorakaPlaybackBridge.snapshot.value
        DynamicIslandSnapshot(
            hasTrack = true,
            trackId = "preview_di",
            title = current.title.ifBlank { "Secret Door" },
            artist = current.artist.ifBlank { "Arctic Monkeys" },
            artworkUrl = current.artworkUrl,
            currentLyricLine = current.currentLyricLine.ifBlank { sampleLyrics[previewLyricIdx] },
            positionMs = if (current.positionMs > 0L) current.positionMs else 84_000L,
            durationMs = if (current.durationMs > 0L) current.durationMs else 223_000L,
            isPlaying = previewPlaying,
            isBuffering = false,
            hasError = false,
            style = DynamicIslandStyleConfig(
                enabled = audioSettings.dynamicIslandEnabled,
                backgroundHex = audioSettings.dynamicIslandColorHex,
                accentHex = audioSettings.dynamicIslandAccentHex,
                sizePreset = audioSettings.dynamicIslandSize,
                spinSpeed = audioSettings.dynamicIslandSpinSpeed,
                showTime = audioSettings.dynamicIslandShowTime,
                opacity = audioSettings.dynamicIslandOpacity.coerceIn(0.80f, 1.0f)
            )
        )
    }

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 148.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // LIVE INTERACTIVE PREVIEW STAGE
        item {
            Surface(
                color = cs.surfaceVariant,
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(0.9.dp, cs.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFF172026), Color(0xFF0C1013))
                            )
                        )
                        .padding(horizontal = 16.dp, vertical = 22.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = "PREVIEW LANGSUNG",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMono,
                                letterSpacing = 1.6.sp
                            ),
                            color = Color.White.copy(alpha = 0.65f)
                        )

                        if (previewDismissed) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "Dynamic Island berhenti (simulasi tarik ke atas).",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.8f)
                                )
                                Button(
                                    onClick = {
                                        previewDismissed = false
                                        previewPlaying = true
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = cs.primary)
                                ) {
                                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Tampilkan Lagi")
                                }
                            }
                        } else {
                            KorakaDynamicIslandCard(
                                snapshot = liveSnapshot,
                                expanded = previewExpanded,
                                onExpandedChange = { previewExpanded = it },
                                onPlayPause = { previewPlaying = !previewPlaying },
                                onRetry = { previewPlaying = true },
                                onNext = {},
                                onPrevious = {},
                                onStopTotal = {
                                    previewDismissed = true
                                    previewPlaying = false
                                }
                            )
                        }

                        Text(
                            text = "Ketuk untuk perbesar/perkecil • Tarik ke atas untuk stop",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.56f)
                        )
                    }
                }
            }
        }

        // Overlay Permission Status Card
        item {
            SettingsGroupCard {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (hasOverlayPermission) Color(0xFF22C55E).copy(alpha = 0.18f) else cs.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Layers,
                                contentDescription = null,
                                tint = if (hasOverlayPermission) Color(0xFF22C55E) else cs.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (hasOverlayPermission) "Izin Tampil di Atas Aplikasi Aktif" else "Aktifkan Tampil di Atas Aplikasi",
                                style = MaterialTheme.typography.titleSmall,
                                color = cs.onSurface,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = if (hasOverlayPermission) {
                                    "Dynamic Island akan muncul saat kamu keluar dari Koraka."
                                } else {
                                    "Diperlukan agar Dynamic Island tetap tampil di luar Koraka."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = cs.onSurfaceVariant
                            )
                        }
                    }

                    if (!hasOverlayPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        Button(
                            onClick = {
                                val intent = Intent(
                                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                    Uri.parse("package:${context.packageName}")
                                )
                                runCatching { context.startActivity(intent) }
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Text("Buka Pengaturan Izin Overlay", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }

        // Main Switch + Timer Switch
        item {
            SettingsGroupCard {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Aktifkan Dynamic Island",
                            style = MaterialTheme.typography.titleSmall,
                            color = cs.onSurface,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Muncul mengambang saat audio berjalan di latar belakang",
                            style = MaterialTheme.typography.bodySmall,
                            color = cs.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = audioSettings.dynamicIslandEnabled,
                        onCheckedChange = actions.onDynamicIslandEnabledChange,
                        colors = SwitchDefaults.colors(checkedTrackColor = cs.primary)
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.Timer, contentDescription = null, tint = cs.primary, modifier = Modifier.size(20.dp))
                        Column {
                            Text(
                                text = "Tampilkan Durasi / Menit",
                                style = MaterialTheme.typography.titleSmall,
                                color = cs.onSurface,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Lihat menit lagu langsung di mode kecil & besar",
                                style = MaterialTheme.typography.bodySmall,
                                color = cs.onSurfaceVariant
                            )
                        }
                    }
                    Switch(
                        checked = audioSettings.dynamicIslandShowTime,
                        onCheckedChange = actions.onDynamicIslandShowTimeChange,
                        colors = SwitchDefaults.colors(checkedTrackColor = cs.primary)
                    )
                }
            }
        }

        // Background & Accent Color Pickers
        item {
            SettingsGroupCard {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "Warna Latar",
                        style = MaterialTheme.typography.titleSmall,
                        color = cs.onSurface,
                        fontWeight = FontWeight.SemiBold
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        islandBgPresets.forEach { (hex, label) ->
                            val selected = audioSettings.dynamicIslandColorHex.equals(hex, ignoreCase = true)
                            ColorSwatchDot(
                                color = parseSafeColor(hex, Color(0xFF0E1014)),
                                label = label,
                                selected = selected,
                                onClick = { actions.onDynamicIslandColorChange(hex) }
                            )
                        }
                    }

                    Text(
                        text = "Warna Aksen & Progres",
                        style = MaterialTheme.typography.titleSmall,
                        color = cs.onSurface,
                        fontWeight = FontWeight.SemiBold
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        islandAccentPresets.forEach { (hex, label) ->
                            val selected = audioSettings.dynamicIslandAccentHex.equals(hex, ignoreCase = true)
                            ColorSwatchDot(
                                color = parseSafeColor(hex, Color(0xFF6FA888)),
                                label = label,
                                selected = selected,
                                onClick = { actions.onDynamicIslandAccentChange(hex) }
                            )
                        }
                    }
                }
            }
        }

        // Size, Cassette Spin Speed, and Opacity
        item {
            SettingsGroupCard {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "Ukuran Dynamic Island",
                        style = MaterialTheme.typography.titleSmall,
                        color = cs.onSurface,
                        fontWeight = FontWeight.SemiBold
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        islandSizeOptions.forEach { opt ->
                            val active = audioSettings.dynamicIslandSize == opt
                            IslandChoicePill(
                                label = opt,
                                active = active,
                                onClick = { actions.onDynamicIslandSizeChange(opt) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Text(
                        text = "Kecepatan Putar Kaset",
                        style = MaterialTheme.typography.titleSmall,
                        color = cs.onSurface,
                        fontWeight = FontWeight.SemiBold
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        islandSpinOptions.forEach { opt ->
                            val active = audioSettings.dynamicIslandSpinSpeed == opt
                            IslandChoicePill(
                                label = opt,
                                active = active,
                                onClick = { actions.onDynamicIslandSpinSpeedChange(opt) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Opasitas",
                                style = MaterialTheme.typography.titleSmall,
                                color = cs.onSurface,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "${(audioSettings.dynamicIslandOpacity * 100).toInt()}%",
                                style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMono),
                                color = cs.primary
                            )
                        }
                        Slider(
                            value = audioSettings.dynamicIslandOpacity.coerceIn(0.80f, 1.0f),
                            onValueChange = actions.onDynamicIslandOpacityChange,
                            valueRange = 0.80f..1.0f,
                            colors = SliderDefaults.colors(thumbColor = cs.primary, activeTrackColor = cs.primary)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ColorSwatchDot(
    color: Color,
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(color)
                .border(
                    width = if (selected) 2.5.dp else 1.dp,
                    color = if (selected) cs.primary else cs.outlineVariant,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            if (selected) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = label,
                    tint = if (color.luminance() > 0.55f) Color.Black else Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) cs.primary else cs.onSurfaceVariant,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
        )
    }
}

@Composable
private fun IslandChoicePill(
    label: String,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    Surface(
        color = if (active) cs.primary else cs.surface,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(0.8.dp, if (active) cs.primary else cs.outlineVariant),
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (active) cs.onPrimary else cs.onSurface,
                fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal
            )
        }
    }
}
