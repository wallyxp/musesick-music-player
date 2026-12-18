package com.wally.musesick.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import android.content.Context
import android.os.SystemClock
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.roundToLong
import kotlin.math.sin
import kotlinx.coroutines.delay
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.imageLoader
import coil.request.CachePolicy
import coil.request.ImageRequest
import coil.request.SuccessResult
import coil.size.Scale
import com.wally.musesick.model.MetroFontSizes
import com.wally.musesick.model.PlaybackState
import com.wally.musesick.ui.theme.GoogleSansFontFamily

object MetroColors {
    val Black = Color(0xFF000000)
    val AppBar = Color(0xFF000000)
    val SurfaceDark = Color(0xFF111111)
    val MutedText = Color(0xFF6E6E6E)
    val SubtleText = Color(0xFF9E9E9E)

    val Cobalt = Color(0xFF0050EF)
    val Cyan = Color(0xFF1BA1E2)
    val Emerald = Color(0xFF008A00)
    val Crimson = Color(0xFFE51400)
    val Amber = Color(0xFFF0A30A)
    val Magenta = Color(0xFFD80073)
    val Violet = Color(0xFF6A00FF)
    val Teal = Color(0xFF00ABA9)

    val TilePalette = listOf(Cobalt, Emerald, Crimson, Amber, Magenta, Violet, Teal, Cyan)
}

val MetroExpoEase = CubicBezierEasing(0.1f, 0.9f, 0.2f, 1.0f)

data class MetroTileEntranceState(
    val revealEpoch: Int = 0,
    val isReady: Boolean = true
)

val LocalLiveTilesEnabled = compositionLocalOf { true }
val LocalLiveTileDurationSec = compositionLocalOf { 5.0f }
val LocalMetroFontSizes = compositionLocalOf { MetroFontSizes.Default }
val LocalMetroTileEntrance = compositionLocalOf { MetroTileEntranceState() }

@Composable
fun MetroPanoramaHeader(
    title: String,
    modifier: Modifier = Modifier,
    horizontalPadding: Dp = 20.dp,
    parallaxProgress: Float? = null
) {
    val fontSizes = LocalMetroFontSizes.current
    val scrollState = rememberScrollState()
    val currentProgress by rememberUpdatedState(parallaxProgress)
    LaunchedEffect(scrollState) {
        snapshotFlow {
            currentProgress to scrollState.maxValue
        }.collect { (progress, maxV) ->
            if (progress != null && !scrollState.isScrollInProgress) {
                if (maxV > 0) {
                    scrollState.scrollTo((maxV * progress.coerceIn(0f, 1f)).roundToInt())
                } else if (scrollState.value != 0) {
                    scrollState.scrollTo(0)
                }
            }
        }
    }
    Box(
        modifier = modifier
            .horizontalScroll(scrollState, enabled = false)
            .padding(horizontal = horizontalPadding)
    ) {
        Text(
            text = title.lowercase(),
            fontFamily = GoogleSansFontFamily,
            fontWeight = FontWeight.ExtraLight,
            fontSize = fontSizes.panoramaSp.sp,
            letterSpacing = (-1.5).sp,
            color = Color.White,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Visible
        )
    }
}

