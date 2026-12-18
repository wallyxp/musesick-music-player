package com.wally.musesick.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Album
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import kotlin.math.abs
import kotlin.math.roundToInt
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.wally.musesick.model.Album
import com.wally.musesick.model.Artist
import com.wally.musesick.model.PlaybackState
import com.wally.musesick.model.Playlist
import com.wally.musesick.model.Track
import com.wally.musesick.repository.YouTubeRepository
import com.wally.musesick.ui.components.AppleDropdownMenu
import com.wally.musesick.ui.components.AppleDropdownMenuItem
import com.wally.musesick.ui.components.MetroAppBar
import com.wally.musesick.ui.components.MetroAppBarButton
import com.wally.musesick.ui.components.MetroCirclingDots
import com.wally.musesick.ui.components.MetroColors
import com.wally.musesick.ui.components.MetroLiveSlide
import com.wally.musesick.ui.components.MetroLiveTile
import com.wally.musesick.ui.components.MetroMiniPlayerStrip
import com.wally.musesick.ui.components.MetroPanoramaHeader
import com.wally.musesick.ui.components.MetroPivotTabs
import com.wally.musesick.ui.components.AppHapticKind
import com.wally.musesick.ui.components.LocalMetroFontSizes
import com.wally.musesick.ui.components.MetroTileMode
import com.wally.musesick.ui.components.MetroTurnstileItem
import com.wally.musesick.ui.components.ThemedIcon
import com.wally.musesick.ui.components.rememberAppHaptics
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch

