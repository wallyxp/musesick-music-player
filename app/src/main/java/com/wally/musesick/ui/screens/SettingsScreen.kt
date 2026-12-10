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
import androidx.compose.ui.res.painterResource
import com.wally.musesick.R
import com.wally.musesick.ui.components.GlassBackButton
import com.wally.musesick.ui.components.GlassBorderBrush
import com.wally.musesick.ui.components.GlassBorderStroke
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.Android
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Coffee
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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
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
import com.wally.musesick.model.SpotifyAccountInfo
import com.wally.musesick.model.UserProfile
import com.wally.musesick.repository.SettingsRepository
import com.wally.musesick.repository.YtAccountInfo
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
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
    suggestedSongsEnabled: Boolean = true,
    onToggleSuggestedSongs: (Boolean) -> Unit = {},
    onBack: () -> Unit,
    onCheckForUpdates: () -> Unit,
    onOpenAppTheme: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showAccountOptionsDialog by remember { mutableStateOf(false) }

    if (showAccountOptionsDialog && ytAccountInfo != null) {
        AlertDialog(
            onDismissRequest = { showAccountOptionsDialog = false },
            containerColor = Color.Black,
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
                Button(
                    onClick = {
                        showAccountOptionsDialog = false
                        onSyncYtMusic()
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Text("Sync Playlists", fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showAccountOptionsDialog = false
                        onLogoutYtMusic()
                    }
                ) {
                    Text("Log Out", color = Color(0xFFFF453A), fontWeight = FontWeight.Medium)
                }
            }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Top Header (Back button kept intact + Apple Music Settings title)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            GlassBackButton(onClick = onBack)
            Spacer(modifier = Modifier.width(14.dp))
            Text(
                text = "Settings",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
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
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(Color.Black)
                                .border(0.8.dp, AppleSettingsHairline, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            val avatarPath = userProfile.avatarPath
                            if (!avatarPath.isNullOrBlank()) {
                                AsyncImage(
                                    model = File(avatarPath),
                                    contentDescription = userProfile.name,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(CircleShape),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = "Default Profile",
                                    tint = MaterialTheme.colorScheme.primary,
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

                        Icon(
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
                val themeSubtitle = if (appTheme == AppTheme.CUSTOM_COLOR) {
                    val match = AccentColorPresets.find { it.primaryColor == customAccentColor }
                    match?.name ?: "Custom"
                } else if (appTheme.availableVariants.isNotEmpty()) {
                    val variantName = appTheme.availableVariants.find { it.id == appThemeVariant }?.displayName ?: appThemeVariant
                    "${appTheme.displayName} · $variantName"
                } else {
                    appTheme.displayName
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
                            icon = Icons.Default.MusicNote,
                            iconBgColor = dynamicAccent.copy(alpha = 0.16f),
                            iconTint = dynamicAccent,
                            title = "Suggested Songs",
                            subtitle = "Reels-style song discovery feed",
                            checked = suggestedSongsEnabled,
                            onCheckedChange = onToggleSuggestedSongs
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
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            GlassBackButton(onClick = onBack)
            Spacer(modifier = Modifier.width(14.dp))
            Text(
                text = "Musesick Profile & Avatar",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
            contentPadding = PaddingValues(top = 12.dp, bottom = 36.dp)
        ) {
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(84.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF141416))
                            .border(1.dp, AppleSettingsHairline, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        val avatarPath = userProfile.avatarPath
                        if (!avatarPath.isNullOrBlank()) {
                            AsyncImage(
                                model = File(avatarPath),
                                contentDescription = userProfile.name,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = null,
                                tint = dynamicAccent,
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

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Top Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            GlassBackButton(onClick = onBack)
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "App Theme",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "Select appearance style & color palette",
                    fontSize = 13.sp,
                    color = AppleSettingsMutedText
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(top = 8.dp, bottom = 32.dp)
        ) {
            item {
                AppleSettingsSectionHeader("APPEARANCE")
            }

            // All Themes List
            items(AppTheme.values(), key = { it.name }) { theme ->
                val isThemeSelected = currentTheme == theme
                val effectiveVariant = if (isThemeSelected) {
                    if (currentVariant.isNotBlank()) currentVariant else theme.defaultVariant
                } else {
                    theme.defaultVariant
                }

                ThemeCardWithVariants(
                    theme = theme,
                    isSelected = isThemeSelected,
                    selectedVariant = effectiveVariant,
                    icon = getThemeIcon(theme),
                    onSelectTheme = { t, v ->
                        if (t == AppTheme.CUSTOM_IMAGE && customThemeImagePath.isNullOrEmpty()) {
                            photoPickerLauncher.launch("image/*")
                        } else {
                            onThemeSelected(t, v)
                        }
                    },
                    onSelectVariant = { v -> onVariantSelected(v) },
                    customContent = when (theme) {
                        AppTheme.DEFAULT -> {
                            {
                                Spacer(modifier = Modifier.height(14.dp))
                                val currentHour = TimeThemeHelper.getCurrentHour()
                                val period = TimeThemeHelper.getTimePeriodName(currentHour)
                                val colors = TimeThemeHelper.getGradientColors(currentHour)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color.Black)
                                        .border(0.8.dp, AppleSettingsHairline, RoundedCornerShape(12.dp))
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(54.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(
                                                Brush.linearGradient(colors)
                                            )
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
                        }
                        AppTheme.CUSTOM_COLOR -> {
                            {
                                Spacer(modifier = Modifier.height(14.dp))
                                Text(
                                    text = "SELECT ACCENT COLOR",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
                                )

                                LazyVerticalGrid(
                                    columns = GridCells.Fixed(5),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(160.dp),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    items(AccentColorPresets, key = { it.id }) { preset ->
                                        val isColorChosen = preset.primaryColor == customAccentColor
                                        ColorPresetItem(
                                            preset = preset,
                                            isSelected = isColorChosen,
                                            onClick = {
                                                onColorSelected(preset.primaryColor)
                                                onThemeSelected(AppTheme.CUSTOM_COLOR, "")
                                            }
                                        )
                                    }
                                }
                            }
                        }
                        AppTheme.CUSTOM_IMAGE -> {
                            {
                                Spacer(modifier = Modifier.height(14.dp))
                                if (!customThemeImagePath.isNullOrEmpty()) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(Color.Black)
                                            .border(0.8.dp, AppleSettingsHairline, RoundedCornerShape(12.dp))
                                            .padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(54.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .border(1.dp, GlassBorderBrush, RoundedCornerShape(10.dp)),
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
                                                text = "Wallpaper Active",
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }

                                        OutlinedButton(
                                            onClick = { photoPickerLauncher.launch("image/*") },
                                            shape = RoundedCornerShape(20.dp),
                                            border = BorderStroke(1.dp, GlassBorderBrush),
                                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                                        ) {
                                            Text("Change", style = MaterialTheme.typography.labelMedium)
                                        }
                                    }
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.20f))
                                            .border(1.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(12.dp))
                                            .clickable { photoPickerLauncher.launch("image/*") }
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
                                                "Select Wallpaper Image",
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        else -> null
                    }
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
 * Reusable card for themes that includes selectable variant chips when active.
 */
@Composable
private fun ThemeCardWithVariants(
    theme: AppTheme,
    isSelected: Boolean,
    selectedVariant: String,
    icon: ImageVector,
    onSelectTheme: (AppTheme, String) -> Unit,
    onSelectVariant: (String) -> Unit,
    customContent: (@Composable () -> Unit)? = null
) {
    val animationsEnabled = LocalAnimationsEnabled.current
    val isAquaSelected = theme == AppTheme.AQUA && isSelected
    val isKenjiSelected = theme == AppTheme.KENJI && isSelected
    val primaryColor = MaterialTheme.colorScheme.primary

    val targetBorderColor = when {
        isAquaSelected -> Color(0xFFE0A82E).copy(alpha = 0.75f)
        isKenjiSelected -> Color(0xFFF5B041).copy(alpha = 0.85f)
        isSelected -> primaryColor.copy(alpha = 0.85f)
        else -> AppleSettingsHairline
    }
    val animatedBorderColor by animateColorAsState(
        targetValue = targetBorderColor,
        animationSpec = tween(durationMillis = if (animationsEnabled) 240 else 0),
        label = "theme_card_border"
    )
    val cardBorder = BorderStroke(if (isSelected) 1.2.dp else 0.5.dp, animatedBorderColor)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(AppleSettingsCardBg)
            .border(cardBorder, RoundedCornerShape(14.dp))
            .animateContentSize(
                animationSpec = if (animationsEnabled) {
                    spring(dampingRatio = 0.88f, stiffness = 420f)
                } else {
                    androidx.compose.animation.core.snap()
                }
            )
            .clickable {
                onSelectTheme(
                    theme,
                    if (selectedVariant.isNotBlank()) selectedVariant else theme.defaultVariant
                )
            }
    ) {
        // Smoothly crossfade Aqua / Kenji card backdrop when selected
        AnimatedVisibility(
            visible = isAquaSelected,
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
                                    Color.Black.copy(alpha = 0.20f)
                                )
                            )
                        )
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color.Transparent,
                                    Color(0xFF001F3F).copy(alpha = 0.50f)
                                )
                            )
                        )
                )
            }
        }
        AnimatedVisibility(
            visible = isKenjiSelected,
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
                                    Color.Black.copy(alpha = 0.18f)
                                )
                            )
                        )
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color.Transparent,
                                    Color(0xFF3E2208).copy(alpha = 0.45f)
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
                // Glassmorphism Circular Icon Box
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                isAquaSelected -> Color(0xFFE0A82E).copy(alpha = 0.30f)
                                isKenjiSelected -> Color(0xFFF5B041).copy(alpha = 0.30f)
                                isSelected -> primaryColor.copy(alpha = 0.25f)
                                else -> Color.White.copy(alpha = 0.08f)
                            }
                        )
                        .border(
                            1.dp,
                            when {
                                isAquaSelected -> Brush.linearGradient(
                                    listOf(
                                        Color(0xFFE0A82E),
                                        Color(0xFFFFF2C2).copy(alpha = 0.65f)
                                    )
                                )
                                isKenjiSelected -> Brush.linearGradient(
                                    listOf(
                                        Color(0xFFF5B041),
                                        Color(0xFFFFF3D1).copy(alpha = 0.70f)
                                    )
                                )
                                isSelected -> Brush.linearGradient(
                                    listOf(
                                        primaryColor,
                                        Color.White.copy(alpha = 0.50f)
                                    )
                                )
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
                    if (theme == AppTheme.AQUA) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_aqua_theme),
                            contentDescription = null,
                            tint = if (isSelected) {
                                Color(0xFFE0A82E)
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.size(24.dp)
                        )
                    } else if (theme == AppTheme.KENJI) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_kenji_theme),
                            contentDescription = null,
                            tint = if (isSelected) {
                                Color(0xFFF5B041)
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.size(24.dp)
                        )
                    } else {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = if (isSelected) {
                                primaryColor
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = theme.displayName,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = Color.White
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                RadioButton(
                    selected = isSelected,
                    onClick = {
                        onSelectTheme(
                            theme,
                            if (selectedVariant.isNotBlank()) selectedVariant else theme.defaultVariant
                        )
                    },
                    colors = RadioButtonDefaults.colors(
                        selectedColor = when {
                            isAquaSelected -> Color(0xFFE0A82E)
                            isKenjiSelected -> Color(0xFFF5B041)
                            else -> primaryColor
                        },
                        unselectedColor = Color.White.copy(alpha = 0.4f)
                    )
                )
            }

            // Smoothly expand/collapse variants & custom theme controls
            AnimatedVisibility(
                visible = isSelected && theme.availableVariants.isNotEmpty(),
                enter = if (animationsEnabled) {
                    expandVertically(
                        expandFrom = Alignment.Top,
                        animationSpec = spring(dampingRatio = 0.88f, stiffness = 420f)
                    ) + fadeIn(tween(220))
                } else {
                    androidx.compose.animation.EnterTransition.None
                },
                exit = if (animationsEnabled) {
                    shrinkVertically(
                        shrinkTowards = Alignment.Top,
                        animationSpec = spring(dampingRatio = 0.90f, stiffness = 460f)
                    ) + fadeOut(tween(150))
                } else {
                    androidx.compose.animation.ExitTransition.None
                }
            ) {
                Column {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "SELECT PALETTE VARIANT",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp,
                        color = primaryColor,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(theme.availableVariants, key = { it.id }) { variantOpt ->
                            val isVariantActive = (selectedVariant == variantOpt.id) ||
                                    (selectedVariant.isBlank() && variantOpt.id == theme.defaultVariant)
                            FilterChip(
                                selected = isVariantActive,
                                onClick = { onSelectVariant(variantOpt.id) },
                                label = {
                                    Text(
                                        text = variantOpt.displayName,
                                        fontWeight = if (isVariantActive) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = primaryColor,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                )
                            )
                        }
                    }
                }
            }

            AnimatedVisibility(
                visible = isSelected && customContent != null,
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
                    customContent?.invoke()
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
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(AppleSettingsCardBg)
            .border(0.5.dp, AppleSettingsHairline, RoundedCornerShape(14.dp)),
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
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(RoundedCornerShape(7.dp))
                .background(iconBgColor),
            contentAlignment = Alignment.Center
        ) {
            ThemedIcon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(18.dp)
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
            CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                strokeWidth = 2.dp,
                color = MaterialTheme.colorScheme.primary
            )
        } else if (showChevron) {
            Spacer(modifier = Modifier.width(6.dp))
            Icon(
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
    val dynamicAccent = MaterialTheme.colorScheme.primary
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(RoundedCornerShape(7.dp))
                .background(iconBgColor),
            contentAlignment = Alignment.Center
        ) {
            ThemedIcon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(18.dp)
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

        val checkedThumbColor = if (dynamicAccent.luminance() > 0.68f) Color(0xFF141418) else Color.White
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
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

/**
 * Individual circular swatch item for custom accent color picker
 */
@Composable
private fun ColorPresetItem(
    preset: ColorPreset,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .shadow(if (isSelected) 6.dp else 2.dp, CircleShape)
                .clip(CircleShape)
                .background(preset.primaryColor)
                .border(
                    width = if (isSelected) 2.5.dp else 1.dp,
                    brush = if (isSelected) {
                        Brush.linearGradient(
                            listOf(
                                Color.White,
                                Color.White.copy(alpha = 0.7f)
                            )
                        )
                    } else {
                        GlassBorderBrush
                    },
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            if (isSelected) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Selected",
                    tint = if (preset.primaryColor.isLight()) Color.Black else Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = preset.name,
            style = MaterialTheme.typography.labelSmall,
            fontSize = 9.sp,
            textAlign = TextAlign.Center,
            maxLines = 1,
            color = MaterialTheme.colorScheme.onSurface
        )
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
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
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
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                GlassBackButton(onClick = onBack)
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Automatic Sync",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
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
                                        Icon(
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
                .clip(RoundedCornerShape(50))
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
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.5.dp,
                        color = syncBtnFg
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Syncing...",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = syncBtnFg
                    )
                } else {
                    Icon(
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
