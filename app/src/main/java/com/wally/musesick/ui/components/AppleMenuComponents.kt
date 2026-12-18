package com.wally.musesick.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import com.wally.musesick.model.AppTheme
import com.wally.musesick.ui.theme.LocalAppTheme
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

val AppleMenuBg = Color.Black
val AppleMenuCardBg = Color.Black
val AppleMenuHairline = Color.White.copy(alpha = 0.14f)
val AppleMenuMutedText = Color(0xFF8E8E93)
val AppleMenuChevronTint = Color(0xFF636366)
val AppleMenuDestructiveRed = Color(0xFFFF453A)

@Composable
fun AppleMenuDragHandle() {
    Box(
        modifier = Modifier
            .padding(top = 10.dp, bottom = 6.dp)
            .size(width = 36.dp, height = 4.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.24f))
    )
}

@Composable
fun AppleMenuHeader(
    title: String,
    subtitle: String? = null,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = rememberAppHaptics()
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    fontSize = 13.sp,
                    color = AppleMenuMutedText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.10f))
                .border(0.5.dp, AppleMenuHairline, CircleShape)
                .clickable { haptics.trigger(AppHapticKind.TICK, onClose) },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Close",
                tint = Color.White,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
fun AppleMenuSectionHeader(
    title: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = title,
        fontSize = 12.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.5.sp,
        color = AppleMenuMutedText,
        modifier = modifier.padding(start = 16.dp, bottom = 6.dp)
    )
}

@Composable
fun AppleMenuGroup(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val isMetro = LocalAppTheme.current == AppTheme.METRO
    val groupShape = if (isMetro) RectangleShape else RoundedCornerShape(14.dp)
    val groupBorder = if (isMetro) Color.White.copy(alpha = 0.24f) else AppleMenuHairline
    val borderWidth = if (isMetro) 1.dp else 0.5.dp
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(groupShape)
            .background(AppleMenuCardBg)
            .border(borderWidth, groupBorder, groupShape),
        content = content
    )
}

@Composable
fun AppleMenuInsetDivider(startPadding: Dp = 58.dp) {
    HorizontalDivider(
        modifier = Modifier.padding(start = startPadding),
        thickness = 0.5.dp,
        color = AppleMenuHairline
    )
}

@Composable
fun AppleMenuIconBadge(
    icon: ImageVector,
    iconTint: Color = MaterialTheme.colorScheme.primary,
    iconBgColor: Color = iconTint.copy(alpha = 0.16f)
) {
    val isMetro = LocalAppTheme.current == AppTheme.METRO
    val badgeShape = if (isMetro) CircleShape else RoundedCornerShape(7.dp)
    Box(
        modifier = Modifier
            .size(if (isMetro) 32.dp else 30.dp)
            .clip(badgeShape)
            .background(if (isMetro) Color.Black else iconBgColor)
            .then(
                if (isMetro) Modifier.border(1.4.dp, Color.White, CircleShape)
                else Modifier
            ),
        contentAlignment = Alignment.Center
    ) {
        ThemedIcon(
            imageVector = icon,
            contentDescription = null,
            tint = if (isMetro) Color.White else iconTint,
            modifier = Modifier.size(if (isMetro) 16.dp else 18.dp)
        )
    }
}