@Composable
fun MetroPivotTabs(
    tabs: List<String>,
    selectedIndex: Int,
    onSelectTab: (Int) -> Unit,
    modifier: Modifier = Modifier,
    horizontalPadding: Dp = 20.dp,
    fontSizeSp: Int? = null,
    pagerState: PagerState? = null,
    onScrollProgressChanged: ((Float) -> Unit)? = null
) {
    val animationsEnabled = LocalAnimationsEnabled.current
    val fontSizes = LocalMetroFontSizes.current
    val resolvedFontSizeSp = fontSizeSp ?: fontSizes.pivotSp
    val haptics = rememberAppHaptics()

    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val density = LocalDensity.current
        val paddingPx = with(density) { horizontalPadding.toPx() }
        val viewportWidthPx = constraints.maxWidth.toFloat().coerceAtLeast(1f)
        val headerScrollState = rememberScrollState()
        val itemStartsPx = remember(tabs, resolvedFontSizeSp) { FloatArray(tabs.size) }
        val itemWidthsPx = remember(tabs, resolvedFontSizeSp) { FloatArray(tabs.size) }
        var lastItemWidthPx by remember(tabs, resolvedFontSizeSp) { mutableFloatStateOf(0f) }
        var isProgrammaticSync by remember { mutableStateOf(false) }
        val currentSelectedIndex by rememberUpdatedState(selectedIndex)
        val currentOnSelectTab by rememberUpdatedState(onSelectTab)
        val currentOnScrollProgress by rememberUpdatedState(onScrollProgressChanged)

        LaunchedEffect(headerScrollState, tabs, resolvedFontSizeSp) {
            snapshotFlow {
                val maxV = headerScrollState.maxValue.toFloat()
                if (maxV > 0f) (headerScrollState.value.toFloat() / maxV).coerceIn(0f, 1f) else 0f
            }.collect { progress ->
                currentOnScrollProgress?.invoke(progress)
            }
        }

        if (pagerState != null) {
            LaunchedEffect(pagerState, tabs, resolvedFontSizeSp) {
                snapshotFlow {
                    Triple(
                        pagerState.isScrollInProgress,
                        pagerState.currentPage,
                        pagerState.currentPageOffsetFraction
                    )
                }.collect { (inProgress, page, offset) ->
                    if (inProgress && tabs.isNotEmpty()) {
                        isProgrammaticSync = true
                        val exact = (page + offset).coerceIn(0f, (tabs.size - 1).toFloat())
                        val lo = floor(exact).toInt().coerceIn(0, tabs.lastIndex)
                        val hi = ceil(exact).toInt().coerceIn(0, tabs.lastIndex)
                        val frac = exact - lo
                        val startLo = itemStartsPx[lo]
                        val startHi = itemStartsPx[hi]
                        val target = (startLo + (startHi - startLo) * frac).roundToInt()
                        headerScrollState.scrollTo(target.coerceIn(0, headerScrollState.maxValue))
                    } else if (!inProgress) {
                        isProgrammaticSync = false
                    }
                }
            }
        }

        LaunchedEffect(selectedIndex, tabs.size, resolvedFontSizeSp) {
            if (selectedIndex in tabs.indices &&
                !headerScrollState.isScrollInProgress &&
                (pagerState == null || !pagerState.isScrollInProgress)
            ) {
                delay(16)
                val startPx = itemStartsPx[selectedIndex]
                val itemW = itemWidthsPx[selectedIndex]
                val maxReadableEnd = (startPx + itemW - viewportWidthPx + paddingPx * 2f).coerceAtLeast(startPx)
                val isOversized = itemW > (viewportWidthPx - paddingPx * 2f)
                val currentScroll = headerScrollState.value.toFloat()
                if (!isOversized || currentScroll < startPx || currentScroll > maxReadableEnd) {
                    isProgrammaticSync = true
                    val target = startPx.roundToInt().coerceIn(0, headerScrollState.maxValue)
                    if (animationsEnabled) {
                        headerScrollState.animateScrollTo(
                            target,
                            animationSpec = tween(260, easing = MetroExpoEase)
                        )
                    } else {
                        headerScrollState.scrollTo(target)
                    }
                    isProgrammaticSync = false
                }
            }
        }

        LaunchedEffect(headerScrollState, tabs, resolvedFontSizeSp, viewportWidthPx) {
            var wasUserScrolling = false
            snapshotFlow { headerScrollState.isScrollInProgress to headerScrollState.value }
                .collect { (scrolling, scrollPx) ->
                    if (scrolling && !isProgrammaticSync && (pagerState == null || !pagerState.isScrollInProgress)) {
                        wasUserScrolling = true
                    } else if (!scrolling && wasUserScrolling && tabs.isNotEmpty()) {
                        wasUserScrolling = false
                        val anchorPx = scrollPx.toFloat()
                        var targetIdx = 0
                        for (i in tabs.indices) {
                            val start = itemStartsPx[i]
                            val width = itemWidthsPx[i].coerceAtLeast(1f)
                            val nextStart = if (i < tabs.lastIndex) itemStartsPx[i + 1] else Float.MAX_VALUE
                            val threshold = if (width > viewportWidthPx - paddingPx * 2f) {
                                minOf(start + width - (viewportWidthPx * 0.35f), start + width * 0.85f).coerceAtLeast(start)
                            } else {
                                start + (nextStart - start) * 0.45f
                            }
                            if (anchorPx < threshold) {
                                targetIdx = i
                                break
                            }
                            targetIdx = i
                        }
                        if (targetIdx != currentSelectedIndex) {
                            haptics.perform(AppHapticKind.TICK)
                            currentOnSelectTab(targetIdx)
                        }
                        val itemW = itemWidthsPx[targetIdx]
                        val maxReadableEnd = (itemStartsPx[targetIdx] + itemW - viewportWidthPx + paddingPx * 2f)
                            .coerceAtLeast(itemStartsPx[targetIdx])
                        val snapPx = if (itemW <= viewportWidthPx - paddingPx * 2f) {
                            itemStartsPx[targetIdx]
                        } else {
                            anchorPx.coerceIn(itemStartsPx[targetIdx], maxReadableEnd)
                        }.roundToInt().coerceIn(0, headerScrollState.maxValue)
                        isProgrammaticSync = true
                        if (animationsEnabled) {
                            headerScrollState.animateScrollTo(snapPx, animationSpec = tween(220, easing = MetroExpoEase))
                        } else {
                            headerScrollState.scrollTo(snapPx)
                        }
                        isProgrammaticSync = false
                    }
                }
        }

        val trailingSpacerDp = with(density) {
            val stopPaddingPx = if (lastItemWidthPx > 0f) {
                (viewportWidthPx - paddingPx - lastItemWidthPx).coerceAtLeast(paddingPx)
            } else {
                paddingPx
            }
            stopPaddingPx.toDp()
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(headerScrollState)
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Spacer(modifier = Modifier.width(horizontalPadding))
            tabs.forEachIndexed { idx, label ->
                val isSelected = idx == selectedIndex
                val color by animateColorAsState(
                    targetValue = if (isSelected) Color.White else Color(0xFF525252),
                    animationSpec = tween(if (animationsEnabled) 220 else 0, easing = MetroExpoEase),
                    label = "metro_pivot_color"
                )
                val scale by animateFloatAsState(
                    targetValue = if (isSelected) 1f else 0.97f,
                    animationSpec = tween(if (animationsEnabled) 220 else 0, easing = MetroExpoEase),
                    label = "metro_pivot_scale"
                )
                Text(
                    text = label.lowercase(),
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = FontWeight.Light,
                    fontSize = resolvedFontSizeSp.sp,
                    letterSpacing = (-0.8).sp,
                    color = color,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Visible,
                    modifier = Modifier
                        .wrapContentWidth(align = Alignment.Start, unbounded = true)
                        .onGloballyPositioned { coords ->
                            val w = coords.size.width.toFloat()
                            itemStartsPx[idx] = (coords.positionInParent().x - paddingPx).coerceAtLeast(0f)
                            itemWidthsPx[idx] = w
                            if (idx == tabs.lastIndex && lastItemWidthPx != w) {
                                lastItemWidthPx = w
                            }
                        }
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                        }
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { haptics.trigger(AppHapticKind.TICK) { onSelectTab(idx) } }
                        )
                )
                if (idx < tabs.lastIndex) {
                    Spacer(modifier = Modifier.width(28.dp))
                }
            }
            Spacer(modifier = Modifier.width(trailingSpacerDp))
        }
    }
}

