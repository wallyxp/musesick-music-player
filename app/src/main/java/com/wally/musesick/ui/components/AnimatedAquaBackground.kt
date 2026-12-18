package com.wally.musesick.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.wally.musesick.R
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private data class OceanBubbleSpec(
    val xFrac: Float,
    val yOffsetFrac: Float,
    val radiusDp: Float,
    val speedMult: Float,
    val swayAmplitude: Float,
    val isGold: Boolean,
    val maxAlpha: Float
)

private val OCEAN_BACK_BUBBLES = listOf(
    OceanBubbleSpec(0.10f, 0.14f, 6.0f, 1f, 20f, false, 0.62f),
    OceanBubbleSpec(0.22f, 0.58f, 3.8f, 2f, 14f, false, 0.55f),
    OceanBubbleSpec(0.36f, 0.84f, 5.2f, 1f, 24f, true, 0.48f),
    OceanBubbleSpec(0.49f, 0.36f, 4.4f, 2f, 16f, false, 0.52f),
    OceanBubbleSpec(0.64f, 0.72f, 6.8f, 1f, 22f, false, 0.60f),
    OceanBubbleSpec(0.78f, 0.25f, 3.6f, 2f, 14f, true, 0.54f),
    OceanBubbleSpec(0.89f, 0.61f, 5.5f, 1f, 18f, false, 0.58f),
    OceanBubbleSpec(0.16f, 0.92f, 3.4f, 2f, 12f, false, 0.45f),
    OceanBubbleSpec(0.56f, 0.12f, 4.8f, 1f, 16f, false, 0.50f),
    OceanBubbleSpec(0.83f, 0.88f, 4.0f, 2f, 15f, true, 0.52f)
)

private val OCEAN_FRONT_BUBBLES = listOf(
    OceanBubbleSpec(0.14f, 0.42f, 8.0f, 1f, 26f, false, 0.40f),
    OceanBubbleSpec(0.72f, 0.50f, 6.5f, 2f, 20f, false, 0.42f),
    OceanBubbleSpec(0.32f, 0.70f, 5.0f, 1f, 18f, true, 0.36f),
    OceanBubbleSpec(0.87f, 0.18f, 7.2f, 1f, 22f, false, 0.38f)
)

/**
 * Multi-layered Live2D-style animated underwater Aqua background:
 * deep ocean sunlit ripples (`darugami_forest_bg`), swaying caustic sunbeams,
 * buoyant rising oxygen bubbles, fishing line hooked to the 10,000 bill,
 * and swimming foreground Aqua (`darugami_aqua_fg`).
 */
