package com.wally.musesick.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.runtime.getValue
import com.wally.musesick.ui.components.LocalAnimationsEnabled
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.res.painterResource
import com.wally.musesick.R
import com.wally.musesick.ui.components.MetroToggleSwitch
import com.wally.musesick.ui.theme.LocalAppTheme
import com.wally.musesick.ui.theme.GoogleSansFontFamily
import androidx.compose.material.icons.filled.GridView
import com.wally.musesick.ui.components.AppleMusicDialog
import com.wally.musesick.ui.components.AppleMusicPillChip
import com.wally.musesick.ui.components.AppleMusicPrimaryButton
import com.wally.musesick.ui.components.AppleMusicRadioIndicator
import com.wally.musesick.ui.components.AppleMusicSecondaryButton
import com.wally.musesick.ui.components.GlassBackButton
import com.wally.musesick.ui.components.GlassBorderBrush
import com.wally.musesick.ui.components.GlassBorderStroke
import com.wally.musesick.ui.components.MetroCirclingDots
import com.wally.musesick.ui.components.MetroPhoneSlider
import com.wally.musesick.ui.components.RgbColorPalettePicker
import com.wally.musesick.ui.components.ThemedIcon
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.Android
import androidx.compose.material.icons.filled.Coffee
import androidx.compose.material.icons.filled.NetworkCell
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Park
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SystemUpdate
import com.wally.musesick.ui.theme.TimeThemeHelper
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Waves
import androidx.compose.material.icons.filled.Wifi
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import kotlin.math.roundToInt
import java.util.Locale
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import java.io.File
import com.wally.musesick.model.AccentColorPresets
import com.wally.musesick.model.AppTheme
import com.wally.musesick.model.ColorPreset
import com.wally.musesick.model.MetroFontSizes
import com.wally.musesick.model.PanoramaHeaderMode
import com.wally.musesick.model.SpotifyAccountInfo
import com.wally.musesick.model.UserProfile
import com.wally.musesick.repository.SettingsRepository
import com.wally.musesick.repository.YtAccountInfo
import com.wally.musesick.ui.components.AppHapticKind
import com.wally.musesick.ui.components.MetroWin81StartBackground
import com.wally.musesick.ui.components.isWin81PatternVariant
import com.wally.musesick.ui.components.rememberAppHaptics
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.TextButton
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.style.TextOverflow

private val AppleSettingsCardBg = Color.Black
private val AppleSettingsHairline = Color.White.copy(alpha = 0.14f)
private val AppleSettingsMutedText = Color(0xFF8E8E93)
private val AppleSettingsChevronTint = Color(0xFF636366)

/**
 * Main Settings Window
 */
