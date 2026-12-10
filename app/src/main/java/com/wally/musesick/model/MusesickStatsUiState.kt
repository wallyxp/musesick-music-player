package com.wally.musesick.model

import androidx.compose.runtime.Immutable

@Immutable
data class StatsMonthTab(
    val monthIndex: Int?, // 0..11 for Jan..Dec, null for "All" (whole year)
    val shortLabel: String, // "Jan", "Feb", ..., "Sept", "Oct", "Nov", "Dec", "Year"
    val fullName: String    // "January", ..., "December", "2026"
)

@Immutable
data class ArtistStat(
    val name: String,
    val thumbnailUrl: String?,
    val artistObj: Artist?,
    val playCount: Int,
    val minutes: Int
)

@Immutable
data class TrackStat(
    val track: Track,
    val playCount: Int,
    val minutes: Int
)

@Immutable
data class AlbumStat(
    val title: String,
    val artist: String,
    val thumbnailUrl: String?,
    val playCount: Int,
    val minutes: Int,
    val leadTrack: Track? = null
)

@Immutable
data class GenreStat(
    val name: String,
    val playCount: Int,
    val percentage: Float,
    val topArtistsSummary: String = ""
)

@Immutable
data class DailyListeningBar(
    val label: String,
    val minutes: Int,
    val isHighlight: Boolean = false
)

@Immutable
data class MusesickStatsUiState(
    val selectedYear: Int? = null, // null = All Time
    val availableYears: List<Int> = emptyList(),
    val selectedMonthIndex: Int? = null, // null = Whole Year / All Time
    val monthTabs: List<StatsMonthTab> = emptyList(),
    val periodLabel: String = "This Month",
    val isWholeYear: Boolean = false,
    val totalMinutes: Int = 0,
    val previousMinutes: Int = 0,
    val deltaPercent: Int? = null,
    val totalStreams: Int = 0,
    val uniqueArtists: Int = 0,
    val uniqueTracks: Int = 0,
    val newArtistsCount: Int = 0,
    val newTracksCount: Int = 0,
    val activeDaysCount: Int = 0,
    val peakTimeOfDay: String = "Evening",
    val peakHourRange: String = "5 PM – 9 PM",
    val streakDays: Int = 0,
    val topArtist: ArtistStat? = null,
    val topArtists: List<ArtistStat> = emptyList(),
    val topTracks: List<TrackStat> = emptyList(),
    val topAlbums: List<AlbumStat> = emptyList(),
    val topGenres: List<GenreStat> = emptyList(),
    val dailyActivity: List<DailyListeningBar> = emptyList(),
    val isLoading: Boolean = false
)
