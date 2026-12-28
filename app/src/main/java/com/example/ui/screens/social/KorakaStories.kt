package com.example.ui.screens.social

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.MusicTrack

const val STORY_TTL_MS = 24L * 60L * 60L * 1000L // Auto-expire after 24 hours
private const val STORY_VIEW_DURATION_MS = 6_500L

@Immutable
data class KorakaStoryItem(
    val id: String,
    val authorUid: String,
    val authorName: String,
    val authorPhotoUrl: String,
    val text: String,
    val bgHexStart: String,
    val bgHexEnd: String,
    val mediaUri: String? = null,
    val isVideo: Boolean = false,
    val songTitle: String? = null,
    val songArtist: String? = null,
    val songArtworkUrl: String? = null,
    val createdAtMs: Long = System.currentTimeMillis(),
    val expiresAtMs: Long = System.currentTimeMillis() + STORY_TTL_MS
) {
    fun isActive(nowMs: Long = System.currentTimeMillis()): Boolean = expiresAtMs > nowMs
}

private val storyGradientPresets = listOf(
    "#0F2027" to "#2C5364",
    "#3B1D5A" to "#C94B4B",
    "#134E5E" to "#71B280",
    "#1A1A2E" to "#E94560",
    "#0C0C0C" to "#3A3A3A",
    "#B24592" to "#F15F79",
    "#0F4C75" to "#3282B8"
)

/**
 * Horizontal Instagram/TikTok-style 24h Stories strip placed right under the Koraka ID card.
 */
