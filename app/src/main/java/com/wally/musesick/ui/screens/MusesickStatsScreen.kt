package com.wally.musesick.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.RectangleShape
import com.wally.musesick.model.AppTheme
import com.wally.musesick.ui.theme.LocalAppTheme
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenuItem
import com.wally.musesick.ui.components.MetroCirclingDots
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import com.wally.musesick.ui.components.AppleDropdownMenu
import com.wally.musesick.ui.components.AppleMenuHairline
import com.wally.musesick.ui.components.AppleMusicDialog
import com.wally.musesick.ui.components.AppleMusicPrimaryButton
import com.wally.musesick.ui.components.AppleMusicSecondaryButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.wally.musesick.model.AlbumStat
import com.wally.musesick.model.Artist
import com.wally.musesick.model.ArtistStat
import com.wally.musesick.model.GenreStat
import com.wally.musesick.model.MusesickStatsUiState
import com.wally.musesick.model.StatsMonthTab
import com.wally.musesick.model.Track
import com.wally.musesick.model.TrackStat
import com.wally.musesick.model.UserProfile
import com.wally.musesick.repository.ITunesGenreRepository
import com.wally.musesick.repository.YouTubeRepository
import com.wally.musesick.ui.components.AppleMenuBg
import com.wally.musesick.ui.components.AppleMenuDestructiveRed
import com.wally.musesick.ui.components.AppleMenuHairline
import com.wally.musesick.ui.components.AppleMenuMutedText
import com.wally.musesick.ui.components.GlassBackButton
import kotlinx.coroutines.delay
import java.text.NumberFormat

