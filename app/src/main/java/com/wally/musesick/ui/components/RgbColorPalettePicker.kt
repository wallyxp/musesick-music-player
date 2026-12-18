package com.wally.musesick.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wally.musesick.model.AccentColorPresets
import kotlin.math.roundToInt

/**
 * Full 24-bit RGB & HSV color palette picker shared by Musesick Classic and Metro themes.
 */
@Composable
fun RgbColorPalettePicker(
    selectedColor: Color,
    onColorSelected: (Color) -> Unit,
    isMetroStyle: Boolean,
    modifier: Modifier = Modifier,
    title: String = "CUSTOM ACCENT COLOR"
) {
    val haptics = rememberAppHaptics()
    val containerShape = if (isMetroStyle) RectangleShape else RoundedCornerShape(12.dp)
    val swatchShape = if (isMetroStyle) RectangleShape else CircleShape
    val hsv = remember { FloatArray(3) }

    var hue by remember {
        android.graphics.Color.colorToHSV(selectedColor.toArgb(), hsv)
        mutableFloatStateOf(hsv[0].coerceIn(0f, 360f))
    }
    var saturation by remember {
        android.graphics.Color.colorToHSV(selectedColor.toArgb(), hsv)
        mutableFloatStateOf(hsv[1].coerceIn(0f, 1f))
    }
    var brightness by remember {
        android.graphics.Color.colorToHSV(selectedColor.toArgb(), hsv)
        mutableFloatStateOf(hsv[2].coerceIn(0f, 1f))
    }

    LaunchedEffect(selectedColor) {
        val currentArgb = Color.hsv(hue, saturation, brightness).toArgb()
        if (currentArgb != selectedColor.toArgb()) {
            val nextHsv = FloatArray(3)
            android.graphics.Color.colorToHSV(selectedColor.toArgb(), nextHsv)
            if (nextHsv[1] > 0.001f) {
                hue = nextHsv[0].coerceIn(0f, 360f)
            }
            saturation = nextHsv[1].coerceIn(0f, 1f)
            brightness = nextHsv[2].coerceIn(0f, 1f)
        }
    }

    val currentColor = Color.hsv(hue.coerceIn(0f, 360f), saturation.coerceIn(0f, 1f), brightness.coerceIn(0f, 1f))
    val redInt = (currentColor.red * 255f).roundToInt().coerceIn(0, 255)
    val greenInt = (currentColor.green * 255f).roundToInt().coerceIn(0, 255)
    val blueInt = (currentColor.blue * 255f).roundToInt().coerceIn(0, 255)
    val hexString = remember(redInt, greenInt, blueInt) {
        String.format("#%02X%02X%02X", redInt, greenInt, blueInt)
    }

    var showHexDialog by remember { mutableStateOf(false) }
    var hexInput by remember(hexString) { mutableStateOf(hexString.removePrefix("#")) }
    var hexError by remember { mutableStateOf(false) }

    if (showHexDialog) {
        AppleMusicDialog(
            onDismissRequest = { showHexDialog = false },
            title = {
                Text(
                    text = if (isMetroStyle) "enter hex color" else "Enter Hex Color",
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = hexInput,
                        onValueChange = { raw ->
                            val clean = raw.uppercase().filter { it in '0'..'9' || it in 'A'..'F' }.take(6)
                            hexInput = clean
                            hexError = false
                        },
                        singleLine = true,
                        prefix = { Text("#", color = Color.White.copy(alpha = 0.7f)) },
                        label = { Text("RRGGBB") },
                        isError = hexError,
                        supportingText = if (hexError) {
                            { Text("Enter 6 hex digits (e.g. 1BA1E2)") }
                        } else null,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = currentColor,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.35f),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        )
                    )
                }
            },
            confirmButton = {
                AppleMusicPrimaryButton(
                    onClick = {
                        if (hexInput.length == 6) {
                            val parsed = android.graphics.Color.parseColor("#$hexInput")
                            val picked = Color(parsed)
                            val nextHsv = FloatArray(3)
                            android.graphics.Color.colorToHSV(picked.toArgb(), nextHsv)
                            hue = nextHsv[0].coerceIn(0f, 360f)
                            saturation = nextHsv[1].coerceIn(0f, 1f)
                            brightness = nextHsv[2].coerceIn(0f, 1f)
                            haptics.perform(AppHapticKind.CLICK)
                            onColorSelected(picked)
                            showHexDialog = false
                        } else {
                            hexError = true
                        }
                    }
                ) {
                    Text(if (isMetroStyle) "apply" else "Apply", fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                AppleMusicSecondaryButton(onClick = { showHexDialog = false }) {
                    Text(if (isMetroStyle) "cancel" else "Cancel")
                }
            }
        )
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(containerShape)
            .background(Color.Black.copy(alpha = 0.72f))
            .border(0.8.dp, Color.White.copy(alpha = if (isMetroStyle) 0.24f else 0.14f), containerShape)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = if (isMetroStyle) title.lowercase() else title,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                letterSpacing = if (isMetroStyle) 0.4.sp else 0.9.sp,
                color = currentColor
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(containerShape)
                    .background(Color.White.copy(alpha = 0.08f))
                    .border(0.8.dp, Color.White.copy(alpha = 0.22f), containerShape)
                    .clickable {
                        hexInput = hexString.removePrefix("#")
                        hexError = false
                        haptics.perform(AppHapticKind.TICK)
                        showHexDialog = true
                    }
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(14.dp)
                        .clip(swatchShape)
                        .background(currentColor)
                        .border(1.dp, Color.White.copy(alpha = 0.75f), swatchShape)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = hexString,
                    color = Color.White,
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = "Edit Hex",
                    tint = Color.White.copy(alpha = 0.7f),
                    modifier = Modifier.size(12.dp)
                )
            }
        }

        // 2D Saturation x Value Color Field
        var fieldSize by remember { mutableStateOf(IntSize.Zero) }
        val pureHueColor = Color.hsv(hue.coerceIn(0f, 360f), 1f, 1f)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(148.dp)
                .clip(if (isMetroStyle) RectangleShape else RoundedCornerShape(10.dp))
                .border(0.8.dp, Color.White.copy(alpha = 0.25f), if (isMetroStyle) RectangleShape else RoundedCornerShape(10.dp))
                .onSizeChanged { fieldSize = it }
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        if (fieldSize.width > 0 && fieldSize.height > 0) {
                            saturation = (offset.x / fieldSize.width).coerceIn(0f, 1f)
                            brightness = (1f - offset.y / fieldSize.height).coerceIn(0f, 1f)
                            haptics.perform(AppHapticKind.TICK)
                            onColorSelected(Color.hsv(hue, saturation, brightness))
                        }
                    }
                }
                .pointerInput(Unit) {
                    detectDragGestures { change, _ ->
                        change.consume()
                        if (fieldSize.width > 0 && fieldSize.height > 0) {
                            saturation = (change.position.x / fieldSize.width).coerceIn(0f, 1f)
                            brightness = (1f - change.position.y / fieldSize.height).coerceIn(0f, 1f)
                            onColorSelected(Color.hsv(hue, saturation, brightness))
                        }
                    }
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawRect(
                    brush = Brush.horizontalGradient(listOf(Color.White, pureHueColor))
                )
                drawRect(
                    brush = Brush.verticalGradient(listOf(Color.Transparent, Color.Black))
                )
                val cx = (saturation * size.width).coerceIn(0f, size.width)
                val cy = ((1f - brightness) * size.height).coerceIn(0f, size.height)
                drawCircle(
                    color = Color.Black.copy(alpha = 0.65f),
                    radius = 9.dp.toPx(),
                    center = Offset(cx, cy),
                    style = Stroke(width = 2.dp.toPx())
                )
                drawCircle(
                    color = Color.White,
                    radius = 7.dp.toPx(),
                    center = Offset(cx, cy),
                    style = Stroke(width = 2.dp.toPx())
                )
            }
        }

        // Full 360-degree Hue Spectrum Bar
        var hueBarSize by remember { mutableStateOf(IntSize.Zero) }
        val hueSpectrum = remember {
            listOf(
                Color.Red,
                Color.Yellow,
                Color.Green,
                Color.Cyan,
                Color.Blue,
                Color.Magenta,
                Color.Red
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(24.dp)
                .clip(if (isMetroStyle) RectangleShape else RoundedCornerShape(12.dp))
                .border(0.8.dp, Color.White.copy(alpha = 0.25f), if (isMetroStyle) RectangleShape else RoundedCornerShape(12.dp))
                .onSizeChanged { hueBarSize = it }
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        if (hueBarSize.width > 0) {
                            hue = ((offset.x / hueBarSize.width) * 360f).coerceIn(0f, 360f)
                            haptics.perform(AppHapticKind.TICK)
                            onColorSelected(Color.hsv(hue, saturation, brightness))
                        }
                    }
                }
                .pointerInput(Unit) {
                    detectDragGestures { change, _ ->
                        change.consume()
                        if (hueBarSize.width > 0) {
                            hue = ((change.position.x / hueBarSize.width) * 360f).coerceIn(0f, 360f)
                            onColorSelected(Color.hsv(hue, saturation, brightness))
                        }
                    }
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawRect(brush = Brush.horizontalGradient(hueSpectrum))
                val x = ((hue / 360f) * size.width).coerceIn(0f, size.width)
                drawLine(
                    color = Color.Black.copy(alpha = 0.7f),
                    start = Offset(x, 0f),
                    end = Offset(x, size.height),
                    strokeWidth = 4.dp.toPx()
                )
                drawLine(
                    color = Color.White,
                    start = Offset(x, 0f),
                    end = Offset(x, size.height),
                    strokeWidth = 2.dp.toPx()
                )
            }
        }

        // Precise R, G, B Channel Sliders (0..255)
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            RgbChannelRow(
                label = "R",
                value = redInt,
                trackColor = Color(0xFFFF453A),
                onValueChange = { newR ->
                    val nextColor = Color(newR, greenInt, blueInt)
                    val nextHsv = FloatArray(3)
                    android.graphics.Color.colorToHSV(nextColor.toArgb(), nextHsv)
                    if (nextHsv[1] > 0.001f) hue = nextHsv[0]
                    saturation = nextHsv[1]
                    brightness = nextHsv[2]
                    onColorSelected(nextColor)
                }
            )
            RgbChannelRow(
                label = "G",
                value = greenInt,
                trackColor = Color(0xFF32D74B),
                onValueChange = { newG ->
                    val nextColor = Color(redInt, newG, blueInt)
                    val nextHsv = FloatArray(3)
                    android.graphics.Color.colorToHSV(nextColor.toArgb(), nextHsv)
                    if (nextHsv[1] > 0.001f) hue = nextHsv[0]
                    saturation = nextHsv[1]
                    brightness = nextHsv[2]
                    onColorSelected(nextColor)
                }
            )
            RgbChannelRow(
                label = "B",
                value = blueInt,
                trackColor = Color(0xFF0A84FF),
                onValueChange = { newB ->
                    val nextColor = Color(redInt, greenInt, newB)
                    val nextHsv = FloatArray(3)
                    android.graphics.Color.colorToHSV(nextColor.toArgb(), nextHsv)
                    if (nextHsv[1] > 0.001f) hue = nextHsv[0]
                    saturation = nextHsv[1]
                    brightness = nextHsv[2]
                    onColorSelected(nextColor)
                }
            )
        }

        // Quick Accent Swatch Row
        val quickSwatches = remember {
            listOf(Color(0xFF1BA1E2)) + AccentColorPresets.map { it.primaryColor }
        }
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(quickSwatches) { presetColor ->
                val isMatch = presetColor.toArgb() == selectedColor.toArgb()
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(swatchShape)
                        .background(presetColor)
                        .border(
                            width = if (isMatch) 2.dp else 0.8.dp,
                            color = if (isMatch) Color.White else Color.White.copy(alpha = 0.35f),
                            shape = swatchShape
                        )
                        .clickable {
                            val nextHsv = FloatArray(3)
                            android.graphics.Color.colorToHSV(presetColor.toArgb(), nextHsv)
                            hue = nextHsv[0].coerceIn(0f, 360f)
                            saturation = nextHsv[1].coerceIn(0f, 1f)
                            brightness = nextHsv[2].coerceIn(0f, 1f)
                            haptics.perform(AppHapticKind.CLICK)
                            onColorSelected(presetColor)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    if (isMatch) {
                        val luma = 0.299f * presetColor.red + 0.587f * presetColor.green + 0.114f * presetColor.blue
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Selected",
                            tint = if (luma >= 0.55f) Color.Black else Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RgbChannelRow(
    label: String,
    value: Int,
    trackColor: Color,
    onValueChange: (Int) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = trackColor,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            modifier = Modifier.width(16.dp)
        )
        Slider(
            value = value.toFloat(),
            onValueChange = { onValueChange(it.roundToInt().coerceIn(0, 255)) },
            valueRange = 0f..255f,
            colors = SliderDefaults.colors(
                thumbColor = trackColor,
                activeTrackColor = trackColor,
                inactiveTrackColor = Color.White.copy(alpha = 0.16f)
            ),
            modifier = Modifier
                .weight(1f)
                .height(30.dp)
        )
        Text(
            text = value.toString().padStart(3, ' '),
            color = Color.White.copy(alpha = 0.85f),
            fontSize = 12.sp,
            fontFamily = FontFamily.Monospace,
            modifier = Modifier.width(34.dp)
        )
    }
}
