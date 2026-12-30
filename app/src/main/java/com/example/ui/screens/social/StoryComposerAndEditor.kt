package com.example.ui.screens.social

import android.content.Context
import android.media.MediaMetadataRetriever
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.EmojiEmotions
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.data.local.KorakaPersistedStoryMedia
import com.example.data.model.MusicTrack
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

@Immutable
data class SelectedStoryMedia(
    val id: String,
    val uri: Uri,
    val isVideo: Boolean,
    val durationMs: Long = 0L
)

@Immutable
data class StoryTextOverlay(
    val id: String,
    val text: String,
    val colorHex: String = "#FFFFFF",
    val outlineHex: String = "#000000",
    val hasOutline: Boolean = true,
    val hasShadow: Boolean = true,
    val fontSizeSp: Float = 24f,
    val fontStyleIndex: Int = 0, // 0=Sans, 1=Serif, 2=Mono, 3=Cursive
    val offsetX: Float = 0f,
    val offsetY: Float = 0f
)

@Immutable
data class StorySlideDraft(
    val id: String,
    val mediaUri: String?,
    val isVideo: Boolean,
    val bgStart: String,
    val bgEnd: String,
    val textOverlays: List<StoryTextOverlay>,
    val attachTrack: Boolean,
    val caption: String = "",
    val colorFilter: String = "Original",
    val privacy: String = "Semua Teman",
    val stickers: List<String> = emptyList(),
    val selectedSong: MusicTrack? = null,
    val songTrimStartMs: Long = 0L,
    val songTrimDurationMs: Long = 15_000L,
    val songVolume: Float = 1.0f
)

@Immutable
data class PendingStoryUpload(
    val id: String,
    val authorUid: String,
    val previewUri: String?,
    val isVideo: Boolean,
    val bgStart: String,
    val bgEnd: String,
    val progressPercent: Int,
    val caption: String = ""
)

private val overlayColorPalette = listOf(
    "#FFFFFF", "#111827", "#FDE047", "#34D399", "#38BDF8", "#FB7185", "#C084FC", "#F97316"
)

private val storyFilterOptions = listOf("Original", "Warm", "Mono", "Cool", "Vivid", "Night")
private val storyPrivacyOptions = listOf("Semua Teman", "Teman Dekat", "Hanya Saya")
private val storyStickerPalette = listOf("🔥", "✨", "❤️", "🎵", "🎧", "🌙", "💫", "🌊", "🌸", "🥂")

private fun parseHex(hex: String, fallback: Color = Color.White): Color = runCatching {
    Color(android.graphics.Color.parseColor(hex))
}.getOrDefault(fallback)

private fun overlayFontFamily(index: Int): FontFamily = when (index) {
    1 -> FontFamily.Serif
    2 -> FontFamily.Monospace
    3 -> FontFamily.Cursive
    else -> FontFamily.SansSerif
}

private fun formatVideoDurationBadge(durationMs: Long): String {
    if (durationMs <= 0L) return "0:00"
    val totalSec = (durationMs / 1000L).coerceAtLeast(1L)
    val mins = totalSec / 60L
    val secs = totalSec % 60L
    return String.format(Locale.US, "%d:%02d", mins, secs)
}

private fun resolveVideoDurationMs(context: Context, uri: Uri): Long = runCatching {
    val retriever = MediaMetadataRetriever()
    try {
        retriever.setDataSource(context, uri)
        retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L
    } finally {
        runCatching { retriever.release() }
    }
}.getOrDefault(0L)

private fun storyColorFilterMatrix(name: String): ColorMatrix? = when (name) {
    "Mono" -> ColorMatrix().apply { setToSaturation(0f) }
    "Warm" -> ColorMatrix(
        floatArrayOf(
            1.10f, 0f, 0f, 0f, 10f,
            0f, 1.02f, 0f, 0f, 4f,
            0f, 0f, 0.88f, 0f, 0f,
            0f, 0f, 0f, 1f, 0f
        )
    )
    "Cool" -> ColorMatrix(
        floatArrayOf(
            0.90f, 0f, 0f, 0f, 0f,
            0f, 1.00f, 0f, 0f, 4f,
            0f, 0f, 1.14f, 0f, 10f,
            0f, 0f, 0f, 1f, 0f
        )
    )
    "Vivid" -> ColorMatrix().apply { setToSaturation(1.38f) }
    "Night" -> ColorMatrix(
        floatArrayOf(
            0.82f, 0f, 0f, 0f, -8f,
            0f, 0.86f, 0f, 0f, -4f,
            0f, 0f, 1.04f, 0f, 8f,
            0f, 0f, 0f, 1f, 0f
        )
    )
    else -> null
}

/**
 * Cohesive slanted/rounded left square button shape (rounded outer-left, sleek right-slant edge).
 */
private fun slantedLeftButtonShape(slantPx: Float, radiusPx: Float): Shape = GenericShape { size, _ ->
    val r = radiusPx.coerceAtMost(size.height / 2f)
    val s = slantPx.coerceIn(0f, size.width * 0.25f)
    moveTo(r, 0f)
    lineTo(size.width, 0f)
    lineTo((size.width - s).coerceAtLeast(r), size.height)
    lineTo(r, size.height)
    quadraticTo(0f, size.height, 0f, size.height - r)
    lineTo(0f, r)
    quadraticTo(0f, 0f, r, 0f)
    close()
}

/**
 * Cohesive slanted/rounded right pill button shape (parallel left-slant edge, rounded outer-right).
 */
private fun slantedRightButtonShape(slantPx: Float, radiusPx: Float): Shape = GenericShape { size, _ ->
    val r = radiusPx.coerceAtMost(size.height / 2f)
    val s = slantPx.coerceIn(0f, size.width * 0.16f)
    moveTo(s, 0f)
    lineTo(size.width - r, 0f)
    quadraticTo(size.width, 0f, size.width, r)
    lineTo(size.width, size.height - r)
    quadraticTo(size.width, size.height, size.width - r, size.height)
    lineTo(0f, size.height)
    close()
}