@Composable
fun KorakaStoriesStrip(
    currentUid: String,
    ownPhotoUrl: String,
    ownName: String,
    stories: List<KorakaStoryItem>,
    onAddStory: () -> Unit,
    onOpenAuthorStories: (authorUid: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    val active = remember(stories) {
        val now = System.currentTimeMillis()
        stories.filter { it.isActive(now) }
    }
    val groupedByAuthor = remember(active) {
        active.groupBy { it.authorUid }
    }
    val myStories = groupedByAuthor[currentUid].orEmpty()
    val peerAuthors = remember(groupedByAuthor, currentUid) {
        groupedByAuthor.entries
            .filter { it.key != currentUid }
            .sortedByDescending { entry -> entry.value.maxOfOrNull { it.createdAtMs } ?: 0L }
    }

    LazyRow(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Own Story slot
        item {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .width(72.dp)
                    .clickable {
                        if (myStories.isNotEmpty()) onOpenAuthorStories(currentUid) else onAddStory()
                    }
                    .testTag("story_add_self_btn")
            ) {
                Box(modifier = Modifier.size(66.dp), contentAlignment = Alignment.Center) {
                    Box(
                        modifier = Modifier
                            .size(66.dp)
                            .clip(CircleShape)
                            .then(
                                if (myStories.isNotEmpty()) {
                                    Modifier.border(
                                        2.5.dp,
                                        Brush.linearGradient(listOf(Color(0xFF34D399), Color(0xFF38BDF8), Color(0xFFA78BFA))),
                                        CircleShape
                                    )
                                } else {
                                    Modifier.border(1.2.dp, cs.outlineVariant, CircleShape)
                                }
                            )
                            .padding(4.dp)
                            .clip(CircleShape)
                            .background(cs.surfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        if (ownPhotoUrl.isNotBlank()) {
                            AsyncImage(
                                model = ownPhotoUrl,
                                contentDescription = ownName,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Text(
                                text = ownName.take(1).uppercase().ifBlank { "K" },
                                style = MaterialTheme.typography.titleMedium,
                                color = cs.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    // Tiny "+" badge for instant Story upload
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(cs.primary)
                            .border(2.dp, cs.background, CircleShape)
                            .clickable(onClick = onAddStory),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Buat Story",
                            tint = cs.onPrimary,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(5.dp))
                Text(
                    text = if (myStories.isNotEmpty()) "Story (${myStories.size})" else "Buat Story",
                    style = MaterialTheme.typography.labelSmall,
                    color = cs.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Peer Stories with vibrant IG gradient rings
        items(peerAuthors, key = { it.key }) { (authorUid, list) ->
            val latest = list.maxByOrNull { it.createdAtMs } ?: list.first()
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .width(72.dp)
                    .clickable { onOpenAuthorStories(authorUid) }
            ) {
                Box(
                    modifier = Modifier
                        .size(66.dp)
                        .clip(CircleShape)
                        .border(
                            2.5.dp,
                            Brush.linearGradient(listOf(Color(0xFFF59E0B), Color(0xFFEC4899), Color(0xFF8B5CF6))),
                            CircleShape
                        )
                        .padding(4.dp)
                        .clip(CircleShape)
                        .background(cs.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    if (latest.authorPhotoUrl.isNotBlank()) {
                        AsyncImage(
                            model = latest.authorPhotoUrl,
                            contentDescription = latest.authorName,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Text(
                            text = latest.authorName.take(1).uppercase().ifBlank { "F" },
                            style = MaterialTheme.typography.titleMedium,
                            color = cs.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(modifier = Modifier.height(5.dp))
                Text(
                    text = latest.authorName.substringBefore(" "),
                    style = MaterialTheme.typography.labelSmall,
                    color = cs.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Full-screen Instagram/TikTok-style 24h Story Viewer with segmented smooth progress bars
 * (2 stories = 50% each, 3 = 33.3%, 4 = 25%, etc.), tap left/right navigation, and hold-to-pause.
 */
@Composable
fun KorakaStoryViewerOverlay(
    stories: List<KorakaStoryItem>,
    currentUid: String,
    onClose: () -> Unit,
    onDeleteStory: (String) -> Unit
) {
    if (stories.isEmpty()) {
        LaunchedEffect(Unit) { onClose() }
        return
    }

    var activeIndex by remember(stories.first().authorUid) { mutableIntStateOf(0) }
    val safeIndex = activeIndex.coerceIn(0, stories.lastIndex)
    val story = stories[safeIndex]
    var progress by remember(safeIndex, story.id) { mutableFloatStateOf(0f) }
    var isPaused by remember { mutableStateOf(false) }

    LaunchedEffect(safeIndex, story.id, isPaused) {
        if (isPaused) return@LaunchedEffect
        var startNanos = withFrameNanos { it }
        val baseProgress = progress
        while (progress < 1f) {
            val nowNanos = withFrameNanos { it }
            val elapsedMs = ((nowNanos - startNanos) / 1_000_000L).toFloat()
            val next = (baseProgress + elapsedMs / STORY_VIEW_DURATION_MS.toFloat()).coerceIn(0f, 1f)
            progress = next
            if (next >= 1f) {
                if (safeIndex < stories.lastIndex) {
                    activeIndex = safeIndex + 1
                    progress = 0f
                } else {
                    onClose()
                }
                break
            }
        }
    }

    val startCol = remember(story.bgHexStart) { safeHexColor(story.bgHexStart, Color(0xFF0F2027)) }
    val endCol = remember(story.bgHexEnd) { safeHexColor(story.bgHexEnd, Color(0xFF2C5364)) }
    val remainingHours = ((story.expiresAtMs - System.currentTimeMillis()) / 3_600_000L).coerceAtLeast(0L)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(startCol, endCol)))
            .pointerInput(safeIndex, stories.size) {
                detectTapGestures(
                    onPress = {
                        isPaused = true
                        tryAwaitRelease()
                        isPaused = false
                    },
                    onTap = { offset ->
                        if (offset.x < size.width * 0.34f) {
                            if (safeIndex > 0) {
                                activeIndex = safeIndex - 1
                                progress = 0f
                            }
                        } else {
                            if (safeIndex < stories.lastIndex) {
                                activeIndex = safeIndex + 1
                                progress = 0f
                            } else {
                                onClose()
                            }
                        }
                    }
                )
            }
    ) {
        // Optional Photo / Video background
        if (!story.mediaUri.isNullOrBlank()) {
            AsyncImage(
                model = Uri.parse(story.mediaUri),
                contentDescription = story.text,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.28f))
            )
            if (story.isVideo) {
                Surface(
                    color = Color.Black.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .statusBarsPadding()
                        .padding(top = 80.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Icon(Icons.Rounded.Videocam, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                        Text("Video Story", style = MaterialTheme.typography.labelSmall, color = Color.White)
                    }
                }
            }
        }

        // Top Segmented Smooth Progress Bars (1/N each: 50% for 2, 33% for 3, etc.) + Author Header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                stories.forEachIndexed { idx, _ ->
                    val segProgress = when {
                        idx < safeIndex -> 1f
                        idx == safeIndex -> progress
                        else -> 0f
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(3.2.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Color.White.copy(alpha = 0.30f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(segProgress)
                                .height(3.2.dp)
                                .clip(RoundedCornerShape(50))
                                .background(Color.White)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    if (story.authorPhotoUrl.isNotBlank()) {
                        AsyncImage(
                            model = story.authorPhotoUrl,
                            contentDescription = story.authorName,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Text(
                            text = story.authorName.take(1).uppercase(),
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = story.authorName,
                        style = MaterialTheme.typography.titleSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Sisa ${remainingHours}j · 24j Story",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.78f)
                    )
                }
                if (story.authorUid == currentUid) {
                    IconButton(onClick = { onDeleteStory(story.id) }) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Hapus Story", tint = Color.White)
                    }
                }
                IconButton(onClick = onClose) {
                    Icon(Icons.Rounded.Close, contentDescription = "Tutup Story", tint = Color.White)
                }
            }
        }

        // Center Story Text Overlay
        if (story.text.isNotBlank()) {
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = 28.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = story.text,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        lineHeight = 34.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
            }
        }

        // Attached Koraka Song Card at Bottom
        if (!story.songTitle.isNullOrBlank()) {
            Surface(
                color = Color.Black.copy(alpha = 0.56f),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.24f)),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 28.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.White.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (!story.songArtworkUrl.isNullOrBlank()) {
                            AsyncImage(
                                model = story.songArtworkUrl,
                                contentDescription = story.songTitle,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = Color.White)
                        }
                    }
                    Column(modifier = Modifier.weight(1f, fill = false)) {
                        Text(
                            text = story.songTitle,
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = story.songArtist.orEmpty(),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.78f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color(0xFF34D399), modifier = Modifier.size(22.dp))
                }
            }
        }
    }
}

/**
 * Story Composer sheet supporting text, background gradient color, attached Koraka song,
 * and zero-permission Photo / Video picker via Android Photo Picker.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KorakaStoryComposerSheet(
    currentTrack: MusicTrack?,
    onPublish: (text: String, bgStart: String, bgEnd: String, mediaUri: String?, isVideo: Boolean, attachTrack: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    var text by remember { mutableStateOf("") }
    var selectedPresetIdx by remember { mutableIntStateOf(0) }
    var pickedMediaUri by remember { mutableStateOf<Uri?>(null) }
    var isVideo by remember { mutableStateOf(false) }
    var attachSong by remember { mutableStateOf(currentTrack != null) }

    val mediaPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            pickedMediaUri = uri
            isVideo = uri.toString().contains("video", ignoreCase = true)
        }
    }

    val (bgStart, bgEnd) = storyGradientPresets[selectedPresetIdx]

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = cs.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Buat Story 24 Jam",
                style = MaterialTheme.typography.titleLarge,
                color = cs.onSurface,
                fontWeight = FontWeight.Bold
            )

            // Live Mini Preview Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Brush.verticalGradient(listOf(safeHexColor(bgStart, Color.Black), safeHexColor(bgEnd, Color.DarkGray))))
                    .border(0.8.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(20.dp)),
                contentAlignment = Alignment.Center
            ) {
                if (pickedMediaUri != null) {
                    AsyncImage(
                        model = pickedMediaUri,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.25f)))
                }
                Text(
                    text = text.ifBlank { "Tulis cerita, lirik, atau momenmu..." },
                    style = MaterialTheme.typography.titleMedium,
                    color = if (text.isBlank()) Color.White.copy(alpha = 0.6f) else Color.White,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 18.dp)
                )
                if (attachSong && currentTrack != null) {
                    Surface(
                        color = Color.Black.copy(alpha = 0.56f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = Color(0xFF34D399), modifier = Modifier.size(14.dp))
                            Text(
                                text = "${currentTrack.title} · ${currentTrack.artist}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // Color Gradient Picker
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(storyGradientPresets.size) { idx ->
                    val (s, e) = storyGradientPresets[idx]
                    val selected = idx == selectedPresetIdx
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(safeHexColor(s, Color.Black), safeHexColor(e, Color.Gray))))
                            .border(
                                width = if (selected) 2.5.dp else 1.dp,
                                color = if (selected) cs.primary else Color.White.copy(alpha = 0.3f),
                                shape = CircleShape
                            )
                            .clickable { selectedPresetIdx = idx }
                    )
                }
            }

            // Text input
            OutlinedTextField(
                value = text,
                onValueChange = { if (it.length <= 200) text = it },
                placeholder = { Text("Tulis teks untuk Story kamu...") },
                maxLines = 3,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = cs.primary,
                    unfocusedBorderColor = cs.outlineVariant
                ),
                modifier = Modifier.fillMaxWidth()
            )

            // Media & Song attachment row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        mediaPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo))
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Icon(Icons.Rounded.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (pickedMediaUri != null) "Ganti Media" else "Foto/Video", maxLines = 1)
                }
                if (currentTrack != null) {
                    OutlinedButton(
                        onClick = { attachSong = !attachSong },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, if (attachSong) cs.primary else cs.outlineVariant),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Icon(
                            Icons.Rounded.MusicNote,
                            contentDescription = null,
                            tint = if (attachSong) cs.primary else cs.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (attachSong) "Lagu Aktif" else "Semat Lagu", maxLines = 1)
                    }
                }
            }

            Button(
                onClick = {
                    if (text.isNotBlank() || pickedMediaUri != null || (attachSong && currentTrack != null)) {
                        onPublish(text.trim(), bgStart, bgEnd, pickedMediaUri?.toString(), isVideo, attachSong && currentTrack != null)
                        onDismiss()
                    }
                },
                enabled = text.isNotBlank() || pickedMediaUri != null || (attachSong && currentTrack != null),
                colors = ButtonDefaults.buttonColors(containerColor = cs.primary, contentColor = cs.onPrimary),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Icon(Icons.Rounded.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Bagikan Story (24 Jam)", fontWeight = FontWeight.Bold)
            }
        }
    }
}

private fun safeHexColor(hex: String, fallback: Color): Color = runCatching {
    Color(android.graphics.Color.parseColor(hex))
}.getOrDefault(fallback)
