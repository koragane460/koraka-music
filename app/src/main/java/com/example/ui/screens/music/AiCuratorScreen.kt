package com.example.ui.screens.music

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.remote.AiTrackSuggestion
import com.example.ui.theme.JetBrainsMono
import com.example.ui.viewmodel.AiCuratorUiState

private val moodPresets = listOf(
    "Fokus Malam", "Perjalanan Jauh", "Pagi Tenang", "Latihan Berat",
    "Nostalgia 2000an", "Kopi & Hujan", "Santai Akhir Pekan", "Eksplorasi Indie"
)
private val energyOptions = listOf("Tenang", "Sedang", "Tinggi")
private val eraOptions = listOf("Semua Era", "Terbaru", "2010an", "2000an", "Klasik")

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiCuratorScreen(
    state: AiCuratorUiState,
    resolvingTrackTitle: String?,
    likedCount: Int,
    historyCount: Int,
    onBack: () -> Unit,
    onGenerate: (prompt: String, mood: String, energy: String, era: String) -> Unit,
    onPlaySuggestion: (AiTrackSuggestion) -> Unit,
    onReset: () -> Unit
) {
    BackHandler(onBack = onBack)
    val cs = MaterialTheme.colorScheme

    var customPrompt by remember { mutableStateOf("") }
    var selectedMood by remember { mutableStateOf(moodPresets.first()) }
    var selectedEnergy by remember { mutableStateOf("Sedang") }
    var selectedEra by remember { mutableStateOf("Semua Era") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(cs.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Editorial top bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "AI CURATOR / GEMINI",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = JetBrainsMono,
                        letterSpacing = 1.8.sp
                    ),
                    color = cs.primary
                )
                Text(
                    text = "Rekomendasi Personal",
                    style = MaterialTheme.typography.headlineSmall,
                    color = cs.onBackground,
                    fontWeight = FontWeight.Bold
                )
            }
            if (state is AiCuratorUiState.Success || state is AiCuratorUiState.Error) {
                IconButton(onClick = onReset, modifier = Modifier.testTag("ai_reset_btn")) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "Reset kurasi", tint = cs.onSurfaceVariant)
                }
            }
            IconButton(onClick = onBack, modifier = Modifier.testTag("ai_close_btn")) {
                Icon(Icons.Rounded.Close, contentDescription = "Tutup", tint = cs.onBackground)
            }
        }

        HorizontalDivider(color = cs.outlineVariant, thickness = 0.75.dp)

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Taste context strip
            item {
                Surface(
                    color = cs.surfaceVariant,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(0.75.dp, cs.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Konteks selera aktif",
                            style = MaterialTheme.typography.bodySmall,
                            color = cs.onSurfaceVariant
                        )
                        Text(
                            text = "$likedCount suka · $historyCount riwayat",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono),
                            color = cs.onSurface
                        )
                    }
                }
            }

            // Input Controls
            item {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    OutlinedTextField(
                        value = customPrompt,
                        onValueChange = { customPrompt = it },
                        placeholder = {
                            Text(
                                "Ceritakan suasana yang kamu mau... (misal: lagu akustik sore hari untuk kerja)",
                                color = cs.onSurfaceVariant
                            )
                        },
                        minLines = 2,
                        maxLines = 4,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = cs.surfaceVariant,
                            unfocusedContainerColor = cs.surfaceVariant,
                            focusedBorderColor = cs.primary,
                            unfocusedBorderColor = cs.outlineVariant
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ai_prompt_input")
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Suasana Cepat",
                            style = MaterialTheme.typography.labelLarge,
                            color = cs.onBackground
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            moodPresets.forEach { mood ->
                                val selected = selectedMood == mood
                                Surface(
                                    color = if (selected) cs.primary else cs.surfaceVariant,
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(
                                        0.75.dp,
                                        if (selected) cs.primary else cs.outlineVariant
                                    ),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { selectedMood = mood }
                                ) {
                                    Text(
                                        text = mood,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (selected) cs.onPrimary else cs.onSurface,
                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Energi", style = MaterialTheme.typography.labelLarge, color = cs.onBackground)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(cs.surfaceVariant)
                                    .border(0.75.dp, cs.outlineVariant, RoundedCornerShape(10.dp))
                                    .padding(3.dp)
                            ) {
                                energyOptions.forEach { energy ->
                                    val active = selectedEnergy == energy
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(if (active) cs.primary else cs.surfaceVariant)
                                            .clickable { selectedEnergy = energy }
                                            .padding(vertical = 8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = energy,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (active) cs.onPrimary else cs.onSurfaceVariant,
                                            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Era Musik", style = MaterialTheme.typography.labelLarge, color = cs.onBackground)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            eraOptions.forEach { era ->
                                val active = selectedEra == era
                                Surface(
                                    color = if (active) cs.primaryContainer else cs.surfaceVariant,
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(0.75.dp, if (active) cs.primary else cs.outlineVariant),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { selectedEra = era }
                                ) {
                                    Text(
                                        text = era,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (active) cs.primary else cs.onSurfaceVariant,
                                        fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp)
                                    )
                                }
                            }
                        }
                    }

                    Button(
                        onClick = {
                            onGenerate(customPrompt, selectedMood, selectedEnergy, selectedEra)
                        },
                        enabled = state !is AiCuratorUiState.Loading,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = cs.primary,
                            contentColor = cs.onPrimary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("ai_generate_btn")
                    ) {
                        if (state is AiCuratorUiState.Loading) {
                            CircularProgressIndicator(
                                color = cs.onPrimary,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("Merangkai kurasi...", fontWeight = FontWeight.SemiBold)
                        } else {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Buat Rekomendasi", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            // Results Section
            item {
                AnimatedContent(
                    targetState = state,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "ai_state"
                ) { current ->
                    when (current) {
                        is AiCuratorUiState.Idle -> {
                            Surface(
                                color = cs.surfaceVariant.copy(alpha = 0.5f),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(0.75.dp, cs.outlineVariant),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(20.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "Siap merancang sesi dengar baru",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = cs.onSurface,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "Pilih suasana, energi, dan era di atas — atau tulis sendiri detail musik yang kamu inginkan. Hasil akan menyertakan alasan kurasi dan tombol putar langsung.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = cs.onSurfaceVariant
                                    )
                                }
                            }
                        }
                        is AiCuratorUiState.Loading -> {
                            Surface(
                                color = cs.surfaceVariant,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(0.75.dp, cs.outlineVariant),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(20.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    CircularProgressIndicator(
                                        color = cs.primary,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Column {
                                        Text(
                                            text = "Menganalisis suasana & riwayat...",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = cs.onSurface
                                        )
                                        Text(
                                            text = "Menyusun 7 lagu nyata dengan catatan editorial.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = cs.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                        is AiCuratorUiState.Error -> {
                            Surface(
                                color = cs.surfaceVariant,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(0.9.dp, cs.error.copy(alpha = 0.45f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(18.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = "Tidak dapat memuat rekomendasi",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = cs.onSurface,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = current.message,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = cs.onSurfaceVariant
                                    )
                                    OutlinedButton(
                                        onClick = { onGenerate(customPrompt, selectedMood, selectedEnergy, selectedEra) },
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, cs.outline)
                                    ) {
                                        Text("Coba Lagi", color = cs.onSurface)
                                    }
                                }
                            }
                        }
                        is AiCuratorUiState.Success -> {
                            Surface(
                                color = cs.primaryContainer.copy(alpha = 0.55f),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(0.85.dp, cs.primary.copy(alpha = 0.35f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "SESSION RESULT",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = JetBrainsMono,
                                            letterSpacing = 1.6.sp
                                        ),
                                        color = cs.primary
                                    )
                                    Text(
                                        text = current.result.sessionTitle,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = cs.onSurface,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (current.result.curatorNote.isNotBlank()) {
                                        Text(
                                            text = current.result.curatorNote,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = cs.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (state is AiCuratorUiState.Success) {
                itemsIndexed(state.result.suggestions) { index, item ->
                    val isResolving = resolvingTrackTitle == item.title
                    Surface(
                        color = cs.surfaceVariant,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(0.75.dp, cs.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(enabled = !isResolving) { onPlaySuggestion(item) }
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "0${index + 1}",
                                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMono),
                                    color = cs.primary,
                                    modifier = Modifier.width(28.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = cs.onSurface,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = listOfNotNull(
                                            item.artist,
                                            item.year.takeIf { it.isNotBlank() }
                                        ).joinToString(" · "),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = cs.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(cs.primary),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isResolving) {
                                        CircularProgressIndicator(
                                            color = cs.onPrimary,
                                            strokeWidth = 2.dp,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Rounded.PlayArrow,
                                            contentDescription = "Cari dan putar",
                                            tint = cs.onPrimary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                            if (item.reason.isNotBlank()) {
                                Text(
                                    text = item.reason,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = cs.onSurfaceVariant
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOfNotNull(
                                    item.genre.takeIf { it.isNotBlank() },
                                    item.vibeTag.takeIf { it.isNotBlank() },
                                    item.energyLevel.takeIf { it.isNotBlank() }
                                ).forEach { tag ->
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(cs.background)
                                            .border(0.6.dp, cs.outlineVariant, RoundedCornerShape(6.dp))
                                            .padding(horizontal = 7.dp, vertical = 3.dp)
                                    ) {
                                        Text(
                                            text = tag,
                                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono),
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
    }
}
