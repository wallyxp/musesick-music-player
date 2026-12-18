package com.wally.musesick.ui.screens

import com.wally.musesick.ui.components.LocalAppHazeState
import com.wally.musesick.ui.components.MetroCirclingDots
import com.wally.musesick.ui.components.MetroHorizontalDots
import com.wally.musesick.ui.components.ThemedIcon
import com.wally.musesick.ui.components.frostedGlassBlur
import com.wally.musesick.ui.components.themedGlassBorder
import com.wally.musesick.ui.components.themedGlassFallbackColor
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.haze

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.RectangleShape
import com.wally.musesick.ui.theme.LocalAppTheme
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.Album
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.wally.musesick.R
import com.wally.musesick.model.Album
import com.wally.musesick.model.AppTheme
import com.wally.musesick.model.Artist
import com.wally.musesick.model.Playlist
import com.wally.musesick.model.RecentSearchItem
import com.wally.musesick.model.RecentSearchType
import com.wally.musesick.model.SearchFilter
import com.wally.musesick.model.SearchResult
import com.wally.musesick.model.Track
import com.wally.musesick.repository.YouTubeRepository
import com.wally.musesick.ui.components.AppleMenuCardBg
import com.wally.musesick.ui.components.AppleMenuHairline
import com.wally.musesick.ui.components.AppleMenuMutedText
import com.wally.musesick.ui.components.AppleMusicSecondaryButton
import com.wally.musesick.ui.components.AppHapticKind
import com.wally.musesick.ui.components.GlassBackButton
import com.wally.musesick.ui.components.glassBackButtonDiameter
import com.wally.musesick.ui.components.rememberAppHaptics

private data class BrowseCategoryCard(
    val title: String,
    val query: String,
    val colorStart: Color,
    val colorEnd: Color,
    val artworkUrl: String? = null
)

private val DefaultBrowseCategories = listOf(
    BrowseCategoryCard("Pop", "Top Pop hits", Color(0xFF1E6F50), Color(0xFF0E3B2B)),
    BrowseCategoryCard("Hip-Hop", "Hip-Hop Rap hits", Color(0xFFBA5D07), Color(0xFF6B3203)),
    BrowseCategoryCard("Rock", "Rock classics hits", Color(0xFF9E1F28), Color(0xFF530F15)),
    BrowseCategoryCard("R&B", "R&B Soul hits", Color(0xFF7D3C98), Color(0xFF421E52)),
    BrowseCategoryCard("Electronic", "Electronic Dance hits", Color(0xFF0D7377), Color(0xFF073E40)),
    BrowseCategoryCard("Indie", "Indie Alternative mix", Color(0xFFB03A66), Color(0xFF5C1D35)),
    BrowseCategoryCard("Chill", "Chill Relaxing music", Color(0xFF28587B), Color(0xFF142E42)),
    BrowseCategoryCard("Workout", "Workout Energy mix", Color(0xFF8D4004), Color(0xFF472002)),
    BrowseCategoryCard("Jazz", "Jazz classics mix", Color(0xFF4A5568), Color(0xFF232933)),
    BrowseCategoryCard("Focus", "Instrumental Focus music", Color(0xFF3D5A45), Color(0xFF1D2E22)),
    BrowseCategoryCard("Acoustic", "Acoustic Chill sessions", Color(0xFF8E5572), Color(0xFF492B3A)),
    BrowseCategoryCard("Lo-Fi", "Lo-Fi beats chill", Color(0xFF433878), Color(0xFF211B3D))
)