private enum class ReplayDetailSection {
    ARTISTS,
    SONGS,
    ALBUMS
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MusesickStatsScreen(
    stats: MusesickStatsUiState,
    userProfile: UserProfile,
    lovedTrackIds: Set<String> = emptySet(),
    onSelectYear: (Int?) -> Unit,
    onSelectMonth: (Int?) -> Unit,
    onArtistClick: (Artist) -> Unit,
    onTrackClick: (Track, List<Track>) -> Unit,
    onTrackLongClick: ((Track) -> Unit)? = null,
    onClearStats: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showYearMenu by remember { mutableStateOf(false) }
    var showClearConfirm by remember { mutableStateOf(false) }
    var expandedSection by remember { mutableStateOf<ReplayDetailSection?>(null) }
    var glowingMonthKey by remember { mutableStateOf<String?>(null) }
    var glowNonce by remember { mutableIntStateOf(0) }

    val monthListState = rememberLazyListState()
    val songsRowState = rememberLazyListState()
    val songsSnapFling = rememberSnapFlingBehavior(lazyListState = songsRowState)

    LaunchedEffect(stats.selectedMonthIndex, stats.monthTabs.size) {
        val targetIdx = stats.monthTabs.indexOfFirst { it.monthIndex == stats.selectedMonthIndex }
        if (targetIdx >= 0) {
            monthListState.animateScrollToItem((targetIdx - 2).coerceAtLeast(0))
        }
    }

    LaunchedEffect(glowNonce) {
        if (glowNonce > 0) {
            delay(320L)
            glowingMonthKey = null
        }
    }

    if (showClearConfirm) {
        AppleMusicDialog(
            onDismissRequest = { showClearConfirm = false },
            title = {
                Text(
                    text = "Reset Stats?",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            },
            text = {
                Text(
                    text = "This clears all recorded play counts and listening history.",
                    fontSize = 14.sp,
                    color = AppleMenuMutedText
                )
            },
            confirmButton = {
                AppleMusicPrimaryButton(
                    onClick = {
                        showClearConfirm = false
                        onClearStats()
                    },
                    containerColor = AppleMenuDestructiveRed,
                    contentColor = Color.White
                ) {
                    Text("Reset", fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                AppleMusicSecondaryButton(onClick = { showClearConfirm = false }) {
                    Text("Cancel", fontWeight = FontWeight.Medium)
                }
            }
        )
    }

    val topQueueTracks = remember(stats.topTracks) { stats.topTracks.map { it.track } }

    expandedSection?.let { section ->
        ReplaySeeAllDialog(
            section = section,
            stats = stats,
            lovedTrackIds = lovedTrackIds,
            onDismiss = { expandedSection = null },
            onArtistClick = { a ->
                expandedSection = null
                val matched = a.artistObj
                if (matched != null) {
                    onArtistClick(matched)
                } else {
                    stats.topTracks.firstOrNull {
                        it.track.artist.contains(a.name, ignoreCase = true)
                    }?.track?.let { onTrackClick(it, topQueueTracks) }
                }
            },
            onTrackClick = { t ->
                expandedSection = null
                onTrackClick(t, topQueueTracks)
            },
            onTrackLongClick = onTrackLongClick
        )
    }

    val accentColor = MaterialTheme.colorScheme.primary
    val bgColor = MaterialTheme.colorScheme.background
    val onBgColor = MaterialTheme.colorScheme.onBackground
    val mutedColor = MaterialTheme.colorScheme.onSurfaceVariant

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .background(bgColor),
        containerColor = bgColor,
        contentWindowInsets = WindowInsets(0.dp),
        topBar = {
            val isMetroStats = LocalAppTheme.current == AppTheme.METRO
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(
                        start = if (isMetroStats) 20.dp else 16.dp,
                        end = if (isMetroStats) 20.dp else 16.dp,
                        top = if (isMetroStats) 14.dp else 10.dp,
                        bottom = if (isMetroStats) 10.dp else 8.dp
                    ),
                verticalAlignment = Alignment.CenterVertically
            ) {
                GlassBackButton(onClick = onBack)
                Spacer(modifier = Modifier.width(14.dp))
                Text(
                    text = if (isMetroStats) "musesick stats" else "Stats",
                    style = if (isMetroStats) MaterialTheme.typography.headlineLarge else MaterialTheme.typography.headlineMedium,
                    fontWeight = if (isMetroStats) FontWeight.Light else FontWeight.Bold,
                    letterSpacing = if (isMetroStats) (-0.8).sp else 0.sp,
                    color = onBgColor,
                    modifier = Modifier.weight(1f)
                )

                // Year selector placed cleanly in top-right corner
                Box {
                    val isMetroYear = LocalAppTheme.current == AppTheme.METRO
                    val yearShape = if (isMetroYear) RectangleShape else CircleShape
                    Row(
                        modifier = Modifier
                            .height(34.dp)
                            .clip(yearShape)
                            .background(if (isMetroYear) Color.Black else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                            .border(if (isMetroYear) 1.2.dp else 0.6.dp, if (isMetroYear) Color.White.copy(alpha = 0.6f) else accentColor.copy(alpha = 0.35f), yearShape)
                            .clickable { showYearMenu = true }
                            .padding(start = 14.dp, end = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stats.selectedYear?.toString() ?: "All Time",
                            style = TextStyle(
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                platformStyle = PlatformTextStyle(includeFontPadding = false)
                            ),
                            color = onBgColor
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowDown,
                            contentDescription = "Select year",
                            tint = accentColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    AppleDropdownMenu(
                        expanded = showYearMenu,
                        onDismissRequest = { showYearMenu = false }
                    ) {
                        stats.availableYears.forEach { year ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = year.toString(),
                                        fontWeight = if (stats.selectedYear == year) FontWeight.Bold else FontWeight.Normal,
                                        color = if (stats.selectedYear == year) accentColor else Color.White
                                    )
                                },
                                onClick = {
                                    showYearMenu = false
                                    onSelectYear(year)
                                }
                            )
                        }
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = "All Time",
                                    fontWeight = if (stats.selectedYear == null) FontWeight.Bold else FontWeight.Normal,
                                    color = if (stats.selectedYear == null) accentColor else Color.White
                                )
                            },
                            onClick = {
                                showYearMenu = false
                                onSelectYear(null)
                            }
                        )
                        HorizontalDivider(thickness = 0.5.dp, color = AppleMenuHairline)
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = "Reset Stats",
                                    color = AppleMenuDestructiveRed,
                                    fontWeight = FontWeight.Medium
                                )
                            },
                            onClick = {
                                showYearMenu = false
                                showClearConfirm = true
                            }
                        )
                    }
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .navigationBarsPadding()
        ) {
            // Month Strip — bigger font, wider spacing, glow on tap + bold selected
            if (stats.monthTabs.isNotEmpty()) {
                LazyRow(
                    state = monthListState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp, bottom = 14.dp),
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(32.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    items(
                        items = stats.monthTabs,
                        key = { "month_${it.shortLabel}" }
                    ) { tab ->
                        MonthTabLabel(
                            tab = tab,
                            isSelected = tab.monthIndex == stats.selectedMonthIndex,
                            isPulsingGlow = glowingMonthKey == tab.shortLabel,
                            accentColor = accentColor,
                            selectedColor = onBgColor,
                            unselectedColor = mutedColor.copy(alpha = 0.65f),
                            onClick = {
                                glowingMonthKey = tab.shortLabel
                                glowNonce++
                                onSelectMonth(tab.monthIndex)
                            }
                        )
                    }
                }
            }

            if (stats.isLoading && stats.totalStreams == 0) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    MetroCirclingDots(ringSize = 38.dp, dotRadius = 2.8.dp)
                }
            } else if (stats.totalStreams == 0) {
                // Centered empty message directly on theme background with zero container/box
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(horizontal = 32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "No stats data for ${stats.periodLabel}",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = onBgColor,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Play songs to see your Top Artists, Top Songs, Top Albums, and Top Genres",
                            fontSize = 13.5.sp,
                            color = mutedColor,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(top = 6.dp, bottom = 44.dp)
                ) {
                    // 1. Hero Statement ("You listened for 1,592 minutes in November.")
                    item(key = "replay_hero_statement") {
                        val formattedMins = NumberFormat.getNumberInstance().format(stats.totalMinutes)
                        val suffix = when {
                            stats.selectedYear == null -> " overall."
                            stats.selectedMonthIndex == null -> " in ${stats.selectedYear}."
                            else -> " in ${stats.periodLabel}."
                        }
                        val isMetroHero = LocalAppTheme.current == AppTheme.METRO
                        val statement = buildAnnotatedString {
                            withStyle(SpanStyle(color = mutedColor.copy(alpha = 0.85f), fontWeight = if (isMetroHero) FontWeight.Light else FontWeight.Bold)) {
                                append(if (isMetroHero) "you listened for " else "You listened for ")
                            }
                            withStyle(SpanStyle(color = accentColor, fontWeight = if (isMetroHero) FontWeight.Normal else FontWeight.Bold)) {
                                append("$formattedMins ${if (stats.totalMinutes == 1) "minute" else "minutes"}")
                            }
                            withStyle(SpanStyle(color = mutedColor.copy(alpha = 0.85f), fontWeight = if (isMetroHero) FontWeight.Light else FontWeight.Bold)) {
                                append(suffix.lowercase())
                            }
                        }
                        Text(
                            text = statement,
                            style = TextStyle(
                                fontSize = if (isMetroHero) 32.sp else 28.sp,
                                lineHeight = if (isMetroHero) 38.sp else 33.sp,
                                letterSpacing = if (isMetroHero) (-0.8).sp else (-0.4).sp,
                                platformStyle = PlatformTextStyle(includeFontPadding = false)
                            ),
                            modifier = Modifier.padding(start = 20.dp, end = 24.dp, bottom = if (isMetroHero) 30.dp else 26.dp)
                        )
                    }

                    // 2. "Your Top Artists >"
                    if (stats.topArtists.isNotEmpty()) {
                        item(key = "top_artists_header", contentType = "header") {
                            ReplaySectionHeader(
                                title = "Your Top Artists",
                                onClick = { expandedSection = ReplayDetailSection.ARTISTS }
                            )
                        }
                        item(key = "top_artists_carousel", contentType = "artists_row") {
                            LazyRow(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 12.dp, bottom = 28.dp),
                                contentPadding = PaddingValues(horizontal = 20.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                itemsIndexed(
                                    items = stats.topArtists,
                                    key = { index, a -> "replay_artist_${index}_${a.name}" }
                                ) { index, artistStat ->
                                    AppleReplayArtistCard(
                                        rank = index + 1,
                                        stat = artistStat,
                                        onClick = {
                                            val matched = artistStat.artistObj
                                            if (matched != null) {
                                                onArtistClick(matched)
                                            } else {
                                                stats.topTracks.firstOrNull {
                                                    it.track.artist.contains(artistStat.name, ignoreCase = true)
                                                }?.track?.let { onTrackClick(it, topQueueTracks) }
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // 3. "Your Top Songs >" — Full-viewport-width 4-row pages so 3-dots reach the right edge
                    if (stats.topTracks.isNotEmpty()) {
                        item(key = "top_songs_header", contentType = "header") {
                            ReplaySectionHeader(
                                title = "Your Top Songs",
                                onClick = { expandedSection = ReplayDetailSection.SONGS }
                            )
                        }
                        item(key = "top_songs_columns", contentType = "songs_columns") {
                            val songColumns = remember(stats.topTracks) { stats.topTracks.chunked(4) }
                            LazyRow(
                                state = songsRowState,
                                flingBehavior = songsSnapFling,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 8.dp, bottom = 26.dp),
                                contentPadding = PaddingValues(horizontal = 20.dp),
                                horizontalArrangement = Arrangement.spacedBy(20.dp)
                            ) {
                                itemsIndexed(
                                    items = songColumns,
                                    key = { colIdx, _ -> "replay_song_col_$colIdx" }
                                ) { colIdx, batch ->
                                    Column(modifier = Modifier.fillParentMaxWidth()) {
                                        batch.forEachIndexed { rowIdx, trackStat ->
                                            val rank = colIdx * 4 + rowIdx + 1
                                            val isLoved = lovedTrackIds.contains(trackStat.track.id)
                                            AppleReplaySongRow(
                                                rank = rank,
                                                stat = trackStat,
                                                isLoved = isLoved,
                                                showDivider = rowIdx < batch.lastIndex,
                                                onClick = { onTrackClick(trackStat.track, topQueueTracks) },
                                                onMoreClick = if (onTrackLongClick != null) {
                                                    { onTrackLongClick(trackStat.track) }
                                                } else null
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 4. "Your Top Albums >"
                    if (stats.topAlbums.isNotEmpty()) {
                        item(key = "top_albums_header", contentType = "header") {
                            ReplaySectionHeader(
                                title = "Your Top Albums",
                                onClick = { expandedSection = ReplayDetailSection.ALBUMS }
                            )
                        }
                        item(key = "top_albums_carousel", contentType = "albums_row") {
                            LazyRow(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 12.dp, bottom = 28.dp),
                                contentPadding = PaddingValues(horizontal = 20.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                itemsIndexed(
                                    items = stats.topAlbums,
                                    key = { index, alb -> "replay_album_${index}_${alb.title}" }
                                ) { index, albumStat ->
                                    AppleReplayAlbumCard(
                                        rank = index + 1,
                                        stat = albumStat,
                                        onClick = {
                                            albumStat.leadTrack?.let { onTrackClick(it, topQueueTracks) }
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // 5. "Your Top Genres"
                    if (stats.topGenres.isNotEmpty()) {
                        item(key = "top_genres_header", contentType = "header") {
                            ReplaySectionHeader(
                                title = "Your Top Genres",
                                onClick = null
                            )
                        }
                        item(key = "top_genres_row", contentType = "genres_row") {
                            LazyRow(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 12.dp, bottom = 12.dp),
                                contentPadding = PaddingValues(horizontal = 20.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                itemsIndexed(
                                    items = stats.topGenres,
                                    key = { index, g -> "replay_genre_${index}_${g.name}" }
                                ) { index, genre ->
                                    AppleReplayGenreCard(rank = index + 1, genre = genre)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MonthTabLabel(
    tab: StatsMonthTab,
    isSelected: Boolean,
    isPulsingGlow: Boolean,
    accentColor: Color,
    selectedColor: Color,
    unselectedColor: Color,
    onClick: () -> Unit
) {
    val targetGlow = when {
        isPulsingGlow -> 0.85f
        isSelected -> 0.30f
        else -> 0f
    }
    val glowAlpha by animateFloatAsState(
        targetValue = targetGlow,
        animationSpec = tween(durationMillis = if (isPulsingGlow) 140 else 320),
        label = "monthTabGlowAlpha"
    )
    val labelColor by animateColorAsState(
        targetValue = if (isSelected) selectedColor else unselectedColor,
        animationSpec = tween(durationMillis = 180),
        label = "monthTabColor"
    )
    val interactionSource = remember { MutableInteractionSource() }

    Text(
        text = tab.shortLabel,
        style = TextStyle(
            fontSize = 17.5.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            shadow = if (glowAlpha > 0.02f) {
                Shadow(
                    color = accentColor.copy(alpha = glowAlpha),
                    blurRadius = if (isPulsingGlow) 24f else 14f
                )
            } else null,
            platformStyle = PlatformTextStyle(includeFontPadding = false)
        ),
        color = labelColor,
        modifier = Modifier
            .drawBehind {
                if (glowAlpha > 0.02f) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                accentColor.copy(alpha = glowAlpha * 0.42f),
                                Color.Transparent
                            )
                        ),
                        radius = size.maxDimension * 0.9f
                    )
                }
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 4.dp, vertical = 6.dp)
    )
}

@Composable
private fun ReplaySectionHeader(
    title: String,
    onClick: (() -> Unit)?
) {
    val isMetroHeader = LocalAppTheme.current == AppTheme.METRO
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 20.dp, vertical = if (isMetroHeader) 6.dp else 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = if (isMetroHeader) title.lowercase() else title,
            style = TextStyle(
                fontSize = if (isMetroHeader) 26.sp else 21.sp,
                fontWeight = if (isMetroHeader) FontWeight.Light else FontWeight.Bold,
                letterSpacing = if (isMetroHeader) (-0.5).sp else (-0.3).sp,
                platformStyle = PlatformTextStyle(includeFontPadding = false)
            ),
            color = MaterialTheme.colorScheme.onBackground
        )
        if (onClick != null) {
            Spacer(modifier = Modifier.width(3.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(23.dp)
            )
        }
    }
}

@Composable
private fun AppleReplayArtistCard(
    rank: Int,
    stat: ArtistStat,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val thumb = YouTubeRepository.toHighResThumbnailUrl(stat.thumbnailUrl) ?: stat.thumbnailUrl
    val formattedMins = NumberFormat.getNumberInstance().format(stat.minutes)

    val isMetro = LocalAppTheme.current == AppTheme.METRO
    val tileShape = if (isMetro) RectangleShape else RoundedCornerShape(14.dp)
    Box(
        modifier = Modifier
            .width(226.dp)
            .height(282.dp)
            .clip(tileShape)
            .background(if (isMetro) Color(0xFF0C0C0C) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            .border(if (isMetro) 1.dp else 0.5.dp, Color.White.copy(alpha = if (isMetro) 0.24f else 0.14f), tileShape)
            .clickable(onClick = onClick)
    ) {
        if (!thumb.isNullOrBlank()) {
            val req = remember(thumb) {
                ImageRequest.Builder(context)
                    .data(thumb)
                    .size(560, 560)
                    .crossfade(false)
                    .build()
            }
            AsyncImage(
                model = req,
                contentDescription = stat.name,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.65f),
                    modifier = Modifier.size(64.dp)
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color.Black.copy(alpha = 0.32f),
                        0.30f to Color.Transparent,
                        0.60f to Color.Black.copy(alpha = 0.25f),
                        1.0f to Color.Black.copy(alpha = 0.88f)
                    )
                )
        )

        val isMetroRank = LocalAppTheme.current == AppTheme.METRO
        Text(
            text = "$rank",
            style = TextStyle(
                fontSize = if (isMetroRank) 40.sp else 35.sp,
                fontWeight = if (isMetroRank) FontWeight.ExtraLight else FontWeight.Bold,
                platformStyle = PlatformTextStyle(includeFontPadding = false)
            ),
            color = Color.White,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 15.dp, top = 12.dp)
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stat.name,
                style = TextStyle(
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    platformStyle = PlatformTextStyle(includeFontPadding = false)
                ),
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = "$formattedMins ${if (stat.minutes == 1) "minute" else "minutes"}",
                style = TextStyle(
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Normal,
                    platformStyle = PlatformTextStyle(includeFontPadding = false)
                ),
                color = Color.White.copy(alpha = 0.68f),
                maxLines = 1
            )
        }
    }
}

@Composable
private fun AppleReplaySongRow(
    rank: Int,
    stat: TrackStat,
    isLoved: Boolean,
    showDivider: Boolean,
    onClick: () -> Unit,
    onMoreClick: (() -> Unit)?
) {
    val context = LocalContext.current
    val thumb = YouTubeRepository.toCompactThumbnailUrl(stat.track.thumbnailUrl) ?: stat.track.thumbnailUrl
    val cleanArtist = remember(stat.track.artist) {
        ITunesGenreRepository.normalizePrimaryArtistName(stat.track.artist).ifBlank { stat.track.artist }
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp)
                .clickable(onClick = onClick),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.width(12.dp),
                contentAlignment = Alignment.Center
            ) {
                if (isLoved) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = "Loved",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(9.dp)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    .border(0.4.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(6.dp)),
                contentAlignment = Alignment.Center
            ) {
                if (!thumb.isNullOrBlank()) {
                    val req = remember(thumb) {
                        ImageRequest.Builder(context)
                            .data(thumb)
                            .size(144, 144)
                            .crossfade(false)
                            .build()
                    }
                    AsyncImage(
                        model = req,
                        contentDescription = stat.track.title,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.MusicNote,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Text(
                text = "$rank",
                style = TextStyle(
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.Bold,
                    platformStyle = PlatformTextStyle(includeFontPadding = false)
                ),
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
                modifier = Modifier.width(28.dp)
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = stat.track.title,
                    style = TextStyle(
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.Medium,
                        platformStyle = PlatformTextStyle(includeFontPadding = false)
                    ),
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "$cleanArtist · ${stat.playCount} ${if (stat.playCount == 1) "Play" else "Plays"}",
                    style = TextStyle(
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Normal,
                        platformStyle = PlatformTextStyle(includeFontPadding = false)
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (onMoreClick != null) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onMoreClick),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "Track options",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        if (showDivider) {
            HorizontalDivider(
                thickness = 0.5.dp,
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.22f),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 66.dp)
            )
        }
    }
}

@Composable
private fun AppleReplayAlbumCard(
    rank: Int,
    stat: AlbumStat,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val cover = YouTubeRepository.toHighResThumbnailUrl(stat.thumbnailUrl) ?: stat.thumbnailUrl
    val formattedMins = NumberFormat.getNumberInstance().format(stat.minutes)

    val isMetro = LocalAppTheme.current == AppTheme.METRO
    val albumShape = if (isMetro) RectangleShape else RoundedCornerShape(10.dp)
    Column(
        modifier = Modifier
            .width(168.dp)
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .size(168.dp)
                .clip(albumShape)
                .background(if (isMetro) Color(0xFF0C0C0C) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                .border(if (isMetro) 1.dp else 0.5.dp, Color.White.copy(alpha = if (isMetro) 0.24f else 0.14f), albumShape),
            contentAlignment = Alignment.Center
        ) {
            if (!cover.isNullOrBlank()) {
                val req = remember(cover) {
                    ImageRequest.Builder(context)
                        .data(cover)
                        .size(420, 420)
                        .crossfade(false)
                        .build()
                }
                AsyncImage(
                    model = req,
                    contentDescription = stat.title,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Icon(
                    imageVector = Icons.Default.MusicNote,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(40.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "$rank",
            style = TextStyle(
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                platformStyle = PlatformTextStyle(includeFontPadding = false)
            ),
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(3.dp))

        Text(
            text = stat.title,
            style = TextStyle(
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                platformStyle = PlatformTextStyle(includeFontPadding = false)
            ),
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(modifier = Modifier.height(2.dp))

        Text(
            text = stat.artist,
            style = TextStyle(
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Normal,
                platformStyle = PlatformTextStyle(includeFontPadding = false)
            ),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(modifier = Modifier.height(1.dp))

        Text(
            text = "$formattedMins ${if (stat.minutes == 1) "minute" else "minutes"}",
            style = TextStyle(
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Normal,
                platformStyle = PlatformTextStyle(includeFontPadding = false)
            ),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
    }
}

@Composable
private fun AppleReplayGenreCard(
    rank: Int,
    genre: GenreStat
) {
    val isMetro = LocalAppTheme.current == AppTheme.METRO
    val genreShape = if (isMetro) RectangleShape else RoundedCornerShape(14.dp)
    val pct = "${(genre.percentage * 100).toInt()}%"
    Column(
        modifier = Modifier
            .width(156.dp)
            .clip(genreShape)
            .background(if (isMetro) Color.Black else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f))
            .border(if (isMetro) 1.dp else 0.6.dp, if (isMetro) Color.White.copy(alpha = 0.24f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f), genreShape)
            .padding(14.dp)
    ) {
        Text(
            text = "$rank",
            style = TextStyle(
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                platformStyle = PlatformTextStyle(includeFontPadding = false)
            ),
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = genre.name,
            style = TextStyle(
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                platformStyle = PlatformTextStyle(includeFontPadding = false)
            ),
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = "$pct · ${genre.playCount} plays",
            style = TextStyle(
                fontSize = 12.sp,
                platformStyle = PlatformTextStyle(includeFontPadding = false)
            ),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
    }
}

@Composable
private fun ReplaySeeAllDialog(
    section: ReplayDetailSection,
    stats: MusesickStatsUiState,
    lovedTrackIds: Set<String>,
    onDismiss: () -> Unit,
    onArtistClick: (ArtistStat) -> Unit,
    onTrackClick: (Track) -> Unit,
    onTrackLongClick: ((Track) -> Unit)?
) {
    val title = when (section) {
        ReplayDetailSection.ARTISTS -> "Your Top Artists"
        ReplayDetailSection.SONGS -> "Your Top Songs"
        ReplayDetailSection.ALBUMS -> "Your Top Albums"
    }

    AppleMusicDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(
                    text = title,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = stats.periodLabel,
                    fontSize = 12.5.sp,
                    color = AppleMenuMutedText
                )
            }
        },
        text = {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(380.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                when (section) {
                    ReplayDetailSection.ARTISTS -> {
                        itemsIndexed(stats.topArtists, key = { i, a -> "dlg_a_${i}_${a.name}" }) { idx, a ->
                            val thumb = YouTubeRepository.toCompactThumbnailUrl(a.thumbnailUrl) ?: a.thumbnailUrl
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { onArtistClick(a) }
                                    .padding(vertical = 6.dp, horizontal = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${idx + 1}",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    modifier = Modifier.width(26.dp)
                                )
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF1E1E22)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (!thumb.isNullOrBlank()) {
                                        AsyncImage(
                                            model = thumb,
                                            contentDescription = a.name,
                                            modifier = Modifier.fillMaxSize(),
                                            contentScale = ContentScale.Crop
                                        )
                                    } else {
                                        Icon(Icons.Default.Person, contentDescription = null, tint = AppleMenuMutedText)
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(a.name, fontSize = 14.5.sp, fontWeight = FontWeight.SemiBold, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("${a.minutes} minutes · ${a.playCount} plays", fontSize = 12.sp, color = AppleMenuMutedText)
                                }
                            }
                        }
                    }
                    ReplayDetailSection.SONGS -> {
                        itemsIndexed(stats.topTracks, key = { i, t -> "dlg_s_${i}_${t.track.id}" }) { idx, t ->
                            AppleReplaySongRow(
                                rank = idx + 1,
                                stat = t,
                                isLoved = lovedTrackIds.contains(t.track.id),
                                showDivider = idx < stats.topTracks.lastIndex,
                                onClick = { onTrackClick(t.track) },
                                onMoreClick = if (onTrackLongClick != null) {
                                    { onTrackLongClick(t.track) }
                                } else null
                            )
                        }
                    }
                    ReplayDetailSection.ALBUMS -> {
                        itemsIndexed(stats.topAlbums, key = { i, alb -> "dlg_alb_${i}_${alb.title}" }) { idx, alb ->
                            val thumb = YouTubeRepository.toCompactThumbnailUrl(alb.thumbnailUrl) ?: alb.thumbnailUrl
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { alb.leadTrack?.let(onTrackClick) }
                                    .padding(vertical = 6.dp, horizontal = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${idx + 1}",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    modifier = Modifier.width(26.dp)
                                )
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Color(0xFF1E1E22)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (!thumb.isNullOrBlank()) {
                                        AsyncImage(
                                            model = thumb,
                                            contentDescription = alb.title,
                                            modifier = Modifier.fillMaxSize(),
                                            contentScale = ContentScale.Crop
                                        )
                                    } else {
                                        Icon(Icons.Default.MusicNote, contentDescription = null, tint = AppleMenuMutedText)
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(alb.title, fontSize = 14.5.sp, fontWeight = FontWeight.SemiBold, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("${alb.artist} · ${alb.minutes} minutes", fontSize = 12.sp, color = AppleMenuMutedText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            AppleMusicPrimaryButton(onClick = onDismiss) {
                Text("Done", fontWeight = FontWeight.SemiBold)
            }
        }
    )
}