@Composable
fun SettingsScreen(
    currentVersion: String,
    appTheme: AppTheme,
    appThemeVariant: String = "",
    customAccentColor: Color,
    isCheckingUpdate: Boolean,
    userProfile: UserProfile = UserProfile(),
    onOpenProfileMenu: () -> Unit = {},
    ytAccountInfo: YtAccountInfo? = null,
    isSyncingYtAccount: Boolean = false,
    autoSyncInterval: SettingsRepository.AutoSyncInterval = SettingsRepository.AutoSyncInterval.DAILY,
    onLoginYtMusic: () -> Unit = {},
    onSyncYtMusic: () -> Unit = {},
    onLogoutYtMusic: () -> Unit = {},
    onOpenAutoSync: () -> Unit = {},
    animationsEnabled: Boolean = true,
    onToggleAnimations: (Boolean) -> Unit = {},
    hapticsEnabled: Boolean = true,
    onToggleHaptics: (Boolean) -> Unit = {},
    liveTilesEnabled: Boolean = true,
    onToggleLiveTiles: (Boolean) -> Unit = {},
    liveTileDurationSec: Float = 5.0f,
    onSelectLiveTileDurationSec: (Float) -> Unit = {},
    metroFontSizes: MetroFontSizes = MetroFontSizes.Default,
    onOpenMetroFontSizes: () -> Unit = {},
    panoramaHeaderMode: PanoramaHeaderMode = PanoramaHeaderMode.BRAND,
    onSelectPanoramaHeaderMode: (PanoramaHeaderMode) -> Unit = {},
    panoramaCustomText: String = "",
    onChangePanoramaCustomText: (String) -> Unit = {},
    userDisplayName: String = "Guest",
    wifiAudioQuality: SettingsRepository.AudioQualityPreset = SettingsRepository.AudioQualityPreset.HIGH,
    mobileAudioQuality: SettingsRepository.AudioQualityPreset = SettingsRepository.AudioQualityPreset.MEDIUM,
    onSelectWifiAudioQuality: (SettingsRepository.AudioQualityPreset) -> Unit = {},
    onSelectMobileAudioQuality: (SettingsRepository.AudioQualityPreset) -> Unit = {},
    onBack: () -> Unit,
    onCheckForUpdates: () -> Unit,
    onOpenAppTheme: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showAccountOptionsDialog by remember { mutableStateOf(false) }
    var editingQualityNetwork by remember { mutableStateOf<String?>(null) }
    var showPanoramaControls by remember { mutableStateOf(false) }

    if (editingQualityNetwork != null) {
        val isWifi = editingQualityNetwork == "WIFI"
        val currentSelection = if (isWifi) wifiAudioQuality else mobileAudioQuality
        AppleMusicDialog(
            onDismissRequest = { editingQualityNetwork = null },
            title = {
                Text(
                    text = if (isWifi) "Wi-Fi Audio Quality" else "Mobile Data Audio Quality",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SettingsRepository.AudioQualityPreset.entries.forEach { preset ->
                        val isChosen = preset == currentSelection
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (isChosen) MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                                    else Color.White.copy(alpha = 0.05f)
                                )
                                .clickable {
                                    if (isWifi) onSelectWifiAudioQuality(preset)
                                    else onSelectMobileAudioQuality(preset)
                                    editingQualityNetwork = null
                                }
                                .padding(horizontal = 14.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = preset.label,
                                    fontSize = 15.sp,
                                    fontWeight = if (isChosen) FontWeight.SemiBold else FontWeight.Normal,
                                    color = Color.White
                                )
                                Text(
                                    text = preset.subtitle,
                                    fontSize = 12.sp,
                                    color = AppleSettingsMutedText
                                )
                            }
                            AppleMusicRadioIndicator(
                                selected = isChosen,
                                onClick = {
                                    if (isWifi) onSelectWifiAudioQuality(preset)
                                    else onSelectMobileAudioQuality(preset)
                                    editingQualityNetwork = null
                                }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                AppleMusicSecondaryButton(onClick = { editingQualityNetwork = null }) {
                    Text("Close", fontWeight = FontWeight.Medium)
                }
            }
        )
    }

    if (showAccountOptionsDialog && ytAccountInfo != null) {
        AppleMusicDialog(
            onDismissRequest = { showAccountOptionsDialog = false },
            title = {
                Text(
                    text = ytAccountInfo.name,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            },
            text = {
                Text(
                    text = "Your YouTube Music account is connected. You can re-sync your playlists or sign out.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = AppleSettingsMutedText
                )
            },
            confirmButton = {
                AppleMusicPrimaryButton(
                    onClick = {
                        showAccountOptionsDialog = false
                        onSyncYtMusic()
                    }
                ) {
                    Text("Sync Playlists", fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                AppleMusicSecondaryButton(
                    onClick = {
                        showAccountOptionsDialog = false
                        onLogoutYtMusic()
                    },
                    tinted = true,
                    tintColor = Color(0xFFFF453A)
                ) {
                    Text("Log Out", fontWeight = FontWeight.SemiBold)
                }
            }
        )
    }

    val isMetroSettings = LocalAppTheme.current == AppTheme.METRO
    val settingsScreenBg = if (isMetroSettings && MaterialTheme.colorScheme.background == Color.Transparent) {
        Color.Transparent
    } else {
        Color.Black
    }
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(settingsScreenBg)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Top Header (Back button kept intact + Apple Music Settings title)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = if (isMetroSettings) 20.dp else 16.dp, vertical = if (isMetroSettings) 14.dp else 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            GlassBackButton(onClick = onBack)
            Spacer(modifier = Modifier.width(14.dp))
            Text(
                text = if (isMetroSettings) "settings" else "Settings",
                fontSize = if (isMetroSettings) 32.sp else 24.sp,
                fontWeight = if (isMetroSettings) FontWeight.Light else FontWeight.Bold,
                letterSpacing = if (isMetroSettings) (-0.8).sp else 0.sp,
                color = Color.White
            )
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = if (isMetroSettings) 20.dp else 16.dp),
            verticalArrangement = Arrangement.spacedBy(if (isMetroSettings) 24.dp else 20.dp),
            contentPadding = PaddingValues(top = 6.dp, bottom = 36.dp)
        ) {
            // Apple-style Profile Card
            item {
                AppleSettingsGroup {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onOpenProfileMenu)
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val profileShape = CircleShape
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(profileShape)
                                .background(Color.Black)
                                .border(if (isMetroSettings) 1.5.dp else 0.8.dp, if (isMetroSettings) Color.White else AppleSettingsHairline, profileShape),
                            contentAlignment = Alignment.Center
                        ) {
                            val avatarPath = userProfile.avatarPath
                            if (!avatarPath.isNullOrBlank()) {
                                AsyncImage(
                                    model = File(avatarPath),
                                    contentDescription = userProfile.name,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(profileShape),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                ThemedIcon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = "Default Profile",
                                    tint = if (isMetroSettings) Color.White else MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = userProfile.name.ifBlank { "Guest" },
                                fontSize = 18.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Musesick Profile & Avatar",
                                fontSize = 13.sp,
                                color = AppleSettingsMutedText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        ThemedIcon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = null,
                            tint = AppleSettingsChevronTint,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // ACCOUNTS & SYNC SECTION
            item {
                val dynamicAccent = MaterialTheme.colorScheme.primary
                Column {
                    AppleSettingsSectionHeader("ACCOUNTS & SYNC")
                    AppleSettingsGroup {
                        val isLoggedIn = ytAccountInfo != null
                        AppleSettingsRow(
                            icon = Icons.Default.MusicNote,
                            iconBgColor = dynamicAccent.copy(alpha = 0.16f),
                            iconTint = dynamicAccent,
                            title = if (isLoggedIn) "YouTube Music" else "Sign In to YouTube Music",
                            subtitle = when {
                                isSyncingYtAccount -> "Syncing your playlists..."
                                isLoggedIn -> ytAccountInfo!!.name
                                else -> "Sync your playlists & library"
                            },
                            isLoading = isSyncingYtAccount,
                            onClick = {
                                if (isLoggedIn) {
                                    showAccountOptionsDialog = true
                                } else {
                                    onLoginYtMusic()
                                }
                            }
                        )
                        AppleSettingsInsetDivider()
                        AppleSettingsRow(
                            icon = Icons.Default.Sync,
                            iconBgColor = dynamicAccent.copy(alpha = 0.16f),
                            iconTint = dynamicAccent,
                            title = "Automatic Sync",
                            trailingValue = autoSyncInterval.label,
                            isLoading = isSyncingYtAccount,
                            onClick = onOpenAutoSync
                        )
                    }
                }
            }

            // APPEARANCE SECTION
            item {
                val dynamicAccent = MaterialTheme.colorScheme.primary
                val hexLabel = String.format(
                    "#%02X%02X%02X",
                    (customAccentColor.red * 255).toInt().coerceIn(0, 255),
                    (customAccentColor.green * 255).toInt().coerceIn(0, 255),
                    (customAccentColor.blue * 255).toInt().coerceIn(0, 255)
                )
                val themeSubtitle = when (appTheme) {
                    AppTheme.METRO -> {
                        val effectiveVar = appThemeVariant.ifBlank { AppTheme.METRO.defaultVariant }
                        val variantName = AppTheme.METRO.availableVariants.find { it.id == effectiveVar }?.displayName
                            ?: if (effectiveVar in listOf("cobalt", "crimson", "emerald", "amber", "magenta", "violet")) {
                                "Custom Color"
                            } else {
                                effectiveVar.replaceFirstChar { it.uppercase() }
                            }
                        if (effectiveVar.equals("custom_color", true) || effectiveVar.equals("custom_image", true)) {
                            "Metro · $variantName ($hexLabel)"
                        } else {
                            "Metro · $variantName"
                        }
                    }
                    AppTheme.CUSTOM_COLOR, AppTheme.CUSTOM_IMAGE -> {
                        "Musesick Classic · ${appTheme.displayName} ($hexLabel)"
                    }
                    else -> "Musesick Classic · ${appTheme.displayName}"
                }

                Column {
                    AppleSettingsSectionHeader("APPEARANCE")
                    AppleSettingsGroup {
                        AppleSettingsRow(
                            icon = Icons.Default.Palette,
                            iconBgColor = dynamicAccent.copy(alpha = 0.16f),
                            iconTint = dynamicAccent,
                            title = "App Theme",
                            trailingValue = themeSubtitle,
                            onClick = onOpenAppTheme
                        )
                        AppleSettingsInsetDivider()
                        AppleSettingsSwitchRow(
                            icon = Icons.Default.AutoAwesome,
                            iconBgColor = dynamicAccent.copy(alpha = 0.16f),
                            iconTint = dynamicAccent,
                            title = "Animations",
                            subtitle = "Story rings, motion covers & transitions",
                            checked = animationsEnabled,
                            onCheckedChange = onToggleAnimations
                        )
                        AppleSettingsInsetDivider()
                        AppleSettingsSwitchRow(
                            icon = Icons.Default.AutoAwesome,
                            iconBgColor = dynamicAccent.copy(alpha = 0.16f),
                            iconTint = dynamicAccent,
                            title = "Haptic Feedback",
                            subtitle = "Tactile vibration on taps, toggles & sliders",
                            checked = hapticsEnabled,
                            onCheckedChange = onToggleHaptics
                        )
                        if (appTheme == AppTheme.METRO) {
                            AppleSettingsInsetDivider()
                            AppleSettingsSwitchRow(
                                icon = Icons.Default.GridView,
                                iconBgColor = dynamicAccent.copy(alpha = 0.16f),
                                iconTint = dynamicAccent,
                                title = "Live Tiles",
                                subtitle = "Periodic flipping & peeking Start tiles",
                                checked = liveTilesEnabled,
                                onCheckedChange = onToggleLiveTiles
                            )
                            AnimatedVisibility(visible = liveTilesEnabled) {
                                Column {
                                    AppleSettingsInsetDivider()
                                    val formattedInterval = remember(liveTileDurationSec) {
                                        String.format(Locale.US, "%.1f", liveTileDurationSec)
                                    }
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 12.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "Live Tile Interval",
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.Normal,
                                                color = Color.White
                                            )
                                            Text(
                                                text = "${formattedInterval}s",
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = dynamicAccent
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = "Every $formattedInterval seconds",
                                            fontSize = 12.5.sp,
                                            color = AppleSettingsMutedText
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        MetroPhoneSlider(
                                            value = liveTileDurationSec.coerceIn(1.0f, 15.0f),
                                            onValueChange = { raw ->
                                                val rounded = ((raw * 10f).roundToInt() / 10f).coerceIn(1.0f, 15.0f)
                                                onSelectLiveTileDurationSec(rounded)
                                            },
                                            valueRange = 1.0f..15.0f,
                                            accentColor = dynamicAccent,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }
                            }
                            AppleSettingsInsetDivider()
                            AppleSettingsRow(
                                icon = Icons.Default.TextFields,
                                iconBgColor = dynamicAccent.copy(alpha = 0.16f),
                                iconTint = dynamicAccent,
                                title = "Metro Font Sizes",
                                subtitle = "Live sample preview & dynamic scale",
                                trailingValue = if (metroFontSizes == MetroFontSizes.Default) "Default" else "Custom",
                                onClick = onOpenMetroFontSizes
                            )
                            AppleSettingsInsetDivider()
                            AppleSettingsRow(
                                icon = Icons.Default.Edit,
                                iconBgColor = dynamicAccent.copy(alpha = 0.16f),
                                iconTint = dynamicAccent,
                                title = "Panorama Header",
                                subtitle = "musesick, local time greeting or custom text",
                                trailingValue = panoramaHeaderMode.label,
                                showChevron = false,
                                onClick = { showPanoramaControls = !showPanoramaControls }
                            )
                            AnimatedVisibility(visible = showPanoramaControls) {
                                Column {
                                    AppleSettingsInsetDivider()
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 12.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        LazyRow(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            items(PanoramaHeaderMode.entries, key = { it.name }) { mode ->
                                                AppleMusicPillChip(
                                                    selected = panoramaHeaderMode == mode,
                                                    onClick = { onSelectPanoramaHeaderMode(mode) },
                                                    label = mode.label.lowercase(),
                                                    accentColor = dynamicAccent
                                                )
                                            }
                                        }
                                        if (panoramaHeaderMode == PanoramaHeaderMode.TIME_GREETING) {
                                            val preview = remember(userDisplayName) {
                                                TimeThemeHelper.getClaudeGreeting(userName = userDisplayName)
                                            }
                                            Text(
                                                text = "Preview: \"$preview\"",
                                                fontSize = 12.5.sp,
                                                color = AppleSettingsMutedText
                                            )
                                        } else if (panoramaHeaderMode == PanoramaHeaderMode.CUSTOM) {
                                            OutlinedTextField(
                                                value = panoramaCustomText,
                                                onValueChange = onChangePanoramaCustomText,
                                                singleLine = true,
                                                placeholder = { Text("Enter panorama title...") },
                                                label = { Text("Custom Header Text") },
                                                colors = OutlinedTextFieldDefaults.colors(
                                                    focusedBorderColor = dynamicAccent,
                                                    unfocusedBorderColor = Color.White.copy(alpha = 0.30f),
                                                    focusedTextColor = Color.White,
                                                    unfocusedTextColor = Color.White
                                                ),
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // AUDIO QUALITY SECTION
            item {
                val dynamicAccent = MaterialTheme.colorScheme.primary
                Column {
                    AppleSettingsSectionHeader("YOUTUBE AUDIO QUALITY")
                    AppleSettingsGroup {
                        AppleSettingsRow(
                            icon = Icons.Default.Wifi,
                            iconBgColor = dynamicAccent.copy(alpha = 0.16f),
                            iconTint = dynamicAccent,
                            title = "Wi-Fi Streaming",
                            trailingValue = wifiAudioQuality.label,
                            showChevron = true,
                            onClick = { editingQualityNetwork = "WIFI" }
                        )
                        AppleSettingsInsetDivider()
                        AppleSettingsRow(
                            icon = Icons.Default.NetworkCell,
                            iconBgColor = dynamicAccent.copy(alpha = 0.16f),
                            iconTint = dynamicAccent,
                            title = "Mobile Data Streaming",
                            trailingValue = mobileAudioQuality.label,
                            showChevron = true,
                            onClick = { editingQualityNetwork = "MOBILE" }
                        )
                    }
                }
            }

            // APPLICATION SECTION
            item {
                val dynamicAccent = MaterialTheme.colorScheme.primary
                Column {
                    AppleSettingsSectionHeader("APPLICATION")
                    AppleSettingsGroup {
                        AppleSettingsRow(
                            icon = Icons.Default.SystemUpdate,
                            iconBgColor = dynamicAccent.copy(alpha = 0.16f),
                            iconTint = dynamicAccent,
                            title = "Check for Updates",
                            trailingValue = if (isCheckingUpdate) "Checking..." else "v$currentVersion",
                            isLoading = isCheckingUpdate,
                            onClick = onCheckForUpdates
                        )
                    }
                }
            }

            // Clean Apple Footer
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Musesick",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = AppleSettingsMutedText
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Version $currentVersion",
                        fontSize = 12.sp,
                        color = Color(0xFF636366)
                    )
                }
            }
        }
    }
}

@Composable
fun SettingsProfileMenuScreen(
    userProfile: UserProfile,
    onOpenEditProfile: () -> Unit,
    onOpenMusesickStats: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dynamicAccent = MaterialTheme.colorScheme.primary
    val isMetroProfile = LocalAppTheme.current == AppTheme.METRO
    val profileScreenBg = if (isMetroProfile && MaterialTheme.colorScheme.background == Color.Transparent) {
        Color.Transparent
    } else {
        Color.Black
    }
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(profileScreenBg)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = if (isMetroProfile) 20.dp else 16.dp, vertical = if (isMetroProfile) 14.dp else 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            GlassBackButton(onClick = onBack)
            Spacer(modifier = Modifier.width(14.dp))
            Text(
                text = if (isMetroProfile) "profile & avatar" else "Musesick Profile & Avatar",
                fontSize = if (isMetroProfile) 30.sp else 20.sp,
                fontWeight = if (isMetroProfile) FontWeight.Light else FontWeight.Bold,
                letterSpacing = if (isMetroProfile) (-0.8).sp else 0.sp,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = if (isMetroProfile) 20.dp else 16.dp),
            verticalArrangement = Arrangement.spacedBy(if (isMetroProfile) 24.dp else 20.dp),
            contentPadding = PaddingValues(top = 12.dp, bottom = 36.dp)
        ) {
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    val profileAvatarShape = CircleShape
                    Box(
                        modifier = Modifier
                            .size(84.dp)
                            .clip(profileAvatarShape)
                            .background(Color(0xFF141416))
                            .border(if (isMetroProfile) 1.6.dp else 1.dp, if (isMetroProfile) Color.White else AppleSettingsHairline, profileAvatarShape),
                        contentAlignment = Alignment.Center
                    ) {
                        val avatarPath = userProfile.avatarPath
                        if (!avatarPath.isNullOrBlank()) {
                            AsyncImage(
                                model = File(avatarPath),
                                contentDescription = userProfile.name,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(profileAvatarShape),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            ThemedIcon(
                                imageVector = Icons.Default.Person,
                                contentDescription = null,
                                tint = if (isMetroProfile) Color.White else dynamicAccent,
                                modifier = Modifier.size(40.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = userProfile.name.ifBlank { "Guest" },
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }

            item {
                Column {
                    AppleSettingsSectionHeader("PROFILE & INSIGHTS")
                    AppleSettingsGroup {
                        AppleSettingsRow(
                            icon = Icons.Default.Edit,
                            iconBgColor = dynamicAccent.copy(alpha = 0.16f),
                            iconTint = dynamicAccent,
                            title = "Edit Profile",
                            subtitle = "Update display name & avatar photo",
                            onClick = onOpenEditProfile
                        )
                        AppleSettingsInsetDivider()
                        AppleSettingsRow(
                            icon = Icons.Default.BarChart,
                            iconBgColor = dynamicAccent.copy(alpha = 0.16f),
                            iconTint = dynamicAccent,
                            title = "Musesick Stats",
                            subtitle = "Listening time, top artists, songs & genres",
                            onClick = onOpenMusesickStats
                        )
                    }
                }
            }
        }
    }
}

/**
 * Dedicated App Theme Settings Sub-Window
 */
@Composable
fun SettingsAppThemeScreen(
    currentTheme: AppTheme,
    currentVariant: String,
    customAccentColor: Color,
    customThemeImagePath: String? = null,
    wallpaperOpacity: Float = 0.42f,
    onWallpaperOpacityChange: (Float) -> Unit = {},
    onThemeSelected: (AppTheme, String) -> Unit,
    onVariantSelected: (String) -> Unit,
    onColorSelected: (Color) -> Unit,
    onSelectCustomImage: (Uri) -> Unit = {},
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            onSelectCustomImage(uri)
        }
    }

    val isMetroThemeHeader = LocalAppTheme.current == AppTheme.METRO
    val themeScreenBg = if (isMetroThemeHeader && MaterialTheme.colorScheme.background == Color.Transparent) {
        Color.Transparent
    } else {
        Color.Black
    }
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(themeScreenBg)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Top Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = if (isMetroThemeHeader) 20.dp else 16.dp, vertical = if (isMetroThemeHeader) 14.dp else 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            GlassBackButton(onClick = onBack)
            Spacer(modifier = Modifier.width(14.dp))
            Column {
                Text(
                    text = if (isMetroThemeHeader) "app theme" else "App Theme",
                    fontSize = if (isMetroThemeHeader) 32.sp else 22.sp,
                    fontWeight = if (isMetroThemeHeader) FontWeight.Light else FontWeight.Bold,
                    letterSpacing = if (isMetroThemeHeader) (-0.8).sp else 0.sp,
                    color = Color.White
                )
                Text(
                    text = if (isMetroThemeHeader) "appearance & accent tile" else "Select appearance style & color palette",
                    fontSize = 13.sp,
                    color = AppleSettingsMutedText
                )
            }
        }

        var lastClassicTheme by androidx.compose.runtime.remember {
            androidx.compose.runtime.mutableStateOf(
                if (currentTheme.isClassic) currentTheme else AppTheme.DEFAULT
            )
        }
        var lastMetroVariant by androidx.compose.runtime.remember {
            androidx.compose.runtime.mutableStateOf(
                if (currentTheme == AppTheme.METRO && currentVariant.isNotBlank()) currentVariant else AppTheme.METRO.defaultVariant
            )
        }
        androidx.compose.runtime.LaunchedEffect(currentTheme, currentVariant) {
            if (currentTheme.isClassic) {
                lastClassicTheme = currentTheme
            } else if (currentTheme == AppTheme.METRO && currentVariant.isNotBlank()) {
                lastMetroVariant = currentVariant
            }
        }

        val isClassicSelected = currentTheme.isClassic
        val isMetroSelected = currentTheme == AppTheme.METRO
        val metroEffectiveVariant = if (isMetroSelected) {
            currentVariant.ifBlank { AppTheme.METRO.defaultVariant }
        } else {
            lastMetroVariant
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = if (isMetroThemeHeader) 20.dp else 16.dp),
            verticalArrangement = Arrangement.spacedBy(if (isMetroThemeHeader) 14.dp else 12.dp),
            contentPadding = PaddingValues(top = 8.dp, bottom = 32.dp)
        ) {
            item {
                AppleSettingsSectionHeader(if (isMetroThemeHeader) "app theme" else "APPEARANCE")
            }

            // 1. Musesick Classic (Default, Aqua, Kenji, Custom Image + RGB, Choose Color + RGB)
            item(key = "family_classic") {
                val activeClassic = if (isClassicSelected) currentTheme else lastClassicTheme
                val classicBackdrop = when (activeClassic) {
                    AppTheme.AQUA -> ThemeBackdropKind.AQUA
                    AppTheme.KENJI -> ThemeBackdropKind.KENJI
                    AppTheme.CUSTOM_IMAGE -> ThemeBackdropKind.CUSTOM_IMAGE
                    AppTheme.DEFAULT -> ThemeBackdropKind.TIME_GRADIENT
                    else -> ThemeBackdropKind.NONE
                }
                AppThemeFamilyCard(
                    title = if (isMetroThemeHeader) "musesick classic" else "Musesick Classic",
                    subtitle = if (isMetroThemeHeader) activeClassic.displayName.lowercase() else activeClassic.displayName,
                    isSelected = isClassicSelected,
                    icon = getThemeIcon(activeClassic),
                    iconThemeType = activeClassic,
                    backdropKind = classicBackdrop,
                    metroVariantId = "",
                    customThemeImagePath = customThemeImagePath,
                    useMetroCardShape = isMetroThemeHeader,
                    onSelect = { onThemeSelected(lastClassicTheme, "") }
                ) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = if (isMetroThemeHeader) "select classic style" else "SELECT CLASSIC STYLE",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(AppTheme.classicThemes, key = { it.name }) { classicOption ->
                            AppleMusicPillChip(
                                selected = activeClassic == classicOption,
                                onClick = {
                                    onThemeSelected(classicOption, "")
                                    if (classicOption == AppTheme.CUSTOM_IMAGE && customThemeImagePath.isNullOrEmpty()) {
                                        photoPickerLauncher.launch("image/*")
                                    }
                                },
                                label = if (isMetroThemeHeader) classicOption.displayName.lowercase() else classicOption.displayName,
                                accentColor = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    when (activeClassic) {
                        AppTheme.DEFAULT -> {
                            Spacer(modifier = Modifier.height(14.dp))
                            val currentHour = TimeThemeHelper.getCurrentHour()
                            val period = TimeThemeHelper.getTimePeriodName(currentHour)
                            val colors = TimeThemeHelper.getGradientColors(currentHour)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.Black.copy(alpha = 0.72f))
                                    .border(0.8.dp, AppleSettingsHairline, RoundedCornerShape(12.dp))
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(54.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Brush.linearGradient(colors))
                                )
                                Spacer(modifier = Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Active Time: $period",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                        AppTheme.AQUA, AppTheme.KENJI -> {
                            Spacer(modifier = Modifier.height(12.dp))
                            WallpaperOpacitySlider(
                                opacity = wallpaperOpacity,
                                onOpacityChange = onWallpaperOpacityChange,
                                isMetroStyle = false
                            )
                        }
                        AppTheme.CUSTOM_IMAGE -> {
                            CustomWallpaperPickerContent(
                                customThemeImagePath = customThemeImagePath,
                                isMetroStyle = false,
                                onPickImage = { photoPickerLauncher.launch("image/*") }
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            WallpaperOpacitySlider(
                                opacity = wallpaperOpacity,
                                onOpacityChange = onWallpaperOpacityChange,
                                isMetroStyle = false
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            RgbColorPalettePicker(
                                selectedColor = customAccentColor,
                                onColorSelected = onColorSelected,
                                isMetroStyle = false,
                                title = "CUSTOM ACCENT COLOR"
                            )
                        }
                        AppTheme.CUSTOM_COLOR -> {
                            Spacer(modifier = Modifier.height(12.dp))
                            RgbColorPalettePicker(
                                selectedColor = customAccentColor,
                                onColorSelected = onColorSelected,
                                isMetroStyle = false,
                                title = "CUSTOM ACCENT COLOR"
                            )
                        }
                        else -> Unit
                    }
                }
            }

            // 2. Metro (8.1 Purple .. 8.1 Teal, Aqua, Kenji, Custom Background + RGB, Custom Color + RGB)
            item(key = "family_metro") {
                val activeMetroVariantLabel = AppTheme.METRO.availableVariants
                    .find { it.id == metroEffectiveVariant }?.displayName
                    ?: if (metroEffectiveVariant in listOf("cobalt", "crimson", "emerald", "amber", "magenta", "violet")) {
                        "Custom Color"
                    } else {
                        metroEffectiveVariant.replaceFirstChar { it.uppercase() }
                    }
                val metroBackdrop = when {
                    metroEffectiveVariant.equals("aqua", ignoreCase = true) -> ThemeBackdropKind.AQUA
                    metroEffectiveVariant.equals("kenji", ignoreCase = true) -> ThemeBackdropKind.KENJI
                    metroEffectiveVariant.equals("custom_image", ignoreCase = true) -> ThemeBackdropKind.CUSTOM_IMAGE
                    isWin81PatternVariant(metroEffectiveVariant) -> ThemeBackdropKind.WIN81
                    else -> ThemeBackdropKind.NONE
                }
                AppThemeFamilyCard(
                    title = if (isMetroThemeHeader) "metro" else "Metro",
                    subtitle = if (isMetroThemeHeader) activeMetroVariantLabel.lowercase() else activeMetroVariantLabel,
                    isSelected = isMetroSelected,
                    icon = Icons.Default.GridView,
                    iconThemeType = AppTheme.METRO,
                    backdropKind = metroBackdrop,
                    metroVariantId = metroEffectiveVariant,
                    customThemeImagePath = customThemeImagePath,
                    useMetroCardShape = true,
                    onSelect = { onThemeSelected(AppTheme.METRO, lastMetroVariant) }
                ) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "select metro style",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.6.sp,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    val normalizedMetroVar = if (metroEffectiveVariant in listOf("cobalt", "crimson", "emerald", "amber", "magenta", "violet")) {
                        "custom_color"
                    } else {
                        metroEffectiveVariant
                    }
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(AppTheme.METRO.availableVariants, key = { it.id }) { variantOpt ->
                            val isVariantActive = normalizedMetroVar.equals(variantOpt.id, ignoreCase = true)
                            AppleMusicPillChip(
                                selected = isVariantActive,
                                onClick = {
                                    onVariantSelected(variantOpt.id)
                                    if (variantOpt.id == "custom_image" && customThemeImagePath.isNullOrEmpty()) {
                                        photoPickerLauncher.launch("image/*")
                                    }
                                },
                                label = variantOpt.displayName.lowercase(),
                                accentColor = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    if (normalizedMetroVar.equals("custom_image", ignoreCase = true)) {
                        CustomWallpaperPickerContent(
                            customThemeImagePath = customThemeImagePath,
                            isMetroStyle = true,
                            onPickImage = { photoPickerLauncher.launch("image/*") }
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        WallpaperOpacitySlider(
                            opacity = wallpaperOpacity,
                            onOpacityChange = onWallpaperOpacityChange,
                            isMetroStyle = true
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        RgbColorPalettePicker(
                            selectedColor = customAccentColor,
                            onColorSelected = onColorSelected,
                            isMetroStyle = true,
                            title = "CUSTOM ACCENT COLOR"
                        )
                    } else if (normalizedMetroVar.equals("aqua", ignoreCase = true) ||
                        normalizedMetroVar.equals("kenji", ignoreCase = true)
                    ) {
                        Spacer(modifier = Modifier.height(12.dp))
                        WallpaperOpacitySlider(
                            opacity = wallpaperOpacity,
                            onOpacityChange = onWallpaperOpacityChange,
                            isMetroStyle = true
                        )
                    } else if (normalizedMetroVar.equals("custom_color", ignoreCase = true)) {
                        Spacer(modifier = Modifier.height(12.dp))
                        RgbColorPalettePicker(
                            selectedColor = customAccentColor,
                            onColorSelected = onColorSelected,
                            isMetroStyle = true,
                            title = "CUSTOM ACCENT COLOR"
                        )
                    }
                }
            }
        }
    }
}

private enum class ThemeBackdropKind {
    NONE,
    TIME_GRADIENT,
    AQUA,
    KENJI,
    WIN81,
    CUSTOM_IMAGE
}

@Composable
private fun WallpaperOpacitySlider(
    opacity: Float,
    onOpacityChange: (Float) -> Unit,
    isMetroStyle: Boolean
) {
    val useMetroSlider = isMetroStyle || LocalAppTheme.current == AppTheme.METRO
    val cardShape = if (useMetroSlider) RectangleShape else RoundedCornerShape(12.dp)
    val accent = MaterialTheme.colorScheme.primary
    val percent = (opacity.coerceIn(0f, 1f) * 100f).roundToInt()
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(Color.Black.copy(alpha = 0.72f))
            .border(0.8.dp, Color.White.copy(alpha = if (useMetroSlider) 0.24f else 0.14f), cardShape)
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (useMetroSlider) "background opacity" else "Background Opacity",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = Color.White
            )
            Text(
                text = "$percent%",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = accent
            )
        }
        if (useMetroSlider) {
            MetroPhoneSlider(
                value = opacity.coerceIn(0f, 1f),
                onValueChange = { onOpacityChange(it.coerceIn(0f, 1f)) },
                valueRange = 0f..1f,
                accentColor = accent,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(34.dp)
            )
        } else {
            Slider(
                value = opacity.coerceIn(0f, 1f),
                onValueChange = { onOpacityChange(it.coerceIn(0f, 1f)) },
                valueRange = 0f..1f,
                colors = SliderDefaults.colors(
                    thumbColor = accent,
                    activeTrackColor = accent,
                    inactiveTrackColor = Color.White.copy(alpha = 0.20f)
                ),
                modifier = Modifier.height(34.dp)
            )
        }
    }
}

@Composable
private fun CustomWallpaperPickerContent(
    customThemeImagePath: String?,
    isMetroStyle: Boolean,
    onPickImage: () -> Unit
) {
    val cardShape = if (isMetroStyle) RectangleShape else RoundedCornerShape(12.dp)
    val thumbShape = if (isMetroStyle) RectangleShape else RoundedCornerShape(10.dp)
    Spacer(modifier = Modifier.height(14.dp))
    if (!customThemeImagePath.isNullOrEmpty()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(cardShape)
                .background(Color.Black)
                .border(0.8.dp, AppleSettingsHairline, cardShape)
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(thumbShape)
                    .border(1.dp, GlassBorderBrush, thumbShape),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = File(customThemeImagePath),
                    contentDescription = "Selected Background",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isMetroStyle) "wallpaper active" else "Wallpaper Active",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            AppleMusicSecondaryButton(
                onClick = onPickImage,
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(if (isMetroStyle) "change" else "Change", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    } else {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(cardShape)
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.20f))
                .border(1.dp, MaterialTheme.colorScheme.primary, cardShape)
                .clickable(onClick = onPickImage)
                .padding(vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.AddPhotoAlternate,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isMetroStyle) "select wallpaper image" else "Select Wallpaper Image",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

private fun Color.isLight(): Boolean {
    val effectiveLuminance = (0.299f * red + 0.587f * green + 0.114f * blue) * alpha
    return effectiveLuminance >= 0.5f
}

private fun blendColors(base: Color, overlay: Color, amount: Float): Color {
    val factor = amount.coerceIn(0f, 1f)
    val r = base.red + (overlay.red - base.red) * factor
    val g = base.green + (overlay.green - base.green) * factor
    val b = base.blue + (overlay.blue - base.blue) * factor
    return Color(
        red = r.coerceIn(0f, 1f),
        green = g.coerceIn(0f, 1f),
        blue = b.coerceIn(0f, 1f),
        alpha = 1f
    )
}

/**
 * Reusable card for a top-level App Theme family ("Musesick Classic" or "Metro")
 * with smooth live backdrop previews and expandable sub-options when selected.
 */
@Composable
private fun AppThemeFamilyCard(
    title: String,
    subtitle: String,
    isSelected: Boolean,
    icon: ImageVector,
    iconThemeType: AppTheme,
    backdropKind: ThemeBackdropKind,
    metroVariantId: String,
    customThemeImagePath: String?,
    useMetroCardShape: Boolean,
    onSelect: () -> Unit,
    expandedContent: @Composable () -> Unit
) {
    val animationsEnabled = LocalAnimationsEnabled.current
    val haptics = rememberAppHaptics()
    val isAquaBackdrop = isSelected && backdropKind == ThemeBackdropKind.AQUA
    val isKenjiBackdrop = isSelected && backdropKind == ThemeBackdropKind.KENJI
    val isWin81Backdrop = isSelected && backdropKind == ThemeBackdropKind.WIN81
    val isTimeBackdrop = isSelected && backdropKind == ThemeBackdropKind.TIME_GRADIENT
    val isCustomBackdrop = isSelected && backdropKind == ThemeBackdropKind.CUSTOM_IMAGE && !customThemeImagePath.isNullOrEmpty()
    val primaryColor = MaterialTheme.colorScheme.primary

    val targetBorderColor = when {
        isAquaBackdrop -> Color(0xFFE0A82E).copy(alpha = 0.78f)
        isKenjiBackdrop -> Color(0xFFF5B041).copy(alpha = 0.85f)
        isSelected -> primaryColor.copy(alpha = 0.85f)
        else -> AppleSettingsHairline
    }
    val animatedBorderColor by animateColorAsState(
        targetValue = targetBorderColor,
        animationSpec = tween(durationMillis = if (animationsEnabled) 240 else 0),
        label = "theme_card_border"
    )
    val cardBorder = BorderStroke(if (isSelected) 1.2.dp else 0.5.dp, animatedBorderColor)
    val cardShape = if (useMetroCardShape) RectangleShape else RoundedCornerShape(14.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(AppleSettingsCardBg)
            .border(cardBorder, cardShape)
            .animateContentSize(
                animationSpec = if (animationsEnabled) {
                    spring(dampingRatio = 0.88f, stiffness = 420f)
                } else {
                    androidx.compose.animation.core.snap()
                }
            )
            .clickable {
                haptics.perform(AppHapticKind.CLICK)
                onSelect()
            }
    ) {
        AnimatedVisibility(
            visible = isAquaBackdrop,
            enter = fadeIn(tween(if (animationsEnabled) 320 else 0)),
            exit = fadeOut(tween(if (animationsEnabled) 220 else 0)),
            modifier = Modifier.matchParentSize()
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Image(
                    painter = painterResource(id = R.drawable.darugami),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    Color.Black.copy(alpha = 0.88f),
                                    Color.Black.copy(alpha = 0.60f),
                                    Color.Black.copy(alpha = 0.25f)
                                )
                            )
                        )
                )
            }
        }
        AnimatedVisibility(
            visible = isKenjiBackdrop,
            enter = fadeIn(tween(if (animationsEnabled) 320 else 0)),
            exit = fadeOut(tween(if (animationsEnabled) 220 else 0)),
            modifier = Modifier.matchParentSize()
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Image(
                    painter = painterResource(id = R.drawable.kenji_bg),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    Color.Black.copy(alpha = 0.86f),
                                    Color.Black.copy(alpha = 0.56f),
                                    Color.Black.copy(alpha = 0.22f)
                                )
                            )
                        )
                )
            }
        }
        AnimatedVisibility(
            visible = isWin81Backdrop,
            enter = fadeIn(tween(if (animationsEnabled) 320 else 0)),
            exit = fadeOut(tween(if (animationsEnabled) 220 else 0)),
            modifier = Modifier.matchParentSize()
        ) {
            MetroWin81StartBackground(
                variantId = metroVariantId,
                animationsEnabled = animationsEnabled,
                darkScrimAlpha = 0.36f,
                modifier = Modifier.fillMaxSize()
            )
        }
        AnimatedVisibility(
            visible = isTimeBackdrop,
            enter = fadeIn(tween(if (animationsEnabled) 320 else 0)),
            exit = fadeOut(tween(if (animationsEnabled) 220 else 0)),
            modifier = Modifier.matchParentSize()
        ) {
            val colors = TimeThemeHelper.getGradientColors(TimeThemeHelper.getCurrentHour())
            Box(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.linearGradient(colors))
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.72f))
                )
            }
        }
        AnimatedVisibility(
            visible = isCustomBackdrop,
            enter = fadeIn(tween(if (animationsEnabled) 320 else 0)),
            exit = fadeOut(tween(if (animationsEnabled) 220 else 0)),
            modifier = Modifier.matchParentSize()
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                if (!customThemeImagePath.isNullOrEmpty()) {
                    AsyncImage(
                        model = File(customThemeImagePath),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    Color.Black.copy(alpha = 0.86f),
                                    Color.Black.copy(alpha = 0.58f),
                                    Color.Black.copy(alpha = 0.28f)
                                )
                            )
                        )
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                useMetroCardShape -> Color.Black
                                isAquaBackdrop -> Color(0xFFE0A82E).copy(alpha = 0.30f)
                                isKenjiBackdrop -> Color(0xFFF5B041).copy(alpha = 0.30f)
                                isSelected -> primaryColor.copy(alpha = 0.25f)
                                else -> Color.White.copy(alpha = 0.08f)
                            }
                        )
                        .border(
                            if (useMetroCardShape) 1.5.dp else 1.dp,
                            when {
                                useMetroCardShape -> Brush.linearGradient(listOf(Color.White, Color.White))
                                isAquaBackdrop -> Brush.linearGradient(listOf(Color(0xFFE0A82E), Color(0xFFFFF2C2).copy(alpha = 0.65f)))
                                isKenjiBackdrop -> Brush.linearGradient(listOf(Color(0xFFF5B041), Color(0xFFFFF3D1).copy(alpha = 0.70f)))
                                isSelected -> Brush.linearGradient(listOf(primaryColor, Color.White.copy(alpha = 0.50f)))
                                else -> Brush.linearGradient(
                                    listOf(
                                        Color.White.copy(alpha = 0.35f),
                                        Color.White.copy(alpha = 0.10f),
                                        Color.White.copy(alpha = 0.20f)
                                    )
                                )
                            },
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (iconThemeType == AppTheme.AQUA) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_aqua_theme),
                            contentDescription = null,
                            tint = when {
                                useMetroCardShape -> Color.White
                                isSelected -> Color(0xFFE0A82E)
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.size(24.dp)
                        )
                    } else if (iconThemeType == AppTheme.KENJI) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_kenji_theme),
                            contentDescription = null,
                            tint = when {
                                useMetroCardShape -> Color.White
                                isSelected -> Color(0xFFF5B041)
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.size(24.dp)
                        )
                    } else {
                        ThemedIcon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = when {
                                useMetroCardShape -> Color.White
                                isSelected -> primaryColor
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = Color.White
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.68f)
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                AppleMusicRadioIndicator(
                    selected = isSelected,
                    onClick = onSelect,
                    selectedColor = when {
                        isAquaBackdrop -> Color(0xFFE0A82E)
                        isKenjiBackdrop -> Color(0xFFF5B041)
                        else -> primaryColor
                    }
                )
            }

            AnimatedVisibility(
                visible = isSelected,
                enter = if (animationsEnabled) {
                    expandVertically(
                        expandFrom = Alignment.Top,
                        animationSpec = spring(dampingRatio = 0.88f, stiffness = 420f)
                    ) + fadeIn(tween(240))
                } else {
                    androidx.compose.animation.EnterTransition.None
                },
                exit = if (animationsEnabled) {
                    shrinkVertically(
                        shrinkTowards = Alignment.Top,
                        animationSpec = spring(dampingRatio = 0.90f, stiffness = 460f)
                    ) + fadeOut(tween(160))
                } else {
                    androidx.compose.animation.ExitTransition.None
                }
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    expandedContent()
                }
            }
        }
    }
}