@Composable
fun KorakaStoryComposerScreen(
    currentTrack: MusicTrack?,
    persistedMedia: List<KorakaPersistedStoryMedia> = emptyList(),
    availableTracks: List<MusicTrack> = emptyList(),
    favoriteTrackIds: List<String> = emptyList(),
    recentTrackIds: List<String> = emptyList(),
    onPersistNewMedia: (uris: List<Uri>, isVideo: Boolean) -> Unit = { _, _ -> },
    onToggleFavoriteTrack: (trackId: String) -> Unit = {},
    onRecordRecentTrack: (trackId: String) -> Unit = {},
    onPublishDrafts: (List<StorySlideDraft>) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val cs = MaterialTheme.colorScheme
    val density = LocalDensity.current

    var activeMediaTab by remember { mutableIntStateOf(0) } // 0 = Foto, 1 = Video
    val galleryItems = remember { mutableStateListOf<SelectedStoryMedia>() }
    val selectedOrder = remember { mutableStateListOf<SelectedStoryMedia>() }
    var isTrayOpen by remember { mutableStateOf(false) }
    var inEditorStep by remember { mutableStateOf(false) }
    var previewMedia by remember { mutableStateOf<SelectedStoryMedia?>(null) }

    LaunchedEffect(persistedMedia) {
        persistedMedia.forEach { saved ->
            if (galleryItems.none { it.id == saved.uriString }) {
                galleryItems.add(
                    SelectedStoryMedia(
                        id = saved.uriString,
                        uri = Uri.parse(saved.uriString),
                        isVideo = saved.isVideo,
                        durationMs = saved.durationMs
                    )
                )
            }
        }
    }

    val multiPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(10)
    ) { uris ->
        if (uris.isNotEmpty()) {
            onPersistNewMedia(uris, false)
            uris.forEach { uri ->
                val key = uri.toString()
                if (galleryItems.none { it.id == key }) {
                    val item = SelectedStoryMedia(id = key, uri = uri, isVideo = false)
                    galleryItems.add(0, item)
                    if (selectedOrder.none { it.id == key }) selectedOrder.add(item)
                }
            }
        }
    }

    val multiVideoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(10)
    ) { uris ->
        if (uris.isNotEmpty()) {
            onPersistNewMedia(uris, true)
            uris.forEach { uri ->
                val key = uri.toString()
                if (galleryItems.none { it.id == key }) {
                    val dur = resolveVideoDurationMs(context, uri)
                    val item = SelectedStoryMedia(id = key, uri = uri, isVideo = true, durationMs = dur)
                    galleryItems.add(0, item)
                    if (selectedOrder.none { it.id == key }) selectedOrder.add(item)
                }
            }
        }
    }

    fun toggleSelect(item: SelectedStoryMedia) {
        val idx = selectedOrder.indexOfFirst { it.id == item.id }
        if (idx >= 0) {
            selectedOrder.removeAt(idx)
            if (selectedOrder.isEmpty()) isTrayOpen = false
        } else {
            selectedOrder.add(item)
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        BackHandler {
            when {
                previewMedia != null -> previewMedia = null
                inEditorStep -> inEditorStep = false
                else -> onDismiss()
            }
        }

        if (previewMedia != null) {
            StoryMediaFullscreenPreview(
                media = previewMedia!!,
                onBack = { previewMedia = null }
            )
        } else if (!inEditorStep) {
            val filteredGallery = galleryItems.filter { if (activeMediaTab == 0) !it.isVideo else it.isVideo }
            val trayProgress by animateFloatAsState(
                targetValue = if (isTrayOpen && selectedOrder.isNotEmpty()) 1f else 0f,
                animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing),
                label = "story_tray_morph"
            )
            val iconRotation by animateFloatAsState(
                targetValue = if (isTrayOpen && selectedOrder.isNotEmpty()) 180f else 0f,
                animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing),
                label = "story_tray_icon_rot"
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF0A0D0E))
                    .statusBarsPadding()
                    .navigationBarsPadding()
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Strictly 2 balanced buttons (Foto | Video) + colored underline indicator (clean, zero clutter)
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            listOf("Foto" to Icons.Rounded.Image, "Video" to Icons.Rounded.Videocam).forEachIndexed { idx, (label, icon) ->
                                val active = activeMediaTab == idx
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .clickable { activeMediaTab = idx }
                                        .testTag(if (idx == 0) "story_tab_photo" else "story_tab_video"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                                    ) {
                                        Icon(
                                            imageVector = icon,
                                            contentDescription = label,
                                            tint = if (active) cs.primary else Color.White.copy(alpha = 0.62f),
                                            modifier = Modifier.size(19.dp)
                                        )
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                            color = if (active) Color.White else Color.White.copy(alpha = 0.62f)
                                        )
                                    }
                                }
                            }
                        }
                        Row(modifier = Modifier.fillMaxWidth().height(3.dp)) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .background(if (activeMediaTab == 0) cs.primary else Color.White.copy(alpha = 0.12f))
                            )
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .background(if (activeMediaTab == 1) cs.primary else Color.White.copy(alpha = 0.12f))
                            )
                        }
                    }

                    // Clean 3-column media grid with inline first cell "+ Tambah" tile (zero "Tutup / Pilih Galeri" strip or "Belum ada foto" box)
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(start = 2.dp, end = 2.dp, top = 2.dp, bottom = 148.dp),
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        item(key = "story_grid_add_tile") {
                            Box(
                                modifier = Modifier
                                    .aspectRatio(1f)
                                    .background(Color(0xFF141B1D))
                                    .border(0.75.dp, cs.primary.copy(alpha = 0.35f))
                                    .clickable {
                                        if (activeMediaTab == 0) {
                                            multiPhotoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                        } else {
                                            multiVideoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly))
                                        }
                                    }
                                    .testTag("story_open_picker_btn"),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(cs.primary.copy(alpha = 0.18f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Rounded.Add, contentDescription = null, tint = cs.primary, modifier = Modifier.size(22.dp))
                                    }
                                    Text(
                                        text = if (activeMediaTab == 0) "Tambah Foto" else "Tambah Video",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.85f),
                                        fontWeight = FontWeight.SemiBold,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }

                        items(filteredGallery, key = { it.id }) { item ->
                            val orderIdx = selectedOrder.indexOfFirst { it.id == item.id }
                            val isSelected = orderIdx >= 0
                            Box(
                                modifier = Modifier
                                    .aspectRatio(1f)
                                    .background(Color(0xFF161B1D))
                                    .clickable { toggleSelect(item) }
                            ) {
                                AsyncImage(
                                    model = item.uri,
                                    contentDescription = if (item.isVideo) "Video" else "Foto",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                if (isSelected) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(cs.primary.copy(alpha = 0.22f))
                                    )
                                }
                                if (item.isVideo) {
                                    Row(
                                        modifier = Modifier
                                            .align(Alignment.BottomStart)
                                            .padding(6.dp)
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(Color.Black.copy(alpha = 0.68f))
                                            .padding(horizontal = 6.dp, vertical = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(12.dp))
                                        Text(
                                            text = formatVideoDurationBadge(item.durationMs),
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                            color = Color.White,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(6.dp)
                                        .size(26.dp)
                                        .clip(CircleShape)
                                        .background(if (isSelected) cs.primary else Color.Black.copy(alpha = 0.45f))
                                        .border(
                                            width = if (isSelected) 0.dp else 1.6.dp,
                                            color = if (isSelected) Color.Transparent else Color.White.copy(alpha = 0.9f),
                                            shape = CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = "Dipilih",
                                            tint = cs.onPrimary,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Bottom Bar + Animated 1:1 Tray (ONLY visible when >= 1 media selected)
                AnimatedVisibility(
                    visible = selectedOrder.isNotEmpty(),
                    enter = slideInVertically { it } + fadeIn(tween(220)),
                    exit = slideOutVertically { it } + fadeOut(tween(180)),
                    modifier = Modifier.align(Alignment.BottomCenter)
                ) {
                    val slantPx = with(density) { 12.dp.toPx() }
                    val outerRadiusPx = with(density) { 18.dp.toPx() }
                    val leftShape = remember(slantPx, outerRadiusPx) { slantedLeftButtonShape(slantPx, outerRadiusPx) }
                    val rightShape = remember(slantPx, outerRadiusPx) { slantedRightButtonShape(slantPx, outerRadiusPx) }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF0A0D0E).copy(alpha = 0.94f))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (trayProgress > 0.01f) {
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .graphicsLayer {
                                        transformOrigin = TransformOrigin(0.05f, 1f)
                                        scaleX = 0.12f + (0.88f * trayProgress)
                                        scaleY = 0.12f + (0.88f * trayProgress)
                                        translationY = (1f - trayProgress) * 90f
                                        alpha = trayProgress.coerceIn(0f, 1f)
                                    }
                                    .testTag("story_selected_tray")
                            ) {
                                items(selectedOrder, key = { "tray_${it.id}" }) { item ->
                                    Box(
                                        modifier = Modifier
                                            .size(84.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(Color(0xFF1A2022))
                                            .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(12.dp))
                                            .clickable { previewMedia = item }
                                            .testTag("story_tray_thumb_${item.id.hashCode()}")
                                    ) {
                                        AsyncImage(
                                            model = item.uri,
                                            contentDescription = "Lihat pratinjau",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                        if (item.isVideo) {
                                            Box(
                                                modifier = Modifier
                                                    .align(Alignment.BottomStart)
                                                    .padding(4.dp)
                                                    .clip(RoundedCornerShape(5.dp))
                                                    .background(Color.Black.copy(alpha = 0.72f))
                                                    .padding(horizontal = 5.dp, vertical = 1.dp)
                                            ) {
                                                Text(
                                                    text = formatVideoDurationBadge(item.durationMs),
                                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                                    color = Color.White,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .padding(3.dp)
                                                .size(22.dp)
                                                .clip(CircleShape)
                                                .background(Color.Black.copy(alpha = 0.72f))
                                                .clickable { toggleSelect(item) },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Close,
                                                contentDescription = "Hapus dari pilihan",
                                                tint = Color.White,
                                                modifier = Modifier.size(13.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Cohesive diagonal-slashed rounded buttons
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(width = 62.dp, height = 54.dp)
                                    .clip(leftShape)
                                    .background(Color(0xFF1D2629))
                                    .border(1.dp, if (isTrayOpen) cs.primary else Color.White.copy(alpha = 0.24f), leftShape)
                                    .clickable { isTrayOpen = !isTrayOpen }
                                    .testTag("story_tray_toggle_btn"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isTrayOpen) Icons.Rounded.Close else Icons.Rounded.FilterList,
                                    contentDescription = if (isTrayOpen) "Tutup daftar pilihan" else "Lihat pilihan",
                                    tint = Color.White,
                                    modifier = Modifier
                                        .padding(end = 6.dp)
                                        .size(24.dp)
                                        .rotate(iconRotation)
                                )
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(top = 5.dp, end = 6.dp)
                                        .size(18.dp)
                                        .clip(CircleShape)
                                        .background(cs.primary),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${selectedOrder.size}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                        color = cs.onPrimary,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(54.dp)
                                    .clip(rightShape)
                                    .background(cs.primary)
                                    .clickable {
                                        isTrayOpen = false
                                        inEditorStep = true
                                    }
                                    .testTag("story_continue_editor_btn"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Lanjutkan Posting",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = cs.onPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        } else {
            StorySlideEditorStep(
                selectedMedia = selectedOrder.toList(),
                currentTrack = currentTrack,
                availableTracks = availableTracks,
                favoriteTrackIds = favoriteTrackIds,
                recentTrackIds = recentTrackIds,
                onToggleFavoriteTrack = onToggleFavoriteTrack,
                onRecordRecentTrack = onRecordRecentTrack,
                onBack = { inEditorStep = false },
                onPublish = { drafts ->
                    onPublishDrafts(drafts)
                    onDismiss()
                }
            )
        }
    }
}

@Composable
private fun StoryMediaFullscreenPreview(
    media: SelectedStoryMedia,
    onBack: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        if (media.isVideo) {
            KorakaStoryVideoPlayer(
                mediaUri = media.uri.toString(),
                isPaused = false,
                muted = false,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            AsyncImage(
                model = media.uri,
                contentDescription = "Pratinjau Penuh",
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )
        }
        // Borderless clean modern back icon (zero background box/circle)
        IconButton(
            onClick = onBack,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(8.dp)
                .size(48.dp)
                .testTag("story_preview_back_btn")
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Kembali dari pratinjau",
                tint = Color.White,
                modifier = Modifier.size(28.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StorySlideEditorStep(
    selectedMedia: List<SelectedStoryMedia>,
    currentTrack: MusicTrack?,
    availableTracks: List<MusicTrack>,
    favoriteTrackIds: List<String>,
    recentTrackIds: List<String>,
    onToggleFavoriteTrack: (String) -> Unit,
    onRecordRecentTrack: (String) -> Unit,
    onBack: () -> Unit,
    onPublish: (List<StorySlideDraft>) -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { selectedMedia.size.coerceAtLeast(1) })
    val perSlideOverlays = remember(selectedMedia) { mutableStateMapOf<String, List<StoryTextOverlay>>() }
    val perSlideStickers = remember(selectedMedia) { mutableStateMapOf<String, List<String>>() }
    val perSlideFilter = remember(selectedMedia) { mutableStateMapOf<String, String>() }
    val perSlideCaption = remember(selectedMedia) { mutableStateMapOf<String, String>() }
    var storyPrivacy by remember { mutableStateOf("Semua Teman") }

    var selectedSong by remember { mutableStateOf(currentTrack) }
    var songTrimStartMs by remember { mutableLongStateOf(0L) }
    var songTrimDurationMs by remember { mutableLongStateOf(15_000L) }
    var songVolume by remember { mutableFloatStateOf(1.0f) }

    var editingOverlayDialog by remember { mutableStateOf(false) }
    var showStickerSheet by remember { mutableStateOf(false) }
    var showPrivacySheet by remember { mutableStateOf(false) }
    var showFilterStrip by remember { mutableStateOf(false) }
    var showCaptionDialog by remember { mutableStateOf(false) }
    var showMusicSheet by remember { mutableStateOf(false) }
    var showMusicSettingsSheet by remember { mutableStateOf(false) }

    var draftText by remember { mutableStateOf("") }
    var draftColorHex by remember { mutableStateOf("#FFFFFF") }
    var draftOutline by remember { mutableStateOf(true) }
    var draftShadow by remember { mutableStateOf(true) }
    var draftFontSize by remember { mutableFloatStateOf(24f) }
    var draftFontStyle by remember { mutableIntStateOf(0) }
    var draftCaptionInput by remember { mutableStateOf("") }

    val currentMedia = selectedMedia.getOrNull(pagerState.currentPage)
    val activeFilter = currentMedia?.let { perSlideFilter[it.id] } ?: "Original"
    val activeCaption = currentMedia?.let { perSlideCaption[it.id] }.orEmpty()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF07090A))
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        // Full-bleed edge-to-edge canvas with ONLY clean floating overlays (no overlapping clipped bar!)
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF101416))
            ) { page ->
                val media = selectedMedia[page]
                val slideKey = media.id
                val overlays = perSlideOverlays[slideKey].orEmpty()
                val stickers = perSlideStickers[slideKey].orEmpty()
                val slideFilter = perSlideFilter[slideKey] ?: "Original"
                val slideCaption = perSlideCaption[slideKey].orEmpty()

                Box(modifier = Modifier.fillMaxSize()) {
                    if (media.isVideo) {
                        KorakaStoryVideoPlayer(
                            mediaUri = media.uri.toString(),
                            isPaused = page != pagerState.currentPage,
                            muted = false,
                            modifier = Modifier.fillMaxSize()
                        )
                        if (slideFilter != "Original") {
                            val tint = when (slideFilter) {
                                "Warm" -> Color(0x28FF9800)
                                "Cool" -> Color(0x282196F3)
                                "Mono" -> Color(0x38000000)
                                "Vivid" -> Color(0x18E91E63)
                                "Night" -> Color(0x420A192F)
                                else -> Color.Transparent
                            }
                            Box(modifier = Modifier.fillMaxSize().background(tint))
                        }
                    } else {
                        val cm = remember(slideFilter) { storyColorFilterMatrix(slideFilter) }
                        AsyncImage(
                            model = media.uri,
                            contentDescription = "Preview Slide ${page + 1}",
                            contentScale = ContentScale.Crop,
                            colorFilter = cm?.let { ColorFilter.colorMatrix(it) },
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    // Stickers strip
                    if (stickers.isNotEmpty()) {
                        Row(
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .padding(top = 62.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            stickers.forEach { st ->
                                Text(text = st, style = MaterialTheme.typography.headlineLarge)
                            }
                        }
                    }

                    // Per-slide TikTok-style draggable text overlays
                    overlays.forEach { ov ->
                        val textColor = parseHex(ov.colorHex, Color.White)
                        val outlineColor = parseHex(ov.outlineHex, Color.Black)
                        val fontFamily = overlayFontFamily(ov.fontStyleIndex)
                        Box(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .offset { IntOffset(ov.offsetX.roundToInt(), ov.offsetY.roundToInt()) }
                                .pointerInput(ov.id, slideKey) {
                                    detectDragGestures { change, dragAmount: Offset ->
                                        change.consume()
                                        val currentList = perSlideOverlays[slideKey].orEmpty()
                                        perSlideOverlays[slideKey] = currentList.map { existing ->
                                            if (existing.id == ov.id) {
                                                existing.copy(
                                                    offsetX = (existing.offsetX + dragAmount.x).coerceIn(-360f, 360f),
                                                    offsetY = (existing.offsetY + dragAmount.y).coerceIn(-560f, 560f)
                                                )
                                            } else existing
                                        }
                                    }
                                }
                                .padding(6.dp)
                        ) {
                            Text(
                                text = ov.text,
                                style = TextStyle(
                                    color = textColor,
                                    fontSize = ov.fontSizeSp.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontFamily = fontFamily,
                                    textAlign = TextAlign.Center,
                                    shadow = if (ov.hasShadow) Shadow(
                                        color = Color.Black.copy(alpha = 0.78f),
                                        offset = Offset(2f, 3f),
                                        blurRadius = 6f
                                    ) else null
                                ),
                                modifier = if (ov.hasOutline) {
                                    Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(outlineColor.copy(alpha = 0.52f))
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                } else Modifier
                            )
                        }
                    }

                    // Caption preview if set
                    if (slideCaption.isNotBlank()) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .background(Color.Black.copy(alpha = 0.65f))
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = slideCaption,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White,
                                textAlign = TextAlign.Center,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // Clean borderless Back button top-left
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(6.dp)
                    .size(48.dp)
                    .testTag("story_editor_back_btn")
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Kembali", tint = Color.White)
            }

            // 6 vertical right-side floating tools
            Column(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 10.dp, end = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.End
            ) {
                EditorRightToolButton(
                    icon = Icons.Rounded.TextFields,
                    label = "Teks",
                    active = false,
                    testTag = "story_add_text_overlay_btn"
                ) {
                    draftText = ""
                    editingOverlayDialog = true
                }
                EditorRightToolButton(
                    icon = Icons.Rounded.EmojiEmotions,
                    label = "Stiker",
                    active = (currentMedia?.let { perSlideStickers[it.id].orEmpty().isNotEmpty() } == true),
                    testTag = "story_tool_sticker_btn"
                ) {
                    showStickerSheet = true
                }
                EditorRightToolButton(
                    icon = when (storyPrivacy) {
                        "Hanya Saya" -> Icons.Rounded.Lock
                        "Teman Dekat" -> Icons.Rounded.Visibility
                        else -> Icons.Rounded.Public
                    },
                    label = "Privasi",
                    active = storyPrivacy != "Semua Teman",
                    testTag = "story_tool_privacy_btn"
                ) {
                    showPrivacySheet = true
                }
                EditorRightToolButton(
                    icon = Icons.Rounded.AutoFixHigh,
                    label = "Filter",
                    active = activeFilter != "Original",
                    testTag = "story_tool_filter_btn"
                ) {
                    showFilterStrip = !showFilterStrip
                }
                EditorRightToolButton(
                    icon = Icons.Rounded.EditNote,
                    label = "Deskripsi",
                    active = activeCaption.isNotBlank(),
                    testTag = "story_tool_caption_btn"
                ) {
                    draftCaptionInput = activeCaption
                    showCaptionDialog = true
                }
                EditorRightToolButton(
                    icon = Icons.Rounded.MusicNote,
                    label = "Musik",
                    active = selectedSong != null,
                    testTag = "story_tool_music_btn"
                ) {
                    showMusicSheet = true
                }
            }

            // Expandable filter chips strip above bottom edge of canvas
            androidx.compose.animation.AnimatedVisibility(
                visible = showFilterStrip && currentMedia != null,
                enter = fadeIn() + slideInVertically { it / 2 },
                exit = fadeOut() + slideOutVertically { it / 2 },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 12.dp)
            ) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp)
                ) {
                    items(storyFilterOptions) { filter ->
                        val chosen = activeFilter == filter
                        Surface(
                            color = if (chosen) cs.primary else Color.Black.copy(alpha = 0.72f),
                            shape = CircleShape,
                            border = BorderStroke(1.dp, if (chosen) cs.primary else Color.White.copy(alpha = 0.28f)),
                            modifier = Modifier
                                .height(40.dp)
                                .clip(CircleShape)
                                .clickable {
                                    currentMedia?.let { perSlideFilter[it.id] = filter }
                                }
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                                Text(
                                    text = filter,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (chosen) cs.onPrimary else Color.White,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }
        }

        // Slide dot indicator
        if (selectedMedia.size > 1) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(selectedMedia.size) { idx ->
                    val active = pagerState.currentPage == idx
                    Box(
                        modifier = Modifier
                            .size(if (active) 8.dp else 6.dp)
                            .clip(CircleShape)
                            .background(if (active) cs.primary else Color.White.copy(alpha = 0.35f))
                    )
                }
            }
        }

        // Music selector pill + Setting button cleanly above "Posting Stories"
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                color = if (selectedSong != null) cs.primary.copy(alpha = 0.18f) else Color(0xFF171D1F),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(0.9.dp, if (selectedSong != null) cs.primary else Color.White.copy(alpha = 0.2f)),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { showMusicSheet = true }
                    .testTag("story_music_pill_btn")
            ) {
                Row(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MusicNote,
                        contentDescription = null,
                        tint = if (selectedSong != null) cs.primary else Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = selectedSong?.let { "${it.title} · ${it.artist}" } ?: "Tambahkan Musik Story",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (selectedSong != null) {
                        val trimSec = (songTrimDurationMs / 1000L).coerceIn(1L, 15L)
                        Text(
                            text = "${trimSec}d",
                            style = MaterialTheme.typography.labelSmall,
                            color = cs.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            if (selectedSong != null) {
                Surface(
                    color = Color(0xFF1A2224),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(0.9.dp, cs.primary.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .height(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { showMusicSettingsSheet = true }
                        .testTag("story_music_settings_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(Icons.Rounded.Tune, contentDescription = "Setelan musik", tint = cs.primary, modifier = Modifier.size(18.dp))
                        Text("Setting", style = MaterialTheme.typography.labelMedium, color = Color.White, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        // Bottom Posting Stories button cleanly pinned at bottom
        Button(
            onClick = {
                val drafts = selectedMedia.map { media ->
                    val slideCaption = perSlideCaption[media.id].orEmpty()
                    val fallbackText = perSlideOverlays[media.id].orEmpty().firstOrNull()?.text.orEmpty()
                    StorySlideDraft(
                        id = "draft_${System.currentTimeMillis()}_${media.id.hashCode()}",
                        mediaUri = media.uri.toString(),
                        isVideo = media.isVideo,
                        bgStart = "#0F2027",
                        bgEnd = "#2C5364",
                        textOverlays = perSlideOverlays[media.id].orEmpty(),
                        attachTrack = selectedSong != null,
                        caption = slideCaption.ifBlank { fallbackText },
                        colorFilter = perSlideFilter[media.id] ?: "Original",
                        privacy = storyPrivacy,
                        stickers = perSlideStickers[media.id].orEmpty(),
                        selectedSong = selectedSong,
                        songTrimStartMs = songTrimStartMs,
                        songTrimDurationMs = songTrimDurationMs.coerceIn(1_000L, 15_000L),
                        songVolume = songVolume.coerceIn(0f, 3f)
                    )
                }
                onPublish(drafts)
            },
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = cs.primary, contentColor = cs.onPrimary),
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 12.dp, bottom = 10.dp)
                .height(52.dp)
                .testTag("story_editor_post_btn")
        ) {
            Icon(Icons.Rounded.Send, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Posting Stories",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
        }
    }

    // Dialog: Text Overlay
    if (editingOverlayDialog && currentMedia != null) {
        val slideKey = currentMedia.id
        AlertDialog(
            onDismissRequest = { editingOverlayDialog = false },
            containerColor = Color(0xFF14181A),
            title = { Text("Teks Slide ${pagerState.currentPage + 1}", color = Color.White, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = draftText,
                        onValueChange = { if (it.length <= 120) draftText = it },
                        placeholder = { Text("Tulis teks untuk slide ini...", color = Color.White.copy(alpha = 0.55f)) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = cs.primary,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.3f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(overlayColorPalette) { hex ->
                            val selected = draftColorHex == hex
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(parseHex(hex))
                                    .border(if (selected) 2.5.dp else 1.dp, if (selected) cs.primary else Color.White.copy(alpha = 0.3f), CircleShape)
                                    .clickable { draftColorHex = hex }
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Sans", "Serif", "Mono", "Skrip").forEachIndexed { idx, name ->
                            val active = draftFontStyle == idx
                            Surface(
                                color = if (active) cs.primary else Color.White.copy(alpha = 0.1f),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { draftFontStyle = idx }
                            ) {
                                Text(
                                    text = name,
                                    color = if (active) cs.onPrimary else Color.White,
                                    style = MaterialTheme.typography.labelSmall,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 8.dp)
                                )
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            color = if (draftOutline) cs.primary.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.08f),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(0.8.dp, if (draftOutline) cs.primary else Color.White.copy(alpha = 0.2f)),
                            modifier = Modifier.weight(1f).clickable { draftOutline = !draftOutline }
                        ) {
                            Text("Outline", color = Color.White, style = MaterialTheme.typography.labelMedium, textAlign = TextAlign.Center, modifier = Modifier.padding(vertical = 8.dp))
                        }
                        Surface(
                            color = if (draftShadow) cs.primary.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.08f),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(0.8.dp, if (draftShadow) cs.primary else Color.White.copy(alpha = 0.2f)),
                            modifier = Modifier.weight(1f).clickable { draftShadow = !draftShadow }
                        ) {
                            Text("Bayangan", color = Color.White, style = MaterialTheme.typography.labelMedium, textAlign = TextAlign.Center, modifier = Modifier.padding(vertical = 8.dp))
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Ukuran", color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.labelSmall)
                        Slider(
                            value = draftFontSize,
                            onValueChange = { draftFontSize = it },
                            valueRange = 16f..42f,
                            modifier = Modifier.weight(1f)
                        )
                        Text("${draftFontSize.toInt()}", color = Color.White, style = MaterialTheme.typography.labelSmall)
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (draftText.isNotBlank()) {
                            val existing = perSlideOverlays[slideKey].orEmpty()
                            perSlideOverlays[slideKey] = existing + StoryTextOverlay(
                                id = "ov_${System.currentTimeMillis()}",
                                text = draftText.trim(),
                                colorHex = draftColorHex,
                                hasOutline = draftOutline,
                                hasShadow = draftShadow,
                                fontSizeSp = draftFontSize,
                                fontStyleIndex = draftFontStyle
                            )
                        }
                        editingOverlayDialog = false
                    }
                ) { Text("Tambah", color = cs.primary, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { editingOverlayDialog = false }) { Text("Batal", color = Color.White.copy(alpha = 0.7f)) }
            }
        )
    }

    // Dialog: Caption / Deskripsi
    if (showCaptionDialog && currentMedia != null) {
        AlertDialog(
            onDismissRequest = { showCaptionDialog = false },
            containerColor = Color(0xFF14181A),
            title = { Text("Deskripsi Story", color = Color.White, fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = draftCaptionInput,
                    onValueChange = { if (it.length <= 220) draftCaptionInput = it },
                    placeholder = { Text("Tulis deskripsi singkat…", color = Color.White.copy(alpha = 0.55f)) },
                    maxLines = 4,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = cs.primary,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.3f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        perSlideCaption[currentMedia.id] = draftCaptionInput.trim()
                        showCaptionDialog = false
                    }
                ) { Text("Simpan", color = cs.primary, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showCaptionDialog = false }) { Text("Batal", color = Color.White.copy(alpha = 0.7f)) }
            }
        )
    }

    // Modal: Stiker
    if (showStickerSheet && currentMedia != null) {
        val currentStickers = perSlideStickers[currentMedia.id].orEmpty()
        ModalBottomSheet(
            onDismissRequest = { showStickerSheet = false },
            containerColor = Color(0xFF14181A)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Pilih Stiker & Emoji", color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(storyStickerPalette) { emoji ->
                        val active = emoji in currentStickers
                        Surface(
                            color = if (active) cs.primary.copy(alpha = 0.28f) else Color.White.copy(alpha = 0.08f),
                            shape = CircleShape,
                            border = BorderStroke(1.dp, if (active) cs.primary else Color.White.copy(alpha = 0.18f)),
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .clickable {
                                    perSlideStickers[currentMedia.id] = if (active) {
                                        currentStickers - emoji
                                    } else {
                                        (currentStickers + emoji).take(4)
                                    }
                                }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(emoji, style = MaterialTheme.typography.headlineSmall)
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
            }
        }
    }

    // Modal: Privasi
    if (showPrivacySheet) {
        ModalBottomSheet(
            onDismissRequest = { showPrivacySheet = false },
            containerColor = Color(0xFF14181A)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Siapa yang bisa melihat Story ini?", color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                storyPrivacyOptions.forEach { opt ->
                    val chosen = storyPrivacy == opt
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (chosen) cs.primary.copy(alpha = 0.18f) else Color.White.copy(alpha = 0.06f))
                            .clickable {
                                storyPrivacy = opt
                                showPrivacySheet = false
                            }
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(opt, color = if (chosen) cs.primary else Color.White, fontWeight = FontWeight.SemiBold)
                        if (chosen) Icon(Icons.Rounded.Check, contentDescription = null, tint = cs.primary)
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }

    // Story Music Sheet: 4 tabs (Semua | Trending | Favorit | Terakhir), Search, 20+ Trending Tracks
    if (showMusicSheet) {
        StoryMusicPickerSheet(
            availableTracks = remember(availableTracks, currentTrack) {
                (listOfNotNull(currentTrack) + availableTracks).distinctBy { it.id }
            },
            selectedTrack = selectedSong,
            favoriteTrackIds = favoriteTrackIds,
            recentTrackIds = recentTrackIds,
            onToggleFavorite = onToggleFavoriteTrack,
            onSelectTrack = { track ->
                selectedSong = track
                songTrimStartMs = 0L
                songTrimDurationMs = 15_000L
                onRecordRecentTrack(track.id)
                showMusicSheet = false
            },
            onClearSong = {
                selectedSong = null
                showMusicSheet = false
            },
            onDismiss = { showMusicSheet = false }
        )
    }

    // Story Music Settings Sheet: Volume 0% - 300% + Interactive <= 15s Waveform Cutter
    if (showMusicSettingsSheet && selectedSong != null) {
        StoryMusicSettingsSheet(
            track = selectedSong!!,
            trimStartMs = songTrimStartMs,
            trimDurationMs = songTrimDurationMs,
            volume = songVolume,
            onTrimChange = { start, dur ->
                songTrimStartMs = start
                songTrimDurationMs = dur.coerceIn(5_000L, 15_000L)
            },
            onVolumeChange = { vol -> songVolume = vol.coerceIn(0f, 3f) },
            onDismiss = { showMusicSettingsSheet = false }
        )
    }
}

@Composable
private fun EditorRightToolButton(
    icon: ImageVector,
    label: String,
    active: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 2.dp)
            .testTag(testTag)
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(if (active) cs.primary.copy(alpha = 0.28f) else Color.Black.copy(alpha = 0.48f))
                .border(0.9.dp, if (active) cs.primary else Color.White.copy(alpha = 0.24f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = label, tint = if (active) cs.primary else Color.White, modifier = Modifier.size(21.dp))
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            color = Color.White,
            maxLines = 1
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StoryMusicPickerSheet(
    availableTracks: List<MusicTrack>,
    selectedTrack: MusicTrack?,
    favoriteTrackIds: List<String>,
    recentTrackIds: List<String>,
    onToggleFavorite: (String) -> Unit,
    onSelectTrack: (MusicTrack) -> Unit,
    onClearSong: () -> Unit,
    onDismiss: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    var selectedTab by remember { mutableIntStateOf(0) } // 0=Semua, 1=Trending, 2=Favorit, 3=Terakhir
    var searchExpanded by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    val baseList = remember(availableTracks, selectedTab, favoriteTrackIds, recentTrackIds) {
        when (selectedTab) {
            1 -> availableTracks.take(24)
            2 -> availableTracks.filter { it.id in favoriteTrackIds }
            3 -> recentTrackIds.mapNotNull { id -> availableTracks.firstOrNull { it.id == id } }
            else -> availableTracks
        }
    }
    val displayed = remember(baseList, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) baseList
        else availableTracks.filter {
            it.title.lowercase().contains(q) || it.artist.lowercase().contains(q)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = Color(0xFF121618)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 18.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Musik Story",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (selectedTrack != null) {
                        TextButton(onClick = onClearSong) {
                            Text("Hapus Lagu", color = Color(0xFFFB7185))
                        }
                    }
                    IconButton(onClick = { searchExpanded = !searchExpanded }, modifier = Modifier.size(48.dp)) {
                        Icon(
                            imageVector = if (searchExpanded) Icons.Rounded.Close else Icons.Rounded.Search,
                            contentDescription = "Cari lagu story",
                            tint = Color.White
                        )
                    }
                }
            }

            AnimatedVisibility(visible = searchExpanded) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Cari judul lagu atau artis…", color = Color.White.copy(alpha = 0.55f)) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = cs.primary,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.25f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                        .testTag("story_music_search_input")
                )
            }

            // 4 underlined tabs: Semua | Trending | Favorit | Terakhir
            Row(modifier = Modifier.fillMaxWidth()) {
                listOf("Semua", "Trending", "Favorit", "Terakhir").forEachIndexed { idx, label ->
                    val active = selectedTab == idx
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { selectedTab = idx }
                            .padding(top = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (active) Color.White else Color.White.copy(alpha = 0.55f),
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(2.5.dp)
                                .background(if (active) cs.primary else Color.White.copy(alpha = 0.1f))
                        )
                    }
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(380.dp),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                if (displayed.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 48.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Belum ada lagu di daftar ini.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.6f)
                            )
                        }
                    }
                } else {
                    items(displayed, key = { it.id }) { track ->
                        val isChosen = selectedTrack?.id == track.id
                        val isFav = track.id in favoriteTrackIds
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(if (isChosen) cs.primary.copy(alpha = 0.18f) else Color.Transparent)
                                .clickable { onSelectTrack(track) }
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            AsyncImage(
                                model = track.artworkUrl,
                                contentDescription = track.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFF1F2628))
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(1.dp)
                            ) {
                                Text(
                                    text = track.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (isChosen) cs.primary else Color.White,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = track.artist,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.68f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            IconButton(
                                onClick = { onToggleFavorite(track.id) },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                    contentDescription = "Favoritkan lagu",
                                    tint = if (isFav) Color(0xFFFB7185) else Color.White.copy(alpha = 0.62f)
                                )
                            }
                        }
                        HorizontalDivider(color = Color.White.copy(alpha = 0.06f), modifier = Modifier.padding(start = 76.dp))
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StoryMusicSettingsSheet(
    track: MusicTrack,
    trimStartMs: Long,
    trimDurationMs: Long,
    volume: Float,
    onTrimChange: (startMs: Long, durationMs: Long) -> Unit,
    onVolumeChange: (Float) -> Unit,
    onDismiss: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val totalMs = track.durationMs.takeIf { it > 15_000L } ?: 180_000L
    val clampedDur = trimDurationMs.coerceIn(5_000L, 15_000L)
    val maxStart = (totalMs - clampedDur).coerceAtLeast(0L)
    val startFraction = if (totalMs > 0L) (trimStartMs.toFloat() / totalMs.toFloat()).coerceIn(0f, 1f) else 0f
    val windowFraction = if (totalMs > 0L) (clampedDur.toFloat() / totalMs.toFloat()).coerceIn(0.05f, 1f) else 0.1f

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = Color(0xFF121618)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Setelan Audio Story",
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${track.title} — ${track.artist}",
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.72f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            // Volume Slider 0% - 300%
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Volume Musik", color = Color.White, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                    Text("${(volume * 100).roundToInt()}%", color = cs.primary, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                }
                Slider(
                    value = volume.coerceIn(0f, 3f),
                    onValueChange = onVolumeChange,
                    valueRange = 0f..3f,
                    colors = SliderDefaults.colors(
                        thumbColor = cs.primary,
                        activeTrackColor = cs.primary,
                        inactiveTrackColor = Color.White.copy(alpha = 0.2f)
                    ),
                    modifier = Modifier.testTag("story_music_volume_slider")
                )
            }

            // Interactive <= 15s Waveform Audio Cutter
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Potong Bagian Lagu (Maks 15 detik)",
                        color = Color.White,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "${formatVideoDurationBadge(trimStartMs)} – ${formatVideoDurationBadge(trimStartMs + clampedDur)}",
                        color = cs.primary,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Waveform bar strip + draggable selection frame
                val barHeights = remember(track.id) {
                    val seed = track.id.hashCode()
                    List(40) { idx ->
                        val v = abs(((seed * 31 + idx * 17) xor (idx * 13)) % 100) / 100f
                        (0.28f + v * 0.72f).coerceIn(0.25f, 1f)
                    }
                }
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(74.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF1A2022))
                        .border(0.9.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(14.dp))
                        .pointerInput(totalMs, maxStart, clampedDur) {
                            detectHorizontalDragGestures { change, dragAmount ->
                                change.consume()
                                val widthPx = size.width.toFloat().coerceAtLeast(1f)
                                val deltaMs = ((dragAmount / widthPx) * totalMs).toLong()
                                val updatedStart = (trimStartMs + deltaMs).coerceIn(0L, maxStart)
                                onTrimChange(updatedStart, clampedDur)
                            }
                        }
                        .padding(horizontal = 10.dp, vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        barHeights.forEachIndexed { idx, amp ->
                            val frac = idx.toFloat() / barHeights.size.toFloat()
                            val inSelection = frac >= startFraction && frac <= (startFraction + windowFraction).coerceAtMost(1f)
                            Box(
                                modifier = Modifier
                                    .width(3.dp)
                                    .fillMaxHeight(amp)
                                    .clip(CircleShape)
                                    .background(if (inSelection) cs.primary else Color.White.copy(alpha = 0.28f))
                            )
                        }
                    }
                }

                // Duration toggle + fine start scrubber
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf(10_000L to "10d", 15_000L to "15d").forEach { (durOpt, label) ->
                        val active = clampedDur == durOpt
                        Surface(
                            color = if (active) cs.primary else Color.White.copy(alpha = 0.1f),
                            shape = CircleShape,
                            modifier = Modifier
                                .height(36.dp)
                                .clip(CircleShape)
                                .clickable {
                                    val newMax = (totalMs - durOpt).coerceAtLeast(0L)
                                    onTrimChange(trimStartMs.coerceIn(0L, newMax), durOpt)
                                }
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                                Text(label, color = if (active) cs.onPrimary else Color.White, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    Slider(
                        value = trimStartMs.toFloat().coerceIn(0f, maxStart.toFloat().coerceAtLeast(1f)),
                        onValueChange = { pos -> onTrimChange(pos.toLong().coerceIn(0L, maxStart), clampedDur) },
                        valueRange = 0f..maxStart.toFloat().coerceAtLeast(1f),
                        colors = SliderDefaults.colors(
                            thumbColor = cs.primary,
                            activeTrackColor = cs.primary,
                            inactiveTrackColor = Color.White.copy(alpha = 0.2f)
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = cs.primary, contentColor = cs.onPrimary),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Text("Terapkan Audio Story", fontWeight = FontWeight.Bold)
            }
        }
    }
}
