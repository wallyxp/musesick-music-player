package com.wally.musesick.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

fun isWin81PatternVariant(variantId: String?): Boolean {
    return when (variantId?.lowercase()) {
        "win81_purple",
        "win81_orbs",
        "win81_floral",
        "win81_facets",
        "win81_stripes",
        "win81_teal" -> true
        else -> false
    }
}

/**
 * Crisp procedural Windows 8.1 Start screen backgrounds and vector patterns.
 */
@Composable
fun MetroWin81StartBackground(
    variantId: String,
    animationsEnabled: Boolean,
    modifier: Modifier = Modifier,
    darkScrimAlpha: Float = 0.24f
) {
    val infiniteTransition = rememberInfiniteTransition(label = "win81_bg_drift")
    val drift by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 22000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "win81_drift_phase"
    )
    val phase = if (animationsEnabled) drift else 0f
    val normalized = variantId.lowercase()

    Box(modifier = modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            when (normalized) {
                "win81_purple" -> drawWin81PurpleRibbons(phase)
                "win81_orbs" -> drawWin81PurpleOrbs(phase)
                "win81_floral" -> drawWin81PlumSwirls(phase)
                "win81_facets" -> drawWin81VioletFacets(phase)
                "win81_stripes" -> drawWin81IndigoStripes(phase)
                "win81_teal" -> drawWin81TealPattern(phase)
                else -> drawWin81PurpleRibbons(phase)
            }
        }
        if (darkScrimAlpha > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.0f to Color.Black.copy(alpha = darkScrimAlpha + 0.14f),
                            0.45f to Color.Black.copy(alpha = darkScrimAlpha),
                            1.0f to Color.Black.copy(alpha = darkScrimAlpha + 0.22f)
                        )
                    )
            )
        }
    }
}

private fun DrawScope.drawWin81PurpleRibbons(phase: Float) {
    val w = size.width
    val h = size.height
    val dx = sin(phase) * w * 0.018f
    val dy = cos(phase) * h * 0.015f

    drawRect(
        brush = Brush.linearGradient(
            colors = listOf(
                Color(0xFF1E0536),
                Color(0xFF421072),
                Color(0xFF5D1796),
                Color(0xFF280646)
            ),
            start = Offset(0f, 0f),
            end = Offset(w, h)
        )
    )

    // Signature Windows 8.1 sweeping curved ribbons (bottom-left to top-right)
    val ribbonConfigs = listOf(
        Triple(0.18f, Color(0xFF8B2FC9).copy(alpha = 0.42f), 0.22f),
        Triple(0.36f, Color(0xFFB54CFF).copy(alpha = 0.24f), 0.16f),
        Triple(0.56f, Color(0xFF7B1FA2).copy(alpha = 0.36f), 0.24f),
        Triple(0.76f, Color(0xFFD56BFF).copy(alpha = 0.16f), 0.13f)
    )

    ribbonConfigs.forEachIndexed { idx, (startYFrac, color, bandFrac) ->
        val shift = (if (idx % 2 == 0) 1f else -1f) * dx
        val bandH = h * bandFrac
        val path = Path().apply {
            moveTo(-w * 0.15f, h * startYFrac + dy)
            cubicTo(
                w * 0.25f + shift, h * (startYFrac - 0.14f) - dy,
                w * 0.62f - shift, h * (startYFrac + 0.16f) + dy,
                w * 1.15f, h * (startYFrac - 0.26f) - dy
            )
            lineTo(w * 1.15f, h * (startYFrac - 0.26f) + bandH - dy)
            cubicTo(
                w * 0.62f - shift, h * (startYFrac + 0.16f) + bandH * 1.15f + dy,
                w * 0.25f + shift, h * (startYFrac - 0.14f) + bandH * 0.88f - dy,
                -w * 0.15f, h * startYFrac + bandH + dy
            )
            close()
        }
        drawPath(
            path = path,
            brush = Brush.horizontalGradient(
                colors = listOf(
                    color.copy(alpha = color.alpha * 0.35f),
                    color,
                    color.copy(alpha = color.alpha * 0.25f)
                )
            )
        )
    }

    // Crisp luminous ribbon highlights
    for (i in 0..2) {
        val yFrac = 0.24f + i * 0.25f
        val linePath = Path().apply {
            moveTo(-w * 0.1f, h * yFrac + dy * 0.6f)
            cubicTo(
                w * 0.30f + dx, h * (yFrac - 0.13f),
                w * 0.68f - dx, h * (yFrac + 0.14f),
                w * 1.1f, h * (yFrac - 0.24f)
            )
        }
        drawPath(
            path = linePath,
            color = Color(0xFFE9B3FF).copy(alpha = 0.18f - i * 0.03f),
            style = Stroke(width = (3f - i * 0.6f).coerceAtLeast(1.2f))
        )
    }
}

