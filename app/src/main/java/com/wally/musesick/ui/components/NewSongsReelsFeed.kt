package com.wally.musesick.ui.components

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import com.wally.musesick.R
import com.wally.musesick.model.NewSongReelItem
import com.wally.musesick.model.Track
import com.wally.musesick.repository.YouTubeRepository
import com.wally.musesick.ui.screens.AppleMusicSlider
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.haze
import kotlinx.coroutines.delay

@OptIn(UnstableApi::class)
@ExperimentalFoundationApi
@Composable
fun NewSongsReelsFeed(
    reels: List<NewSongReelItem>,
    pagerState: PagerState,
    isActive: Boolean,
    isMuted: Boolean,
    isLoading: Boolean,
    isOffline: Boolean,
    lovedTrackIds: Set<String>,
    onEnsureReelResolved: (Int) -> Unit,
    onLoadMore: () -> Unit,
    onRefresh: () -> Unit,
    onToggleMute: () -> Unit,
    onPlayFullSong: (Track) -> Unit,
    onToggleLove: (Track) -> Unit,
    onBookmarkClick: (Track) -> Unit,
    onShareClick: (Track) -> Unit,
    onMoreClick: (Track) -> Unit,
    modifier: Modifier = Modifier
) {
    LaunchedEffect(isActive, pagerState.settledPage, reels.size) {
        if (isActive && reels.isNotEmpty()) {
            onEnsureReelResolved(pagerState.settledPage)
            if (pagerState.settledPage >= reels.size - 3) {
                onLoadMore()
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .clipToBounds()
            .background(Color.Black)
    ) {
        when {
            isOffline && reels.isEmpty() -> {
                EmptyReelsState(
                    icon = Icons.Default.CloudOff,
                    title = "You're Offline",
                    subtitle = "Connect to the internet to watch New Songs reels",
                    actionLabel = null,
                    onAction = null
                )
            }
            isLoading && reels.isEmpty() -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(
                            color = MaterialTheme.colorScheme.primary,
                            strokeWidth = 3.dp,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "Finding new releases & best parts...",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.White.copy(alpha = 0.78f)
                        )
                    }
                }
            }
            reels.isEmpty() -> {
                EmptyReelsState(
                    icon = Icons.Rounded.MusicNote,
                    title = "No New Songs Yet",
                    subtitle = "Tap refresh to discover fresh music videos",
                    actionLabel = "Refresh",
                    onAction = onRefresh
                )
            }
            else -> {
                VerticalPager(
                    state = pagerState,
                    beyondViewportPageCount = 1,
                    flingBehavior = PagerDefaults.flingBehavior(state = pagerState),
                    key = { idx -> reels.getOrNull(idx)?.track?.id ?: "empty_$idx" },
                    modifier = Modifier
                        .fillMaxSize()
                        .clipToBounds()
                ) { page ->
                    val reel = reels[page]
                    val isSettled = pagerState.settledPage == page
                    val shouldAttachPlayer = isActive && !isOffline &&
                        (isSettled || page == pagerState.settledPage + 1)

                    NewSongReelPage(
                        reel = reel,
                        isSettled = isSettled,
                        isFeedActive = isActive,
                        shouldAttachPlayer = shouldAttachPlayer,
                        isMuted = isMuted,
                        isLoved = lovedTrackIds.contains(reel.track.id),
                        onToggleMute = onToggleMute,
                        onPlayFullSong = { onPlayFullSong(reel.track) },
                        onToggleLove = { onToggleLove(reel.track) },
                        onShareClick = { onShareClick(reel.track) },
                        onMoreClick = { onMoreClick(reel.track) },
                        onRetryResolve = { onEnsureReelResolved(page) }
                    )
                }
            }
        }
    }
}