@Composable
fun MetroSubScreenHeader(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    trailingContent: (@Composable () -> Unit)? = null
) {
    val fontSizes = LocalMetroFontSizes.current
    val scrollState = rememberScrollState()
    Row(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        GlassBackButton(onClick = onBack)
        Spacer(modifier = Modifier.width(14.dp))
        Box(
            modifier = Modifier
                .weight(1f)
                .horizontalScroll(scrollState)
        ) {
            Text(
                text = title.lowercase(),
                fontFamily = GoogleSansFontFamily,
                fontWeight = FontWeight.Light,
                fontSize = fontSizes.pivotSp.sp,
                letterSpacing = (-0.8).sp,
                color = Color.White,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Visible
            )
        }
        trailingContent?.invoke()
    }
}

@Composable
fun MetroTurnstileItem(
    index: Int,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val animationsEnabled = LocalAnimationsEnabled.current
    var visible by remember { mutableStateOf(!animationsEnabled) }
    LaunchedEffect(Unit) {
        if (animationsEnabled && !visible) {
            delay((index.coerceAtMost(8) * 28L))
            visible = true
        }
    }
    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(durationMillis = if (animationsEnabled) 260 else 0, easing = MetroExpoEase),
        label = "metro_turnstile_alpha"
    )
    val offsetX by animateFloatAsState(
        targetValue = if (visible) 0f else 32f,
        animationSpec = tween(durationMillis = if (animationsEnabled) 280 else 0, easing = MetroExpoEase),
        label = "metro_turnstile_x"
    )
    Box(
        modifier = modifier.graphicsLayer {
            this.alpha = alpha
            translationX = offsetX
        }
    ) {
        content()
    }
}

@Composable
fun MetroEqualizerBars(
    isPlaying: Boolean,
    modifier: Modifier = Modifier,
    barColor: Color = Color.White
) {
    val animationsEnabled = LocalAnimationsEnabled.current
    val transition = rememberInfiniteTransition(label = "metro_eq")
    val bar1 by transition.animateFloat(
        initialValue = 0.25f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(380, easing = MetroExpoEase),
            repeatMode = RepeatMode.Reverse
        ),
        label = "eq1"
    )
    val bar2 by transition.animateFloat(
        initialValue = 0.9f,
        targetValue = 0.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(460, easing = MetroExpoEase),
            repeatMode = RepeatMode.Reverse
        ),
        label = "eq2"
    )
    val bar3 by transition.animateFloat(
        initialValue = 0.4f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(320, easing = MetroExpoEase),
            repeatMode = RepeatMode.Reverse
        ),
        label = "eq3"
    )
    val h1 = if (isPlaying && animationsEnabled) bar1 else 0.45f
    val h2 = if (isPlaying && animationsEnabled) bar2 else 0.75f
    val h3 = if (isPlaying && animationsEnabled) bar3 else 0.35f

    Row(
        modifier = modifier.height(18.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        listOf(h1, h2, h3).forEach { frac ->
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height((18.dp * frac).coerceAtLeast(4.dp))
                    .background(barColor)
            )
        }
    }
}

@Composable
fun MetroCirclingDots(
    modifier: Modifier = Modifier,
    dotColor: Color = Color.White,
    ringSize: Dp = 36.dp,
    dotRadius: Dp = 2.6.dp
) {
    val transition = rememberInfiniteTransition(label = "metro_boot_dots")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "metro_boot_progress"
    )

    androidx.compose.foundation.Canvas(modifier = modifier.size(ringSize)) {
        val radiusPx = (size.minDimension / 2f) - dotRadius.toPx() * 1.5f
        val center = androidx.compose.ui.geometry.Offset(size.width / 2f, size.height / 2f)
        val dotCount = 5
        for (i in 0 until dotCount) {
            val lag = i * 0.085f
            val t = ((progress - lag) + 1f) % 1f
            // Windows 8 exponential ease: fast sweep across bottom/left, slower pause near top
            val eased = if (t < 0.5f) {
                val x = t * 2f
                0.5f * x * x * x
            } else {
                val x = (t - 0.5f) * 2f
                0.5f + 0.5f * (1f - (1f - x) * (1f - x) * (1f - x))
            }
            val angleRad = (eased * 2.0 * Math.PI) - (Math.PI / 2.0)
            val dx = center.x + (radiusPx * cos(angleRad)).toFloat()
            val dy = center.y + (radiusPx * sin(angleRad)).toFloat()
            val alpha = (1f - (i * 0.10f)).coerceIn(0.45f, 1f)
            drawCircle(
                color = dotColor.copy(alpha = alpha),
                radius = dotRadius.toPx(),
                center = androidx.compose.ui.geometry.Offset(dx, dy)
            )
        }
    }
}

@Composable
fun MetroHorizontalDots(
    modifier: Modifier = Modifier,
    dotColor: Color = Color.White,
    dotRadius: Dp = 2.4.dp,
    barHeight: Dp = 10.dp
) {
    val transition = rememberInfiniteTransition(label = "metro_horizontal_dots")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2100, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "metro_horizontal_progress"
    )

    androidx.compose.foundation.Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(barHeight)
    ) {
        val radiusPx = dotRadius.toPx()
        val cy = size.height / 2f
        val dotCount = 5
        val span = size.width + radiusPx * 4f
        val startX = -radiusPx * 2f
        for (i in 0 until dotCount) {
            val lag = i * 0.072f
            val u = ((progress - lag) + 1f) % 1f
            if (u <= 0.72f) {
                val s = (u / 0.72f).coerceIn(0f, 1f)
                // Windows 8 horizontal dot cadence: fast entry, slow center glide, fast exit
                val c = (2f * s - 1f)
                val xNorm = (0.5f + 0.5f * (c * c * c * 0.78f + c * 0.22f)).coerceIn(0f, 1f)
                val edgeAlpha = when {
                    s < 0.08f -> s / 0.08f
                    s > 0.90f -> (1f - s) / 0.10f
                    else -> 1f
                }.coerceIn(0f, 1f)
                val x = startX + xNorm * span
                drawCircle(
                    color = dotColor.copy(alpha = edgeAlpha),
                    radius = radiusPx,
                    center = androidx.compose.ui.geometry.Offset(x, cy)
                )
            }
        }
    }
}

