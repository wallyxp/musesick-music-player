package com.wally.musesick.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.composed
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.compositionLocalOf
import com.wally.musesick.R
import com.wally.musesick.model.AppTheme
import com.wally.musesick.ui.theme.LocalAppTheme
import com.wally.musesick.ui.theme.GoogleSansFontFamily
import com.wally.musesick.ui.theme.NothingBorder
import com.wally.musesick.ui.theme.NothingCard
import com.wally.musesick.ui.theme.NothingCardElevated
import com.wally.musesick.ui.theme.NothingRed
import com.wally.musesick.ui.theme.NothingTextMuted
import com.wally.musesick.ui.theme.NothingTextPrimary
import com.wally.musesick.ui.theme.NothingTextSecondary
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeChild

val LocalAppHazeState = compositionLocalOf<HazeState?> { null }
val LocalAnimationsEnabled = compositionLocalOf { true }

private val AquaGlassTint = Color(0x70071E33)
private val AquaGlassBg = Color(0xFF071E33)
private val AquaGlassSurfaceFallback = Color(0xCC071E33)
private val AquaGlassBorderBrush = Brush.linearGradient(
    listOf(
        Color(0xFF4FC3F7).copy(alpha = 0.72f),
        Color.White.copy(alpha = 0.18f),
        Color(0xFFE5A93B).copy(alpha = 0.55f)
    )
)

private val KenjiGlassTint = Color(0x8E190C03)
private val KenjiGlassBg = Color(0xFF120802)
private val KenjiGlassSurfaceFallback = Color(0xD81B0D04)
private val KenjiGoldenBrownOverlayBrush = Brush.linearGradient(
    listOf(
        Color(0x45B87B22), // Rich burnished gold
        Color(0x485A310E), // Deep chestnut amber
        Color(0x6E201005)  // Dark roasted espresso brown
    )
)
private val KenjiGlassBorderBrush = Brush.linearGradient(
    listOf(
        Color(0xFFD99430).copy(alpha = 0.72f),
        Color(0xFF8C4E19).copy(alpha = 0.45f),
        Color(0xFF422008).copy(alpha = 0.75f)
    )
)

fun themedGlassBorder(appTheme: AppTheme): BorderStroke = when (appTheme) {
    AppTheme.AQUA -> BorderStroke(1.dp, AquaGlassBorderBrush)
    AppTheme.KENJI -> BorderStroke(1.dp, KenjiGlassBorderBrush)
    else -> GlassBorderStroke
}

fun themedGlassFallbackColor(appTheme: AppTheme): Color = when (appTheme) {
    AppTheme.AQUA -> AquaGlassSurfaceFallback
    AppTheme.KENJI -> KenjiGlassSurfaceFallback
    else -> Color(0xCC1C1C1E)
}

fun Modifier.frostedGlassBlur(
    hazeState: HazeState?,
    tintColor: Color = Color(0x70161618),
    blurRadius: Dp = 20.dp,
    backgroundColor: Color = Color(0xFF141416)
): Modifier = composed {
    val appTheme = LocalAppTheme.current
    if (appTheme == AppTheme.METRO) {
        return@composed this.background(Color.Black)
    }
    val resolvedTint = when (appTheme) {
        AppTheme.AQUA -> AquaGlassTint
        AppTheme.KENJI -> KenjiGlassTint
        else -> tintColor
    }
    val resolvedBg = when (appTheme) {
        AppTheme.AQUA -> AquaGlassBg
        AppTheme.KENJI -> KenjiGlassBg
        else -> backgroundColor
    }
    val base = if (hazeState != null) {
        this.hazeChild(state = hazeState) {
            this.backgroundColor = resolvedBg
            this.blurRadius = blurRadius
            this.tints = listOf(HazeTint(resolvedTint))
            this.fallbackTint = HazeTint(resolvedTint)
            this.noiseFactor = 0.06f
        }
    } else {
        this
    }
    if (appTheme == AppTheme.KENJI) {
        base.drawWithContent {
            drawRect(KenjiGoldenBrownOverlayBrush)
            drawContent()
        }
    } else {
        base
    }
}