@Composable
fun MetroHomeExperience(
    isLocalTabSelected: Boolean,
    onSelectLocalTab: (Boolean) -> Unit,
    panoramaTitle: String = "musesick",
    favoriteArtists: List<Artist>,
    playlists: List<Playlist>,
    suggestedPlaylists: List<Playlist>,
    exploreGenrePlaylists: List<Playlist>,
    suggestedAlbums: List<Album>,
    isLoadingMoreSuggestedAlbums: Boolean,
    onLoadMoreSuggestedAlbums: () -> Unit,
    localTracks: List<Track>,
    filteredLocalTracks: List<Track>,
    recentlyPlayedTracks: List<Track> = emptyList(),
    isTrackDownloaded: (String) -> Boolean = { false },
    isLocalLoading: Boolean,
    selectedLocalFilter: String,
    onLocalFilterSelect: (String) -> Unit,
    onRefreshLocal: () -> Unit,
    onPickLocalFiles: () -> Unit,
    playbackState: PlaybackState,
    isOffline: Boolean,
    onTogglePlayPause: () -> Unit,
    onNext: () -> Unit,
    onOpenFullPlayer: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenStats: () -> Unit,
    onOpenRecentlyPlayed: () -> Unit,
    onManageFavoriteArtists: () -> Unit,
    onCreatePlaylistClick: () -> Unit,
    onImportPlaylistClick: () -> Unit,
    onArtistClick: (Artist) -> Unit,
    onOpenArtistDetail: (Artist) -> Unit = onArtistClick,
    loadingArtistRadioId: String? = null,
    onPlaylistClick: (Playlist) -> Unit,
    onPlayPlaylistDirect: (Playlist) -> Unit,
    onAlbumClick: (Album) -> Unit,
    onTrackSelect: (Track, List<Track>) -> Unit,
    onTrackLongClick: (Track) -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = MaterialTheme.colorScheme.primary
    val haptics = rememberAppHaptics()
    val pagerState = rememberPagerState(
        initialPage = if (isLocalTabSelected) 5 else 0,
        pageCount = { 6 }
    )
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(pagerState) {
        androidx.compose.runtime.snapshotFlow { pagerState.settledPage }
            .drop(1)
            .collect { haptics.perform(AppHapticKind.TICK) }
    }

    LaunchedEffect(isLocalTabSelected) {
        val target = if (isLocalTabSelected) 5 else if (pagerState.currentPage == 5) 0 else pagerState.currentPage
        if (pagerState.currentPage != target) {
            pagerState.animateScrollToPage(target)
        }
    }

    LaunchedEffect(pagerState.currentPage) {
        onSelectLocalTab(pagerState.currentPage == 5)
    }

    var showOverflow by remember { mutableStateOf(false) }
    var pivotScrollProgress by remember { mutableFloatStateOf(0f) }
    var headerOffsetPx by remember { mutableFloatStateOf(0f) }
    var headerFullHeightPx by remember { mutableFloatStateOf(0f) }

    val nestedScrollConnection = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                val dy = available.y
                // Preserve header position on horizontal tab swipes
                if (abs(dy) <= abs(available.x) || dy == 0f || headerFullHeightPx <= 0f) {
                    return Offset.Zero
                }
                val prev = headerOffsetPx
                val next = (prev + dy).coerceIn(-headerFullHeightPx, 0f)
                headerOffsetPx = next
                return Offset(0f, next - prev)
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .nestedScroll(nestedScrollConnection)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .clipToBounds()
                .layout { measurable, constraints ->
                    val placeable = measurable.measure(constraints)
                    val fullH = placeable.height.toFloat()
                    headerFullHeightPx = fullH
                    if (headerOffsetPx < -fullH) headerOffsetPx = -fullH
                    val visibleH = (fullH + headerOffsetPx).roundToInt().coerceIn(0, placeable.height)
                    layout(placeable.width, visibleH) {
                        placeable.placeRelative(0, headerOffsetPx.roundToInt())
                    }
                }
                .padding(top = 10.dp)
        ) {
            MetroPanoramaHeader(
                title = panoramaTitle,
                parallaxProgress = pivotScrollProgress,
                modifier = Modifier.fillMaxWidth()
            )
            if (isOffline) {
                Text(
                    text = "offline",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = accent,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 20.dp)
                        .background(Color.Black.copy(alpha = 0.72f))
                        .border(1.dp, accent, RectangleShape)
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        }

        MetroPivotTabs(
            tabs = listOf("for you", "playlists", "loved songs", "recently played", "downloads", "local"),
            selectedIndex = pagerState.currentPage,
            onSelectTab = { idx ->
                coroutineScope.launch { pagerState.animateScrollToPage(idx) }
            },
            pagerState = pagerState,
            onScrollProgressChanged = { progress -> pivotScrollProgress = progress },
            modifier = Modifier.padding(top = 2.dp, bottom = 6.dp)
        )

        val lovedTracks = remember(playlists) {
            playlists.find { it.title.equals("Loved Songs", ignoreCase = true) }?.tracks.orEmpty()
        }
        val downloadedTracks = remember(localTracks, playlists) {
            localTracks.filter { isTrackDownloaded(it.id) }
        }

        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) { page ->
            when (page) {
                0 -> MetroForYouPage(
                    accent = accent,
                    playbackState = playbackState,
                    favoriteArtists = favoriteArtists,
                    suggestedPlaylists = suggestedPlaylists,
                    suggestedAlbums = suggestedAlbums,
                    isLoadingMoreSuggestedAlbums = isLoadingMoreSuggestedAlbums,
                    onLoadMoreSuggestedAlbums = onLoadMoreSuggestedAlbums,
                    onArtistClick = onArtistClick,
                    onOpenArtistDetail = onOpenArtistDetail,
                    loadingArtistRadioId = loadingArtistRadioId,
                    onManageFavoriteArtists = onManageFavoriteArtists,
                    onPlaylistClick = onPlaylistClick,
                    onAlbumClick = onAlbumClick
                )
                1 -> MetroPlaylistsPage(
                    playlists = playlists,
                    exploreGenrePlaylists = exploreGenrePlaylists,
                    playingTrackId = playbackState.currentTrack?.id,
                    isPlaying = playbackState.isPlaying,
                    onPlaylistClick = onPlaylistClick,
                    onCreatePlaylistClick = onCreatePlaylistClick
                )
                2 -> MetroSimpleTrackListPage(
                    accent = accent,
                    tracks = lovedTracks,
                    emptyText = "no loved songs yet",
                    playingTrackId = playbackState.currentTrack?.id,
                    isPlaying = playbackState.isPlaying,
                    onTrackSelect = onTrackSelect,
                    onTrackLongClick = onTrackLongClick
                )
                3 -> MetroSimpleTrackListPage(
                    accent = accent,
                    tracks = recentlyPlayedTracks,
                    emptyText = "no recently played tracks",
                    playingTrackId = playbackState.currentTrack?.id,
                    isPlaying = playbackState.isPlaying,
                    onTrackSelect = onTrackSelect,
                    onTrackLongClick = onTrackLongClick
                )
                4 -> MetroSimpleTrackListPage(
                    accent = accent,
                    tracks = downloadedTracks,
                    emptyText = "no downloaded songs",
                    playingTrackId = playbackState.currentTrack?.id,
                    isPlaying = playbackState.isPlaying,
                    onTrackSelect = onTrackSelect,
                    onTrackLongClick = onTrackLongClick
                )
                else -> MetroLocalPage(
                    accent = accent,
                    allTracks = localTracks,
                    filteredTracks = filteredLocalTracks,
                    isLoading = isLocalLoading,
                    selectedFilter = selectedLocalFilter,
                    playingTrackId = playbackState.currentTrack?.id,
                    isPlaying = playbackState.isPlaying,
                    onFilterSelect = onLocalFilterSelect,
                    onRefresh = onRefreshLocal,
                    onPickFiles = onPickLocalFiles,
                    onTrackSelect = onTrackSelect,
                    onTrackLongClick = onTrackLongClick
                )
            }
        }

        Spacer(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .height(if (playbackState.currentTrack != null) 126.dp else 68.dp)
        )
    }
}