private fun getThemeIcon(theme: AppTheme): ImageVector {
    return when (theme) {
        AppTheme.DEFAULT -> Icons.Default.Schedule
        AppTheme.AQUA -> Icons.Default.WaterDrop
        AppTheme.KENJI -> Icons.Default.Pets
        AppTheme.CUSTOM_IMAGE -> Icons.Default.Wallpaper
        AppTheme.CUSTOM_COLOR -> Icons.Default.Palette
        AppTheme.METRO -> Icons.Default.GridView
    }
}

/**
 * Apple Music / iOS Settings UI helper composables
 */
@Composable
private fun AppleSettingsSectionHeader(title: String) {
    Text(
        text = title,
        fontSize = 12.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.5.sp,
        color = AppleSettingsMutedText,
        modifier = Modifier.padding(start = 16.dp, bottom = 6.dp)
    )
}

@Composable
private fun AppleSettingsGroup(
    modifier: Modifier = Modifier,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit
) {
    val isMetro = LocalAppTheme.current == AppTheme.METRO
    val groupShape = if (isMetro) RectangleShape else RoundedCornerShape(14.dp)
    val groupBorder = if (isMetro) Color.White.copy(alpha = 0.24f) else AppleSettingsHairline
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(groupShape)
            .background(AppleSettingsCardBg)
            .border(if (isMetro) 1.dp else 0.5.dp, groupBorder, groupShape),
        content = content
    )
}

