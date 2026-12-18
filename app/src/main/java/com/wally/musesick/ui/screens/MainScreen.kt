package com.wally.musesick.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.ui.draw.shadow
import androidx.compose.runtime.derivedStateOf
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import java.io.File
import kotlinx.coroutines.launch
import com.wally.musesick.R
import com.wally.musesick.ui.MusicViewModel
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import com.wally.musesick.model.AppTheme
import com.wally.musesick.model.Playlist
import com.wally.musesick.ui.ScreenState
import com.wally.musesick.ui.components.AddFavoriteArtistSheet
import com.wally.musesick.ui.components.BottomNavigationControlBar
import com.wally.musesick.ui.components.EditPlaylistSheet
import com.wally.musesick.ui.components.ExistingPlaylistSheet
import androidx.compose.runtime.CompositionLocalProvider
import com.wally.musesick.ui.components.GlassmorphicCircleButton
import com.wally.musesick.ui.components.LaunchTypographySplash
import com.wally.musesick.ui.components.LocalAnimationsEnabled
import com.wally.musesick.ui.components.LocalMetroTileEntrance
import com.wally.musesick.ui.components.MetroBootSplashOverlay
import com.wally.musesick.ui.components.MetroTileEntranceState
import com.wally.musesick.ui.theme.GoogleSansFontFamily
import com.wally.musesick.ui.components.LocalAppHazeState
import com.wally.musesick.ui.components.AnimatedAquaBackground
import com.wally.musesick.ui.components.MetroWin81StartBackground
import com.wally.musesick.ui.components.isWin81PatternVariant
import com.wally.musesick.ui.components.frostedGlassBlur
import com.wally.musesick.ui.components.themedGlassBorder
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.haze
import com.wally.musesick.ui.components.AppHapticKind
import com.wally.musesick.ui.components.AppleDropdownMenu
import com.wally.musesick.ui.components.AppleDropdownMenuItem
import com.wally.musesick.ui.components.rememberAppHaptics
import com.wally.musesick.ui.components.LocalLiveTileDurationSec
import com.wally.musesick.ui.components.LocalLiveTilesEnabled
import com.wally.musesick.ui.components.LocalMetroFontSizes
import com.wally.musesick.ui.components.MiniPlayerBar
import com.wally.musesick.ui.components.MetroAppBar
import com.wally.musesick.ui.components.MetroAppBarButton
import com.wally.musesick.ui.components.MetroExpoEase
import com.wally.musesick.ui.components.MetroMiniPlayerStrip
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Shuffle
import com.wally.musesick.ui.components.ForYouFloatingSectionBar
import com.wally.musesick.ui.components.ForYouSection
import com.wally.musesick.ui.components.NewPlaylistSheet
import com.wally.musesick.ui.components.SongActionMenuSheet
import com.wally.musesick.ui.components.NothingFormatBadge
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Person
import com.wally.musesick.ui.components.UpdateDialog
import com.wally.musesick.ui.components.YouTubeLoginDialog
import com.wally.musesick.ui.components.ImportPlaylistDialog
import com.wally.musesick.ui.screens.ArtistOnboardingScreen
import com.wally.musesick.ui.screens.SettingsAppThemeScreen
import com.wally.musesick.ui.screens.SettingsEditProfileScreen
import com.wally.musesick.ui.screens.SettingsScreen
import com.wally.musesick.ui.theme.TimeThemeHelper

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    viewModel: MusicViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    // Playlist export JSON: local file save launcher
    var pendingExportJson by remember { mutableStateOf<String?>(null) }
    var pendingExportTitle by remember { mutableStateOf("playlist") }

    val saveFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
        if (uri != null && pendingExportJson != null) {
            try {
                context.contentResolver.openOutputStream(uri)?.bufferedWriter()?.use {
                    it.write(pendingExportJson!!)
                }
                Toast.makeText(context, "Playlist exported!", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(context, "Export failed: ${e.message}", Toast.LENGTH_SHORT).show()
            }
            pendingExportJson = null
        }
    }

    val haptics = rememberAppHaptics()
    val hasCompletedArtistOnboarding by viewModel.hasCompletedArtistOnboarding.collectAsState()
    val playerStyle by viewModel.playerStyle.collectAsState()
    val appTheme by viewModel.appTheme.collectAsState()
    val appThemeVariant by viewModel.appThemeVariant.collectAsState()
    val playerTheme by viewModel.playerTheme.collectAsState()
    val playerThemeVariant by viewModel.playerThemeVariant.collectAsState()
    val customAccentColor by viewModel.customAccentColor.collectAsState()
    val customThemeImagePath by viewModel.customThemeImagePath.collectAsState()
    val loadingArtistRadioId by viewModel.loadingArtistRadioId.collectAsState()

    val currentScreen by viewModel.currentScreen.collectAsState()
    val selectedTab by viewModel.selectedTab.collectAsState()
    val currentPlayingTrackId by viewModel.currentPlayingTrackId.collectAsState()
    val isCurrentTrackPlaying by viewModel.isCurrentTrackPlaying.collectAsState()
    val hasActiveTrack by viewModel.hasActiveTrack.collectAsState()
    val queue by viewModel.queue.collectAsState()
    val isQueueReorderable by viewModel.isQueueReorderable.collectAsState()
    val isFullPlayerOpen by viewModel.isFullPlayerOpen.collectAsState()
    val lyricsState by viewModel.lyricsState.collectAsState()
    val artists by viewModel.artists.collectAsState()
    val artistSearchQuery by viewModel.artistSearchQuery.collectAsState()
    val artistSearchResults by viewModel.artistSearchResults.collectAsState()
    val isArtistSearching by viewModel.isArtistSearching.collectAsState()

    val searchQuery by viewModel.searchQuery.collectAsState()
    val searchResult by viewModel.searchResult.collectAsState()
    val isSearchLoading by viewModel.isSearchLoading.collectAsState()

    // Artist Detail State
    val selectedArtist by viewModel.selectedArtist.collectAsState()
    val artistAlbums by viewModel.artistAlbums.collectAsState()
    val artistSongs by viewModel.artistSongs.collectAsState()
    val artistTrackListType by viewModel.artistTrackListType.collectAsState()
    val allArtistTracks by viewModel.allArtistTracks.collectAsState()
    val isAllTracksLoading by viewModel.isAllTracksLoading.collectAsState()
    val isArtistLoading by viewModel.isArtistLoading.collectAsState()

    // Album Detail State
    val selectedAlbum by viewModel.selectedAlbum.collectAsState()
    val albumTracks by viewModel.albumTracks.collectAsState()
    val isAlbumLoading by viewModel.isAlbumLoading.collectAsState()

    // Local Tracks State
    val localTracks by viewModel.localTracks.collectAsState()
    val filteredLocalTracks by viewModel.filteredLocalTracks.collectAsState()
    val isLocalLoading by viewModel.isLocalLoading.collectAsState()
    val localFilter by viewModel.localFormatFilter.collectAsState()

    // Playlist State
    val playlists by viewModel.playlists.collectAsState()
    val selectedPlaylist by viewModel.selectedPlaylist.collectAsState()
    var editingPlaylist by remember { mutableStateOf<Playlist?>(null) }

    // For You & Search States
    val recentlyPlayed by viewModel.recentlyPlayed.collectAsState()
    val animatedArtworkUrls by viewModel.animatedArtworkUrls.collectAsState()
    val favoriteArtists by viewModel.favoriteArtists.collectAsState()
    val suggestedPlaylists by viewModel.suggestedPlaylists.collectAsState()
    val exploreGenrePlaylists by viewModel.exploreGenrePlaylists.collectAsState()
    val browseCategoryCovers by viewModel.browseCategoryCovers.collectAsState()
    val suggestedAlbums by viewModel.suggestedAlbums.collectAsState()
    val isLoadingMoreSuggestedAlbums by viewModel.isLoadingMoreSuggestedAlbums.collectAsState()
    val isSuggestedPlaylistsLoading by viewModel.isSuggestedPlaylistsLoading.collectAsState()
    val animationsEnabled by viewModel.animationsEnabled.collectAsState()
    val hapticsEnabled by viewModel.hapticsEnabled.collectAsState()
    val liveTilesEnabled by viewModel.liveTilesEnabled.collectAsState()
    val liveTileDurationSec by viewModel.liveTileDurationSec.collectAsState()
    val metroFontSizes by viewModel.metroFontSizes.collectAsState()
    val panoramaHeaderMode by viewModel.panoramaHeaderMode.collectAsState()
    val panoramaCustomText by viewModel.panoramaCustomText.collectAsState()
    val wallpaperOpacity by viewModel.wallpaperOpacity.collectAsState()
    val wifiAudioQuality by viewModel.wifiAudioQuality.collectAsState()
    val mobileAudioQuality by viewModel.mobileAudioQuality.collectAsState()
    var showLaunchSplash by rememberSaveable { mutableStateOf(animationsEnabled) }
    var metroBootRevealEpoch by rememberSaveable {
        mutableIntStateOf(if (appTheme == AppTheme.METRO && animationsEnabled) 1 else 0)
    }
    var isMetroBootHingeOpen by remember {
        mutableStateOf(!(appTheme == AppTheme.METRO && showLaunchSplash && animationsEnabled))
    }
    LaunchedEffect(animationsEnabled, appTheme) {
        if (!animationsEnabled) {
            if (showLaunchSplash) showLaunchSplash = false
            isMetroBootHingeOpen = true
        } else if (appTheme != AppTheme.METRO) {
            isMetroBootHingeOpen = true
        }
    }
    var topWordmarkBounds by remember { mutableStateOf<Rect?>(null) }
    val recentSearches by viewModel.recentSearches.collectAsState()
    val searchSuggestions by viewModel.searchSuggestions.collectAsState()
    val searchFilter by viewModel.searchFilter.collectAsState()
    var isAddFavoriteArtistSheetOpen by remember { mutableStateOf(false) }

    // Song Context Menu State
    val contextMenuTrack by viewModel.contextMenuTrack.collectAsState()
    val targetTrackForPlaylist by viewModel.targetTrackForPlaylist.collectAsState()
    val isExistingPlaylistSheetOpen by viewModel.isExistingPlaylistSheetOpen.collectAsState()
    val isNewPlaylistSheetOpen by viewModel.isNewPlaylistSheetOpen.collectAsState()

    // YouTube Playlist Import State
    val isImportingYtPlaylist by viewModel.isImportingYtPlaylist.collectAsState()
    val ytPlaylistPreview by viewModel.ytPlaylistPreview.collectAsState()
    val ytPlaylistImportError by viewModel.ytPlaylistImportError.collectAsState()

    // In-App Update State
    val isCheckingUpdate by viewModel.isCheckingUpdate.collectAsState()
    val updateInfo by viewModel.updateInfo.collectAsState()
    val downloadProgress by viewModel.downloadProgress.collectAsState()
    val downloadedApkFile by viewModel.downloadedApkFile.collectAsState()
    val canInstallPackages by viewModel.canInstallPackages.collectAsState()
    val updateToastMessage by viewModel.updateToastMessage.collectAsState()

    // Offline User Profile & Stats State
    val userProfile by viewModel.userProfile.collectAsState()
    val musesickStats by viewModel.musesickStats.collectAsState()
    var isImportPlaylistDialogOpen by remember { mutableStateOf(false) }

    // YouTube Music Account State
    val ytAccountInfo by viewModel.ytAccountInfo.collectAsState()
    val isSyncingYtAccount by viewModel.isSyncingYtAccount.collectAsState()
    val autoSyncInterval by viewModel.autoSyncInterval.collectAsState()
    var isYtLoginDialogOpen by remember { mutableStateOf(false) }

    // Offline & Downloads State
    val isOffline by viewModel.isOffline.collectAsState()
    val totalDownloadStorage by viewModel.totalDownloadStorage.collectAsState()

    LaunchedEffect(updateToastMessage) {
        updateToastMessage?.let { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            viewModel.clearUpdateToast()
        }
    }

    // Two main Home modes toggled via top-left pill: For You (0) & Local (1)
    val isLocalMode = selectedTab == 1
    var selectedForYouSection by remember { mutableStateOf(ForYouSection.SUGGESTED_FOR_YOU) }
    val forYouSwipeProgressState = remember { mutableStateOf<Float?>(null) }

    val isForYouLandedCompletely = currentScreen == ScreenState.HOME && !isLocalMode
    val isLocalLandedCompletely = currentScreen == ScreenState.HOME && isLocalMode

    val suggestedListState = rememberLazyListState()
    val playlistsListState = rememberLazyListState()
    val localListState = rememberLazyListState()

    val localFilePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNotEmpty()) {
            viewModel.onFilesPicked(uris)
        }
    }

    if (!hasCompletedArtistOnboarding) {
        ArtistOnboardingScreen(
            initialArtists = artists,
            searchResults = artistSearchResults,
            isSearching = isArtistSearching,
            onSearchQueryChange = { viewModel.onArtistSearchQueryChanged(it) },
            onConfirmSelection = { selected ->
                viewModel.completeArtistOnboarding(selected)
            }
        )
        return
    }

    BackHandler(enabled = editingPlaylist != null || isFullPlayerOpen || contextMenuTrack != null || isExistingPlaylistSheetOpen || isNewPlaylistSheetOpen || isAddFavoriteArtistSheetOpen || currentScreen != ScreenState.HOME || (currentScreen == ScreenState.HOME && (isLocalMode || selectedForYouSection != ForYouSection.SUGGESTED_FOR_YOU))) {
        when {
            editingPlaylist != null -> editingPlaylist = null
            isAddFavoriteArtistSheetOpen -> isAddFavoriteArtistSheetOpen = false
            contextMenuTrack != null -> viewModel.closeSongMenu()
            isExistingPlaylistSheetOpen -> viewModel.closeExistingPlaylistSheet()
            isNewPlaylistSheetOpen -> viewModel.closeNewPlaylistSheet()
            isFullPlayerOpen -> viewModel.closeFullPlayer()
            currentScreen != ScreenState.HOME -> viewModel.navigateBack()
            currentScreen == ScreenState.HOME && isLocalMode -> viewModel.setTab(0)
            currentScreen == ScreenState.HOME && selectedForYouSection != ForYouSection.SUGGESTED_FOR_YOU -> {
                selectedForYouSection = ForYouSection.SUGGESTED_FOR_YOU
            }
        }
    }

    val currentHour = remember {
        TimeThemeHelper.getCurrentHour()
    }

    val aquaBackgroundDrawableRes = R.drawable.darugami

    // All 4 themes (DEFAULT, AQUA, CUSTOM_IMAGE, CUSTOM_COLOR) use immersive glassmorphic styling
    val isGlassmorphism = true
    val isCustomImage = appTheme == AppTheme.CUSTOM_IMAGE || appTheme == AppTheme.AQUA || appTheme == AppTheme.KENJI || appTheme == AppTheme.DEFAULT
    val isImageBackground = isCustomImage

    val hazeState = remember { HazeState() }

    CompositionLocalProvider(
        LocalAnimationsEnabled provides animationsEnabled,
        LocalLiveTilesEnabled provides liveTilesEnabled,
        LocalLiveTileDurationSec provides liveTileDurationSec,
        LocalMetroFontSizes provides metroFontSizes,
        LocalMetroTileEntrance provides MetroTileEntranceState(
            revealEpoch = if (appTheme == AppTheme.METRO && animationsEnabled) metroBootRevealEpoch else 0,
            isReady = isMetroBootHingeOpen
        )
    ) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF070505))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .haze(state = hazeState)
        ) {
        // Theme wallpaper background layer with fluid crossfade when switching themes or custom image
        Crossfade(
            targetState = Triple(appTheme, appThemeVariant, customThemeImagePath),
            animationSpec = tween(
                durationMillis = if (animationsEnabled) 420 else 0,
                easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
            ),
            label = "theme_wallpaper_crossfade",
            modifier = Modifier.fillMaxSize()
        ) { (activeTheme, activeVariant, activeCustomImagePath) ->
            Box(modifier = Modifier.fillMaxSize()) {
                when (activeTheme) {
                    AppTheme.DEFAULT -> {
                        val defaultGradient = remember(currentHour) {
                            Brush.linearGradient(
                                colors = TimeThemeHelper.getGradientColors(currentHour),
                                start = androidx.compose.ui.geometry.Offset.Zero,
                                end = androidx.compose.ui.geometry.Offset.Infinite
                            )
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(defaultGradient)
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = 0.72f))
                        )
                    }
                    AppTheme.AQUA -> {
                        AnimatedAquaBackground(
                            animationsEnabled = animationsEnabled,
                            wallpaperOpacity = wallpaperOpacity,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    AppTheme.KENJI -> {
                        KenjiThemeImageBackdrop(wallpaperOpacity = wallpaperOpacity)
                    }
                    AppTheme.CUSTOM_IMAGE -> {
                        CustomThemeImageBackdrop(
                            imagePath = activeCustomImagePath,
                            wallpaperOpacity = wallpaperOpacity
                        )
                    }
                    AppTheme.CUSTOM_COLOR -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color(0xFF070505))
                        )
                    }
                    AppTheme.METRO -> {
                        when (activeVariant.lowercase()) {
                            "aqua" -> {
                                AnimatedAquaBackground(
                                    animationsEnabled = animationsEnabled,
                                    wallpaperOpacity = wallpaperOpacity,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            "kenji" -> {
                                KenjiThemeImageBackdrop(wallpaperOpacity = wallpaperOpacity)
                            }
                            "custom_image" -> {
                                CustomThemeImageBackdrop(
                                    imagePath = activeCustomImagePath,
                                    wallpaperOpacity = wallpaperOpacity
                                )
                            }
                            else -> {
                                if (isWin81PatternVariant(activeVariant)) {
                                    MetroWin81StartBackground(
                                        variantId = activeVariant,
                                        animationsEnabled = animationsEnabled,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(Color.Black)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        var isMetroForwardNav by remember { mutableStateOf(true) }
        val turnstileDensity = LocalDensity.current.density
        val metroBootHomeRot by animateFloatAsState(
            targetValue = if (isMetroBootHingeOpen || appTheme != AppTheme.METRO || !animationsEnabled) 0f else 48f,
            animationSpec = tween(durationMillis = if (animationsEnabled) 440 else 0, easing = MetroExpoEase),
            label = "metro_boot_home_rot"
        )
        val metroBootHomeAlpha by animateFloatAsState(
            targetValue = if (isMetroBootHingeOpen || appTheme != AppTheme.METRO || !animationsEnabled) 1f else 0f,
            animationSpec = tween(durationMillis = if (animationsEnabled) 320 else 0, easing = MetroExpoEase),
            label = "metro_boot_home_alpha"
        )
        val metroBootHomeScale by animateFloatAsState(
            targetValue = if (isMetroBootHingeOpen || appTheme != AppTheme.METRO || !animationsEnabled) 1f else 0.94f,
            animationSpec = tween(durationMillis = if (animationsEnabled) 440 else 0, easing = MetroExpoEase),
            label = "metro_boot_home_scale"
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    if (appTheme == AppTheme.METRO && animationsEnabled &&
                        (metroBootHomeAlpha < 0.999f || metroBootHomeRot > 0.01f)
                    ) {
                        cameraDistance = 16f * turnstileDensity
                        transformOrigin = TransformOrigin(0f, 0.5f)
                        rotationY = metroBootHomeRot
                        alpha = metroBootHomeAlpha
                        scaleX = metroBootHomeScale
                        scaleY = metroBootHomeScale
                    }
                }
        ) {
            AnimatedContent(
                targetState = currentScreen,
                transitionSpec = {
                    val ease = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
                    if (!animationsEnabled) {
                        EnterTransition.None togetherWith ExitTransition.None
                    } else if (appTheme == AppTheme.METRO) {
                        isMetroForwardNav = targetState.ordinal >= initialState.ordinal
                        fadeIn(tween(durationMillis = 260, delayMillis = 40, easing = MetroExpoEase)) togetherWith
                            fadeOut(tween(durationMillis = 190, easing = MetroExpoEase))
                    } else if (targetState == ScreenState.SEARCH) {
                        (slideInVertically(
                            initialOffsetY = { (it * 0.25f).toInt() },
                            animationSpec = spring(dampingRatio = 0.86f, stiffness = 620f)
                        ) + fadeIn(tween(140))) togetherWith fadeOut(tween(100))
                    } else if (initialState == ScreenState.SEARCH) {
                        fadeIn(tween(110)) togetherWith (slideOutVertically(
                            targetOffsetY = { (it * 0.25f).toInt() },
                            animationSpec = spring(dampingRatio = 0.90f, stiffness = 620f)
                        ) + fadeOut(tween(120)))
                    } else if (targetState.ordinal > initialState.ordinal) {
                        (slideInHorizontally(
                            initialOffsetX = { (it * 0.28f).toInt() },
                            animationSpec = tween(durationMillis = 260, easing = ease)
                        ) + fadeIn(tween(220, easing = ease))) togetherWith
                            (slideOutHorizontally(
                                targetOffsetX = { -(it * 0.14f).toInt() },
                                animationSpec = tween(durationMillis = 220, easing = ease)
                            ) + fadeOut(tween(150)))
                    } else {
                        (slideInHorizontally(
                            initialOffsetX = { -(it * 0.14f).toInt() },
                            animationSpec = tween(durationMillis = 260, easing = ease)
                        ) + fadeIn(tween(220, easing = ease))) togetherWith
                            (slideOutHorizontally(
                                targetOffsetX = { (it * 0.28f).toInt() },
                                animationSpec = tween(durationMillis = 220, easing = ease)
                            ) + fadeOut(tween(150)))
                    }
                },
                label = "screen_transition"
            ) { screen ->
                val metroTurnstileAngle by transition.animateFloat(
                    transitionSpec = { tween(durationMillis = 320, easing = MetroExpoEase) },
                    label = "metro_turnstile_rot_y"
                ) { state ->
                    when (state) {
                        EnterExitState.PreEnter -> if (isMetroForwardNav) 76f else -76f
                        EnterExitState.Visible -> 0f
                        EnterExitState.PostExit -> if (isMetroForwardNav) -76f else 76f
                    }
                }
                val metroTurnstileScale by transition.animateFloat(
                    transitionSpec = { tween(durationMillis = 320, easing = MetroExpoEase) },
                    label = "metro_turnstile_scale"
                ) { state ->
                    if (state == EnterExitState.Visible) 1f else 0.94f
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            if (appTheme == AppTheme.METRO && animationsEnabled) {
                                cameraDistance = 18f * turnstileDensity
                                transformOrigin = TransformOrigin(0f, 0.5f)
                                rotationY = metroTurnstileAngle
                                scaleX = metroTurnstileScale
                                scaleY = metroTurnstileScale
                            }
                        }
                ) {
                when (screen) {
                    ScreenState.HOME -> {
                        if (appTheme == AppTheme.METRO) {
                            val metroPlaybackState by viewModel.miniPlayerPlaybackState.collectAsState()
                            val resolvedPanoramaTitle = remember(panoramaHeaderMode, panoramaCustomText, userProfile.name, currentHour) {
                                when (panoramaHeaderMode) {
                                    com.wally.musesick.model.PanoramaHeaderMode.BRAND -> "musesick"
                                    com.wally.musesick.model.PanoramaHeaderMode.TIME_GREETING -> TimeThemeHelper.getClaudeGreeting(
                                        hour = TimeThemeHelper.getCurrentHour(),
                                        userName = userProfile.name
                                    )
                                    com.wally.musesick.model.PanoramaHeaderMode.CUSTOM -> panoramaCustomText.trim().ifBlank { "musesick" }
                                }
                            }
                            MetroHomeExperience(
                                panoramaTitle = resolvedPanoramaTitle,
                                isLocalTabSelected = isLocalMode,
                                onSelectLocalTab = { local ->
                                    if (local != isLocalMode) {
                                        viewModel.setTab(if (local) 1 else 0)
                                    }
                                },
                                favoriteArtists = favoriteArtists,
                                playlists = playlists,
                                suggestedPlaylists = suggestedPlaylists,
                                exploreGenrePlaylists = exploreGenrePlaylists,
                                suggestedAlbums = suggestedAlbums,
                                isLoadingMoreSuggestedAlbums = isLoadingMoreSuggestedAlbums,
                                onLoadMoreSuggestedAlbums = { viewModel.loadMoreSuggestedAlbums() },
                                localTracks = localTracks,
                                filteredLocalTracks = filteredLocalTracks,
                                recentlyPlayedTracks = recentlyPlayed,
                                isTrackDownloaded = { viewModel.isSongDownloaded(it) },
                                isLocalLoading = isLocalLoading,
                                selectedLocalFilter = localFilter,
                                onLocalFilterSelect = { viewModel.setLocalFormatFilter(it) },
                                onRefreshLocal = { viewModel.loadLocalTracks() },
                                onPickLocalFiles = {
                                    localFilePicker.launch(arrayOf("audio/*"))
                                },
                                playbackState = metroPlaybackState,
                                isOffline = isOffline,
                                onTogglePlayPause = { viewModel.togglePlayPause() },
                                onNext = { viewModel.nextTrack() },
                                onOpenFullPlayer = { viewModel.openFullPlayer() },
                                onOpenSearch = { viewModel.openSearch() },
                                onOpenSettings = { viewModel.openSettings() },
                                onOpenStats = { viewModel.openMusesickStats() },
                                onOpenRecentlyPlayed = { viewModel.openRecentlyPlayed() },
                                onManageFavoriteArtists = { isAddFavoriteArtistSheetOpen = true },
                                onCreatePlaylistClick = { viewModel.openNewPlaylistSheet() },
                                onImportPlaylistClick = { isImportPlaylistDialogOpen = true },
                                onArtistClick = { viewModel.startArtistRadio(it) },
                                onOpenArtistDetail = { viewModel.selectArtist(it) },
                                loadingArtistRadioId = loadingArtistRadioId,
                                onPlaylistClick = { viewModel.selectPlaylist(it) },
                                onPlayPlaylistDirect = { playlist -> viewModel.playAllFromPlaylist(playlist) },
                                onAlbumClick = { viewModel.selectAlbum(it) },
                                onTrackSelect = { track, list -> viewModel.playTrack(track, list) },
                                onTrackLongClick = { viewModel.openSongMenu(it) }
                            )
                        } else {
                        Box(modifier = Modifier.fillMaxSize()) {
                            // Main toggleable screens: For You <-> Local (swiping inside For You switches sections)
                            AnimatedContent(
                                targetState = isLocalMode,
                                transitionSpec = {
                                    val ease = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
                                    if (!animationsEnabled) {
                                        EnterTransition.None togetherWith ExitTransition.None
                                    } else {
                                        val dir = if (targetState) 1 else -1
                                        (slideInHorizontally(
                                            initialOffsetX = { dir * (it * 0.12f).toInt() },
                                            animationSpec = tween(260, easing = ease)
                                        ) + fadeIn(tween(220, easing = ease))) togetherWith
                                            (slideOutHorizontally(
                                                targetOffsetX = { -dir * (it * 0.08f).toInt() },
                                                animationSpec = tween(200, easing = ease)
                                            ) + fadeOut(tween(150)))
                                    }
                                },
                                label = "home_mode_toggle",
                                modifier = Modifier.fillMaxSize()
                            ) { localActive ->
                                if (!localActive) {
                                    val lovedTrackIds = remember(playlists) {
                                        playlists.find { it.title.equals("Loved Songs", ignoreCase = true) }
                                            ?.tracks?.map { it.id }?.toSet() ?: emptySet()
                                    }
                                    ForYouTab(
                                        suggestedListState = suggestedListState,
                                        playlistsListState = playlistsListState,
                                        favoriteArtists = favoriteArtists,
                                        playlists = playlists,
                                        suggestedPlaylists = suggestedPlaylists,
                                        exploreGenrePlaylists = exploreGenrePlaylists,
                                        suggestedAlbums = suggestedAlbums,
                                        isLoadingMoreSuggestedAlbums = isLoadingMoreSuggestedAlbums,
                                        onLoadMoreSuggestedAlbums = { viewModel.loadMoreSuggestedAlbums() },
                                        isSuggestedPlaylistsLoading = isSuggestedPlaylistsLoading,
                                        selectedSection = selectedForYouSection,
                                        onSectionSelected = { selectedForYouSection = it },
                                        onSwipeProgressChanged = { forYouSwipeProgressState.value = it },
                                        lovedTrackIds = lovedTrackIds,
                                        isOffline = isOffline,
                                        onGoToDownloads = {
                                            viewModel.setTab(1)
                                            viewModel.setLocalFormatFilter("DOWNLOADED")
                                        },
                                        onManageFavoriteArtists = { isAddFavoriteArtistSheetOpen = true },
                                        onCreatePlaylistClick = { viewModel.openNewPlaylistSheet() },
                                        onImportPlaylistClick = { isImportPlaylistDialogOpen = true },
                                        onArtistClick = { viewModel.startArtistRadio(it) },
                                        loadingArtistRadioId = loadingArtistRadioId,
                                        onPlaylistClick = { viewModel.selectPlaylist(it) },
                                        onPlayPlaylistDirect = { playlist -> viewModel.playAllFromPlaylist(playlist) },
                                        onAddPlaylistToLibrary = { playlist ->
                                            viewModel.addSuggestedPlaylistToLibrary(playlist) { added ->
                                                val msg = if (added) "Added \"${playlist.title}\" to library" else "Already in library"
                                                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                            }
                                        },
                                        onAlbumClick = { viewModel.selectAlbum(it) },
                                        onPlayAlbum = { viewModel.playAlbum(it) },
                                        onShareAlbum = { album ->
                                            val targetId = album.browseId ?: album.id
                                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                                type = "text/plain"
                                                putExtra(
                                                    Intent.EXTRA_TEXT,
                                                    "Listening to ${album.title} by ${album.artist} https://music.youtube.com/browse/$targetId"
                                                )
                                            }
                                            context.startActivity(Intent.createChooser(sendIntent, null))
                                        },
                                        onSongClick = { track, list -> viewModel.playTrack(track, list) },
                                        onSongLongClick = { viewModel.openSongMenu(it) },
                                        onToggleLove = { viewModel.toggleLoveTrack(it) },
                                        onShareTrack = { track ->
                                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                                type = "text/plain"
                                                if (track.isLocal) {
                                                    putExtra(Intent.EXTRA_TEXT, "Listening to ${track.title} by ${track.artist}")
                                                } else {
                                                    putExtra(Intent.EXTRA_TEXT, "https://music.youtube.com/watch?v=${track.id}")
                                                }
                                            }
                                            context.startActivity(Intent.createChooser(sendIntent, null))
                                        },
                                        onAddTrackToPlaylist = { viewModel.openExistingPlaylistSheet(it) }
                                    )
                                } else {
                                    LocalTab(
                                        listState = localListState,
                                        allTracks = localTracks,
                                        filteredTracks = filteredLocalTracks,
                                        isLoading = isLocalLoading,
                                        selectedFilter = localFilter,
                                        playingTrackId = currentPlayingTrackId,
                                        isPlaying = isCurrentTrackPlaying,
                                        isTrackDownloaded = { viewModel.isSongDownloaded(it) },
                                        totalDownloadStorage = totalDownloadStorage,
                                        onFilterSelect = { viewModel.setLocalFormatFilter(it) },
                                        onRefresh = { viewModel.loadLocalTracks() },
                                        onFilesPicked = { viewModel.onFilesPicked(it) },
                                        onTrackSelect = { track, list -> viewModel.playTrack(track, list) },
                                        onTrackLongClick = { viewModel.openSongMenu(it) }
                                    )
                                }
                            }
                        }
                        }
                    }
                    ScreenState.ARTIST_DETAIL -> {
                        selectedArtist?.let { artist ->
                            ArtistDetailScreen(
                                artist = artist,
                                albums = artistAlbums,
                                songs = artistSongs,
                                isLoading = isArtistLoading,
                                playingTrackId = currentPlayingTrackId,
                                isPlaying = isCurrentTrackPlaying,
                                onBack = { viewModel.navigateBack() },
                                onAlbumClick = { viewModel.selectAlbum(it) },
                                onSongClick = { track, list -> viewModel.playTrack(track, list) },
                                onSongLongClick = { viewModel.openSongMenu(it) },
                                onSeeMoreSongs = { viewModel.openArtistSongsList() },
                                onPlay = { viewModel.playArtist(artist, shuffle = false) },
                                onShufflePlay = { viewModel.playArtist(artist, shuffle = true) },
                                isFavorite = favoriteArtists.any { it.id == artist.id },
                                onToggleFavorite = { viewModel.toggleFavoriteArtist(artist) },
                                onBottomReachedChanged = {}
                            )
                        }
                    }
                    ScreenState.ALBUM_DETAIL -> {
                        selectedAlbum?.let { album ->
                            AlbumDetailScreen(
                                album = album,
                                tracks = albumTracks,
                                isLoading = isAlbumLoading,
                                playingTrackId = currentPlayingTrackId,
                                isPlaying = isCurrentTrackPlaying,
                                onBack = { viewModel.navigateBack() },
                                onTrackClick = { track, list -> viewModel.playTrack(track, list) },
                                onTrackLongClick = { viewModel.openSongMenu(it) },
                                onBottomReachedChanged = {}
                            )
                        }
                    }
                    ScreenState.PLAYLIST_DETAIL -> {
                        selectedPlaylist?.let { playlist ->
                            PlaylistDetailScreen(
                                playlist = playlist,
                                playingTrackId = currentPlayingTrackId,
                                onBack = { viewModel.navigateBack() },
                                onTrackClick = { track, _ -> viewModel.playPlaylistTrack(playlist, track) },
                                onTrackLongClick = { viewModel.openSongMenu(it) },
                                onPlayAll = { _ -> viewModel.playAllFromPlaylist(playlist) },
                                onShuffleAll = { _ -> viewModel.shuffleAllFromPlaylist(playlist) },
                                onRemoveTrack = { track -> viewModel.removeTrackFromPlaylist(playlist.id, track.id) },
                                onDeletePlaylist = { viewModel.deletePlaylist(playlist.id) },
                                onExportLocally = {
                                    val json = viewModel.exportPlaylistAsJson(playlist)
                                    pendingExportJson = json
                                    pendingExportTitle = playlist.title
                                    saveFileLauncher.launch("${playlist.title}.json")
                                },
                                onExportShare = {
                                    val json = viewModel.exportPlaylistAsJson(playlist)
                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "application/json"
                                        putExtra(Intent.EXTRA_TEXT, json)
                                        putExtra(Intent.EXTRA_SUBJECT, "Musesick Playlist: ${playlist.title}")
                                    }
                                    context.startActivity(Intent.createChooser(shareIntent, "Share playlist via..."))
                                },
                                onReorderTracks = { from, to ->
                                    viewModel.reorderTracksInPlaylist(playlist.id, from, to)
                                },
                                onUpdateTracks = { newTracks ->
                                    viewModel.updatePlaylistTracks(playlist.id, newTracks)
                                },
                                isTrackDownloaded = { viewModel.isSongDownloaded(it.id) },
                                onEditPlaylist = {
                                    editingPlaylist = playlist
                                },
                                isInLibrary = playlists.any { it.title.equals(playlist.title, ignoreCase = true) },
                                onAddToLibrary = {
                                    viewModel.addSuggestedPlaylistToLibrary(playlist) { added ->
                                        val msg = if (added) "Added \"${playlist.title}\" to library" else "Already in library"
                                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                    }
                                },
                                onBottomReachedChanged = {}
                            )
                        }
                    }
                    ScreenState.ARTIST_MANAGER -> {
                        ArtistSearchScreen(
                            artists = artists,
                            searchQuery = artistSearchQuery,
                            searchResults = artistSearchResults,
                            isSearching = isArtistSearching,
                            onSearchQueryChange = { viewModel.onArtistSearchQueryChanged(it) },
                            onAddArtist = { artist ->
                                viewModel.addArtist(artist)
                                Toast.makeText(context, "Added ${artist.name} to Home", Toast.LENGTH_SHORT).show()
                            },
                            onRemoveArtist = { artist ->
                                viewModel.removeArtist(artist)
                                Toast.makeText(context, "Removed ${artist.name}", Toast.LENGTH_SHORT).show()
                            },
                            onToggleVisibility = { artist -> viewModel.toggleArtistVisibility(artist) },
                            onResetDefaults = {
                                viewModel.resetArtistsToDefault()
                                Toast.makeText(context, "Restored default artists", Toast.LENGTH_SHORT).show()
                            },
                            onBack = { viewModel.closeArtistManager() }
                        )
                    }
                    ScreenState.ARTIST_TRACK_LIST -> {
                        selectedArtist?.let { artist ->
                            ArtistTrackListScreen(
                                artist = artist,
                                trackListType = artistTrackListType,
                                tracks = allArtistTracks,
                                isLoading = isAllTracksLoading,
                                playingTrackId = currentPlayingTrackId,
                                isPlaying = isCurrentTrackPlaying,
                                onBack = { viewModel.navigateBack() },
                                onTrackClick = { track, list -> viewModel.playTrack(track, list) },
                                onTrackLongClick = { viewModel.openSongMenu(it) },
                                onPlayAll = { tracks -> viewModel.playAll(tracks) },
                                onShuffleAll = { tracks -> viewModel.shuffleAll(tracks) },
                                isTrackDownloaded = { viewModel.isSongDownloaded(it) },
                                onBottomReachedChanged = {}
                            )
                        }
                    }
                    ScreenState.SEARCH -> {
                        SearchScreen(
                            searchQuery = searchQuery,
                            searchResult = searchResult,
                            searchSuggestions = searchSuggestions,
                            selectedFilter = searchFilter,
                            recentSearches = recentSearches,
                            exploreGenrePlaylists = exploreGenrePlaylists,
                            browseCategoryCovers = browseCategoryCovers,
                            isLoading = isSearchLoading,
                            playingTrackId = currentPlayingTrackId,
                            isPlaying = isCurrentTrackPlaying,
                            onSearchQueryChange = { viewModel.onSearchQueryChanged(it) },
                            onSubmitSearch = { viewModel.submitSearchQuery(it) },
                            onFilterSelected = { viewModel.onSearchFilterSelected(it) },
                            onRecordRecentArtist = { viewModel.addRecentArtist(it) },
                            onRecordRecentAlbum = { viewModel.addRecentAlbum(it) },
                            onRecordRecentTrack = { viewModel.addRecentTrack(it) },
                            onRecordRecentPlaylist = { viewModel.addRecentPlaylist(it) },
                            onRemoveRecentSearch = { viewModel.removeRecentSearch(it) },
                            onClearRecentSearches = { viewModel.clearRecentSearches() },
                            onArtistClick = { viewModel.selectArtist(it) },
                            onAlbumClick = { viewModel.selectAlbum(it) },
                            onPlaylistClick = { viewModel.selectPlaylist(it) },
                            onSongClick = { track, list -> viewModel.playTrack(track, list) },
                            onSongLongClick = { viewModel.openSongMenu(it) },
                            onBack = { viewModel.navigateBack() },
                            isTrackDownloaded = { viewModel.isSongDownloaded(it) },
                            appTheme = appTheme
                        )
                    }
                    ScreenState.RECENTLY_PLAYED -> {
                        RecentlyPlayedScreen(
                            tracks = recentlyPlayed,
                            playingTrackId = currentPlayingTrackId,
                            isPlaying = isCurrentTrackPlaying,
                            onBack = { viewModel.navigateBack() },
                            onTrackClick = { track, list -> viewModel.playTrack(track, list) },
                            onTrackLongClick = { viewModel.openSongMenu(it) },
                            onPlayAll = { tracks -> viewModel.playAll(tracks) },
                            onShuffleAll = { tracks -> viewModel.shuffleAll(tracks) },
                            onClearAll = {
                                viewModel.clearRecentlyPlayed()
                                Toast.makeText(context, "Recently played cleared", Toast.LENGTH_SHORT).show()
                            },
                            appTheme = appTheme,
                            onBottomReachedChanged = {}
                        )
                    }
                    ScreenState.SETTINGS -> {
                        SettingsScreen(
                            currentVersion = viewModel.currentAppVersion,
                            appTheme = appTheme,
                            appThemeVariant = appThemeVariant,
                            customAccentColor = customAccentColor,
                            isCheckingUpdate = isCheckingUpdate,
                            userProfile = userProfile,
                            onOpenProfileMenu = { viewModel.openProfileMenu() },
                            ytAccountInfo = ytAccountInfo,
                            isSyncingYtAccount = isSyncingYtAccount,
                            autoSyncInterval = autoSyncInterval,
                            onLoginYtMusic = { isYtLoginDialogOpen = true },
                            onSyncYtMusic = { viewModel.refreshYtAccountAndPlaylists(silent = false) },
                            onLogoutYtMusic = { viewModel.logoutYtMusic() },
                            onOpenAutoSync = { viewModel.openAutoSyncSettings() },
                            animationsEnabled = animationsEnabled,
                            onToggleAnimations = { viewModel.setAnimationsEnabled(it) },
                            hapticsEnabled = hapticsEnabled,
                            onToggleHaptics = { viewModel.setHapticsEnabled(it) },
                            liveTilesEnabled = liveTilesEnabled,
                            onToggleLiveTiles = { viewModel.setLiveTilesEnabled(it) },
                            liveTileDurationSec = liveTileDurationSec,
                            onSelectLiveTileDurationSec = { viewModel.setLiveTileDurationSec(it) },
                            metroFontSizes = metroFontSizes,
                            onOpenMetroFontSizes = { viewModel.openMetroFontSizesSettings() },
                            panoramaHeaderMode = panoramaHeaderMode,
                            onSelectPanoramaHeaderMode = { viewModel.setPanoramaHeaderMode(it) },
                            panoramaCustomText = panoramaCustomText,
                            onChangePanoramaCustomText = { viewModel.setPanoramaCustomText(it) },
                            userDisplayName = userProfile.name,
                            wifiAudioQuality = wifiAudioQuality,
                            mobileAudioQuality = mobileAudioQuality,
                            onSelectWifiAudioQuality = { viewModel.setWifiAudioQuality(it) },
                            onSelectMobileAudioQuality = { viewModel.setMobileAudioQuality(it) },
                            onBack = { viewModel.navigateBack() },
                            onCheckForUpdates = { viewModel.checkForUpdates(manual = true) },
                            onOpenAppTheme = { viewModel.openAppThemeSettings() }
                        )
                    }
                    ScreenState.SETTINGS_AUTO_SYNC -> {
                        SettingsAutoSyncScreen(
                            selectedInterval = autoSyncInterval,
                            isSyncing = isSyncingYtAccount,
                            isLoggedIn = ytAccountInfo != null,
                            onSelectInterval = { viewModel.setAutoSyncInterval(it) },
                            onSyncNow = {
                                if (ytAccountInfo != null) {
                                    viewModel.refreshYtAccountAndPlaylists(silent = false)
                                } else {
                                    isYtLoginDialogOpen = true
                                }
                            },
                            onBack = { viewModel.navigateBack() }
                        )
                    }
                    ScreenState.SETTINGS_APP_THEME -> {
                        SettingsAppThemeScreen(
                            currentTheme = appTheme,
                            currentVariant = appThemeVariant,
                            customAccentColor = customAccentColor,
                            customThemeImagePath = customThemeImagePath,
                            wallpaperOpacity = wallpaperOpacity,
                            onWallpaperOpacityChange = { viewModel.setWallpaperOpacity(it) },
                            onThemeSelected = { theme, variant -> viewModel.setAppTheme(theme, variant) },
                            onVariantSelected = { viewModel.setAppThemeVariant(it) },
                            onColorSelected = { viewModel.setCustomAccentColor(it) },
                            onSelectCustomImage = { viewModel.setCustomThemeImage(it) },
                            onBack = { viewModel.navigateBack() }
                        )
                    }
                    ScreenState.SETTINGS_METRO_FONTS -> {
                        val resolvedPreviewPanorama = remember(panoramaHeaderMode, panoramaCustomText, userProfile.name, currentHour) {
                            when (panoramaHeaderMode) {
                                com.wally.musesick.model.PanoramaHeaderMode.BRAND -> "musesick"
                                com.wally.musesick.model.PanoramaHeaderMode.TIME_GREETING -> TimeThemeHelper.getClaudeGreeting(
                                    hour = TimeThemeHelper.getCurrentHour(),
                                    userName = userProfile.name
                                )
                                com.wally.musesick.model.PanoramaHeaderMode.CUSTOM -> panoramaCustomText.trim().ifBlank { "musesick" }
                            }
                        }
                        SettingsMetroFontSizesScreen(
                            metroFontSizes = metroFontSizes,
                            panoramaSampleTitle = resolvedPreviewPanorama,
                            onUpdateMetroFontSizes = { viewModel.updateMetroFontSizes(it) },
                            onResetMetroFontSizes = { viewModel.resetMetroFontSizes() },
                            onBack = { viewModel.navigateBack() }
                        )
                    }
                    ScreenState.SETTINGS_PROFILE_MENU -> {
                        SettingsProfileMenuScreen(
                            userProfile = userProfile,
                            onOpenEditProfile = { viewModel.openEditProfile() },
                            onOpenMusesickStats = { viewModel.openMusesickStats() },
                            onBack = { viewModel.navigateBack() }
                        )
                    }
                    ScreenState.SETTINGS_EDIT_PROFILE -> {
                        SettingsEditProfileScreen(
                            currentProfile = userProfile,
                            onSaveProfile = { name, avatarUri, removeAvatar ->
                                viewModel.updateUserProfile(name, avatarUri, removeAvatar)
                            },
                            onBack = { viewModel.navigateBack() }
                        )
                    }
                    ScreenState.SETTINGS_STATS -> {
                        val statsLovedIds = remember(playlists) {
                            playlists.find { it.title.equals("Loved Songs", ignoreCase = true) }
                                ?.tracks?.map { it.id }?.toSet() ?: emptySet()
                        }
                        MusesickStatsScreen(
                            stats = musesickStats,
                            userProfile = userProfile,
                            lovedTrackIds = statsLovedIds,
                            onSelectYear = { viewModel.selectStatsYear(it) },
                            onSelectMonth = { viewModel.selectStatsMonth(it) },
                            onArtistClick = { viewModel.selectArtist(it) },
                            onTrackClick = { track, queue -> viewModel.playTrack(track, queue) },
                            onTrackLongClick = { viewModel.openSongMenu(it) },
                            onClearStats = { viewModel.clearListeningStats() },
                            onBack = { viewModel.navigateBack() }
                        )
                    }
                }
                }
            }
        }
        }

        CompositionLocalProvider(LocalAppHazeState provides hazeState) {
        Box(modifier = Modifier.fillMaxSize()) {
            val isAccountsOrSettings = currentScreen == ScreenState.SETTINGS ||
                    currentScreen == ScreenState.SETTINGS_APP_THEME ||
                    currentScreen == ScreenState.SETTINGS_METRO_FONTS ||
                    currentScreen == ScreenState.SETTINGS_AUTO_SYNC ||
                    currentScreen == ScreenState.SETTINGS_PROFILE_MENU ||
                    currentScreen == ScreenState.SETTINGS_EDIT_PROFILE ||
                    currentScreen == ScreenState.SETTINGS_STATS
            val showBottomBar = currentScreen != ScreenState.SEARCH && !isFullPlayerOpen && !isAccountsOrSettings && !isNewPlaylistSheetOpen
            AnimatedVisibility(
                visible = showBottomBar,
                enter = slideInVertically(
                    initialOffsetY = { it },
                    animationSpec = spring(dampingRatio = 0.84f, stiffness = 420f)
                ) + fadeIn(animationSpec = tween(160)),
                exit = slideOutVertically(
                    targetOffsetY = { it },
                    animationSpec = spring(dampingRatio = 0.88f, stiffness = 420f)
                ) + fadeOut(animationSpec = tween(140)),
                modifier = Modifier.align(Alignment.BottomCenter)
            ) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    // Subtle ambient bottom black gradient behind floating controls
                    if (appTheme != AppTheme.METRO) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(150.dp)
                                .background(
                                    Brush.verticalGradient(
                                        0.0f to Color.Transparent,
                                        0.55f to Color.Black.copy(alpha = 0.28f),
                                        1.0f to Color.Black.copy(alpha = 0.58f)
                                    )
                                )
                        )
                    }

                    Column(
                        modifier = if (appTheme == AppTheme.METRO) {
                            Modifier.fillMaxWidth()
                        } else {
                            Modifier
                                .fillMaxWidth()
                                .navigationBarsPadding()
                        },
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.BottomCenter
                        ) {
                            val floatingBarBottomPadding = 10.dp

                            // For You Tab: Floating Frosted Section Bar above Mini Player
                            androidx.compose.animation.AnimatedVisibility(
                                visible = appTheme != AppTheme.METRO && isForYouLandedCompletely,
                                enter = slideInVertically(
                                    initialOffsetY = { it },
                                    animationSpec = spring(dampingRatio = 0.84f, stiffness = 420f)
                                ) + fadeIn(tween(200)),
                                exit = slideOutVertically(
                                    targetOffsetY = { it },
                                    animationSpec = spring(dampingRatio = 0.90f, stiffness = 500f)
                                ) + fadeOut(tween(140))
                            ) {
                                ForYouFloatingSectionBar(
                                    selectedSection = selectedForYouSection,
                                    onSectionSelected = { selectedForYouSection = it },
                                    swipeProgressProvider = { forYouSwipeProgressState.value },
                                    isGlassmorphism = isGlassmorphism,
                                    modifier = Modifier.padding(bottom = floatingBarBottomPadding)
                                )
                            }

                            // Local Tab (Page 2): 4 Glassmorphism Circular Buttons (Downloaded, Device, Open, Refresh)
                            androidx.compose.animation.AnimatedVisibility(
                                visible = appTheme != AppTheme.METRO && isLocalLandedCompletely,
                                enter = slideInVertically(
                                    initialOffsetY = { it },
                                    animationSpec = spring(dampingRatio = 0.84f, stiffness = 420f)
                                ) + fadeIn(tween(200)),
                                exit = slideOutVertically(
                                    targetOffsetY = { it },
                                    animationSpec = spring(dampingRatio = 0.90f, stiffness = 500f)
                                ) + fadeOut(tween(140))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 16.dp, end = 16.dp, bottom = 10.dp),
                                    horizontalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterHorizontally),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val isDownloadedActive = localFilter == "DOWNLOADED"
                                    val isDeviceActive = localFilter != "DOWNLOADED"
                                    val localBtnSize = 54.dp

                                    // 1. Downloaded
                                    GlassmorphicCircleButton(
                                        icon = Icons.Default.Download,
                                        onClick = { viewModel.setLocalFormatFilter("DOWNLOADED") },
                                        size = localBtnSize,
                                        iconSize = 25.dp,
                                        isSelected = isDownloadedActive,
                                        tint = if (isDownloadedActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primary.copy(alpha = 0.65f),
                                        contentDescription = "Downloaded",
                                        isGlassmorphism = isGlassmorphism
                                    )

                                    // 2. Device (Phone icon)
                                    GlassmorphicCircleButton(
                                        icon = Icons.Default.PhoneAndroid,
                                        onClick = { viewModel.setLocalFormatFilter("DEVICE") },
                                        size = localBtnSize,
                                        iconSize = 25.dp,
                                        isSelected = isDeviceActive,
                                        tint = if (isDeviceActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primary.copy(alpha = 0.65f),
                                        contentDescription = "Device",
                                        isGlassmorphism = isGlassmorphism
                                    )

                                    // 3. Open (Plus icon)
                                    GlassmorphicCircleButton(
                                        icon = Icons.Default.Add,
                                        onClick = {
                                            localFilePicker.launch(arrayOf("audio/*", "audio/mpeg", "audio/mp4", "audio/flac"))
                                        },
                                        size = localBtnSize,
                                        iconSize = 27.dp,
                                        contentDescription = "Open Audio Files",
                                        isGlassmorphism = isGlassmorphism
                                    )

                                    // 4. Refresh (Refresh icon)
                                    GlassmorphicCircleButton(
                                        icon = Icons.Default.Refresh,
                                        onClick = { viewModel.loadLocalTracks() },
                                        size = localBtnSize,
                                        iconSize = 25.dp,
                                        contentDescription = "Refresh",
                                        isGlassmorphism = isGlassmorphism
                                    )
                                }
                            }

                            // Detail Screens (Album, Artist, Playlist): Floating Shuffle & Play Buttons above search bar
                            val isDetailScreenWithPlayback = appTheme != AppTheme.METRO && (
                                    currentScreen == ScreenState.ALBUM_DETAIL ||
                                    currentScreen == ScreenState.ARTIST_DETAIL ||
                                    currentScreen == ScreenState.PLAYLIST_DETAIL
                            )

                            androidx.compose.animation.AnimatedVisibility(
                                visible = isDetailScreenWithPlayback,
                                enter = slideInVertically(
                                    initialOffsetY = { it },
                                    animationSpec = spring(dampingRatio = 0.84f, stiffness = 420f)
                                ) + fadeIn(tween(200)),
                                exit = slideOutVertically(
                                    targetOffsetY = { it },
                                    animationSpec = spring(dampingRatio = 0.90f, stiffness = 500f)
                                ) + fadeOut(tween(140))
                            ) {
                                val hasTracks: Boolean
                                val isPlayingThis: Boolean
                                val onShuffleClick: () -> Unit
                                val onPlayClick: () -> Unit

                                when (currentScreen) {
                                    ScreenState.ALBUM_DETAIL -> {
                                        hasTracks = albumTracks.isNotEmpty()
                                        isPlayingThis = isCurrentTrackPlaying && albumTracks.any { it.id == currentPlayingTrackId }
                                        onShuffleClick = { viewModel.shuffleAll(albumTracks) }
                                        onPlayClick = {
                                            if (isPlayingThis) viewModel.togglePlayPause()
                                            else viewModel.playAll(albumTracks)
                                        }
                                    }
                                    ScreenState.ARTIST_DETAIL -> {
                                        hasTracks = artistSongs.isNotEmpty()
                                        isPlayingThis = isCurrentTrackPlaying && artistSongs.any { it.id == currentPlayingTrackId }
                                        onShuffleClick = { selectedArtist?.let { viewModel.playArtist(it, shuffle = true) } }
                                        onPlayClick = {
                                            if (isPlayingThis) viewModel.togglePlayPause()
                                            else selectedArtist?.let { viewModel.playArtist(it, shuffle = false) }
                                        }
                                    }
                                    ScreenState.PLAYLIST_DETAIL -> {
                                        val tracks = selectedPlaylist?.tracks ?: emptyList()
                                        hasTracks = tracks.isNotEmpty()
                                        isPlayingThis = isCurrentTrackPlaying && tracks.any { it.id == currentPlayingTrackId }
                                        onShuffleClick = { selectedPlaylist?.let { viewModel.shuffleAllFromPlaylist(it) } }
                                        onPlayClick = {
                                            if (isPlayingThis) viewModel.togglePlayPause()
                                            else selectedPlaylist?.let { viewModel.playAllFromPlaylist(it) }
                                        }
                                    }
                                    else -> {
                                        hasTracks = false
                                        isPlayingThis = false
                                        onShuffleClick = {}
                                        onPlayClick = {}
                                    }
                                }

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 10.dp),
                                    horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val buttonSize = 56.dp
                                    val iconSize = 26.dp

                                    // Circular Glassmorphism Shuffle Button
                                    GlassmorphicCircleButton(
                                        icon = Icons.Default.Shuffle,
                                        onClick = onShuffleClick,
                                        size = buttonSize,
                                        iconSize = iconSize,
                                        enabled = hasTracks,
                                        contentDescription = "Shuffle",
                                        isGlassmorphism = isGlassmorphism
                                    )

                                    // Circular Glassmorphism Play Button (strictly equal in size)
                                    GlassmorphicCircleButton(
                                        icon = if (isPlayingThis) Icons.Default.Pause else Icons.Default.PlayArrow,
                                        onClick = onPlayClick,
                                        size = buttonSize,
                                        iconSize = iconSize,
                                        enabled = hasTracks,
                                        contentDescription = if (isPlayingThis) "Pause" else "Play",
                                        isGlassmorphism = isGlassmorphism
                                    )
                                }
                            }
                        }

                        val miniPlayerState by viewModel.miniPlayerPlaybackState.collectAsState()
                        if (appTheme == AppTheme.METRO) {
                            var showMetroHomeOverflow by remember { mutableStateOf(false) }
                            Column(modifier = Modifier.fillMaxWidth()) {
                                MetroMiniPlayerStrip(
                                    state = miniPlayerState,
                                    onTogglePlayPause = { viewModel.togglePlayPause() },
                                    onNext = { viewModel.nextTrack() },
                                    onClick = { viewModel.openFullPlayer() }
                                )
                                AnimatedContent(
                                    targetState = currentScreen,
                                    transitionSpec = {
                                        if (!animationsEnabled) {
                                            EnterTransition.None togetherWith ExitTransition.None
                                        } else {
                                            (slideInVertically(
                                                initialOffsetY = { it / 2 },
                                                animationSpec = tween(220, easing = MetroExpoEase)
                                            ) + fadeIn(tween(180, easing = MetroExpoEase))) togetherWith
                                                (slideOutVertically(
                                                    targetOffsetY = { it / 2 },
                                                    animationSpec = tween(150, easing = MetroExpoEase)
                                                ) + fadeOut(tween(120)))
                                        }
                                    },
                                    label = "metro_app_bar_swivel"
                                ) { appBarScreen ->
                                when (appBarScreen) {
                                    ScreenState.HOME -> {
                                        MetroAppBar(
                                            onOverflowClick = { showMetroHomeOverflow = true },
                                            overflowMenuContent = {
                                                AppleDropdownMenu(
                                                    expanded = showMetroHomeOverflow,
                                                    onDismissRequest = { showMetroHomeOverflow = false }
                                                ) {
                                                    AppleDropdownMenuItem(
                                                        text = "musesick stats",
                                                        icon = Icons.Outlined.BarChart,
                                                        onClick = {
                                                            showMetroHomeOverflow = false
                                                            viewModel.openMusesickStats()
                                                        }
                                                    )
                                                    AppleDropdownMenuItem(
                                                        text = "recently played",
                                                        icon = Icons.Outlined.History,
                                                        onClick = {
                                                            showMetroHomeOverflow = false
                                                            viewModel.openRecentlyPlayed()
                                                        }
                                                    )
                                                    AppleDropdownMenuItem(
                                                        text = "import playlist",
                                                        icon = Icons.Outlined.Link,
                                                        onClick = {
                                                            showMetroHomeOverflow = false
                                                            isImportPlaylistDialogOpen = true
                                                        }
                                                    )
                                                    AppleDropdownMenuItem(
                                                        text = "favorite artists",
                                                        icon = Icons.Outlined.PersonAdd,
                                                        onClick = {
                                                            showMetroHomeOverflow = false
                                                            isAddFavoriteArtistSheetOpen = true
                                                        }
                                                    )
                                                    AppleDropdownMenuItem(
                                                        text = "settings",
                                                        icon = Icons.Outlined.Settings,
                                                        onClick = {
                                                            showMetroHomeOverflow = false
                                                            viewModel.openSettings()
                                                        }
                                                    )
                                                }
                                            }
                                        ) {
                                            MetroAppBarButton(
                                                icon = Icons.Outlined.Search,
                                                label = "search",
                                                onClick = { viewModel.openSearch() }
                                            )
                                            MetroAppBarButton(
                                                icon = Icons.Outlined.BarChart,
                                                label = "stats",
                                                onClick = { viewModel.openMusesickStats() }
                                            )
                                            MetroAppBarButton(
                                                icon = Icons.Outlined.Add,
                                                label = "new",
                                                onClick = { viewModel.openNewPlaylistSheet() }
                                            )
                                            MetroAppBarButton(
                                                icon = Icons.Outlined.Settings,
                                                label = "settings",
                                                onClick = { viewModel.openSettings() }
                                            )
                                        }
                                    }
                                    ScreenState.ARTIST_DETAIL -> {
                                        selectedArtist?.let { artist ->
                                            val isFav = favoriteArtists.any { it.id == artist.id }
                                            MetroAppBar {
                                                MetroAppBarButton(
                                                    icon = Icons.Outlined.PlayArrow,
                                                    label = "play",
                                                    onClick = { viewModel.playArtist(artist, shuffle = false) }
                                                )
                                                MetroAppBarButton(
                                                    icon = Icons.Outlined.Shuffle,
                                                    label = "shuffle",
                                                    onClick = { viewModel.playArtist(artist, shuffle = true) }
                                                )
                                                MetroAppBarButton(
                                                    icon = if (isFav) Icons.Default.Favorite else Icons.Outlined.FavoriteBorder,
                                                    label = if (isFav) "saved" else "follow",
                                                    isActive = isFav,
                                                    onClick = { viewModel.toggleFavoriteArtist(artist) }
                                                )
                                            }
                                        }
                                    }
                                    ScreenState.ALBUM_DETAIL -> {
                                        MetroAppBar {
                                            MetroAppBarButton(
                                                icon = Icons.Outlined.PlayArrow,
                                                label = "play",
                                                onClick = { viewModel.playAll(albumTracks) }
                                            )
                                            MetroAppBarButton(
                                                icon = Icons.Outlined.Shuffle,
                                                label = "shuffle",
                                                onClick = { viewModel.shuffleAll(albumTracks) }
                                            )
                                            MetroAppBarButton(
                                                icon = Icons.Outlined.Search,
                                                label = "search",
                                                onClick = { viewModel.openSearch() }
                                            )
                                        }
                                    }
                                    ScreenState.PLAYLIST_DETAIL -> {
                                        selectedPlaylist?.let { playlist ->
                                            MetroAppBar {
                                                MetroAppBarButton(
                                                    icon = Icons.Outlined.PlayArrow,
                                                    label = "play",
                                                    onClick = { viewModel.playAllFromPlaylist(playlist) }
                                                )
                                                MetroAppBarButton(
                                                    icon = Icons.Outlined.Shuffle,
                                                    label = "shuffle",
                                                    onClick = { viewModel.shuffleAllFromPlaylist(playlist) }
                                                )
                                                MetroAppBarButton(
                                                    icon = Icons.Outlined.Search,
                                                    label = "search",
                                                    onClick = { viewModel.openSearch() }
                                                )
                                            }
                                        }
                                    }
                                    ScreenState.RECENTLY_PLAYED -> {
                                        MetroAppBar {
                                            MetroAppBarButton(
                                                icon = Icons.Outlined.PlayArrow,
                                                label = "play",
                                                onClick = { viewModel.playAll(recentlyPlayed) }
                                            )
                                            MetroAppBarButton(
                                                icon = Icons.Outlined.Shuffle,
                                                label = "shuffle",
                                                onClick = { viewModel.shuffleAll(recentlyPlayed) }
                                            )
                                            MetroAppBarButton(
                                                icon = Icons.Outlined.Search,
                                                label = "search",
                                                onClick = { viewModel.openSearch() }
                                            )
                                        }
                                    }
                                    ScreenState.ARTIST_TRACK_LIST -> {
                                        MetroAppBar {
                                            MetroAppBarButton(
                                                icon = Icons.Outlined.PlayArrow,
                                                label = "play",
                                                onClick = { viewModel.playAll(artistSongs) }
                                            )
                                            MetroAppBarButton(
                                                icon = Icons.Outlined.Shuffle,
                                                label = "shuffle",
                                                onClick = { viewModel.shuffleAll(artistSongs) }
                                            )
                                            MetroAppBarButton(
                                                icon = Icons.Outlined.Search,
                                                label = "search",
                                                onClick = { viewModel.openSearch() }
                                            )
                                        }
                                    }
                                    else -> {}
                                }
                                }
                            }
                        } else {
                        androidx.compose.animation.AnimatedVisibility(
                            visible = true,
                            enter = expandVertically(
                                expandFrom = Alignment.Top,
                                animationSpec = spring(dampingRatio = 0.84f, stiffness = 420f)
                            ) + slideInVertically(
                                initialOffsetY = { it },
                                animationSpec = spring(dampingRatio = 0.84f, stiffness = 420f)
                            ) + fadeIn(tween(if (animationsEnabled) 180 else 0)),
                            exit = shrinkVertically(
                                shrinkTowards = Alignment.Top,
                                animationSpec = spring(dampingRatio = 0.90f, stiffness = 460f)
                            ) + slideOutVertically(
                                targetOffsetY = { it },
                                animationSpec = spring(dampingRatio = 0.90f, stiffness = 460f)
                            ) + fadeOut(tween(if (animationsEnabled) 140 else 0))
                        ) {
                            BottomNavigationControlBar(
                                hasActiveTrack = hasActiveTrack,
                                onSearchClick = { viewModel.openSearch() },
                                miniPlayerState = miniPlayerState,
                                onTogglePlayPause = { viewModel.togglePlayPause() },
                                onNext = { viewModel.nextTrack() },
                                onPrevious = { viewModel.previousTrack() },
                                onOpenFullPlayer = { viewModel.openFullPlayer() },
                                onTripleTapNowPlaying = {
                                    viewModel.closeFullPlayer()
                                    viewModel.stopSong()
                                },
                                isGlassmorphism = isGlassmorphism
                            )
                        }
                        }
                    }
                }
            }

            // Home Top Floating Header (frosted glass matching MiniPlayer, slides up/down like bottom bar)
            val showTopBar = currentScreen == ScreenState.HOME && appTheme != AppTheme.METRO && !isFullPlayerOpen && !isNewPlaylistSheetOpen
            AnimatedVisibility(
                visible = showTopBar,
                enter = slideInVertically(
                    initialOffsetY = { -it },
                    animationSpec = spring(dampingRatio = 0.84f, stiffness = 420f)
                ) + fadeIn(animationSpec = tween(160)),
                exit = slideOutVertically(
                    targetOffsetY = { -it },
                    animationSpec = spring(dampingRatio = 0.88f, stiffness = 420f)
                ) + fadeOut(animationSpec = tween(140)),
                modifier = Modifier.align(Alignment.TopCenter)
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    val topFrostedBorder = themedGlassBorder(appTheme)
                    val topFrostedSheen = if (appTheme == AppTheme.AQUA || appTheme == AppTheme.KENJI) {
                        Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
                    } else {
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.08f),
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.12f)
                            )
                        )
                    }

                    // Subtle ambient top black gradient behind top controls
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp)
                            .align(Alignment.TopCenter)
                            .background(
                                Brush.verticalGradient(
                                    0.0f to Color.Black.copy(alpha = 0.56f),
                                    0.55f to Color.Black.copy(alpha = 0.24f),
                                    1.0f to Color.Transparent
                                )
                            )
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.TopCenter)
                            .statusBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                    ) {
                        // Title Pill Toggle: "For You" <-> "Local" with MiniPlayer frosted glass
                        val titlePillShape = RoundedCornerShape(30.dp)
                        Surface(
                            shape = titlePillShape,
                            color = Color.Transparent,
                            border = topFrostedBorder,
                            tonalElevation = 0.dp,
                            shadowElevation = 10.dp,
                            modifier = Modifier
                                .height(48.dp)
                                .align(Alignment.CenterStart)
                                .clip(titlePillShape)
                                .frostedGlassBlur(
                                    hazeState = hazeState,
                                    tintColor = Color(0x7818181C),
                                    blurRadius = 24.dp
                                )
                                .clickable {
                                    haptics.perform(AppHapticKind.TICK)
                                    viewModel.setTab(if (isLocalMode) 0 else 1)
                                }
                        ) {
                            Box(modifier = Modifier.height(48.dp)) {
                                Box(
                                    modifier = Modifier
                                        .matchParentSize()
                                        .background(topFrostedSheen)
                                )
                                Row(
                                    modifier = Modifier
                                        .align(Alignment.Center)
                                        .padding(
                                            start = if (appTheme == AppTheme.AQUA || appTheme == AppTheme.KENJI) 0.dp else 14.dp,
                                            end = 14.dp
                                        ),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (appTheme == AppTheme.AQUA) {
                                        Image(
                                            painter = painterResource(id = R.drawable.aqua_tab_winking),
                                            contentDescription = null,
                                            modifier = Modifier
                                                .height(48.dp)
                                                .clip(RoundedCornerShape(topStart = 30.dp, bottomStart = 30.dp)),
                                            contentScale = ContentScale.FillHeight
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                    } else if (appTheme == AppTheme.KENJI) {
                                        Image(
                                            painter = painterResource(id = R.drawable.kenji_tab_peeking),
                                            contentDescription = null,
                                            modifier = Modifier
                                                .height(48.dp)
                                                .clip(RoundedCornerShape(topStart = 30.dp, bottomStart = 30.dp)),
                                            contentScale = ContentScale.FillHeight
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                    }

                                    AnimatedContent(
                                        targetState = isLocalMode,
                                        transitionSpec = {
                                            if (animationsEnabled) {
                                                (fadeIn() + slideInVertically { -it / 2 }) togetherWith
                                                    (fadeOut() + slideOutVertically { it / 2 })
                                            } else {
                                                EnterTransition.None togetherWith ExitTransition.None
                                            }
                                        },
                                        label = "active_screen_title"
                                    ) { localActive ->
                                        if (localActive) {
                                            Text(
                                                text = "Local",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White
                                            )
                                        } else {
                                            Text(
                                                text = "musesick",
                                                style = MaterialTheme.typography.titleMedium.copy(
                                                    fontFamily = GoogleSansFontFamily,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 18.sp,
                                                    letterSpacing = (-0.31).sp
                                                ),
                                                color = Color.White,
                                                maxLines = 1,
                                                modifier = Modifier
                                                    .onGloballyPositioned { coords ->
                                                        topWordmarkBounds = coords.boundsInRoot()
                                                    }
                                                    .graphicsLayer {
                                                        alpha = if (showLaunchSplash) 0f else 1f
                                                    }
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Offline Indicator Icon in the top center with MiniPlayer frosted glass
                        AnimatedVisibility(
                            visible = isOffline,
                            enter = fadeIn(tween(200)) + scaleIn(initialScale = 0.8f),
                            exit = fadeOut(tween(150)) + scaleOut(targetScale = 0.8f),
                            modifier = Modifier.align(Alignment.Center)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = Color.Transparent,
                                border = topFrostedBorder,
                                tonalElevation = 0.dp,
                                shadowElevation = 10.dp,
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .frostedGlassBlur(
                                        hazeState = hazeState,
                                        tintColor = Color(0x7818181C),
                                        blurRadius = 24.dp
                                    )
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(topFrostedSheen),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CloudOff,
                                        contentDescription = "Device is offline",
                                        tint = Color.White.copy(alpha = 0.95f),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }

                        // Standalone Profile Button (no page indicator dots) with MiniPlayer frosted glass
                        Surface(
                            shape = CircleShape,
                            color = Color.Transparent,
                            border = topFrostedBorder,
                            tonalElevation = 0.dp,
                            shadowElevation = 10.dp,
                            modifier = Modifier
                                .size(48.dp)
                                .align(Alignment.CenterEnd)
                                .clip(CircleShape)
                                .frostedGlassBlur(
                                    hazeState = hazeState,
                                    tintColor = Color(0x7818181C),
                                    blurRadius = 24.dp
                                )
                                .clickable {
                                    haptics.perform(AppHapticKind.CLICK)
                                    viewModel.openSettings()
                                }
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(topFrostedSheen),
                                contentAlignment = Alignment.Center
                            ) {
                                val profileAvatar = userProfile.avatarPath
                                if (!profileAvatar.isNullOrBlank()) {
                                    AsyncImage(
                                        model = File(profileAvatar),
                                        contentDescription = userProfile.name,
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape),
                                        contentScale = ContentScale.Crop
                                    )
                                } else if (appTheme == AppTheme.KENJI) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.ic_kenji_theme),
                                        contentDescription = "Profile",
                                        tint = Color.White.copy(alpha = 0.94f),
                                        modifier = Modifier.size(22.dp)
                                    )
                                } else if (appTheme == AppTheme.AQUA) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.ic_aqua_theme),
                                        contentDescription = "Profile",
                                        tint = Color.White.copy(alpha = 0.94f),
                                        modifier = Modifier.size(22.dp)
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.Person,
                                        contentDescription = "Profile",
                                        tint = Color.White.copy(alpha = 0.92f),
                                        modifier = Modifier.size(22.dp)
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

    // Song Action Context Menu Sheet (Long press)
    contextMenuTrack?.let { track ->
        val isDownloaded = viewModel.isSongDownloaded(track.id)
        val downloadProgress = viewModel.getSongDownloadProgress(track.id)
        SongActionMenuSheet(
            track = track,
            onPlayNow = {
                viewModel.playTrack(track)
                viewModel.closeSongMenu()
            },
            onPlayNext = {
                viewModel.playNext(track)
                viewModel.closeSongMenu()
                Toast.makeText(context, "Playing next: ${track.title}", Toast.LENGTH_SHORT).show()
            },
            onAddToQueue = {
                viewModel.addToQueue(track)
                viewModel.closeSongMenu()
                Toast.makeText(context, "Added to queue: ${track.title}", Toast.LENGTH_SHORT).show()
            },
            onAddToExistingPlaylist = {
                viewModel.openExistingPlaylistSheet(track)
            },
            onAddToNewPlaylist = {
                viewModel.openNewPlaylistSheet(track)
            },
            isDownloaded = isDownloaded,
            downloadProgress = downloadProgress,
            onDownload = { viewModel.downloadSong(track) },
            onRemoveDownload = { viewModel.removeDownloadedSong(track.id) },
            onDismiss = { viewModel.closeSongMenu() },
            isCustomImageTheme = isImageBackground,
            customThemeImagePath = customThemeImagePath,
            customThemeImageRes = when (appTheme) {
                AppTheme.AQUA -> aquaBackgroundDrawableRes
                AppTheme.KENJI -> R.drawable.kenji_bg
                else -> null
            },
            ambientBrush = null
        )
    }

    // Existing Playlist Picker Sheet
    if (isExistingPlaylistSheetOpen && targetTrackForPlaylist != null) {
        ExistingPlaylistSheet(
            playlists = playlists,
            track = targetTrackForPlaylist!!,
            onSelectPlaylist = { playlist ->
                val track = targetTrackForPlaylist!!
                viewModel.addTrackToPlaylist(playlist.id, track)
                Toast.makeText(context, "Added to ${playlist.title}", Toast.LENGTH_SHORT).show()
            },
            onCreateNewClick = {
                viewModel.openNewPlaylistSheet(targetTrackForPlaylist)
            },
            onDismiss = { viewModel.closeExistingPlaylistSheet() },
            isCustomImageTheme = isImageBackground,
            customThemeImagePath = customThemeImagePath,
            customThemeImageRes = when (appTheme) {
                AppTheme.AQUA -> aquaBackgroundDrawableRes
                AppTheme.KENJI -> R.drawable.kenji_bg
                else -> null
            },
            ambientBrush = null
        )
    }

    // New Playlist Creation Sheet
    if (isNewPlaylistSheetOpen) {
        NewPlaylistSheet(
            initialTrack = targetTrackForPlaylist,
            onCreatePlaylist = { title, uri ->
                val track = targetTrackForPlaylist
                viewModel.createPlaylist(title, uri, track)
                Toast.makeText(context, "Created playlist \"$title\"", Toast.LENGTH_SHORT).show()
            },
            onImportJson = { json ->
                viewModel.importPlaylistFromJson(json)
                Toast.makeText(context, "Playlist imported!", Toast.LENGTH_SHORT).show()
                viewModel.closeNewPlaylistSheet()
            },
            isImportingYtPlaylist = isImportingYtPlaylist,
            ytPlaylistPreview = ytPlaylistPreview,
            ytPlaylistImportError = ytPlaylistImportError,
            onFetchYtPlaylist = { url -> viewModel.fetchYouTubePlaylistPreview(url) },
            onConfirmImportYtPlaylist = { customTitle ->
                viewModel.confirmImportYouTubePlaylist(customTitle) { created ->
                    Toast.makeText(context, "Imported \"${created.title}\" (${created.tracks.size} songs)", Toast.LENGTH_SHORT).show()
                }
            },
            onClearYtPreview = { viewModel.clearYouTubePlaylistPreview() },
            onDismiss = { viewModel.closeNewPlaylistSheet() },
            isCustomImageTheme = isImageBackground,
            customThemeImagePath = customThemeImagePath,
            customThemeImageRes = when (appTheme) {
                AppTheme.AQUA -> aquaBackgroundDrawableRes
                AppTheme.KENJI -> R.drawable.kenji_bg
                else -> null
            },
            ambientBrush = null
        )
    }

    // Edit Playlist Sheet
    val currentEditingPlaylist = editingPlaylist
    if (currentEditingPlaylist != null) {
        EditPlaylistSheet(
            playlist = currentEditingPlaylist,
            onSave = { newTitle, newImageUri, removeImage ->
                viewModel.editPlaylist(currentEditingPlaylist.id, newTitle, newImageUri, removeImage)
                Toast.makeText(context, "Playlist updated", Toast.LENGTH_SHORT).show()
                editingPlaylist = null
            },
            onDismiss = { editingPlaylist = null },
            isCustomImageTheme = isImageBackground,
            customThemeImagePath = customThemeImagePath,
            customThemeImageRes = when (appTheme) {
                AppTheme.AQUA -> aquaBackgroundDrawableRes
                AppTheme.KENJI -> R.drawable.kenji_bg
                else -> null
            },
            ambientBrush = null
        )
    }

    if (showLaunchSplash) {
        if (appTheme == AppTheme.METRO) {
            MetroBootSplashOverlay(
                onHingeStart = { isMetroBootHingeOpen = true },
                onFinished = { showLaunchSplash = false }
            )
        } else {
            LaunchTypographySplash(
                targetWordmarkBounds = if (currentScreen == ScreenState.HOME && !isLocalMode) topWordmarkBounds else null,
                accentColor = MaterialTheme.colorScheme.primary,
                onFinished = { showLaunchSplash = false }
            )
        }
    }

    // Full Player Modal Sheet
    AnimatedVisibility(
        visible = isFullPlayerOpen,
        enter = slideInVertically(
            initialOffsetY = { (it * 0.25f).toInt() },
            animationSpec = spring(dampingRatio = 0.86f, stiffness = 1400f)
        ) + fadeIn(animationSpec = tween(90)),
        exit = slideOutVertically(
            targetOffsetY = { (it * 0.25f).toInt() },
            animationSpec = spring(dampingRatio = 0.88f, stiffness = 1400f)
        ) + fadeOut(animationSpec = tween(80))
    ) {
        val fullPlayerState by viewModel.playbackState.collectAsState()
        val currentTrack = fullPlayerState.currentTrack
        val isCurDownloaded = currentTrack?.let { viewModel.isSongDownloaded(it.id) } ?: false
        val curDownloadProgress = currentTrack?.let { viewModel.getSongDownloadProgress(it.id) }
        val isCurLoved = currentTrack?.let { track ->
            playlists.find { it.title.equals("Loved Songs", ignoreCase = true) }
                ?.tracks?.any { it.id == track.id } == true
        } ?: false

        FullPlayerSheet(
            state = fullPlayerState,
            queue = queue,
            onTogglePlayPause = { viewModel.togglePlayPause() },
            onNext = { viewModel.nextTrack() },
            onPrevious = { viewModel.previousTrack() },
            onSeek = { viewModel.seekToFraction(it) },
            onToggleShuffle = { viewModel.toggleShuffle() },
            onToggleRepeat = { viewModel.toggleRepeat() },
            onTrackSelect = { viewModel.playTrack(it) },
            onReorderQueue = { from, to -> viewModel.reorderQueue(from, to) },
            onUpdateQueue = { newQueue -> viewModel.updateQueue(newQueue) },
            onRemoveFromQueue = { viewModel.removeFromQueue(it) },
            onTrackMenuClick = { viewModel.openSongMenu(it) },
            onClose = { viewModel.closeFullPlayer() },
            appTheme = appTheme,
            appThemeVariant = appThemeVariant,
            customThemeImagePath = customThemeImagePath,
            wallpaperOpacity = wallpaperOpacity,
            isQueueReorderable = isQueueReorderable,
            lyricsState = lyricsState,
            onSeekToPosition = { viewModel.seekToPosition(it) },
            isDownloaded = isCurDownloaded,
            downloadProgress = curDownloadProgress,
            onToggleDownload = { track ->
                if (viewModel.isSongDownloaded(track.id)) {
                    viewModel.removeDownloadedSong(track.id)
                } else {
                    viewModel.downloadSong(track)
                }
            },
            isLoved = isCurLoved,
            onToggleLove = { track -> viewModel.toggleLoveTrack(track) },
            onShareTrack = { track ->
                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    if (track.isLocal) {
                        putExtra(Intent.EXTRA_TEXT, "Listening to ${track.title} by ${track.artist}")
                    } else {
                        putExtra(Intent.EXTRA_TEXT, "https://music.youtube.com/watch?v=${track.id}")
                    }
                }
                val shareIntent = Intent.createChooser(sendIntent, null)
                context.startActivity(shareIntent)
            }
        )
    }

    // In-App Update Dialog
    updateInfo?.let { info ->
        val lifecycleOwner = androidx.compose.ui.platform.LocalLifecycleOwner.current
        DisposableEffect(lifecycleOwner) {
            viewModel.refreshInstallPermission()
            val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
                if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                    viewModel.refreshInstallPermission()
                }
            }
            lifecycleOwner.lifecycle.addObserver(observer)
            onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
        }
        UpdateDialog(
            updateInfo = info,
            currentVersion = viewModel.currentAppVersion,
            downloadProgress = downloadProgress,
            isDownloading = downloadProgress != null,
            isReadyToInstall = downloadedApkFile?.exists() == true,
            canInstallPackages = canInstallPackages,
            onUpdateClick = { viewModel.startUpdateDownload(context) },
            onInstallClick = { viewModel.installReadyUpdate(context) },
            onDismiss = { viewModel.dismissUpdateDialog() }
        )
    }

    // YouTube Music InnerTube Login Dialog
    if (isYtLoginDialogOpen) {
        YouTubeLoginDialog(
            onLoginSuccess = { cookie, fallbackName, fallbackAvatarUrl ->
                isYtLoginDialogOpen = false
                viewModel.onYtMusicLoginSuccess(cookie, fallbackName, fallbackAvatarUrl)
            },
            onDismiss = { isYtLoginDialogOpen = false }
        )
    }

    // Import Playlist from Link Dialog
    if (isImportPlaylistDialogOpen) {
        val isImporting by viewModel.isImportingPlaylist.collectAsState()
        ImportPlaylistDialog(
            isImporting = isImporting,
            onImport = { url ->
                viewModel.importPlaylistFromUrl(url) { success, msg ->
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                    if (success) {
                        isImportPlaylistDialogOpen = false
                    }
                }
            },
            onDismiss = { isImportPlaylistDialogOpen = false }
        )
    }

    // Manage Favourite Artists Sheet
    if (isAddFavoriteArtistSheetOpen) {
        AddFavoriteArtistSheet(
            favoriteArtists = favoriteArtists,
            searchResults = artistSearchResults,
            isSearching = isArtistSearching,
            onSearchQueryChange = { viewModel.onArtistSearchQueryChanged(it) },
            onAddFavorite = { artist ->
                viewModel.addFavoriteArtist(artist)
                Toast.makeText(context, "Added ${artist.name} to favourites", Toast.LENGTH_SHORT).show()
            },
            onRemoveFavorite = { artistId ->
                viewModel.removeFavoriteArtist(artistId)
                Toast.makeText(context, "Removed from favourites", Toast.LENGTH_SHORT).show()
            },
            onDismiss = {
                isAddFavoriteArtistSheetOpen = false
                viewModel.onArtistSearchQueryChanged("")
            },
            isCustomImageTheme = isCustomImage
        )
    }
    }
}

@Composable
private fun KenjiThemeImageBackdrop(
    wallpaperOpacity: Float
) {
    val clamped = wallpaperOpacity.coerceIn(0f, 1f)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        Image(
            painter = painterResource(id = R.drawable.kenji_bg),
            contentDescription = null,
            modifier = Modifier
                .fillMaxSize()
                .scale(1.05f)
                .clipToBounds()
                .graphicsLayer { alpha = clamped },
            contentScale = ContentScale.Crop
        )
    }
}

@Composable
private fun CustomThemeImageBackdrop(
    imagePath: String?,
    wallpaperOpacity: Float
) {
    val clamped = wallpaperOpacity.coerceIn(0f, 1f)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        if (!imagePath.isNullOrEmpty()) {
            val context = LocalContext.current
            val customImageReq = remember(imagePath) {
                ImageRequest.Builder(context)
                    .data(File(imagePath))
                    .size(360, 640)
                    .crossfade(false)
                    .build()
            }
            AsyncImage(
                model = customImageReq,
                contentDescription = null,
                modifier = Modifier
                    .fillMaxSize()
                    .scale(1.05f)
                    .clipToBounds()
                    .graphicsLayer { alpha = clamped },
                contentScale = ContentScale.Crop
            )
        }
    }
}
