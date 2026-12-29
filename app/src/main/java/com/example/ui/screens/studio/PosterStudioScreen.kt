package com.example.ui.screens.studio

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.MusicTrack
import com.example.data.model.TrackLyrics
import com.example.ui.theme.KorakaCoral
import com.example.ui.theme.KorakaCyan
import com.example.ui.theme.KorakaEmerald
import com.example.ui.theme.KorakaGold
import com.example.ui.theme.KorakaObsidian
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.segmentation.subject.SubjectSegmentation
import com.google.mlkit.vision.segmentation.subject.SubjectSegmenterOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlin.coroutines.resume
import kotlin.math.roundToInt

private const val MAX_STUDIO_CARDS = 4

enum class PosterStyle(val label: String) {
    LIQUID_GLASS("Liquid Glass"),
    SPOTIFY_LYRIC("Spotify Lyric"),
    NEON_VINYL("Neon Vinyl"),
    MINIMAL_MAG("Magazine")
}

enum class PosterLayerMode(val label: String) {
    FRONT("Di Depan"),
    BEHIND("Di Belakang"),
    SPLIT("Split")
}

enum class PosterMotionMode(val label: String) {
    STATIC("Statis"),
    FLOAT("Melayang"),
    PARALLAX("Parallax"),
    VINYL_SPIN("Vinyl Putar")
}

enum class PosterColorMood(val label: String) {
    ORIGINAL("Original"),
    OBSIDIAN("Obsidian"),
    CORAL("Coral Glow"),
    CYAN("Cyber Cyan"),
    MONO("Mono"),
    SUNSET("Sunset")
}

private enum class StudioControlTab(val label: String) {
    STYLE("Gaya"),
    TRANSFORM("3D & Posisi"),
    LAYER("Layer"),
    MOTION("Gerak"),
    FILTER("Warna")
}

private data class StudioCardItem(
    val id: String,
    val track: MusicTrack,
    val lyricLine: String = "",
    val offsetX: Float = 0f,
    val offsetY: Float = 0f,
    val scale: Float = 0.86f,
    val tiltZ: Float = 0f,
    val rotateX: Float = 0f,
    val rotateY: Float = 0f
)