@Composable
private fun AppleSettingsInsetDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(start = 58.dp),
        thickness = 0.5.dp,
        color = AppleSettingsHairline
    )
}

@Composable
private fun AppleSettingsRow(
    icon: ImageVector,
    iconBgColor: Color,
    iconTint: Color = Color.White,
    title: String,
    subtitle: String? = null,
    trailingValue: String? = null,
    showChevron: Boolean = true,
    isLoading: Boolean = false,
    onClick: () -> Unit
) {
    val isMetroRow = LocalAppTheme.current == AppTheme.METRO
    val haptics = rememberAppHaptics()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { haptics.trigger(AppHapticKind.CLICK, onClick) }
            .padding(horizontal = 16.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val rowBadgeShape = if (isMetroRow) CircleShape else RoundedCornerShape(7.dp)
        Box(
            modifier = Modifier
                .size(if (isMetroRow) 34.dp else 30.dp)
                .clip(rowBadgeShape)
                .background(if (isMetroRow) Color.Black else iconBgColor)
                .then(
                    if (isMetroRow) Modifier.border(1.5.dp, Color.White, CircleShape)
                    else Modifier
                ),
            contentAlignment = Alignment.Center
        ) {
            ThemedIcon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isMetroRow) Color.White else iconTint,
                modifier = Modifier.size(if (isMetroRow) 17.dp else 18.dp)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Normal,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(1.dp))
                Text(
                    text = subtitle,
                    fontSize = 12.5.sp,
                    color = AppleSettingsMutedText,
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
                color = AppleSettingsMutedText,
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
                tint = AppleSettingsChevronTint,
                modifier = Modifier.size(19.dp)
            )
        }
    }
}

