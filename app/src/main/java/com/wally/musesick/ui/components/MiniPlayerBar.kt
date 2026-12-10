package com.wally.musesick.ui.components

import android.os.SystemClock
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import com.wally.musesick.R
import com.wally.musesick.model.AppTheme
import com.wally.musesick.model.AudioFormat
import com.wally.musesick.ui.theme.LocalAppTheme
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.wally.musesick.model.PlaybackState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Unified interactive bottom bar providing:
 * 1. Bottom-center rectangular circular Search Bar when no track is active (~1/3+ width, centered).
 * 2. When a track starts playing, moves the search bar to the left with a sliding and bouncing animation,
 *    transforms itself into the circular search button, while the Now Playing bar and the external Source Icon
 *    slide in to form a centered 3-element control bar: [Search] [NowPlaying] [Source].
 * 3. Upon closing the miniplayer (triple tap), only the centered search bar remains.
 * 4. Height has been increased on top and bottom for both the miniplayer and search bar (64dp).
 */
@Composable
fun BottomNavigationControlBar(
    hasActiveTrack: Boolean,
    onSearchClick: () -> Unit,
    miniPlayerState: PlaybackState,
    onTogglePlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit = {},
    onOpenFullPlayer: () -> Unit,
    onTripleTapNowPlaying: () -> Unit = {},
    onDoubleTapNowPlaying: () -> Unit = onTripleTapNowPlaying,
    isGlassmorphism: Boolean = false,
    topPadding: Dp = 2.dp,
    bottomPadding: Dp = 14.dp,
    modifier: Modifier = Modifier
) {
    val triggerSearchExpansion: () -> Unit = {
        onSearchClick()
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 12.dp, end = 12.dp, top = topPadding, bottom = bottomPadding)
    ) {
        val availableWidth = maxWidth
        val barHeight = 58.dp
        val iconButtonSize = barHeight
        val gap = 10.dp

        val miniPlayerWidth = (availableWidth - iconButtonSize - gap).coerceAtLeast(180.dp)
        val searchRestingWidth = 180.dp.coerceAtMost(availableWidth)

        val searchTargetOffsetX = if (hasActiveTrack) 0.dp else ((availableWidth - searchRestingWidth) / 2).coerceAtLeast(0.dp)

        // Animated bouncing offset from center to left (and left to center)
        val searchOffsetX by animateDpAsState(
            targetValue = searchTargetOffsetX,
            animationSpec = spring(
                dampingRatio = 0.72f,
                stiffness = 420f
            ),
            label = "search_offset_x"
        )

        val searchWidth by animateDpAsState(
            targetValue = if (hasActiveTrack) iconButtonSize else searchRestingWidth,
            animationSpec = spring(
                dampingRatio = 0.72f,
                stiffness = 420f
            ),
            label = "search_bar_width"
        )

        // 1. SEARCH PILL OR CIRCLE (slides left and shrinks to circular button when track active)
        SearchPillOrIcon(
            hasActiveTrack = hasActiveTrack,
            width = searchWidth,
            height = barHeight,
            isGlassmorphism = isGlassmorphism,
            onClick = triggerSearchExpansion,
            modifier = Modifier.graphicsLayer { translationX = searchOffsetX.toPx() }
        )

        // 2. VIDEO-STYLE FLOATING MINI PLAYER PILL (Album Art + Title/Artist + Play & Next)
        val nowPlayingStartOffset = searchOffsetX + iconButtonSize + gap

        AnimatedVisibility(
            visible = hasActiveTrack,
            enter = slideInHorizontally(
                initialOffsetX = { fullWidth -> fullWidth },
                animationSpec = spring(dampingRatio = 0.74f, stiffness = 420f)
            ) + fadeIn(tween(140)),
            exit = slideOutHorizontally(
                targetOffsetX = { fullWidth -> fullWidth },
                animationSpec = spring(dampingRatio = 0.80f, stiffness = 440f)
            ) + fadeOut(tween(120)),
            modifier = Modifier
                .graphicsLayer { translationX = nowPlayingStartOffset.toPx() }
                .width(miniPlayerWidth)
        ) {
            NowPlayingPillBar(
                state = miniPlayerState,
                onTogglePlayPause = onTogglePlayPause,
                onNext = onNext,
                onPrevious = onPrevious,
                onClick = onOpenFullPlayer,
                onTripleTap = onTripleTapNowPlaying,
                isGlassmorphism = isGlassmorphism,
                modifier = Modifier
                    .width(miniPlayerWidth)
                    .height(barHeight)
            )
        }
    }
}

