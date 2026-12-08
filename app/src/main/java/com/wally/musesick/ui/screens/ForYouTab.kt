package com.wally.musesick.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.PlaylistAdd
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.wally.musesick.model.Artist
import com.wally.musesick.model.Playlist
import com.wally.musesick.model.Track
import com.wally.musesick.repository.YouTubeRepository
import com.wally.musesick.ui.components.AnimatedAlbumArtwork
import com.wally.musesick.ui.components.AppleMenuBg
import com.wally.musesick.ui.components.AppleMenuCardBg
import com.wally.musesick.ui.components.AppleMenuGroup
import com.wally.musesick.ui.components.AppleMenuHairline
import com.wally.musesick.ui.components.AppleMenuInsetDivider
import com.wally.musesick.ui.components.AppleMenuMutedText
import com.wally.musesick.ui.components.ForYouSection
import com.wally.musesick.ui.components.LocalAnimationsEnabled
import com.wally.musesick.ui.theme.NothingRed
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ForYouTab(
    recentlyPlayed: List<Track>,
    favoriteArtists: List<Artist>,
    playlists: List<Playlist>,
    suggestedPlaylists: List<Playlist> = emptyList(),
    exploreGenrePlaylists: List<Playlist> = emptyList(),
    suggestedSongs: List<Track> = emptyList(),
    isLoadingMoreSuggestedSongs: Boolean = false,
    onLoadMoreSuggestedSongs: () -> Unit = {},
    isSuggestedPlaylistsLoading: Boolean = false,
    selectedSection: ForYouSection = ForYouSection.SUGGESTED_FOR_YOU,
    onSectionSelected: (ForYouSection) -> Unit = {},
    animatedArtworkUrls: Map<String, String> = emptyMap(),
    lovedTrackIds: Set<String> = emptySet(),
    playingTrackId: String? = null,
    isPlaying: Boolean = false,
    isOffline: Boolean = false,
    isTrackDownloaded: (String) -> Boolean = { false },
    onGoToDownloads: (() -> Unit)? = null,
    onSearchClick: () -> Unit,
    onSeeAllRecentlyPlayed: () -> Unit,
    onManageFavoriteArtists: () -> Unit,
    onCreatePlaylistClick: () -> Unit,
    onImportPlaylistClick: () -> Unit = {},
    onArtistClick: (Artist) -> Unit,
    loadingArtistRadioId: String? = null,
    onPlaylistClick: (Playlist) -> Unit,
    onPlayPlaylistDirect: (Playlist) -> Unit = { onPlaylistClick(it) },
    onSongClick: (Track, List<Track>) -> Unit,
    onSongLongClick: ((Track) -> Unit)? = null,
    onToggleLove: (Track) -> Unit = {},
    onShareTrack: (Track) -> Unit = {},
    onAddTrackToPlaylist: (Track) -> Unit = {},
    suggestedListState: LazyListState = rememberLazyListState(),
    recentListState: LazyListState = rememberLazyListState(),
    playlistsListState: LazyListState = rememberLazyListState(),
    modifier: Modifier = Modifier
) {
    val animationsEnabled = LocalAnimationsEnabled.current
    var peekPlaylist by remember { mutableStateOf<Playlist?>(null) }

    val sections = ForYouSection.entries
    val sectionPagerState = rememberPagerState(
        initialPage = sections.indexOf(selectedSection).coerceAtLeast(0),
        pageCount = { sections.size }
    )

    // Sync pager -> selectedSection when user swipes horizontally
    LaunchedEffect(sectionPagerState.currentPage) {
        val current = sections.getOrNull(sectionPagerState.currentPage)
        if (current != null && current != selectedSection) {
            onSectionSelected(current)
        }
    }

    // Sync selectedSection -> pager when user taps an icon in the floating bar
    LaunchedEffect(selectedSection) {
        val targetIdx = sections.indexOf(selectedSection).coerceAtLeast(0)
        if (sectionPagerState.currentPage != targetIdx) {
            if (animationsEnabled) {
                sectionPagerState.animateScrollToPage(targetIdx)
            } else {
                sectionPagerState.scrollToPage(targetIdx)
            }
        }
    }

    // Trigger lazy pagination when reaching near end of Suggested For You list
    LaunchedEffect(suggestedListState, suggestedSongs.size, isLoadingMoreSuggestedSongs, isOffline) {
        snapshotFlow {
            val layoutInfo = suggestedListState.layoutInfo
            val total = layoutInfo.totalItemsCount
            val lastVisible = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1
            lastVisible to total
        }
            .distinctUntilChanged()
            .collect { (lastVisible, total) ->
                if (!isOffline && !isLoadingMoreSuggestedSongs && total >= 4 && lastVisible >= total - 3) {
                    onLoadMoreSuggestedSongs()
                }
            }
    }

    peekPlaylist?.let { mix ->
        MixPeekPreviewDialog(
            playlist = mix,
            onDismiss = { peekPlaylist = null },
            onPlayMix = {
                peekPlaylist = null
                onPlayPlaylistDirect(mix)
            },
            onOpenMix = {
                peekPlaylist = null
                onPlaylistClick(mix)
            },
            onTrackClick = { track ->
                peekPlaylist = null
                onSongClick(track, mix.tracks)
            }
        )
    }

    HorizontalPager(
        state = sectionPagerState,
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        beyondViewportPageCount = 1
    ) { page ->
        when (sections[page]) {
            ForYouSection.SUGGESTED_FOR_YOU -> {
                val unifiedPlaylists = remember(exploreGenrePlaylists, suggestedPlaylists) {
                    exploreGenrePlaylists.ifEmpty { suggestedPlaylists }
                }
                LazyColumn(
                    state = suggestedListState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(top = 112.dp, bottom = 190.dp)
                ) {
                    if (isOffline) {
                        offlineBannerItem(onGoToDownloads = onGoToDownloads)
                    }

                    // Favourite Artists lives ONLY inside Suggested For You and scrolls with it
                    favouriteArtistsItems(
                        favoriteArtists = favoriteArtists,
                        loadingArtistRadioId = loadingArtistRadioId,
                        animationsEnabled = animationsEnabled,
                        onManageFavoriteArtists = onManageFavoriteArtists,
                        onArtistClick = onArtistClick
                    )

                    suggestedForYouItems(
                        suggestedPlaylists = suggestedPlaylists,
                        unifiedPlaylists = unifiedPlaylists,
                        suggestedSongs = suggestedSongs,
                        animatedArtworkUrls = animatedArtworkUrls,
                        lovedTrackIds = lovedTrackIds,
                        isPlaylistsLoading = isSuggestedPlaylistsLoading,
                        isLoadingMoreSongs = isLoadingMoreSuggestedSongs,
                        playingTrackId = playingTrackId,
                        isPlaying = isPlaying,
                        animationsEnabled = animationsEnabled,
                        isTrackDownloaded = isTrackDownloaded,
                        onPlaylistClick = onPlaylistClick,
                        onPeekPlaylist = { peekPlaylist = it },
                        onPlaySong = { track -> onSongClick(track, suggestedSongs) },
                        onSongLongClick = onSongLongClick,
                        onToggleLove = onToggleLove,
                        onShareTrack = onShareTrack,
                        onAddTrackToPlaylist = onAddTrackToPlaylist,
                        onManageFavoriteArtists = onManageFavoriteArtists
                    )
                }
            }

            ForYouSection.RECENTLY_PLAYED -> LazyColumn(
                state = recentListState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(top = 112.dp, bottom = 190.dp)
            ) {
                if (isOffline) {
                    offlineBannerItem(onGoToDownloads = onGoToDownloads)
                }

                recentlyPlayedItems(
                    recentlyPlayed = recentlyPlayed,
                    animatedArtworkUrls = animatedArtworkUrls,
                    lovedTrackIds = lovedTrackIds,
                    playingTrackId = playingTrackId,
                    isPlaying = isPlaying,
                    isTrackDownloaded = isTrackDownloaded,
                    animationsEnabled = animationsEnabled,
                    onSearchClick = onSearchClick,
                    onSeeAll = onSeeAllRecentlyPlayed,
                    onSongClick = onSongClick,
                    onSongLongClick = onSongLongClick,
                    onToggleLove = onToggleLove,
                    onShareTrack = onShareTrack,
                    onAddTrackToPlaylist = onAddTrackToPlaylist
                )
            }

            ForYouSection.PLAYLISTS -> LazyColumn(
                state = playlistsListState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(top = 112.dp, bottom = 190.dp)
            ) {
                if (isOffline) {
                    offlineBannerItem(onGoToDownloads = onGoToDownloads)
                }

                playlistsSectionItems(
                    playlists = playlists,
                    onCreatePlaylistClick = onCreatePlaylistClick,
                    onImportPlaylistClick = onImportPlaylistClick,
                    onPlaylistClick = onPlaylistClick
                )
            }
        }
    }
}