@Composable
private fun AppleSettingsSwitchRow(
    icon: ImageVector,
    iconBgColor: Color,
    iconTint: Color,
    title: String,
    subtitle: String? = null,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val isMetroSwitch = LocalAppTheme.current == AppTheme.METRO
    val haptics = rememberAppHaptics()
    val dynamicAccent = MaterialTheme.colorScheme.primary
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                val nextChecked = !checked
                haptics.perform(if (nextChecked) AppHapticKind.TOGGLE_ON else AppHapticKind.TOGGLE_OFF)
                onCheckedChange(nextChecked)
            }
            .padding(horizontal = 16.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val switchBadgeShape = if (isMetroSwitch) CircleShape else RoundedCornerShape(7.dp)
        Box(
            modifier = Modifier
                .size(if (isMetroSwitch) 34.dp else 30.dp)
                .clip(switchBadgeShape)
                .background(if (isMetroSwitch) Color.Black else iconBgColor)
                .then(
                    if (isMetroSwitch) Modifier.border(1.5.dp, Color.White, CircleShape)
                    else Modifier
                ),
            contentAlignment = Alignment.Center
        ) {
            ThemedIcon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isMetroSwitch) Color.White else iconTint,
                modifier = Modifier.size(if (isMetroSwitch) 17.dp else 18.dp)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Normal,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(1.dp))
                Text(
                    text = subtitle,
                    fontSize = 12.5.sp,
                    color = AppleSettingsMutedText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        if (isMetroSwitch) {
            MetroToggleSwitch(
                checked = checked,
                onCheckedChange = onCheckedChange
            )
        } else {
            val checkedThumbColor = if (dynamicAccent.luminance() > 0.68f) Color(0xFF141418) else Color.White
            Switch(
                checked = checked,
                onCheckedChange = { nextChecked ->
                    haptics.perform(if (nextChecked) AppHapticKind.TOGGLE_ON else AppHapticKind.TOGGLE_OFF)
                    onCheckedChange(nextChecked)
                },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = checkedThumbColor,
                    checkedTrackColor = dynamicAccent,
                    checkedBorderColor = Color.Transparent,
                    uncheckedThumbColor = Color.White,
                    uncheckedTrackColor = Color(0xFF39393D),
                    uncheckedBorderColor = Color.Transparent
                )
            )
        }
    }
}

