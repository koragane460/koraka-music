package com.example.ui.screens.social

import android.content.Context
import android.media.MediaMetadataRetriever
import android.net.Uri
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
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
import com.example.data.model.MusicTrack
import java.util.Locale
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
    val caption: String = ""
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

/**
 * Full-screen two-step Story Composer:
 * 1) Zero-permission Photo/Video picker with 2 balanced top tabs + colored underline indicator,
 *    multi-select grid with circular check badges, rectangular "Lanjutkan Posting" button,
 *    and animated 1:1 thumbnail tray emerging/retracting out from the left 3-bar/X square button.
 * 2) Slide Editor with HorizontalPager, dot indicator below preview (never overlapping bottom button),
 *    and per-slide TikTok-style draggable text overlays (text, outline, shadow, size, color, font).
 */
@Composable
fun KorakaStoryComposerScreen(
    currentTrack: MusicTrack?,
    onPublishDrafts: (List<StorySlideDraft>) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val cs = MaterialTheme.colorScheme

    var activeMediaTab by remember { mutableIntStateOf(0) } // 0 = Foto, 1 = Video
    val galleryItems = remember { mutableStateListOf<SelectedStoryMedia>() }
    val selectedOrder = remember { mutableStateListOf<SelectedStoryMedia>() }
    var isTrayOpen by remember { mutableStateOf(false) }
    var inEditorStep by remember { mutableStateOf(false) }

    val multiPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(10)
    ) { uris ->
        uris.forEach { uri ->
            val key = uri.toString()
            if (galleryItems.none { it.id == key }) {
                val item = SelectedStoryMedia(id = key, uri = uri, isVideo = false)
                galleryItems.add(0, item)
                if (selectedOrder.none { it.id == key }) {
                    selectedOrder.add(item)
                }
            }
        }
    }

    val multiVideoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(10)
    ) { uris ->
        uris.forEach { uri ->
            val key = uri.toString()
            if (galleryItems.none { it.id == key }) {
                val dur = resolveVideoDurationMs(context, uri)
                val item = SelectedStoryMedia(id = key, uri = uri, isVideo = true, durationMs = dur)
                galleryItems.add(0, item)
                if (selectedOrder.none { it.id == key }) {
                    selectedOrder.add(item)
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
        if (!inEditorStep) {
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
                    // Top bar: strictly 2 balanced buttons (Foto | Video) + colored underline indicator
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
                        // Balanced underline indicator right beneath the 2 buttons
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

                    // Action strip to pick from zero-permission Android Photo Picker or close
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        OutlinedButton(
                            onClick = onDismiss,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.25f)),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = "Tutup", tint = Color.White, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Tutup", color = Color.White, style = MaterialTheme.typography.labelLarge)
                        }

                        Button(
                            onClick = {
                                if (activeMediaTab == 0) {
                                    multiPhotoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                } else {
                                    multiVideoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly))
                                }
                            },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = cs.primary, contentColor = cs.onPrimary),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("story_open_picker_btn")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (activeMediaTab == 0) "Pilih Foto Galeri" else "Pilih Video Galeri",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Multi-select gallery grid
                    if (filteredGallery.isEmpty()) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .padding(horizontal = 32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(cs.primary.copy(alpha = 0.14f))
                                    .border(1.dp, cs.primary.copy(alpha = 0.35f), RoundedCornerShape(20.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (activeMediaTab == 0) Icons.Rounded.Image else Icons.Rounded.Videocam,
                                    contentDescription = null,
                                    tint = cs.primary,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = if (activeMediaTab == 0) "Belum ada foto dipilih" else "Belum ada video dipilih",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Ketuk tombol di atas untuk memilih satu atau beberapa media langsung dari galeri HP dengan aman tanpa izin penyimpanan.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.65f),
                                textAlign = TextAlign.Center
                            )
                        }
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(3),
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(start = 2.dp, end = 2.dp, bottom = 148.dp),
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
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
                                    // Circular selection badge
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
                }

                // Bottom Bar + Animated 1:1 Tray (ONLY visible when >= 1 media selected)
                AnimatedVisibility(
                    visible = selectedOrder.isNotEmpty(),
                    enter = slideInVertically { it } + fadeIn(tween(220)),
                    exit = slideOutVertically { it } + fadeOut(tween(180)),
                    modifier = Modifier.align(Alignment.BottomCenter)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF0A0D0E).copy(alpha = 0.94f))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Thumbnail tray emerging out from the bottom-left square button and retracting smoothly back into it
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
                                            .size(82.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(Color(0xFF1A2022))
                                            .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(10.dp))
                                    ) {
                                        AsyncImage(
                                            model = item.uri,
                                            contentDescription = null,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                        // Duration bottom-left INSIDE box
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
                                        // X cancel button top-right INSIDE box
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

                        // Action row: left 1:1 tray button (3-bars morphing/rotating to X + count badge) + right rectangular Continue button
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFF1A2224))
                                    .border(1.dp, if (isTrayOpen) cs.primary else Color.White.copy(alpha = 0.25f), RoundedCornerShape(10.dp))
                                    .clickable { isTrayOpen = !isTrayOpen }
                                    .testTag("story_tray_toggle_btn"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isTrayOpen) Icons.Rounded.Close else Icons.Rounded.FilterList,
                                    contentDescription = if (isTrayOpen) "Tutup daftar pilihan" else "Lihat pilihan",
                                    tint = Color.White,
                                    modifier = Modifier
                                        .size(24.dp)
                                        .rotate(iconRotation)
                                )
                                // Count badge top-right
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(4.dp)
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

                            Button(
                                onClick = {
                                    isTrayOpen = false
                                    inEditorStep = true
                                },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = cs.primary, contentColor = cs.onPrimary),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(52.dp)
                                    .testTag("story_continue_editor_btn")
                            ) {
                                Text(
                                    text = "Lanjutkan Posting",
                                    style = MaterialTheme.typography.titleSmall,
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
private fun StorySlideEditorStep(
    selectedMedia: List<SelectedStoryMedia>,
    currentTrack: MusicTrack?,
    onBack: () -> Unit,
    onPublish: (List<StorySlideDraft>) -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { selectedMedia.size.coerceAtLeast(1) })
    val perSlideOverlays = remember(selectedMedia) {
        mutableStateMapOf<String, List<StoryTextOverlay>>()
    }
    var attachSong by remember { mutableStateOf(currentTrack != null) }
    var editingOverlayDialog by remember { mutableStateOf(false) }

    // Draft text overlay state for dialog
    var draftText by remember { mutableStateOf("") }
    var draftColorHex by remember { mutableStateOf("#FFFFFF") }
    var draftOutline by remember { mutableStateOf(true) }
    var draftShadow by remember { mutableStateOf(true) }
    var draftFontSize by remember { mutableFloatStateOf(24f) }
    var draftFontStyle by remember { mutableIntStateOf(0) }

    val currentMedia = selectedMedia.getOrNull(pagerState.currentPage)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF07090A))
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        // Top minimal editor controls
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Kembali", tint = Color.White)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                if (currentTrack != null) {
                    Surface(
                        onClick = { attachSong = !attachSong },
                        color = if (attachSong) cs.primary.copy(alpha = 0.28f) else Color.White.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(0.8.dp, if (attachSong) cs.primary else Color.White.copy(alpha = 0.25f)),
                        modifier = Modifier.height(40.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = if (attachSong) cs.primary else Color.White, modifier = Modifier.size(16.dp))
                            Text(
                                text = currentTrack.title.take(14),
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                IconButton(
                    onClick = {
                        draftText = ""
                        editingOverlayDialog = true
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.14f))
                        .testTag("story_add_text_overlay_btn")
                ) {
                    Icon(Icons.Rounded.TextFields, contentDescription = "Tambah Teks", tint = Color.White)
                }
            }
        }

        // Nearly fullscreen preview area — strictly above dot indicator & bottom Posting Stories button (never overlaps!)
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 12.dp)
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0xFF14181A))
            ) { page ->
                val media = selectedMedia[page]
                val slideKey = media.id
                val overlays = perSlideOverlays[slideKey].orEmpty()

                Box(modifier = Modifier.fillMaxSize()) {
                    if (media.isVideo) {
                        KorakaStoryVideoPlayer(
                            mediaUri = media.uri.toString(),
                            isPaused = page != pagerState.currentPage,
                            muted = false,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        AsyncImage(
                            model = media.uri,
                            contentDescription = "Preview Slide ${page + 1}",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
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
                }
            }
        }

        // Dot indicator cleanly below preview
        if (selectedMedia.size > 1) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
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
        } else {
            Spacer(modifier = Modifier.height(10.dp))
        }

        // Bottom Posting Stories button — strictly outside preview frame
        Button(
            onClick = {
                val drafts = selectedMedia.map { media ->
                    StorySlideDraft(
                        id = "draft_${System.currentTimeMillis()}_${media.id.hashCode()}",
                        mediaUri = media.uri.toString(),
                        isVideo = media.isVideo,
                        bgStart = "#0F2027",
                        bgEnd = "#2C5364",
                        textOverlays = perSlideOverlays[media.id].orEmpty(),
                        attachTrack = attachSong && currentTrack != null,
                        caption = perSlideOverlays[media.id].orEmpty().firstOrNull()?.text.orEmpty()
                    )
                }
                onPublish(drafts)
            },
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = cs.primary, contentColor = cs.onPrimary),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp)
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
                    // Color strip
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
                    // Font style pills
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
                    // Outline & Shadow toggles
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
                    // Text size slider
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
                ) {
                    Text("Tambah", color = cs.primary, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { editingOverlayDialog = false }) {
                    Text("Batal", color = Color.White.copy(alpha = 0.7f))
                }
            }
        )
    }
}