@OptIn(UnstableApi::class)
@Composable
private fun NewSongReelPage(
    reel: NewSongReelItem,
    isSettled: Boolean,
    isFeedActive: Boolean,
    shouldAttachPlayer: Boolean,
    isMuted: Boolean,
    isLoved: Boolean,
    onToggleMute: () -> Unit,
    onPlayFullSong: () -> Unit,
    onToggleLove: () -> Unit,
    onShareClick: () -> Unit,
    onMoreClick: () -> Unit,
    onRetryResolve: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val animationsEnabled = LocalAnimationsEnabled.current
    val track = reel.track
    val reelHazeState = remember { HazeState() }

    var isUserPaused by remember(track.id) { mutableStateOf(false) }
    var isVideoRendered by remember(reel.streamUrl) { mutableStateOf(false) }
    var isPlayerBuffering by remember(reel.streamUrl) { mutableStateOf(true) }
    var hasSoughtToBestPart by remember(reel.streamUrl, reel.bestPartStartMs) { mutableStateOf(false) }
    var clipProgress by remember(track.id) { mutableFloatStateOf(0f) }
    var sliderPosition by remember(track.id) { mutableFloatStateOf(-1f) }
    var activeExoPlayer by remember(reel.streamUrl) { mutableStateOf<ExoPlayer?>(null) }

    val clipStartMs = reel.bestPartStartMs.coerceAtLeast(0L)
    val clipEndMs = remember(reel.bestPartStartMs, reel.bestPartEndMs, reel.durationMs) {
        when {
            reel.bestPartEndMs > clipStartMs + 5_000L -> reel.bestPartEndMs
            reel.durationMs > clipStartMs + 5_000L -> reel.durationMs
            else -> clipStartMs + 30_000L
        }
    }
    val clipDurationMs = (clipEndMs - clipStartMs).coerceAtLeast(1_000L)
    var clipElapsedMs by remember(track.id) { mutableLongStateOf(0L) }

    val currentIsSettled by rememberUpdatedState(isSettled)
    val currentIsFeedActive by rememberUpdatedState(isFeedActive)
    val currentIsUserPaused by rememberUpdatedState(isUserPaused)

    var showPausePulse by remember { mutableStateOf(false) }
    var pausePulseNonce by remember { mutableIntStateOf(0) }
    var showHeartBurst by remember { mutableStateOf(false) }
    var heartBurstNonce by remember { mutableIntStateOf(0) }

    LaunchedEffect(pausePulseNonce) {
        if (pausePulseNonce > 0) {
            showPausePulse = true
            delay(650)
            showPausePulse = false
        }
    }

    LaunchedEffect(heartBurstNonce) {
        if (heartBurstNonce > 0) {
            showHeartBurst = true
            delay(600)
            showHeartBurst = false
        }
    }

    val heartScale by animateFloatAsState(
        targetValue = if (showHeartBurst) 1.15f else 0.35f,
        animationSpec = if (animationsEnabled) {
            spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium)
        } else {
            androidx.compose.animation.core.snap()
        },
        label = "reelHeartScale"
    )
    val heartAlpha by animateFloatAsState(
        targetValue = if (showHeartBurst) 1f else 0f,
        animationSpec = tween(if (animationsEnabled) 220 else 0),
        label = "reelHeartAlpha"
    )

    val videoAlpha by animateFloatAsState(
        targetValue = if (isVideoRendered && !reel.streamUrl.isNullOrBlank()) 1f else 0f,
        animationSpec = tween(durationMillis = if (animationsEnabled) 220 else 0),
        label = "reelVideoAlpha"
    )

    val coverUrl = remember(track.id, track.highResThumbnailUrl, track.thumbnailUrl) {
        track.highResThumbnailUrl ?: track.thumbnailUrl
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clipToBounds()
            .background(Color.Black)
            .pointerInput(track.id, isLoved) {
                detectTapGestures(
                    onTap = {
                        isUserPaused = !isUserPaused
                        pausePulseNonce++
                    },
                    onDoubleTap = {
                        if (!isLoved) {
                            onToggleLove()
                        }
                        heartBurstNonce++
                    }
                )
            }
    ) {
        // Haze source wrapper: cover artwork + YouTube video + gradients
        Box(
            modifier = Modifier
                .fillMaxSize()
                .haze(state = reelHazeState)
        ) {
            // 1. Instant full-bleed cover placeholder while YouTube video buffers
            if (!coverUrl.isNullOrBlank()) {
                AsyncImage(
                    model = coverUrl,
                    contentDescription = track.title,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }

            // 2. Full-screen YouTube Video Player (ExoPlayer + TextureView)
            val streamUrl = reel.streamUrl
            if (shouldAttachPlayer && !streamUrl.isNullOrBlank()) {
                val exoPlayer = remember(streamUrl) {
                    ExoPlayer.Builder(context).build().apply {
                        repeatMode = Player.REPEAT_MODE_ONE
                        val audioAttrs = AudioAttributes.Builder()
                            .setUsage(C.USAGE_MEDIA)
                            .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
                            .build()
                        setAudioAttributes(audioAttrs, false)
                        setMediaItem(MediaItem.fromUri(streamUrl))
                        prepare()
                    }.also { activeExoPlayer = it }
                }

                LaunchedEffect(exoPlayer, isSettled, isFeedActive, isUserPaused, isMuted) {
                    val shouldPlay = isSettled && isFeedActive && !isUserPaused
                    exoPlayer.volume = if (isSettled && isFeedActive && !isMuted) 1f else 0f
                    exoPlayer.playWhenReady = shouldPlay
                    if (!shouldPlay && exoPlayer.isPlaying) {
                        exoPlayer.pause()
                    }
                }

                // Seek to Best Part & loop within [bestPartStartMs, bestPartEndMs]
                LaunchedEffect(
                    exoPlayer,
                    isSettled,
                    isFeedActive,
                    isUserPaused,
                    reel.bestPartStartMs,
                    reel.bestPartEndMs
                ) {
                    if (!isSettled || !isFeedActive) return@LaunchedEffect
                    while (true) {
                        if (exoPlayer.playbackState == Player.STATE_READY) {
                            isPlayerBuffering = false
                            val start = reel.bestPartStartMs
                            val end = reel.bestPartEndMs
                            if (!hasSoughtToBestPart && start > 0L) {
                                exoPlayer.seekTo(start)
                                hasSoughtToBestPart = true
                            }
                            val pos = exoPlayer.currentPosition
                            if (clipEndMs > clipStartMs + 5_000L) {
                                if (pos >= clipEndMs || pos < clipStartMs - 1_500L) {
                                    exoPlayer.seekTo(clipStartMs)
                                }
                                val rel = (pos - clipStartMs).coerceIn(0L, clipDurationMs)
                                clipElapsedMs = rel
                                clipProgress = (rel.toFloat() / clipDurationMs.toFloat()).coerceIn(0f, 1f)
                            } else {
                                val total = exoPlayer.duration.takeIf { it > 0L } ?: clipDurationMs
                                val rel = pos.coerceIn(0L, total)
                                clipElapsedMs = rel
                                clipProgress = if (total > 0L) (rel.toFloat() / total.toFloat()).coerceIn(0f, 1f) else 0f
                            }
                        }
                        delay(200L)
                    }
                }

                DisposableEffect(exoPlayer, lifecycleOwner) {
                    val listener = object : Player.Listener {
                        override fun onRenderedFirstFrame() {
                            isVideoRendered = true
                            isPlayerBuffering = false
                        }

                        override fun onPlaybackStateChanged(playbackState: Int) {
                            when (playbackState) {
                                Player.STATE_READY -> {
                                    isPlayerBuffering = false
                                    isVideoRendered = true
                                    if (reel.bestPartStartMs > 0L && !hasSoughtToBestPart) {
                                        exoPlayer.seekTo(reel.bestPartStartMs)
                                        hasSoughtToBestPart = true
                                    }
                                }
                                Player.STATE_BUFFERING -> isPlayerBuffering = true
                                else -> Unit
                            }
                        }

                        override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
                            isVideoRendered = false
                            isPlayerBuffering = false
                        }
                    }
                    exoPlayer.addListener(listener)

                    // Pause only on ON_STOP (background/screen off) so overlays like Share sheet keep playing
                    val lifecycleObserver = LifecycleEventObserver { _, event ->
                        when (event) {
                            Lifecycle.Event.ON_STOP -> exoPlayer.pause()
                            Lifecycle.Event.ON_RESUME -> {
                                if (currentIsSettled && currentIsFeedActive && !currentIsUserPaused) {
                                    exoPlayer.playWhenReady = true
                                }
                            }
                            else -> Unit
                        }
                    }
                    lifecycleOwner.lifecycle.addObserver(lifecycleObserver)

                    onDispose {
                        if (activeExoPlayer === exoPlayer) activeExoPlayer = null
                        lifecycleOwner.lifecycle.removeObserver(lifecycleObserver)
                        exoPlayer.removeListener(listener)
                        exoPlayer.release()
                    }
                }

                AndroidView(
                    factory = { ctx ->
                        val pv = (LayoutInflater.from(ctx).inflate(
                            R.layout.animated_cover_player_view,
                            null,
                            false
                        ) as PlayerView).apply {
                            player = exoPlayer
                            clipToOutline = true
                        }
                        FrameLayout(ctx).apply {
                            clipChildren = true
                            clipToPadding = true
                            clipToOutline = true
                            addView(
                                pv,
                                FrameLayout.LayoutParams(
                                    ViewGroup.LayoutParams.MATCH_PARENT,
                                    ViewGroup.LayoutParams.MATCH_PARENT
                                )
                            )
                        }
                    },
                    update = { container ->
                        val pv = container.getChildAt(0) as? PlayerView
                        if (pv != null && pv.player !== exoPlayer) {
                            pv.player = exoPlayer
                        }
                    },
                    onRelease = { container ->
                        (container.getChildAt(0) as? PlayerView)?.player = null
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .clipToBounds()
                        .graphicsLayer { alpha = videoAlpha }
                )
            }

            // 3. Subtle top gradient (works underneath the top progressive blur + pills)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp)
                    .align(Alignment.TopCenter)
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.Black.copy(alpha = 0.45f),
                                Color.Black.copy(alpha = 0.16f),
                                Color.Transparent
                            )
                        )
                    )
            )

            // 4. Bottom legibility scrim extending all the way behind the floating bar & search bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.46f)
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            0.0f to Color.Transparent,
                            0.38f to Color.Black.copy(alpha = 0.36f),
                            0.72f to Color.Black.copy(alpha = 0.66f),
                            1.0f to Color.Black.copy(alpha = 0.78f)
                        )
                    )
            )
        }

        // 5. Buffering / Resolving status spinner in center (subtle)
        if ((reel.isResolving || (isSettled && isPlayerBuffering && !reel.resolveFailed)) && !isVideoRendered) {
            CircularProgressIndicator(
                color = Color.White.copy(alpha = 0.8f),
                strokeWidth = 2.5.dp,
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(34.dp)
            )
        } else if (reel.resolveFailed && reel.streamUrl == null) {
            Surface(
                shape = CircleShape,
                color = Color.Black.copy(alpha = 0.55f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
                modifier = Modifier
                    .align(Alignment.Center)
                    .clip(CircleShape)
                    .clickable(onClick = onRetryResolve)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ThemedIcon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Retry video",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Tap to reload video", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                }
            }
        }

        // 6. Center Play / Pause feedback pulse
        AnimatedVisibility(
            visible = showPausePulse,
            enter = fadeIn(tween(120)),
            exit = fadeOut(tween(220)),
            modifier = Modifier.align(Alignment.Center)
        ) {
            Surface(
                shape = CircleShape,
                color = Color.Black.copy(alpha = 0.56f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f)),
                modifier = Modifier.size(68.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    ThemedIcon(
                        imageVector = if (isUserPaused) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(34.dp)
                    )
                }
            }
        }

        // 7. Double-tap Instagram Heart Burst
        if (showHeartBurst) {
            ThemedIcon(
                imageVector = Icons.Rounded.Favorite,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(96.dp)
                    .graphicsLayer {
                        scaleX = heartScale
                        scaleY = heartScale
                        alpha = heartAlpha
                    }
            )
        }

        // 8. Bottom Overlay in Full Screen Player Style: Song Name, Artist Name, Frosted Buttons, Play/Seek Bar
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 24.dp)
                .padding(bottom = 80.dp)
        ) {
            val displayArtist = remember(track.artist) {
                YouTubeRepository.cleanArtistQueryPart(track.artist).ifBlank { "Unknown Artist" }
            }

            // Song Name (FullPlayerSheet typography)
            Text(
                text = track.title,
                style = TextStyle(
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    shadow = Shadow(
                        color = Color.Black.copy(alpha = 0.65f),
                        offset = Offset(0f, 2f),
                        blurRadius = 8f
                    )
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(2.dp))

            // Artist Name (FullPlayerSheet typography)
            Text(
                text = displayArtist,
                style = TextStyle(
                    fontSize = 16.sp,
                    color = Color.White.copy(alpha = 0.72f),
                    shadow = Shadow(
                        color = Color.Black.copy(alpha = 0.55f),
                        offset = Offset(0f, 1f),
                        blurRadius = 6f
                    )
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Frosted Glassmorphism Action Buttons Row (FullPlayerSheet style: 40dp circles, 0x2EFFFFFF frost)
            // Layout: [Like, Sound] left - [Full] center - [Share, Options] right
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ReelFrostedCircleButton(
                        icon = if (isLoved) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = if (isLoved) "Loved" else "Like",
                        tint = if (isLoved) Color(0xFFFF4D6D) else Color.White,
                        tintColor = Color(if (isLoved) 0x55FF4D6D else 0x2EFFFFFF),
                        hazeState = reelHazeState,
                        onClick = onToggleLove
                    )
                    ReelFrostedCircleButton(
                        icon = if (isMuted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = if (isMuted) "Unmute" else "Mute",
                        tint = Color.White,
                        tintColor = Color(0x2EFFFFFF),
                        hazeState = reelHazeState,
                        onClick = onToggleMute
                    )
                }

                ReelFrostedFullPillButton(
                    hazeState = reelHazeState,
                    onClick = onPlayFullSong
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ReelFrostedCircleButton(
                        icon = Icons.Rounded.Share,
                        contentDescription = "Share",
                        tint = Color.White,
                        tintColor = Color(0x2EFFFFFF),
                        hazeState = reelHazeState,
                        onClick = onShareClick
                    )
                    ReelFrostedCircleButton(
                        icon = Icons.Rounded.MoreVert,
                        contentDescription = "Options",
                        tint = Color.White,
                        tintColor = Color(0x2EFFFFFF),
                        hazeState = reelHazeState,
                        onClick = onMoreClick
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Full Screen Player Play/Seek Bar + Time Labels
            val displayedProgress = (if (sliderPosition >= 0f) sliderPosition else clipProgress).coerceIn(0f, 1f)
            AppleMusicSlider(
                value = displayedProgress,
                onValueChange = { sliderPosition = it },
                onValueChangeFinished = {
                    if (sliderPosition >= 0f) {
                        val targetMs = clipStartMs + (sliderPosition * clipDurationMs).toLong()
                        activeExoPlayer?.seekTo(targetMs)
                        clipElapsedMs = (targetMs - clipStartMs).coerceIn(0L, clipDurationMs)
                        clipProgress = sliderPosition
                        sliderPosition = -1f
                    }
                },
                showThumb = true,
                baseTrackHeight = 8.dp,
                dragTrackHeight = 10.dp,
                modifier = Modifier.fillMaxWidth()
            )

            val shownElapsedMs = if (sliderPosition >= 0f) {
                (sliderPosition * clipDurationMs).toLong()
            } else {
                clipElapsedMs
            }.coerceIn(0L, clipDurationMs)
            val totalSec = (clipDurationMs / 1000L).coerceAtLeast(1L)
            val elapsedSec = shownElapsedMs / 1000L
            val elapsedText = String.format("%d:%02d", elapsedSec / 60L, elapsedSec % 60L)
            val totalText = String.format("%d:%02d", totalSec / 60L, totalSec % 60L)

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
        }
    }
}

@Composable
private fun ReelFrostedCircleButton(
    icon: ImageVector,
    contentDescription: String,
    tint: Color,
    tintColor: Color,
    hazeState: HazeState,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .frostedGlassBlur(
                hazeState = hazeState,
                tintColor = tintColor,
                blurRadius = 18.dp
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        ThemedIcon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun ReelFrostedFullPillButton(
    hazeState: HazeState,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .height(40.dp)
            .clip(RoundedCornerShape(50))
            .frostedGlassBlur(
                hazeState = hazeState,
                tintColor = Color(0x2EFFFFFF),
                blurRadius = 18.dp
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            ThemedIcon(
                imageVector = Icons.Rounded.PlayArrow,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = "Full",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White
            )
        }
    }
}

@Composable
private fun EmptyReelsState(
    icon: ImageVector,
    title: String,
    subtitle: String,
    actionLabel: String?,
    onAction: (() -> Unit)?
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                ThemedIcon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(30.dp)
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = title,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = subtitle,
                fontSize = 13.5.sp,
                color = Color.White.copy(alpha = 0.68f)
            )
            if (actionLabel != null && onAction != null) {
                Spacer(modifier = Modifier.height(18.dp))
                Button(
                    onClick = onAction,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(actionLabel, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