@Composable
fun MetroBootSplashOverlay(
    onHingeStart: () -> Unit,
    onFinished: () -> Unit
) {
    val density = LocalDensity.current.density
    val animationsEnabled = LocalAnimationsEnabled.current
    var bootOpening by remember { mutableStateOf(false) }

    LaunchedEffect(animationsEnabled) {
        if (!animationsEnabled) {
            onHingeStart()
            onFinished()
            return@LaunchedEffect
        }
        delay(560L)
        bootOpening = true
        onHingeStart()
        delay(440L)
        onFinished()
    }

    val hingeAngle by animateFloatAsState(
        targetValue = if (bootOpening) -84f else 0f,
        animationSpec = tween(durationMillis = if (animationsEnabled) 430 else 0, easing = MetroExpoEase),
        label = "metro_boot_hinge_rot"
    )
    val hingeAlpha by animateFloatAsState(
        targetValue = if (bootOpening) 0f else 1f,
        animationSpec = tween(durationMillis = if (animationsEnabled) 380 else 0, easing = MetroExpoEase),
        label = "metro_boot_hinge_alpha"
    )
    val hingeScale by animateFloatAsState(
        targetValue = if (bootOpening) 0.94f else 1f,
        animationSpec = tween(durationMillis = if (animationsEnabled) 430 else 0, easing = MetroExpoEase),
        label = "metro_boot_hinge_scale"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                cameraDistance = 16f * density
                transformOrigin = TransformOrigin(0f, 0.5f)
                rotationY = hingeAngle
                scaleX = hingeScale
                scaleY = hingeScale
                alpha = hingeAlpha
            }
            .background(MetroColors.Black),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "musesick",
                fontFamily = GoogleSansFontFamily,
                fontSize = 36.sp,
                fontWeight = FontWeight.Light,
                letterSpacing = (-1.1).sp,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(22.dp))
            MetroCirclingDots(
                dotColor = Color.White,
                ringSize = 42.dp,
                dotRadius = 3.1.dp
            )
        }
    }
}

data class MetroLiveSlide(
    val imageUrl: String?,
    val headline: String? = null,
    val detail: String? = null
)

