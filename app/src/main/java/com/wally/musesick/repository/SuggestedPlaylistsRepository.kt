package com.wally.musesick.repository

import android.content.Context
import com.wally.musesick.model.Artist
import com.wally.musesick.model.AudioFormat
import com.wally.musesick.model.Playlist
import com.wally.musesick.model.Track
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

class SuggestedPlaylistsRepository(
    private val context: Context,
    private val youtubeRepository: YouTubeRepository,
    private val playCountRepository: PlayCountRepository
) {

    private val iTunesGenreRepository = ITunesGenreRepository()

    private val playlistsFile: File
        get() = File(context.filesDir, "suggested_playlists.json")

    private val exploreFile: File
        get() = File(context.filesDir, "explore_genre_playlists.json")

    private val browseCoversFile: File
        get() = File(context.filesDir, "browse_category_covers.json")

    private val artistGenresFile: File
        get() = File(context.filesDir, "artist_genres_v1.json")

    private val trackAlbumsFile: File
        get() = File(context.filesDir, "track_albums_v1.json")

    private val mutex = Mutex()
    private val exploreMutex = Mutex()
    private val browseCoversMutex = Mutex()
    private val artistGenresMutex = Mutex()
    private val trackAlbumsMutex = Mutex()

    companion object {
        const val PLAYLIST_TOP_SONGS = "suggested_top_songs"
        const val PLAYLIST_NEW_RELEASES = "suggested_new_releases"
        const val PLAYLIST_GENRE_DISCOVERIES = "suggested_genre_discoveries"
        const val PLAYLIST_MOST_PLAYED = "suggested_most_played"
        const val PLAYLIST_RELATED_ARTISTS = "suggested_related_artists"

        private const val REFRESH_INTERVAL_MS = 24 * 60 * 60 * 1000L // 24 hours
    }

    private fun computeFingerprint(artists: List<Artist>): String {
        return artists.map { it.id }.sorted().joinToString(",")
    }

    suspend fun getCachedPlaylists(): List<Playlist> = withContext(Dispatchers.IO) {
        mutex.withLock {
            loadPlaylistsFromFile(playlistsFile).first
        }
    }

    suspend fun shouldRefresh(favoriteArtists: List<Artist>): Boolean = withContext(Dispatchers.IO) {
        if (favoriteArtists.isEmpty()) return@withContext false
        mutex.withLock {
            val (cached, lastRefresh, fingerprint) = loadPlaylistsFromFile(playlistsFile)
            if (cached.isEmpty() || cached.size < 5) return@withLock true
            val now = System.currentTimeMillis()
            if (now - lastRefresh > REFRESH_INTERVAL_MS) return@withLock true
            if (fingerprint != computeFingerprint(favoriteArtists)) return@withLock true
            false
        }
    }

    suspend fun getCachedExploreGenrePlaylists(): List<Playlist> = withContext(Dispatchers.IO) {
        exploreMutex.withLock {
            loadPlaylistsFromFile(exploreFile).first
        }
    }

    suspend fun shouldRefreshExploreGenres(favoriteArtists: List<Artist>): Boolean = withContext(Dispatchers.IO) {
        if (favoriteArtists.isEmpty()) return@withContext false
        exploreMutex.withLock {
            val (cached, lastRefresh, fingerprint) = loadPlaylistsFromFile(exploreFile)
            if (cached.isEmpty()) return@withLock true
            val now = System.currentTimeMillis()
            if (now - lastRefresh > REFRESH_INTERVAL_MS) return@withLock true
            if (fingerprint != computeFingerprint(favoriteArtists)) return@withLock true
            false
        }
    }

    private fun pickHighResCover(
        tracks: List<Track>,
        fallbackArtistUrl: String?,
        extraFallback: String? = null
    ): String? {
        val squareTrackThumb = tracks.firstOrNull {
            val u = it.thumbnailUrl
            !u.isNullOrBlank() && (u.contains("googleusercontent.com") || u.contains("ggpht.com"))
        }?.thumbnailUrl
        val chosen = squareTrackThumb
            ?: fallbackArtistUrl
            ?: tracks.firstOrNull { !it.thumbnailUrl.isNullOrBlank() }?.thumbnailUrl
            ?: extraFallback
        return YouTubeRepository.toHighResThumbnailUrl(chosen) ?: chosen
    }

    suspend fun generateOrRefreshPlaylists(favoriteArtists: List<Artist>): List<Playlist> = withContext(Dispatchers.IO) {
        if (favoriteArtists.isEmpty()) return@withContext emptyList()

        val fingerprint = computeFingerprint(favoriteArtists)
        val now = System.currentTimeMillis()

        // 1. Top Songs Mix (interleaved top songs of favorite artists)
        val topSongs = youtubeRepository.fetchTopSongsForArtists(favoriteArtists, maxPerArtist = 5)
        val topSongsCover = pickHighResCover(topSongs, favoriteArtists.firstOrNull()?.thumbnailUrl)
        val playlistTopSongs = Playlist(
            id = PLAYLIST_TOP_SONGS,
            title = "Top Songs Mix",
            imageUri = topSongsCover,
            tracks = topSongs,
            createdAt = now
        )

        // 2. Recent Releases
        val recentTracks = youtubeRepository.fetchRecentReleasesForArtists(favoriteArtists, maxTracks = 25)
        val recentCover = pickHighResCover(recentTracks, favoriteArtists.getOrNull(1)?.thumbnailUrl, topSongsCover)
        val playlistNewReleases = Playlist(
            id = PLAYLIST_NEW_RELEASES,
            title = "Recent Releases",
            imageUri = recentCover,
            tracks = recentTracks.ifEmpty { topSongs.shuffled() },
            createdAt = now
        )

        // 3. Genre Discoveries
        val genreTracks = youtubeRepository.fetchGenrePopularSongs(favoriteArtists, maxTracks = 25)
        val genreCover = pickHighResCover(genreTracks, favoriteArtists.getOrNull(2)?.thumbnailUrl, topSongsCover)
        val playlistGenreDiscoveries = Playlist(
            id = PLAYLIST_GENRE_DISCOVERIES,
            title = "Genre Discoveries",
            imageUri = genreCover,
            tracks = genreTracks.ifEmpty { topSongs },
            createdAt = now
        )

        // 4. Most Played (from internal JSON play counts)
        val mostPlayedTracks = playCountRepository.getMostPlayedTracks(limit = 30)
        val mostPlayedList = if (mostPlayedTracks.isNotEmpty()) {
            mostPlayedTracks
        } else {
            // Fallback for new installs: top favorite songs so playlist is not empty
            topSongs.take(15)
        }
        val mostPlayedCover = pickHighResCover(mostPlayedList, favoriteArtists.firstOrNull()?.thumbnailUrl, topSongsCover)
        val playlistMostPlayed = Playlist(
            id = PLAYLIST_MOST_PLAYED,
            title = "Most Played",
            imageUri = mostPlayedCover,
            tracks = mostPlayedList,
            createdAt = now
        )

        // 5. Related Artists Mix
        val relatedTracks = youtubeRepository.fetchRelatedArtistsSongs(favoriteArtists, maxTracks = 25)
        val relatedCover = pickHighResCover(relatedTracks, favoriteArtists.lastOrNull()?.thumbnailUrl, topSongsCover)
        val playlistRelatedArtists = Playlist(
            id = PLAYLIST_RELATED_ARTISTS,
            title = "Related Artists Mix",
            imageUri = relatedCover,
            tracks = relatedTracks.ifEmpty { topSongs.reversed() },
            createdAt = now
        )

        val result = listOf(
            playlistTopSongs,
            playlistNewReleases,
            playlistGenreDiscoveries,
            playlistMostPlayed,
            playlistRelatedArtists
        )

        mutex.withLock {
            savePlaylistsToFile(playlistsFile, result, now, fingerprint)
        }

        result
    }

    /**
     * Resolves real genres from favourite artists via iTunes Search API, fetches live iTunes Top Songs
     * per genre plus parallel YouTube Music genre playlists, and builds as many unique discovery
     * playlists as possible. Cached daily (24h) or until favourite artists change.
     */
    suspend fun generateOrRefreshExploreGenrePlaylists(favoriteArtists: List<Artist>): List<Playlist> = withContext(Dispatchers.IO) {
        if (favoriteArtists.isEmpty()) return@withContext emptyList()

        val fingerprint = computeFingerprint(favoriteArtists)
        val now = System.currentTimeMillis()
        val semaphore = Semaphore(4)

        val resolvedGenres = iTunesGenreRepository.resolveGenresForArtists(favoriteArtists)
        val genreQueries = resolvedGenres
            .mapNotNull { ITunesGenreRepository.sanitizeGenreLabel(it.genreName) }
            .ifEmpty {
                favoriteArtists.mapNotNull { ITunesGenreRepository.sanitizeGenreLabel(it.subtitle) }
            }
            .distinctBy { it.lowercase() }
            .take(6)

        val genreIdsToFetch = resolvedGenres
            .filter { it.genreId.isNotBlank() }
            .distinctBy { it.genreId }
            .take(6)

        // 1. Fetch iTunes Top Songs RSS mixes AND YouTube Music genre playlist search results in parallel
        val (itunesMixes, ytDiscovered) = coroutineScope {
            val itunesDeferred = genreIdsToFetch.map { info ->
                async {
                    semaphore.withPermit {
                        iTunesGenreRepository.fetchTopSongsPlaylistForGenre(
                            genreId = info.genreId,
                            genreName = info.genreName,
                            now = now
                        )
                    }
                }
            }

            val ytSearchQueries = buildList {
                genreQueries.forEach { g ->
                    add("$g essentials mix")
                    add("best $g playlist")
                }
                favoriteArtists.take(3).forEach { a ->
                    add("${a.name} radio mix")
                }
            }.distinct()

            val ytSearchDeferred = ytSearchQueries.map { q ->
                async {
                    semaphore.withPermit {
                        youtubeRepository.searchGenrePlaylists(q, maxResults = 3)
                    }
                }
            }

            val itunesList = itunesDeferred.awaitAll().filterNotNull()
            val discoveredList = ytSearchDeferred.awaitAll().flatten()
            itunesList to discoveredList
        }

        // 2. Fetch full tracks for discovered unique YouTube playlists in parallel (up to 14 unique ones)
        val excludedTitles = setOf(
            "top songs mix",
            "recent releases",
            "genre discoveries",
            "most played",
            "related artists mix"
        )
        val uniqueCandidates = mutableListOf<YouTubeRepository.DiscoveredYtPlaylist>()
        val seenIds = mutableSetOf<String>()
        val seenTitles = mutableSetOf<String>()
        seenTitles.addAll(excludedTitles)
        itunesMixes.forEach { seenTitles.add(it.title.trim().lowercase()) }

        for (item in ytDiscovered) {
            val normTitle = item.title.trim().lowercase()
            if (item.browseId !in seenIds && normTitle !in seenTitles && uniqueCandidates.size < 14) {
                seenIds.add(item.browseId)
                seenTitles.add(normTitle)
                uniqueCandidates.add(item)
            }
        }

        val ytMixes = coroutineScope {
            uniqueCandidates.map { candidate ->
                async {
                    semaphore.withPermit {
                        try {
                            val data = youtubeRepository.fetchPlaylistFromYouTube(candidate.browseId)
                            val tracks = data?.tracks?.filter { !it.isVideo }.orEmpty()
                            if (tracks.size >= 4) {
                                val hdCover = pickHighResCover(
                                    tracks = tracks,
                                    fallbackArtistUrl = candidate.thumbnailUrl,
                                    extraFallback = data?.thumbnailUrl
                                )
                                Playlist(
                                    id = "explore_yt_${candidate.browseId}",
                                    title = candidate.title,
                                    imageUri = hdCover,
                                    tracks = tracks,
                                    createdAt = now
                                )
                            } else {
                                null
                            }
                        } catch (_: Exception) {
                            null
                        }
                    }
                }
            }.awaitAll().filterNotNull()
        }

        // Interleave iTunes genre charts and YouTube Music genre playlists for variety
        val combined = mutableListOf<Playlist>()
        val maxLen = maxOf(itunesMixes.size, ytMixes.size)
        for (i in 0 until maxLen) {
            if (i < itunesMixes.size) combined.add(itunesMixes[i])
            if (i < ytMixes.size) combined.add(ytMixes[i])
        }

        exploreMutex.withLock {
            savePlaylistsToFile(exploreFile, combined, now, fingerprint)
        }

        combined
    }

    suspend fun getCachedBrowseCategoryCovers(): Map<String, String> = withContext(Dispatchers.IO) {
        browseCoversMutex.withLock {
            loadBrowseCoversFromFile().first
        }
    }

    suspend fun getOrFetchBrowseCategoryCovers(
        categories: List<Pair<String, String>>
    ): Map<String, String> = withContext(Dispatchers.IO) {
        val (cached, lastRefresh) = browseCoversMutex.withLock { loadBrowseCoversFromFile() }
        val now = System.currentTimeMillis()
        val isFresh = now - lastRefresh < 7L * 24 * 60 * 60 * 1000L
        val missing = categories.filter { (key, _) -> cached[key.lowercase()].isNullOrBlank() }
        if (isFresh && missing.isEmpty()) {
            return@withContext cached
        }

        val toFetch = if (isFresh) missing else categories
        val semaphore = Semaphore(4)
        val fetchedPairs = coroutineScope {
            toFetch.map { (key, query) ->
                async {
                    semaphore.withPermit {
                        val url = iTunesGenreRepository.fetchCompactArtworkForQuery(query)
                        if (!url.isNullOrBlank()) key.lowercase() to url else null
                    }
                }
            }.awaitAll().filterNotNull()
        }

        val merged = cached.toMutableMap().apply {
            fetchedPairs.forEach { (k, v) -> put(k, v) }
        }
        if (merged.isNotEmpty()) {
            browseCoversMutex.withLock {
                saveBrowseCoversToFile(merged, now)
            }
        }
        merged
    }

    private fun loadBrowseCoversFromFile(): Pair<Map<String, String>, Long> {
        if (!browseCoversFile.exists()) return emptyMap<String, String>() to 0L
        return try {
            val root = JSONObject(browseCoversFile.readText())
            val ts = root.optLong("timestamp", 0L)
            val coversObj = root.optJSONObject("covers") ?: return emptyMap<String, String>() to ts
            val map = mutableMapOf<String, String>()
            val keys = coversObj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                val v = coversObj.optString(k, "").trim()
                if (v.isNotBlank()) map[k.lowercase()] = v
            }
            map to ts
        } catch (_: Exception) {
            emptyMap<String, String>() to 0L
        }
    }

    private fun saveBrowseCoversToFile(covers: Map<String, String>, timestamp: Long) {
        try {
            val root = JSONObject().apply {
                put("timestamp", timestamp)
                put("covers", JSONObject().apply {
                    covers.forEach { (k, v) -> put(k, v) }
                })
            }
            browseCoversFile.writeText(root.toString(2))
        } catch (_: Exception) {
        }
    }

    suspend fun getCachedArtistGenres(): Map<String, String> = withContext(Dispatchers.IO) {
        artistGenresMutex.withLock {
            loadArtistGenresFromFile()
        }
    }

    suspend fun resolveAndCacheArtistGenres(
        artistNames: List<String>,
        fetchMissing: Boolean = true
    ): Map<String, String> = withContext(Dispatchers.IO) {
        val cached = artistGenresMutex.withLock { loadArtistGenresFromFile() }
        val normalizedNames = artistNames
            .map { ITunesGenreRepository.normalizePrimaryArtistName(it) }
            .filter { it.isNotBlank() && !it.equals("Unknown Artist", ignoreCase = true) }
            .distinctBy { it.lowercase() }

        val missing = normalizedNames.filter { cached[it.lowercase()].isNullOrBlank() }.take(15)
        if (!fetchMissing || missing.isEmpty()) {
            return@withContext cached
        }

        val semaphore = Semaphore(4)
        val fetched = coroutineScope {
            missing.map { artistName ->
                async {
                    semaphore.withPermit {
                        val genre = iTunesGenreRepository.fetchArtistPrimaryGenre(artistName)
                        if (!genre.isNullOrBlank()) artistName.lowercase() to genre else null
                    }
                }
            }.awaitAll().filterNotNull()
        }

        if (fetched.isEmpty()) return@withContext cached

        val merged = cached.toMutableMap().apply {
            fetched.forEach { (k, v) -> put(k, v) }
        }
        artistGenresMutex.withLock {
            saveArtistGenresToFile(merged)
        }
        merged
    }

    private fun loadArtistGenresFromFile(): Map<String, String> {
        if (!artistGenresFile.exists()) return emptyMap()
        return try {
            val root = JSONObject(artistGenresFile.readText())
            val map = mutableMapOf<String, String>()
            val keys = root.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                val v = ITunesGenreRepository.sanitizeGenreLabel(root.optString(k, ""))
                if (!v.isNullOrBlank()) {
                    map[k.lowercase()] = v
                }
            }
            map
        } catch (_: Exception) {
            emptyMap()
        }
    }

    private fun saveArtistGenresToFile(genres: Map<String, String>) {
        try {
            val root = JSONObject().apply {
                genres.forEach { (k, v) -> put(k, v) }
            }
            artistGenresFile.writeText(root.toString(2))
        } catch (_: Exception) {
        }
    }

    suspend fun getCachedTrackAlbums(): Map<String, String> = withContext(Dispatchers.IO) {
        trackAlbumsMutex.withLock {
            loadTrackAlbumsFromFile()
        }
    }

    suspend fun resolveAndCacheTrackAlbums(
        tracks: List<Triple<String, String, String>>, // (trackId, title, artist)
        fetchMissing: Boolean = true
    ): Map<String, String> = withContext(Dispatchers.IO) {
        val cached = trackAlbumsMutex.withLock { loadTrackAlbumsFromFile() }
        val missing = tracks.filter { (id, _, _) -> cached[id].isNullOrBlank() }.take(10)
        if (!fetchMissing || missing.isEmpty()) {
            return@withContext cached
        }
        val semaphore = Semaphore(4)
        val fetched = coroutineScope {
            missing.map { (id, title, artist) ->
                async {
                    semaphore.withPermit {
                        val album = iTunesGenreRepository.fetchTrackAlbumName(title, artist)
                        if (!album.isNullOrBlank()) id to album else null
                    }
                }
            }.awaitAll().filterNotNull()
        }
        if (fetched.isEmpty()) return@withContext cached
        val merged = cached.toMutableMap().apply {
            fetched.forEach { (k, v) -> put(k, v) }
        }
        trackAlbumsMutex.withLock {
            try {
                val root = JSONObject().apply {
                    merged.forEach { (k, v) -> put(k, v) }
                }
                trackAlbumsFile.writeText(root.toString(2))
            } catch (_: Exception) {
            }
        }
        merged
    }

    private fun loadTrackAlbumsFromFile(): Map<String, String> {
        if (!trackAlbumsFile.exists()) return emptyMap()
        return try {
            val root = JSONObject(trackAlbumsFile.readText())
            val map = mutableMapOf<String, String>()
            val keys = root.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                val v = root.optString(k, "").trim()
                if (v.isNotBlank()) map[k] = v
            }
            map
        } catch (_: Exception) {
            emptyMap()
        }
    }

    private fun loadPlaylistsFromFile(file: File): Triple<List<Playlist>, Long, String> {
        if (!file.exists()) return Triple(emptyList(), 0L, "")
        return try {
            val root = JSONObject(file.readText())
            val lastRefresh = root.optLong("lastRefreshTimestamp", 0L)
            val fingerprint = root.optString("artistsFingerprint", "")
            val array = root.optJSONArray("playlists") ?: JSONArray()
            val list = mutableListOf<Playlist>()
            for (i in 0 until array.length()) {
                val pObj = array.getJSONObject(i)
                val tracksArray = pObj.optJSONArray("tracks") ?: JSONArray()
                val tracks = mutableListOf<Track>()
                for (j in 0 until tracksArray.length()) {
                    val tObj = tracksArray.getJSONObject(j)
                    tracks.add(
                        Track(
                            id = tObj.getString("id"),
                            title = tObj.getString("title"),
                            artist = YouTubeRepository.cleanArtistQueryPart(tObj.getString("artist")).ifBlank { "Unknown Artist" },
                            durationMs = tObj.optLong("durationMs", 0L),
                            thumbnailUrl = tObj.optString("thumbnailUrl").ifEmpty { null },
                            audioFormat = try {
                                AudioFormat.valueOf(tObj.optString("audioFormat", AudioFormat.YOUTUBE.name))
                            } catch (e: Exception) {
                                AudioFormat.YOUTUBE
                            }
                        )
                    )
                }
                list.add(
                    Playlist(
                        id = pObj.getString("id"),
                        title = pObj.getString("title"),
                        imageUri = pObj.optString("imageUri").ifEmpty { null },
                        tracks = tracks,
                        createdAt = pObj.optLong("createdAt", System.currentTimeMillis())
                    )
                )
            }
            Triple(list, lastRefresh, fingerprint)
        } catch (e: Exception) {
            e.printStackTrace()
            Triple(emptyList(), 0L, "")
        }
    }

    private fun savePlaylistsToFile(file: File, playlists: List<Playlist>, timestamp: Long, fingerprint: String) {
        try {
            val root = JSONObject().apply {
                put("lastRefreshTimestamp", timestamp)
                put("artistsFingerprint", fingerprint)
                val array = JSONArray()
                for (p in playlists) {
                    val pObj = JSONObject().apply {
                        put("id", p.id)
                        put("title", p.title)
                        put("imageUri", p.imageUri ?: "")
                        put("createdAt", p.createdAt)
                        val tracksArray = JSONArray()
                        for (t in p.tracks) {
                            tracksArray.put(
                                JSONObject().apply {
                                    put("id", t.id)
                                    put("title", t.title)
                                    put("artist", t.artist)
                                    put("durationMs", t.durationMs)
                                    put("thumbnailUrl", t.thumbnailUrl ?: "")
                                    put("audioFormat", t.audioFormat.name)
                                }
                            )
                        }
                        put("tracks", tracksArray)
                    }
                    array.put(pObj)
                }
                put("playlists", array)
            }
            file.writeText(root.toString(2))
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}

