package com.wally.musesick.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.zIndex
import com.wally.musesick.R
import com.wally.musesick.ui.components.AnimatedAquaBackground
import com.wally.musesick.ui.components.LocalAnimationsEnabled
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.FormatListBulleted
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.FastForward
import androidx.compose.material.icons.outlined.FastRewind
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Shuffle
import androidx.compose.material.icons.outlined.Timer
import com.wally.musesick.ui.components.ThemedIcon
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.FastRewind
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import java.io.File
import com.wally.musesick.model.LyricsUiState
import com.wally.musesick.model.PlaybackState
import com.wally.musesick.model.Track
import com.wally.musesick.ui.components.AppleDropdownMenu
import com.wally.musesick.ui.components.AppleDropdownMenuItem
import com.wally.musesick.ui.components.AppleMenuDestructiveRed
import com.wally.musesick.ui.components.AppleMenuGroup
import com.wally.musesick.ui.components.AppleMenuInsetDivider
import com.wally.musesick.ui.components.AppleMenuRow
import com.wally.musesick.ui.components.AppleMusicDialog
import com.wally.musesick.ui.components.AppleMusicSecondaryButton
import com.wally.musesick.ui.components.LyricsView
import com.wally.musesick.ui.components.MetroAppBar
import com.wally.musesick.ui.components.MetroAppBarButton
import com.wally.musesick.ui.components.MetroCirclingDots
import com.wally.musesick.ui.components.MetroCircleOutlinedButton
import com.wally.musesick.ui.components.MetroColors
import com.wally.musesick.ui.components.MetroEqualizerBars
import com.wally.musesick.ui.components.MetroPivotTabs
import com.wally.musesick.ui.components.AppHapticKind
import com.wally.musesick.ui.components.LocalMetroFontSizes
import com.wally.musesick.ui.components.MetroWin81StartBackground
import com.wally.musesick.ui.components.isWin81PatternVariant
import com.wally.musesick.ui.components.rememberAppHaptics
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MetroFullPlayer(
    state: PlaybackState,
    queue: List<Track>,
    onTogglePlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onSeek: (Float) -> Unit,
    onToggleShuffle: () -> Unit,
    onToggleRepeat: () -> Unit,
    onTrackSelect: (Track) -> Unit,
    onReorderQueue: (Int, Int) -> Unit = { _, _ -> },
    onUpdateQueue: ((List<Track>) -> Unit)? = null,
    isQueueReorderable: Boolean = true,
    onRemoveFromQueue: (Int) -> Unit,
    onTrackMenuClick: (Track) -> Unit,
    onClose: () -> Unit,
    lyricsState: LyricsUiState,
    onSeekToPosition: (Long) -> Unit,
    onShareTrack: (Track) -> Unit,
    isDownloaded: Boolean,
    downloadProgress: Float?,
    onToggleDownload: (Track) -> Unit,
    isLoved: Boolean,
    onToggleLove: (Track) -> Unit,
    themeVariant: String = "",
    customThemeImagePath: String? = null,
    wallpaperOpacity: Float = 0.42f,
    modifier: Modifier = Modifier
) {
    val track = state.currentTrack ?: return
    val accent = MaterialTheme.colorScheme.primary
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { 3 })
    val coroutineScope = rememberCoroutineScope()
    val haptics = rememberAppHaptics()
    val hostView = androidx.compose.ui.platform.LocalView.current
    val isLyricsActive = pagerState.currentPage == 2
    DisposableEffect(hostView, isLyricsActive) {
        if (isLyricsActive) {
            hostView.keepScreenOn = true
        }
        onDispose {
            hostView.keepScreenOn = false
        }
    }

    LaunchedEffect(pagerState) {
        androidx.compose.runtime.snapshotFlow { pagerState.settledPage }
            .drop(1)
            .collect { haptics.perform(AppHapticKind.TICK) }
    }

    var sleepTimerSecondsLeft by remember { mutableStateOf<Int?>(null) }
    var showSleepTimerDialog by remember { mutableStateOf(false) }
    var showOverflowMenu by remember { mutableStateOf(false) }

    LaunchedEffect(sleepTimerSecondsLeft) {
        val remaining = sleepTimerSecondsLeft ?: return@LaunchedEffect
        if (remaining <= 0) {
            sleepTimerSecondsLeft = null
            if (state.isPlaying) onTogglePlayPause()
        } else {
            delay(1000L)
            sleepTimerSecondsLeft = remaining - 1
        }
    }

    if (showSleepTimerDialog) {
        val timerOptions = listOf(15, 30, 45, 60)
        AppleMusicDialog(
            onDismissRequest = { showSleepTimerDialog = false },
            title = {
                Text(
                    text = "sleep timer",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Light,
                    color = Color.White
                )
            },
            text = {
                AppleMenuGroup {
                    timerOptions.forEachIndexed { idx, mins ->
                        AppleMenuRow(
                            icon = Icons.Rounded.Timer,
                            title = "$mins minutes",
                            showChevron = false,
                            onClick = {
                                sleepTimerSecondsLeft = mins * 60
                                showSleepTimerDialog = false
                            }
                        )
                        if (idx < timerOptions.lastIndex || sleepTimerSecondsLeft != null) {
                            AppleMenuInsetDivider(startPadding = 16.dp)
                        }
                    }
                    if (sleepTimerSecondsLeft != null) {
                        AppleMenuRow(
                            icon = Icons.Default.Close,
                            title = "turn off timer",
                            titleColor = AppleMenuDestructiveRed,
                            showChevron = false,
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
                    Text("close")
                }
            }
        )
    }

    val animationsEnabled = LocalAnimationsEnabled.current
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MetroColors.Black)
    ) {
        when (themeVariant.lowercase()) {
            "aqua" -> {
                AnimatedAquaBackground(
                    animationsEnabled = animationsEnabled,
                    wallpaperOpacity = wallpaperOpacity,
                    modifier = Modifier.fillMaxSize()
                )
            }
            "kenji" -> {
                Image(
                    painter = painterResource(id = R.drawable.kenji_bg),
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxSize()
                        .scale(1.05f)
                        .clipToBounds()
                        .graphicsLayer { alpha = wallpaperOpacity.coerceIn(0f, 1f) },
                    contentScale = ContentScale.Crop
                )
            }
            "custom_image" -> {
                if (!customThemeImagePath.isNullOrEmpty()) {
                    val context = LocalContext.current
                    val customReq = remember(customThemeImagePath) {
                        ImageRequest.Builder(context)
                            .data(File(customThemeImagePath))
                            .size(360, 640)
                            .crossfade(false)
                            .build()
                    }
                    AsyncImage(
                        model = customReq,
                        contentDescription = null,
                        modifier = Modifier
                            .fillMaxSize()
                            .scale(1.05f)
                            .clipToBounds()
                            .graphicsLayer { alpha = wallpaperOpacity.coerceIn(0f, 1f) },
                        contentScale = ContentScale.Crop
                    )
                }
            }
            else -> {
                if (isWin81PatternVariant(themeVariant)) {
                    MetroWin81StartBackground(
                        variantId = themeVariant,
                        animationsEnabled = animationsEnabled,
                        darkScrimAlpha = 0.44f,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }

        Column(
            modifier = Modifier.fillMaxSize()
        ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(start = 16.dp, end = 16.dp, top = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            MetroCircleOutlinedButton(
                onClick = { haptics.trigger(AppHapticKind.TICK, onClose) },
                size = 34.dp,
                borderWidth = 1.6.dp
            ) { iconTint ->
                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = "Close",
                    tint = iconTint,
                    modifier = Modifier.size(20.dp)
                )
            }

            MetroPivotTabs(
                tabs = listOf("now playing", "queue", "lyrics"),
                selectedIndex = pagerState.currentPage,
                onSelectTab = { idx ->
                    coroutineScope.launch { pagerState.animateScrollToPage(idx) }
                },
                horizontalPadding = 16.dp,
                fontSizeSp = (LocalMetroFontSizes.current.pivotSp * 0.88f).toInt().coerceAtLeast(16),
                pagerState = pagerState,
                modifier = Modifier.weight(1f)
            )
        }

        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) { page ->
            when (page) {
                0 -> MetroNowPlayingPage(
                    track = track,
                    state = state,
                    accent = accent,
                    onSeek = onSeek,
                    onToggleShuffle = onToggleShuffle,
                    onPrevious = onPrevious,
                    onTogglePlayPause = onTogglePlayPause,
                    onNext = onNext,
                    onToggleRepeat = onToggleRepeat
                )
                1 -> MetroQueuePage(
                    queue = queue,
                    currentTrackId = track.id,
                    accent = accent,
                    isQueueReorderable = isQueueReorderable,
                    onTrackSelect = onTrackSelect,
                    onReorderQueue = onReorderQueue,
                    onUpdateQueue = onUpdateQueue,
                    onRemoveFromQueue = onRemoveFromQueue,
                    onTrackMenuClick = onTrackMenuClick
                )
                else -> Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp, vertical = 12.dp)
                ) {
                    LyricsView(
                        lyricsState = lyricsState,
                        currentTimeMs = state.currentPositionMs,
                        onSeekTo = onSeekToPosition,
                        textColor = Color.White
                    )
                }
            }
        }

        MetroAppBar(
            onOverflowClick = { showOverflowMenu = true },
            overflowMenuContent = {
                AppleDropdownMenu(
                    expanded = showOverflowMenu,
                    onDismissRequest = { showOverflowMenu = false }
                ) {
                    AppleDropdownMenuItem(
                        text = "track options",
                        icon = Icons.Default.MoreVert,
                        onClick = {
                            showOverflowMenu = false
                            onTrackMenuClick(track)
                        }
                    )
                    AppleDropdownMenuItem(
                        text = "view queue",
                        icon = Icons.AutoMirrored.Rounded.FormatListBulleted,
                        onClick = {
                            showOverflowMenu = false
                            coroutineScope.launch { pagerState.animateScrollToPage(1) }
                        }
                    )
                    AppleDropdownMenuItem(
                        text = "view lyrics",
                        icon = Icons.Rounded.FormatQuote,
                        onClick = {
                            showOverflowMenu = false
                            coroutineScope.launch { pagerState.animateScrollToPage(2) }
                        }
                    )
                }
            }
        ) {
            MetroAppBarButton(
                icon = if (isLoved) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                label = if (isLoved) "loved" else "love",
                isActive = isLoved,
                onClick = {
                    haptics.perform(if (!isLoved) AppHapticKind.TOGGLE_ON else AppHapticKind.TOGGLE_OFF)
                    onToggleLove(track)
                }
            )
            MetroAppBarButton(
                icon = Icons.Outlined.Share,
                label = "share",
                onClick = { onShareTrack(track) }
            )
            MetroAppBarButton(
                icon = Icons.Outlined.Timer,
                label = sleepTimerSecondsLeft?.let { "${it / 60}m" } ?: "timer",
                isActive = sleepTimerSecondsLeft != null,
                onClick = { showSleepTimerDialog = true }
            )
            MetroAppBarButton(
                icon = if (isDownloaded) Icons.Outlined.CheckCircle else Icons.Outlined.Download,
                label = when {
                    downloadProgress != null -> "${(downloadProgress * 100).toInt()}%"
                    isDownloaded -> "saved"
                    else -> "save"
                },
                isActive = isDownloaded,
                onClick = { onToggleDownload(track) }
            )
        }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MetroNowPlayingPage(
    track: Track,
    state: PlaybackState,
    accent: Color,
    onSeek: (Float) -> Unit,
    onToggleShuffle: () -> Unit,
    onPrevious: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onNext: () -> Unit,
    onToggleRepeat: () -> Unit
) {
    val haptics = rememberAppHaptics()
    var isDragging by remember { mutableStateOf(false) }
    var dragFraction by remember { mutableFloatStateOf(0f) }
    var lastHapticBucket by remember { mutableIntStateOf(-1) }
    val sliderValue = if (isDragging) dragFraction else state.progressFraction

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Spacer(modifier = Modifier.height(4.dp))

        // Sharp 0.dp album art with Windows Phone equalizer Live Tile corner badge
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 310.dp)
                .aspectRatio(1f)
                .background(Color(0xFF141414))
                .border(1.dp, Color.White.copy(alpha = 0.14f), RectangleShape),
            contentAlignment = Alignment.Center
        ) {
            if (!track.highResThumbnailUrl.isNullOrBlank() || !track.thumbnailUrl.isNullOrBlank()) {
                AsyncImage(
                    model = track.highResThumbnailUrl ?: track.thumbnailUrl,
                    contentDescription = track.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Icon(
                    imageVector = Icons.Default.MusicNote,
                    contentDescription = null,
                    tint = MetroColors.SubtleText,
                    modifier = Modifier.size(64.dp)
                )
            }

            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(60.dp)
                    .background(accent)
                    .padding(6.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    MetroEqualizerBars(isPlaying = state.isPlaying)
                    Text(
                        text = track.audioFormat.name.lowercase(),
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                }
            }
        }

        val fontSizes = LocalMetroFontSizes.current
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = track.title,
                fontSize = (fontSizes.sectionSp + 2).coerceIn(18, 60).sp,
                fontWeight = FontWeight.Light,
                letterSpacing = (-0.5).sp,
                color = Color.White,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Visible
            )
            Text(
                text = track.artist,
                fontSize = (fontSizes.listSubtitleSp + 3).coerceIn(12, 34).sp,
                fontWeight = FontWeight.Normal,
                color = accent,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Visible
            )

            Spacer(modifier = Modifier.height(8.dp))

            Slider(
                value = sliderValue,
                onValueChange = {
                    if (!isDragging) {
                        haptics.perform(AppHapticKind.TICK)
                        lastHapticBucket = (it * 20f).toInt()
                    } else {
                        val bucket = (it * 20f).toInt()
                        if (bucket != lastHapticBucket) {
                            lastHapticBucket = bucket
                            haptics.perform(AppHapticKind.SEGMENT_TICK)
                        }
                    }
                    isDragging = true
                    dragFraction = it
                },
                onValueChangeFinished = {
                    haptics.perform(AppHapticKind.TICK)
                    lastHapticBucket = -1
                    onSeek(dragFraction)
                    isDragging = false
                },
                colors = SliderDefaults.colors(
                    thumbColor = Color.White,
                    activeTrackColor = accent,
                    inactiveTrackColor = Color(0xFF2C2C2C)
                ),
                thumb = {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .background(Color.White, RectangleShape)
                    )
                },
                track = { sliderState ->
                    SliderDefaults.Track(
                        sliderState = sliderState,
                        modifier = Modifier.height(2.5.dp),
                        colors = SliderDefaults.colors(
                            activeTrackColor = accent,
                            inactiveTrackColor = Color(0xFF2C2C2C)
                        ),
                        thumbTrackGapSize = 0.dp,
                        drawStopIndicator = null
                    )
                },
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = state.formattedPosition,
                    fontSize = 12.sp,
                    color = MetroColors.SubtleText
                )
                Text(
                    text = state.formattedDuration,
                    fontSize = 12.sp,
                    color = MetroColors.SubtleText
                )
            }
        }

        // Circular outlined WP8 transport controls
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 10.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = {
                haptics.perform(if (!state.isShuffle) AppHapticKind.TOGGLE_ON else AppHapticKind.TOGGLE_OFF)
                onToggleShuffle()
            }) {
                ThemedIcon(
                    imageVector = Icons.Outlined.Shuffle,
                    contentDescription = "Shuffle",
                    tint = if (state.isShuffle) accent else Color.White.copy(alpha = 0.72f),
                    modifier = Modifier.size(22.dp)
                )
            }

            MetroCircleOutlinedButton(
                onClick = { haptics.trigger(AppHapticKind.CLICK, onPrevious) },
                size = 48.dp,
                borderWidth = 1.8.dp
            ) { iconTint ->
                ThemedIcon(
                    imageVector = Icons.Outlined.FastRewind,
                    contentDescription = "Previous",
                    tint = iconTint,
                    modifier = Modifier.size(24.dp)
                )
            }

            MetroCircleOutlinedButton(
                onClick = { haptics.trigger(AppHapticKind.CLICK, onTogglePlayPause) },
                size = 64.dp,
                borderWidth = 2.2.dp
            ) { iconTint ->
                if (state.isBuffering) {
                    MetroCirclingDots(
                        dotColor = iconTint,
                        ringSize = 32.dp,
                        dotRadius = 2.4.dp
                    )
                } else {
                    ThemedIcon(
                        imageVector = if (state.isPlaying) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                        contentDescription = if (state.isPlaying) "Pause" else "Play",
                        tint = iconTint,
                        modifier = Modifier.size(34.dp)
                    )
                }
            }

            MetroCircleOutlinedButton(
                onClick = { haptics.trigger(AppHapticKind.CLICK, onNext) },
                size = 48.dp,
                borderWidth = 1.8.dp
            ) { iconTint ->
                ThemedIcon(
                    imageVector = Icons.Outlined.FastForward,
                    contentDescription = "Next",
                    tint = iconTint,
                    modifier = Modifier.size(24.dp)
                )
            }

            IconButton(onClick = {
                haptics.perform(if (!state.isRepeat) AppHapticKind.TOGGLE_ON else AppHapticKind.TOGGLE_OFF)
                onToggleRepeat()
            }) {
                ThemedIcon(
                    imageVector = Icons.Outlined.Repeat,
                    contentDescription = "Repeat",
                    tint = if (state.isRepeat) accent else Color.White.copy(alpha = 0.72f),
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
private fun MetroQueuePage(
    queue: List<Track>,
    currentTrackId: String,
    accent: Color,
    isQueueReorderable: Boolean,
    onTrackSelect: (Track) -> Unit,
    onReorderQueue: (Int, Int) -> Unit,
    onUpdateQueue: ((List<Track>) -> Unit)?,
    onRemoveFromQueue: (Int) -> Unit,
    onTrackMenuClick: (Track) -> Unit
) {
    val haptics = rememberAppHaptics()
    val fontSizes = LocalMetroFontSizes.current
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
    var itemHeightPx by remember { mutableFloatStateOf(with(density) { 72.dp.toPx() }) }

    LaunchedEffect(isDraggingQueueActive) {
        if (isDraggingQueueActive) {
            while (isActive && isDraggingQueueActive) {
                val dragIdx = draggingIndex
                if (dragIdx != null) {
                    val itemInfo = queueListState.layoutInfo.visibleItemsInfo.firstOrNull { it.index == dragIdx + 1 }
                    if (itemInfo != null) {
                        itemHeightPx = itemInfo.size.toFloat().coerceAtLeast(48f)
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

    LazyColumn(
        state = queueListState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp)
    ) {
        item {
            Text(
                text = "up next (${localQueue.size})",
                fontSize = fontSizes.sectionSp.sp,
                fontWeight = FontWeight.Light,
                color = MetroColors.SubtleText,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Visible,
                modifier = Modifier.padding(bottom = 14.dp)
            )
        }
        itemsIndexed(localQueue, key = { _, wrapper -> wrapper.sessionKey }) { idx, itemWrapper ->
            val track = itemWrapper.track
            val isCurrent = track.id == currentTrackId
            val isDragging = idx == draggingIndex
            val isTargeted = idx == heldIndex
            val zoomScale by animateFloatAsState(
                targetValue = if (isTargeted) 1.03f else 1f,
                animationSpec = spring(stiffness = 450f, dampingRatio = 0.72f),
                label = "metro_queue_zoom"
            )
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (!isDragging) Modifier.animateItem() else Modifier)
                    .zIndex(if (isTargeted) 10f else 1f)
                    .graphicsLayer {
                        translationY = if (isDragging) dragOffsetY else 0f
                        scaleX = zoomScale
                        scaleY = zoomScale
                    }
                    .clickable { haptics.trigger(AppHapticKind.CLICK) { onTrackSelect(track) } },
                shape = RectangleShape,
                color = if (isTargeted) Color(0xFF1A1A1A) else Color.Transparent,
                border = if (isTargeted) BorderStroke(1.dp, accent) else null,
                tonalElevation = 0.dp,
                shadowElevation = 0.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 11.dp, horizontal = if (isTargeted) 6.dp else 0.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (canReorder) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .pointerInput(itemWrapper.sessionKey) {
                                    detectDragGestures(
                                        onDragStart = {
                                            val currentIdx = localQueue.indexOfFirst { it.sessionKey == itemWrapper.sessionKey }
                                            if (currentIdx != -1) {
                                                haptics.perform(AppHapticKind.LONG_PRESS)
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
                                                    haptics.perform(AppHapticKind.SEGMENT_TICK)
                                                }
                                            }
                                        },
                                        onDragEnd = {
                                            haptics.perform(AppHapticKind.TICK)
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
                                contentDescription = "Hold and drag to arrange",
                                tint = if (isTargeted) accent else MetroColors.SubtleText,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                    }
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .background(Color(0xFF141414)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (!track.thumbnailUrl.isNullOrBlank()) {
                            AsyncImage(
                                model = track.thumbnailUrl,
                                contentDescription = track.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.MusicNote,
                                contentDescription = null,
                                tint = MetroColors.SubtleText,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clipToBounds()
                    ) {
                        Text(
                            text = track.title,
                            fontSize = fontSizes.listTitleSp.sp,
                            fontWeight = if (isCurrent) FontWeight.Medium else FontWeight.Light,
                            color = if (isCurrent) accent else Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = track.artist,
                            fontSize = fontSizes.listSubtitleSp.sp,
                            color = MetroColors.SubtleText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(onClick = { haptics.trigger(AppHapticKind.TICK) { onTrackMenuClick(track) } }) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = "Options",
                            tint = MetroColors.SubtleText,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(onClick = { haptics.trigger(AppHapticKind.CLICK) { onRemoveFromQueue(idx) } }) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Remove",
                            tint = MetroColors.SubtleText,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
            HorizontalDivider(color = Color.White.copy(alpha = 0.08f), thickness = 0.5.dp)
        }
    }
}
