package com.wally.musesick.model

import androidx.compose.runtime.Immutable

enum class AudioFormat(val label: String) {
    MP3("MP3"),
    M4A("M4A"),
    FLAC("FLAC"),
    YOUTUBE("YT STREAM")
}

@Immutable
data class Track(
    val id: String,
    val title: String,
    val artist: String,
    val durationMs: Long = 0L,
    val thumbnailUrl: String? = null,
    val contentUri: String? = null,
    val isLocal: Boolean = false,
    val audioFormat: AudioFormat = if (isLocal) AudioFormat.MP3 else AudioFormat.YOUTUBE,
    val bitrate: String? = null,
    val sizeFormatted: String? = null,
    val isVideo: Boolean = false
) {
    val formattedDuration: String
        get() {
            if (durationMs <= 0) return "--:--"
            val totalSeconds = durationMs / 1000
            val minutes = totalSeconds / 60
            val seconds = totalSeconds % 60
            return String.format("%02d:%02d", minutes, seconds)
        }

    val lowResThumbnailUrl: String?
        get() = com.wally.musesick.repository.YouTubeRepository.toLowResThumbnailUrl(thumbnailUrl)

    val highResThumbnailUrl: String?
        get() = com.wally.musesick.repository.YouTubeRepository.toHighResThumbnailUrl(thumbnailUrl)
}

@Immutable
data class Artist(
    val id: String,
    val name: String,
    val thumbnailUrl: String? = null,
    val subtitle: String? = null,
    val browseId: String? = null,
    val isCustom: Boolean = false,
    val isVisible: Boolean = true
)

@Immutable
data class Album(
    val id: String,
    val title: String,
    val artist: String,
    val thumbnailUrl: String? = null,
    val year: String? = null,
    val browseId: String? = null
)

enum class SearchFilter(val label: String) {
    ALL("All"),
    SONGS("Songs"),
    ARTISTS("Artists"),
    ALBUMS("Albums"),
    PLAYLISTS("Playlists")
}

enum class RecentSearchType {
    ARTIST,
    ALBUM,
    SONG,
    PLAYLIST,
    QUERY
}

@Immutable
data class RecentSearchItem(
    val key: String,
    val type: RecentSearchType,
    val title: String,
    val subtitle: String? = null,
    val thumbnailUrl: String? = null,
    val artist: Artist? = null,
    val album: Album? = null,
    val track: Track? = null,
    val playlist: Playlist? = null
)

@Immutable
data class SearchResult(
    val songs: List<Track> = emptyList(),
    val artists: List<Artist> = emptyList(),
    val albums: List<Album> = emptyList(),
    val playlists: List<Playlist> = emptyList()
)

data class ArtistDetailData(
    val albums: List<Album> = emptyList(),
    val songs: List<Track> = emptyList(),
    val allSongsBrowseId: String? = null,
    val allSongsParams: String? = null
)