@Composable
fun AnimatedAquaBackground(
    animationsEnabled: Boolean,
    wallpaperOpacity: Float = 0.42f,
    modifier: Modifier = Modifier
) {
    val clampedOpacity = wallpaperOpacity.coerceIn(0f, 1f)
    if (!animationsEnabled) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(Color.Black)
        ) {
            Image(
                painter = painterResource(id = R.drawable.darugami),
                contentDescription = null,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = 1.03f
                        scaleY = 1.03f
                        alpha = clampedOpacity
                    }
                    .clipToBounds(),
                contentScale = ContentScale.Crop
            )
        }
        return
    }

    val infiniteTransition = rememberInfiniteTransition(label = "aqua_underwater_bg")

    val motionPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 10000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "aqua_swim_phase"
    )

    val bubbleProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 15000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "aqua_bubble_progress"
    )

    val sunbeamPulse by infiniteTransition.animateFloat(
        initialValue = 0.12f,
        targetValue = 0.28f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "aqua_sunbeam_pulse"
    )

    val bgPainter = painterResource(id = R.drawable.darugami_forest_bg)
    val fgPainter = painterResource(id = R.drawable.darugami_aqua_fg)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .clipToBounds()
    ) {
        val fullWidthPx = constraints.maxWidth.toFloat().coerceAtLeast(1f)
        val fullHeightPx = constraints.maxHeight.toFloat().coerceAtLeast(1f)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { alpha = clampedOpacity }
        ) {
        val fgAspect = 1335f / 995f
        val fgFrac = 0.96f
        val fgWidthPx = fullWidthPx * fgFrac
        val fgHeightPx = fgWidthPx / fgAspect
        val verticalLiftPx = -16.dp.value * androidx.compose.ui.platform.LocalDensity.current.density

        // 1. Portrait Ocean Surface & Abyss Layer (gentle underwater current sway)
        Image(
            painter = bgPainter,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val waveScale = 1.07f + 0.022f * sin(motionPhase)
                    scaleX = waveScale
                    scaleY = waveScale
                    translationX = -10f * cos(motionPhase)
                    translationY = -8f * sin(motionPhase * 0.5f)
                }
        )

        // 2. Volumetric Sunbeams & Back Rising Bubbles
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val rayDrift = 18f * sin(motionPhase)

            // Diagonal sunlit caustic shafts pouring down from upper-right ocean surface
            val ray1 = Path().apply {
                moveTo(w * 0.62f + rayDrift, 0f)
                lineTo(w * 0.92f + rayDrift, 0f)
                lineTo(w * 0.54f - rayDrift * 0.5f, h * 0.72f)
                lineTo(w * 0.22f - rayDrift * 0.5f, h * 0.72f)
                close()
            }
            drawPath(
                path = ray1,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF81D4FA).copy(alpha = sunbeamPulse),
                        Color(0xFF4FC3F7).copy(alpha = sunbeamPulse * 0.45f),
                        Color.Transparent
                    ),
                    startY = 0f,
                    endY = h * 0.72f
                )
            )

            val ray2 = Path().apply {
                moveTo(w * 0.24f - rayDrift * 0.6f, 0f)
                lineTo(w * 0.46f - rayDrift * 0.6f, 0f)
                lineTo(w * 0.16f + rayDrift * 0.4f, h * 0.58f)
                lineTo(0f, h * 0.58f)
                close()
            }
            drawPath(
                path = ray2,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF4FC3F7).copy(alpha = sunbeamPulse * 0.75f),
                        Color.Transparent
                    ),
                    startY = 0f,
                    endY = h * 0.58f
                )
            )

            // Oxygen bubbles drifting upward behind Aqua
            val twoPi = (2.0 * PI).toFloat()
            OCEAN_BACK_BUBBLES.forEach { b ->
                val t = (bubbleProgress * b.speedMult + b.yOffsetFrac) % 1f
                val y = h * (1.06f - t * 1.12f)
                val x = w * b.xFrac + sin(t * twoPi + b.xFrac * 12f) * b.swayAmplitude
                val fade = sin(t * PI.toFloat()).coerceIn(0f, 1f)
                val rPx = b.radiusDp * density
                val ringColor = if (b.isGold) Color(0xFFE5A93B) else Color(0xFF80E5FF)
                drawCircle(
                    color = ringColor.copy(alpha = b.maxAlpha * 0.18f * fade),
                    radius = rPx,
                    center = Offset(x, y)
                )
                drawCircle(
                    color = ringColor.copy(alpha = b.maxAlpha * fade),
                    radius = rPx,
                    center = Offset(x, y),
                    style = Stroke(width = 1.4f * density)
                )
                drawCircle(
                    color = Color.White.copy(alpha = b.maxAlpha * 0.9f * fade),
                    radius = rPx * 0.26f,
                    center = Offset(x - rPx * 0.34f, y - rPx * 0.34f)
                )
            }
        }

        // Compute Aqua's current underwater buoyancy offset so the top fishing line stays locked to the bill hook
        val aquaTx = 9f * cos(motionPhase)
        val aquaTy = -14f * sin(motionPhase)
        val aquaRotDeg = 1.25f * sin(motionPhase)
        val aquaScale = 1.015f + 0.015f * cos(motionPhase)

        // 3. Unbroken silver fishing line descending from the top of the screen into the 10,000 bill's hook
        Canvas(modifier = Modifier.fillMaxSize()) {
            val fgTopLeftX = (fullWidthPx - fgWidthPx) * 0.5f + aquaTx
            val fgTopLeftY = (fullHeightPx - fgHeightPx) * 0.5f + verticalLiftPx + aquaTy
            val hookX = fgTopLeftX + fgWidthPx * 0.669f
            val hookY = fgTopLeftY + fgHeightPx * 0.038f
            drawLine(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.25f),
                        Color(0xFFB3E5FC).copy(alpha = 0.58f)
                    ),
                    startY = 0f,
                    endY = hookY.coerceAtLeast(10f)
                ),
                start = Offset(hookX + 18f, 0f),
                end = Offset(hookX, hookY),
                strokeWidth = 1.5.dp.toPx(),
                cap = StrokeCap.Round
            )
        }

        // 4. Underwater Foreground Aqua swimming & reaching for the 10,000 bill (full uncropped proportions!)
        Image(
            painter = fgPainter,
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxWidth(fgFrac)
                .aspectRatio(fgAspect)
                .align(Alignment.Center)
                .offset(y = (-16).dp)
                .graphicsLayer {
                    scaleX = aquaScale
                    scaleY = aquaScale
                    translationX = aquaTx
                    translationY = aquaTy
                    rotationZ = aquaRotDeg
                }
        )

        // 5. Foreground Floating Bubbles + OLED Readability Scrim
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val twoPi = (2.0 * PI).toFloat()
            OCEAN_FRONT_BUBBLES.forEach { b ->
                val t = (bubbleProgress * b.speedMult + b.yOffsetFrac) % 1f
                val y = h * (1.06f - t * 1.12f)
                val x = w * b.xFrac + cos(t * twoPi + b.xFrac * 9f) * b.swayAmplitude
                val fade = sin(t * PI.toFloat()).coerceIn(0f, 1f)
                val rPx = b.radiusDp * density
                val ringColor = if (b.isGold) Color(0xFFE5A93B) else Color(0xFFB3E5FC)
                drawCircle(
                    color = ringColor.copy(alpha = b.maxAlpha * 0.14f * fade),
                    radius = rPx,
                    center = Offset(x, y)
                )
                drawCircle(
                    color = ringColor.copy(alpha = b.maxAlpha * fade),
                    radius = rPx,
                    center = Offset(x, y),
                    style = Stroke(width = 1.3f * density)
                )
                drawCircle(
                    color = Color.White.copy(alpha = b.maxAlpha * 0.85f * fade),
                    radius = rPx * 0.25f,
                    center = Offset(x - rPx * 0.34f, y - rPx * 0.34f)
                )
            }
        }

        // Light contrast vignette at edges so foreground typography stays crisp even at high opacity
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.00f to Color.Black.copy(alpha = 0.24f),
                        0.30f to Color.Transparent,
                        0.72f to Color.Transparent,
                        1.00f to Color.Black.copy(alpha = 0.28f)
                    )
                )
        )
        }
    }
}