@Composable
fun AppleMenuRow(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    trailingValue: String? = null,
    iconTint: Color = MaterialTheme.colorScheme.primary,
    iconBgColor: Color = iconTint.copy(alpha = 0.16f),
    titleColor: Color = Color.White,
    showChevron: Boolean = false,
    isLoading: Boolean = false,
    onClick: () -> Unit
) {
    val haptics = rememberAppHaptics()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { haptics.trigger(AppHapticKind.CLICK, onClick) }
            .padding(horizontal = 16.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AppleMenuIconBadge(
            icon = icon,
            iconTint = iconTint,
            iconBgColor = iconBgColor
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Normal,
                color = titleColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(1.dp))
                Text(
                    text = subtitle,
                    fontSize = 12.5.sp,
                    color = AppleMenuMutedText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        if (!trailingValue.isNullOrBlank()) {
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = trailingValue,
                fontSize = 15.sp,
                color = AppleMenuMutedText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        if (isLoading) {
            Spacer(modifier = Modifier.width(8.dp))
            MetroCirclingDots(
                dotColor = Color.White,
                ringSize = 18.dp,
                dotRadius = 1.6.dp
            )
        } else if (showChevron) {
            Spacer(modifier = Modifier.width(6.dp))
            ThemedIcon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = AppleMenuChevronTint,
                modifier = Modifier.size(19.dp)
            )
        }
    }
}

@Composable
fun appleMenuTextFieldColors(): TextFieldColors {
    val accent = MaterialTheme.colorScheme.primary
    return OutlinedTextFieldDefaults.colors(
        focusedTextColor = Color.White,
        unfocusedTextColor = Color.White,
        cursorColor = accent,
        focusedBorderColor = accent,
        unfocusedBorderColor = AppleMenuHairline,
        focusedContainerColor = Color.Black,
        unfocusedContainerColor = Color.Black,
        focusedPlaceholderColor = AppleMenuMutedText,
        unfocusedPlaceholderColor = AppleMenuMutedText,
        focusedLabelColor = accent,
        unfocusedLabelColor = AppleMenuMutedText
    )
}

@Composable
fun AppleDropdownMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val isMetro = LocalAppTheme.current == AppTheme.METRO
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
        containerColor = if (isMetro) Color(0xFF141414) else AppleMenuBg,
        shape = if (isMetro) RectangleShape else RoundedCornerShape(14.dp),
        border = BorderStroke(if (isMetro) 1.dp else 0.5.dp, if (isMetro) Color.White.copy(alpha = 0.30f) else AppleMenuHairline),
        tonalElevation = 0.dp,
        shadowElevation = if (isMetro) 0.dp else 12.dp,
        modifier = modifier,
        content = content
    )
}

@Composable
fun AppleDropdownMenuItem(
    text: String,
    icon: ImageVector,
    iconTint: Color = MaterialTheme.colorScheme.primary,
    textColor: Color = Color.White,
    onClick: () -> Unit
) {
    val haptics = rememberAppHaptics()
    DropdownMenuItem(
        text = {
            Text(
                text = text,
                fontSize = 15.sp,
                fontWeight = FontWeight.Normal,
                color = textColor
            )
        },
        leadingIcon = {
            AppleMenuIconBadge(
                icon = icon,
                iconTint = iconTint,
                iconBgColor = iconTint.copy(alpha = 0.16f)
            )
        },
        onClick = { haptics.trigger(AppHapticKind.CLICK, onClick) }
    )
}

@Composable
fun appleAccentContrastColor(accent: Color = MaterialTheme.colorScheme.primary): Color {
    return if (accent.luminance() > 0.65f) Color(0xFF141418) else Color.White
}

@Composable
fun AppleMusicPrimaryButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    containerColor: Color = MaterialTheme.colorScheme.primary,
    contentColor: Color = appleAccentContrastColor(containerColor),
    shape: Shape = RoundedCornerShape(100.dp),
    contentPadding: PaddingValues = PaddingValues(horizontal = 20.dp, vertical = 11.dp),
    content: @Composable RowScope.() -> Unit
) {
    val isMetro = LocalAppTheme.current == AppTheme.METRO
    val haptics = rememberAppHaptics()
    val resolvedShape = if (isMetro) RectangleShape else shape
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val animationsEnabled = LocalAnimationsEnabled.current
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled && animationsEnabled) 0.96f else 1f,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 520f),
        label = "apple_primary_btn_scale"
    )
    val bg = if (enabled) containerColor else containerColor.copy(alpha = 0.35f)
    val fg = if (enabled) contentColor else contentColor.copy(alpha = 0.50f)

    Box(
        modifier = modifier
            .defaultMinSize(minHeight = 42.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(resolvedShape)
            .background(bg)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
                onClick = { haptics.trigger(AppHapticKind.CLICK, onClick) }
            )
            .padding(contentPadding),
        contentAlignment = Alignment.Center
    ) {
        CompositionLocalProvider(LocalContentColor provides fg) {
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
                content = content
            )
        }
    }
}