private fun DrawScope.drawWin81PurpleOrbs(phase: Float) {
    val w = size.width
    val h = size.height
    val dx = sin(phase) * w * 0.02f
    val dy = cos(phase) * h * 0.015f

    drawRect(
        brush = Brush.linearGradient(
            colors = listOf(
                Color(0xFF180A38),
                Color(0xFF33156E),
                Color(0xFF4F219E),
                Color(0xFF200B4A)
            ),
            start = Offset(0f, 0f),
            end = Offset(w, h)
        )
    )

    // Overlapping translucent Start circles & crisp rings
    val orbs = listOf(
        Triple(Offset(w * 0.86f + dx, h * 0.16f + dy), w * 0.42f, Color(0xFF9D6BFF).copy(alpha = 0.18f)),
        Triple(Offset(w * 0.72f - dx, h * 0.28f - dy), w * 0.26f, Color(0xFFC084FC).copy(alpha = 0.14f)),
        Triple(Offset(w * 0.14f + dx, h * 0.44f - dy), w * 0.34f, Color(0xFF7C3AED).copy(alpha = 0.20f)),
        Triple(Offset(w * 0.28f - dx, h * 0.62f + dy), w * 0.19f, Color(0xFFD8B4FE).copy(alpha = 0.12f)),
        Triple(Offset(w * 0.82f + dx, h * 0.78f - dy), w * 0.46f, Color(0xFF6D28D9).copy(alpha = 0.24f)),
        Triple(Offset(w * 0.56f - dx, h * 0.88f + dy), w * 0.24f, Color(0xFFA855F7).copy(alpha = 0.16f))
    )

    orbs.forEachIndexed { idx, (center, radius, color) ->
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(color, color.copy(alpha = color.alpha * 0.35f), Color.Transparent),
                center = center,
                radius = radius
            ),
            radius = radius,
            center = center
        )
        drawCircle(
            color = Color(0xFFE9D5FF).copy(alpha = if (idx % 2 == 0) 0.14f else 0.08f),
            radius = radius * 0.82f,
            center = center,
            style = Stroke(width = 1.6f)
        )
    }
}

private fun DrawScope.drawWin81PlumSwirls(phase: Float) {
    val w = size.width
    val h = size.height
    val dx = sin(phase) * w * 0.015f
    val dy = cos(phase) * h * 0.015f

    drawRect(
        brush = Brush.linearGradient(
            colors = listOf(
                Color(0xFF2B0734),
                Color(0xFF560D60),
                Color(0xFF791472),
                Color(0xFF23052B)
            ),
            start = Offset(0f, 0f),
            end = Offset(w, h)
        )
    )

    // Ornamental Windows 8.1 petal/tattoo swirl contours
    val centers = listOf(
        Offset(w * 0.92f + dx, h * 0.18f + dy),
        Offset(w * 0.08f - dx, h * 0.74f - dy)
    )
    centers.forEachIndexed { cIdx, origin ->
        val sign = if (cIdx == 0) 1f else -1f
        for (ring in 1..6) {
            val r = w * (0.14f + ring * 0.105f)
            val sweepPath = Path().apply {
                moveTo(origin.x - sign * r * 0.95f, origin.y + r * 0.12f)
                cubicTo(
                    origin.x - sign * r * 0.55f, origin.y - r * 0.85f,
                    origin.x + sign * r * 0.35f, origin.y - r * 0.65f,
                    origin.x + sign * r * 0.15f, origin.y + r * 0.90f
                )
            }
            drawPath(
                path = sweepPath,
                color = Color(0xFFF5A3FF).copy(alpha = (0.20f - ring * 0.022f).coerceAtLeast(0.05f)),
                style = Stroke(width = (3.4f - ring * 0.35f).coerceAtLeast(1.2f), cap = StrokeCap.Round)
            )
            drawCircle(
                color = Color(0xFFE040FB).copy(alpha = 0.045f),
                radius = r * 0.75f,
                center = origin,
                style = Stroke(width = 1.2f)
            )
        }
    }
}

