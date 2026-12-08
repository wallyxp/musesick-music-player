package com.wally.musesick.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.scale
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import java.io.File
import kotlinx.coroutines.launch
import com.wally.musesick.R
import com.wally.musesick.ui.MusicViewModel
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.wally.musesick.model.AppTheme
import com.wally.musesick.model.Playlist
import com.wally.musesick.ui.ScreenState
import com.wally.musesick.ui.components.AddFavoriteArtistSheet
import com.wally.musesick.ui.components.BottomNavigationControlBar
import com.wally.musesick.ui.components.EditPlaylistSheet
import com.wally.musesick.ui.components.ExistingPlaylistSheet
import androidx.compose.runtime.CompositionLocalProvider
import com.wally.musesick.ui.components.GlassmorphicCircleButton
import com.wally.musesick.ui.components.LocalAnimationsEnabled
import com.wally.musesick.ui.components.LocalAppHazeState
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.haze
import com.wally.musesick.ui.components.MiniPlayerBar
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
    val suggestedSongs by viewModel.suggestedSongs.collectAsState()
    val isLoadingMoreSuggestedSongs by viewModel.isLoadingMoreSuggestedSongs.collectAsState()
    val isSuggestedPlaylistsLoading by viewModel.isSuggestedPlaylistsLoading.collectAsState()
    val animationsEnabled by viewModel.animationsEnabled.collectAsState()
    val recentSearches by viewModel.recentSearches.collectAsState()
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
    val updateToastMessage by viewModel.updateToastMessage.collectAsState()

    // Offline User Profile State
    val userProfile by viewModel.userProfile.collectAsState()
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
    val homeModes = remember { listOf("For You", "Local") }
    val isLocalMode = selectedTab == 1
    var selectedForYouSection by remember { mutableStateOf(ForYouSection.SUGGESTED_FOR_YOU) }

    val isForYouLandedCompletely = currentScreen == ScreenState.HOME && !isLocalMode
    val isLocalLandedCompletely = currentScreen == ScreenState.HOME && isLocalMode

    val suggestedListState = rememberLazyListState()
    val recentListState = rememberLazyListState()
    val playlistsListState = rememberLazyListState()
    val localListState = rememberLazyListState()

    val activeForYouListState = when (selectedForYouSection) {
        ForYouSection.SUGGESTED_FOR_YOU -> suggestedListState
        ForYouSection.RECENTLY_PLAYED -> recentListState
        ForYouSection.PLAYLISTS -> playlistsListState
    }

    val isTopScrolled by remember(isLocalMode, selectedForYouSection) {
        derivedStateOf {
            if (!isLocalMode) {
                activeForYouListState.firstVisibleItemIndex > 0 || activeForYouListState.firstVisibleItemScrollOffset > 0
            } else {
                localListState.firstVisibleItemIndex > 0 || localListState.firstVisibleItemScrollOffset > 0
            }
        }
    }

    var isDetailScrolledToBottom by remember { mutableStateOf(false) }

    LaunchedEffect(currentScreen) {
        isDetailScrolledToBottom = false
    }

    val isHomeScrolledToBottom by remember(isLocalMode, selectedForYouSection) {
        derivedStateOf {
            if (!isLocalMode) {
                !activeForYouListState.canScrollForward && activeForYouListState.canScrollBackward
            } else {
                !localListState.canScrollForward && localListState.canScrollBackward
            }
        }
    }

    val isCurrentScreenAtBottom by remember {
        derivedStateOf {
            if (currentScreen == ScreenState.HOME) {
                isHomeScrolledToBottom
            } else {
                isDetailScrolledToBottom
            }
        }
    }

    val bottomBlurAlpha by animateFloatAsState(
        targetValue = if (isCurrentScreenAtBottom) 0f else 1f,
        animationSpec = tween(durationMillis = if (animationsEnabled) 280 else 0),
        label = "bottom_blur_alpha"
    )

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

    val aquaBackgroundDrawableRes = R.drawable.damegami

    // All 4 themes (DEFAULT, AQUA, CUSTOM_IMAGE, CUSTOM_COLOR) use immersive glassmorphic styling
    val isGlassmorphism = true
    val isCustomImage = appTheme == AppTheme.CUSTOM_IMAGE || appTheme == AppTheme.AQUA || appTheme == AppTheme.DEFAULT
    val isImageBackground = isCustomImage

    val hazeState = remember { HazeState() }

    CompositionLocalProvider(LocalAnimationsEnabled provides animationsEnabled) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF070505))
    ) {
        // Theme wallpaper background layer (GPU-optimized: zero full-screen blur passes for default gradients, downsampled bilinear bokeh for images)
        when (appTheme) {
            AppTheme.DEFAULT -> {
                // Gradient based on the local time of the device (inherently smooth vector shader - no GPU blur penalty)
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
                // Darkened layer on top (same as custom image)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.72f))
                )
            }
            AppTheme.AQUA -> {
                Image(
                    painter = painterResource(id = R.drawable.aqua_ambient_bg),
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxSize()
                        .scale(1.05f)
                        .clipToBounds(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.78f))
                )
            }
            AppTheme.CUSTOM_IMAGE -> {
                if (!customThemeImagePath.isNullOrEmpty()) {
                    val context = LocalContext.current
                    val customImageReq = remember(customThemeImagePath) {
                        ImageRequest.Builder(context)
                            .data(File(customThemeImagePath!!))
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
                            .clipToBounds(),
                        contentScale = ContentScale.Crop
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.78f))
                )
            }
            AppTheme.CUSTOM_COLOR -> {
                // Choose color: same as custom image with black background and selected accent color
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFF070505))
                )
            }
        }

        // Expansive bottom gradient overlay for smooth scrolling immersion
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(380.dp)
                .align(Alignment.BottomCenter)
                .graphicsLayer { alpha = bottomBlurAlpha }
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color(0x18000000),
                            Color(0x45000000),
                            Color(0x8A000000),
                            Color(0xCE000000),
                            Color(0xFA000000)
                        )
                    )
                )
        )

        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Transparent),
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0.dp),
            bottomBar = {
            CompositionLocalProvider(LocalAppHazeState provides hazeState) {
            val isAccountsOrSettings = currentScreen == ScreenState.SETTINGS ||
                    currentScreen == ScreenState.SETTINGS_APP_THEME ||
                    currentScreen == ScreenState.SETTINGS_AUTO_SYNC ||
                    currentScreen == ScreenState.SETTINGS_EDIT_PROFILE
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
                ) + fadeOut(animationSpec = tween(140))
            ) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    // Smooth gradient overlay in the bottom section
                    val bg = if (isGlassmorphism) Color(0xCC050505) else MaterialTheme.colorScheme.background
                    val bottomGradientBrush = Brush.verticalGradient(
                        0.0f to Color.Transparent,
                        0.25f to bg.copy(alpha = 0.25f),
                        0.55f to bg.copy(alpha = 0.58f),
                        0.78f to bg.copy(alpha = 0.84f),
                        1.0f to bg
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(240.dp)
                            .graphicsLayer { alpha = bottomBlurAlpha }
                            .background(bottomGradientBrush)
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.BottomCenter
                        ) {
                            // For You Tab: Floating Frosted Section Bar above Mini Player
                            androidx.compose.animation.AnimatedVisibility(
                                visible = isForYouLandedCompletely,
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
                                    isGlassmorphism = isGlassmorphism,
                                    modifier = Modifier.padding(bottom = 10.dp)
                                )
                            }

                            // Local Tab (Page 2): 4 Glassmorphism Circular Buttons (Downloaded, Device, Open, Refresh)
                            androidx.compose.animation.AnimatedVisibility(
                                visible = isLocalLandedCompletely,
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
                            val isDetailScreenWithPlayback = currentScreen == ScreenState.ALBUM_DETAIL ||
                                    currentScreen == ScreenState.ARTIST_DETAIL ||
                                    currentScreen == ScreenState.PLAYLIST_DETAIL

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
    ) { _ ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .haze(state = hazeState)
        ) {
            AnimatedContent(
                targetState = currentScreen,
                transitionSpec = {
                    if (targetState == ScreenState.SEARCH) {
                        (slideInVertically(
                            initialOffsetY = { (it * 0.25f).toInt() },
                            animationSpec = spring(dampingRatio = 0.82f, stiffness = 1000f)
                        ) + fadeIn(tween(120))) togetherWith (fadeOut(tween(80)))
                    } else if (initialState == ScreenState.SEARCH) {
                        (fadeIn(tween(80))) togetherWith (slideOutVertically(
                            targetOffsetY = { (it * 0.25f).toInt() },
                            animationSpec = spring(dampingRatio = 0.85f, stiffness = 1000f)
                        ) + fadeOut(tween(100)))
                    } else if (targetState.ordinal > initialState.ordinal) {
                        slideInHorizontally { it } togetherWith slideOutHorizontally { -it }
                    } else {
                        slideInHorizontally { -it } togetherWith slideOutHorizontally { it }
                    }
                },
                label = "screen_transition"
            ) { screen ->
                when (screen) {
                    ScreenState.HOME -> {
                        Box(modifier = Modifier.fillMaxSize()) {
                            // Main toggleable screens: For You <-> Local (swiping inside For You switches sections)
                            AnimatedContent(
                                targetState = isLocalMode,
                                transitionSpec = {
                                    if (animationsEnabled) {
                                        fadeIn(tween(180)) togetherWith fadeOut(tween(140))
                                    } else {
                                        EnterTransition.None togetherWith ExitTransition.None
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
                                        recentListState = recentListState,
                                        playlistsListState = playlistsListState,
                                        recentlyPlayed = recentlyPlayed,
                                        favoriteArtists = favoriteArtists,
                                        playlists = playlists,
                                        suggestedPlaylists = suggestedPlaylists,
                                        exploreGenrePlaylists = exploreGenrePlaylists,
                                        suggestedSongs = suggestedSongs,
                                        isLoadingMoreSuggestedSongs = isLoadingMoreSuggestedSongs,
                                        onLoadMoreSuggestedSongs = { viewModel.loadMoreSuggestedSongs() },
                                        isSuggestedPlaylistsLoading = isSuggestedPlaylistsLoading,
                                        selectedSection = selectedForYouSection,
                                        onSectionSelected = { selectedForYouSection = it },
                                        animatedArtworkUrls = animatedArtworkUrls,
                                        lovedTrackIds = lovedTrackIds,
                                        playingTrackId = currentPlayingTrackId,
                                        isPlaying = isCurrentTrackPlaying,
                                        isOffline = isOffline,
                                        isTrackDownloaded = { viewModel.isSongDownloaded(it) },
                                        onGoToDownloads = {
                                            viewModel.setTab(1)
                                            viewModel.setLocalFormatFilter("DOWNLOADED")
                                        },
                                        onSearchClick = { viewModel.openSearch() },
                                        onSeeAllRecentlyPlayed = { viewModel.openRecentlyPlayed() },
                                        onManageFavoriteArtists = { isAddFavoriteArtistSheetOpen = true },
                                        onCreatePlaylistClick = { viewModel.openNewPlaylistSheet() },
                                        onImportPlaylistClick = { isImportPlaylistDialogOpen = true },
                                        onArtistClick = { viewModel.startArtistRadio(it) },
                                        loadingArtistRadioId = loadingArtistRadioId,
                                        onPlaylistClick = { viewModel.selectPlaylist(it) },
                                        onPlayPlaylistDirect = { playlist -> viewModel.playAllFromPlaylist(playlist) },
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

                            // Smooth gradient overlay in the top section (appears only when user starts scrolling)
                            val bg = if (isGlassmorphism) Color.Black else MaterialTheme.colorScheme.background
                            val topGradientBrush = Brush.verticalGradient(
                                0.0f to bg,
                                0.35f to bg,
                                0.58f to bg.copy(alpha = 0.92f),
                                0.80f to bg.copy(alpha = 0.52f),
                                1.0f to Color.Transparent
                            )
                            AnimatedVisibility(
                                visible = isTopScrolled,
                                enter = fadeIn(tween(250)),
                                exit = fadeOut(tween(200)),
                                modifier = Modifier.align(Alignment.TopCenter)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(160.dp)
                                        .background(topGradientBrush)
                                )
                            }

                            // Top Floating Header: Title Pill on the left, Offline Cloud Icon in the center, Dots & Profile Pill on the right
                            val glassBorder = BorderStroke(
                                1.dp,
                                Brush.linearGradient(
                                    listOf(
                                        Color.White.copy(alpha = 0.45f),
                                        Color.White.copy(alpha = 0.12f),
                                        Color.White.copy(alpha = 0.32f)
                                    )
                                )
                            )

                            val surfaceColor = if (isGlassmorphism) {
                                Color(0x3D1A1A1A)
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.88f)
                            }

                            val borderStroke = if (isGlassmorphism) {
                                glassBorder
                            } else {
                                BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                            }

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .align(Alignment.TopCenter)
                                    .statusBarsPadding()
                                    .padding(horizontal = 16.dp, vertical = 10.dp)
                            ) {
                                // Title Pill Toggle: "For You" <-> "Local" on tap
                                Surface(
                                    shape = RoundedCornerShape(28.dp),
                                    color = surfaceColor,
                                    border = borderStroke,
                                    tonalElevation = if (isGlassmorphism) 0.dp else 3.dp,
                                    shadowElevation = if (isGlassmorphism) 8.dp else 4.dp,
                                    modifier = Modifier
                                        .height(48.dp)
                                        .align(Alignment.CenterStart)
                                        .clip(RoundedCornerShape(28.dp))
                                        .clickable { viewModel.setTab(if (isLocalMode) 0 else 1) }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(
                                            start = if (appTheme == AppTheme.AQUA) 0.dp else 18.dp,
                                            end = 18.dp
                                        ),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        if (appTheme == AppTheme.AQUA) {
                                            Image(
                                                painter = painterResource(id = R.drawable.aqua_tab_winking),
                                                contentDescription = null,
                                                modifier = Modifier
                                                    .height(48.dp)
                                                    .clip(RoundedCornerShape(topStart = 28.dp, bottomStart = 28.dp)),
                                                contentScale = ContentScale.FillHeight
                                            )
                                            Spacer(modifier = Modifier.width(10.dp))
                                        }

                                        AnimatedContent(
                                            targetState = if (isLocalMode) "Local" else "For You",
                                            transitionSpec = {
                                                if (animationsEnabled) {
                                                    (fadeIn() + slideInVertically { -it / 2 }) togetherWith
                                                            (fadeOut() + slideOutVertically { it / 2 })
                                                } else {
                                                    EnterTransition.None togetherWith ExitTransition.None
                                                }
                                            },
                                            label = "active_screen_title"
                                        ) { title ->
                                            Text(
                                                text = title,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White
                                            )
                                        }
                                    }
                                }

                                // Offline Indicator Icon in the top center between the page indicator text and the page indicator pill
                                AnimatedVisibility(
                                    visible = isOffline,
                                    enter = fadeIn(tween(200)) + scaleIn(initialScale = 0.8f),
                                    exit = fadeOut(tween(150)) + scaleOut(targetScale = 0.8f),
                                    modifier = Modifier.align(Alignment.Center)
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = surfaceColor,
                                        border = borderStroke,
                                        tonalElevation = if (isGlassmorphism) 0.dp else 3.dp,
                                        shadowElevation = if (isGlassmorphism) 8.dp else 4.dp,
                                        modifier = Modifier.size(44.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier.fillMaxSize(),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.CloudOff,
                                                contentDescription = "Device is offline",
                                                tint = if (isGlassmorphism) Color.White.copy(alpha = 0.95f) else MaterialTheme.colorScheme.error,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                }

                                // Page indicator dots & Profile pill (with glassmorphism and matching search pill styling)
                                Surface(
                                    shape = RoundedCornerShape(28.dp),
                                    color = surfaceColor,
                                    border = borderStroke,
                                    tonalElevation = if (isGlassmorphism) 0.dp else 3.dp,
                                    shadowElevation = if (isGlassmorphism) 8.dp else 4.dp,
                                    modifier = Modifier
                                        .height(48.dp)
                                        .align(Alignment.CenterEnd)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(start = 14.dp, end = 6.dp),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        homeModes.indices.forEach { index ->
                                            val isSelected = (if (isLocalMode) 1 else 0) == index
                                            Box(
                                                modifier = Modifier
                                                    .height(5.dp)
                                                    .width(if (isSelected) 18.dp else 6.dp)
                                                    .clip(CircleShape)
                                                    .background(
                                                        if (isSelected) MaterialTheme.colorScheme.primary
                                                        else (if (isGlassmorphism) Color.White.copy(alpha = 0.4f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                                                    )
                                                    .clickable { viewModel.setTab(index) }
                                            )
                                        }

                                        Spacer(modifier = Modifier.width(4.dp))

                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(CircleShape)
                                                .background(if (isGlassmorphism) Color(0x33FFFFFF) else MaterialTheme.colorScheme.surfaceVariant)
                                                .clickable { viewModel.openSettings() },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            val profileAvatar = userProfile.avatarPath
                                            if (!profileAvatar.isNullOrBlank()) {
                                                AsyncImage(
                                                    model = File(profileAvatar),
                                                    contentDescription = userProfile.name,
                                                    modifier = Modifier.fillMaxSize(),
                                                    contentScale = ContentScale.Crop
                                                )
                                            } else {
                                                Icon(
                                                    imageVector = Icons.Default.Person,
                                                    contentDescription = "Profile",
                                                    tint = if (isGlassmorphism) Color.White.copy(alpha = 0.9f) else MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                        }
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
                                onBottomReachedChanged = { isDetailScrolledToBottom = it }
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
                                onBottomReachedChanged = { isDetailScrolledToBottom = it }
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
                                onBottomReachedChanged = { isDetailScrolledToBottom = it }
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
                                onBottomReachedChanged = { isDetailScrolledToBottom = it }
                            )
                        }
                    }
                    ScreenState.SEARCH -> {
                        SearchScreen(
                            searchQuery = searchQuery,
                            searchResult = searchResult,
                            recentSearches = recentSearches,
                            isLoading = isSearchLoading,
                            playingTrackId = currentPlayingTrackId,
                            isPlaying = isCurrentTrackPlaying,
                            onSearchQueryChange = { viewModel.onSearchQueryChanged(it) },
                            onAddRecentSearch = { viewModel.addRecentSearch(it) },
                            onRemoveRecentSearch = { viewModel.removeRecentSearch(it) },
                            onClearRecentSearches = { viewModel.clearRecentSearches() },
                            onArtistClick = { viewModel.selectArtist(it) },
                            onAlbumClick = { viewModel.selectAlbum(it) },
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
                            onBottomReachedChanged = { isDetailScrolledToBottom = it }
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
                            onOpenEditProfile = { viewModel.openEditProfile() },
                            ytAccountInfo = ytAccountInfo,
                            isSyncingYtAccount = isSyncingYtAccount,
                            autoSyncInterval = autoSyncInterval,
                            onLoginYtMusic = { isYtLoginDialogOpen = true },
                            onSyncYtMusic = { viewModel.refreshYtAccountAndPlaylists(silent = false) },
                            onLogoutYtMusic = { viewModel.logoutYtMusic() },
                            onOpenAutoSync = { viewModel.openAutoSyncSettings() },
                            animationsEnabled = animationsEnabled,
                            onToggleAnimations = { viewModel.setAnimationsEnabled(it) },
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
                            onThemeSelected = { theme, variant -> viewModel.setAppTheme(theme, variant) },
                            onVariantSelected = { viewModel.setAppThemeVariant(it) },
                            onColorSelected = { viewModel.setCustomAccentColor(it) },
                            onSelectCustomImage = { viewModel.setCustomThemeImage(it) },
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
            customThemeImageRes = if (appTheme == AppTheme.AQUA) aquaBackgroundDrawableRes else null,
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
            customThemeImageRes = if (appTheme == AppTheme.AQUA) aquaBackgroundDrawableRes else null,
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
            customThemeImageRes = if (appTheme == AppTheme.AQUA) aquaBackgroundDrawableRes else null,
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
            customThemeImageRes = if (appTheme == AppTheme.AQUA) aquaBackgroundDrawableRes else null,
            ambientBrush = null
        )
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
        UpdateDialog(
            updateInfo = info,
            currentVersion = viewModel.currentAppVersion,
            downloadProgress = downloadProgress,
            isDownloading = downloadProgress != null,
            onUpdateClick = { viewModel.startUpdateDownload(context) },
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