/**
 * Automatic Sync Sub-Screen:
 * Allows choosing between Daily, Weekly, Monthly, and When I Choose to Sync,
 * with a bottom-centered "Sync Now" button for immediate two-way syncing.
 */
@Composable
fun SettingsAutoSyncScreen(
    selectedInterval: SettingsRepository.AutoSyncInterval,
    isSyncing: Boolean,
    isLoggedIn: Boolean,
    onSelectInterval: (SettingsRepository.AutoSyncInterval) -> Unit,
    onSyncNow: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isMetroSyncHeader = LocalAppTheme.current == AppTheme.METRO
    val syncScreenBg = if (isMetroSyncHeader && MaterialTheme.colorScheme.background == Color.Transparent) {
        Color.Transparent
    } else {
        Color.Black
    }
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(syncScreenBg)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 88.dp)
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = if (isMetroSyncHeader) 20.dp else 16.dp, vertical = if (isMetroSyncHeader) 14.dp else 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                GlassBackButton(onClick = onBack)
                Spacer(modifier = Modifier.width(14.dp))
                Text(
                    text = if (isMetroSyncHeader) "automatic sync" else "Automatic Sync",
                    style = if (isMetroSyncHeader) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.headlineSmall,
                    fontWeight = if (isMetroSyncHeader) FontWeight.Light else FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = if (isMetroSyncHeader) 20.dp else 16.dp),
                verticalArrangement = Arrangement.spacedBy(if (isMetroSyncHeader) 20.dp else 16.dp),
                contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp)
            ) {
                item {
                    Column {
                        AppleSettingsSectionHeader("SYNC FREQUENCY")
                        AppleSettingsGroup {
                            val intervals = SettingsRepository.AutoSyncInterval.values().toList()
                            intervals.forEachIndexed { idx, interval ->
                                val isSelected = selectedInterval == interval
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onSelectInterval(interval) }
                                        .padding(horizontal = 16.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = interval.label,
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Normal,
                                            color = Color.White
                                        )
                                        if (interval.subtitle.isNotBlank()) {
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = interval.subtitle,
                                                fontSize = 12.5.sp,
                                                color = AppleSettingsMutedText
                                            )
                                        }
                                    }
                                    if (isSelected) {
                                        Spacer(modifier = Modifier.width(8.dp))
                                        ThemedIcon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = "Selected",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                if (idx < intervals.lastIndex) {
                                    HorizontalDivider(
                                        modifier = Modifier.padding(start = 16.dp),
                                        thickness = 0.5.dp,
                                        color = AppleSettingsHairline
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Text(
                        text = if (isLoggedIn) {
                            "Any playlists you create or edit in Musesick are automatically reflected on your YouTube Music playlists. Existing local playlists are also uploaded and linked when syncing."
                        } else {
                            "Log in with YouTube Music in Settings to enable two-way playlist syncing."
                        },
                        fontSize = 12.5.sp,
                        color = AppleSettingsMutedText,
                        lineHeight = 17.sp,
                        modifier = Modifier.padding(horizontal = 14.dp)
                    )
                }
            }
        }

        // Bottom-Centered Dynamic Theme "Sync Now" Pill Button
        val syncBtnBg = MaterialTheme.colorScheme.primary
        val syncBtnFg = MaterialTheme.colorScheme.onPrimary
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 24.dp)
                .clip(if (isMetroSyncHeader) RectangleShape else RoundedCornerShape(50))
                .background(syncBtnBg)
                .clickable(
                    enabled = !isSyncing,
                    onClick = onSyncNow
                )
                .padding(horizontal = 36.dp, vertical = 15.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (isSyncing) {
                    MetroCirclingDots(
                        dotColor = Color.White,
                        ringSize = 18.dp,
                        dotRadius = 1.6.dp
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Syncing...",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = syncBtnFg
                    )
                } else {
                    ThemedIcon(
                        imageVector = Icons.Default.Sync,
                        contentDescription = "Sync Now",
                        tint = syncBtnFg,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Sync Now",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = syncBtnFg
                    )
                }
            }
        }
    }
}