@Composable
fun AppleMusicSecondaryButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    tinted: Boolean = false,
    tintColor: Color = MaterialTheme.colorScheme.primary,
    borderColor: Color? = null,
    shape: Shape = RoundedCornerShape(100.dp),
    contentPadding: PaddingValues = PaddingValues(horizontal = 18.dp, vertical = 11.dp),
    content: @Composable RowScope.() -> Unit
) {
    val isMetro = LocalAppTheme.current == AppTheme.METRO
    val haptics = rememberAppHaptics()
    val resolvedShape = if (isMetro) RectangleShape else shape
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val animationsEnabled = LocalAnimationsEnabled.current
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled && animationsEnabled) 0.96f else 1f,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 520f),
        label = "apple_secondary_btn_scale"
    )
    val bg = when {
        isMetro && !enabled -> Color(0xFF141414)
        isMetro && tinted -> tintColor.copy(alpha = 0.22f)
        isMetro -> Color.Black
        !enabled -> Color.White.copy(alpha = 0.05f)
        tinted -> tintColor.copy(alpha = 0.16f)
        else -> Color.White.copy(alpha = 0.10f)
    }
    val stroke = borderColor ?: when {
        isMetro && tinted -> tintColor
        isMetro -> Color.White
        tinted -> tintColor.copy(alpha = 0.40f)
        else -> AppleMenuHairline
    }
    val fg = when {
        !enabled -> Color.White.copy(alpha = 0.38f)
        tinted -> tintColor
        else -> Color.White
    }

    Box(
        modifier = modifier
            .defaultMinSize(minHeight = 42.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(resolvedShape)
            .background(bg)
            .border(if (isMetro) 1.2.dp else 0.7.dp, stroke, resolvedShape)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
                onClick = { haptics.trigger(AppHapticKind.CLICK, onClick) }
            )
            .padding(contentPadding),
        contentAlignment = Alignment.Center
    ) {
        CompositionLocalProvider(LocalContentColor provides fg) {
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
                content = content
            )
        }
    }
}

@Composable
fun AppleMusicPillChip(
    selected: Boolean,
    onClick: () -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    accentColor: Color = MaterialTheme.colorScheme.primary
) {
    val isMetro = LocalAppTheme.current == AppTheme.METRO
    val haptics = rememberAppHaptics()
    val chipShape = if (isMetro) RectangleShape else CircleShape
    val animationsEnabled = LocalAnimationsEnabled.current
    val bgColor by animateColorAsState(
        targetValue = if (selected) accentColor else if (isMetro) Color.Black else Color.White.copy(alpha = 0.08f),
        animationSpec = tween(if (animationsEnabled) 180 else 0),
        label = "apple_chip_bg"
    )
    val textColor = if (selected) appleAccentContrastColor(accentColor) else Color.White.copy(alpha = 0.86f)
    val borderColor = if (selected) accentColor else if (isMetro) Color.White.copy(alpha = 0.55f) else AppleMenuHairline

    Box(
        modifier = modifier
            .clip(chipShape)
            .background(bgColor)
            .border(if (isMetro) 1.2.dp else 0.6.dp, borderColor, chipShape)
            .clickable { haptics.trigger(AppHapticKind.TICK, onClick) }
            .padding(horizontal = 14.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            color = textColor,
            maxLines = 1
        )
    }
}