private fun autoArrangeCards(items: List<StudioCardItem>): List<StudioCardItem> {
    if (items.isEmpty()) return items
    return when (items.size) {
        1 -> listOf(items[0].copy(offsetX = 0f, offsetY = 0f, scale = 0.86f, tiltZ = 0f, rotateX = 0f, rotateY = 0f))
        2 -> listOf(
            items[0].copy(offsetX = -112f, offsetY = -36f, scale = 0.64f, tiltZ = 0f, rotateX = 0f, rotateY = 0f),
            items[1].copy(offsetX = 112f, offsetY = 36f, scale = 0.64f, tiltZ = 0f, rotateX = 0f, rotateY = 0f)
        )
        3 -> listOf(
            items[0].copy(offsetX = -116f, offsetY = -126f, scale = 0.54f, tiltZ = 0f, rotateX = 0f, rotateY = 0f),
            items[1].copy(offsetX = 116f, offsetY = -126f, scale = 0.54f, tiltZ = 0f, rotateX = 0f, rotateY = 0f),
            items[2].copy(offsetX = 0f, offsetY = 148f, scale = 0.54f, tiltZ = 0f, rotateX = 0f, rotateY = 0f)
        )
        else -> listOf(
            items[0].copy(offsetX = -116f, offsetY = -142f, scale = 0.50f, tiltZ = 0f, rotateX = 0f, rotateY = 0f),
            items[1].copy(offsetX = 116f, offsetY = -142f, scale = 0.50f, tiltZ = 0f, rotateX = 0f, rotateY = 0f),
            items[2].copy(offsetX = -116f, offsetY = 146f, scale = 0.50f, tiltZ = 0f, rotateX = 0f, rotateY = 0f),
            items[3].copy(offsetX = 116f, offsetY = 146f, scale = 0.50f, tiltZ = 0f, rotateX = 0f, rotateY = 0f)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PosterStudioScreen(
    availableTracks: List<MusicTrack>,
    initialTrack: MusicTrack? = null,
    initialLyricLine: String? = null,
    currentLyrics: TrackLyrics? = null,
    onClose: () -> Unit,
    onMessage: (String) -> Unit
) {
    BackHandler(onBack = onClose)
    val strings = com.example.ui.theme.LocalKorakaStrings.current
    val cs = MaterialTheme.colorScheme
    val context = LocalContext.current
    val density = LocalDensity.current.density
    val scope = rememberCoroutineScope()
    val graphicsLayer = rememberGraphicsLayer()

    var cardItems by remember(initialTrack) {
        val first = initialTrack ?: availableTracks.firstOrNull()
        mutableStateOf(
            if (first != null) {
                listOf(
                    StudioCardItem(
                        id = first.id,
                        track = first,
                        lyricLine = initialLyricLine.orEmpty()
                    )
                )
            } else emptyList()
        )
    }
    var selectedCardId by remember(initialTrack) {
        mutableStateOf((initialTrack ?: availableTracks.firstOrNull())?.id.orEmpty())
    }
    val activeCard = cardItems.firstOrNull { it.id == selectedCardId } ?: cardItems.firstOrNull()

    fun updateActiveCard(transform: (StudioCardItem) -> StudioCardItem) {
        val targetId = activeCard?.id ?: return
        cardItems = cardItems.map { if (it.id == targetId) transform(it) else it }
    }

    fun toggleTrackSelection(track: MusicTrack) {
        val exists = cardItems.any { it.id == track.id }
        if (exists) {
            if (cardItems.size <= 1) {
                onMessage("Minimal harus ada 1 lagu di poster.")
                return
            }
            val updated = autoArrangeCards(cardItems.filterNot { it.id == track.id })
            cardItems = updated
            if (selectedCardId == track.id) {
                selectedCardId = updated.first().id
            }
        } else {
            if (cardItems.size >= MAX_STUDIO_CARDS) {
                onMessage("Maksimal $MAX_STUDIO_CARDS lagu dalam 1 poster.")
                return
            }
            val added = autoArrangeCards(
                cardItems + StudioCardItem(id = track.id, track = track)
            )
            cardItems = added
            selectedCardId = track.id
        }
    }

    var selectedPhotoUri by remember { mutableStateOf<Uri?>(null) }
    var subjectBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var isSegmentingSubject by remember { mutableStateOf(false) }
    var posterStyle by remember { mutableStateOf(PosterStyle.LIQUID_GLASS) }
    var layerMode by remember { mutableStateOf(PosterLayerMode.FRONT) }
    var motionMode by remember { mutableStateOf(PosterMotionMode.FLOAT) }
    var colorMood by remember { mutableStateOf(PosterColorMood.ORIGINAL) }
    var activeTab by remember { mutableStateOf(StudioControlTab.STYLE) }

    var bgBlur by remember { mutableFloatStateOf(0f) }
    var cutoutSize by remember { mutableFloatStateOf(0.56f) }

    var showSongSheet by remember { mutableStateOf(false) }
    var showLyricSheet by remember { mutableStateOf(false) }
    var isExporting by remember { mutableStateOf(false) }

    LaunchedEffect(selectedPhotoUri) {
        val uri = selectedPhotoUri
        if (uri == null) {
            subjectBitmap = null
            isSegmentingSubject = false
            return@LaunchedEffect
        }
        isSegmentingSubject = true
        val decoded = withContext(Dispatchers.IO) { decodeSampledBitmap(context, uri, maxDim = 1080) }
        subjectBitmap = if (decoded != null) segmentForegroundSubject(decoded) else null
        isSegmentingSubject = false
    }

    // Zero-permission Android Photo Picker
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            selectedPhotoUri = uri
        }
    }

    val motionTransition = rememberInfiniteTransition(label = "studio_motion")
    val floatY by motionTransition.animateFloat(
        initialValue = -8f,
        targetValue = 8f,
        animationSpec = infiniteRepeatable(tween(2600, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "float_y"
    )
    val swayX by motionTransition.animateFloat(
        initialValue = -12f,
        targetValue = 12f,
        animationSpec = infiniteRepeatable(tween(3400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "sway_x"
    )
    val vinylAngle by motionTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(7500, easing = LinearEasing), RepeatMode.Restart),
        label = "vinyl"
    )

    val animOffsetX = if (motionMode == PosterMotionMode.PARALLAX) swayX else 0f
    val animOffsetY = when (motionMode) {
        PosterMotionMode.FLOAT -> floatY
        PosterMotionMode.PARALLAX -> floatY * 0.6f
        else -> 0f
    }

    // Uploaded photo is strictly used as the CANVAS BACKGROUND (cards keep each song's own cover art)
    val photoModel: Any? = selectedPhotoUri

    val colorFilter = remember(colorMood) {
        when (colorMood) {
            PosterColorMood.MONO -> ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) })
            PosterColorMood.OBSIDIAN -> ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0.55f) })
            else -> null
        }
    }

    val tintOverlay = when (colorMood) {
        PosterColorMood.OBSIDIAN -> Color(0xFF0A0C14).copy(alpha = 0.35f)
        PosterColorMood.CORAL -> KorakaCoral.copy(alpha = 0.22f)
        PosterColorMood.CYAN -> KorakaCyan.copy(alpha = 0.2f)
        PosterColorMood.SUNSET -> Color(0xFFEA580C).copy(alpha = 0.22f)
        else -> Color.Transparent
    }

    fun exportPoster(shareAfter: Boolean) {
        if (isExporting) return
        scope.launch {
            isExporting = true
            try {
                // Wait one frame so selection highlight disappears from exported bitmap
                delay(48)
                val bitmap = graphicsLayer.toImageBitmap().asAndroidBitmap()
                val savedUri = withContext(Dispatchers.IO) {
                    saveBitmapToGallery(context, bitmap, activeCard?.track?.title ?: "Koraka")
                }
                if (savedUri != null) {
                    onMessage("Poster tersimpan ke Galeri!")
                    if (shareAfter) {
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "image/png"
                            putExtra(Intent.EXTRA_STREAM, savedUri)
                            putExtra(
                                Intent.EXTRA_TEXT,
                                "${activeCard?.track?.title.orEmpty()} — ${activeCard?.track?.artist.orEmpty()} • Dibuat di Koraka Studio"
                            )
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }
                        runCatching {
                            context.startActivity(Intent.createChooser(shareIntent, "Bagikan Poster Koraka"))
                        }
                    }
                } else {
                    onMessage("Gagal menyimpan poster.")
                }
            } catch (_: Exception) {
                onMessage("Gagal membuat gambar poster.")
            } finally {
                isExporting = false
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Top Header Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = onClose,
                modifier = Modifier.testTag("studio_close_btn")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Tutup Studio",
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = strings.studioTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = cs.onBackground,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${cardItems.size}/$MAX_STUDIO_CARDS · ${strings.studioCardsSubtitle}",
                    style = MaterialTheme.typography.labelSmall,
                    color = cs.onSurfaceVariant
                )
            }
            IconButton(
                onClick = {
                    cardItems = autoArrangeCards(cardItems)
                    bgBlur = 0f
                    colorMood = PosterColorMood.ORIGINAL
                }
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = strings.actionRefresh,
                    tint = cs.onSurfaceVariant
                )
            }
        }

        // Scrollable Studio Workspace
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Live Interactive 9:16 Poster Canvas (recorded via graphicsLayer for real Save/Share!)
            Box(
                modifier = Modifier
                    .widthIn(max = 264.dp)
                    .fillMaxWidth(0.76f)
                    .aspectRatio(9f / 16f)
                    .drawWithContent {
                        graphicsLayer.record {
                            this@drawWithContent.drawContent()
                        }
                        drawLayer(graphicsLayer)
                    }
                    .clip(RoundedCornerShape(22.dp))
                    .background(KorakaObsidian)
                    .border(
                        1.dp,
                        cs.outlineVariant,
                        RoundedCornerShape(22.dp)
                    )
                    .pointerInput(selectedCardId, cardItems.size) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            updateActiveCard { item ->
                                item.copy(
                                    offsetX = (item.offsetX + dragAmount.x).coerceIn(-240f, 240f),
                                    offsetY = (item.offsetY + dragAmount.y).coerceIn(-340f, 340f)
                                )
                            }
                        }
                    }
                    .testTag("studio_poster_canvas")
            ) {
                if (layerMode == PosterLayerMode.SPLIT) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Box(
                            modifier = Modifier
                                .weight(0.50f)
                                .fillMaxWidth()
                                .background(
                                    Brush.linearGradient(listOf(Color(0xFF281229), Color(0xFF0E1624)))
                                )
                        ) {
                            if (photoModel != null) {
                                AsyncImage(
                                    model = photoModel,
                                    contentDescription = "Foto latar",
                                    contentScale = ContentScale.Crop,
                                    colorFilter = colorFilter,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .let { if (bgBlur > 0.5f) it.blur(bgBlur.dp) else it }
                                )
                            }
                            if (tintOverlay != Color.Transparent) {
                                Box(modifier = Modifier.fillMaxSize().background(tintOverlay))
                            }
                        }
                        Box(
                            modifier = Modifier
                                .weight(0.50f)
                                .fillMaxWidth()
                                .background(
                                    Brush.verticalGradient(listOf(Color(0xFF1A1221), KorakaObsidian))
                                )
                                .padding(horizontal = 10.dp, vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                cardItems.forEach { item ->
                                    val isSel = !isExporting && cardItems.size > 1 && item.id == selectedCardId
                                    PosterMusicCard(
                                        track = item.track,
                                        lyricLine = item.lyricLine,
                                        style = posterStyle,
                                        vinylAngle = if (motionMode == PosterMotionMode.VINYL_SPIN) vinylAngle else 0f,
                                        isSpinning = motionMode == PosterMotionMode.VINYL_SPIN,
                                        isSelectedHighlight = isSel,
                                        modifier = Modifier
                                            .weight(1f)
                                            .graphicsLayer {
                                                cameraDistance = 14f * density
                                                rotationZ = item.tiltZ
                                                rotationX = item.rotateX
                                                rotationY = item.rotateY
                                            }
                                            .clickable { selectedCardId = item.id }
                                    )
                                }
                            }
                        }
                    }
                } else {
                    // Layer 1: Base Background Photo
                    if (photoModel != null) {
                        AsyncImage(
                            model = photoModel,
                            contentDescription = "Foto latar poster",
                            contentScale = ContentScale.Crop,
                            colorFilter = colorFilter,
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    translationX = -animOffsetX * 0.22f
                                    translationY = -animOffsetY * 0.22f
                                    scaleX = if (motionMode != PosterMotionMode.STATIC) 1.06f else 1f
                                    scaleY = if (motionMode != PosterMotionMode.STATIC) 1.06f else 1f
                                }
                                .let { if (bgBlur > 0.5f) it.blur(bgBlur.dp) else it }
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.linearGradient(listOf(Color(0xFF281229), KorakaObsidian, Color(0xFF0A2434)))
                                )
                        )
                    }

                    // Color Mood Tint & soft bottom readability vignette
                    if (tintOverlay != Color.Transparent) {
                        Box(modifier = Modifier.fillMaxSize().background(tintOverlay))
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    0f to Color.Black.copy(alpha = 0.14f),
                                    0.6f to Color.Transparent,
                                    1f to Color.Black.copy(alpha = 0.55f)
                                )
                            )
                    )

                    // Layer 2: 1..4 Draggable Upright Rectangular Music Cards with independent 3D/Tilt/Position
                    cardItems.forEach { item ->
                        val isSel = !isExporting && cardItems.size > 1 && item.id == selectedCardId
                        PosterMusicCard(
                            track = item.track,
                            lyricLine = item.lyricLine,
                            style = posterStyle,
                            vinylAngle = if (motionMode == PosterMotionMode.VINYL_SPIN) vinylAngle else 0f,
                            isSpinning = motionMode == PosterMotionMode.VINYL_SPIN,
                            isSelectedHighlight = isSel,
                            modifier = Modifier
                                .align(Alignment.Center)
                                .width(224.dp)
                                .offset {
                                    IntOffset(
                                        (item.offsetX + animOffsetX).roundToInt(),
                                        (item.offsetY + animOffsetY).roundToInt()
                                    )
                                }
                                .graphicsLayer {
                                    cameraDistance = 14f * density
                                    rotationZ = item.tiltZ
                                    rotationX = item.rotateX
                                    rotationY = item.rotateY
                                    scaleX = item.scale
                                    scaleY = item.scale
                                }
                                .clickable { selectedCardId = item.id }
                        )
                    }

                    // Layer 3 ("Behind" Character Depth Cutout: real ML Kit SubjectSegmentation foreground + fallback)
                    if (layerMode == PosterLayerMode.BEHIND && photoModel != null) {
                        val cutoutBmp = subjectBitmap
                        if (cutoutBmp != null) {
                            Image(
                                bitmap = cutoutBmp.asImageBitmap(),
                                contentDescription = strings.studioSubjectCutoutReady,
                                contentScale = ContentScale.Crop,
                                colorFilter = colorFilter,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .graphicsLayer {
                                        translationX = -animOffsetX * 0.22f
                                        translationY = -animOffsetY * 0.22f
                                        scaleX = if (motionMode != PosterMotionMode.STATIC) 1.06f else 1f
                                        scaleY = if (motionMode != PosterMotionMode.STATIC) 1.06f else 1f
                                    }
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                                    .drawWithContent {
                                        drawContent()
                                        drawRect(
                                            brush = Brush.radialGradient(
                                                0f to Color.Black,
                                                (cutoutSize * 0.72f).coerceIn(0.15f, 0.8f) to Color.Black.copy(alpha = 0.94f),
                                                cutoutSize.coerceIn(0.28f, 0.95f) to Color.Transparent
                                            ),
                                            blendMode = BlendMode.DstIn
                                        )
                                    }
                            ) {
                                AsyncImage(
                                    model = photoModel,
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    colorFilter = colorFilter,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .graphicsLayer {
                                            translationX = -animOffsetX * 0.22f
                                            translationY = -animOffsetY * 0.22f
                                            scaleX = if (motionMode != PosterMotionMode.STATIC) 1.06f else 1f
                                            scaleY = if (motionMode != PosterMotionMode.STATIC) 1.06f else 1f
                                        }
                                )
                            }
                        }
                    }
                }

                // Subtle Koraka watermark pill top-left
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(14.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.Black.copy(alpha = 0.34f))
                        .border(0.7.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "KORAKA",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 2.sp),
                        color = Color.White.copy(alpha = 0.92f),
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            // Active Card Selector Strip (switch or remove cards when 1..4 songs added)
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items(cardItems, key = { "chip_${it.id}" }) { item ->
                    val isSel = item.id == selectedCardId
                    Surface(
                        color = if (isSel) KorakaCyan.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceContainer,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(
                            if (isSel) 1.3.dp else 0.8.dp,
                            if (isSel) KorakaCyan else MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier
                            .height(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { selectedCardId = item.id }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(start = 6.dp, end = if (cardItems.size > 1) 4.dp else 10.dp)
                        ) {
                            AsyncImage(
                                model = item.track.artworkUrl,
                                contentDescription = item.track.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.size(32.dp).clip(RoundedCornerShape(8.dp))
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = item.track.title,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isSel) KorakaCyan else MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.width(82.dp)
                            )
                            if (cardItems.size > 1) {
                                IconButton(
                                    onClick = { toggleTrackSelection(item.track) }
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Hapus kartu",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
                if (cardItems.size < MAX_STUDIO_CARDS) {
                    item {
                        Surface(
                            color = KorakaCoral.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, KorakaCoral.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .height(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { showSongSheet = true }
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 12.dp)
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = "Tambah lagu", tint = KorakaCoral, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Lagu", style = MaterialTheme.typography.labelMedium, color = KorakaCoral, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Primary Quick Pickers: Background Photo, Songs (max 4), Active Card Lyric
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StudioQuickButton(
                    icon = Icons.Rounded.AddPhotoAlternate,
                    label = if (selectedPhotoUri != null) strings.studioReplacePhoto else strings.studioUploadPhoto,
                    accent = cs.primary,
                    onClick = {
                        photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    modifier = Modifier.weight(1f),
                    testTag = "studio_pick_photo_btn"
                )
                StudioQuickButton(
                    icon = Icons.Rounded.MusicNote,
                    label = "${strings.studioPickSong} (${cardItems.size}/$MAX_STUDIO_CARDS)",
                    accent = KorakaCyan,
                    onClick = { showSongSheet = true },
                    modifier = Modifier.weight(1f),
                    testTag = "studio_pick_song_btn"
                )
                StudioQuickButton(
                    icon = Icons.Rounded.FormatQuote,
                    label = if (activeCard?.lyricLine?.isNotBlank() == true) strings.studioEditLyric else strings.studioPickLyric,
                    accent = KorakaGold,
                    onClick = { showLyricSheet = true },
                    modifier = Modifier.weight(1f),
                    testTag = "studio_pick_lyric_btn"
                )
            }

            // Control Tabs (Scrollable so 5 crisp tabs fit comfortably on narrow phones)
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(cs.surfaceVariant)
                    .border(0.75.dp, cs.outlineVariant, RoundedCornerShape(14.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(StudioControlTab.entries) { tab ->
                    val selected = activeTab == tab
                    val tabText = when (tab) {
                        StudioControlTab.STYLE -> strings.studioTabStyle
                        StudioControlTab.TRANSFORM -> strings.studioTabTransform
                        StudioControlTab.LAYER -> strings.studioTabLayer
                        StudioControlTab.MOTION -> strings.studioTabMotion
                        StudioControlTab.FILTER -> strings.studioTabColor
                    }
                    Surface(
                        color = if (selected) cs.primary else Color.Transparent,
                        shape = RoundedCornerShape(11.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .clip(RoundedCornerShape(11.dp))
                            .clickable { activeTab = tab }
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 14.dp)
                        ) {
                            Text(
                                text = tabText,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) cs.onPrimary else cs.onSurfaceVariant,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // Active Tab Controls Panel
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    when (activeTab) {
                        StudioControlTab.STYLE -> {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(PosterStyle.entries) { st ->
                                    StudioChip(st.label, posterStyle == st, KorakaCoral) { posterStyle = st }
                                }
                            }
                            activeCard?.let { c ->
                                StudioSliderRow(
                                    label = "Ukuran Kartu",
                                    valueText = "${(c.scale * 100).toInt()}%",
                                    value = c.scale,
                                    range = 0.42f..1.25f,
                                    accent = KorakaCyan
                                ) { v -> updateActiveCard { it.copy(scale = v) } }
                            }
                        }
                        StudioControlTab.TRANSFORM -> {
                            activeCard?.let { c ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    StudioChip("Lurus & Tengah", c.tiltZ == 0f && c.rotateX == 0f && c.rotateY == 0f, KorakaCyan, Modifier.weight(1f)) {
                                        updateActiveCard { it.copy(offsetX = 0f, offsetY = 0f, tiltZ = 0f, rotateX = 0f, rotateY = 0f) }
                                    }
                                    if (cardItems.size > 1) {
                                        StudioChip("Susun Rapi", false, KorakaEmerald, Modifier.weight(1f)) {
                                            cardItems = autoArrangeCards(cardItems)
                                        }
                                    }
                                }
                                StudioSliderRow(
                                    label = "Posisi Kiri / Kanan",
                                    valueText = "${c.offsetX.toInt()} px",
                                    value = c.offsetX,
                                    range = -240f..240f,
                                    accent = KorakaCoral
                                ) { v -> updateActiveCard { it.copy(offsetX = v) } }
                                StudioSliderRow(
                                    label = "Posisi Atas / Bawah",
                                    valueText = "${c.offsetY.toInt()} px",
                                    value = c.offsetY,
                                    range = -320f..320f,
                                    accent = KorakaCoral
                                ) { v -> updateActiveCard { it.copy(offsetY = v) } }
                                StudioSliderRow(
                                    label = "Kemiringan (Z)",
                                    valueText = "${c.tiltZ.toInt()}°",
                                    value = c.tiltZ,
                                    range = -35f..35f,
                                    accent = KorakaCyan
                                ) { v -> updateActiveCard { it.copy(tiltZ = v) } }
                                StudioSliderRow(
                                    label = "3D Vertikal (X)",
                                    valueText = "${c.rotateX.toInt()}°",
                                    value = c.rotateX,
                                    range = -35f..35f,
                                    accent = KorakaGold
                                ) { v -> updateActiveCard { it.copy(rotateX = v) } }
                                StudioSliderRow(
                                    label = "3D Horizontal (Y)",
                                    valueText = "${c.rotateY.toInt()}°",
                                    value = c.rotateY,
                                    range = -35f..35f,
                                    accent = KorakaEmerald
                                ) { v -> updateActiveCard { it.copy(rotateY = v) } }
                            }
                        }
                        StudioControlTab.LAYER -> {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                PosterLayerMode.entries.forEach { lm ->
                                    val lbl = when (lm) {
                                        PosterLayerMode.FRONT -> strings.studioLayerFront
                                        PosterLayerMode.BEHIND -> strings.studioLayerBack
                                        PosterLayerMode.SPLIT -> strings.studioLayerSplit
                                    }
                                    StudioChip(lbl, layerMode == lm, KorakaEmerald, Modifier.weight(1f)) { layerMode = lm }
                                }
                            }
                            if (layerMode == PosterLayerMode.BEHIND) {
                                Text(
                                    text = when {
                                        isSegmentingSubject -> "ML Kit…"
                                        subjectBitmap != null -> strings.studioSubjectCutoutReady
                                        else -> strings.studioSubjectCutoutHint
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = KorakaEmerald
                                )
                                if (subjectBitmap == null) {
                                    StudioSliderRow("Area Karakter Depan", "${(cutoutSize * 100).toInt()}%", cutoutSize, 0.3f..0.9f, KorakaEmerald) {
                                        cutoutSize = it
                                    }
                                }
                            }
                        }
                        StudioControlTab.MOTION -> {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(PosterMotionMode.entries) { mm ->
                                    StudioChip(mm.label, motionMode == mm, KorakaCyan) { motionMode = mm }
                                }
                            }
                        }
                        StudioControlTab.FILTER -> {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(PosterColorMood.entries) { cm ->
                                    StudioChip(cm.label, colorMood == cm, KorakaGold) { colorMood = cm }
                                }
                            }
                            StudioSliderRow("Blur Latar Foto", "${bgBlur.toInt()} dp", bgBlur, 0f..18f, KorakaGold) {
                                bgBlur = it
                            }
                        }
                    }
                }
            }

            // Save & Share Row
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { exportPoster(shareAfter = false) },
                    enabled = !isExporting,
                    border = BorderStroke(1.dp, cs.outlineVariant),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f).height(50.dp).testTag("studio_save_btn")
                ) {
                    if (isExporting) {
                        CircularProgressIndicator(color = cs.primary, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                    } else {
                        Icon(Icons.Rounded.Download, contentDescription = null, tint = cs.primary, modifier = Modifier.size(19.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.actionSave, color = cs.onSurface, fontWeight = FontWeight.SemiBold)
                    }
                }
                Button(
                    onClick = { exportPoster(shareAfter = true) },
                    enabled = !isExporting,
                    colors = ButtonDefaults.buttonColors(containerColor = cs.primary, contentColor = cs.onPrimary),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f).height(50.dp).testTag("studio_share_btn")
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(19.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.actionShare, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }

    if (showSongSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSongSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(modifier = Modifier.padding(horizontal = 20.dp).padding(bottom = 28.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Pilih Lagu (Maks $MAX_STUDIO_CARDS)", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text(
                            text = "Ketuk beberapa lagu untuk menambah kartu • Otomatis tersusun rapi",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        color = KorakaCoral.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "${cardItems.size}/$MAX_STUDIO_CARDS",
                            style = MaterialTheme.typography.labelLarge,
                            color = KorakaCoral,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                LazyColumn(
                    modifier = Modifier.height(320.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(availableTracks.distinctBy { it.id }, key = { "st_${it.id}" }) { t ->
                        val active = cardItems.any { it.id == t.id }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (active) KorakaCoral.copy(alpha = 0.16f) else Color.Transparent)
                                .border(
                                    width = if (active) 1.dp else 0.dp,
                                    color = if (active) KorakaCoral.copy(alpha = 0.55f) else Color.Transparent,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable { toggleTrackSelection(t) }
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AsyncImage(
                                model = t.artworkUrl,
                                contentDescription = t.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.size(44.dp).clip(RoundedCornerShape(10.dp))
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(t.title, style = MaterialTheme.typography.titleSmall, color = if (active) KorakaCoral else MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(t.artist, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                            }
                            if (active) {
                                Box(
                                    modifier = Modifier.size(26.dp).clip(CircleShape).background(KorakaCoral),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Rounded.Check, contentDescription = "Dipilih", tint = Color.White, modifier = Modifier.size(16.dp))
                                }
                            } else {
                                Icon(Icons.Rounded.GridView, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f), modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = { showSongSheet = false },
                    colors = ButtonDefaults.buttonColors(containerColor = KorakaCoral, contentColor = Color.White),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text("Selesai (${cardItems.size} Lagu)", fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    if (showLyricSheet) {
        val lines = currentLyrics?.syncedLines?.map { it.text }.orEmpty().ifEmpty {
            listOf(
                "No lyric quote — tampilkan kartu lagu bersih",
                "\"Musik adalah caramu.\""
            )
        }
        ModalBottomSheet(
            onDismissRequest = { showLyricSheet = false },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(modifier = Modifier.padding(horizontal = 20.dp).padding(bottom = 28.dp)) {
                Text("Lirik untuk ${activeCard?.track?.title ?: "Kartu"}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Tanpa kutipan lirik",
                    color = KorakaCoral,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable {
                            updateActiveCard { it.copy(lyricLine = "") }
                            showLyricSheet = false
                        }
                        .padding(vertical = 12.dp, horizontal = 8.dp)
                )
                LazyColumn(modifier = Modifier.height(280.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    items(lines) { l ->
                        Text(
                            text = l,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    updateActiveCard { it.copy(lyricLine = l) }
                                    showLyricSheet = false
                                }
                                .padding(vertical = 10.dp, horizontal = 8.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PosterMusicCard(
    track: MusicTrack,
    lyricLine: String,
    style: PosterStyle,
    vinylAngle: Float,
    isSpinning: Boolean,
    isSelectedHighlight: Boolean = false,
    modifier: Modifier = Modifier
) {
    // Upright rectangular song card: LARGE album poster on top, title/artist/lyrics/progress cleanly below
    val shape = RoundedCornerShape(
        when (style) {
            PosterStyle.MINIMAL_MAG -> 10.dp
            else -> 20.dp
        }
    )

    val selectionOverlay = if (isSelectedHighlight) {
        Modifier.border(2.dp, KorakaCyan, shape)
    } else Modifier

    val containerModifier = when (style) {
        PosterStyle.LIQUID_GLASS -> modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    listOf(Color.White.copy(alpha = 0.26f), Color.White.copy(alpha = 0.12f))
                )
            )
            .border(
                1.1.dp,
                Brush.linearGradient(
                    listOf(Color.White.copy(alpha = 0.72f), Color.White.copy(alpha = 0.18f), KorakaCyan.copy(alpha = 0.48f))
                ),
                shape
            )
            .then(selectionOverlay)
        PosterStyle.SPOTIFY_LYRIC -> modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Color(0xFF1DB954).copy(alpha = 0.94f))
            .border(0.8.dp, Color.Black.copy(alpha = 0.12f), shape)
            .then(selectionOverlay)
        PosterStyle.NEON_VINYL -> modifier
            .fillMaxWidth()
            .clip(shape)
            .background(KorakaObsidian.copy(alpha = 0.9f))
            .border(
                1.3.dp,
                Brush.verticalGradient(listOf(KorakaCoral, KorakaCyan)),
                shape
            )
            .then(selectionOverlay)
        PosterStyle.MINIMAL_MAG -> modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Color(0xFFFDFDFD))
            .border(0.9.dp, Color.Black.copy(alpha = 0.1f), shape)
            .then(selectionOverlay)
    }

    val titleColor = when (style) {
        PosterStyle.SPOTIFY_LYRIC, PosterStyle.MINIMAL_MAG -> Color(0xFF0E1015)
        else -> Color.White
    }
    val subColor = when (style) {
        PosterStyle.SPOTIFY_LYRIC -> Color(0xFF0E1015).copy(alpha = 0.75f)
        PosterStyle.MINIMAL_MAG -> Color(0xFF475063)
        else -> Color.White.copy(alpha = 0.78f)
    }
    val barBg = when (style) {
        PosterStyle.SPOTIFY_LYRIC, PosterStyle.MINIMAL_MAG -> Color.Black.copy(alpha = 0.16f)
        else -> Color.White.copy(alpha = 0.24f)
    }
    val barFg = when (style) {
        PosterStyle.SPOTIFY_LYRIC -> Color.Black
        PosterStyle.MINIMAL_MAG -> KorakaCoral
        PosterStyle.NEON_VINYL -> KorakaCyan
        PosterStyle.LIQUID_GLASS -> Color.White
    }

    Column(
        modifier = containerModifier.padding(9.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Large upright square album poster ON TOP (always the song's cover artwork)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(if (isSpinning) CircleShape else RoundedCornerShape(14.dp))
                .background(KorakaObsidian.copy(alpha = 0.5f))
                .border(
                    width = 0.8.dp,
                    color = if (style == PosterStyle.MINIMAL_MAG) Color.Black.copy(alpha = 0.08f) else Color.White.copy(alpha = 0.28f),
                    shape = if (isSpinning) CircleShape else RoundedCornerShape(14.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            AsyncImage(
                model = track.artworkUrl,
                contentDescription = track.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .rotate(vinylAngle)
            )
            if (isSpinning) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(KorakaObsidian.copy(alpha = 0.9f))
                        .border(1.2.dp, Color.White.copy(alpha = 0.4f), CircleShape)
                )
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = track.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = titleColor,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = track.artist,
                        style = MaterialTheme.typography.bodySmall,
                        color = subColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(barFg.copy(alpha = if (style == PosterStyle.LIQUID_GLASS) 0.92f else 1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        tint = if (style == PosterStyle.LIQUID_GLASS) KorakaObsidian else Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            if (lyricLine.isNotBlank()) {
                Text(
                    text = "\"$lyricLine\"",
                    style = MaterialTheme.typography.labelMedium,
                    color = titleColor.copy(alpha = 0.92f),
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 3.dp)
                    .height(3.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(barBg)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.42f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(2.dp))
                        .background(barFg)
                )
            }
        }
    }
}

@Composable
private fun StudioQuickButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String
) {
    Surface(
        color = accent.copy(alpha = 0.14f),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(0.9.dp, accent.copy(alpha = 0.45f)),
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = label, tint = accent, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(label, style = MaterialTheme.typography.labelMedium, color = accent, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun StudioChip(
    label: String,
    selected: Boolean,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        color = if (selected) accent.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(if (selected) 1.2.dp else 0.8.dp, if (selected) accent else MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = if (selected) accent else MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold, maxLines = 1)
        }
    }
}

@Composable
private fun StudioSliderRow(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    accent: Color,
    onChange: (Float) -> Unit
) {
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(valueText, style = MaterialTheme.typography.labelMedium, color = accent, fontWeight = FontWeight.Bold)
        }
        Slider(
            value = value,
            onValueChange = onChange,
            valueRange = range,
            colors = SliderDefaults.colors(thumbColor = accent, activeTrackColor = accent)
        )
    }
}

private fun decodeSampledBitmap(context: Context, uri: Uri, maxDim: Int): Bitmap? {
    return try {
        val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) }
        var sample = 1
        while ((opts.outWidth / sample) > maxDim || (opts.outHeight / sample) > maxDim) {
            sample *= 2
        }
        val decodeOpts = BitmapFactory.Options().apply {
            inSampleSize = sample
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, decodeOpts) }
    } catch (_: Throwable) {
        null
    }
}

private suspend fun segmentForegroundSubject(bitmap: Bitmap): Bitmap? =
    suspendCancellableCoroutine { cont ->
        try {
            val options = SubjectSegmenterOptions.Builder()
                .enableForegroundBitmap()
                .build()
            val client = SubjectSegmentation.getClient(options)
            val image = InputImage.fromBitmap(bitmap, 0)
            client.process(image)
                .addOnSuccessListener { result ->
                    if (cont.isActive) cont.resume(result.foregroundBitmap)
                    runCatching { client.close() }
                }
                .addOnFailureListener {
                    if (cont.isActive) cont.resume(null)
                    runCatching { client.close() }
                }
        } catch (_: Throwable) {
            if (cont.isActive) cont.resume(null)
        }
    }

private fun saveBitmapToGallery(context: Context, bitmap: Bitmap, title: String): Uri? {
    val cleanTitle = title.replace(Regex("[^A-Za-z0-9_-]"), "_").take(24).ifBlank { "Poster" }
    val filename = "Koraka_${cleanTitle}_${System.currentTimeMillis()}.png"
    val values = ContentValues().apply {
        put(MediaStore.Images.Media.DISPLAY_NAME, filename)
        put(MediaStore.Images.Media.MIME_TYPE, "image/png")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/Koraka")
            put(MediaStore.Images.Media.IS_PENDING, 1)
        }
    }
    val resolver = context.contentResolver
    val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: return null
    return try {
        resolver.openOutputStream(uri)?.use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            values.clear()
            values.put(MediaStore.Images.Media.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
        }
        uri
    } catch (_: Exception) {
        resolver.delete(uri, null, null)
        null
    }
}