@Composable
fun SettingsMetroFontSizesScreen(
    metroFontSizes: MetroFontSizes,
    panoramaSampleTitle: String = "musesick",
    onUpdateMetroFontSizes: (MetroFontSizes) -> Unit,
    onResetMetroFontSizes: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dynamicAccent = MaterialTheme.colorScheme.primary
    val screenBg = if (MaterialTheme.colorScheme.background == Color.Transparent) {
        Color.Transparent
    } else {
        Color.Black
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(screenBg)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            GlassBackButton(onClick = onBack)
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "metro font sizes",
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Light,
                    letterSpacing = (-0.8).sp,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "live sample preview & scale controls",
                    fontSize = 13.sp,
                    color = AppleSettingsMutedText
                )
            }
            if (metroFontSizes != MetroFontSizes.Default) {
                AppleMusicSecondaryButton(
                    onClick = onResetMetroFontSizes,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text("reset", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                }
            }
        }

        // Pinned live sample preview window
        MetroFontSamplePreviewWindow(
            fontSizes = metroFontSizes,
            panoramaSampleTitle = panoramaSampleTitle,
            accentColor = dynamicAccent,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        )

        Spacer(modifier = Modifier.height(14.dp))

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(top = 2.dp, bottom = 32.dp)
        ) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(0.8.dp, Color.White.copy(alpha = 0.22f), RectangleShape)
                        .background(Color.Black.copy(alpha = 0.78f))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    MetroFontSizeSliderRow(
                        label = "Panorama Header",
                        subtitle = "Top app & screen titles",
                        valueSp = metroFontSizes.panoramaSp,
                        valueRange = 28..96,
                        accentColor = dynamicAccent,
                        onValueChange = { onUpdateMetroFontSizes(metroFontSizes.copy(panoramaSp = it)) }
                    )
                    MetroFontSizeSliderRow(
                        label = "Pivot Sub-Options",
                        subtitle = "Horizontal scrolling tabs",
                        valueSp = metroFontSizes.pivotSp,
                        valueRange = 18..84,
                        accentColor = dynamicAccent,
                        onValueChange = { onUpdateMetroFontSizes(metroFontSizes.copy(pivotSp = it)) }
                    )
                    MetroFontSizeSliderRow(
                        label = "Section Headers",
                        subtitle = "Artists, mixes & albums titles",
                        valueSp = metroFontSizes.sectionSp,
                        valueRange = 16..64,
                        accentColor = dynamicAccent,
                        onValueChange = { onUpdateMetroFontSizes(metroFontSizes.copy(sectionSp = it)) }
                    )
                    MetroFontSizeSliderRow(
                        label = "Tile Labels",
                        subtitle = "Live tile text & back captions",
                        valueSp = metroFontSizes.tileSp,
                        valueRange = 11..44,
                        accentColor = dynamicAccent,
                        onValueChange = { onUpdateMetroFontSizes(metroFontSizes.copy(tileSp = it)) }
                    )
                    MetroFontSizeSliderRow(
                        label = "Track Titles",
                        subtitle = "Song rows & queue titles",
                        valueSp = metroFontSizes.listTitleSp,
                        valueRange = 12..44,
                        accentColor = dynamicAccent,
                        onValueChange = { onUpdateMetroFontSizes(metroFontSizes.copy(listTitleSp = it)) }
                    )
                    MetroFontSizeSliderRow(
                        label = "Track Subtitles",
                        subtitle = "Artist & duration labels",
                        valueSp = metroFontSizes.listSubtitleSp,
                        valueRange = 10..32,
                        accentColor = dynamicAccent,
                        onValueChange = { onUpdateMetroFontSizes(metroFontSizes.copy(listSubtitleSp = it)) }
                    )
                    AppleMusicSecondaryButton(
                        onClick = onResetMetroFontSizes,
                        enabled = metroFontSizes != MetroFontSizes.Default,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("reset default font sizes", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }
        }
    }
}