enum class MetroTileMode {
    STATIC,
    FLIP,
    PEEK_SLIDE,
    SWIPE_SONGS,
    MOSAIC
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MetroLiveTile(
    title: String,
    tileColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = 156.dp,
    badgeText: String? = null,
    imageUrl: String? = null,
    icon: ImageVector? = null,
    showTitle: Boolean = true,
    tileMode: MetroTileMode = MetroTileMode.STATIC,
    liveImages: List<String> = emptyList(),
    liveSlides: List<MetroLiveSlide> = emptyList(),
    liveBackHeadline: String? = null,
    liveBackDetail: String? = null,
    liveBackFooter: String? = null,
    staggerSeed: Int = 0,
    onLongClick: (() -> Unit)? = null,
    overlayContent: (@Composable BoxScope.() -> Unit)? = null
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val haptics = rememberAppHaptics()
    val animationsEnabled = LocalAnimationsEnabled.current
    val liveTilesEnabled = LocalLiveTilesEnabled.current
    val liveDurationSec = LocalLiveTileDurationSec.current
    val tileFontSp = LocalMetroFontSizes.current.tileSp
    val tileSubSp = (tileFontSp - 4).coerceAtLeast(10)
    val tileBackHeadSp = (tileFontSp + 3).coerceAtLeast(14)
    val density = LocalDensity.current.density

    val resolvedMode = when {
        !animationsEnabled || !liveTilesEnabled -> MetroTileMode.STATIC
        tileMode == MetroTileMode.SWIPE_SONGS && liveSlides.size < 2 -> MetroTileMode.STATIC
        tileMode == MetroTileMode.MOSAIC && liveImages.size < 2 && liveBackHeadline.isNullOrBlank() -> MetroTileMode.STATIC
        tileMode == MetroTileMode.FLIP && liveBackHeadline.isNullOrBlank() && liveImages.size < 2 -> MetroTileMode.STATIC
        tileMode == MetroTileMode.PEEK_SLIDE && liveBackHeadline.isNullOrBlank() && liveImages.size < 2 -> MetroTileMode.STATIC
        else -> tileMode
    }

    var liveTick by remember(title, staggerSeed, resolvedMode, liveDurationSec) { mutableIntStateOf(0) }
    LaunchedEffect(animationsEnabled, liveTilesEnabled, resolvedMode, title, staggerSeed, liveDurationSec) {
        if (!animationsEnabled || !liveTilesEnabled || resolvedMode == MetroTileMode.STATIC) {
            liveTick = 0
            return@LaunchedEffect
        }
        val (initialDelay, intervalMs) = metroLiveTileTimingMs(staggerSeed, title, liveDurationSec)
        delay(initialDelay)
        while (true) {
            liveTick++
            delay(intervalMs)
        }
    }

    val isFlippedBack = resolvedMode == MetroTileMode.FLIP && (liveTick % 2 == 1)
    val entranceState = LocalMetroTileEntrance.current
    val initialEntrance = if (entranceState.revealEpoch > 0 && !entranceState.isReady && animationsEnabled) 0f else 1f
    val entranceProgress = remember(entranceState.revealEpoch) { Animatable(initialEntrance) }
    LaunchedEffect(entranceState.revealEpoch, entranceState.isReady, animationsEnabled) {
        if (!animationsEnabled || entranceState.revealEpoch <= 0) {
            entranceProgress.snapTo(1f)
        } else if (!entranceState.isReady) {
            entranceProgress.snapTo(0f)
        } else {
            val cleanSeed = (staggerSeed.let { if (it < 0) -it else it })
            val waveSlot = if (cleanSeed >= 30) {
                // Suggested album tiles (seed + 30): ripple shortly after mixes & artists
                10 + ((cleanSeed - 30) % 10)
            } else {
                cleanSeed.coerceAtMost(18)
            }
            delay((waveSlot * 32L).coerceAtMost(480L))
            entranceProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 360, easing = MetroExpoEase)
            )
        }
    }
    val flipDegrees by animateFloatAsState(
        targetValue = if (isFlippedBack) 180f else 0f,
        animationSpec = tween(durationMillis = if (animationsEnabled) 560 else 0, easing = MetroExpoEase),
        label = "metro_tile_flip"
    )
    val scale by animateFloatAsState(
        targetValue = if (pressed && animationsEnabled) 0.962f else 1f,
        animationSpec = tween(durationMillis = if (animationsEnabled) 140 else 0, easing = MetroExpoEase),
        label = "metro_tile_scale"
    )
    val tiltX by animateFloatAsState(
        targetValue = if (pressed && animationsEnabled) -3.5f else 0f,
        animationSpec = tween(durationMillis = if (animationsEnabled) 140 else 0, easing = MetroExpoEase),
        label = "metro_tile_tilt"
    )

    val allImages = remember(imageUrl, liveImages) {
        (listOfNotNull(imageUrl?.takeIf { it.isNotBlank() }) + liveImages.filter { it.isNotBlank() }).distinct()
    }
    val hasAnyArtwork = remember(imageUrl, liveImages, liveSlides) {
        !imageUrl.isNullOrBlank() || liveSlides.any { !it.imageUrl.isNullOrBlank() } || liveImages.any { it.isNotBlank() }
    }

    Box(
        modifier = modifier
            .height(height)
            .graphicsLayer {
                val p = entranceProgress.value
                if (p < 0.999f) {
                    cameraDistance = 14f * density
                    transformOrigin = TransformOrigin(0f, 0.5f)
                    alpha = (p * 1.35f).coerceIn(0f, 1f)
                    translationX = (1f - p) * (36f * density)
                    rotationY = (1f - p) * 24f
                    val s = 0.88f + 0.12f * p
                    scaleX = s
                    scaleY = s
                }
            }
            .graphicsLayer {
                cameraDistance = 12f * density
                scaleX = scale
                scaleY = scale
                rotationX = tiltX + flipDegrees
            }
            .clip(RectangleShape)
            .background(if (hasAnyArtwork) Color(0xFF0E0E0E) else tileColor)
            .combinedClickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = { haptics.trigger(AppHapticKind.CLICK, onClick) },
                onLongClick = onLongClick?.let { longAction ->
                    { haptics.trigger(AppHapticKind.LONG_PRESS, longAction) }
                }
            )
    ) {
        val resolvedFooter = liveBackFooter?.lowercase()
            ?: if (showTitle && title.isNotBlank()) title.lowercase() else null
        if (flipDegrees > 90f) {
            // Live Tile Back Face (counter-rotated so text reads upright)
            MetroLiveTileBackCard(
                tileColor = tileColor,
                headline = liveBackHeadline,
                detail = liveBackDetail,
                footer = resolvedFooter,
                headlineSp = tileBackHeadSp,
                detailSp = tileSubSp,
                footerSp = (tileFontSp - 2).coerceAtLeast(11),
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { rotationX = 180f }
            )
        } else if (resolvedMode == MetroTileMode.SWIPE_SONGS && liveSlides.size > 1) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val context = androidx.compose.ui.platform.LocalContext.current
                val imageLoader = context.imageLoader
                val reqW = (constraints.maxWidth * 1.25f).toInt().coerceIn(544, 960)
                val reqH = (constraints.maxHeight * 1.25f).toInt().coerceIn(544, 960)
                var swipedSlideIdx by remember(title, staggerSeed, resolvedMode, liveSlides) { mutableIntStateOf(0) }

                LaunchedEffect(animationsEnabled, liveTilesEnabled, resolvedMode, title, staggerSeed, liveDurationSec, liveSlides, reqW, reqH) {
                    if (!animationsEnabled || !liveTilesEnabled) {
                        swipedSlideIdx = 0
                        return@LaunchedEffect
                    }
                    // Preload the current hero image at better quality first
                    liveSlides.firstOrNull()?.imageUrl?.takeIf { it.isNotBlank() }?.let { firstUrl ->
                        runCatching {
                            imageLoader.execute(buildMetroTileImageRequest(context, firstUrl, reqW, reqH))
                        }
                    }

                    val (initialDelay, intervalMs) = metroLiveTileTimingMs(staggerSeed, title, liveDurationSec)
                    delay(initialDelay)

                    while (true) {
                        val cycleStart = SystemClock.elapsedRealtime()
                        var readyNextIdx: Int? = null
                        for (offset in 1 until liveSlides.size) {
                            val candidateIdx = (swipedSlideIdx + offset) % liveSlides.size
                            val candidateUrl = liveSlides[candidateIdx].imageUrl?.takeIf { it.isNotBlank() } ?: continue
                            val result = runCatching {
                                imageLoader.execute(buildMetroTileImageRequest(context, candidateUrl, reqW, reqH))
                            }.getOrNull()
                            if (result is SuccessResult) {
                                readyNextIdx = candidateIdx
                                break
                            }
                        }
                        val remaining = intervalMs - (SystemClock.elapsedRealtime() - cycleStart)
                        if (remaining > 0L) {
                            delay(remaining)
                        }
                        if (readyNextIdx != null) {
                            swipedSlideIdx = readyNextIdx
                        } else {
                            delay(intervalMs)
                        }
                    }
                }

                AnimatedContent(
                    targetState = swipedSlideIdx.coerceIn(0, liveSlides.lastIndex),
                    transitionSpec = {
                        if (!animationsEnabled) {
                            EnterTransition.None togetherWith ExitTransition.None
                        } else {
                            slideInVertically(
                                initialOffsetY = { it },
                                animationSpec = tween(460, easing = MetroExpoEase)
                            ) togetherWith slideOutVertically(
                                targetOffsetY = { -it },
                                animationSpec = tween(460, easing = MetroExpoEase)
                            )
                        }
                    },
                    label = "metro_tile_swipe_songs",
                    modifier = Modifier.fillMaxSize()
                ) { slideIdx ->
                    val slide = liveSlides[slideIdx]
                    val slideReq = remember(slide.imageUrl, reqW, reqH) {
                        slide.imageUrl?.takeIf { it.isNotBlank() }?.let { url ->
                            buildMetroTileImageRequest(context, url, reqW, reqH)
                        }
                    }
                    Box(modifier = Modifier.fillMaxSize().background(Color(0xFF0E0E0E))) {
                        if (slideReq != null) {
                            AsyncImage(
                                model = slideReq,
                                contentDescription = slide.headline ?: title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            0.0f to Color.Transparent,
                                            0.40f to Color.Black.copy(alpha = 0.25f),
                                            1.0f to Color.Black.copy(alpha = 0.86f)
                                        )
                                    )
                            )
                        }

                        overlayContent?.invoke(this)

                        if (!badgeText.isNullOrBlank()) {
                            Text(
                                text = badgeText,
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.ExtraLight,
                                fontSize = 32.sp,
                                color = Color.White.copy(alpha = 0.96f),
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(top = 8.dp, end = 14.dp)
                            )
                        }

                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(horizontal = 14.dp, vertical = 11.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            if (!slide.headline.isNullOrBlank()) {
                                Text(
                                    text = slide.headline.lowercase(),
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.Normal,
                                    fontSize = tileFontSp.sp,
                                    color = Color.White,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Visible
                                )
                                if (!slide.detail.isNullOrBlank()) {
                                    Text(
                                        text = slide.detail.lowercase(),
                                        fontFamily = GoogleSansFontFamily,
                                        fontWeight = FontWeight.Normal,
                                        fontSize = tileSubSp.sp,
                                        color = Color.White.copy(alpha = 0.80f),
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Visible
                                    )
                                }
                            } else if (showTitle && title.isNotBlank()) {
                                Text(
                                    text = title.lowercase(),
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.Normal,
                                    fontSize = tileFontSp.sp,
                                    color = Color.White,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Visible
                                )
                            }
                        }
                    }
                }
            }
        } else {
            val isPeekShowingCard = resolvedMode == MetroTileMode.PEEK_SLIDE && (liveTick % 2 == 1) && !liveBackHeadline.isNullOrBlank()
            AnimatedContent(
                targetState = isPeekShowingCard,
                transitionSpec = {
                    if (!animationsEnabled) {
                        EnterTransition.None togetherWith ExitTransition.None
                    } else {
                        slideInVertically(
                            initialOffsetY = { it },
                            animationSpec = tween(420, easing = MetroExpoEase)
                        ) togetherWith slideOutVertically(
                            targetOffsetY = { -it },
                            animationSpec = tween(420, easing = MetroExpoEase)
                        )
                    }
                },
                label = "metro_tile_peek",
                modifier = Modifier.fillMaxSize()
            ) { showingPeekInfo ->
                Box(modifier = Modifier.fillMaxSize()) {
                    if (showingPeekInfo) {
                        MetroLiveTileBackCard(
                            tileColor = tileColor,
                            headline = liveBackHeadline,
                            detail = liveBackDetail,
                            footer = resolvedFooter,
                            headlineSp = tileBackHeadSp,
                            detailSp = tileSubSp,
                            footerSp = (tileFontSp - 2).coerceAtLeast(11),
                            modifier = Modifier.fillMaxSize()
                        )
                    } else if (resolvedMode == MetroTileMode.MOSAIC && allImages.size >= 4) {
                        // Windows Phone People-Hub style 2x2 micro-collage (pitch black dividers prevent colored tile bleed)
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black),
                            verticalArrangement = Arrangement.spacedBy(1.5.dp)
                        ) {
                            for (row in 0 until 2) {
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(1.5.dp)
                                ) {
                                    for (col in 0 until 2) {
                                        val cellIdx = row * 2 + col
                                        val imgIndex = if (liveTick > 0 && ((liveTick + staggerSeed) % 4 == cellIdx)) {
                                            (cellIdx + liveTick) % allImages.size
                                        } else {
                                            cellIdx % allImages.size
                                        }
                                        Crossfade(
                                            targetState = allImages[imgIndex],
                                            animationSpec = tween(durationMillis = 480, easing = MetroExpoEase),
                                            label = "mosaic_cell_$cellIdx",
                                            modifier = Modifier
                                                .weight(1f)
                                                .fillMaxSize()
                                        ) { cellUrl ->
                                            AsyncImage(
                                                model = cellUrl,
                                                contentDescription = null,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        0.0f to Color.Transparent,
                                        0.45f to Color.Black.copy(alpha = 0.22f),
                                        1.0f to Color.Black.copy(alpha = 0.84f)
                                    )
                                )
                        )
                    } else if (allImages.isNotEmpty()) {
                        val activeImg = if (resolvedMode != MetroTileMode.STATIC && allImages.size > 1) {
                            allImages[(liveTick / 2) % allImages.size]
                        } else {
                            allImages.first()
                        }
                        Crossfade(
                            targetState = activeImg,
                            animationSpec = tween(durationMillis = if (animationsEnabled) 480 else 0, easing = MetroExpoEase),
                            label = "metro_tile_cover",
                            modifier = Modifier.fillMaxSize()
                        ) { resolvedUrl ->
                            AsyncImage(
                                model = resolvedUrl,
                                contentDescription = title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        0.0f to Color.Transparent,
                                        0.45f to Color.Black.copy(alpha = 0.25f),
                                        1.0f to Color.Black.copy(alpha = 0.80f)
                                    )
                                )
                        )
                    } else if (icon != null) {
                        ThemedIcon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier
                                .size(if (showTitle) 42.dp else 34.dp)
                                .align(Alignment.Center)
                                .offset(y = if (showTitle) (-6).dp else 0.dp)
                        )
                    }

                    overlayContent?.invoke(this)

                    if (!showingPeekInfo) {
                        if (!badgeText.isNullOrBlank()) {
                            Text(
                                text = badgeText,
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.ExtraLight,
                                fontSize = 32.sp,
                                color = Color.White.copy(alpha = 0.96f),
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(top = 8.dp, end = 14.dp)
                            )
                        }

                        if (showTitle && title.isNotBlank()) {
                            Text(
                                text = title.lowercase(),
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.Normal,
                                fontSize = tileFontSp.sp,
                                color = Color.White,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Visible,
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(horizontal = 14.dp, vertical = 12.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MetroLiveTileBackCard(
    tileColor: Color,
    headline: String?,
    detail: String?,
    footer: String?,
    headlineSp: Int,
    detailSp: Int,
    footerSp: Int,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(tileColor)
            .padding(14.dp)
    ) {
        Column(
            modifier = Modifier.align(Alignment.TopStart),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            if (!headline.isNullOrBlank()) {
                Text(
                    text = headline.lowercase(),
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = FontWeight.Light,
                    fontSize = headlineSp.sp,
                    lineHeight = (headlineSp + 4).sp,
                    color = Color.White,
                    maxLines = 2,
                    softWrap = false,
                    overflow = TextOverflow.Visible
                )
            }
            if (!detail.isNullOrBlank()) {
                Text(
                    text = detail.lowercase(),
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = detailSp.sp,
                    lineHeight = (detailSp + 3).sp,
                    color = Color.White.copy(alpha = 0.82f),
                    maxLines = 2,
                    softWrap = false,
                    overflow = TextOverflow.Visible
                )
            }
        }
        if (!footer.isNullOrBlank()) {
            Text(
                text = footer.lowercase(),
                fontFamily = GoogleSansFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = footerSp.sp,
                color = Color.White.copy(alpha = 0.92f),
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Visible,
                modifier = Modifier.align(Alignment.BottomStart)
            )
        }
    }
}

private fun metroLiveTileTimingMs(
    staggerSeed: Int,
    title: String,
    liveDurationSec: Float
): Pair<Long, Long> {
    val absSeed = if (staggerSeed < 0) -staggerSeed else staggerSeed
    val absTitle = title.hashCode().let { if (it < 0) -it else it }
    val seed = absSeed + absTitle
    val baseIntervalMs = (liveDurationSec.coerceIn(1.0f, 15.0f) * 1000f).roundToLong()
    val initialDelay = 900L + (seed % 6) * (baseIntervalMs / 5L).coerceAtLeast(220L)
    val intervalMs = baseIntervalMs + (seed % 4) * 350L
    return initialDelay to intervalMs
}

private fun buildMetroTileImageRequest(
    context: Context,
    url: String,
    widthPx: Int,
    heightPx: Int
): ImageRequest {
    return ImageRequest.Builder(context)
        .data(url)
        .size(widthPx, heightPx)
        .scale(Scale.FILL)
        .memoryCachePolicy(CachePolicy.ENABLED)
        .diskCachePolicy(CachePolicy.ENABLED)
        .crossfade(false)
        .build()
}

@Composable
fun MetroCircleOutlinedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: androidx.compose.ui.unit.Dp = 38.dp,
    borderWidth: androidx.compose.ui.unit.Dp = 1.7.dp,
    isActive: Boolean = false,
    content: @Composable (iconTint: Color) -> Unit
) {
    val accent = MaterialTheme.colorScheme.primary
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val ringColor = if (isActive) accent else Color.White
    val fillColor = when {
        isPressed -> Color.White
        isActive -> accent.copy(alpha = 0.18f)
        else -> Color.Transparent
    }
    val iconTint = if (isPressed) Color.Black else ringColor
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(fillColor)
            .border(borderWidth, if (isPressed) Color.White else ringColor, CircleShape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        content(iconTint)
    }
}

@Composable
fun MetroAppBarButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isActive: Boolean = false
) {
    val accent = MaterialTheme.colorScheme.primary
    val haptics = rememberAppHaptics()
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val ringColor = if (isActive) accent else Color.White
    val fillColor = when {
        isPressed -> Color.White
        isActive -> accent.copy(alpha = 0.18f)
        else -> Color.Transparent
    }
    val iconTint = if (isPressed) Color.Black else ringColor
    Column(
        modifier = modifier
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = { haptics.trigger(AppHapticKind.CLICK, onClick) }
            )
            .padding(horizontal = 10.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(fillColor)
                .border(1.7.dp, if (isPressed) Color.White else ringColor, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            ThemedIcon(
                imageVector = icon,
                contentDescription = label,
                tint = iconTint,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = label.lowercase(),
            fontFamily = GoogleSansFontFamily,
            fontSize = 10.sp,
            color = if (isActive) accent else Color.White.copy(alpha = 0.82f),
            maxLines = 1
        )
    }
}

@Composable
fun MetroAppBar(
    modifier: Modifier = Modifier,
    onOverflowClick: (() -> Unit)? = null,
    overflowMenuContent: (@Composable () -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(MetroColors.AppBar)
            .navigationBarsPadding()
            .padding(start = 12.dp, end = 12.dp, top = 10.dp, bottom = 4.dp)
    ) {
        Row(
            modifier = Modifier.align(Alignment.Center),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            content = actions
        )

        if (onOverflowClick != null) {
            val haptics = rememberAppHaptics()
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(end = 2.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { haptics.trigger(AppHapticKind.TICK, onOverflowClick) }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    ThemedIcon(
                        imageVector = Icons.Default.MoreHoriz,
                        contentDescription = "More",
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }
                overflowMenuContent?.invoke()
            }
        }
    }
}

@Composable
fun MetroMiniPlayerStrip(
    state: PlaybackState,
    onTogglePlayPause: () -> Unit,
    onNext: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val track = state.currentTrack ?: return
    val accent = MaterialTheme.colorScheme.primary
    val haptics = rememberAppHaptics()
    val rowInteraction = remember { MutableInteractionSource() }
    val rowPressed by rowInteraction.collectIsPressedAsState()
    val rowScale by animateFloatAsState(
        targetValue = if (rowPressed) 0.975f else 1f,
        animationSpec = tween(durationMillis = 120, easing = MetroExpoEase),
        label = "mini_row_push"
    )
    Row(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = rowScale
                scaleY = rowScale
            }
            .background(Color(0xFF000000))
            .border(0.5.dp, Color.White.copy(alpha = 0.14f), RectangleShape)
            .clickable(
                interactionSource = rowInteraction,
                indication = null,
                onClick = { haptics.trigger(AppHapticKind.CLICK, onClick) }
            )
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .background(accent.copy(alpha = 0.25f)),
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
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        val miniSizes = LocalMetroFontSizes.current
        Column(
            modifier = Modifier
                .weight(1f)
                .clipToBounds()
                .padding(end = 8.dp)
        ) {
            Text(
                text = track.title.lowercase(),
                fontFamily = GoogleSansFontFamily,
                fontSize = (miniSizes.listTitleSp - 3).coerceIn(13, 30).sp,
                fontWeight = FontWeight.Normal,
                color = Color.White,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = track.artist.lowercase(),
                fontFamily = GoogleSansFontFamily,
                fontSize = (miniSizes.listSubtitleSp - 1).coerceIn(11, 22).sp,
                color = accent,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
        Box(
            modifier = Modifier
                .size(38.dp)
                .clickable { haptics.trigger(AppHapticKind.CLICK, onTogglePlayPause) },
            contentAlignment = Alignment.Center
        ) {
            if (state.isBuffering) {
                MetroCirclingDots(
                    dotColor = Color.White,
                    ringSize = 22.dp,
                    dotRadius = 1.8.dp
                )
            } else {
                ThemedIcon(
                    imageVector = if (state.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = if (state.isPlaying) "Pause" else "Play",
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
        Box(
            modifier = Modifier
                .size(36.dp)
                .clickable { haptics.trigger(AppHapticKind.CLICK, onNext) },
            contentAlignment = Alignment.Center
        ) {
            ThemedIcon(
                imageVector = Icons.Default.SkipNext,
                contentDescription = "Next",
                tint = Color.White.copy(alpha = 0.85f),
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

/**
 * Windows Phone 8 style sharp rectangular slider with a square bar track and tall white handle.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MetroPhoneSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float>,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Slider(
        value = value.coerceIn(valueRange.start, valueRange.endInclusive),
        onValueChange = onValueChange,
        valueRange = valueRange,
        colors = SliderDefaults.colors(
            thumbColor = Color.White,
            activeTrackColor = accentColor,
            inactiveTrackColor = Color(0xFF3A3A3A)
        ),
        thumb = {
            Box(
                modifier = Modifier
                    .width(10.dp)
                    .height(22.dp)
                    .background(Color.White, RectangleShape)
                    .border(1.dp, Color.Black.copy(alpha = 0.45f), RectangleShape)
            )
        },
        track = { sliderState ->
            val span = sliderState.valueRange.endInclusive - sliderState.valueRange.start
            val fraction = if (span > 0f) {
                ((sliderState.value - sliderState.valueRange.start) / span).coerceIn(0f, 1f)
            } else 0f
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .background(Color.White.copy(alpha = 0.24f), RectangleShape)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fraction)
                        .height(4.dp)
                        .background(accentColor, RectangleShape)
                )
            }
        },
        modifier = modifier
    )
}

@Composable
fun MetroToggleSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = MaterialTheme.colorScheme.primary
    val haptics = rememberAppHaptics()
    val animationsEnabled = LocalAnimationsEnabled.current
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 24.dp else 0.dp,
        animationSpec = if (animationsEnabled) spring(dampingRatio = 0.85f, stiffness = 500f) else tween(0),
        label = "metro_switch_offset"
    )
    val trackFill by animateColorAsState(
        targetValue = if (checked) accent else Color.Black,
        animationSpec = tween(if (animationsEnabled) 160 else 0),
        label = "metro_switch_fill"
    )

    Row(
        modifier = modifier.clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = {
                val nextChecked = !checked
                haptics.perform(if (nextChecked) AppHapticKind.TOGGLE_ON else AppHapticKind.TOGGLE_OFF)
                onCheckedChange(nextChecked)
            }
        ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .width(50.dp)
                .height(22.dp)
                .border(1.8.dp, Color.White, RectangleShape)
                .padding(3.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(trackFill)
            )
            Box(
                modifier = Modifier
                    .offset(x = thumbOffset)
                    .width(18.dp)
                    .height(16.dp)
                    .background(Color.White)
            )
        }
    }
}