@Composable
fun SearchScreen(
    searchQuery: String,
    searchResult: SearchResult,
    searchSuggestions: List<String> = emptyList(),
    selectedFilter: SearchFilter = SearchFilter.ALL,
    recentSearches: List<RecentSearchItem>,
    exploreGenrePlaylists: List<Playlist> = emptyList(),
    browseCategoryCovers: Map<String, String> = emptyMap(),
    isLoading: Boolean,
    playingTrackId: String? = null,
    isPlaying: Boolean = false,
    onSearchQueryChange: (String) -> Unit,
    onSubmitSearch: (String) -> Unit = {},
    onFilterSelected: (SearchFilter) -> Unit = {},
    onRecordRecentArtist: (Artist) -> Unit = {},
    onRecordRecentAlbum: (Album) -> Unit = {},
    onRecordRecentTrack: (Track) -> Unit = {},
    onRecordRecentPlaylist: (Playlist) -> Unit = {},
    onRemoveRecentSearch: (String) -> Unit,
    onClearRecentSearches: () -> Unit,
    onArtistClick: (Artist) -> Unit,
    onAlbumClick: (Album) -> Unit,
    onPlaylistClick: (Playlist) -> Unit = {},
    onSongClick: (Track, List<Track>) -> Unit,
    onSongLongClick: ((Track) -> Unit)? = null,
    onBack: () -> Unit,
    isTrackDownloaded: (String) -> Boolean = { false },
    appTheme: AppTheme = AppTheme.DEFAULT,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current
    val focusRequester = remember { FocusRequester() }
    val searchHazeState = remember { HazeState() }
    val backButtonDiameter = glassBackButtonDiameter(appTheme)

    LaunchedEffect(Unit) {
        if (searchQuery.isEmpty()) {
            focusRequester.requestFocus()
        }
    }

    val browseCategories = remember(exploreGenrePlaylists, browseCategoryCovers) {
        val dynamic = exploreGenrePlaylists.take(6).mapIndexed { index, pl ->
            val palette = DefaultBrowseCategories[index % DefaultBrowseCategories.size]
            val art = YouTubeRepository.toCompactThumbnailUrl(pl.imageUri) ?: pl.imageUri
            BrowseCategoryCard(
                title = pl.title.removePrefix("Top ").trim().ifBlank { pl.title },
                query = pl.title,
                colorStart = palette.colorStart,
                colorEnd = palette.colorEnd,
                artworkUrl = art
            )
        }
        val existingTitles = dynamic.map { it.title.lowercase() }.toSet()
        val defaults = DefaultBrowseCategories
            .filterNot { it.title.lowercase() in existingTitles }
            .map { cat ->
                val cachedCover = browseCategoryCovers[cat.title.lowercase()]
                if (cachedCover != null) {
                    cat.copy(artworkUrl = YouTubeRepository.toCompactThumbnailUrl(cachedCover) ?: cachedCover)
                } else {
                    cat
                }
            }
        dynamic + defaults
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // 1. Scrollable Search Body captured by searchHazeState so floating frosted search bar blurs cards underneath
        Box(
            modifier = Modifier
                .fillMaxSize()
                .haze(state = searchHazeState)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(
                        top = if (searchQuery.isNotBlank()) backButtonDiameter + 58.dp else backButtonDiameter + 16.dp
                    )
            ) {
                if (searchQuery.isBlank()) {
                    SpotifyEmptySearchBody(
                        recentSearches = recentSearches,
                        browseCategories = browseCategories,
                        playingTrackId = playingTrackId,
                        appTheme = appTheme,
                        onRecentItemClick = { item ->
                            focusManager.clearFocus()
                            when (item.type) {
                                RecentSearchType.ARTIST -> item.artist?.let { artist ->
                                    onRecordRecentArtist(artist)
                                    onArtistClick(artist)
                                }
                                RecentSearchType.ALBUM -> item.album?.let { album ->
                                    onRecordRecentAlbum(album)
                                    onAlbumClick(album)
                                }
                                RecentSearchType.SONG -> item.track?.let { track ->
                                    onRecordRecentTrack(track)
                                    onSongClick(track, listOf(track))
                                }
                                RecentSearchType.PLAYLIST -> item.playlist?.let { pl ->
                                    onRecordRecentPlaylist(pl)
                                    onPlaylistClick(pl)
                                }
                                RecentSearchType.QUERY -> onSubmitSearch(item.title)
                            }
                        },
                        onRemoveRecentSearch = onRemoveRecentSearch,
                        onClearRecentSearches = onClearRecentSearches,
                        onBrowseCategoryClick = { category ->
                            focusManager.clearFocus()
                            onSubmitSearch(category.query)
                        }
                    )
                } else {
                    val hasResults = searchResult.artists.isNotEmpty() ||
                        searchResult.albums.isNotEmpty() ||
                        searchResult.songs.isNotEmpty() ||
                        searchResult.playlists.isNotEmpty()

                    if (isLoading && hasResults) {
                        if (appTheme == AppTheme.METRO) {
                            MetroHorizontalDots(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 2.dp),
                                dotColor = MaterialTheme.colorScheme.primary,
                                dotRadius = 2.4.dp,
                                barHeight = 10.dp
                            )
                        } else {
                            LinearProgressIndicator(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(2.dp),
                                color = MaterialTheme.colorScheme.primary,
                                trackColor = Color.Transparent
                            )
                        }
                    }

                    if (isLoading && !hasResults) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            MetroCirclingDots(
                                dotColor = Color.White,
                                ringSize = 44.dp,
                                dotRadius = 3.2.dp
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = if (appTheme == AppTheme.METRO) "searching..." else "Searching...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (appTheme == AppTheme.METRO) Color.White.copy(alpha = 0.72f) else AppleMenuMutedText
                            )
                        }
                    }
                } else if (!hasResults) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        SearchSuggestionsStrip(
                            suggestions = searchSuggestions,
                            onSuggestionClick = { s ->
                                focusManager.clearFocus()
                                onSubmitSearch(s)
                            }
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "Couldn't find \"$searchQuery\"",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Try searching another song, artist, album, or playlist",
                                    fontSize = 13.sp,
                                    color = AppleMenuMutedText
                                )
                            }
                        }
                    }
                } else {
                    SpotifyResultsFeed(
                        searchQuery = searchQuery,
                        searchResult = searchResult,
                        searchSuggestions = searchSuggestions,
                        selectedFilter = selectedFilter,
                        playingTrackId = playingTrackId,
                        isPlaying = isPlaying,
                        isTrackDownloaded = isTrackDownloaded,
                        onSuggestionClick = { s ->
                            focusManager.clearFocus()
                            onSubmitSearch(s)
                        },
                        onFilterSelected = onFilterSelected,
                        onArtistClick = { artist ->
                            focusManager.clearFocus()
                            onRecordRecentArtist(artist)
                            onArtistClick(artist)
                        },
                        onAlbumClick = { album ->
                            focusManager.clearFocus()
                            onRecordRecentAlbum(album)
                            onAlbumClick(album)
                        },
                        onPlaylistClick = { playlist ->
                            focusManager.clearFocus()
                            onRecordRecentPlaylist(playlist)
                            onPlaylistClick(playlist)
                        },
                        onSongClick = { track, queue ->
                            focusManager.clearFocus()
                            onRecordRecentTrack(track)
                            onSongClick(track, queue)
                        },
                        onSongLongClick = onSongLongClick
                    )
                }
            }
        }
        }

        // 2. Floating Frosted Glass Search Header & Filter Chips
        CompositionLocalProvider(LocalAppHazeState provides searchHazeState) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GlassBackButton(onClick = onBack)
                    Spacer(modifier = Modifier.width(8.dp))

                    val isMetroSearch = appTheme == AppTheme.METRO
                    val searchShape = if (isMetroSearch) RectangleShape else RoundedCornerShape(backButtonDiameter / 2)
                    Surface(
                        shape = searchShape,
                        color = if (isMetroSearch) Color.Black else Color.Transparent,
                        border = if (isMetroSearch) BorderStroke(1.5.dp, Color.White) else themedGlassBorder(appTheme),
                        tonalElevation = 0.dp,
                        shadowElevation = if (isMetroSearch) 0.dp else 10.dp,
                        modifier = Modifier
                            .weight(1f)
                            .height(backButtonDiameter)
                            .padding(end = 6.dp)
                            .clip(searchShape)
                            .let { mod ->
                                if (isMetroSearch) mod else mod.frostedGlassBlur(
                                    hazeState = searchHazeState,
                                    tintColor = Color(0x7018181C),
                                    blurRadius = 24.dp
                                )
                            }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ThemedIcon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Search",
                                tint = Color.White.copy(alpha = 0.88f),
                                modifier = Modifier.size(19.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                modifier = Modifier.weight(1f),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                if (searchQuery.isEmpty()) {
                                    Text(
                                        text = "What do you want to listen to?",
                                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp),
                                        color = Color.White.copy(alpha = 0.65f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                BasicTextField(
                                    value = searchQuery,
                                    onValueChange = onSearchQueryChange,
                                    singleLine = true,
                                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                                        fontSize = 14.sp,
                                        color = Color.White
                                    ),
                                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                    keyboardActions = KeyboardActions(
                                        onSearch = {
                                            if (searchQuery.isNotBlank()) {
                                                onSubmitSearch(searchQuery)
                                            }
                                            focusManager.clearFocus()
                                        }
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .focusRequester(focusRequester)
                                )
                            }
                            if (searchQuery.isNotEmpty()) {
                                Spacer(modifier = Modifier.width(4.dp))
                                IconButton(
                                    onClick = { onSearchQueryChange("") },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Clear text",
                                        tint = Color.White.copy(alpha = 0.88f),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Frosted Filter chips row visible whenever query is active
                if (searchQuery.isNotBlank()) {
                    LazyRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clipToBounds()
                            .padding(bottom = 8.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(SearchFilter.entries, key = { it.name }) { filter ->
                            val selected = selectedFilter == filter
                            val chipBg = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent
                            val chipBorder = if (selected) null else themedGlassBorder(appTheme)
                            val chipTextColor = if (selected) {
                                com.wally.musesick.ui.components.appleAccentContrastColor(MaterialTheme.colorScheme.primary)
                            } else {
                                Color.White
                            }
                            val isMetroSearch = appTheme == AppTheme.METRO
                            val chipShape = if (isMetroSearch) RectangleShape else CircleShape
                            Box(
                                modifier = Modifier
                                    .clip(chipShape)
                                    .then(
                                        if (isMetroSearch) {
                                            Modifier
                                                .background(if (selected) chipBg else Color.Black)
                                                .border(
                                                    width = 1.dp,
                                                    color = if (selected) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = 0.45f),
                                                    shape = RectangleShape
                                                )
                                        } else if (selected) {
                                            Modifier.background(chipBg)
                                        } else {
                                            Modifier
                                                .frostedGlassBlur(
                                                    hazeState = searchHazeState,
                                                    tintColor = Color(0x6818181C),
                                                    blurRadius = 18.dp
                                                )
                                                .then(
                                                    if (chipBorder != null) Modifier.border(chipBorder, CircleShape) else Modifier
                                                )
                                        }
                                    )
                                    .clickable { onFilterSelected(filter) }
                                    .padding(horizontal = 16.dp, vertical = 7.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (isMetroSearch) filter.label.lowercase() else filter.label,
                                    fontSize = 13.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = chipTextColor,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SpotifyEmptySearchBody(
    recentSearches: List<RecentSearchItem>,
    browseCategories: List<BrowseCategoryCard>,
    playingTrackId: String?,
    appTheme: AppTheme,
    onRecentItemClick: (RecentSearchItem) -> Unit,
    onRemoveRecentSearch: (String) -> Unit,
    onClearRecentSearches: () -> Unit,
    onBrowseCategoryClick: (BrowseCategoryCard) -> Unit
) {
    val categoryPairs = remember(browseCategories) { browseCategories.chunked(2) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 180.dp)
    ) {
        if (recentSearches.isNotEmpty()) {
            item(key = "recent_header", contentType = "header") {
                val isMetro = appTheme == AppTheme.METRO
                Text(
                    text = if (isMetro) "recent searches" else "Recent searches",
                    fontSize = if (isMetro) 26.sp else 18.sp,
                    fontWeight = if (isMetro) FontWeight.Light else FontWeight.Bold,
                    letterSpacing = if (isMetro) (-0.5).sp else 0.sp,
                    color = Color.White,
                    modifier = Modifier.padding(start = 18.dp, end = 18.dp, top = if (isMetro) 16.dp else 12.dp, bottom = if (isMetro) 12.dp else 8.dp)
                )
            }

            items(
                items = recentSearches,
                key = { it.key },
                contentType = { "recent_entity" }
            ) { item ->
                SpotifyRecentSearchRow(
                    item = item,
                    isActiveTrack = item.type == RecentSearchType.SONG && item.track?.id == playingTrackId,
                    onClick = { onRecentItemClick(item) },
                    onRemove = { onRemoveRecentSearch(item.key) }
                )
            }

            item(key = "clear_recent_btn", contentType = "clear_btn") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp, bottom = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    AppleMusicSecondaryButton(
                        onClick = onClearRecentSearches,
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = "Clear recent searches",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        } else {
            item(key = "recent_empty_hint", contentType = "hint") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (appTheme == AppTheme.AQUA) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_aquacry_outline),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.65f),
                            modifier = Modifier.size(34.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                    } else if (appTheme == AppTheme.KENJI) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_kenji_outline),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.72f),
                            modifier = Modifier.size(34.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                    } else {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(AppleMenuCardBg)
                                .border(0.6.dp, AppleMenuHairline, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.History,
                                contentDescription = null,
                                tint = AppleMenuMutedText,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                    }
                    Column {
                        Text(
                            text = "Play what you love",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "Search for artists, songs, albums, and playlists",
                            fontSize = 12.5.sp,
                            color = AppleMenuMutedText
                        )
                    }
                }
            }
        }

        item(key = "browse_all_header", contentType = "header") {
            Text(
                text = "Browse all",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier.padding(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 10.dp)
            )
        }

        itemsIndexed(
            items = categoryPairs,
            key = { index, pair -> "browse_row_${index}_${pair.firstOrNull()?.title}" },
            contentType = { _, _ -> "browse_pair" }
        ) { _, pair ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                pair.forEach { category ->
                    SpotifyBrowseTile(
                        category = category,
                        onClick = { onBrowseCategoryClick(category) },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (pair.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun SpotifyRecentSearchRow(
    item: RecentSearchItem,
    isActiveTrack: Boolean,
    onClick: () -> Unit,
    onRemove: () -> Unit
) {
    val isMetro = LocalAppTheme.current == AppTheme.METRO
    val haptics = rememberAppHaptics()
    val isArtist = item.type == RecentSearchType.ARTIST
    val artShape = when {
        isMetro -> RectangleShape
        isArtist -> CircleShape
        else -> RoundedCornerShape(6.dp)
    }
    val thumb = YouTubeRepository.toLowResThumbnailUrl(item.thumbnailUrl) ?: item.thumbnailUrl

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { haptics.trigger(AppHapticKind.CLICK, onClick) }
            .padding(start = 18.dp, end = 8.dp, top = 7.dp, bottom = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(50.dp)
                .clip(artShape)
                .background(if (item.type == RecentSearchType.QUERY) Color(0xFF232327) else AppleMenuCardBg)
                .border(0.5.dp, AppleMenuHairline, artShape),
            contentAlignment = Alignment.Center
        ) {
            if (!thumb.isNullOrBlank()) {
                AsyncImage(
                    model = thumb,
                    contentDescription = item.title,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                val fallbackIcon = when (item.type) {
                    RecentSearchType.ARTIST -> Icons.Default.Person
                    RecentSearchType.ALBUM -> Icons.Default.Album
                    RecentSearchType.SONG -> Icons.Default.MusicNote
                    RecentSearchType.PLAYLIST -> Icons.AutoMirrored.Filled.QueueMusic
                    RecentSearchType.QUERY -> Icons.Default.History
                }
                Icon(
                    imageVector = fallbackIcon,
                    contentDescription = null,
                    tint = if (item.type == RecentSearchType.QUERY) AppleMenuMutedText else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.title,
                fontSize = 15.sp,
                fontWeight = if (isActiveTrack) FontWeight.Bold else FontWeight.Medium,
                color = if (isActiveTrack) MaterialTheme.colorScheme.primary else Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!item.subtitle.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = item.subtitle,
                    fontSize = 12.5.sp,
                    color = AppleMenuMutedText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        IconButton(
            onClick = onRemove,
            modifier = Modifier.size(38.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Remove from recent searches",
                tint = AppleMenuMutedText,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun SpotifyBrowseTile(
    category: BrowseCategoryCard,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isMetro = LocalAppTheme.current == AppTheme.METRO
    val tileShape = if (isMetro) RectangleShape else RoundedCornerShape(10.dp)
    Box(
        modifier = modifier
            .height(94.dp)
            .clip(tileShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(category.colorStart, category.colorEnd)
                )
            )
            .border(if (isMetro) 1.dp else 0.4.dp, Color.White.copy(alpha = if (isMetro) 0.24f else 0.14f), tileShape)
            .clickable(onClick = onClick)
    ) {
        // Signature tilted album art peeking at the bottom-right corner
        val context = LocalContext.current
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset(x = 12.dp, y = 8.dp)
                .size(64.dp)
                .graphicsLayer { rotationZ = 24f }
                .clip(if (isMetro) RectangleShape else RoundedCornerShape(6.dp))
                .background(Color.Black.copy(alpha = 0.25f))
        ) {
            if (!category.artworkUrl.isNullOrBlank()) {
                val request = remember(category.artworkUrl) {
                    ImageRequest.Builder(context)
                        .data(category.artworkUrl)
                        .size(192, 192)
                        .crossfade(false)
                        .build()
                }
                AsyncImage(
                    model = request,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    ThemedIcon(
                        imageVector = Icons.Default.MusicNote,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.7f),
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
        }

        Text(
            text = category.title,
            fontSize = 15.5.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 12.dp, top = 12.dp, end = 52.dp)
        )
    }
}

@Composable
private fun SearchSuggestionsStrip(
    suggestions: List<String>,
    onSuggestionClick: (String) -> Unit
) {
    if (suggestions.isEmpty()) return
    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(suggestions, key = { "sug_$it" }) { suggestion ->
            val isMetroSug = LocalAppTheme.current == AppTheme.METRO
            Surface(
                onClick = { onSuggestionClick(suggestion) },
                shape = if (isMetroSug) RectangleShape else RoundedCornerShape(16.dp),
                color = if (isMetroSug) Color.Black else Color(0xFF161618),
                border = BorderStroke(if (isMetroSug) 1.dp else 0.5.dp, if (isMetroSug) Color.White.copy(alpha = 0.3f) else AppleMenuHairline)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ThemedIcon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = AppleMenuMutedText,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = suggestion,
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.88f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

private sealed class TopResultCandidate {
    data class ArtistTop(val artist: Artist) : TopResultCandidate()
    data class SongTop(val track: Track) : TopResultCandidate()
    data class AlbumTop(val album: Album) : TopResultCandidate()
    data class PlaylistTop(val playlist: Playlist) : TopResultCandidate()
}

private fun pickTopResultCandidate(query: String, result: SearchResult): TopResultCandidate? {
    val q = query.trim().lowercase()
    val firstArtist = result.artists.firstOrNull()
    val firstSong = result.songs.firstOrNull()
    val firstAlbum = result.albums.firstOrNull()
    val firstPlaylist = result.playlists.firstOrNull()

    if (firstArtist != null && (firstArtist.name.equals(q, ignoreCase = true) || firstArtist.name.lowercase().startsWith(q))) {
        return TopResultCandidate.ArtistTop(firstArtist)
    }
    if (firstSong != null && (firstSong.title.equals(q, ignoreCase = true) || firstSong.title.lowercase().startsWith(q))) {
        return TopResultCandidate.SongTop(firstSong)
    }
    return when {
        firstArtist != null -> TopResultCandidate.ArtistTop(firstArtist)
        firstSong != null -> TopResultCandidate.SongTop(firstSong)
        firstAlbum != null -> TopResultCandidate.AlbumTop(firstAlbum)
        firstPlaylist != null -> TopResultCandidate.PlaylistTop(firstPlaylist)
        else -> null
    }
}

@Composable
private fun SpotifyResultsFeed(
    searchQuery: String,
    searchResult: SearchResult,
    searchSuggestions: List<String>,
    selectedFilter: SearchFilter,
    playingTrackId: String?,
    isPlaying: Boolean,
    isTrackDownloaded: (String) -> Boolean,
    onSuggestionClick: (String) -> Unit,
    onFilterSelected: (SearchFilter) -> Unit,
    onArtistClick: (Artist) -> Unit,
    onAlbumClick: (Album) -> Unit,
    onPlaylistClick: (Playlist) -> Unit,
    onSongClick: (Track, List<Track>) -> Unit,
    onSongLongClick: ((Track) -> Unit)?
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 180.dp)
    ) {
        if (searchSuggestions.isNotEmpty()) {
            item(key = "typeahead_suggestions", contentType = "suggestions") {
                SearchSuggestionsStrip(
                    suggestions = searchSuggestions,
                    onSuggestionClick = onSuggestionClick
                )
            }
        }

        when (selectedFilter) {
            SearchFilter.ALL -> {
                val topResult = pickTopResultCandidate(searchQuery, searchResult)
                if (topResult != null) {
                    item(key = "top_result_header", contentType = "section_header") {
                        SectionTitleRow(title = "Top result")
                    }
                    item(key = "top_result_card", contentType = "top_result") {
                        SpotifyTopResultCard(
                            candidate = topResult,
                            onClick = {
                                when (topResult) {
                                    is TopResultCandidate.ArtistTop -> onArtistClick(topResult.artist)
                                    is TopResultCandidate.SongTop -> onSongClick(topResult.track, searchResult.songs)
                                    is TopResultCandidate.AlbumTop -> onAlbumClick(topResult.album)
                                    is TopResultCandidate.PlaylistTop -> onPlaylistClick(topResult.playlist)
                                }
                            }
                        )
                    }
                }

                if (searchResult.songs.isNotEmpty()) {
                    val topSongs = searchResult.songs.take(5)
                    item(key = "songs_header", contentType = "section_header") {
                        SectionTitleRow(
                            title = "Songs",
                            actionLabel = if (searchResult.songs.size > 5) "See all" else null,
                            onActionClick = { onFilterSelected(SearchFilter.SONGS) }
                        )
                    }
                    itemsIndexed(
                        items = topSongs,
                        key = { index, song -> "all_song_${song.id}_$index" },
                        contentType = { _, _ -> "song" }
                    ) { index, song ->
                        val isCurrent = playingTrackId == song.id
                        SongListItem(
                            track = song,
                            index = index + 1,
                            isCurrent = isCurrent,
                            isPlaying = isCurrent && isPlaying,
                            isDownloaded = isTrackDownloaded(song.id),
                            onClick = { onSongClick(song, searchResult.songs) },
                            onLongClick = { onSongLongClick?.invoke(song) }
                        )
                    }
                }

                if (searchResult.artists.isNotEmpty()) {
                    val topArtists = searchResult.artists.take(4)
                    item(key = "artists_header", contentType = "section_header") {
                        SectionTitleRow(
                            title = "Artists",
                            actionLabel = if (searchResult.artists.size > 4) "See all" else null,
                            onActionClick = { onFilterSelected(SearchFilter.ARTISTS) }
                        )
                    }
                    items(
                        items = topArtists,
                        key = { "all_artist_${it.id}" },
                        contentType = { "artist" }
                    ) { artist ->
                        SearchArtistListItem(
                            artist = artist,
                            onClick = { onArtistClick(artist) }
                        )
                    }
                }

                if (searchResult.albums.isNotEmpty()) {
                    val topAlbums = searchResult.albums.take(4)
                    item(key = "albums_header", contentType = "section_header") {
                        SectionTitleRow(
                            title = "Albums",
                            actionLabel = if (searchResult.albums.size > 4) "See all" else null,
                            onActionClick = { onFilterSelected(SearchFilter.ALBUMS) }
                        )
                    }
                    items(
                        items = topAlbums,
                        key = { "all_album_${it.id}" },
                        contentType = { "album" }
                    ) { album ->
                        SearchAlbumListItem(
                            album = album,
                            onClick = { onAlbumClick(album) }
                        )
                    }
                }

                if (searchResult.playlists.isNotEmpty()) {
                    val topPlaylists = searchResult.playlists.take(4)
                    item(key = "playlists_header", contentType = "section_header") {
                        SectionTitleRow(
                            title = "Playlists",
                            actionLabel = if (searchResult.playlists.size > 4) "See all" else null,
                            onActionClick = { onFilterSelected(SearchFilter.PLAYLISTS) }
                        )
                    }
                    items(
                        items = topPlaylists,
                        key = { "all_playlist_${it.id}" },
                        contentType = { "playlist" }
                    ) { playlist ->
                        SearchPlaylistListItem(
                            playlist = playlist,
                            onClick = { onPlaylistClick(playlist) }
                        )
                    }
                }
            }

            SearchFilter.SONGS -> {
                itemsIndexed(
                    items = searchResult.songs,
                    key = { index, song -> "filter_song_${song.id}_$index" },
                    contentType = { _, _ -> "song" }
                ) { index, song ->
                    val isCurrent = playingTrackId == song.id
                    SongListItem(
                        track = song,
                        index = index + 1,
                        isCurrent = isCurrent,
                        isPlaying = isCurrent && isPlaying,
                        isDownloaded = isTrackDownloaded(song.id),
                        onClick = { onSongClick(song, searchResult.songs) },
                        onLongClick = { onSongLongClick?.invoke(song) }
                    )
                }
            }

            SearchFilter.ARTISTS -> {
                items(
                    items = searchResult.artists,
                    key = { "filter_artist_${it.id}" },
                    contentType = { "artist" }
                ) { artist ->
                    SearchArtistListItem(
                        artist = artist,
                        onClick = { onArtistClick(artist) }
                    )
                }
            }

            SearchFilter.ALBUMS -> {
                items(
                    items = searchResult.albums,
                    key = { "filter_album_${it.id}" },
                    contentType = { "album" }
                ) { album ->
                    SearchAlbumListItem(
                        album = album,
                        onClick = { onAlbumClick(album) }
                    )
                }
            }

            SearchFilter.PLAYLISTS -> {
                items(
                    items = searchResult.playlists,
                    key = { "filter_playlist_${it.id}" },
                    contentType = { "playlist" }
                ) { playlist ->
                    SearchPlaylistListItem(
                        playlist = playlist,
                        onClick = { onPlaylistClick(playlist) }
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionTitleRow(
    title: String,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 18.dp, end = 12.dp, top = 14.dp, bottom = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        if (actionLabel != null && onActionClick != null) {
            TextButton(onClick = onActionClick) {
                Text(
                    text = actionLabel,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun SpotifyTopResultCard(
    candidate: TopResultCandidate,
    onClick: () -> Unit
) {
    val (title, subtitle, typeLabel, thumbUrl, isCircle) = when (candidate) {
        is TopResultCandidate.ArtistTop -> TopResultUi(
            title = candidate.artist.name,
            subtitle = null,
            typeLabel = "Artist",
            thumbUrl = YouTubeRepository.toHighResThumbnailUrl(candidate.artist.thumbnailUrl) ?: candidate.artist.thumbnailUrl,
            isCircle = true
        )
        is TopResultCandidate.SongTop -> TopResultUi(
            title = candidate.track.title,
            subtitle = candidate.track.artist,
            typeLabel = "Song",
            thumbUrl = candidate.track.highResThumbnailUrl ?: candidate.track.thumbnailUrl,
            isCircle = false
        )
        is TopResultCandidate.AlbumTop -> TopResultUi(
            title = candidate.album.title,
            subtitle = candidate.album.artist,
            typeLabel = "Album",
            thumbUrl = YouTubeRepository.toHighResThumbnailUrl(candidate.album.thumbnailUrl) ?: candidate.album.thumbnailUrl,
            isCircle = false
        )
        is TopResultCandidate.PlaylistTop -> TopResultUi(
            title = candidate.playlist.title,
            subtitle = "YouTube Music",
            typeLabel = "Playlist",
            thumbUrl = YouTubeRepository.toHighResThumbnailUrl(candidate.playlist.imageUri) ?: candidate.playlist.imageUri,
            isCircle = false
        )
    }

    val shape = if (isCircle) CircleShape else RoundedCornerShape(8.dp)
    val haptics = rememberAppHaptics()

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF17171A))
            .border(0.6.dp, AppleMenuHairline, RoundedCornerShape(14.dp))
            .clickable { haptics.trigger(AppHapticKind.CLICK, onClick) }
            .padding(16.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .size(84.dp)
                    .clip(shape)
                    .background(AppleMenuCardBg)
                    .border(0.6.dp, AppleMenuHairline, shape),
                contentAlignment = Alignment.Center
            ) {
                if (!thumbUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = thumbUrl,
                        contentDescription = title,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    ThemedIcon(
                        imageVector = if (isCircle) Icons.Default.Person else Icons.Default.MusicNote,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(36.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = title,
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(end = 56.dp)
            )

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(end = 56.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color(0xFF28282C)
                ) {
                    Text(
                        text = typeLabel,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                    )
                }
                if (!subtitle.isNullOrBlank()) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = subtitle,
                        fontSize = 13.sp,
                        color = AppleMenuMutedText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .size(46.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary),
            contentAlignment = Alignment.Center
        ) {
            ThemedIcon(
                imageVector = if (candidate is TopResultCandidate.SongTop) Icons.Default.PlayArrow else Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "Open top result",
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

private data class TopResultUi(
    val title: String,
    val subtitle: String?,
    val typeLabel: String,
    val thumbUrl: String?,
    val isCircle: Boolean
)

@Composable
private fun SearchPlaylistListItem(
    playlist: Playlist,
    onClick: () -> Unit
) {
    val thumb = YouTubeRepository.toLowResThumbnailUrl(playlist.imageUri) ?: playlist.imageUri
    val haptics = rememberAppHaptics()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { haptics.trigger(AppHapticKind.CLICK, onClick) }
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(AppleMenuCardBg)
                .border(0.5.dp, AppleMenuHairline, RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center
        ) {
            if (!thumb.isNullOrBlank()) {
                AsyncImage(
                    model = thumb,
                    contentDescription = playlist.title,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                ThemedIcon(
                    imageVector = Icons.AutoMirrored.Filled.QueueMusic,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = playlist.title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "Playlist",
                style = MaterialTheme.typography.bodyMedium,
                color = AppleMenuMutedText
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
            contentDescription = null,
            tint = AppleMenuMutedText,
            modifier = Modifier.size(18.dp)
        )
    }
}