private fun DrawScope.drawWin81VioletFacets(phase: Float) {
    val w = size.width
    val h = size.height
    val dx = sin(phase) * w * 0.012f
    val dy = cos(phase) * h * 0.012f

    drawRect(
        brush = Brush.linearGradient(
            colors = listOf(
                Color(0xFF14072C),
                Color(0xFF2D105A),
                Color(0xFF471987),
                Color(0xFF1A0938)
            ),
            start = Offset(0f, 0f),
            end = Offset(w, h)
        )
    )

    // Geometric faceted prism triangles inspired by Windows 8.1 polygon Start pattern
    val facets = listOf(
        Triple(Offset(0f, 0f), Offset(w * 0.72f + dx, 0f), Offset(w * 0.32f - dx, h * 0.36f + dy)) to Color(0xFF6A1B9A).copy(alpha = 0.34f),
        Triple(Offset(w * 0.72f + dx, 0f), Offset(w, 0f), Offset(w, h * 0.42f - dy)) to Color(0xFF8E24AA).copy(alpha = 0.28f),
        Triple(Offset(w * 0.32f - dx, h * 0.36f + dy), Offset(w, h * 0.42f - dy), Offset(w * 0.56f + dx, h * 0.68f)) to Color(0xFF9C27B0).copy(alpha = 0.22f),
        Triple(Offset(0f, h * 0.28f), Offset(w * 0.32f - dx, h * 0.36f + dy), Offset(0f, h * 0.76f - dy)) to Color(0xFF512DA8).copy(alpha = 0.32f),
        Triple(Offset(0f, h * 0.76f - dy), Offset(w * 0.56f + dx, h * 0.68f), Offset(w * 0.25f, h)) to Color(0xFF7B1FA2).copy(alpha = 0.30f),
        Triple(Offset(w * 0.56f + dx, h * 0.68f), Offset(w, h * 0.55f), Offset(w, h)) to Color(0xFFAA00FF).copy(alpha = 0.16f)
    )

    facets.forEach { (pts, color) ->
        val p = Path().apply {
            moveTo(pts.first.x, pts.first.y)
            lineTo(pts.second.x, pts.second.y)
            lineTo(pts.third.x, pts.third.y)
            close()
        }
        drawPath(path = p, color = color)
        drawPath(
            path = p,
            color = Color(0xFFE1BEE7).copy(alpha = 0.08f),
            style = Stroke(width = 1.2f)
        )
    }
}

private fun DrawScope.drawWin81IndigoStripes(phase: Float) {
    val w = size.width
    val h = size.height
    val dx = sin(phase) * w * 0.016f

    drawRect(
        brush = Brush.linearGradient(
            colors = listOf(
                Color(0xFF0C103A),
                Color(0xFF20226B),
                Color(0xFF3A1D7A),
                Color(0xFF14114A)
            ),
            start = Offset(0f, 0f),
            end = Offset(w, h)
        )
    )

    // Wide diagonal Windows 8.1 Start stripe bands
    val bands = listOf(
        Triple(-0.10f, 0.24f, Color(0xFF5C4AE8).copy(alpha = 0.24f)),
        Triple(0.22f, 0.18f, Color(0xFF8B5CF6).copy(alpha = 0.18f)),
        Triple(0.48f, 0.26f, Color(0xFF4338CA).copy(alpha = 0.28f)),
        Triple(0.80f, 0.16f, Color(0xFFA78BFA).copy(alpha = 0.14f))
    )
    bands.forEachIndexed { idx, (xFrac, widthFrac, color) ->
        val x0 = w * xFrac + (if (idx % 2 == 0) dx else -dx)
        val bandW = w * widthFrac
        val slant = w * 0.55f
        val path = Path().apply {
            moveTo(x0, -h * 0.05f)
            lineTo(x0 + bandW, -h * 0.05f)
            lineTo(x0 + bandW - slant, h * 1.05f)
            lineTo(x0 - slant, h * 1.05f)
            close()
        }
        drawPath(path = path, color = color)
        drawLine(
            color = Color(0xFFC4B5FD).copy(alpha = 0.14f),
            start = Offset(x0, -h * 0.05f),
            end = Offset(x0 - slant, h * 1.05f),
            strokeWidth = 1.4f
        )
    }
}

private fun DrawScope.drawWin81TealPattern(phase: Float) {
    val w = size.width
    val h = size.height
    val dx = sin(phase) * w * 0.018f
    val dy = cos(phase) * h * 0.014f

    drawRect(
        brush = Brush.linearGradient(
            colors = listOf(
                Color(0xFF002429),
                Color(0xFF004750),
                Color(0xFF00646E),
                Color(0xFF002E35)
            ),
            start = Offset(0f, 0f),
            end = Offset(w, h)
        )
    )

    // Overlapping curved diagonal teal petals / geometric fans
    for (i in 0..4) {
        val offsetFrac = i * 0.19f
        val path = Path().apply {
            moveTo(-w * 0.1f, h * (0.20f + offsetFrac) + dy)
            quadraticTo(
                w * 0.45f + dx, h * (0.05f + offsetFrac * 0.8f) - dy,
                w * 1.15f, h * (0.34f + offsetFrac * 0.7f)
            )
            lineTo(w * 1.15f, h * (0.50f + offsetFrac * 0.7f))
            quadraticTo(
                w * 0.45f + dx, h * (0.18f + offsetFrac * 0.8f) - dy,
                -w * 0.1f, h * (0.35f + offsetFrac) + dy
            )
            close()
        }
        drawPath(
            path = path,
            color = Color(0xFF00B7C3).copy(alpha = 0.18f - i * 0.025f)
        )
        drawLine(
            color = Color(0xFF80F4FF).copy(alpha = 0.11f),
            start = Offset(w * (0.15f + i * 0.22f) + dx, 0f),
            end = Offset(w * (0.0f + i * 0.14f) - dx, h),
            strokeWidth = 1.3f
        )
    }
}