/**
 * Search Bar in either resting centered pill state or transformed circular button state.
 */
@Composable
fun SearchPillOrIcon(
    hasActiveTrack: Boolean,
    width: Dp,
    height: Dp = 64.dp,
    isGlassmorphism: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val appTheme = LocalAppTheme.current
    val isAqua = appTheme == AppTheme.AQUA
    val isKenji = appTheme == AppTheme.KENJI

    val surfaceColor = if (isGlassmorphism) {
        themedGlassFallbackColor(appTheme)
    } else {
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.88f)
    }

    val borderStroke = if (isGlassmorphism) {
        themedGlassBorder(appTheme)
    } else {
        BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
    }

    val shape = if (hasActiveTrack && width <= (height + 2.dp)) CircleShape else RoundedCornerShape(32.dp)
    val hazeState = LocalAppHazeState.current

    Surface(
        modifier = modifier
            .width(width)
            .height(height)
            .clip(shape)
            .frostedGlassBlur(
                hazeState = if (isGlassmorphism) hazeState else null,
                tintColor = if (isAqua) Color(0x70071E33) else Color(0x7018181C),
                blurRadius = 22.dp
            )
            .clickable(onClick = onClick),
        shape = shape,
        color = if (isGlassmorphism && hazeState != null) Color.Transparent else surfaceColor,
        border = borderStroke,
        tonalElevation = if (isGlassmorphism) 0.dp else 3.dp,
        shadowElevation = if (isGlassmorphism) 8.dp else 4.dp
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            AnimatedContent(
                targetState = hasActiveTrack,
                transitionSpec = {
                    fadeIn(tween(180)) togetherWith fadeOut(tween(140))
                },
                label = "search_pill_content"
            ) { isIconOnly ->
                if (isIconOnly) {
                    // Circular icon state
                    ThemedIcon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search",
                        tint = if (isAqua || isKenji) Color.White else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                } else {
                    if (isAqua) {
                        // Aqua theme: Search writing centered in the middle of the pill with Crying Aqua peeking
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Search",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1,
                                modifier = Modifier.align(Alignment.Center)
                            )

                            Image(
                                painter = painterResource(id = R.drawable.aqua_search_crying),
                                contentDescription = null,
                                modifier = Modifier
                                    .height(48.dp)
                                    .align(Alignment.BottomStart)
                                    .padding(start = 14.dp),
                                contentScale = ContentScale.FillHeight
                            )
                        }
                    } else if (isKenji) {
                        // Kenji theme: Search centered in the pill with Kenji peeking up from the bottom edge like Aqua
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Search",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1,
                                modifier = Modifier.align(Alignment.Center)
                            )

                            Image(
                                painter = painterResource(id = R.drawable.kenji_search_peeking),
                                contentDescription = null,
                                modifier = Modifier
                                    .height(50.dp)
                                    .align(Alignment.BottomStart)
                                    .padding(start = 14.dp),
                                contentScale = ContentScale.FillHeight
                            )
                        }
                    } else {
                        // Standalone pill state: search text in middle of the bar, search icon beside it to the left
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = "Search",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "Search",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                // Invisible counterweight spacer so "Search" text is centered in the bar
                                Spacer(modifier = Modifier.size(22.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Standalone circular indicator button on the right side outside the miniplayer,
 * indicating track source (Local phone storage vs Cloud stream).
 */
@Composable
fun SourceIconButton(
    isLocal: Boolean,
    size: Dp = 64.dp,
    isGlassmorphism: Boolean,
    onClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val appTheme = LocalAppTheme.current
    val isAqua = appTheme == AppTheme.AQUA
    val isKenji = appTheme == AppTheme.KENJI
    val hazeState = LocalAppHazeState.current

    val surfaceColor = if (isGlassmorphism) {
        themedGlassFallbackColor(appTheme)
    } else {
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.88f)
    }

    val borderStroke = if (isGlassmorphism) {
        themedGlassBorder(appTheme)
    } else {
        BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
    }

    Surface(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .frostedGlassBlur(
                hazeState = if (isGlassmorphism) hazeState else null,
                tintColor = Color(0x7018181C),
                blurRadius = 22.dp
            )
            .clickable(onClick = onClick),
        shape = CircleShape,
        color = if (isGlassmorphism && hazeState != null) Color.Transparent else surfaceColor,
        border = borderStroke,
        tonalElevation = if (isGlassmorphism) 0.dp else 3.dp,
        shadowElevation = if (isGlassmorphism) 8.dp else 4.dp
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            ThemedIcon(
                imageVector = if (isLocal) Icons.Default.PhoneAndroid else Icons.Default.Cloud,
                contentDescription = if (isLocal) "Local audio" else "Cloud stream",
                tint = if (isAqua || appTheme == AppTheme.KENJI) Color.White else MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

/**
 * Now Playing Bar styled as a sleek rectangular pill matching the search bar size:
 * - Album art covers the entirety of the miniplayer background
 * - Initial state: Song title in marquee text with artist name below it
 * - Single tap / slide up: Opens the fullscreen player as usual
 * - Double tap: Toggles/brings out the naked song controls (Previous, Play/Pause, Next) without quitting/stopping
 * - Triple tap: Closes the player / stops the song
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun NowPlayingPillBar(
    state: PlaybackState,
    onTogglePlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit = {},
    onClick: () -> Unit,
    onTripleTap: () -> Unit = {},
    onSwipeUp: () -> Unit = onClick,
    isGlassmorphism: Boolean = false,
    modifier: Modifier = Modifier
) {
    val track = state.currentTrack ?: return
    var verticalDragAccumulator by remember { mutableFloatStateOf(0f) }

    val appTheme = LocalAppTheme.current
    val borderStroke = if (isGlassmorphism) {
        themedGlassBorder(appTheme)
    } else {
        BorderStroke(1.dp, Color.White.copy(alpha = 0.16f))
    }
    val hazeState = LocalAppHazeState.current

    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(30.dp))
            .frostedGlassBlur(
                hazeState = hazeState,
                tintColor = Color(0x7818181C),
                blurRadius = 24.dp
            )
            .draggable(
                orientation = Orientation.Vertical,
                state = rememberDraggableState { delta ->
                    verticalDragAccumulator += delta
                    if (verticalDragAccumulator < -25f) {
                        onSwipeUp()
                        verticalDragAccumulator = 0f
                    }
                },
                onDragStopped = { velocity ->
                    if (velocity < -100f || verticalDragAccumulator < -15f) {
                        onSwipeUp()
                    }
                    verticalDragAccumulator = 0f
                }
            )
            .combinedClickable(
                onClick = onClick,
                onLongClick = onTripleTap
            ),
        shape = RoundedCornerShape(30.dp),
        color = if (hazeState != null) Color.Transparent else themedGlassFallbackColor(appTheme),
        border = borderStroke,
        tonalElevation = 0.dp,
        shadowElevation = 10.dp
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Subtle top-down frosted sheen
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.08f),
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.12f)
                            )
                        )
                    )
            )

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 10.dp, end = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 1. Small rounded-square album art (left)
                val artworkUrl = track.lowResThumbnailUrl ?: track.thumbnailUrl ?: track.highResThumbnailUrl
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF2C2C2E)),
                    contentAlignment = Alignment.Center
                ) {
                    if (!artworkUrl.isNullOrEmpty()) {
                        val context = LocalContext.current
                        val imageRequest = remember(artworkUrl) {
                            ImageRequest.Builder(context)
                                .data(artworkUrl)
                                .size(120, 120)
                                .crossfade(false)
                                .build()
                        }
                        AsyncImage(
                            model = imageRequest,
                            contentDescription = track.title,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        ThemedIcon(
                            imageVector = if (track.isLocal) Icons.Default.PhoneAndroid else Icons.Default.Cloud,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.6f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(10.dp))

                // 2. Source icon + Track title and Artist (center)
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        ThemedIcon(
                            imageVector = if (track.isLocal) Icons.Default.PhoneAndroid else Icons.Default.Cloud,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.68f),
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = track.title,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                            maxLines = 1,
                            modifier = Modifier.basicMarquee(iterations = Int.MAX_VALUE)
                        )
                    }
                    Spacer(modifier = Modifier.height(1.dp))
                    Text(
                        text = track.artist,
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.64f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // 3. Play/Pause + FastForward/Next (right, clean Apple Music style)
                IconButton(
                    onClick = onTogglePlayPause,
                    modifier = Modifier.size(38.dp)
                ) {
                    if (state.isBuffering) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    } else {
                        ThemedIcon(
                            imageVector = if (state.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = if (state.isPlaying) "Pause" else "Play",
                            tint = Color.White,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }

                IconButton(
                    onClick = onNext,
                    modifier = Modifier.size(38.dp)
                ) {
                    ThemedIcon(
                        imageVector = Icons.Rounded.FastForward,
                        contentDescription = "Next",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            // Subtle progress indicator along the bottom edge
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .align(Alignment.BottomCenter)
                    .background(Color.White.copy(alpha = 0.12f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(state.progressFraction.coerceIn(0f, 1f))
                        .height(2.dp)
                        .background(Color.White.copy(alpha = 0.85f))
                )
            }
        }
    }
}

/**
 * Retained for backwards compatibility with any existing callers.
 */
@Composable
fun MiniPlayerBar(
    state: PlaybackState,
    onTogglePlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit = {},
    onClick: () -> Unit,
    onSwipeUp: () -> Unit = onClick,
    modifier: Modifier = Modifier
) {
    NowPlayingPillBar(
        state = state,
        onTogglePlayPause = onTogglePlayPause,
        onNext = onNext,
        onPrevious = onPrevious,
        onClick = onClick,
        onTripleTap = {},
        onSwipeUp = onSwipeUp,
        isGlassmorphism = false,
        modifier = modifier
    )
}

enum class ForYouSection(val label: String) {
    SUGGESTED_FOR_YOU("Suggested For You"),
    NEW_SONGS("New Songs"),
    PLAYLISTS("Playlists")
}

@Composable
fun ForYouFloatingSectionBar(
    selectedSection: ForYouSection,
    onSectionSelected: (ForYouSection) -> Unit,
    availableSections: List<ForYouSection> = ForYouSection.entries,
    swipeProgressProvider: () -> Float? = { null },
    isGlassmorphism: Boolean = true,
    modifier: Modifier = Modifier
) {
    val sections = availableSections.ifEmpty { listOf(ForYouSection.SUGGESTED_FOR_YOU) }
    val appTheme = LocalAppTheme.current
    val hazeState = LocalAppHazeState.current
    val accent = MaterialTheme.colorScheme.primary
    val animationsEnabled = LocalAnimationsEnabled.current
    val barWidth by animateDpAsState(
        targetValue = (sections.size * 72).dp,
        animationSpec = if (animationsEnabled) {
            spring(dampingRatio = 0.86f, stiffness = 420f)
        } else {
            androidx.compose.animation.core.snap()
        },
        label = "floating_section_bar_width"
    )

    val borderStroke = if (isGlassmorphism) {
        themedGlassBorder(appTheme)
    } else {
        BorderStroke(1.dp, Color.White.copy(alpha = 0.16f))
    }

    Surface(
        modifier = modifier
            .width(barWidth)
            .height(48.dp)
            .clip(RoundedCornerShape(30.dp))
            .frostedGlassBlur(
                hazeState = hazeState,
                tintColor = Color(0x7818181C),
                blurRadius = 24.dp
            ),
        shape = RoundedCornerShape(30.dp),
        color = if (hazeState != null) Color.Transparent else themedGlassFallbackColor(appTheme),
        border = borderStroke,
        tonalElevation = 0.dp,
        shadowElevation = 10.dp
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Matching top-down frosted sheen (kept clean for Aqua & Kenji themed glass)
            if (appTheme != AppTheme.AQUA && appTheme != AppTheme.KENJI) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.08f),
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.12f)
                                )
                            )
                        )
                )
            }

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(4.dp)
            ) {
                val animationsEnabled = LocalAnimationsEnabled.current
                val selectedIdx = sections.indexOf(selectedSection).coerceAtLeast(0)
                val slotWidth = maxWidth / sections.size
                val slotWidthPx = with(androidx.compose.ui.platform.LocalDensity.current) { slotWidth.toPx() }
                val targetOffsetPx = slotWidthPx * selectedIdx

                val animatedOffsetPx by animateFloatAsState(
                    targetValue = targetOffsetPx,
                    animationSpec = if (animationsEnabled) {
                        spring(dampingRatio = 0.86f, stiffness = 480f)
                    } else {
                        androidx.compose.animation.core.snap()
                    },
                    label = "section_indicator_offset_px"
                )

                // Sliding frosted accent pill driven purely in render phase (zero per-frame recomposition)
                Box(
                    modifier = Modifier
                        .graphicsLayer {
                            val live = swipeProgressProvider()
                            translationX = if (live != null) {
                                live.coerceIn(0f, (sections.size - 1).toFloat()) * slotWidthPx
                            } else {
                                animatedOffsetPx
                            }
                        }
                        .width(slotWidth)
                        .height(40.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    accent.copy(alpha = 0.28f),
                                    Color.White.copy(alpha = 0.14f)
                                )
                            )
                        )
                )

                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    sections.forEach { section ->
                        val isSelected = section == selectedSection
                        val iconTint by animateColorAsState(
                            targetValue = if (isSelected) Color.White else Color.White.copy(alpha = 0.58f),
                            animationSpec = tween(if (animationsEnabled) 160 else 0),
                            label = "section_icon_color"
                        )
                        val iconScale by animateFloatAsState(
                            targetValue = if (isSelected) 1.08f else 0.96f,
                            animationSpec = if (animationsEnabled) {
                                spring(dampingRatio = 0.78f, stiffness = 480f)
                            } else {
                                androidx.compose.animation.core.snap()
                            },
                            label = "section_icon_scale"
                        )
                        val interactionSource = remember { MutableInteractionSource() }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp)
                                .clip(RoundedCornerShape(24.dp))
                                .clickable(
                                    interactionSource = interactionSource,
                                    indication = null,
                                    onClick = { onSectionSelected(section) }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            val iconModifier = Modifier
                                .size(22.dp)
                                .graphicsLayer {
                                    scaleX = iconScale
                                    scaleY = iconScale
                                }
                            when (section) {
                                ForYouSection.SUGGESTED_FOR_YOU -> ThemedIcon(
                                    imageVector = Icons.Rounded.Home,
                                    contentDescription = section.label,
                                    tint = iconTint,
                                    modifier = iconModifier
                                )
                                ForYouSection.NEW_SONGS -> Icon(
                                    painter = painterResource(
                                        id = when (LocalAppTheme.current) {
                                            AppTheme.KENJI -> R.drawable.ic_kenji_reels
                                            AppTheme.AQUA -> R.drawable.ic_aqua_reels
                                            else -> R.drawable.ic_reels_tune
                                        }
                                    ),
                                    contentDescription = section.label,
                                    tint = iconTint,
                                    modifier = iconModifier
                                )
                                ForYouSection.PLAYLISTS -> ThemedIcon(
                                    imageVector = Icons.AutoMirrored.Rounded.QueueMusic,
                                    contentDescription = section.label,
                                    tint = iconTint,
                                    modifier = iconModifier
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