private fun LazyListScope.offlineBannerItem(
    onGoToDownloads: (() -> Unit)?
) {
    item(key = "offline_banner", contentType = "offline_banner") {
        ElevatedCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp)
                .clickable { onGoToDownloads?.invoke() },
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.elevatedCardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF2A0F12)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.CloudOff,
                        contentDescription = "Offline Mode",
                        tint = NothingRed,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "You're Offline",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Listen to downloaded songs offline",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                FilledTonalButton(
                    onClick = { onGoToDownloads?.invoke() },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = NothingRed,
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text("Downloads", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

private fun LazyListScope.favouriteArtistsItems(
    favoriteArtists: List<Artist>,
    loadingArtistRadioId: String?,
    animationsEnabled: Boolean,
    onManageFavoriteArtists: () -> Unit,
    onArtistClick: (Artist) -> Unit
) {
    item(key = "favourite_artists_header", contentType = "section_header") {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 16.dp, top = 6.dp, bottom = 4.dp),
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Favourite Artists",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
    }

    if (favoriteArtists.isEmpty()) {
        item(key = "favourite_artists_empty", contentType = "artists_empty") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(AppleMenuCardBg)
                    .border(0.5.dp, AppleMenuHairline, RoundedCornerShape(14.dp))
                    .clickable(onClick = onManageFavoriteArtists)
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add favourite artist",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Add Favourite Artists",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                    Text(
                        text = "Tap an artist story to spin their music radio",
                        fontSize = 12.sp,
                        color = AppleMenuMutedText
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
        }
    } else {
        item(key = "favourite_artists_stories", contentType = "artists_stories") {
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item(key = "add_favorite_artist_left") {
                    Column(
                        modifier = Modifier
                            .width(78.dp)
                            .clickable { onManageFavoriteArtists() },
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(74.dp)
                                .clip(CircleShape)
                                .background(AppleMenuCardBg)
                                .border(0.8.dp, AppleMenuHairline, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Add artist",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Add",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                items(favoriteArtists, key = { it.id }) { artist ->
                    ArtistStoryItem(
                        artist = artist,
                        isLoading = loadingArtistRadioId == artist.id,
                        animationsEnabled = animationsEnabled,
                        onClick = { onArtistClick(artist) }
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
private fun LazyListScope.suggestedForYouItems(
    suggestedPlaylists: List<Playlist>,
    unifiedPlaylists: List<Playlist>,
    suggestedSongs: List<Track>,
    animatedArtworkUrls: Map<String, String>,
    lovedTrackIds: Set<String>,
    isPlaylistsLoading: Boolean,
    isLoadingMoreSongs: Boolean,
    playingTrackId: String?,
    isPlaying: Boolean,
    animationsEnabled: Boolean,
    isTrackDownloaded: (String) -> Boolean,
    onPlaylistClick: (Playlist) -> Unit,
    onPeekPlaylist: (Playlist) -> Unit,
    onPlaySong: (Track) -> Unit,
    onSongLongClick: ((Track) -> Unit)?,
    onToggleLove: (Track) -> Unit,
    onShareTrack: (Track) -> Unit,
    onAddTrackToPlaylist: (Track) -> Unit,
    onManageFavoriteArtists: () -> Unit
) {
    if (isPlaylistsLoading) {
        item(key = "suggested_loading_bar", contentType = "loading") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.End
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }

    if (suggestedPlaylists.isEmpty() && unifiedPlaylists.isEmpty() && suggestedSongs.isEmpty()) {
        if (!isPlaylistsLoading) {
            item(key = "suggested_empty", contentType = "empty") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(AppleMenuCardBg)
                        .border(0.5.dp, AppleMenuHairline, RoundedCornerShape(16.dp))
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Personalizing Your Mixes",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Add favourite artists to discover tailored mixes & genre playlists",
                        fontSize = 13.sp,
                        color = AppleMenuMutedText,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = onManageFavoriteArtists,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Text("Pick Artists", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
        return
    }

    // 1. Keep Generated Playlists As-Is (Reels horizontal strip)
    if (suggestedPlaylists.isNotEmpty()) {
        item(key = "generated_playlists_row", contentType = "generated_playlists") {
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(suggestedPlaylists, key = { "ig_gen_${it.id}" }) { playlist ->
                    val coverUrl = remember(playlist.id, playlist.imageUri) {
                        resolvePlaylistHdCover(playlist)
                    }
                    Box(
                        modifier = Modifier
                            .width(142.dp)
                            .height(216.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(AppleMenuCardBg)
                            .border(0.5.dp, AppleMenuHairline, RoundedCornerShape(16.dp))
                            .combinedClickable(
                                onClick = { onPlaylistClick(playlist) },
                                onLongClick = { onPeekPlaylist(playlist) }
                            )
                    ) {
                        if (!coverUrl.isNullOrEmpty()) {
                            AsyncImage(
                                model = coverUrl,
                                contentDescription = playlist.title,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.QueueMusic,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(44.dp)
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            Color.Black.copy(alpha = 0.35f),
                                            Color.Black.copy(alpha = 0.90f)
                                        ),
                                        startY = 90f
                                    )
                                )
                        )

                        Row(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(8.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.72f))
                                .border(0.5.dp, AppleMenuHairline, CircleShape)
                                .padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.MusicNote,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(11.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = "${playlist.tracks.size}",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White
                            )
                        }

                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(11.dp)
                        ) {
                            Text(
                                text = playlist.title,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Hold to preview",
                                fontSize = 11.sp,
                                color = Color.White.copy(alpha = 0.72f)
                            )
                        }
                    }
                }
            }
        }
    }

    // 2. Merged Explore Section: Bento blocks of playlists interspersed with lazy Suggested Songs
    if (unifiedPlaylists.isNotEmpty() || suggestedSongs.isNotEmpty()) {
        item(key = "explore_section_header", contentType = "section_header") {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "EXPLORE",
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 0.5.sp,
                color = AppleMenuMutedText,
                modifier = Modifier.padding(start = 20.dp, bottom = 8.dp)
            )
        }

        val bentoChunks = unifiedPlaylists.chunked(3)
        val songChunks = suggestedSongs.chunked(3)
        val totalInterleavedStages = maxOf(bentoChunks.size, songChunks.size)

        for (stage in 0 until totalInterleavedStages) {
            if (stage < bentoChunks.size) {
                val blockPlaylists = bentoChunks[stage]
                item(
                    key = "explore_bento_${stage}_${blockPlaylists.firstOrNull()?.id ?: stage}",
                    contentType = "explore_bento"
                ) {
                    if (stage > 0) Spacer(modifier = Modifier.height(6.dp))
                    ExplorePlaylistBentoGroup(
                        playlists = blockPlaylists,
                        mirrorLayout = stage % 2 == 1,
                        onPlaylistClick = onPlaylistClick,
                        onPeekPlaylist = onPeekPlaylist
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                }
            }

            if (stage < songChunks.size) {
                val songsBatch = songChunks[stage]
                itemsIndexed(
                    items = songsBatch,
                    key = { _, track -> "sug_post_${stage}_${track.id}" },
                    contentType = { _, _ -> "track_ig_post" }
                ) { index, track ->
                    if (index > 0) Spacer(modifier = Modifier.height(16.dp))
                    TrackInstagramPostCard(
                        track = track,
                        animatedArtworkUrl = animatedArtworkUrls[track.id],
                        statusPrefix = "Suggested for you",
                        isLoved = lovedTrackIds.contains(track.id),
                        isPlayingThis = playingTrackId == track.id && isPlaying,
                        isDownloaded = isTrackDownloaded(track.id),
                        animationsEnabled = animationsEnabled,
                        onPlayClick = { onPlaySong(track) },
                        onMoreClick = if (onSongLongClick != null) {
                            { onSongLongClick(track) }
                        } else null,
                        onToggleLove = { onToggleLove(track) },
                        onShareClick = { onShareTrack(track) },
                        onBookmarkClick = { onAddTrackToPlaylist(track) }
                    )
                    if (index == songsBatch.lastIndex) {
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }
            }
        }
    }

    if (isLoadingMoreSongs) {
        item(key = "suggested_songs_footer_loader", contentType = "footer_loader") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 18.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Loading more songs...",
                    fontSize = 12.5.sp,
                    color = AppleMenuMutedText
                )
            }
        }
    }
}

@Composable
private fun ExplorePlaylistBentoGroup(
    playlists: List<Playlist>,
    mirrorLayout: Boolean,
    onPlaylistClick: (Playlist) -> Unit,
    onPeekPlaylist: (Playlist) -> Unit
) {
    when {
        playlists.size >= 3 -> {
            val hero = playlists[0]
            val sideTop = playlists[1]
            val sideBottom = playlists[2]
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(214.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (!mirrorLayout) {
                    ExploreBentoTile(
                        playlist = hero,
                        onClick = { onPlaylistClick(hero) },
                        onLongClick = { onPeekPlaylist(hero) },
                        modifier = Modifier
                            .weight(1.35f)
                            .fillMaxHeight()
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ExploreBentoTile(
                            playlist = sideTop,
                            onClick = { onPlaylistClick(sideTop) },
                            onLongClick = { onPeekPlaylist(sideTop) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        )
                        ExploreBentoTile(
                            playlist = sideBottom,
                            onClick = { onPlaylistClick(sideBottom) },
                            onLongClick = { onPeekPlaylist(sideBottom) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ExploreBentoTile(
                            playlist = sideTop,
                            onClick = { onPlaylistClick(sideTop) },
                            onLongClick = { onPeekPlaylist(sideTop) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        )
                        ExploreBentoTile(
                            playlist = sideBottom,
                            onClick = { onPlaylistClick(sideBottom) },
                            onLongClick = { onPeekPlaylist(sideBottom) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        )
                    }
                    ExploreBentoTile(
                        playlist = hero,
                        onClick = { onPlaylistClick(hero) },
                        onLongClick = { onPeekPlaylist(hero) },
                        modifier = Modifier
                            .weight(1.35f)
                            .fillMaxHeight()
                    )
                }
            }
        }
        playlists.size == 2 -> {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(156.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ExploreBentoTile(
                    playlist = playlists[0],
                    onClick = { onPlaylistClick(playlists[0]) },
                    onLongClick = { onPeekPlaylist(playlists[0]) },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
                ExploreBentoTile(
                    playlist = playlists[1],
                    onClick = { onPlaylistClick(playlists[1]) },
                    onLongClick = { onPeekPlaylist(playlists[1]) },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
            }
        }
        playlists.size == 1 -> {
            ExploreBentoTile(
                playlist = playlists[0],
                onClick = { onPlaylistClick(playlists[0]) },
                onLongClick = { onPeekPlaylist(playlists[0]) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(150.dp)
            )
        }
    }
}

private fun LazyListScope.recentlyPlayedItems(
    recentlyPlayed: List<Track>,
    animatedArtworkUrls: Map<String, String>,
    lovedTrackIds: Set<String>,
    playingTrackId: String?,
    isPlaying: Boolean,
    isTrackDownloaded: (String) -> Boolean,
    animationsEnabled: Boolean,
    onSearchClick: () -> Unit,
    onSeeAll: () -> Unit,
    onSongClick: (Track, List<Track>) -> Unit,
    onSongLongClick: ((Track) -> Unit)?,
    onToggleLove: (Track) -> Unit,
    onShareTrack: (Track) -> Unit,
    onAddTrackToPlaylist: (Track) -> Unit
) {
    item(key = "recent_header", contentType = "section_header") {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 12.dp, top = 4.dp, bottom = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Recently Played",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            TextButton(onClick = onSeeAll) {
                Text(
                    text = "See all",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }

    if (recentlyPlayed.isEmpty()) {
        item(key = "recent_empty", contentType = "empty") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(AppleMenuCardBg)
                    .border(0.5.dp, AppleMenuHairline, RoundedCornerShape(16.dp))
                    .padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.MusicNote,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(26.dp)
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Your Feed Is Quiet",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Play any track to populate your recent feed",
                    fontSize = 13.sp,
                    color = AppleMenuMutedText,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = onSearchClick,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Find Music", fontWeight = FontWeight.SemiBold)
                }
            }
        }
        return
    }

    val postTracks = recentlyPlayed.take(5)
    itemsIndexed(
        items = postTracks,
        key = { _, track -> "recent_post_${track.id}" },
        contentType = { _, _ -> "track_ig_post" }
    ) { index, track ->
        if (index > 0) Spacer(modifier = Modifier.height(16.dp))
        TrackInstagramPostCard(
            track = track,
            animatedArtworkUrl = animatedArtworkUrls[track.id],
            statusPrefix = "Played recently",
            isLoved = lovedTrackIds.contains(track.id),
            isPlayingThis = playingTrackId == track.id && isPlaying,
            isDownloaded = isTrackDownloaded(track.id),
            animationsEnabled = animationsEnabled,
            onPlayClick = { onSongClick(track, recentlyPlayed) },
            onMoreClick = if (onSongLongClick != null) {
                { onSongLongClick(track) }
            } else null,
            onToggleLove = { onToggleLove(track) },
            onShareClick = { onShareTrack(track) },
            onBookmarkClick = { onAddTrackToPlaylist(track) }
        )
    }
}

@Composable
private fun TrackInstagramPostCard(
    track: Track,
    animatedArtworkUrl: String?,
    statusPrefix: String,
    isLoved: Boolean,
    isPlayingThis: Boolean,
    isDownloaded: Boolean,
    animationsEnabled: Boolean,
    onPlayClick: () -> Unit,
    onMoreClick: (() -> Unit)?,
    onToggleLove: () -> Unit,
    onShareClick: () -> Unit,
    onBookmarkClick: () -> Unit
) {
    var heartBurstNonce by remember(track.id) { mutableIntStateOf(0) }
    var showHeartBurst by remember(track.id) { mutableStateOf(false) }

    LaunchedEffect(heartBurstNonce, animationsEnabled) {
        if (heartBurstNonce > 0 && animationsEnabled) {
            showHeartBurst = true
            delay(600L)
            showHeartBurst = false
        }
    }

    val heartBurstScale by animateFloatAsState(
        targetValue = if (showHeartBurst) 1.18f else 0.1f,
        animationSpec = if (animationsEnabled) {
            spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMediumLow)
        } else snap(),
        label = "igPostHeartBurstScale"
    )
    val heartBurstAlpha by animateFloatAsState(
        targetValue = if (showHeartBurst) 1f else 0f,
        animationSpec = tween(durationMillis = if (!animationsEnabled) 0 else if (showHeartBurst) 140 else 240),
        label = "igPostHeartBurstAlpha"
    )

    val smallThumb = track.lowResThumbnailUrl ?: track.thumbnailUrl
    val artwork = track.highResThumbnailUrl ?: track.thumbnailUrl ?: track.lowResThumbnailUrl

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .height(368.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(AppleMenuCardBg)
            .border(0.5.dp, AppleMenuHairline, RoundedCornerShape(18.dp))
            .pointerInput(track.id, isLoved) {
                detectTapGestures(
                    onTap = { onPlayClick() },
                    onDoubleTap = {
                        if (!isLoved) {
                            onToggleLove()
                        }
                        heartBurstNonce++
                    }
                )
            }
    ) {
        // 1. Full-bleed Animated / High-Res Cover Art filling 100% of card
        AnimatedAlbumArtwork(
            fallbackImageUrl = artwork,
            animatedArtworkUrl = animatedArtworkUrl,
            contentDescription = track.title,
            modifier = Modifier.fillMaxSize()
        )

        // 2. Top Black Gradient scrim for header legibility
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(92.dp)
                .align(Alignment.TopCenter)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.Black.copy(alpha = 0.84f),
                            Color.Black.copy(alpha = 0.36f),
                            Color.Transparent
                        )
                    )
                )
        )

        // 3. Bottom Black Gradient strictly 1/4.5th of the card height
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(1f / 4.5f)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.78f),
                            Color.Black.copy(alpha = 0.96f)
                        )
                    )
                )
        )

        // 4. Top Header overlaid on top gradient
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(AppleMenuBg)
                    .border(0.8.dp, MaterialTheme.colorScheme.primary, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (!smallThumb.isNullOrEmpty()) {
                    AsyncImage(
                        model = smallThumb,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = track.artist,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (isDownloaded) {
                        Spacer(modifier = Modifier.width(5.dp))
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Downloaded",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
                Text(
                    text = if (isPlayingThis) "Playing · ${track.audioFormat.label}" else "$statusPrefix · ${track.audioFormat.label}",
                    fontSize = 11.5.sp,
                    color = if (isPlayingThis) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = 0.75f)
                )
            }
            if (onMoreClick != null) {
                IconButton(
                    onClick = onMoreClick,
                    modifier = Modifier.size(34.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "Song options",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // 5. Heart Pop Animation on Double Tap
        if (showHeartBurst && animationsEnabled) {
            Icon(
                imageVector = Icons.Default.Favorite,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(88.dp)
                    .graphicsLayer {
                        scaleX = heartBurstScale
                        scaleY = heartBurstScale
                        alpha = heartBurstAlpha
                    }
            )
        }

        // 6. Bottom Controls & Song Info inside the 1/4.5th bottom gradient
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(1f / 4.5f)
                .align(Alignment.BottomCenter)
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.Bottom
        ) {
            Text(
                text = "${track.title} · ${track.artist}",
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onToggleLove,
                    modifier = Modifier.size(38.dp)
                ) {
                    Icon(
                        imageVector = if (isLoved) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = if (isLoved) "Remove from Loved Songs" else "Add to Loved Songs",
                        tint = if (isLoved) MaterialTheme.colorScheme.primary else Color.White,
                        modifier = Modifier.size(23.dp)
                    )
                }
                IconButton(
                    onClick = onPlayClick,
                    modifier = Modifier.size(38.dp)
                ) {
                    Icon(
                        imageVector = if (isPlayingThis) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = "Play",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
                IconButton(
                    onClick = onShareClick,
                    modifier = Modifier.size(38.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = "Share track",
                        tint = Color.White,
                        modifier = Modifier.size(21.dp)
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                IconButton(
                    onClick = onBookmarkClick,
                    modifier = Modifier.size(38.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.BookmarkBorder,
                        contentDescription = "Save to playlist",
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}

private fun LazyListScope.playlistsSectionItems(
    playlists: List<Playlist>,
    onCreatePlaylistClick: () -> Unit,
    onImportPlaylistClick: () -> Unit,
    onPlaylistClick: (Playlist) -> Unit
) {
    item(key = "playlists_header", contentType = "section_header") {
        val dynamicAccent = MaterialTheme.colorScheme.primary
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 12.dp, top = 4.dp, bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Playlists",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onImportPlaylistClick) {
                    Icon(
                        imageVector = Icons.Default.Link,
                        contentDescription = "Import playlist from link",
                        tint = dynamicAccent,
                        modifier = Modifier.size(20.dp)
                    )
                }
                TextButton(onClick = onCreatePlaylistClick) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null,
                        tint = dynamicAccent,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "New",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = dynamicAccent
                    )
                }
            }
        }
    }

    if (playlists.isEmpty()) {
        item(key = "playlists_empty", contentType = "empty") {
            val dynamicAccent = MaterialTheme.colorScheme.primary
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(AppleMenuCardBg)
                    .border(0.5.dp, AppleMenuHairline, RoundedCornerShape(14.dp))
                    .clickable(onClick = onCreatePlaylistClick)
                    .padding(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(dynamicAccent.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.PlaylistAdd,
                        contentDescription = null,
                        tint = dynamicAccent,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Create Your First Collection",
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                    Text(
                        text = "Save songs or double-tap any track to start Loved Songs",
                        fontSize = 12.5.sp,
                        color = AppleMenuMutedText
                    )
                }
            }
        }
    } else {
        val gridEntries: List<Playlist?> = playlists + null
        val rows = gridEntries.chunked(2)
        itemsIndexed(
            items = rows,
            key = { idx, pair -> "playlist_row_${idx}_${pair.firstOrNull()?.id ?: "new"}" },
            contentType = { _, _ -> "playlist_row" }
        ) { idx, pair ->
            if (idx > 0) Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                pair.forEach { entry ->
                    if (entry != null) {
                        SavedCollectionCard(
                            playlist = entry,
                            onClick = { onPlaylistClick(entry) },
                            modifier = Modifier.weight(1f)
                        )
                    } else {
                        NewCollectionGridTile(
                            onClick = onCreatePlaylistClick,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                if (pair.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ExploreBentoTile(
    playlist: Playlist,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(AppleMenuCardBg)
            .border(0.5.dp, AppleMenuHairline, RoundedCornerShape(14.dp))
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
    ) {
        val coverUrl = remember(playlist.id, playlist.imageUri) {
            resolvePlaylistHdCover(playlist)
        }
        if (!coverUrl.isNullOrEmpty()) {
            AsyncImage(
                model = coverUrl,
                contentDescription = playlist.title,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.QueueMusic,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(32.dp)
                )
            }
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, Color.Black.copy(alpha = 0.84f)),
                        startY = 60f
                    )
                )
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(10.dp)
        ) {
            Text(
                text = playlist.title,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${playlist.tracks.size} songs",
                fontSize = 11.sp,
                color = Color.White.copy(alpha = 0.72f)
            )
        }
    }
}

@Composable
private fun MixPeekPreviewDialog(
    playlist: Playlist,
    onDismiss: () -> Unit,
    onPlayMix: () -> Unit,
    onOpenMix: () -> Unit,
    onTrackClick: (Track) -> Unit
) {
    val dynamicAccent = MaterialTheme.colorScheme.primary
    val previewTracks = playlist.tracks.take(4)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AppleMenuBg,
        shape = RoundedCornerShape(18.dp),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(AppleMenuCardBg)
                        .border(0.5.dp, AppleMenuHairline, RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    val coverUrl = remember(playlist.id, playlist.imageUri) {
                        resolvePlaylistHdCover(playlist)
                    }
                    if (!coverUrl.isNullOrEmpty()) {
                        AsyncImage(
                            model = coverUrl,
                            contentDescription = playlist.title,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.QueueMusic,
                            contentDescription = null,
                            tint = dynamicAccent
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = playlist.title,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${playlist.tracks.size} songs · Mix Preview",
                        fontSize = 12.sp,
                        color = AppleMenuMutedText
                    )
                }
            }
        },
        text = {
            if (previewTracks.isEmpty()) {
                Text("No tracks in this mix.", color = AppleMenuMutedText, fontSize = 13.sp)
            } else {
                AppleMenuGroup {
                    previewTracks.forEachIndexed { idx, track ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onTrackClick(track) }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = null,
                                tint = dynamicAccent,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = track.title,
                                    fontSize = 14.sp,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = track.artist,
                                    fontSize = 11.5.sp,
                                    color = AppleMenuMutedText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        if (idx < previewTracks.lastIndex) {
                            AppleMenuInsetDivider(startPadding = 40.dp)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onPlayMix,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = dynamicAccent,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Text("Play Mix", fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onOpenMix) {
                Text("Open Mix", color = dynamicAccent, fontWeight = FontWeight.Medium)
            }
        }
    )
}

@Composable
private fun SavedCollectionCard(
    playlist: Playlist,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dynamicAccent = MaterialTheme.colorScheme.primary
    val isLovedPlaylist = playlist.title.equals("Loved Songs", ignoreCase = true)

    Column(
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(14.dp))
                .background(AppleMenuCardBg)
                .border(0.5.dp, AppleMenuHairline, RoundedCornerShape(14.dp))
        ) {
            if (!playlist.imageUri.isNullOrEmpty()) {
                AsyncImage(
                    model = playlist.imageUri,
                    contentDescription = playlist.title,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else if (playlist.tracks.isNotEmpty()) {
                PlaylistCollageArtwork(
                    tracks = playlist.tracks,
                    isLoved = isLovedPlaylist
                )
            } else {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isLovedPlaylist) Icons.Default.Favorite else Icons.AutoMirrored.Filled.QueueMusic,
                        contentDescription = null,
                        tint = dynamicAccent,
                        modifier = Modifier.size(38.dp)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(7.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (isLovedPlaylist) {
                Icon(
                    imageVector = Icons.Default.Favorite,
                    contentDescription = null,
                    tint = dynamicAccent,
                    modifier = Modifier.size(13.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
            }
            Text(
                text = playlist.title,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Text(
            text = "${playlist.tracks.size} songs",
            fontSize = 12.sp,
            color = AppleMenuMutedText,
            maxLines = 1
        )
    }
}

@Composable
private fun PlaylistCollageArtwork(
    tracks: List<Track>,
    isLoved: Boolean
) {
    val thumbs = tracks.mapNotNull { it.highResThumbnailUrl ?: it.thumbnailUrl }.distinct().take(4)
    val dynamicAccent = MaterialTheme.colorScheme.primary

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(1.dp)
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(1.dp)
        ) {
            CollageCell(thumbs.getOrNull(0), isLoved, dynamicAccent, Modifier.weight(1f))
            CollageCell(thumbs.getOrNull(1), isLoved, dynamicAccent, Modifier.weight(1f))
        }
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(1.dp)
        ) {
            CollageCell(thumbs.getOrNull(2), isLoved, dynamicAccent, Modifier.weight(1f))
            CollageCell(thumbs.getOrNull(3), isLoved, dynamicAccent, Modifier.weight(1f))
        }
    }
}

@Composable
private fun CollageCell(
    url: String?,
    isLoved: Boolean,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxHeight()
            .background(Color(0xFF0E0E10)),
        contentAlignment = Alignment.Center
    ) {
        if (!url.isNullOrEmpty()) {
            AsyncImage(
                model = url,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else {
            Icon(
                imageVector = if (isLoved) Icons.Default.Favorite else Icons.Default.MusicNote,
                contentDescription = null,
                tint = accent.copy(alpha = 0.25f),
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun NewCollectionGridTile(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dynamicAccent = MaterialTheme.colorScheme.primary
    Column(modifier = modifier.clickable(onClick = onClick)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(14.dp))
                .background(AppleMenuCardBg)
                .border(0.5.dp, AppleMenuHairline, RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(dynamicAccent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "New Collection",
                    tint = dynamicAccent,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(7.dp))
        Text(
            text = "New Collection",
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = dynamicAccent,
            maxLines = 1
        )
        Text(
            text = "Create playlist",
            fontSize = 12.sp,
            color = AppleMenuMutedText,
            maxLines = 1
        )
    }
}

@Composable
private fun ArtistStoryItem(
    artist: Artist,
    isLoading: Boolean,
    animationsEnabled: Boolean,
    onClick: () -> Unit
) {
    val accent = MaterialTheme.colorScheme.primary
    val accentSecondary = MaterialTheme.colorScheme.secondary
    val accentTertiary = MaterialTheme.colorScheme.tertiary
    val accentBright = lerp(accent, Color.White, 0.36f)
    val accentBlend = if (accentTertiary != accent) accentTertiary else lerp(accent, accentSecondary, 0.55f)
    val storyRingBrush = Brush.sweepGradient(
        colors = listOf(accent, accentBright, accentBlend, accent)
    )

    val avatarScale by animateFloatAsState(
        targetValue = if (isLoading && animationsEnabled) 0.93f else 1f,
        animationSpec = if (animationsEnabled) tween(durationMillis = 180) else snap(),
        label = "artistStoryScale"
    )

    val ringRotation: Float
    val dashPulse: Float
    if (isLoading && animationsEnabled) {
        val infiniteTransition = rememberInfiniteTransition(label = "igStoryRing")
        val rot by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "igStoryRotation"
        )
        val pulse by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 450, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "igStoryDashPulse"
        )
        ringRotation = rot
        dashPulse = pulse
    } else {
        ringRotation = 0f
        dashPulse = 0f
    }

    Column(
        modifier = Modifier
            .width(78.dp)
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(74.dp)
                .graphicsLayer {
                    scaleX = avatarScale
                    scaleY = avatarScale
                },
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val strokePx = 2.6.dp.toPx()
                val ringStyle = Stroke(width = strokePx, cap = StrokeCap.Round)
                if (!isLoading) {
                    drawCircle(
                        brush = storyRingBrush,
                        radius = (size.minDimension - strokePx) / 2f,
                        style = ringStyle
                    )
                } else {
                    rotate(degrees = ringRotation) {
                        val inset = strokePx / 2f
                        val arcTopLeft = androidx.compose.ui.geometry.Offset(inset, inset)
                        val arcSize = androidx.compose.ui.geometry.Size(
                            size.width - strokePx,
                            size.height - strokePx
                        )
                        val gap = 14f + (dashPulse * 6f)
                        val segments = listOf(188f, 34f, 22f, 14f, 10f)
                        var currentAngle = 0f
                        for (sweep in segments) {
                            drawArc(
                                brush = storyRingBrush,
                                startAngle = currentAngle,
                                sweepAngle = sweep,
                                useCenter = false,
                                topLeft = arcTopLeft,
                                size = arcSize,
                                style = ringStyle
                            )
                            currentAngle += sweep + gap
                        }
                    }
                }
            }

            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                if (!artist.thumbnailUrl.isNullOrEmpty()) {
                    AsyncImage(
                        model = artist.thumbnailUrl,
                        contentDescription = artist.name,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(30.dp)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = artist.name,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}

private fun resolvePlaylistHdCover(playlist: Playlist): String? {
    val rawUri = playlist.imageUri
    val upgradedUri = YouTubeRepository.toHighResThumbnailUrl(rawUri) ?: rawUri
    if (!upgradedUri.isNullOrBlank() &&
        (upgradedUri.contains("googleusercontent.com") || upgradedUri.contains("ggpht.com") || upgradedUri.contains("mzstatic.com"))
    ) {
        return upgradedUri
    }
    val squareTrackArt = playlist.tracks.firstOrNull {
        val u = it.thumbnailUrl
        !u.isNullOrBlank() && (u.contains("googleusercontent.com") || u.contains("ggpht.com") || u.contains("mzstatic.com"))
    }?.highResThumbnailUrl
    return squareTrackArt
        ?: upgradedUri
        ?: playlist.tracks.firstNotNullOfOrNull { it.highResThumbnailUrl ?: it.thumbnailUrl }
}
