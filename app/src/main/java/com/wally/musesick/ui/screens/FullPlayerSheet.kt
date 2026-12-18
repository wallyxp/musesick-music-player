package com.wally.musesick.ui.screens

import com.wally.musesick.ui.components.ThemedIcon
import com.wally.musesick.ui.components.themedGlassBorder

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.IntOffset
import com.wally.musesick.R
import com.wally.musesick.model.AppTheme
import com.wally.musesick.model.AudioFormat
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import android.content.Context
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.FormatListBulleted
import androidx.compose.material.icons.filled.Album
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.FastRewind
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.ThumbDown
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import com.wally.musesick.ui.components.AppleDropdownMenu
import com.wally.musesick.ui.components.AppleDropdownMenuItem
import com.wally.musesick.ui.components.AppleMenuBg
import com.wally.musesick.ui.components.AppleMenuDestructiveRed
import com.wally.musesick.ui.components.AppleMenuGroup
import com.wally.musesick.ui.components.AppleMenuInsetDivider
import com.wally.musesick.ui.components.AppleMenuMutedText
import com.wally.musesick.ui.components.AppleMenuRow
import com.wally.musesick.ui.components.AppleMusicDialog
import com.wally.musesick.ui.components.AppleMusicSecondaryButton
import com.wally.musesick.ui.components.AppHapticKind
import com.wally.musesick.ui.components.rememberAppHaptics
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.CompositingStrategy
import kotlin.math.roundToInt
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import com.wally.musesick.ui.components.MetroCirclingDots
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import com.wally.musesick.model.LyricsUiState
import com.wally.musesick.ui.components.LyricsView
import com.wally.musesick.ui.components.frostedGlassBlur
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.haze
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.ButtonDefaults
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.wally.musesick.model.PlaybackState
import com.wally.musesick.model.Track
import com.wally.musesick.ui.components.NothingFormatBadge

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.foundation.lazy.rememberLazyListState
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.zIndex

import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.scale