@Composable
fun NothingPillButton(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    hasRedDot: Boolean = false
) {
    val haptics = rememberAppHaptics()
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(if (isSelected) NothingCardElevated else Color.Transparent)
            .border(
                width = 1.dp,
                color = if (isSelected) NothingTextPrimary else NothingBorder,
                shape = RoundedCornerShape(24.dp)
            )
            .clickable { haptics.trigger(AppHapticKind.TICK, onClick) }
            .padding(horizontal = 16.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (hasRedDot || isSelected) {
                Box(
                    modifier = Modifier
                        .size(5.dp)
                        .clip(CircleShape)
                        .background(if (isSelected) NothingRed else NothingTextMuted)
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = text.uppercase(),
                fontFamily = GoogleSansFontFamily,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                fontSize = 12.sp,
                letterSpacing = 1.sp,
                color = if (isSelected) NothingTextPrimary else NothingTextSecondary
            )
        }
    }
}

@Composable
fun NothingCircleButton(
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    iconSize: Dp = 24.dp,
    isPrimary: Boolean = false,
    contentDescription: String? = null
) {
    val haptics = rememberAppHaptics()
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(if (isPrimary) NothingTextPrimary else NothingCard)
            .border(
                width = 1.dp,
                color = if (isPrimary) NothingTextPrimary else NothingBorder,
                shape = CircleShape
            )
            .clickable { haptics.trigger(AppHapticKind.CLICK, onClick) },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (isPrimary) Color.Black else NothingTextPrimary,
            modifier = Modifier.size(iconSize)
        )
    }
}



@Composable
fun NothingFormatBadge(
    label: String,
    modifier: Modifier = Modifier,
    isHighlighted: Boolean = false
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(4.dp))
            .background(if (isHighlighted) Color(0xFF2A0F12) else Color(0xFF181818))
            .border(
                width = 1.dp,
                color = if (isHighlighted) NothingRed else NothingBorder,
                shape = RoundedCornerShape(4.dp)
            )
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(
            text = label.uppercase(),
            fontFamily = GoogleSansFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 9.sp,
            letterSpacing = 0.8.sp,
            color = if (isHighlighted) NothingRed else NothingTextSecondary
        )
    }
}

val GlassBorderBrush = Brush.linearGradient(
    listOf(
        Color.White.copy(alpha = 0.45f),
        Color.White.copy(alpha = 0.12f),
        Color.White.copy(alpha = 0.32f)
    )
)
val GlassBorderStroke = BorderStroke(1.dp, GlassBorderBrush)

@Composable
fun GlassmorphicCircleButton(
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 56.dp,
    iconSize: Dp = 26.dp,
    enabled: Boolean = true,
    isSelected: Boolean = false,
    contentDescription: String? = null,
    tint: Color = MaterialTheme.colorScheme.primary,
    isGlassmorphism: Boolean = true
) {
    val appTheme = LocalAppTheme.current
    val haptics = rememberAppHaptics()
    val isAqua = appTheme == AppTheme.AQUA
    val isKenji = appTheme == AppTheme.KENJI
    val hazeState = LocalAppHazeState.current
    val baseBg = when {
        !isGlassmorphism -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.88f)
        isAqua -> Color(0x58071E33)
        isKenji -> Color(0x78190C03)
        else -> Color(0x5218181B)
    }
    val bg = if (isSelected) {
        MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
    } else baseBg

    val borderStroke = if (isSelected) {
        BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
    } else if (isGlassmorphism) {
        themedGlassBorder(appTheme)
    } else {
        BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
    }

    val iconTint = if (!enabled) {
        tint.copy(alpha = 0.4f)
    } else {
        tint
    }

    Surface(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .frostedGlassBlur(
                hazeState = if (isGlassmorphism) hazeState else null,
                tintColor = bg,
                blurRadius = 18.dp
            )
            .clickable(enabled = enabled) {
                haptics.trigger(AppHapticKind.CLICK, onClick)
            },
        shape = CircleShape,
        color = if (isGlassmorphism && hazeState != null) Color.Transparent else bg,
        border = borderStroke,
        tonalElevation = if (isGlassmorphism) 0.dp else 3.dp,
        shadowElevation = if (isGlassmorphism) 8.dp else 4.dp
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            ThemedIcon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = iconTint,
                modifier = Modifier.size(iconSize)
            )
        }
    }
}

