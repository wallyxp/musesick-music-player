package com.wally.musesick.ui.components

import android.graphics.Paint
import android.graphics.Path as AndroidPath
import android.graphics.PathMeasure
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.asComposePath
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import androidx.core.content.res.ResourcesCompat
import com.wally.musesick.R
import com.wally.musesick.ui.theme.GoogleSansFontFamily
import kotlinx.coroutines.delay

private data class GlyphContourData(
    val measure: PathMeasure,
    val length: Float
)

private data class CharacterStrokeTrace(
    val fillPath: Path,
    val contours: List<GlyphContourData>
)

@Composable
fun LaunchTypographySplash(
    targetWordmarkBounds: Rect?,
    accentColor: Color,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val density = LocalDensity.current

    val heroFontSize = 46.sp
    val heroLetterSpacing = (-0.8).sp
    val heroTextSizePx = with(density) { heroFontSize.toPx() }
    val strokeWidthPx = with(density) { 1.85.dp.toPx() }
    val glowStrokeWidthPx = with(density) { 4.2.dp.toPx() }
    val penCoreRadiusPx = with(density) { 2.4.dp.toPx() }
    val penHaloRadiusPx = with(density) { 6.0.dp.toPx() }

    val word = "musesick"

    var containerSize by remember { mutableStateOf(IntSize.Zero) }
    var containerOriginInRoot by remember { mutableStateOf(Offset.Zero) }
    var heroTextLayout by remember { mutableStateOf<TextLayoutResult?>(null) }

    val boldTypeface = remember(context) {
        ResourcesCompat.getFont(context, R.font.google_sans_bold)
    }

    val characterTraces = remember(heroTextLayout, heroTextSizePx, boldTypeface) {
        val layout = heroTextLayout ?: return@remember emptyList()
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = heroTextSizePx
            boldTypeface?.let { typeface = it }
        }
        val baselineY = layout.getLineBaseline(0)
        List(word.length) { index ->
            val charX = layout.getHorizontalPosition(index, usePrimaryDirection = true)
            val androidPath = AndroidPath()
            paint.getTextPath(word, index, index + 1, charX, baselineY, androidPath)
            androidPath.fillType = AndroidPath.FillType.EVEN_ODD

            val contours = mutableListOf<GlyphContourData>()
            val pm = PathMeasure(androidPath, false)
            do {
                val len = pm.length
                if (len > 0f) {
                    // Snapshot individual closed contour into its own PathMeasure so segments draw reliably
                    val isolated = AndroidPath()
                    pm.getSegment(0f, len, isolated, true)
                    contours.add(GlyphContourData(measure = PathMeasure(isolated, false), length = len))
                }
            } while (pm.nextContour())

            CharacterStrokeTrace(
                fillPath = androidPath.asComposePath(),
                contours = contours
            )
        }
    }

    val writeProgress = remember { Animatable(0f) }
    val flightProgress = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        // Phase 1: write "musesick" cleanly left-to-right across each Google Sans glyph
        writeProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 920, easing = LinearEasing)
        )
        // Brief settle beat before flying into the top-left header
        delay(130L)
        // Phase 2: glide & scale smoothly into the top-left wordmark bounds while revealing the UI
        flightProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = 520,
                easing = CubicBezierEasing(0.22f, 1.0f, 0.36f, 1.0f)
            )
        )
        onFinished()
    }

    val wProg = writeProgress.value
    val fProg = flightProgress.value
    val backdropAlpha = (1f - (fProg * 1.15f).coerceIn(0f, 1f))

    val targetLocalBounds = remember(targetWordmarkBounds, containerOriginInRoot) {
        targetWordmarkBounds?.let {
            Rect(
                left = it.left - containerOriginInRoot.x,
                top = it.top - containerOriginInRoot.y,
                right = it.right - containerOriginInRoot.x,
                bottom = it.bottom - containerOriginInRoot.y
            )
        }
    }

    val heroSize = heroTextLayout?.size ?: IntSize.Zero
    val hasValidTarget = targetLocalBounds != null && heroSize.width > 0 && containerSize.width > 0

    val targetScale = if (hasValidTarget) {
        (targetLocalBounds!!.width / heroSize.width.toFloat()).coerceIn(0.2f, 1.0f)
    } else {
        0.39f
    }

    val startCenter = Offset(containerSize.width / 2f, containerSize.height / 2f)
    val endCenter = if (hasValidTarget) {
        targetLocalBounds!!.center
    } else {
        Offset(
            x = with(density) { 64.dp.toPx() },
            y = with(density) { 56.dp.toPx() }
        )
    }

    val curCenterX = lerp(startCenter.x, endCenter.x, fProg)
    val curCenterY = lerp(startCenter.y, endCenter.y, fProg)
    val curScale = lerp(1f, targetScale, fProg)
    // If no target wordmark exists (e.g. Local mode), dissolve gracefully at end of flight
    val flyingAlpha = if (targetLocalBounds != null) 1f else (1f - fProg)

    Box(
        modifier = modifier
            .fillMaxSize()
            .onGloballyPositioned { coords ->
                containerSize = coords.size
                containerOriginInRoot = coords.positionInRoot()
            }
            .then(
                if (fProg < 0.85f) {
                    Modifier.clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
                } else {
                    Modifier
                }
            )
    ) {
        // Obsidian launch scrim that dissolves smoothly during the header flight
        if (backdropAlpha > 0.005f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF070505).copy(alpha = backdropAlpha))
            )
        }

        // Centered hero "musesick" container that writes via vector strokes, then flies to top-left
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .graphicsLayer {
                    translationX = curCenterX - startCenter.x
                    translationY = curCenterY - startCenter.y
                    scaleX = curScale
                    scaleY = curScale
                    transformOrigin = TransformOrigin.Center
                    alpha = flyingAlpha
                }
        ) {
            val useSolidComposeText = wProg >= 0.995f
            val composeTextAlpha = when {
                useSolidComposeText -> 1f
                wProg <= 0.82f -> 0f
                else -> ((wProg - 0.82f) / 0.175f).coerceIn(0f, 1f)
            }

            Text(
                text = word,
                style = TextStyle(
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = heroFontSize,
                    letterSpacing = heroLetterSpacing
                ),
                color = Color.White,
                maxLines = 1,
                onTextLayout = { result ->
                    if (heroTextLayout == null) {
                        heroTextLayout = result
                    }
                },
                modifier = Modifier.graphicsLayer { alpha = composeTextAlpha }
            )

            if (!useSolidComposeText && characterTraces.isNotEmpty()) {
                val reuseComposeSeg = remember { Path() }
                val reuseAndroidSeg = remember(reuseComposeSeg) { reuseComposeSeg.asAndroidPath() }
                val penPos = remember { FloatArray(2) }
                val traceAlphaFade = (1f - ((wProg - 0.85f) / 0.145f).coerceIn(0f, 1f))
                val canvasFadeOut = 1f - composeTextAlpha

                Canvas(modifier = Modifier.matchParentSize()) {
                    val stagger = 0.082f
                    val span = 0.36f

                    characterTraces.forEachIndexed { index, trace ->
                        val start = index * stagger
                        val localP = ((wProg - start) / span).coerceIn(0f, 1f)
                        if (localP <= 0f) return@forEachIndexed

                        val fillP = LinearOutSlowInEasing.transform(
                            ((localP - 0.34f) / 0.66f).coerceIn(0f, 1f)
                        ) * canvasFadeOut
                        if (fillP > 0.01f) {
                            drawPath(
                                path = trace.fillPath,
                                color = Color.White.copy(alpha = fillP)
                            )
                        }

                        val traceP = FastOutSlowInEasing.transform(
                            (localP / 0.76f).coerceIn(0f, 1f)
                        )
                        val strokeAlpha = traceAlphaFade * canvasFadeOut
                        if (strokeAlpha > 0.01f) {
                            trace.contours.forEach { contour ->
                                val drawLen = contour.length * traceP
                                if (drawLen > 0.5f) {
                                    reuseAndroidSeg.reset()
                                    contour.measure.getSegment(0f, drawLen, reuseAndroidSeg, true)

                                    drawPath(
                                        path = reuseComposeSeg,
                                        color = accentColor.copy(alpha = 0.35f * strokeAlpha),
                                        style = Stroke(
                                            width = glowStrokeWidthPx,
                                            cap = StrokeCap.Round,
                                            join = StrokeJoin.Round
                                        )
                                    )
                                    drawPath(
                                        path = reuseComposeSeg,
                                        color = Color.White.copy(alpha = strokeAlpha),
                                        style = Stroke(
                                            width = strokeWidthPx,
                                            cap = StrokeCap.Round,
                                            join = StrokeJoin.Round
                                        )
                                    )

                                    if (traceP in 0.03f..0.95f &&
                                        contour.measure.getPosTan(drawLen, penPos, null)
                                    ) {
                                        val head = Offset(penPos[0], penPos[1])
                                        drawCircle(
                                            color = accentColor.copy(alpha = 0.45f * strokeAlpha),
                                            radius = penHaloRadiusPx,
                                            center = head
                                        )
                                        drawCircle(
                                            color = Color.White.copy(alpha = strokeAlpha),
                                            radius = penCoreRadiusPx,
                                            center = head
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