internal data class DraggableQueueItem(
    val sessionKey: String,
    val track: Track
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FullPlayerSheet(
    state: PlaybackState,
    queue: List<Track>,
    onTogglePlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onSeek: (Float) -> Unit,
    onToggleShuffle: () -> Unit,
    onToggleRepeat: () -> Unit,
    onTrackSelect: (Track) -> Unit,
    onReorderQueue: (Int, Int) -> Unit,
    onRemoveFromQueue: (Int) -> Unit,
    onTrackLongClick: (Track) -> Unit = {},
    onTrackMenuClick: (Track) -> Unit = onTrackLongClick,
    onClose: () -> Unit,
    isQueueReorderable: Boolean = true,
    lyricsState: LyricsUiState = LyricsUiState.Idle,
    onSeekToPosition: (Long) -> Unit = {},
    onShareTrack: (Track) -> Unit = {},
    isDownloaded: Boolean = false,
    downloadProgress: Float? = null,
    onToggleDownload: (Track) -> Unit = {},
    isLoved: Boolean = false,
    onToggleLove: (Track) -> Unit = {},
    appTheme: AppTheme = AppTheme.DEFAULT,
    appThemeVariant: String = "",
    customThemeImagePath: String? = null,
    wallpaperOpacity: Float = 0.42f,
    onUpdateQueue: ((List<Track>) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val track = state.currentTrack ?: return
    if (appTheme == AppTheme.METRO) {
        MetroFullPlayer(
            state = state,
            queue = queue,
            onTogglePlayPause = onTogglePlayPause,
            onNext = onNext,
            onPrevious = onPrevious,
            onSeek = onSeek,
            onToggleShuffle = onToggleShuffle,
            onToggleRepeat = onToggleRepeat,
            onTrackSelect = onTrackSelect,
            onReorderQueue = onReorderQueue,
            onUpdateQueue = onUpdateQueue,
            isQueueReorderable = isQueueReorderable,
            onRemoveFromQueue = onRemoveFromQueue,
            onTrackMenuClick = onTrackMenuClick,
            onClose = onClose,
            lyricsState = lyricsState,
            onSeekToPosition = onSeekToPosition,
            onShareTrack = onShareTrack,
            isDownloaded = isDownloaded,
            downloadProgress = downloadProgress,
            onToggleDownload = onToggleDownload,
            isLoved = isLoved,
            onToggleLove = onToggleLove,
            themeVariant = appThemeVariant,
            customThemeImagePath = customThemeImagePath,
            wallpaperOpacity = wallpaperOpacity,
            modifier = modifier
        )
        return
    }
    var showQueue by remember { mutableStateOf(false) }
    var showLyrics by remember { mutableStateOf(false) }
    val haptics = rememberAppHaptics()
    val hostView = androidx.compose.ui.platform.LocalView.current
    androidx.compose.runtime.DisposableEffect(hostView, showLyrics) {
        if (showLyrics) {
            hostView.keepScreenOn = true
        }
        onDispose {
            hostView.keepScreenOn = false
        }
    }
    val canReorder = isQueueReorderable && queue.size > 1
    var draggingIndex by remember { mutableStateOf<Int?>(null) }
    var heldIndex by remember { mutableStateOf<Int?>(null) }
    var dragOffsetY by remember { mutableFloatStateOf(0f) }
    var isDraggingQueueActive by remember { mutableStateOf(false) }

    val localQueue = remember { mutableStateListOf<DraggableQueueItem>() }
    LaunchedEffect(queue) {
        if (!isDraggingQueueActive) {
            localQueue.clear()
            localQueue.addAll(queue.mapIndexed { idx, t ->
                DraggableQueueItem(sessionKey = "${t.id}_$idx", track = t)
            })
        }
    }

    val queueListState = rememberLazyListState()
    val density = LocalDensity.current
    var itemHeightPx by remember { mutableFloatStateOf(with(density) { 68.dp.toPx() }) }

    LaunchedEffect(isDraggingQueueActive) {
        if (isDraggingQueueActive) {
            while (isActive && isDraggingQueueActive) {
                val dragIdx = draggingIndex
                if (dragIdx != null) {
                    val itemInfo = queueListState.layoutInfo.visibleItemsInfo.firstOrNull { it.index == dragIdx }
                    if (itemInfo != null) {
                        itemHeightPx = itemInfo.size.toFloat().coerceAtLeast(40f)
                        val viewportHeight = queueListState.layoutInfo.viewportSize.height
                        val currentY = itemInfo.offset + dragOffsetY
                        val topThreshold = 100f
                        val bottomThreshold = viewportHeight - 120f
                        if (currentY < topThreshold) {
                            val scroll = ((topThreshold - currentY) / 8f).coerceIn(4f, 25f)
                            queueListState.scrollBy(-scroll)
                        } else if (currentY > bottomThreshold) {
                            val scroll = ((currentY - bottomThreshold) / 8f).coerceIn(4f, 25f)
                            queueListState.scrollBy(scroll)
                        }
                    }
                }
                delay(16)
            }
        }
    }

    var verticalSwipeAccumulator by remember { mutableFloatStateOf(0f) }

    var prevClickTrigger by remember { mutableIntStateOf(0) }
    val prevButtonScale by animateFloatAsState(
        targetValue = if (prevClickTrigger > 0) 0.85f else 1f,
        animationSpec = spring(dampingRatio = 0.5f, stiffness = 600f),
        finishedListener = { if (prevClickTrigger > 0) prevClickTrigger = 0 },
        label = "full_prev_scale"
    )

    var nextClickTrigger by remember { mutableIntStateOf(0) }
    val nextButtonScale by animateFloatAsState(
        targetValue = if (nextClickTrigger > 0) 0.85f else 1f,
        animationSpec = spring(dampingRatio = 0.5f, stiffness = 600f),
        finishedListener = { if (nextClickTrigger > 0) nextClickTrigger = 0 },
        label = "full_next_scale"
    )

    BackHandler(enabled = showQueue || showLyrics) {
        if (showLyrics) {
            showLyrics = false
        } else {
            showQueue = false
        }
    }

    val highResCover = track.highResThumbnailUrl ?: track.thumbnailUrl
    var sheetDragOffsetY by remember { mutableFloatStateOf(0f) }
    val animatedSheetOffsetY by animateFloatAsState(
        targetValue = sheetDragOffsetY,
        animationSpec = spring(dampingRatio = 0.85f, stiffness = 700f),
        label = "sheet_drag_offset"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .offset { IntOffset(0, animatedSheetOffsetY.roundToInt()) }
            .clip(RoundedCornerShape(topStart = if (animatedSheetOffsetY > 4f) 28.dp else 0.dp, topEnd = if (animatedSheetOffsetY > 4f) 28.dp else 0.dp))
            .background(Color.Black)
            .then(
                if (!showQueue && !showLyrics) {
                    Modifier.draggable(
                        orientation = Orientation.Vertical,
                        state = rememberDraggableState { delta ->
                            sheetDragOffsetY = (sheetDragOffsetY + delta).coerceAtLeast(0f)
                        },
                        onDragStopped = { velocity ->
                            if (velocity > 420f || sheetDragOffsetY > 180f) {
                                sheetDragOffsetY = 0f
                                onClose()
                            } else {
                                sheetDragOffsetY = 0f
                            }
                        }
                    )
                } else {
                    Modifier
                }
            )
    ) {
        // Ambient blurred dark base backdrop (downsampled 160x160 for instant open)
        val context = LocalContext.current
        val playerHazeState = remember { HazeState() }
        val trackPrefs = remember { context.getSharedPreferences("musesick_track_prefs", Context.MODE_PRIVATE) }
        var dislikedTracks by remember {
            mutableStateOf(trackPrefs.getStringSet("disliked_tracks", emptySet())?.toSet() ?: emptySet())
        }
        val isDisliked = track.id in dislikedTracks

        var sleepTimerSecondsLeft by remember { mutableStateOf<Int?>(null) }
        var showSleepTimerDialog by remember { mutableStateOf(false) }

        LaunchedEffect(sleepTimerSecondsLeft) {
            val remaining = sleepTimerSecondsLeft ?: return@LaunchedEffect
            if (remaining <= 0) {
                sleepTimerSecondsLeft = null
                if (state.isPlaying) {
                    onTogglePlayPause()
                }
            } else {
                delay(1000L)
                sleepTimerSecondsLeft = remaining - 1
            }
        }

        if (showSleepTimerDialog) {
            val dynamicAccent = MaterialTheme.colorScheme.primary
            AppleMusicDialog(
                onDismissRequest = { showSleepTimerDialog = false },
                title = {
                    Text(
                        text = "Sleep Timer",
                        color = Color.White,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    val timerOptions = listOf(15, 30, 45, 60)
                    AppleMenuGroup {
                        timerOptions.forEachIndexed { idx, mins ->
                            AppleMenuRow(
                                icon = Icons.Rounded.Timer,
                                iconTint = dynamicAccent,
                                title = "$mins minutes",
                                onClick = {
                                    sleepTimerSecondsLeft = mins * 60
                                    showSleepTimerDialog = false
                                }
                            )
                            if (idx < timerOptions.lastIndex || sleepTimerSecondsLeft != null) {
                                AppleMenuInsetDivider()
                            }
                        }
                        if (sleepTimerSecondsLeft != null) {
                            AppleMenuRow(
                                icon = Icons.Rounded.Timer,
                                iconTint = AppleMenuDestructiveRed,
                                titleColor = AppleMenuDestructiveRed,
                                title = "Turn Off Timer",
                                onClick = {
                                    sleepTimerSecondsLeft = null
                                    showSleepTimerDialog = false
                                }
                            )
                        }
                    }
                },
                confirmButton = {
                    AppleMusicSecondaryButton(onClick = { showSleepTimerDialog = false }) {
                        Text("Close", fontWeight = FontWeight.Medium)
                    }
                }
            )
        }

        // Haze source: Full-screen ambient background + upper full-bleed album artwork
        Box(
            modifier = Modifier
                .fillMaxSize()
                .haze(state = playerHazeState)
        ) {
            // 1. Deep blurred ambient cover layer filling entire screen (gives rich ambient color at bottom)
            AnimatedContent(
                targetState = track.id,
                transitionSpec = { fadeIn(tween(250)) togetherWith fadeOut(tween(250)) },
                label = "fullscreen_bg_art"
            ) { _ ->
                if (!highResCover.isNullOrEmpty()) {
                    val bgReq = remember(highResCover) {
                        ImageRequest.Builder(context)
                            .data(highResCover)
                            .size(160, 160)
                            .crossfade(false)
                            .build()
                    }
                    AsyncImage(
                        model = bgReq,
                        contentDescription = null,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                scaleX = 1.6f
                                scaleY = 1.6f
                            }
                            .blur(40.dp)
                            .clipToBounds(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0xFF1C1714))
                    )
                }
            }

            // Balanced neutral-dark tint so album colors glow richly behind lower controls
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colorStops = arrayOf(
                                0.00f to Color.Black.copy(alpha = 0.25f),
                                0.48f to Color.Black.copy(alpha = 0.56f),
                                0.78f to Color.Black.copy(alpha = 0.72f),
                                1.00f to Color.Black.copy(alpha = 0.80f)
                            )
                        )
                    )
            )

            // 2. Full-bleed upper artwork seamlessly alpha-fading into the blurred color canvas
            AnimatedContent(
                targetState = showLyrics,
                transitionSpec = {
                    (fadeIn(tween(280, easing = FastOutSlowInEasing)))
                        .togetherWith(fadeOut(tween(200, easing = FastOutSlowInEasing)))
                },
                label = "full_bleed_art_lyrics",
                modifier = Modifier.fillMaxSize()
            ) { isShowingLyrics ->
                if (!isShowingLyrics) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        if (!highResCover.isNullOrEmpty()) {
                            AsyncImage(
                                model = highResCover,
                                contentDescription = track.title,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .fillMaxHeight(0.65f)
                                    .align(Alignment.TopCenter)
                                    .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
                                    .drawWithContent {
                                        drawContent()
                                        drawRect(
                                            brush = Brush.verticalGradient(
                                                colorStops = arrayOf(
                                                    0.00f to Color.Black,
                                                    0.56f to Color.Black,
                                                    0.86f to Color.Black.copy(alpha = 0.28f),
                                                    1.00f to Color.Transparent
                                                )
                                            ),
                                            blendMode = BlendMode.DstIn
                                        )
                                    },
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .fillMaxHeight(0.65f)
                                    .align(Alignment.TopCenter)
                                    .background(Color(0xFF221D1A)),
                                contentAlignment = Alignment.Center
                            ) {
                                ThemedIcon(
                                    imageVector = Icons.Default.Album,
                                    contentDescription = null,
                                    modifier = Modifier.size(104.dp),
                                    tint = Color.White.copy(alpha = 0.22f)
                                )
                            }
                        }

                        // Subtle top vignette behind status bar & "Now Playing" pill
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(100.dp)
                                .align(Alignment.TopCenter)
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color.Black.copy(alpha = 0.36f),
                                            Color.Transparent
                                        )
                                    )
                                )
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.38f))
                    )
                }
            }
        }

        var showMoreMenu by remember { mutableStateOf(false) }

        // Main Player UI Column (BitChord / Apple Music Layout)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Centered "Now Playing" Frosted Pill (nothing else)
            val nowPlayingAppTheme = com.wally.musesick.ui.theme.LocalAppTheme.current
            Box(
                modifier = Modifier
                    .padding(top = 2.dp)
                    .clip(RoundedCornerShape(50))
                    .frostedGlassBlur(
                        hazeState = playerHazeState,
                        tintColor = Color(0x52161618),
                        blurRadius = 22.dp
                    )
                    .border(
                        if (nowPlayingAppTheme == AppTheme.AQUA || nowPlayingAppTheme == AppTheme.KENJI) {
                            themedGlassBorder(nowPlayingAppTheme)
                        } else {
                            BorderStroke(0.5.dp, Color.White.copy(alpha = 0.14f))
                        },
                        RoundedCornerShape(50)
                    )
                    .clickable(onClick = onClose)
                    .padding(horizontal = 20.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Now Playing",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White
                )
            }

            // Upper Area: Transparent over full-bleed album art, OR inline LyricsView when active
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(top = 12.dp, bottom = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                androidx.compose.animation.AnimatedVisibility(
                    visible = showLyrics,
                    enter = fadeIn(tween(260, easing = FastOutSlowInEasing)),
                    exit = fadeOut(tween(180, easing = FastOutSlowInEasing))
                ) {
                    LyricsView(
                        lyricsState = lyricsState,
                        currentTimeMs = state.currentPositionMs,
                        onSeekTo = onSeekToPosition,
                        textColor = Color.White,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            // Track Title & Artist (Left) + 3 Circular Frosted Action Buttons (Right: More, ThumbDown, Heart)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AnimatedContent(
                    targetState = track.id,
                    transitionSpec = {
                        (slideInHorizontally { it / 4 } + fadeIn(tween(220)))
                            .togetherWith(slideOutHorizontally { -it / 4 } + fadeOut(tween(220)))
                    },
                    label = "full_track_info_transition",
                    modifier = Modifier.weight(1f)
                ) { _ ->
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.Start
                    ) {
                        Text(
                            text = track.title,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = track.artist,
                            fontSize = 16.sp,
                            color = Color.White.copy(alpha = 0.72f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(10.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // 1. More Options (Vertical 3 dots)
                    Box {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .frostedGlassBlur(
                                    hazeState = playerHazeState,
                                    tintColor = Color(0x2EFFFFFF),
                                    blurRadius = 18.dp
                                )
                                .clickable { haptics.trigger(AppHapticKind.TICK) { showMoreMenu = true } },
                            contentAlignment = Alignment.Center
                        ) {
                            ThemedIcon(
                                imageVector = Icons.Rounded.MoreVert,
                                contentDescription = "More options",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        AppleDropdownMenu(
                            expanded = showMoreMenu,
                            onDismissRequest = { showMoreMenu = false }
                        ) {
                            val dynamicAccent = MaterialTheme.colorScheme.primary
                            AppleDropdownMenuItem(
                                text = when {
                                    downloadProgress != null -> "Downloading..."
                                    isDownloaded -> "Downloaded (Remove)"
                                    else -> "Download Offline"
                                },
                                icon = if (isDownloaded) Icons.Default.CheckCircle else Icons.Default.Download,
                                iconTint = dynamicAccent,
                                onClick = {
                                    showMoreMenu = false
                                    onToggleDownload(track)
                                }
                            )
                            AppleMenuInsetDivider(startPadding = 54.dp)
                            AppleDropdownMenuItem(
                                text = if (state.isShuffle) "Shuffle: On" else "Shuffle: Off",
                                icon = Icons.Default.Shuffle,
                                iconTint = dynamicAccent,
                                onClick = {
                                    onToggleShuffle()
                                    showMoreMenu = false
                                }
                            )
                            AppleMenuInsetDivider(startPadding = 54.dp)
                            AppleDropdownMenuItem(
                                text = if (state.isRepeat) "Repeat: On" else "Repeat: Off",
                                icon = Icons.Default.Repeat,
                                iconTint = dynamicAccent,
                                onClick = {
                                    onToggleRepeat()
                                    showMoreMenu = false
                                }
                            )
                            AppleMenuInsetDivider(startPadding = 54.dp)
                            AppleDropdownMenuItem(
                                text = "Share Track",
                                icon = Icons.Default.Share,
                                iconTint = dynamicAccent,
                                onClick = {
                                    showMoreMenu = false
                                    onShareTrack(track)
                                }
                            )
                        }
                    }

                    // 2. ThumbDown (bold rounded icon matching reference)
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .frostedGlassBlur(
                                hazeState = playerHazeState,
                                tintColor = Color(if (isDisliked) 0x55FF5252 else 0x2EFFFFFF),
                                blurRadius = 18.dp
                            )
                            .clickable {
                                val nextDisliked = !isDisliked
                                haptics.perform(if (nextDisliked) AppHapticKind.TOGGLE_ON else AppHapticKind.TOGGLE_OFF)
                                val next = dislikedTracks.toMutableSet()
                                if (isDisliked) next.remove(track.id) else next.add(track.id)
                                dislikedTracks = next
                                trackPrefs.edit().putStringSet("disliked_tracks", next).apply()
                                if (!isDisliked) onNext()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        ThemedIcon(
                            imageVector = Icons.Rounded.ThumbDown,
                            contentDescription = "Dislike",
                            tint = Color.White,
                            modifier = Modifier.size(19.dp)
                        )
                    }

                    // 3. Heart / Loved Songs Playlist Toggle
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .frostedGlassBlur(
                                hazeState = playerHazeState,
                                tintColor = Color(if (isLoved) 0x55FF4D6D else 0x2EFFFFFF),
                                blurRadius = 18.dp
                            )
                            .clickable {
                                haptics.perform(if (!isLoved) AppHapticKind.TOGGLE_ON else AppHapticKind.TOGGLE_OFF)
                                onToggleLove(track)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        ThemedIcon(
                            imageVector = if (isLoved) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = if (isLoved) "Remove from Loved Songs" else "Add to Loved Songs",
                            tint = if (isLoved) Color(0xFFFF4D6D) else Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Thick Pill Progress Bar with subtle vertical pill indicator at active position (matches reference 1:1)
            var sliderPosition by remember { mutableFloatStateOf(-1f) }
            val currentProgress = (if (sliderPosition >= 0f) sliderPosition else state.progressFraction).coerceIn(0f, 1f)

            AppleMusicSlider(
                value = currentProgress,
                onValueChange = { sliderPosition = it },
                onValueChangeFinished = {
                    if (sliderPosition >= 0f) {
                        onSeek(sliderPosition)
                        sliderPosition = -1f
                    }
                },
                showThumb = true,
                baseTrackHeight = 8.dp,
                dragTrackHeight = 10.dp,
                modifier = Modifier.fillMaxWidth()
            )

            val elapsedMs = if (sliderPosition >= 0f && state.durationMs > 0) {
                (sliderPosition * state.durationMs).toLong()
            } else {
                state.currentPositionMs
            }.coerceAtLeast(0L)
            val totalSec = (state.durationMs / 1000).coerceAtLeast(0L)
            val elapsedSec = elapsedMs / 1000
            val elapsedText = String.format("%d:%02d", elapsedSec / 60, elapsedSec % 60)
            val totalText = String.format("%d:%02d", totalSec / 60, totalSec % 60)

            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = elapsedText,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White.copy(alpha = 0.72f)
                )
                Text(
                    text = totalText,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White.copy(alpha = 0.72f)
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            // Main Playback Controls (Extra Bold Rounded Icons matching reference 1:1)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(26.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .graphicsLayer {
                            scaleX = prevButtonScale
                            scaleY = prevButtonScale
                        }
                        .clip(CircleShape)
                        .clickable {
                            haptics.perform(AppHapticKind.CLICK)
                            prevClickTrigger++
                            onPrevious()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    ThemedIcon(
                        imageVector = Icons.Rounded.FastRewind,
                        contentDescription = "Previous",
                        tint = Color.White,
                        modifier = Modifier.size(66.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .size(84.dp)
                        .clip(CircleShape)
                        .clickable { haptics.trigger(AppHapticKind.CLICK, onTogglePlayPause) },
                    contentAlignment = Alignment.Center
                ) {
                    AnimatedContent(
                        targetState = Pair(state.isPlaying, state.isBuffering),
                        transitionSpec = {
                            (scaleIn(animationSpec = spring(dampingRatio = 0.65f, stiffness = 450f)) + fadeIn(tween(140)))
                                .togetherWith(scaleOut(animationSpec = spring(dampingRatio = 0.65f, stiffness = 450f)) + fadeOut(tween(140)))
                        },
                        label = "full_play_pause_transition"
                    ) { (isPlaying, isBuffering) ->
                        if (isBuffering) {
                            MetroCirclingDots(
                                dotColor = Color.White,
                                ringSize = 42.dp,
                                dotRadius = 3.2.dp
                            )
                        } else {
                            ThemedIcon(
                                imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = if (isPlaying) "Pause" else "Play",
                                tint = Color.White,
                                modifier = Modifier.size(74.dp)
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .graphicsLayer {
                            scaleX = nextButtonScale
                            scaleY = nextButtonScale
                        }
                        .clip(CircleShape)
                        .clickable {
                            haptics.perform(AppHapticKind.CLICK)
                            nextClickTrigger++
                            onNext()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    ThemedIcon(
                        imageVector = Icons.Rounded.FastForward,
                        contentDescription = "Next",
                        tint = Color.White,
                        modifier = Modifier.size(66.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(26.dp))

            // Bottom Action Bar: Queue List (Left) - Split Frosted Pill [Share | Timer] (Center) - Quote Lyrics Bubble (Right)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp, end = 12.dp, top = 4.dp, bottom = 18.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Far Left: Queue list icon (matches screenshot)
                IconButton(onClick = {
                    haptics.perform(AppHapticKind.TICK)
                    showQueue = true
                }) {
                    ThemedIcon(
                        imageVector = Icons.AutoMirrored.Rounded.FormatListBulleted,
                        contentDescription = "Queue (${queue.size})",
                        tint = Color.White.copy(alpha = 0.90f),
                        modifier = Modifier.size(26.dp)
                    )
                }

                // Center: Connected Split Frosted Pill (2 rounded-inner-cutout halves separated by 2.dp gap)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val leftHalfShape = RoundedCornerShape(topStart = 23.dp, bottomStart = 23.dp, topEnd = 4.dp, bottomEnd = 4.dp)
                    val rightHalfShape = RoundedCornerShape(topStart = 4.dp, bottomStart = 4.dp, topEnd = 23.dp, bottomEnd = 23.dp)

                    Box(
                        modifier = Modifier
                            .width(68.dp)
                            .height(46.dp)
                            .clip(leftHalfShape)
                            .frostedGlassBlur(
                                hazeState = playerHazeState,
                                tintColor = Color(0x2EFFFFFF),
                                blurRadius = 18.dp
                            )
                            .clickable { haptics.trigger(AppHapticKind.CLICK) { onShareTrack(track) } },
                        contentAlignment = Alignment.Center
                    ) {
                        ThemedIcon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Share",
                            tint = Color.White.copy(alpha = 0.92f),
                            modifier = Modifier.size(21.dp)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .width(68.dp)
                            .height(46.dp)
                            .clip(rightHalfShape)
                            .frostedGlassBlur(
                                hazeState = playerHazeState,
                                tintColor = Color(if (sleepTimerSecondsLeft != null) 0x55FFFFFF else 0x2EFFFFFF),
                                blurRadius = 18.dp
                            )
                            .clickable { haptics.trigger(AppHapticKind.CLICK) { showSleepTimerDialog = true } },
                        contentAlignment = Alignment.Center
                    ) {
                        ThemedIcon(
                            imageVector = Icons.Rounded.Timer,
                            contentDescription = "Sleep Timer",
                            tint = if (sleepTimerSecondsLeft != null) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = 0.92f),
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                // Far Right: Speech bubble with quote marks (matches screenshot)
                IconButton(
                    onClick = {
                        haptics.perform(AppHapticKind.TICK)
                        showLyrics = !showLyrics
                    },
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .then(
                            if (showLyrics) {
                                Modifier.frostedGlassBlur(
                                    hazeState = playerHazeState,
                                    tintColor = Color(0x45FFFFFF),
                                    blurRadius = 14.dp
                                )
                            } else Modifier
                        )
                ) {
                    val currentTheme = com.wally.musesick.ui.theme.LocalAppTheme.current
                    if (currentTheme == AppTheme.KENJI || currentTheme == AppTheme.AQUA) {
                        ThemedIcon(
                            imageVector = Icons.Rounded.ChatBubbleOutline,
                            contentDescription = "Lyrics",
                            tint = if (showLyrics) Color.White else Color.White.copy(alpha = 0.90f),
                            modifier = Modifier.size(24.dp)
                        )
                    } else {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.ChatBubbleOutline,
                                contentDescription = "Lyrics",
                                tint = if (showLyrics) Color.White else Color.White.copy(alpha = 0.90f),
                                modifier = Modifier.size(24.dp)
                            )
                            Icon(
                                imageVector = Icons.Rounded.FormatQuote,
                                contentDescription = null,
                                tint = if (showLyrics) Color.White else Color.White.copy(alpha = 0.90f),
                                modifier = Modifier
                                    .size(12.dp)
                                    .offset(y = (-1).dp)
                            )
                        }
                    }
                }
            }
        }

            // Fullscreen Sliding Queue Window Overlay
            AnimatedVisibility(
                visible = showQueue,
                enter = slideInVertically(
                    initialOffsetY = { it },
                    animationSpec = tween(350, easing = FastOutSlowInEasing)
                ) + fadeIn(animationSpec = tween(250)),
                exit = slideOutVertically(
                    targetOffsetY = { it },
                    animationSpec = tween(300, easing = FastOutSlowInEasing)
                ) + fadeOut(animationSpec = tween(200)),
                modifier = Modifier
                    .fillMaxSize()
                    .zIndex(30f)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black)
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 10.dp)
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        // Header Row
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            IconButton(onClick = { showQueue = false }) {
                                Icon(
                                    imageVector = Icons.Default.KeyboardArrowDown,
                                    contentDescription = "Close Queue",
                                    modifier = Modifier.size(28.dp),
                                    tint = Color.White
                                )
                            }

                            Text(
                                text = "QUEUE",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.5.sp,
                                color = Color.White
                            )

                            TextButton(onClick = { showQueue = false }) {
                                Text(
                                    text = "Done",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Up Next (${localQueue.size})",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White
                            )

                            if (canReorder) {
                                Text(
                                    text = "Hold handle to reorder",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.5f)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        LazyColumn(
                            state = queueListState,
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            itemsIndexed(localQueue, key = { _, itemWrapper -> itemWrapper.sessionKey }) { index, itemWrapper ->
                                val item = itemWrapper.track
                                val isCurrent = item.id == track.id
                                val isDragging = draggingIndex == index
                                val isTargeted = isDragging || (heldIndex == index)

                                val zoomScale by animateFloatAsState(
                                    targetValue = if (isTargeted) 1.05f else 1.0f,
                                    animationSpec = spring(
                                        dampingRatio = Spring.DampingRatioMediumBouncy,
                                        stiffness = Spring.StiffnessMedium
                                    ),
                                    label = "queue_card_zoom"
                                )

                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .then(if (!isDragging) Modifier.animateItem() else Modifier)
                                        .zIndex(if (isTargeted) 20f else 1f)
                                        .graphicsLayer {
                                            translationY = if (isDragging) dragOffsetY else 0f
                                            scaleX = zoomScale
                                            scaleY = zoomScale
                                        }
                                        .then(
                                            if (isTargeted) Modifier.border(
                                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.4f)),
                                                shape = RoundedCornerShape(12.dp)
                                            ) else Modifier
                                        )
                                        .clickable { onTrackSelect(item) },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isTargeted) Color(0xFF262626) else Color.Transparent,
                                    tonalElevation = if (isTargeted) 6.dp else 0.dp,
                                    shadowElevation = if (isTargeted) 8.dp else 0.dp
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(start = if (canReorder) 4.dp else 14.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        if (canReorder) {
                                            // Hold and Drag Handle with multi-slot continuous drag gesture
                                            Box(
                                                modifier = Modifier
                                                    .size(40.dp)
                                                    .pointerInput(itemWrapper.sessionKey) {
                                                        detectDragGestures(
                                                            onDragStart = {
                                                                val currentIdx = localQueue.indexOfFirst { it.sessionKey == itemWrapper.sessionKey }
                                                                if (currentIdx != -1) {
                                                                    isDraggingQueueActive = true
                                                                    heldIndex = currentIdx
                                                                    draggingIndex = currentIdx
                                                                    dragOffsetY = 0f
                                                                }
                                                            },
                                                            onDrag = { change, dragAmount ->
                                                                change.consume()
                                                                dragOffsetY += dragAmount.y
                                                                val currentDragIdx = draggingIndex ?: return@detectDragGestures
                                                                val deltaSlots = kotlin.math.round(dragOffsetY / itemHeightPx).toInt()
                                                                if (deltaSlots != 0) {
                                                                    val targetIdx = (currentDragIdx + deltaSlots).coerceIn(0, localQueue.lastIndex)
                                                                    if (targetIdx != currentDragIdx) {
                                                                        val moved = localQueue.removeAt(currentDragIdx)
                                                                        localQueue.add(targetIdx, moved)
                                                                        dragOffsetY -= (targetIdx - currentDragIdx) * itemHeightPx
                                                                        draggingIndex = targetIdx
                                                                        heldIndex = targetIdx
                                                                    }
                                                                }
                                                            },
                                                            onDragEnd = {
                                                                val finalQueue = localQueue.map { it.track }
                                                                heldIndex = null
                                                                draggingIndex = null
                                                                dragOffsetY = 0f
                                                                isDraggingQueueActive = false
                                                                onUpdateQueue?.invoke(finalQueue) ?: onReorderQueue(0, 0)
                                                            },
                                                            onDragCancel = {
                                                                val finalQueue = localQueue.map { it.track }
                                                                heldIndex = null
                                                                draggingIndex = null
                                                                dragOffsetY = 0f
                                                                isDraggingQueueActive = false
                                                                onUpdateQueue?.invoke(finalQueue)
                                                            }
                                                        )
                                                    },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.DragHandle,
                                                    contentDescription = "Hold and drag to reorder",
                                                    tint = if (isTargeted) Color.White else Color.White.copy(alpha = 0.5f),
                                                    modifier = Modifier.size(22.dp)
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(4.dp))
                                        } else {
                                            // For non-reorderable queue (or single item), show index number
                                            Text(
                                                text = "${index + 1}",
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isCurrent) Color.White else Color.White.copy(alpha = 0.6f),
                                                modifier = Modifier.width(28.dp)
                                            )
                                        }

                                        // Thumbnail / Badge
                                        Box(
                                            modifier = Modifier
                                                .size(44.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(Color(0xFF222222)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            val thumbUrl = item.lowResThumbnailUrl ?: item.thumbnailUrl
                                            if (!thumbUrl.isNullOrEmpty()) {
                                                AsyncImage(
                                                    model = thumbUrl,
                                                    contentDescription = null,
                                                    modifier = Modifier.fillMaxSize(),
                                                    contentScale = ContentScale.Crop
                                                )
                                            } else {
                                                NothingFormatBadge(
                                                    label = item.audioFormat.label,
                                                    isHighlighted = item.isLocal
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.width(10.dp))

                                        // Title and Artist
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = item.title,
                                                style = MaterialTheme.typography.bodyLarge,
                                                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                                                color = if (isCurrent) Color.White else Color.White.copy(alpha = 0.9f),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "${item.artist} • ${item.audioFormat.label}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = Color.White.copy(alpha = 0.6f),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }

                                        Spacer(modifier = Modifier.width(6.dp))

                                        Text(
                                            text = item.formattedDuration,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White.copy(alpha = 0.6f)
                                        )

                                        // Three dots menu button
                                        IconButton(
                                            onClick = { onTrackMenuClick(item) },
                                            modifier = Modifier.size(36.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.MoreVert,
                                                contentDescription = "Song options",
                                                tint = Color.White.copy(alpha = 0.7f),
                                                modifier = Modifier.size(20.dp)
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

@Composable
private fun SquigglyPlayerSeekbar(
    progress: Float,
    isPlaying: Boolean,
    appTheme: AppTheme,
    onSeek: (Float) -> Unit,
    onSeekFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isInteracting by remember { mutableStateOf(false) }
    var isDragging by remember { mutableStateOf(false) }

    val isAqua = appTheme == AppTheme.AQUA
    val primaryColor = MaterialTheme.colorScheme.primary

    // Active wave color: Aqua, Kenji, and Custom Color use their themed accent; Default/Image use crisp white
    val activeColor = when (appTheme) {
        AppTheme.AQUA, AppTheme.KENJI, AppTheme.CUSTOM_COLOR, AppTheme.CUSTOM_IMAGE -> primaryColor
        else -> Color.White
    }
    val inactiveTrackColor = Color.White.copy(alpha = 0.28f)

    val animationsEnabled = com.wally.musesick.ui.components.LocalAnimationsEnabled.current

    // Animated amplitude: springs between 3.5.dp when playing and 0.dp when paused (smooth flattening)
    val targetAmplitude = if (isPlaying && animationsEnabled) 3.5.dp else 0.dp
    val animatedAmplitude by animateDpAsState(
        targetValue = targetAmplitude,
        animationSpec = if (animationsEnabled) {
            spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow
            )
        } else {
            androidx.compose.animation.core.snap()
        },
        label = "SquigglyAmplitude"
    )

    // Continuous smooth phase progression only while playing/dragging & animations enabled
    val phase: Float
    val dragWobble: Float
    if (animationsEnabled && (isPlaying || isDragging)) {
        val infiniteTransition = rememberInfiniteTransition(label = "SquigglyTransition")
        val animPhase by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = (2f * Math.PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1400, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "SquigglyPhase"
        )
        val animWobble by infiniteTransition.animateFloat(
            initialValue = -3.5f,
            targetValue = 3.5f,
            animationSpec = infiniteRepeatable(
                animation = tween(260, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "WobbleAngle"
        )
        phase = animPhase
        dragWobble = animWobble
    } else {
        phase = 0f
        dragWobble = 0f
    }

    // Aqua avatar thumb bounce & wobble
    val aquaBounceScale by animateFloatAsState(
        targetValue = if (isInteracting && animationsEnabled) 1.22f else 1.0f,
        animationSpec = if (animationsEnabled) {
            spring(
                dampingRatio = 0.42f,
                stiffness = 500f
            )
        } else {
            androidx.compose.animation.core.snap()
        },
        label = "AquaThumbBounce"
    )
    val aquaRotationAngle = if (isDragging && animationsEnabled) dragWobble else 0f

    // Sleek glassmorphic thumb scale for non-Aqua themes
    val sleekThumbScale by animateFloatAsState(
        targetValue = if (isInteracting) 1.28f else 1.0f,
        animationSpec = spring(
            dampingRatio = 0.5f,
            stiffness = 450f
        ),
        label = "SleekThumbScale"
    )

    val thumbRadiusDp = if (isAqua) 18.dp else 9.dp
    val thumbSizeDp = if (isAqua) 36.dp else 18.dp
    val haptics = rememberAppHaptics()

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(44.dp)
            .pointerInput(thumbRadiusDp) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    down.consume()
                    isInteracting = true
                    haptics.perform(AppHapticKind.TICK)

                    val thumbRadiusPx = thumbRadiusDp.toPx()
                    val usablePx = (size.width - thumbRadiusPx * 2f).coerceAtLeast(1f)
                    val initialFraction = ((down.position.x - thumbRadiusPx) / usablePx).coerceIn(0f, 1f)
                    var lastHapticBucket = (initialFraction * 20f).toInt()
                    onSeek(initialFraction)

                    val pointerId = down.id

                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == pointerId } ?: break
                        if (!change.pressed) {
                            change.consume()
                            break
                        }
                        if (change.positionChange() != Offset.Zero) {
                            change.consume()
                            isDragging = true
                            val fraction = ((change.position.x - thumbRadiusPx) / usablePx).coerceIn(0f, 1f)
                            val bucket = (fraction * 20f).toInt()
                            if (bucket != lastHapticBucket) {
                                lastHapticBucket = bucket
                                haptics.perform(AppHapticKind.SEGMENT_TICK)
                            }
                            onSeek(fraction)
                        }
                    }

                    isInteracting = false
                    isDragging = false
                    haptics.perform(AppHapticKind.TICK)
                    onSeekFinished()
                }
            },
        contentAlignment = Alignment.CenterStart
    ) {
        val widthPx = constraints.maxWidth.toFloat()
        val density = androidx.compose.ui.platform.LocalDensity.current
        val thumbRadiusPx = with(density) { thumbRadiusDp.toPx() }
        val usablePx = (widthPx - thumbRadiusPx * 2f).coerceAtLeast(1f)
        val activeWidthPx = usablePx * progress.coerceIn(0f, 1f)
        val thumbOffsetPx = activeWidthPx.toInt()

        // Seekbar track with Squiggly active wave and inactive line
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
        ) {
            val centerY = size.height / 2f
            val trackThickness = 4.dp.toPx()
            val startX = thumbRadiusPx
            val endX = thumbRadiusPx + activeWidthPx
            val totalTrackEndX = size.width - thumbRadiusPx

            // Inactive track
            if (endX < totalTrackEndX) {
                drawLine(
                    color = inactiveTrackColor,
                    start = Offset(endX, centerY),
                    end = Offset(totalTrackEndX, centerY),
                    strokeWidth = trackThickness,
                    cap = StrokeCap.Round
                )
            }

            // Active squiggly wave track
            if (activeWidthPx > 0f) {
                val amplitudePx = animatedAmplitude.toPx()

                if (amplitudePx <= 0.08f) {
                    // Straight flat line when paused
                    drawLine(
                        color = activeColor,
                        start = Offset(startX, centerY),
                        end = Offset(endX, centerY),
                        strokeWidth = trackThickness,
                        cap = StrokeCap.Round
                    )
                } else {
                    // Squiggly sine wave when playing, smoothly tapering at both ends
                    val wavelengthPx = 36.dp.toPx()
                    val rampDistPx = 16.dp.toPx().coerceAtMost(activeWidthPx / 2f)
                    val stepPx = 2.dp.toPx()

                    val wavePath = Path()
                    wavePath.moveTo(startX, centerY)

                    var currentX = startX
                    while (currentX < endX) {
                        val progressFromStart = currentX - startX
                        val remainToEnd = endX - currentX

                        val rampFactor = if (rampDistPx > 0f) {
                            (minOf(progressFromStart, remainToEnd) / rampDistPx).coerceIn(0f, 1f)
                        } else {
                            0f
                        }

                        val localAmp = amplitudePx * rampFactor
                        val angle = ((currentX - startX) / wavelengthPx) * (2f * Math.PI.toFloat()) - phase
                        val y = centerY + localAmp * kotlin.math.sin(angle)

                        wavePath.lineTo(currentX, y)
                        currentX += stepPx
                    }

                    wavePath.lineTo(endX, centerY)

                    drawPath(
                        path = wavePath,
                        color = activeColor,
                        style = Stroke(
                            width = trackThickness,
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round
                        )
                    )
                }
            }
        }

        // Thumb Indicator
        if (isAqua) {
            Box(
                modifier = Modifier
                    .offset { IntOffset(thumbOffsetPx, 0) }
                    .size(thumbSizeDp)
                    .graphicsLayer {
                        scaleX = aquaBounceScale
                        scaleY = aquaBounceScale
                        this.rotationZ = aquaRotationAngle
                        if (isInteracting) {
                            shadowElevation = 10f
                        }
                    }
                    .clip(CircleShape)
                    .background(Color.White)
                    .border(1.5.dp, primaryColor, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.playseekbar2),
                    contentDescription = "Playback Position",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                )
            }
        } else {
            Box(
                modifier = Modifier
                    .offset { IntOffset(thumbOffsetPx, 0) }
                    .size(thumbSizeDp)
                    .graphicsLayer {
                        scaleX = sleekThumbScale
                        scaleY = sleekThumbScale
                        shadowElevation = if (isInteracting) 8f else 2f
                    }
                    .clip(CircleShape)
                    .background(
                        if (appTheme == AppTheme.CUSTOM_COLOR || appTheme == AppTheme.CUSTOM_IMAGE) primaryColor else Color.White
                    )
                    .border(
                        1.5.dp,
                        Color.White.copy(alpha = 0.85f),
                        CircleShape
                    )
            )
        }
    }
}

@Composable
fun AppleMusicSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    onValueChangeFinished: () -> Unit,
    showThumb: Boolean,
    baseTrackHeight: androidx.compose.ui.unit.Dp = 5.dp,
    dragTrackHeight: androidx.compose.ui.unit.Dp = 7.dp,
    modifier: Modifier = Modifier
) {
    val clamped = value.coerceIn(0f, 1f)
    val haptics = rememberAppHaptics()
    var isDragging by remember { mutableStateOf(false) }
    var lastHapticBucket by remember { mutableIntStateOf(-1) }

    BoxWithConstraints(
        modifier = modifier
            .height(16.dp)
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    val width = size.width.toFloat().coerceAtLeast(1f)
                    haptics.perform(AppHapticKind.TICK)
                    onValueChange((offset.x / width).coerceIn(0f, 1f))
                    onValueChangeFinished()
                }
            }
            .pointerInput(Unit) {
                detectHorizontalDragGestures(
                    onDragStart = { offset ->
                        isDragging = true
                        val width = size.width.toFloat().coerceAtLeast(1f)
                        val frac = (offset.x / width).coerceIn(0f, 1f)
                        lastHapticBucket = (frac * 20f).toInt()
                        haptics.perform(AppHapticKind.TICK)
                        onValueChange(frac)
                    },
                    onHorizontalDrag = { change, _ ->
                        change.consume()
                        val width = size.width.toFloat().coerceAtLeast(1f)
                        val frac = (change.position.x / width).coerceIn(0f, 1f)
                        val bucket = (frac * 20f).toInt()
                        if (bucket != lastHapticBucket) {
                            lastHapticBucket = bucket
                            haptics.perform(AppHapticKind.SEGMENT_TICK)
                        }
                        onValueChange(frac)
                    },
                    onDragEnd = {
                        isDragging = false
                        lastHapticBucket = -1
                        haptics.perform(AppHapticKind.TICK)
                        onValueChangeFinished()
                    },
                    onDragCancel = {
                        isDragging = false
                        lastHapticBucket = -1
                        onValueChangeFinished()
                    }
                )
            },
        contentAlignment = Alignment.CenterStart
    ) {
        val trackHeight = if (isDragging) dragTrackHeight else baseTrackHeight
        val thumbWidth = 4.dp
        val thumbOffsetPx = with(LocalDensity.current) {
            ((maxWidth - thumbWidth) * clamped).toPx().toInt()
        }

        // Track background
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(trackHeight)
                .clip(RoundedCornerShape(50))
                .background(Color.White.copy(alpha = 0.24f))
        ) {
            // Active track fill
            Box(
                modifier = Modifier
                    .fillMaxWidth(clamped)
                    .height(trackHeight)
                    .clip(RoundedCornerShape(50))
                    .background(Color.White.copy(alpha = 0.88f))
            )
        }

        if (showThumb) {
            Box(
                modifier = Modifier
                    .offset { IntOffset(thumbOffsetPx, 0) }
                    .size(width = 3.dp, height = trackHeight + 2.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color.White)
            )
        }
    }
}