fun glassBackButtonDiameter(
    appTheme: AppTheme,
    requestedSize: Dp = 40.dp
): Dp = if ((appTheme == AppTheme.AQUA || appTheme == AppTheme.KENJI) && requestedSize <= 42.dp) {
    44.dp
} else {
    requestedSize
}

@Composable
fun GlassBackButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    iconSize: Dp = 20.dp,
    tint: Color = MaterialTheme.colorScheme.primary,
    containerColor: Color? = null,
    borderColor: Color? = null,
    isGlassmorphism: Boolean = true
) {
    val appTheme = LocalAppTheme.current
    val haptics = rememberAppHaptics()
    if (appTheme == AppTheme.METRO) {
        val metroSize = minOf(size, 38.dp)
        Surface(
            modifier = modifier
                .size(metroSize)
                .clip(CircleShape)
                .clickable { haptics.trigger(AppHapticKind.TICK, onClick) },
            shape = CircleShape,
            color = Color.Black,
            border = BorderStroke(1.7.dp, Color.White),
            tonalElevation = 0.dp,
            shadowElevation = 0.dp
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.White,
                    modifier = Modifier.size(minOf(iconSize, 19.dp))
                )
            }
        }
        return
    }
    val isAqua = appTheme == AppTheme.AQUA
    val isKenji = appTheme == AppTheme.KENJI
    val hazeState = LocalAppHazeState.current

    val bg = containerColor ?: when {
        !isGlassmorphism -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.88f)
        isAqua -> Color(0x58071E33)
        isKenji -> Color(0x78190C03)
        else -> Color(0x5218181B)
    }
    val borderStroke = if (borderColor != null) {
        BorderStroke(1.dp, borderColor)
    } else if (isGlassmorphism) {
        themedGlassBorder(appTheme)
    } else {
        BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
    }

    val buttonSize = glassBackButtonDiameter(appTheme, size)

    Surface(
        modifier = modifier
            .size(buttonSize)
            .clip(CircleShape)
            .frostedGlassBlur(
                hazeState = if (isGlassmorphism) hazeState else null,
                tintColor = bg,
                blurRadius = 18.dp
            )
            .clickable { haptics.trigger(AppHapticKind.TICK, onClick) },
        shape = CircleShape,
        color = if (isGlassmorphism && hazeState != null) Color.Transparent else bg,
        border = borderStroke,
        tonalElevation = if (isGlassmorphism) 0.dp else 3.dp,
        shadowElevation = if (isGlassmorphism) 8.dp else 4.dp
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            if (isAqua) {
                // KonoSuba Aqua hairpin-staff back arrow paired with peeking Aqua
                Icon(
                    painter = painterResource(id = R.drawable.ic_aqua_back_arrow),
                    contentDescription = "Back",
                    tint = Color.White,
                    modifier = Modifier
                        .size(24.dp)
                        .align(Alignment.Center)
                        .offset(x = (-3).dp)
                )

                Image(
                    painter = painterResource(id = R.drawable.aqua_back_peeking),
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxHeight()
                        .align(Alignment.CenterEnd)
                        .clip(CircleShape),
                    contentScale = ContentScale.FillHeight
                )
            } else if (isKenji) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_kenji_back_arrow),
                    contentDescription = "Back",
                    tint = Color.White,
                    modifier = Modifier
                        .size(21.dp)
                        .align(Alignment.Center)
                        .offset(x = (-7).dp)
                )

                Image(
                    painter = painterResource(id = R.drawable.kenji_back_peeking),
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxHeight()
                        .align(Alignment.BottomEnd)
                        .offset(x = 14.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.FillHeight
                )
            } else {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = tint,
                    modifier = Modifier
                        .size(iconSize)
                        .align(Alignment.Center)
                )
            }
        }
    }
}