@Composable
fun AppleMusicRadioIndicator(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selectedColor: Color = MaterialTheme.colorScheme.primary
) {
    val isMetro = LocalAppTheme.current == AppTheme.METRO
    val haptics = rememberAppHaptics()
    val radioShape = if (isMetro) RectangleShape else CircleShape
    val animationsEnabled = LocalAnimationsEnabled.current
    val bgColor by animateColorAsState(
        targetValue = if (selected) selectedColor else Color.Transparent,
        animationSpec = tween(if (animationsEnabled) 180 else 0),
        label = "apple_radio_bg"
    )
    val ringColor = if (selected) selectedColor else Color.White.copy(alpha = 0.35f)

    Box(
        modifier = modifier
            .size(22.dp)
            .clip(radioShape)
            .background(bgColor)
            .border(1.5.dp, ringColor, radioShape)
            .clickable { haptics.trigger(AppHapticKind.TICK, onClick) },
        contentAlignment = Alignment.Center
    ) {
        if (selected) {
            ThemedIcon(
                imageVector = Icons.Default.Check,
                contentDescription = "Selected",
                tint = appleAccentContrastColor(selectedColor),
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

@Composable
fun AppleMusicCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(14.dp),
    containerColor: Color = Color.White.copy(alpha = 0.07f),
    borderColor: Color = AppleMenuHairline,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val isMetro = LocalAppTheme.current == AppTheme.METRO
    val haptics = rememberAppHaptics()
    val resolvedShape = if (isMetro) RectangleShape else shape
    val resolvedBg = if (isMetro && containerColor == Color.White.copy(alpha = 0.07f)) Color.Black else containerColor
    val resolvedBorder = if (isMetro && borderColor == AppleMenuHairline) Color.White.copy(alpha = 0.24f) else borderColor
    val cardMod = modifier
        .clip(resolvedShape)
        .background(resolvedBg)
        .border(if (isMetro) 1.dp else 0.6.dp, resolvedBorder, resolvedShape)
        .let { if (onClick != null) it.clickable { haptics.trigger(AppHapticKind.CLICK, onClick) } else it }

    Column(modifier = cardMod, content = content)
}

@Composable
fun AppleMusicDialog(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    title: (@Composable () -> Unit)? = null,
    text: (@Composable () -> Unit)? = null,
    confirmButton: @Composable () -> Unit,
    dismissButton: (@Composable () -> Unit)? = null,
    properties: DialogProperties = DialogProperties()
) {
    val isMetro = LocalAppTheme.current == AppTheme.METRO
    val animationsEnabled = LocalAnimationsEnabled.current
    val density = LocalDensity.current.density
    val dialogShape = if (isMetro) RectangleShape else RoundedCornerShape(20.dp)
    val dialogBg = if (isMetro) Color(0xFF0A0A0A) else AppleMenuBg
    val dialogBorder = if (isMetro) Color.White.copy(alpha = 0.40f) else AppleMenuHairline
    val swivelProgress = remember { Animatable(if (isMetro && animationsEnabled) 0f else 1f) }
    LaunchedEffect(isMetro, animationsEnabled) {
        if (isMetro && animationsEnabled) {
            swivelProgress.snapTo(0f)
            swivelProgress.animateTo(1f, tween(durationMillis = 260, easing = MetroExpoEase))
        } else {
            swivelProgress.snapTo(1f)
        }
    }
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = properties
    ) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .graphicsLayer {
                    if (isMetro && animationsEnabled) {
                        cameraDistance = 14f * density
                        rotationX = (1f - swivelProgress.value) * -42f
                        alpha = swivelProgress.value
                    }
                }
                .clip(dialogShape)
                .background(dialogBg)
                .border(if (isMetro) 1.5.dp else 0.6.dp, dialogBorder, dialogShape)
                .padding(20.dp)
        ) {
            if (title != null) {
                CompositionLocalProvider(LocalContentColor provides Color.White) {
                    title()
                }
                if (text != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                }
            }
            if (text != null) {
                CompositionLocalProvider(LocalContentColor provides AppleMenuMutedText) {
                    text()
                }
            }
            Spacer(modifier = Modifier.height(18.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End),
                verticalAlignment = Alignment.CenterVertically
            ) {
                dismissButton?.invoke()
                confirmButton()
            }
        }
    }
}