@Composable
private fun MetroFontSamplePreviewWindow(
    fontSizes: MetroFontSizes,
    panoramaSampleTitle: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RectangleShape)
            .background(Color(0xFF060606))
            .border(1.dp, Color.White.copy(alpha = 0.28f), RectangleShape)
            .padding(start = 14.dp, end = 14.dp, top = 10.dp, bottom = 12.dp)
            .clipToBounds()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "SAMPLE WINDOW",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                color = accentColor
            )
            Text(
                text = "live preview",
                fontSize = 11.sp,
                color = Color.White.copy(alpha = 0.55f)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))

        // 1. Panorama Header sample
        Text(
            text = panoramaSampleTitle.lowercase(),
            fontFamily = GoogleSansFontFamily,
            fontSize = fontSizes.panoramaSp.sp,
            fontWeight = FontWeight.Thin,
            letterSpacing = (-1.2).sp,
            color = Color.White,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Visible
        )

        // 2. Pivot Sub-Options sample
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "for you",
                fontFamily = GoogleSansFontFamily,
                fontSize = fontSizes.pivotSp.sp,
                fontWeight = FontWeight.Light,
                color = Color.White,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Visible
            )
            Text(
                text = "playlists",
                fontFamily = GoogleSansFontFamily,
                fontSize = fontSizes.pivotSp.sp,
                fontWeight = FontWeight.Light,
                color = Color.White.copy(alpha = 0.36f),
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Visible
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // 3. Section Header sample
        Text(
            text = "suggested mixes",
            fontFamily = GoogleSansFontFamily,
            fontSize = fontSizes.sectionSp.sp,
            fontWeight = FontWeight.Light,
            letterSpacing = (-0.5).sp,
            color = Color.White,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Visible
        )

        Spacer(modifier = Modifier.height(8.dp))

        // 4. Live Tile + Track Row side-by-side sample
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(96.dp)
                    .height(74.dp)
                    .background(accentColor, RectangleShape)
                    .clipToBounds()
                    .padding(8.dp)
            ) {
                Text(
                    text = "top songs",
                    fontFamily = GoogleSansFontFamily,
                    fontSize = fontSizes.tileSp.sp,
                    fontWeight = FontWeight.Normal,
                    color = Color.White,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Visible,
                    modifier = Modifier.align(Alignment.BottomStart)
                )
            }

            Row(
                modifier = Modifier
                    .weight(1f)
                    .clipToBounds(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(accentColor.copy(alpha = 0.25f), RectangleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.MusicNote,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f).clipToBounds()) {
                    Text(
                        text = "Midnight City",
                        fontFamily = GoogleSansFontFamily,
                        fontSize = fontSizes.listTitleSp.sp,
                        fontWeight = FontWeight.Normal,
                        color = Color.White,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "M83 • 04:03",
                        fontFamily = GoogleSansFontFamily,
                        fontSize = fontSizes.listSubtitleSp.sp,
                        fontWeight = FontWeight.Normal,
                        color = Color.White.copy(alpha = 0.65f),
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun MetroFontSizeSliderRow(
    label: String,
    subtitle: String,
    valueSp: Int,
    valueRange: IntRange,
    accentColor: Color,
    onValueChange: (Int) -> Unit
) {
    val haptics = rememberAppHaptics()
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White
                )
                Text(
                    text = subtitle,
                    fontSize = 11.5.sp,
                    color = AppleSettingsMutedText
                )
            }
            Text(
                text = "${valueSp}sp",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = accentColor
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .border(1.dp, Color.White.copy(alpha = 0.45f), RectangleShape)
                    .clickable(enabled = valueSp > valueRange.first) {
                        haptics.perform(AppHapticKind.TICK)
                        onValueChange((valueSp - 1).coerceIn(valueRange))
                    },
                contentAlignment = Alignment.Center
            ) {
                Text("−", fontSize = 16.sp, color = Color.White)
            }
            MetroPhoneSlider(
                value = valueSp.toFloat(),
                onValueChange = { raw ->
                    val next = kotlin.math.round(raw).toInt().coerceIn(valueRange)
                    if (next != valueSp) {
                        haptics.perform(AppHapticKind.SEGMENT_TICK)
                        onValueChange(next)
                    }
                },
                valueRange = valueRange.first.toFloat()..valueRange.last.toFloat(),
                accentColor = accentColor,
                modifier = Modifier.weight(1f)
            )
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .border(1.dp, Color.White.copy(alpha = 0.45f), RectangleShape)
                    .clickable(enabled = valueSp < valueRange.last) {
                        haptics.perform(AppHapticKind.TICK)
                        onValueChange((valueSp + 1).coerceIn(valueRange))
                    },
                contentAlignment = Alignment.Center
            ) {
                Text("+", fontSize = 16.sp, color = Color.White)
            }
        }
    }
}