@Composable
private fun MetroForYouPage(
    accent: Color,
    playbackState: PlaybackState,
    favoriteArtists: List<Artist>,
    suggestedPlaylists: List<Playlist>,
    suggestedAlbums: List<Album>,
    isLoadingMoreSuggestedAlbums: Boolean,
    onLoadMoreSuggestedAlbums: () -> Unit,
    onArtistClick: (Artist) -> Unit,
    onOpenArtistDetail: (Artist) -> Unit,
    loadingArtistRadioId: String?,
    onManageFavoriteArtists: () -> Unit,
    onPlaylistClick: (Playlist) -> Unit,
    onAlbumClick: (Album) -> Unit
) {
    val artistTileUnit = 138.dp
    val tileUnit = 138.dp
    val tileGutter = 8.dp
    val wideTileWidth = tileUnit * 2 + tileGutter
    val fontSizes = LocalMetroFontSizes.current
    var artistMenuTargetId by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(26.dp)
    ) {

        // Favorite Artists edge-to-edge 1x1 square tiles
        item {
            MetroTurnstileItem(index = 1) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Text(
                            text = "favorite artists",
                            fontSize = fontSizes.sectionSp.sp,
                            fontWeight = FontWeight.Light,
                            letterSpacing = (-0.5).sp,
                            color = Color.White,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Visible,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "manage",
                            fontSize = (fontSizes.listSubtitleSp + 1).coerceIn(11, 22).sp,
                            fontWeight = FontWeight.Medium,
                            color = accent,
                            modifier = Modifier.clickable(onClick = onManageFavoriteArtists)
                        )
                    }
                    if (favoriteArtists.isEmpty()) {
                        MetroLiveTile(
                            title = "tap to pick favorite artists",
                            tileColor = Color(0xFF1A1A1A),
                            icon = Icons.Default.PersonAdd,
                            height = artistTileUnit,
                            onClick = onManageFavoriteArtists,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp)
                        )
                    } else {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 20.dp),
                            horizontalArrangement = Arrangement.spacedBy(tileGutter)
                        ) {
                            itemsIndexed(favoriteArtists, key = { _, a -> a.id }) { idx, artist ->
                                val fallbackColor = MetroColors.TilePalette[idx % MetroColors.TilePalette.size]
                                val isLoadingThisArtist = artist.id == loadingArtistRadioId
                                val listenersLine = remember(artist.subtitle) {
                                    val clean = artist.subtitle
                                        ?.replace(Regex("""(?i)\bartist\b\s*[•·|-]?\s*"""), "")
                                        ?.replace(Regex("""\s*[•·|-]\s*$"""), "")
                                        ?.trim()
                                        ?.takeIf { it.isNotBlank() }
                                    if (clean != null) {
                                        val countMatch = Regex("""(\d+(?:[.,]\d+)?\s*[kmbKMB]?\+?)""").find(clean)
                                        if (countMatch != null) {
                                            val countOnly = countMatch.groupValues[1].trim()
                                            "$countOnly\nmonthly audience"
                                        } else {
                                            clean
                                        }
                                    } else {
                                        null
                                    }
                                }
                                Box {
                                    MetroLiveTile(
                                        title = artist.name.lowercase(),
                                        tileColor = fallbackColor,
                                        imageUrl = artist.thumbnailUrl,
                                        height = artistTileUnit,
                                        tileMode = if (isLoadingThisArtist) MetroTileMode.STATIC else if (idx % 2 == 0) MetroTileMode.FLIP else MetroTileMode.PEEK_SLIDE,
                                        liveBackHeadline = artist.name,
                                        liveBackDetail = listenersLine,
                                        liveBackFooter = "artist",
                                        staggerSeed = idx + 11,
                                        overlayContent = if (isLoadingThisArtist) {
                                            {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxSize()
                                                        .background(Color.Black.copy(alpha = 0.56f)),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    MetroCirclingDots(
                                                        dotColor = Color.White,
                                                        ringSize = 38.dp
                                                    )
                                                }
                                            }
                                        } else {
                                            null
                                        },
                                        onClick = { onArtistClick(artist) },
                                        onLongClick = { artistMenuTargetId = artist.id },
                                        modifier = Modifier.width(artistTileUnit)
                                    )

                                    AppleDropdownMenu(
                                        expanded = artistMenuTargetId == artist.id,
                                        onDismissRequest = { artistMenuTargetId = null }
                                    ) {
                                        AppleDropdownMenuItem(
                                            text = "go to artist page",
                                            icon = Icons.Outlined.Person,
                                            onClick = {
                                                artistMenuTargetId = null
                                                onOpenArtistDetail(artist)
                                            }
                                        )
                                        AppleDropdownMenuItem(
                                            text = "play artist radio",
                                            icon = Icons.Outlined.PlayArrow,
                                            onClick = {
                                                artistMenuTargetId = null
                                                onArtistClick(artist)
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Suggested Mixes: Windows 8 Start Menu 2-row horizontal edge-to-edge tile group
        if (suggestedPlaylists.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "suggested mixes",
                        fontSize = fontSizes.sectionSp.sp,
                        fontWeight = FontWeight.Light,
                        letterSpacing = (-0.5).sp,
                        color = Color.White,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Visible,
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                    val columns = remember(suggestedPlaylists) { suggestedPlaylists.chunked(3) }
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(tileGutter)
                    ) {
                        itemsIndexed(columns) { colIdx, colItems ->
                            val wideFirst = colIdx % 2 == 0
                            Column(
                                modifier = Modifier.width(wideTileWidth),
                                verticalArrangement = Arrangement.spacedBy(tileGutter)
                            ) {
                                if (wideFirst) {
                                    MetroPlaylistLiveTile(
                                        playlist = colItems[0],
                                        seed = colIdx * 3,
                                        height = tileUnit,
                                        playingTrackId = playbackState.currentTrack?.id,
                                        isPlaying = playbackState.isPlaying,
                                        onClick = { onPlaylistClick(colItems[0]) },
                                        modifier = Modifier.width(wideTileWidth)
                                    )
                                    if (colItems.size > 1) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(tileGutter)) {
                                            colItems.drop(1).forEachIndexed { subIdx, pl ->
                                                MetroPlaylistLiveTile(
                                                    playlist = pl,
                                                    seed = colIdx * 3 + subIdx + 1,
                                                    height = tileUnit,
                                                    playingTrackId = playbackState.currentTrack?.id,
                                                    isPlaying = playbackState.isPlaying,
                                                    onClick = { onPlaylistClick(pl) },
                                                    modifier = Modifier.width(tileUnit)
                                                )
                                            }
                                        }
                                    }
                                } else {
                                    val topCount = minOf(2, colItems.size)
                                    Row(horizontalArrangement = Arrangement.spacedBy(tileGutter)) {
                                        colItems.take(topCount).forEachIndexed { subIdx, pl ->
                                            MetroPlaylistLiveTile(
                                                playlist = pl,
                                                seed = colIdx * 3 + subIdx,
                                                height = tileUnit,
                                                playingTrackId = playbackState.currentTrack?.id,
                                                isPlaying = playbackState.isPlaying,
                                                onClick = { onPlaylistClick(pl) },
                                                modifier = Modifier.width(tileUnit)
                                            )
                                        }
                                    }
                                    if (colItems.size > 2) {
                                        MetroPlaylistLiveTile(
                                            playlist = colItems[2],
                                            seed = colIdx * 3 + 2,
                                            height = tileUnit,
                                            playingTrackId = playbackState.currentTrack?.id,
                                            isPlaying = playbackState.isPlaying,
                                            onClick = { onPlaylistClick(colItems[2]) },
                                            modifier = Modifier.width(wideTileWidth)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Suggested Albums: Windows 8 Start Menu 2-row horizontal edge-to-edge tile group
        if (suggestedAlbums.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Text(
                            text = "suggested albums",
                            fontSize = fontSizes.sectionSp.sp,
                            fontWeight = FontWeight.Light,
                            letterSpacing = (-0.5).sp,
                            color = Color.White,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Visible,
                            modifier = Modifier.weight(1f)
                        )
                        if (isLoadingMoreSuggestedAlbums) {
                            MetroCirclingDots(
                                dotColor = Color.White,
                                ringSize = 18.dp,
                                dotRadius = 1.6.dp
                            )
                        } else {
                            Text(
                                text = "more",
                                fontSize = (fontSizes.listSubtitleSp + 1).coerceIn(11, 22).sp,
                                fontWeight = FontWeight.Medium,
                                color = accent,
                                modifier = Modifier.clickable(onClick = onLoadMoreSuggestedAlbums)
                            )
                        }
                    }
                    val albumColumns = remember(suggestedAlbums) { suggestedAlbums.chunked(3) }
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(tileGutter)
                    ) {
                        itemsIndexed(albumColumns) { colIdx, colAlbums ->
                            val wideFirst = colIdx % 2 == 1
                            Column(
                                modifier = Modifier.width(wideTileWidth),
                                verticalArrangement = Arrangement.spacedBy(tileGutter)
                            ) {
                                if (wideFirst) {
                                    MetroAlbumLiveTile(
                                        album = colAlbums[0],
                                        seed = colIdx * 3 + 2,
                                        height = tileUnit,
                                        playbackState = playbackState,
                                        onClick = { onAlbumClick(colAlbums[0]) },
                                        modifier = Modifier.width(wideTileWidth)
                                    )
                                    if (colAlbums.size > 1) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(tileGutter)) {
                                            colAlbums.drop(1).forEachIndexed { subIdx, album ->
                                                MetroAlbumLiveTile(
                                                    album = album,
                                                    seed = colIdx * 3 + subIdx + 3,
                                                    height = tileUnit,
                                                    playbackState = playbackState,
                                                    onClick = { onAlbumClick(album) },
                                                    modifier = Modifier.width(tileUnit)
                                                )
                                            }
                                        }
                                    }
                                } else {
                                    val topCount = minOf(2, colAlbums.size)
                                    Row(horizontalArrangement = Arrangement.spacedBy(tileGutter)) {
                                        colAlbums.take(topCount).forEachIndexed { subIdx, album ->
                                            MetroAlbumLiveTile(
                                                album = album,
                                                seed = colIdx * 3 + subIdx + 2,
                                                height = tileUnit,
                                                playbackState = playbackState,
                                                onClick = { onAlbumClick(album) },
                                                modifier = Modifier.width(tileUnit)
                                            )
                                        }
                                    }
                                    if (colAlbums.size > 2) {
                                        MetroAlbumLiveTile(
                                            album = colAlbums[2],
                                            seed = colIdx * 3 + 4,
                                            height = tileUnit,
                                            playbackState = playbackState,
                                            onClick = { onAlbumClick(colAlbums[2]) },
                                            modifier = Modifier.width(wideTileWidth)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun MetroPlaylistLiveTile(
    playlist: Playlist,
    seed: Int,
    height: androidx.compose.ui.unit.Dp,
    playingTrackId: String?,
    isPlaying: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tileColor = MetroColors.TilePalette[(playlist.title.hashCode().let { if (it < 0) -it else it } + seed) % MetroColors.TilePalette.size]
    val rawHero = playlist.imageUri ?: playlist.tracks.firstOrNull { !it.thumbnailUrl.isNullOrBlank() }?.thumbnailUrl
    val heroImage = YouTubeRepository.toHighResThumbnailUrl(rawHero) ?: rawHero
    val liveSlides = remember(playlist.id, playlist.tracks, heroImage) {
        val slides = mutableListOf<MetroLiveSlide>()
        if (!heroImage.isNullOrBlank()) {
            slides.add(MetroLiveSlide(imageUrl = heroImage))
        }
        playlist.tracks
            .distinctBy { it.id }
            .take(8)
            .forEach { track ->
                val highResTrackImg = track.highResThumbnailUrl?.takeIf { it.isNotBlank() }
                    ?: YouTubeRepository.toHighResThumbnailUrl(track.thumbnailUrl)?.takeIf { it.isNotBlank() }
                    ?: track.thumbnailUrl?.takeIf { it.isNotBlank() }
                    ?: heroImage
                slides.add(
                    MetroLiveSlide(
                        imageUrl = highResTrackImg,
                        headline = track.title,
                        detail = "${track.artist} • ${playlist.title}"
                    )
                )
            }
        if (slides.isEmpty()) {
            slides.add(MetroLiveSlide(imageUrl = null))
        }
        slides
    }
    val mode = if (liveSlides.size > 1) MetroTileMode.SWIPE_SONGS else MetroTileMode.FLIP
    val previewTrack = playlist.tracks.firstOrNull()
    MetroLiveTile(
        title = playlist.title.lowercase(),
        tileColor = tileColor,
        imageUrl = heroImage,
        badgeText = if (playlist.tracks.isNotEmpty()) "${playlist.tracks.size}" else null,
        icon = Icons.AutoMirrored.Filled.QueueMusic,
        height = height,
        tileMode = mode,
        liveSlides = liveSlides,
        liveBackHeadline = previewTrack?.title ?: playlist.title,
        liveBackDetail = previewTrack?.let { "${it.artist} • ${playlist.tracks.size} tracks" } ?: "curated mix",
        staggerSeed = seed,
        onClick = onClick,
        modifier = modifier
    )
}

@Composable
private fun MetroAlbumLiveTile(
    album: Album,
    seed: Int,
    height: androidx.compose.ui.unit.Dp,
    playbackState: PlaybackState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tileColor = MetroColors.TilePalette[(album.title.hashCode().let { if (it < 0) -it else it } + seed) % MetroColors.TilePalette.size]
    MetroLiveTile(
        title = album.title.lowercase(),
        tileColor = tileColor,
        imageUrl = album.thumbnailUrl,
        icon = Icons.Default.Album,
        height = height,
        tileMode = if (seed % 2 == 0) MetroTileMode.FLIP else MetroTileMode.PEEK_SLIDE,
        liveBackHeadline = album.title,
        liveBackDetail = album.artist,
        liveBackFooter = album.year?.takeIf { it.isNotBlank() } ?: "",
        staggerSeed = seed + 30,
        onClick = onClick,
        modifier = modifier
    )
}

@Composable
private fun MetroPlaylistsPage(
    playlists: List<Playlist>,
    exploreGenrePlaylists: List<Playlist>,
    playingTrackId: String?,
    isPlaying: Boolean,
    onPlaylistClick: (Playlist) -> Unit,
    onCreatePlaylistClick: () -> Unit
) {
    val fontSizes = LocalMetroFontSizes.current
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp)
    ) {
        if (exploreGenrePlaylists.isNotEmpty()) {
            item {
                Text(
                    text = "explore genres",
                    fontSize = fontSizes.sectionSp.sp,
                    fontWeight = FontWeight.Light,
                    letterSpacing = (-0.5).sp,
                    color = Color.White,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Visible
                )
            }
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    itemsIndexed(exploreGenrePlaylists, key = { _, p -> p.id }) { idx, playlist ->
                        MetroPlaylistLiveTile(
                            playlist = playlist,
                            seed = idx,
                            height = 116.dp,
                            playingTrackId = playingTrackId,
                            isPlaying = isPlaying,
                            onClick = { onPlaylistClick(playlist) },
                            modifier = Modifier.width(152.dp)
                        )
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = "your playlists",
                    fontSize = fontSizes.sectionSp.sp,
                    fontWeight = FontWeight.Light,
                    letterSpacing = (-0.5).sp,
                    color = Color.White,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Visible,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "+ new",
                    fontSize = (fontSizes.listSubtitleSp + 1).coerceIn(11, 22).sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.clickable(onClick = onCreatePlaylistClick)
                )
            }
        }

        if (playlists.isEmpty()) {
            item {
                MetroLiveTile(
                    title = "create your first playlist",
                    tileColor = MaterialTheme.colorScheme.primary,
                    icon = Icons.AutoMirrored.Filled.QueueMusic,
                    height = 110.dp,
                    onClick = onCreatePlaylistClick,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        } else {
            val rows = playlists.chunked(2)
            items(rows) { rowPlaylists ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowPlaylists.forEachIndexed { idx, playlist ->
                        MetroPlaylistLiveTile(
                            playlist = playlist,
                            seed = idx + 10,
                            height = 158.dp,
                            playingTrackId = playingTrackId,
                            isPlaying = isPlaying,
                            onClick = { onPlaylistClick(playlist) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (rowPlaylists.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MetroLocalPage(
    accent: Color,
    allTracks: List<Track>,
    filteredTracks: List<Track>,
    isLoading: Boolean,
    selectedFilter: String,
    playingTrackId: String?,
    isPlaying: Boolean,
    onFilterSelect: (String) -> Unit,
    onRefresh: () -> Unit,
    onPickFiles: () -> Unit,
    onTrackSelect: (Track, List<Track>) -> Unit,
    onTrackLongClick: (Track) -> Unit
) {
    val filters = listOf("ALL", "DOWNLOADED", "FLAC", "MP3", "M4A", "WAV")
    val haptics = rememberAppHaptics()
    val fontSizes = LocalMetroFontSizes.current

    Column(modifier = Modifier.fillMaxSize()) {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(filters) { filter ->
                val selected = selectedFilter.equals(filter, ignoreCase = true)
                Box(
                    modifier = Modifier
                        .background(if (selected) accent else Color.Black)
                        .border(
                            width = 1.dp,
                            color = if (selected) accent else Color.White.copy(alpha = 0.4f),
                            shape = RectangleShape
                        )
                        .clickable { haptics.trigger(AppHapticKind.TICK) { onFilterSelect(filter) } }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = filter.lowercase(),
                        fontSize = 13.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                        color = Color.White
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${filteredTracks.size} of ${allTracks.size} tracks",
                fontSize = 13.sp,
                color = MetroColors.SubtleText
            )
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { haptics.trigger(AppHapticKind.CLICK, onPickFiles) }
                ) {
                    Icon(
                        imageVector = Icons.Default.FolderOpen,
                        contentDescription = "Import",
                        tint = accent,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("add", fontSize = 13.sp, color = accent)
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { haptics.trigger(AppHapticKind.CLICK, onRefresh) }
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Refresh",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("scan", fontSize = 13.sp, color = Color.White)
                }
            }
        }

        if (isLoading && filteredTracks.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                MetroCirclingDots(
                    dotColor = Color.White,
                    ringSize = 38.dp,
                    dotRadius = 2.8.dp
                )
            }
        } else if (filteredTracks.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "no local or downloaded tracks",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Light,
                    color = MetroColors.SubtleText
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp)
            ) {
                items(filteredTracks, key = { it.id }) { track ->
                    val isCurrent = track.id == playingTrackId
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .combinedClickable(
                                onClick = { haptics.trigger(AppHapticKind.CLICK) { onTrackSelect(track, filteredTracks) } },
                                onLongClick = { haptics.trigger(AppHapticKind.LONG_PRESS) { onTrackLongClick(track) } }
                            )
                            .padding(vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .background(Color(0xFF141414))
                                .clip(RectangleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            if (!track.thumbnailUrl.isNullOrBlank()) {
                                AsyncImage(
                                    model = track.thumbnailUrl,
                                    contentDescription = track.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.MusicNote,
                                    contentDescription = null,
                                    tint = MetroColors.SubtleText,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            if (isCurrent) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Brush.verticalGradient(listOf(accent.copy(alpha = 0.55f), accent.copy(alpha = 0.55f)))),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (isPlaying) Icons.Default.GraphicEq else Icons.Default.MusicNote,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clipToBounds()
                        ) {
                            Text(
                                text = track.title,
                                fontSize = fontSizes.listTitleSp.sp,
                                fontWeight = if (isCurrent) FontWeight.Medium else FontWeight.Light,
                                color = if (isCurrent) accent else Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "${track.artist} • ${track.formattedDuration}",
                                fontSize = fontSizes.listSubtitleSp.sp,
                                color = MetroColors.SubtleText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        IconButton(onClick = { haptics.trigger(AppHapticKind.TICK) { onTrackLongClick(track) } }) {
                            Icon(
                                imageVector = Icons.Default.MoreVert,
                                contentDescription = "Options",
                                tint = MetroColors.SubtleText,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    HorizontalDivider(
                        color = Color.White.copy(alpha = 0.08f),
                        thickness = 0.5.dp
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MetroSimpleTrackListPage(
    accent: Color,
    tracks: List<Track>,
    emptyText: String,
    playingTrackId: String?,
    isPlaying: Boolean,
    onTrackSelect: (Track, List<Track>) -> Unit,
    onTrackLongClick: (Track) -> Unit
) {
    if (tracks.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = emptyText,
                fontSize = 18.sp,
                fontWeight = FontWeight.Light,
                color = MetroColors.SubtleText
            )
        }
        return
    }

    val haptics = rememberAppHaptics()
    val fontSizes = LocalMetroFontSizes.current
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp)
    ) {
        itemsIndexed(tracks, key = { idx, t -> "${t.id}_$idx" }) { _, track ->
            val isCurrent = track.id == playingTrackId
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .combinedClickable(
                        onClick = { haptics.trigger(AppHapticKind.CLICK) { onTrackSelect(track, tracks) } },
                        onLongClick = { haptics.trigger(AppHapticKind.LONG_PRESS) { onTrackLongClick(track) } }
                    )
                    .padding(vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .background(Color(0xFF141414))
                        .clip(RectangleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (!track.thumbnailUrl.isNullOrBlank()) {
                        AsyncImage(
                            model = track.thumbnailUrl,
                            contentDescription = track.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        ThemedIcon(
                            imageVector = Icons.Outlined.MusicNote,
                            contentDescription = null,
                            tint = MetroColors.SubtleText,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    if (isCurrent) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(accent.copy(alpha = 0.55f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Default.GraphicEq else Icons.Default.MusicNote,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clipToBounds()
                ) {
                    Text(
                        text = track.title,
                        fontSize = fontSizes.listTitleSp.sp,
                        fontWeight = if (isCurrent) FontWeight.Medium else FontWeight.Light,
                        color = if (isCurrent) accent else Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${track.artist} • ${track.formattedDuration}",
                        fontSize = fontSizes.listSubtitleSp.sp,
                        color = MetroColors.SubtleText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                IconButton(onClick = { haptics.trigger(AppHapticKind.TICK) { onTrackLongClick(track) } }) {
                    ThemedIcon(
                        imageVector = Icons.Outlined.MoreVert,
                        contentDescription = "Options",
                        tint = MetroColors.SubtleText,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            HorizontalDivider(
                color = Color.White.copy(alpha = 0.08f),
                thickness = 0.5.dp
            )
        }
    }
}
