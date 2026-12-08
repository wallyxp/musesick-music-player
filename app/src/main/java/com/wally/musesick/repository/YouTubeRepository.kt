package com.wally.musesick.repository

import com.wally.musesick.model.Album
import com.wally.musesick.model.Artist
import com.wally.musesick.model.ArtistDetailData
import com.wally.musesick.model.AudioFormat
import com.wally.musesick.model.SearchResult
import com.wally.musesick.model.Track
import com.wally.musesick.model.YouTubePlaylistData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

data class YtAccountInfo(
    val name: String,
    val handle: String = "",
    val avatarUrl: String? = null
)

data class AudioStreamInfo(
    val url: String,
    val itag: Int,
    val mimeType: String,
    val bitrate: Long,
    val durationMs: Long,
    val contentLength: Long
)

class YouTubeRepository {

    @Volatile
    var cookie: String? = null

    @Volatile
    var accessToken: String? = null

    @Volatile
    var profileAccessToken: String? = null

    suspend fun searchAll(query: String): SearchResult = withContext(Dispatchers.IO) {
        try {
            val jsonString = executeInnerTubeRequest(
                "https://music.youtube.com/youtubei/v1/search",
                JSONObject().apply {
                    put("context", createClientContext())
                    put("query", query)
                }
            ) ?: return@withContext SearchResult()

            parseCategorizedSearch(jsonString)
        } catch (e: Exception) {
            e.printStackTrace()
            SearchResult()
        }
    }

    suspend fun searchTracks(query: String): List<Track> = withContext(Dispatchers.IO) {
        searchAll(query).songs
    }

    suspend fun searchArtists(query: String): List<Artist> = withContext(Dispatchers.IO) {
        if (query.isBlank()) return@withContext emptyList()
        val results = mutableListOf<Artist>()
        val seenNames = mutableSetOf<String>()

        // 1. Query YouTube Music direct search
        val directSearch = searchAll(query)
        for (artist in directSearch.artists) {
            val clean = artist.name.trim()
            if (clean.isNotEmpty() && seenNames.add(clean.lowercase())) {
                results.add(artist.copy(thumbnailUrl = upgradeThumbnailUrl(artist.thumbnailUrl)))
            }
        }

        // 2. If fewer than 6, search specifically for "$query artist"
        if (results.size < 6) {
            val targetedSearch = searchAll("$query artist")
            for (artist in targetedSearch.artists) {
                val clean = artist.name.trim()
                if (clean.isNotEmpty() && seenNames.add(clean.lowercase())) {
                    results.add(artist.copy(thumbnailUrl = upgradeThumbnailUrl(artist.thumbnailUrl)))
                }
            }
        }

        // 3. Match from songs/albums if we still need more candidates
        if (results.size < 6) {
            for (song in directSearch.songs) {
                val name = song.artist.trim()
                if (name.isNotEmpty() && name.contains(query, ignoreCase = true) && seenNames.add(name.lowercase())) {
                    results.add(
                        Artist(
                            id = "artist_$name",
                            name = name,
                            thumbnailUrl = upgradeThumbnailUrl(song.thumbnailUrl),
                            subtitle = "Artist",
                            browseId = null
                        )
                    )
                }
            }
        }

        results
    }

    suspend fun getArtistDetails(artist: Artist): ArtistDetailData = withContext(Dispatchers.IO) {
        val albums = mutableListOf<Album>()
        val songs = mutableListOf<Track>()
        var allSongsBrowseId: String? = null
        var allSongsParams: String? = null

        // 1. If browseId is available, attempt browse
        if (!artist.browseId.isNullOrEmpty()) {
            try {
                val browseJson = executeInnerTubeRequest(
                    "https://music.youtube.com/youtubei/v1/browse",
                    JSONObject().apply {
                        put("context", createClientContext())
                        put("browseId", artist.browseId)
                    }
                )
                if (browseJson != null) {
                    val parsed = parseArtistBrowseSections(browseJson, artist.name, albums, songs)
                    allSongsBrowseId = parsed.first
                    allSongsParams = parsed.second
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        // 2. Fallback / supplementary search to ensure we have enough albums (>= 4) and songs (>= 5)
        if (albums.size < 4 || songs.size < 5) {
            try {
                val searchResult = searchAll(artist.name)
                for (a in searchResult.albums) {
                    if (albums.none { it.title.equals(a.title, ignoreCase = true) }) {
                        albums.add(a)
                    }
                }
                for (s in searchResult.songs) {
                    if (!s.isVideo && songs.none { it.id == s.id }) {
                        songs.add(s)
                    }
                }

                // If still need more songs, query specifically for songs
                if (songs.size < 5) {
                    val songSearch = searchAll("${artist.name} songs")
                    for (s in songSearch.songs) {
                        if (!s.isVideo && songs.none { it.id == s.id }) {
                            songs.add(s)
                        }
                    }
                }

                // If still need more albums, query specifically for albums
                if (albums.size < 4) {
                    val albumSearch = searchAll("${artist.name} albums")
                    for (a in albumSearch.albums) {
                        if (albums.none { it.title.equals(a.title, ignoreCase = true) }) {
                            albums.add(a)
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        ArtistDetailData(
            albums = albums,
            songs = songs,
            allSongsBrowseId = allSongsBrowseId,
            allSongsParams = allSongsParams
        )
    }

    suspend fun fetchArtistAllTracks(
        browseId: String?,
        params: String?,
        fallbackQuery: String,
        artistName: String,
        isVideo: Boolean = false
    ): List<Track> = withContext(Dispatchers.IO) {
        val tracks = mutableListOf<Track>()

        if (!browseId.isNullOrEmpty()) {
            try {
                val payload = JSONObject().apply {
                    put("context", createClientContext())
                    put("browseId", browseId)
                    if (!params.isNullOrEmpty()) {
                        put("params", params)
                    }
                }
                val jsonStr = executeInnerTubeRequest("https://music.youtube.com/youtubei/v1/browse", payload)
                if (jsonStr != null) {
                    val root = JSONObject(jsonStr)
                    fun scan(obj: Any?) {
                        when (obj) {
                            is JSONObject -> {
                                if (obj.has("musicResponsiveListItemRenderer")) {
                                    val item = obj.getJSONObject("musicResponsiveListItemRenderer")
                                    val track = parseTrackFromResponsiveItem(item, artistName, isVideo = false)
                                    if (track != null && tracks.none { it.id == track.id }) {
                                        tracks.add(track)
                                    }
                                }
                                val keys = obj.keys()
                                while (keys.hasNext()) {
                                    scan(obj.get(keys.next()))
                                }
                            }
                            is JSONArray -> {
                                for (i in 0 until obj.length()) {
                                    scan(obj.get(i))
                                }
                            }
                        }
                    }
                    scan(root)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        if (tracks.isEmpty()) {
            try {
                val searchRes = searchAll(fallbackQuery)
                for (s in searchRes.songs) {
                    if (!s.isVideo && tracks.none { it.id == s.id }) {
                        tracks.add(s)
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        tracks
    }

    suspend fun fetchTopSongsForArtists(artists: List<Artist>, maxPerArtist: Int = 5): List<Track> = withContext(Dispatchers.IO) {
        val result = mutableListOf<Track>()
        val perArtistSongs = mutableListOf<List<Track>>()
        for (artist in artists) {
            try {
                val details = getArtistDetails(artist)
                val songs = if (details.songs.isNotEmpty()) details.songs.take(maxPerArtist)
                else searchAll("${artist.name} songs").songs.take(maxPerArtist)
                if (songs.isNotEmpty()) {
                    perArtistSongs.add(songs)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        // Interleave songs across artists so the mix alternates
        var maxIndex = 0
        for (list in perArtistSongs) {
            if (list.size > maxIndex) maxIndex = list.size
        }
        for (i in 0 until maxIndex) {
            for (list in perArtistSongs) {
                if (i < list.size) {
                    val track = list[i]
                    if (result.none { it.id == track.id }) {
                        result.add(track)
                    }
                }
            }
        }
        result
    }

    suspend fun fetchRecentReleasesForArtists(artists: List<Artist>, maxTracks: Int = 25): List<Track> = withContext(Dispatchers.IO) {
        val result = mutableListOf<Track>()
        for (artist in artists) {
            if (result.size >= maxTracks) break
            try {
                val search = searchAll("${artist.name} new release")
                for (s in search.songs) {
                    if (result.size < maxTracks && result.none { it.id == s.id }) {
                        result.add(s)
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        result
    }

    suspend fun fetchGenrePopularSongs(artists: List<Artist>, maxTracks: Int = 25): List<Track> = withContext(Dispatchers.IO) {
        val result = mutableListOf<Track>()
        val genres = artists.mapNotNull { it.subtitle?.takeIf { sub -> sub != "Artist" && sub.isNotBlank() } }
            .distinct()
        val queries = if (genres.isNotEmpty()) genres else listOf("Popular Hits", "Rock", "Pop")
        for (genre in queries) {
            if (result.size >= maxTracks) break
            try {
                val search = searchAll("$genre hits")
                for (s in search.songs) {
                    if (result.size < maxTracks && result.none { it.id == s.id }) {
                        result.add(s)
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        result
    }

    suspend fun fetchRelatedArtistsSongs(artists: List<Artist>, maxTracks: Int = 25): List<Track> = withContext(Dispatchers.IO) {
        val result = mutableListOf<Track>()
        for (artist in artists) {
            if (result.size >= maxTracks) break
            try {
                val search = searchAll("${artist.name} radio")
                for (s in search.songs) {
                    if (result.size < maxTracks && result.none { it.id == s.id }) {
                        result.add(s)
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        result
    }

    private fun isAudioOnlyTitle(title: String): Boolean {
        val lower = title.lowercase()
        return !lower.contains("official music video") &&
            !lower.contains("official video") &&
            !lower.contains("lyric video") &&
            !lower.contains("(video)") &&
            !lower.contains("[video]")
    }

    suspend fun searchSongsOnly(query: String): List<Track> = withContext(Dispatchers.IO) {
        try {
            val payload = JSONObject().apply {
                put("context", createClientContext())
                put("query", query)
                put("params", "EgWKAQIIAWoMEAMQBBAJEAoQBRAV")
            }
            val responseText = executeInnerTubeRequest("https://music.youtube.com/youtubei/v1/search", payload)
                ?: return@withContext emptyList()
            val parsed = parseCategorizedSearch(responseText)
            parsed.songs.filter { !it.isVideo && isAudioOnlyTitle(it.title) }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    suspend fun fetchArtistRadioQueue(seedVideoId: String): List<Track> = withContext(Dispatchers.IO) {
        try {
            val payload = JSONObject().apply {
                put("context", createClientContext())
                put("videoId", seedVideoId)
                put("playlistId", "RDAMVM$seedVideoId")
                put("isAudioOnly", true)
                put("enablePersistentPlaylistPanel", true)
            }
            val responseText = executeInnerTubeRequest("https://music.youtube.com/youtubei/v1/next", payload)
                ?: return@withContext emptyList()
            val root = JSONObject(responseText)
            val tracks = mutableListOf<Track>()
            val seenIds = mutableSetOf<String>()

            val tabs = root.optJSONObject("contents")
                ?.optJSONObject("singleColumnMusicWatchNextResultsRenderer")
                ?.optJSONObject("tabbedRenderer")
                ?.optJSONObject("watchNextTabbedResultsRenderer")
                ?.optJSONArray("tabs")
                ?: return@withContext emptyList()

            for (t in 0 until tabs.length()) {
                val panelContents = tabs.optJSONObject(t)
                    ?.optJSONObject("tabRenderer")
                    ?.optJSONObject("content")
                    ?.optJSONObject("musicQueueRenderer")
                    ?.optJSONObject("content")
                    ?.optJSONObject("playlistPanelRenderer")
                    ?.optJSONArray("contents")
                    ?: continue

                for (i in 0 until panelContents.length()) {
                    val renderer = panelContents.optJSONObject(i)
                        ?.optJSONObject("playlistPanelVideoRenderer")
                        ?: continue
                    val videoId = renderer.optString("videoId", "")
                    if (videoId.isBlank() || videoId in seenIds) continue

                    val videoType = renderer.optJSONObject("navigationEndpoint")
                        ?.optJSONObject("watchEndpoint")
                        ?.optJSONObject("watchEndpointMusicSupportedConfigs")
                        ?.optJSONObject("watchEndpointMusicConfig")
                        ?.optString("musicVideoType", "")
                        ?: ""
                    if (videoType == "MUSIC_VIDEO_TYPE_OMV" || videoType == "MUSIC_VIDEO_TYPE_UGC") {
                        continue
                    }

                    val titleRuns = renderer.optJSONObject("title")?.optJSONArray("runs")
                    val title = buildString {
                        if (titleRuns != null) {
                            for (r in 0 until titleRuns.length()) {
                                append(titleRuns.optJSONObject(r)?.optString("text", "") ?: "")
                            }
                        }
                    }.trim()
                    if (title.isBlank() || !isAudioOnlyTitle(title)) continue

                    val bylineRuns = renderer.optJSONObject("longBylineText")?.optJSONArray("runs")
                        ?: renderer.optJSONObject("shortBylineText")?.optJSONArray("runs")
                    val artistNames = mutableListOf<String>()
                    if (bylineRuns != null) {
                        for (r in 0 until bylineRuns.length()) {
                            val runObj = bylineRuns.optJSONObject(r) ?: continue
                            val text = runObj.optString("text", "")
                            val browseId = runObj.optJSONObject("navigationEndpoint")
                                ?.optJSONObject("browseEndpoint")
                                ?.optString("browseId", "")
                                ?: ""
                            if (browseId.startsWith("UC") && text.isNotBlank()) {
                                artistNames.add(text)
                            }
                        }
                        if (artistNames.isEmpty() && bylineRuns.length() > 0) {
                            val firstText = bylineRuns.optJSONObject(0)?.optString("text", "") ?: ""
                            if (firstText.isNotBlank()) artistNames.add(firstText)
                        }
                    }
                    val artistName = artistNames.joinToString(", ").ifBlank { "Unknown Artist" }

                    val lengthText = renderer.optJSONObject("lengthText")
                        ?.optJSONArray("runs")
                        ?.optJSONObject(0)
                        ?.optString("text", "")
                        ?: ""
                    val durationMs = parseDurationTextToMs(lengthText)

                    val thumbs = renderer.optJSONObject("thumbnail")?.optJSONArray("thumbnails")
                    val rawThumb = if (thumbs != null && thumbs.length() > 0) {
                        thumbs.optJSONObject(thumbs.length() - 1)?.optString("url")
                    } else null

                    seenIds.add(videoId)
                    tracks.add(
                        Track(
                            id = videoId,
                            title = title,
                            artist = artistName,
                            thumbnailUrl = toLowResThumbnailUrl(rawThumb),
                            durationMs = durationMs,
                            isVideo = false
                        )
                    )
                }
            }
            tracks
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    private fun parseDurationTextToMs(text: String): Long {
        if (text.isBlank()) return 0L
        val parts = text.split(":").mapNotNull { it.trim().toLongOrNull() }
        return when (parts.size) {
            2 -> (parts[0] * 60L + parts[1]) * 1000L
            3 -> (parts[0] * 3600L + parts[1] * 60L + parts[2]) * 1000L
            else -> 0L
        }
    }

    suspend fun fetchArtistRadioMusicOnly(artist: Artist, maxTracks: Int = 35): List<Track> = withContext(Dispatchers.IO) {
        val collected = mutableListOf<Track>()
        val seenIds = mutableSetOf<String>()

        fun addAudioTracks(items: List<Track>) {
            for (t in items) {
                if (!t.isVideo && t.id.isNotBlank() && t.id !in seenIds && isAudioOnlyTitle(t.title)) {
                    seenIds.add(t.id)
                    collected.add(t)
                }
            }
        }

        try {
            val details = getArtistDetails(artist)
            addAudioTracks(details.songs)

            if (details.allSongsBrowseId != null && collected.size < maxTracks) {
                val allTracks = fetchArtistAllTracks(
                    browseId = details.allSongsBrowseId,
                    params = details.allSongsParams,
                    fallbackQuery = artist.name,
                    artistName = artist.name,
                    isVideo = false
                )
                addAudioTracks(allTracks)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        if (collected.size < 10) {
            addAudioTracks(searchSongsOnly("${artist.name} songs"))
        }

        val seedId = collected.randomOrNull()?.id
        if (seedId != null) {
            val radioTracks = fetchArtistRadioQueue(seedId)
            addAudioTracks(radioTracks)
        }

        if (collected.size < 10) {
            addAudioTracks(searchSongsOnly("${artist.name} radio"))
        }

        collected.take(maxTracks).shuffled()
    }

    suspend fun getAlbumTracks(album: Album): List<Track> = withContext(Dispatchers.IO) {
        val tracks = mutableListOf<Track>()

        if (!album.browseId.isNullOrEmpty()) {
            try {
                val browseJson = executeInnerTubeRequest(
                    "https://music.youtube.com/youtubei/v1/browse",
                    JSONObject().apply {
                        put("context", createClientContext())
                        put("browseId", album.browseId)
                    }
                )
                if (browseJson != null) {
                    parseAlbumTracks(browseJson, album, tracks)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        if (tracks.isEmpty()) {
            val searchRes = searchAll("${album.title} ${album.artist} album")
            tracks.addAll(searchRes.songs)
        }

        tracks
    }

    data class DiscoveredYtPlaylist(
        val browseId: String,
        val title: String,
        val thumbnailUrl: String?
    )

    suspend fun searchGenrePlaylists(query: String, maxResults: Int = 5): List<DiscoveredYtPlaylist> = withContext(Dispatchers.IO) {
        val found = mutableListOf<DiscoveredYtPlaylist>()
        val seenIds = mutableSetOf<String>()
        try {
            val payload = JSONObject().apply {
                put("context", createClientContext())
                put("query", query)
                put("params", "EgWKAQIoAWoMEAMQBBAJEAoQBRAV")
            }
            val responseText = executeInnerTubeRequest("https://music.youtube.com/youtubei/v1/search", payload)
                ?: return@withContext emptyList()
            val root = JSONObject(responseText)
            val tabs = root.optJSONObject("contents")
                ?.optJSONObject("tabbedSearchResultsRenderer")
                ?.optJSONArray("tabs")
                ?: return@withContext emptyList()

            for (t in 0 until tabs.length()) {
                val sections = tabs.optJSONObject(t)
                    ?.optJSONObject("tabRenderer")
                    ?.optJSONObject("content")
                    ?.optJSONObject("sectionListRenderer")
                    ?.optJSONArray("contents")
                    ?: continue

                for (s in 0 until sections.length()) {
                    val items = sections.optJSONObject(s)
                        ?.optJSONObject("musicShelfRenderer")
                        ?.optJSONArray("contents")
                        ?: continue

                    for (i in 0 until items.length()) {
                        if (found.size >= maxResults) break
                        val item = items.optJSONObject(i)
                            ?.optJSONObject("musicResponsiveListItemRenderer")
                            ?: continue

                        val browseId = item.optJSONObject("navigationEndpoint")
                            ?.optJSONObject("browseEndpoint")
                            ?.optString("browseId", "")
                            ?: ""
                        if (!browseId.startsWith("VL") || browseId in seenIds) continue

                        val title = item.optJSONArray("flexColumns")
                            ?.optJSONObject(0)
                            ?.optJSONObject("musicResponsiveListItemFlexColumnRenderer")
                            ?.optJSONObject("text")
                            ?.optJSONArray("runs")
                            ?.optJSONObject(0)
                            ?.optString("text", "")
                            ?.trim()
                            ?: ""
                        if (title.isBlank()) continue

                        val thumbs = item.optJSONObject("thumbnail")
                            ?.optJSONObject("musicThumbnailRenderer")
                            ?.optJSONObject("thumbnail")
                            ?.optJSONArray("thumbnails")
                        val rawThumb = if (thumbs != null && thumbs.length() > 0) {
                            thumbs.optJSONObject(thumbs.length() - 1)?.optString("url")
                        } else null

                        seenIds.add(browseId)
                        found.add(
                            DiscoveredYtPlaylist(
                                browseId = browseId,
                                title = title,
                                thumbnailUrl = toHighResThumbnailUrl(rawThumb)
                            )
                        )
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        found
    }

    suspend fun fetchPlaylistFromYouTube(playlistInput: String): YouTubePlaylistData? = withContext(Dispatchers.IO) {
        val playlistId = extractPlaylistId(playlistInput) ?: playlistInput.trim()
        if (playlistId.isEmpty()) return@withContext null

        val browseId = if (playlistId.startsWith("VL")) playlistId else "VL$playlistId"
        val hasOAuth = !accessToken.isNullOrBlank()
        var parsed: YouTubePlaylistData? = null

        // 1. If authenticated with OAuth2 Bearer token (microG), try ANDROID_MUSIC & ANDROID first
        if (hasOAuth) {
            val androidMusicJson = executeInnerTubeRequest(
                "https://music.youtube.com/youtubei/v1/browse",
                JSONObject().apply {
                    put("context", createAndroidMusicContext())
                    put("browseId", browseId)
                }
            )
            if (androidMusicJson != null) {
                val candidate = parseYouTubePlaylistJson(playlistId, androidMusicJson)
                if (candidate.tracks.isNotEmpty() || candidate.title != "YouTube Playlist") {
                    parsed = candidate
                }
            }

            if (parsed == null || parsed.tracks.isEmpty()) {
                val androidYtJson = executeInnerTubeRequest(
                    "https://www.youtube.com/youtubei/v1/browse",
                    JSONObject().apply {
                        put("context", createAndroidContext())
                        put("browseId", browseId)
                    }
                )
                if (androidYtJson != null) {
                    val candidate = parseYouTubePlaylistJson(playlistId, androidYtJson)
                    if (candidate.tracks.isNotEmpty() || parsed == null) {
                        parsed = candidate
                    }
                }
            }
        }

        // 2. Also try WEB_REMIX if tracks not yet populated
        if (parsed == null || parsed.tracks.isEmpty()) {
            var jsonString = executeInnerTubeRequest(
                "https://music.youtube.com/youtubei/v1/browse",
                JSONObject().apply {
                    put("context", createClientContext())
                    put("browseId", browseId)
                }
            )

            // Fallback without "VL" prefix if initial browse returned null
            if (jsonString == null && !playlistId.startsWith("VL")) {
                jsonString = executeInnerTubeRequest(
                    "https://music.youtube.com/youtubei/v1/browse",
                    JSONObject().apply {
                        put("context", createClientContext())
                        put("browseId", playlistId)
                    }
                )
            }

            if (jsonString != null) {
                val webCandidate = parseYouTubePlaylistJson(playlistId, jsonString)
                if (webCandidate.tracks.isNotEmpty() || parsed == null) {
                    parsed = webCandidate
                }
            }
        }

        parsed
    }

    private fun parseYouTubePlaylistJson(playlistId: String, jsonString: String): YouTubePlaylistData {
        var title = "YouTube Playlist"
        var author: String? = null
        var thumbnailUrl: String? = null
        val tracks = mutableListOf<Track>()
        val seenTrackIds = mutableSetOf<String>()
        var nextContinuation: String? = null

        try {
            val root = JSONObject(jsonString)

            fun scanHeader(obj: JSONObject) {
                val headerObj = when {
                    obj.has("musicResponsiveHeaderRenderer") -> obj.getJSONObject("musicResponsiveHeaderRenderer")
                    obj.has("musicDetailHeaderRenderer") -> obj.getJSONObject("musicDetailHeaderRenderer")
                    obj.has("playlistHeaderRenderer") -> obj.getJSONObject("playlistHeaderRenderer")
                    obj.has("musicEditablePlaylistDetailHeaderRenderer") -> {
                        val editHeader = obj.getJSONObject("musicEditablePlaylistDetailHeaderRenderer")
                        editHeader.optJSONObject("header")?.optJSONObject("musicResponsiveHeaderRenderer") ?: editHeader
                        editHeader.optJSONObject("header")?.optJSONObject("musicResponsiveHeaderRenderer")
                            ?: editHeader.optJSONObject("header")?.optJSONObject("musicDetailHeaderRenderer")
                            ?: editHeader
                    }
                    else -> null
                }

                if (headerObj != null) {
                    val titleRuns = headerObj.optJSONObject("title")?.optJSONArray("runs")
                    if (titleRuns != null && titleRuns.length() > 0) {
                        val t = titleRuns.getJSONObject(0).optString("text", "").trim()
                        if (t.isNotEmpty()) title = t
                    }
                    val titleObj = headerObj.optJSONObject("title")
                    val t = titleObj?.optString("simpleText", "")?.trim()?.ifEmpty { null }
                        ?: titleObj?.optJSONArray("runs")?.optJSONObject(0)?.optString("text", "")?.trim()
                    if (!t.isNullOrEmpty()) title = t

                    val straplineRuns = headerObj.optJSONObject("straplineTextOne")?.optJSONArray("runs")
                        ?: headerObj.optJSONObject("subtitle")?.optJSONArray("runs")
                        ?: headerObj.optJSONObject("ownerText")?.optJSONArray("runs")
                    if (straplineRuns != null && straplineRuns.length() > 0) {
                        val a = straplineRuns.getJSONObject(0).optString("text", "").trim()
                        if (a.isNotEmpty() && !a.startsWith("Playlist") && !a.startsWith("Album")) {
                            author = a
                        }
                    }

                    val thumbs = headerObj.optJSONObject("thumbnail")
                        ?.optJSONObject("musicThumbnailRenderer")
                        ?.optJSONObject("thumbnail")
                        ?.optJSONArray("thumbnails")
                        ?: headerObj.optJSONObject("playlistHeaderBanner")
                            ?.optJSONObject("heroPlaylistThumbnailRenderer")
                            ?.optJSONObject("thumbnail")
                            ?.optJSONArray("thumbnails")
                    if (thumbs != null && thumbs.length() > 0) {
                        val rawUrl = thumbs.getJSONObject(thumbs.length() - 1).optString("url")
                        if (rawUrl.isNotEmpty()) {
                            thumbnailUrl = upgradeThumbnailUrl(rawUrl)
                        }
                    }
                }
            }

            fun parsePlaylistVideoRenderer(item: JSONObject): Track? {
                val vId = item.optString("videoId", "").trim()
                if (vId.isEmpty()) return null
                val titleObj = item.optJSONObject("title")
                val trackTitle = titleObj?.optString("simpleText", "")?.trim()?.ifEmpty { null }
                    ?: titleObj?.optJSONArray("runs")?.optJSONObject(0)?.optString("text", "")?.trim()
                    ?: return null
                if (trackTitle.isEmpty() || trackTitle == "[Deleted video]" || trackTitle == "[Private video]") return null
                val artistName = item.optJSONObject("shortBylineText")
                    ?.optJSONArray("runs")
                    ?.optJSONObject(0)
                    ?.optString("text", "")
                    ?.removeSuffix(" - Topic")
                    ?.trim()
                    ?.ifEmpty { author ?: "YouTube Music" }
                    ?: (author ?: "YouTube Music")
                val lengthSec = item.optString("lengthSeconds", "0").toLongOrNull() ?: 0L
                val thumbs = item.optJSONObject("thumbnail")?.optJSONArray("thumbnails")
                val thumbUrl = if (thumbs != null && thumbs.length() > 0) {
                    thumbs.getJSONObject(thumbs.length() - 1).optString("url")
                } else null
                return Track(
                    id = vId,
                    title = trackTitle,
                    artist = artistName,
                    durationMs = lengthSec * 1000L,
                    thumbnailUrl = toLowResThumbnailUrl(thumbUrl),
                    isLocal = false,
                    audioFormat = AudioFormat.YOUTUBE,
                    isVideo = false
                )
            }

            fun walk(obj: Any?) {
                when (obj) {
                    is JSONObject -> {
                        scanHeader(obj)

                        if (obj.has("musicResponsiveListItemRenderer")) {
                            val item = obj.getJSONObject("musicResponsiveListItemRenderer")
                            val track = parseTrackFromResponsiveItem(item, author ?: "YouTube", isVideo = false)
                            if (track != null && seenTrackIds.add(track.id)) {
                                tracks.add(track)
                            }
                        } else if (obj.has("playlistVideoRenderer")) {
                            val item = obj.getJSONObject("playlistVideoRenderer")
                            val track = parsePlaylistVideoRenderer(item)
                            if (track != null && seenTrackIds.add(track.id)) {
                                tracks.add(track)
                            }
                        }

                        if (obj.has("nextContinuationData")) {
                            val cont = obj.getJSONObject("nextContinuationData").optString("continuation", "")
                            if (cont.isNotEmpty()) {
                                nextContinuation = cont
                            }
                        } else if (obj.has("continuationCommand")) {
                            val cont = obj.getJSONObject("continuationCommand").optString("token", "")
                            if (cont.isNotEmpty()) {
                                nextContinuation = cont
                            }
                        }

                        val keys = obj.keys()
                        while (keys.hasNext()) {
                            walk(obj.get(keys.next()))
                        }
                    }
                    is JSONArray -> {
                        for (i in 0 until obj.length()) {
                            walk(obj.get(i))
                        }
                    }
                }
            }

            walk(root)

            // Handle continuations (up to 300 tracks max)
            var iterations = 0
            while (!nextContinuation.isNullOrEmpty() && tracks.size < 300 && iterations < 5) {
                iterations++
                val cToken = nextContinuation!!
                nextContinuation = null
                val contJson = executeInnerTubeRequest(
                    "https://music.youtube.com/youtubei/v1/browse?continuation=$cToken&ctoken=$cToken",
                    JSONObject().apply {
                        put("context", if (!accessToken.isNullOrBlank()) createAndroidMusicContext() else createClientContext())
                        put("continuation", cToken)
                    }
                ) ?: break

                try {
                    val contRoot = JSONObject(contJson)
                    walk(contRoot)
                } catch (e: Exception) {
                    break
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        if (thumbnailUrl.isNullOrEmpty() && tracks.isNotEmpty()) {
            thumbnailUrl = tracks.firstOrNull()?.thumbnailUrl
        }

        return YouTubePlaylistData(
            id = playlistId,
            title = title,
            author = author,
            thumbnailUrl = thumbnailUrl,
            tracks = tracks
        )
    }

    private fun parseCategorizedSearch(jsonString: String): SearchResult {
        val songs = mutableListOf<Track>()
        val artists = mutableListOf<Artist>()
        val albums = mutableListOf<Album>()

        val seenSongIds = mutableSetOf<String>()
        val seenArtistNames = mutableSetOf<String>()
        val seenAlbumTitles = mutableSetOf<String>()

        try {
            val root = JSONObject(jsonString)

            fun walk(obj: Any?) {
                when (obj) {
                    is JSONObject -> {
                        if (obj.has("musicResponsiveListItemRenderer")) {
                            val item = obj.getJSONObject("musicResponsiveListItemRenderer")
                            parseListItem(item, songs, artists, albums, seenSongIds, seenArtistNames, seenAlbumTitles)
                        } else if (obj.has("musicCardShelfRenderer")) {
                            val card = obj.getJSONObject("musicCardShelfRenderer")
                            parseCardShelf(card, artists, albums, seenArtistNames, seenAlbumTitles)
                        } else if (obj.has("musicTwoRowItemRenderer")) {
                            val item = obj.getJSONObject("musicTwoRowItemRenderer")
                            parseTwoRowItem(item, artists, albums, seenArtistNames, seenAlbumTitles)
                        }
                        val keys = obj.keys()
                        while (keys.hasNext()) {
                            walk(obj.get(keys.next()))
                        }
                    }
                    is JSONArray -> {
                        for (i in 0 until obj.length()) {
                            walk(obj.get(i))
                        }
                    }
                }
            }

            walk(root)
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return SearchResult(songs = songs, artists = artists, albums = albums)
    }

    private fun parseListItem(
        item: JSONObject,
        songs: MutableList<Track>,
        artists: MutableList<Artist>,
        albums: MutableList<Album>,
        seenSongIds: MutableSet<String>,
        seenArtistNames: MutableSet<String>,
        seenAlbumTitles: MutableSet<String>
    ) {
        try {
            val flexCols = item.optJSONArray("flexColumns") ?: return
            if (flexCols.length() == 0) return

            var title = ""
            var subtitle = ""
            var videoId = ""
            var browseId: String? = null
            var pageType: String? = null

            // Column 0: Title and Navigation
            val col0 = flexCols.getJSONObject(0).optJSONObject("musicResponsiveListItemFlexColumnRenderer")
            val runs0 = col0?.optJSONObject("text")?.optJSONArray("runs")
            if (runs0 != null && runs0.length() > 0) {
                val firstRun = runs0.getJSONObject(0)
                title = firstRun.optString("text", "")
                val nav = firstRun.optJSONObject("navigationEndpoint")
                if (nav != null) {
                    val browseEp = nav.optJSONObject("browseEndpoint")
                    if (browseEp != null) {
                        browseId = browseEp.optString("browseId", "").ifEmpty { null }
                        pageType = browseEp.optJSONObject("browseEndpointContextSupportedConfigs")
                            ?.optJSONObject("browseEndpointContextMusicConfig")
                            ?.optString("pageType", "")?.ifEmpty { null }
                    }
                    val watchEp = nav.optJSONObject("watchEndpoint")
                    if (watchEp != null) {
                        videoId = watchEp.optString("videoId", "")
                    }
                }
            }

            // Column 1: Subtitle (Artist / Album / Type info)
            if (flexCols.length() > 1) {
                val col1 = flexCols.getJSONObject(1).optJSONObject("musicResponsiveListItemFlexColumnRenderer")
                val runs1 = col1?.optJSONObject("text")?.optJSONArray("runs")
                if (runs1 != null) {
                    val sb = StringBuilder()
                    for (i in 0 until runs1.length()) {
                        sb.append(runs1.getJSONObject(i).optString("text", ""))
                    }
                    subtitle = sb.toString().trim()
                }
            }

            // Item-level videoId
            if (videoId.isEmpty() && item.has("playlistItemData")) {
                videoId = item.getJSONObject("playlistItemData").optString("videoId", "")
            }

            // Item-level navigation
            if (item.has("navigationEndpoint")) {
                val nav = item.getJSONObject("navigationEndpoint")
                val browseEp = nav.optJSONObject("browseEndpoint")
                if (browseEp != null) {
                    if (browseId == null) browseId = browseEp.optString("browseId", "").ifEmpty { null }
                    if (pageType == null) {
                        pageType = browseEp.optJSONObject("browseEndpointContextSupportedConfigs")
                            ?.optJSONObject("browseEndpointContextMusicConfig")
                            ?.optString("pageType", "")?.ifEmpty { null }
                    }
                }
            }

            // Extract thumbnail
            var thumbUrl: String? = null
            val thumbs = item.optJSONObject("thumbnail")
                ?.optJSONObject("musicThumbnailRenderer")
                ?.optJSONObject("thumbnail")
                ?.optJSONArray("thumbnails")
            if (thumbs != null && thumbs.length() > 0) {
                thumbUrl = upgradeThumbnailUrl(thumbs.getJSONObject(thumbs.length() - 1).optString("url"))
            }

            if (title.isEmpty()) return

            val subLower = subtitle.lowercase()

            val isVidOrEpisode = subLower.startsWith("video") || subLower.contains("video •") ||
                    subLower.contains("• video") || subLower.contains("episode") ||
                    subLower.contains("podcast") || pageType == "MUSIC_PAGE_TYPE_MUSIC_VIDEO" ||
                    pageType == "MUSIC_PAGE_TYPE_EPISODE" || pageType == "MUSIC_PAGE_TYPE_PODCAST_EPISODE" ||
                    pageType == "MUSIC_PAGE_TYPE_PODCAST_SHOW"
            if (isVidOrEpisode) return

            // Classify into Artist, Album, or Song
            if (pageType == "MUSIC_PAGE_TYPE_ARTIST" || subLower.startsWith("artist") || subLower.contains("• artist")) {
                val cleanName = title.trim()
                if (!seenArtistNames.contains(cleanName)) {
                    seenArtistNames.add(cleanName)
                    artists.add(
                        Artist(
                            id = browseId ?: "artist_$cleanName",
                            name = cleanName,
                            thumbnailUrl = thumbUrl,
                            subtitle = subtitle.ifEmpty { "Artist" },
                            browseId = browseId
                        )
                    )
                }
            } else if (pageType == "MUSIC_PAGE_TYPE_ALBUM" || subLower.startsWith("album") || subLower.contains("album •") || subLower.contains("ep •")) {
                val cleanTitle = title.trim()
                if (!seenAlbumTitles.contains(cleanTitle)) {
                    seenAlbumTitles.add(cleanTitle)
                    albums.add(
                        Album(
                            id = browseId ?: "album_$cleanTitle",
                            title = cleanTitle,
                            artist = extractArtistFromSubtitle(subtitle),
                            thumbnailUrl = thumbUrl,
                            year = extractYearFromSubtitle(subtitle),
                            browseId = browseId
                        )
                    )
                }
            } else if (videoId.isNotEmpty()) {
                if (!seenSongIds.contains(videoId)) {
                    seenSongIds.add(videoId)
                    songs.add(
                        Track(
                            id = videoId,
                            title = title,
                            artist = subtitle.ifEmpty { "YouTube Music" },
                            durationMs = 0L,
                            thumbnailUrl = toLowResThumbnailUrl(thumbUrl),
                            isLocal = false,
                            audioFormat = AudioFormat.YOUTUBE,
                            isVideo = false
                        )
                    )
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun parseArtistBrowseSections(
        jsonString: String,
        artistName: String,
        albums: MutableList<Album>,
        songs: MutableList<Track>
    ): Pair<String?, String?> {
        var songsBrowseId: String? = null
        var songsParams: String? = null

        try {
            val root = JSONObject(jsonString)

            fun scan(obj: Any?) {
                when (obj) {
                    is JSONObject -> {
                        if (obj.has("musicShelfRenderer")) {
                            val shelf = obj.getJSONObject("musicShelfRenderer")
                            val title = shelf.optJSONObject("title")?.optJSONArray("runs")?.optJSONObject(0)?.optString("text", "")?.lowercase() ?: ""
                            val btn = shelf.optJSONObject("bottomEndpoint")?.optJSONObject("browseEndpoint")
                                ?: shelf.optJSONObject("title")?.optJSONArray("runs")?.optJSONObject(0)?.optJSONObject("navigationEndpoint")?.optJSONObject("browseEndpoint")

                            if (title.contains("song")) {
                                if (btn != null) {
                                    songsBrowseId = btn.optString("browseId", "").ifEmpty { null }
                                    songsParams = btn.optString("params", "").ifEmpty { null }
                                }
                                val contents = shelf.optJSONArray("contents") ?: JSONArray()
                                for (i in 0 until contents.length()) {
                                    val item = contents.getJSONObject(i).optJSONObject("musicResponsiveListItemRenderer") ?: continue
                                    val track = parseTrackFromResponsiveItem(item, artistName, isVideo = false)
                                    if (track != null && songs.none { it.id == track.id }) {
                                        songs.add(track)
                                    }
                                }
                            }
                        }

                        if (obj.has("musicCarouselShelfRenderer")) {
                            val c = obj.getJSONObject("musicCarouselShelfRenderer")
                            val header = c.optJSONObject("header")?.optJSONObject("musicCarouselShelfBasicHeaderRenderer")
                            val title = header?.optJSONObject("title")?.optJSONArray("runs")?.optJSONObject(0)?.optString("text", "")?.lowercase() ?: ""

                            if (title.contains("album") || title.contains("single") || title.contains("ep")) {
                                val contents = c.optJSONArray("contents") ?: JSONArray()
                                for (i in 0 until contents.length()) {
                                    val itemObj = contents.getJSONObject(i)
                                    val twoRow = itemObj.optJSONObject("musicTwoRowItemRenderer") ?: continue
                                    val albumTitle = twoRow.optJSONObject("title")?.optJSONArray("runs")?.optJSONObject(0)?.optString("text", "") ?: ""
                                    val sub = twoRow.optJSONObject("subtitle")?.optJSONArray("runs")?.optJSONObject(0)?.optString("text", "") ?: ""
                                    val nav = twoRow.optJSONObject("navigationEndpoint")?.optJSONObject("browseEndpoint")
                                    val bId = nav?.optString("browseId")
                                    val thumbs = twoRow.optJSONObject("thumbnailRenderer")?.optJSONObject("musicThumbnailRenderer")
                                        ?.optJSONObject("thumbnail")?.optJSONArray("thumbnails")
                                    val thumb = thumbs?.optJSONObject(thumbs.length() - 1)?.optString("url")

                                    if (albumTitle.isNotEmpty() && albums.none { it.title.equals(albumTitle, ignoreCase = true) }) {
                                        albums.add(
                                            Album(
                                                id = bId ?: "album_$albumTitle",
                                                title = albumTitle,
                                                artist = artistName,
                                                thumbnailUrl = upgradeThumbnailUrl(thumb),
                                                year = sub,
                                                browseId = bId
                                            )
                                        )
                                    }
                                }
                            }
                        }

                        val keys = obj.keys()
                        while (keys.hasNext()) {
                            scan(obj.get(keys.next()))
                        }
                    }
                    is JSONArray -> {
                        for (i in 0 until obj.length()) {
                            scan(obj.get(i))
                        }
                    }
                }
            }

            scan(root)
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return Pair(songsBrowseId, songsParams)
    }

    private fun parseTrackFromResponsiveItem(
        item: JSONObject,
        defaultArtist: String,
        isVideo: Boolean = false
    ): Track? {
        try {
            val flexCols = item.optJSONArray("flexColumns") ?: return null
            if (flexCols.length() == 0) return null

            val col0 = flexCols.getJSONObject(0).optJSONObject("musicResponsiveListItemFlexColumnRenderer")
            val run0 = col0?.optJSONObject("text")?.optJSONArray("runs")?.optJSONObject(0)
            val title = run0?.optString("text", "") ?: return null
            var vId = run0.optJSONObject("navigationEndpoint")?.optJSONObject("watchEndpoint")?.optString("videoId", "") ?: ""
            if (vId.isEmpty() && item.has("playlistItemData")) {
                vId = item.getJSONObject("playlistItemData").optString("videoId", "")
            }
            if (title.isEmpty() || vId.isEmpty()) return null

            var artist = defaultArtist
            var durationMs = 0L

            if (flexCols.length() > 1) {
                val col1 = flexCols.getJSONObject(1).optJSONObject("musicResponsiveListItemFlexColumnRenderer")
                val runs1 = col1?.optJSONObject("text")?.optJSONArray("runs")
                if (runs1 != null && runs1.length() > 0) {
                    val sb = StringBuilder()
                    for (i in 0 until runs1.length()) {
                        val text = runs1.getJSONObject(i).optString("text", "")
                        sb.append(text)
                        if (text.contains(":") && durationMs == 0L) {
                            durationMs = parseDurationMs(text)
                        }
                    }
                    val sText = sb.toString().trim()
                    val sLower = sText.lowercase()
                    // Filter out videos and episodes completely
                    if (sLower.contains("video") || sLower.contains("episode") || sLower.contains("podcast")) {
                        return null
                    }
                    if (sText.isNotEmpty() && !sText.startsWith("Song") && !sText.startsWith("Video")) {
                        artist = sText
                    }
                }
            }

            val thumbs = item.optJSONObject("thumbnail")?.optJSONObject("musicThumbnailRenderer")
                ?.optJSONObject("thumbnail")?.optJSONArray("thumbnails")
            val thumb = thumbs?.optJSONObject(thumbs.length() - 1)?.optString("url")

            return Track(
                id = vId,
                title = title,
                artist = artist,
                durationMs = durationMs,
                thumbnailUrl = toLowResThumbnailUrl(thumb),
                isLocal = false,
                audioFormat = AudioFormat.YOUTUBE,
                isVideo = false
            )
        } catch (e: Exception) {
            return null
        }
    }

    private fun parseTrackFromTwoRowItem(
        item: JSONObject,
        defaultArtist: String,
        isVideo: Boolean
    ): Track? {
        try {
            val title = item.optJSONObject("title")?.optJSONArray("runs")?.optJSONObject(0)?.optString("text", "") ?: return null
            val subRuns = item.optJSONObject("subtitle")?.optJSONArray("runs")
            var subtitle = ""
            if (subRuns != null) {
                val sb = StringBuilder()
                for (i in 0 until subRuns.length()) {
                    sb.append(subRuns.getJSONObject(i).optString("text", ""))
                }
                subtitle = sb.toString().trim()
            }
            val nav = item.optJSONObject("navigationEndpoint")
            val vId = nav?.optJSONObject("watchEndpoint")?.optString("videoId", "") ?: ""
            if (title.isEmpty() || vId.isEmpty()) return null

            val thumbs = item.optJSONObject("thumbnailRenderer")?.optJSONObject("musicThumbnailRenderer")
                ?.optJSONObject("thumbnail")?.optJSONArray("thumbnails")
            val thumb = thumbs?.optJSONObject(thumbs.length() - 1)?.optString("url")

            return Track(
                id = vId,
                title = title,
                artist = if (subtitle.isNotEmpty()) subtitle else defaultArtist,
                durationMs = 0L,
                thumbnailUrl = upgradeThumbnailUrl(thumb),
                isLocal = false,
                audioFormat = AudioFormat.YOUTUBE,
                isVideo = isVideo
            )
        } catch (e: Exception) {
            return null
        }
    }

    private fun parseDurationMs(text: String): Long {
        val clean = text.trim()
        val parts = clean.split(":")
        return when (parts.size) {
            2 -> {
                val m = parts[0].toLongOrNull() ?: return 0L
                val s = parts[1].toLongOrNull() ?: return 0L
                (m * 60 + s) * 1000L
            }
            3 -> {
                val h = parts[0].toLongOrNull() ?: return 0L
                val m = parts[1].toLongOrNull() ?: return 0L
                val s = parts[2].toLongOrNull() ?: return 0L
                (h * 3600 + m * 60 + s) * 1000L
            }
            else -> 0L
        }
    }

    private fun parseAlbumTracks(jsonString: String, album: Album, tracks: MutableList<Track>) {
        try {
            val root = JSONObject(jsonString)

            fun walk(obj: Any?) {
                when (obj) {
                    is JSONObject -> {
                        if (obj.has("musicResponsiveListItemRenderer")) {
                            val item = obj.getJSONObject("musicResponsiveListItemRenderer")
                            val flexCols = item.optJSONArray("flexColumns")
                            if (flexCols != null && flexCols.length() > 0) {
                                val col0 = flexCols.getJSONObject(0).optJSONObject("musicResponsiveListItemFlexColumnRenderer")
                                val run0 = col0?.optJSONObject("text")?.optJSONArray("runs")?.optJSONObject(0)
                                val title = run0?.optString("text", "") ?: ""
                                var vId = run0?.optJSONObject("navigationEndpoint")?.optJSONObject("watchEndpoint")?.optString("videoId", "") ?: ""
                                if (vId.isEmpty() && item.has("playlistItemData")) {
                                    vId = item.getJSONObject("playlistItemData").optString("videoId", "")
                                }
                                if (title.isNotEmpty() && vId.isNotEmpty()) {
                                    tracks.add(
                                        Track(
                                            id = vId,
                                            title = title,
                                            artist = album.artist,
                                            durationMs = 0L,
                                            thumbnailUrl = album.thumbnailUrl,
                                            isLocal = false,
                                            audioFormat = AudioFormat.YOUTUBE
                                        )
                                    )
                                }
                            }
                        }
                        val keys = obj.keys()
                        while (keys.hasNext()) {
                            walk(obj.get(keys.next()))
                        }
                    }
                    is JSONArray -> {
                        for (i in 0 until obj.length()) {
                            walk(obj.get(i))
                        }
                    }
                }
            }

            walk(root)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun extractCookieValue(rawCookies: String, key: String): String? {
        val pattern = Regex("""(?:^|;\s*)${Regex.escape(key)}=([^;]*)""")
        return pattern.find(rawCookies)?.groupValues?.getOrNull(1)?.trim()?.takeIf { it.isNotEmpty() }
    }

    private fun buildAuthorizationHeader(cookieStr: String, origin: String = "https://music.youtube.com"): String? {
        val timestamp = System.currentTimeMillis() / 1000
        val schemes = mutableListOf<String>()

        fun computeHash(cookieValue: String): String {
            val input = "$timestamp $cookieValue $origin"
            val digest = MessageDigest.getInstance("SHA-1").digest(input.toByteArray(Charsets.UTF_8))
            return digest.joinToString("") { "%02x".format(it) }
        }

        val sapisid = extractCookieValue(cookieStr, "SAPISID")
        if (!sapisid.isNullOrBlank()) {
            schemes.add("SAPISIDHASH ${timestamp}_${computeHash(sapisid)}")
        }

        val sapisid1p = extractCookieValue(cookieStr, "__Secure-1PAPISID")
        if (!sapisid1p.isNullOrBlank()) {
            schemes.add("SAPISID1PHASH ${timestamp}_${computeHash(sapisid1p)}")
        }

        val sapisid3p = extractCookieValue(cookieStr, "__Secure-3PAPISID")
        if (!sapisid3p.isNullOrBlank()) {
            schemes.add("SAPISID3PHASH ${timestamp}_${computeHash(sapisid3p)}")
        }

        return schemes.takeIf { it.isNotEmpty() }?.joinToString(" ")
    }

    private fun buildSapisidAuthorization(sapisid: String, origin: String = "https://music.youtube.com"): String {
        val timestamp = System.currentTimeMillis() / 1000
        val input = "$timestamp $sapisid $origin"
        val digest = MessageDigest.getInstance("SHA-1").digest(input.toByteArray(Charsets.UTF_8))
        val hash = digest.joinToString("") { "%02x".format(it) }
        return "SAPISIDHASH ${timestamp}_${hash}"
    }

    private fun executeGetWithBearer(urlStr: String, token: String): String? {
        return try {
            val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 8000
                readTimeout = 8000
                setRequestProperty("Authorization", "Bearer $token")
                setRequestProperty("Accept", "application/json")
            }
            if (conn.responseCode == 200) {
                BufferedReader(InputStreamReader(conn.inputStream)).use { it.readText() }
            } else {
                null
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun fetchAccountInfo(fallbackAccountName: String? = null): YtAccountInfo? = withContext(Dispatchers.IO) {
        val tokens = listOfNotNull(
            profileAccessToken?.takeIf { it.isNotBlank() },
            accessToken?.takeIf { it.isNotBlank() }
        ).distinct()
        val activeCookie = cookie?.takeIf { it.isNotBlank() }
        if (tokens.isEmpty() && activeCookie == null && fallbackAccountName.isNullOrBlank()) return@withContext null

        var bestName: String? = null
        var bestHandle: String? = null
        var bestAvatarUrl: String? = null

        val emailPrefix = fallbackAccountName?.substringBefore("@")?.lowercase()

        fun updateBest(candidateName: String?, candidateHandle: String?, candidateAvatar: String?) {
            val cleanName = candidateName?.trim()?.takeIf { it.isNotEmpty() }
            if (cleanName != null) {
                if (bestName == null || (bestName!!.lowercase() == emailPrefix && cleanName.lowercase() != emailPrefix)) {
                    bestName = cleanName
                }
            }
            val cleanHandle = candidateHandle?.trim()?.takeIf { it.isNotEmpty() }
            if (cleanHandle != null && bestHandle == null) {
                bestHandle = cleanHandle
            }
            val cleanAvatar = candidateAvatar?.trim()?.takeIf { it.isNotEmpty() }
            if (cleanAvatar != null && bestAvatarUrl == null) {
                bestAvatarUrl = upgradeThumbnailUrl(cleanAvatar)
            }
        }

        fun extractRunsText(obj: JSONObject?): String? {
            if (obj == null) return null
            if (obj.has("simpleText")) return obj.optString("simpleText").takeIf { it.isNotBlank() }
            val runs = obj.optJSONArray("runs") ?: return null
            val sb = StringBuilder()
            for (i in 0 until runs.length()) {
                sb.append(runs.getJSONObject(i).optString("text", ""))
            }
            return sb.toString().trim().takeIf { it.isNotEmpty() }
        }

        fun parseAccountMenuResponse(jsonStr: String) {
            try {
                fun walkAccount(node: Any?) {
                    when (node) {
                        is JSONObject -> {
                            if (node.has("activeAccountHeaderRenderer")) {
                                val header = node.getJSONObject("activeAccountHeaderRenderer")
                                val name = extractRunsText(header.optJSONObject("accountName"))
                                val handle = extractRunsText(header.optJSONObject("channelHandle"))
                                    ?: extractRunsText(header.optJSONObject("email"))
                                val thumbs = header.optJSONObject("accountPhoto")?.optJSONArray("thumbnails")
                                val photo = if (thumbs != null && thumbs.length() > 0) {
                                    thumbs.getJSONObject(thumbs.length() - 1).optString("url")
                                } else null
                                updateBest(name, handle, photo)
                            } else if (node.has("accountItemRenderer")) {
                                val item = node.getJSONObject("accountItemRenderer")
                                if (item.optBoolean("isSelected", true)) {
                                    val name = extractRunsText(item.optJSONObject("accountName"))
                                    val handle = extractRunsText(item.optJSONObject("channelHandle"))
                                    val thumbs = item.optJSONObject("accountPhoto")?.optJSONArray("thumbnails")
                                    val photo = if (thumbs != null && thumbs.length() > 0) {
                                        thumbs.getJSONObject(thumbs.length() - 1).optString("url")
                                    } else null
                                    updateBest(name, handle, photo)
                                }
                            } else if (node.has("topbarMenuButtonRenderer")) {
                                val topbar = node.getJSONObject("topbarMenuButtonRenderer")
                                val thumbs = topbar.optJSONObject("avatar")?.optJSONArray("thumbnails")
                                val photo = if (thumbs != null && thumbs.length() > 0) {
                                    thumbs.getJSONObject(thumbs.length() - 1).optString("url")
                                } else null
                                updateBest(null, null, photo)
                            }
                            val keys = node.keys()
                            while (keys.hasNext()) {
                                walkAccount(node.get(keys.next()))
                            }
                        }
                        is JSONArray -> {
                            for (i in 0 until node.length()) {
                                walkAccount(node.get(i))
                            }
                        }
                    }
                }
                walkAccount(JSONObject(jsonStr))
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        // 1. Query InnerTube account_menu:
        // When using Web Cookie, query with WEB and WEB_REMIX client contexts
        if (activeCookie != null) {
            executeInnerTubeRequest(
                "https://www.youtube.com/youtubei/v1/account/account_menu",
                JSONObject().apply {
                    put("context", createWebContext())
                }
            )?.let { parseAccountMenuResponse(it) }

            if (bestName == null || bestAvatarUrl == null) {
                executeInnerTubeRequest(
                    "https://music.youtube.com/youtubei/v1/account/account_menu",
                    JSONObject().apply {
                        put("context", createClientContext())
                    }
                )?.let { parseAccountMenuResponse(it) }
            }
        }

        // When using OAuth2 Bearer token (microG / ReVanced), query with ANDROID clients
        if (tokens.isNotEmpty() && (bestName == null || bestAvatarUrl == null)) {
            executeInnerTubeRequest(
                "https://www.youtube.com/youtubei/v1/account/account_menu",
                JSONObject().apply {
                    put("context", createAndroidContext())
                }
            )?.let { parseAccountMenuResponse(it) }

            if (bestName == null || bestAvatarUrl == null) {
                executeInnerTubeRequest(
                    "https://music.youtube.com/youtubei/v1/account/account_menu",
                    JSONObject().apply {
                        put("context", createAndroidMusicContext())
                    }
                )?.let { parseAccountMenuResponse(it) }
            }
        }

        // 2. Query Google OAuth2 userinfo, People API, and YouTube Data API v3 channels?mine=true
        for (tok in tokens) {
            if (bestName != null && bestAvatarUrl != null) break

            try {
                val userInfoJson = executeGetWithBearer("https://www.googleapis.com/oauth2/v2/userinfo", tok)
                    ?: executeGetWithBearer("https://openidconnect.googleapis.com/v1/userinfo", tok)
                if (userInfoJson != null) {
                    val obj = JSONObject(userInfoJson)
                    val fullName = obj.optString("name", "").trim().ifEmpty {
                        val given = obj.optString("given_name", "").trim()
                        val family = obj.optString("family_name", "").trim()
                        "$given $family".trim()
                    }
                    val email = obj.optString("email", "").trim()
                    val picture = obj.optString("picture", "").trim()
                    updateBest(fullName, email, picture)
                }
            } catch (_: Exception) {
            }

            if (bestName == null || bestAvatarUrl == null) {
                try {
                    val chJson = executeGetWithBearer(
                        "https://www.googleapis.com/youtube/v3/channels?part=snippet&mine=true",
                        tok
                    )
                    if (chJson != null) {
                        val items = JSONObject(chJson).optJSONArray("items")
                        if (items != null && items.length() > 0) {
                            val snippet = items.getJSONObject(0).optJSONObject("snippet")
                            val title = snippet?.optString("title", "")?.trim()
                            val customUrl = snippet?.optString("customUrl", "")?.trim()
                            val thumb = snippet?.optJSONObject("thumbnails")?.let { t ->
                                t.optJSONObject("high")?.optString("url")
                                    ?: t.optJSONObject("medium")?.optString("url")
                                    ?: t.optJSONObject("default")?.optString("url")
                            }
                            updateBest(title, customUrl, thumb)
                        }
                    }
                } catch (_: Exception) {
                }
            }

            if (bestName == null || bestAvatarUrl == null) {
                try {
                    val peopleJson = executeGetWithBearer(
                        "https://people.googleapis.com/v1/people/me?personFields=names,photos",
                        tok
                    )
                    if (peopleJson != null) {
                        val root = JSONObject(peopleJson)
                        val displayName = root.optJSONArray("names")?.optJSONObject(0)?.optString("displayName", "")?.trim()
                        val photoUrl = root.optJSONArray("photos")?.optJSONObject(0)?.optString("url", "")?.trim()
                        updateBest(displayName, null, photoUrl)
                    }
                } catch (_: Exception) {
                }
            }
        }

        if (!bestName.isNullOrBlank()) {
            return@withContext YtAccountInfo(
                name = bestName!!,
                handle = bestHandle ?: fallbackAccountName.orEmpty(),
                avatarUrl = bestAvatarUrl
            )
        }

        if (!fallbackAccountName.isNullOrBlank()) {
            val prettyName = fallbackAccountName.substringBefore("@")
                .replace(".", " ")
                .replace("_", " ")
                .split(" ")
                .filter { it.isNotBlank() }
                .joinToString(" ") { part -> part.replaceFirstChar { it.uppercase() } }
                .ifBlank { fallbackAccountName }
            return@withContext YtAccountInfo(
                name = prettyName,
                handle = fallbackAccountName,
                avatarUrl = bestAvatarUrl
            )
        }

        null
    }

    private fun fetchPlaylistItemsWithBearer(playlistId: String, token: String): List<Track> {
        val tracks = mutableListOf<Track>()
        var pageToken: String? = ""
        var pages = 0
        while (pageToken != null && pages < 4) {
            pages++
            val url = buildString {
                append("https://www.googleapis.com/youtube/v3/playlistItems?part=snippet,contentDetails&maxResults=50&playlistId=")
                append(playlistId)
                if (pageToken!!.isNotEmpty()) {
                    append("&pageToken=").append(pageToken)
                }
            }
            val jsonStr = executeGetWithBearer(url, token) ?: break
            try {
                val root = JSONObject(jsonStr)
                val items = root.optJSONArray("items") ?: break
                for (i in 0 until items.length()) {
                    val item = items.getJSONObject(i)
                    val snippet = item.optJSONObject("snippet") ?: continue
                    val title = snippet.optString("title", "").trim()
                    if (title.isEmpty() || title == "Private video" || title == "Deleted video") continue
                    val videoId = snippet.optJSONObject("resourceId")?.optString("videoId", "")
                        ?: item.optJSONObject("contentDetails")?.optString("videoId", "")
                        ?: ""
                    if (videoId.isEmpty()) continue
                    val ownerChannel = snippet.optString("videoOwnerChannelTitle", "")
                        .removeSuffix(" - Topic")
                        .trim()
                        .ifEmpty { snippet.optString("channelTitle", "YouTube Music") }
                    val thumbs = snippet.optJSONObject("thumbnails")
                    val thumbUrl = thumbs?.optJSONObject("maxres")?.optString("url")
                        ?: thumbs?.optJSONObject("high")?.optString("url")
                        ?: thumbs?.optJSONObject("medium")?.optString("url")
                        ?: thumbs?.optJSONObject("default")?.optString("url")
                    if (tracks.none { it.id == videoId }) {
                        tracks.add(
                            Track(
                                id = videoId,
                                title = title,
                                artist = ownerChannel,
                                durationMs = 0L,
                                thumbnailUrl = toLowResThumbnailUrl(thumbUrl),
                                isLocal = false,
                                audioFormat = AudioFormat.YOUTUBE,
                                isVideo = false
                            )
                        )
                    }
                }
                pageToken = root.optString("nextPageToken", "").takeIf { it.isNotEmpty() }
            } catch (e: Exception) {
                e.printStackTrace()
                break
            }
        }
        return tracks
    }

    suspend fun fetchUserLibraryPlaylists(): List<YouTubePlaylistData> = withContext(Dispatchers.IO) {
        val token = accessToken?.takeIf { it.isNotBlank() } ?: profileAccessToken?.takeIf { it.isNotBlank() }
        val activeCookie = cookie?.takeIf { it.isNotBlank() }
        if (token == null && activeCookie == null) return@withContext emptyList()

        val result = mutableListOf<YouTubePlaylistData>()
        val seenIds = mutableSetOf<String>()

        // 1. If OAuth2 Bearer token is available, fetch via YouTube Data API v3 (playlists?mine=true)
        if (token != null) {
            try {
                val playlistsJson = executeGetWithBearer(
                    "https://www.googleapis.com/youtube/v3/playlists?part=snippet,contentDetails&mine=true&maxResults=50",
                    token
                )
                if (playlistsJson != null) {
                    val items = JSONObject(playlistsJson).optJSONArray("items")
                    if (items != null) {
                        for (i in 0 until items.length()) {
                            val obj = items.getJSONObject(i)
                            val plId = obj.optString("id", "").trim()
                            val snippet = obj.optJSONObject("snippet")
                            val title = snippet?.optString("title", "")?.trim().orEmpty()
                            val author = snippet?.optString("channelTitle", "")?.trim()
                            val thumbs = snippet?.optJSONObject("thumbnails")
                            val thumbUrl = thumbs?.optJSONObject("maxres")?.optString("url")
                                ?: thumbs?.optJSONObject("high")?.optString("url")
                                ?: thumbs?.optJSONObject("medium")?.optString("url")
                                ?: thumbs?.optJSONObject("default")?.optString("url")
                            if (plId.isNotEmpty() && title.isNotEmpty() && seenIds.add(plId)) {
                                val apiTracks = fetchPlaylistItemsWithBearer(plId, token)
                                val tracks = if (apiTracks.isNotEmpty()) {
                                    apiTracks
                                } else {
                                    fetchPlaylistFromYouTube(plId)?.tracks ?: emptyList()
                                }
                                result.add(
                                    YouTubePlaylistData(
                                        id = plId,
                                        title = title,
                                        author = author,
                                        thumbnailUrl = upgradeThumbnailUrl(thumbUrl) ?: tracks.firstOrNull()?.thumbnailUrl,
                                        tracks = tracks
                                    )
                                )
                            }
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        // 2. Also query InnerTube FEmusic_liked_playlists & FEmusic_library_landing (works with Bearer token or Cookie)
        // 2. Query InnerTube Library endpoints using ANDROID_MUSIC, ANDROID, and WEB_REMIX clients
        val discovered = LinkedHashMap<String, Triple<String, String?, String?>>()

        fun addDiscoveredPlaylist(rawId: String, rawTitle: String, thumbUrl: String?, subtitle: String?) {
            val title = rawTitle.trim()
            if (title.isEmpty()) return
            if (title.equals("New playlist", ignoreCase = true) ||
                title.equals("Create playlist", ignoreCase = true) ||
                title.equals("Episodes for later", ignoreCase = true)
            ) return

            val browseId = when {
                rawId.startsWith("VL") -> rawId
                rawId.startsWith("PL") || rawId.startsWith("RD") || rawId.startsWith("OLAK") || rawId == "LM" -> "VL$rawId"
                else -> return
            }
            if (browseId == "VLSE") return
            if (!discovered.containsKey(browseId)) {
                discovered[browseId] = Triple(title, thumbUrl, subtitle)
            }
        }

        fun scanLibraryJson(jsonStr: String) {
            try {
                val root = JSONObject(jsonStr)
                fun walk(node: Any?) {
                    when (node) {
                        is JSONObject -> {
                            if (node.has("musicTwoRowItemRenderer")) {
                                val item = node.getJSONObject("musicTwoRowItemRenderer")
                                val title = item.optJSONObject("title")?.optJSONArray("runs")?.optJSONObject(0)?.optString("text", "")?.trim()
                                    ?: item.optJSONObject("title")?.optString("simpleText", "")?.trim()
                                    ?: ""
                                val browseId = item.optJSONObject("navigationEndpoint")?.optJSONObject("browseEndpoint")?.optString("browseId", "") ?: ""
                                val thumbs = item.optJSONObject("thumbnailRenderer")
                                    ?.optJSONObject("musicThumbnailRenderer")
                                    ?.optJSONObject("thumbnail")
                                    ?.optJSONArray("thumbnails")
                                val thumbUrl = if (thumbs != null && thumbs.length() > 0) {
                                    upgradeThumbnailUrl(thumbs.getJSONObject(thumbs.length() - 1).optString("url"))
                                } else null

                                val subRuns = item.optJSONObject("subtitle")?.optJSONArray("runs")
                                val subSb = StringBuilder()
                                if (subRuns != null) {
                                    for (i in 0 until subRuns.length()) {
                                        subSb.append(subRuns.getJSONObject(i).optString("text", ""))
                                    }
                                }
                                addDiscoveredPlaylist(browseId, title, thumbUrl, subSb.toString().trim())
                            } else if (node.has("musicResponsiveListItemRenderer")) {
                                val item = node.getJSONObject("musicResponsiveListItemRenderer")
                                val browseId = item.optJSONObject("navigationEndpoint")?.optJSONObject("browseEndpoint")?.optString("browseId", "") ?: ""
                                val flexCols = item.optJSONArray("flexColumns")
                                val title = flexCols?.optJSONObject(0)
                                    ?.optJSONObject("musicResponsiveListItemFlexColumnRenderer")
                                    ?.optJSONObject("text")?.optJSONArray("runs")?.optJSONObject(0)
                                    ?.optString("text", "")?.trim() ?: ""
                                val thumbs = item.optJSONObject("thumbnail")
                                    ?.optJSONObject("musicThumbnailRenderer")
                                    ?.optJSONObject("thumbnail")
                                    ?.optJSONArray("thumbnails")
                                val thumbUrl = if (thumbs != null && thumbs.length() > 0) {
                                    upgradeThumbnailUrl(thumbs.getJSONObject(thumbs.length() - 1).optString("url"))
                                } else null

                                addDiscoveredPlaylist(browseId, title, thumbUrl, null)
                            } else if (node.has("playlistRenderer") || node.has("compactPlaylistRenderer") || node.has("gridPlaylistRenderer")) {
                                val item = node.optJSONObject("playlistRenderer")
                                    ?: node.optJSONObject("compactPlaylistRenderer")
                                    ?: node.optJSONObject("gridPlaylistRenderer")
                                if (item != null) {
                                    val plId = item.optString("playlistId", "").ifEmpty {
                                        item.optJSONObject("navigationEndpoint")?.optJSONObject("browseEndpoint")?.optString("browseId", "") ?: ""
                                    }
                                    val titleObj = item.optJSONObject("title")
                                    val title = titleObj?.optString("simpleText", "")?.trim()?.ifEmpty { null }
                                        ?: titleObj?.optJSONArray("runs")?.optJSONObject(0)?.optString("text", "")?.trim()
                                        ?: ""
                                    val thumbs = item.optJSONObject("thumbnail")?.optJSONArray("thumbnails")
                                        ?: item.optJSONArray("thumbnails")?.optJSONObject(0)?.optJSONArray("thumbnails")
                                    val thumbUrl = if (thumbs != null && thumbs.length() > 0) {
                                        upgradeThumbnailUrl(thumbs.getJSONObject(thumbs.length() - 1).optString("url"))
                                    } else null
                                    addDiscoveredPlaylist(plId, title, thumbUrl, null)
                                }
                            } else if (node.has("lockupViewModel")) {
                                val lockup = node.getJSONObject("lockupViewModel")
                                val contentId = lockup.optString("contentId", "")
                                val title = lockup.optJSONObject("metadata")
                                    ?.optJSONObject("lockupMetadataViewModel")
                                    ?.optJSONObject("title")
                                    ?.optString("content", "")
                                    ?.trim() ?: ""
                                val sources = lockup.optJSONObject("contentImage")
                                    ?.optJSONObject("collectionThumbnailViewModel")
                                    ?.optJSONObject("primaryThumbnail")
                                    ?.optJSONObject("thumbnailViewModel")
                                    ?.optJSONObject("image")
                                    ?.optJSONArray("sources")
                                val thumbUrl = if (sources != null && sources.length() > 0) {
                                    upgradeThumbnailUrl(sources.getJSONObject(sources.length() - 1).optString("url"))
                                } else null
                                addDiscoveredPlaylist(contentId, title, thumbUrl, null)
                            }

                            val keys = node.keys()
                            while (keys.hasNext()) {
                                walk(node.get(keys.next()))
                            }
                        }
                        is JSONArray -> {
                            for (i in 0 until node.length()) {
                                walk(node.get(i))
                            }
                        }
                    }
                }
                walk(root)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        // Query ANDROID_MUSIC client (works directly with microG OAuth2 Bearer token)
        if (token != null) {
            executeInnerTubeRequest(
                "https://music.youtube.com/youtubei/v1/browse",
                JSONObject().apply {
                    put("context", createAndroidMusicContext())
                    put("browseId", "FEmusic_liked_playlists")
                }
            )?.let { scanLibraryJson(it) }

            executeInnerTubeRequest(
                "https://music.youtube.com/youtubei/v1/browse",
                JSONObject().apply {
                    put("context", createAndroidMusicContext())
                    put("browseId", "FEmusic_library_landing")
                }
            )?.let { scanLibraryJson(it) }

            executeInnerTubeRequest(
                "https://www.youtube.com/youtubei/v1/browse",
                JSONObject().apply {
                    put("context", createAndroidContext())
                    put("browseId", "FEplaylist_aggregation")
                }
            )?.let { scanLibraryJson(it) }
        }

        // Also query WEB_REMIX & WEB clients
        executeInnerTubeRequest(
            "https://music.youtube.com/youtubei/v1/browse",
            JSONObject().apply {
                put("context", createClientContext())
                put("browseId", "FEmusic_liked_playlists")
            }
        )?.let { scanLibraryJson(it) }

        executeInnerTubeRequest(
            "https://music.youtube.com/youtubei/v1/browse",
            JSONObject().apply {
                put("context", createClientContext())
                put("browseId", "FEmusic_library_landing")
            }
        )?.let { scanLibraryJson(it) }

        if (activeCookie != null) {
            executeInnerTubeRequest(
                "https://www.youtube.com/youtubei/v1/browse",
                JSONObject().apply {
                    put("context", createWebContext())
                    put("browseId", "FEplaylist_aggregation")
                }
            )?.let { scanLibraryJson(it) }
        }

        for ((browseId, meta) in discovered) {
            try {
                val cleanId = browseId.removePrefix("VL")
                if (!seenIds.add(cleanId)) continue
                val fetched = fetchPlaylistFromYouTube(browseId)
                val apiTracks = if ((fetched == null || fetched.tracks.isEmpty()) && token != null) {
                    fetchPlaylistItemsWithBearer(cleanId, token)
                } else emptyList()
                val finalTracks = when {
                    fetched != null && fetched.tracks.isNotEmpty() -> fetched.tracks
                    apiTracks.isNotEmpty() -> apiTracks
                    else -> emptyList()
                }
                val resolvedTitle = if (fetched == null || fetched.title == "YouTube Playlist" || fetched.title.isBlank()) {
                    meta.first
                } else {
                    fetched.title
                }
                val resolvedThumb = fetched?.thumbnailUrl ?: meta.second ?: finalTracks.firstOrNull()?.thumbnailUrl
                result.add(
                    YouTubePlaylistData(
                        id = cleanId,
                        title = resolvedTitle,
                        author = fetched?.author ?: meta.third,
                        thumbnailUrl = resolvedThumb,
                        tracks = finalTracks
                    )
                )
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        result
    }

    suspend fun resolveVideoIdForTrack(track: Track): String? = withContext(Dispatchers.IO) {
        val rawId = track.id.trim()
        // Standard YouTube video IDs are 11 characters without hyphens/spaces
        if (!track.isLocal && rawId.length == 11 && !rawId.contains("-")) {
            return@withContext rawId
        }
        try {
            val query = "${track.title} ${track.artist}".trim()
            val found = searchTracks(query).firstOrNull()
            found?.id?.takeIf { it.isNotBlank() }
        } catch (_: Exception) {
            null
        }
    }

    suspend fun resolveTrackMetadata(track: Track): Track? = withContext(Dispatchers.IO) {
        val rawId = track.id.trim()
        if (!track.isLocal && rawId.length == 11 && !rawId.contains("-") && !rawId.startsWith("spotify_") && !rawId.startsWith("sp_")) {
            return@withContext track
        }
        try {
            val query = "${track.title} ${track.artist}".trim()
            val found = searchTracks(query).firstOrNull()
            if (found != null && found.id.isNotBlank()) {
                track.copy(
                    id = found.id,
                    thumbnailUrl = found.thumbnailUrl ?: track.thumbnailUrl,
                    durationMs = if (track.durationMs > 0) track.durationMs else found.durationMs
                )
            } else null
        } catch (_: Exception) {
            null
        }
    }

    suspend fun createYouTubePlaylist(
        title: String,
        videoIds: List<String> = emptyList(),
        privacyStatus: String = "PRIVATE"
    ): String? = withContext(Dispatchers.IO) {
        if (cookie.isNullOrBlank() && accessToken.isNullOrBlank()) return@withContext null
        try {
            val cleanTitle = title.trim().ifEmpty { "Musesick Playlist" }
            val payload = JSONObject().apply {
                put("context", createClientContext())
                put("title", cleanTitle)
                put("description", "Synced with Musesick")
                put("privacyStatus", privacyStatus)
                if (videoIds.isNotEmpty()) {
                    val vArr = JSONArray()
                    videoIds.distinct().forEach { vId ->
                        if (vId.isNotBlank()) vArr.put(vId)
                    }
                    put("videoIds", vArr)
                }
            }
            val res = executeInnerTubeRequest(
                "https://music.youtube.com/youtubei/v1/playlist/create",
                payload
            ) ?: return@withContext null
            val root = JSONObject(res)
            val createdId = root.optString("playlistId", "").removePrefix("VL").trim()
            if (createdId.isNotEmpty()) {
                return@withContext createdId
            }
            null
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun renameYouTubePlaylist(playlistId: String, newTitle: String): Boolean = withContext(Dispatchers.IO) {
        if (cookie.isNullOrBlank() && accessToken.isNullOrBlank()) return@withContext false
        val cleanId = playlistId.removePrefix("yt_sync_").removePrefix("VL").trim()
        if (cleanId.isEmpty()) return@withContext false
        try {
            val actions = JSONArray().apply {
                put(JSONObject().apply {
                    put("action", "ACTION_SET_PLAYLIST_NAME")
                    put("playlistName", newTitle.trim())
                })
            }
            val payload = JSONObject().apply {
                put("context", createClientContext())
                put("playlistId", cleanId)
                put("actions", actions)
            }
            val res = executeInnerTubeRequest(
                "https://music.youtube.com/youtubei/v1/browse/edit_playlist",
                payload
            )
            res != null
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun addVideosToYouTubePlaylist(playlistId: String, videoIds: List<String>): Boolean = withContext(Dispatchers.IO) {
        if (cookie.isNullOrBlank() && accessToken.isNullOrBlank()) return@withContext false
        val cleanId = playlistId.removePrefix("yt_sync_").removePrefix("VL").trim()
        val validIds = videoIds.map { it.trim() }.filter { it.isNotEmpty() }.distinct()
        if (cleanId.isEmpty() || validIds.isEmpty()) return@withContext false
        try {
            val actions = JSONArray()
            for (vId in validIds) {
                actions.put(JSONObject().apply {
                    put("action", "ACTION_ADD_VIDEO")
                    put("addedVideoId", vId)
                    put("dedupeOption", "DEDUPE_OPTION_SKIP")
                })
            }
            val payload = JSONObject().apply {
                put("context", createClientContext())
                put("playlistId", cleanId)
                put("actions", actions)
            }
            val res = executeInnerTubeRequest(
                "https://music.youtube.com/youtubei/v1/browse/edit_playlist",
                payload
            )
            res != null
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun removeVideoFromYouTubePlaylist(playlistId: String, videoId: String): Boolean = withContext(Dispatchers.IO) {
        if (cookie.isNullOrBlank() && accessToken.isNullOrBlank()) return@withContext false
        val cleanId = playlistId.removePrefix("yt_sync_").removePrefix("VL").trim()
        if (cleanId.isEmpty() || videoId.isBlank()) return@withContext false
        try {
            // Browse the playlist first to locate the setVideoId for this videoId
            val browseJson = executeInnerTubeRequest(
                "https://music.youtube.com/youtubei/v1/browse",
                JSONObject().apply {
                    put("context", createClientContext())
                    put("browseId", "VL$cleanId")
                }
            )
            var foundSetVideoId: String? = null
            if (browseJson != null) {
                fun findSetId(node: Any?) {
                    if (foundSetVideoId != null) return
                    when (node) {
                        is JSONObject -> {
                            val itemData = node.optJSONObject("playlistItemData")
                            if (itemData != null && itemData.optString("videoId") == videoId) {
                                val setVid = itemData.optString("playlistSetVideoId", "").trim()
                                if (setVid.isNotEmpty()) {
                                    foundSetVideoId = setVid
                                    return
                                }
                            }
                            if (node.optString("removedVideoId") == videoId) {
                                val setVid = node.optString("setVideoId", "").trim()
                                if (setVid.isNotEmpty()) {
                                    foundSetVideoId = setVid
                                    return
                                }
                            }
                            val keys = node.keys()
                            while (keys.hasNext()) {
                                findSetId(node.get(keys.next()))
                            }
                        }
                        is JSONArray -> {
                            for (i in 0 until node.length()) {
                                findSetId(node.get(i))
                            }
                        }
                    }
                }
                findSetId(JSONObject(browseJson))
            }

            val actionObj = JSONObject().apply {
                put("action", "ACTION_REMOVE_VIDEO")
                put("removedVideoId", videoId)
                if (!foundSetVideoId.isNullOrEmpty()) {
                    put("setVideoId", foundSetVideoId)
                }
            }
            val payload = JSONObject().apply {
                put("context", createClientContext())
                put("playlistId", cleanId)
                put("actions", JSONArray().put(actionObj))
            }
            val res = executeInnerTubeRequest(
                "https://music.youtube.com/youtubei/v1/browse/edit_playlist",
                payload
            )
            res != null
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun deleteYouTubePlaylist(playlistId: String): Boolean = withContext(Dispatchers.IO) {
        if (cookie.isNullOrBlank() && accessToken.isNullOrBlank()) return@withContext false
        val cleanId = playlistId.removePrefix("yt_sync_").removePrefix("VL").trim()
        if (cleanId.isEmpty()) return@withContext false
        try {
            val payload = JSONObject().apply {
                put("context", createClientContext())
                put("playlistId", cleanId)
            }
            val res = executeInnerTubeRequest(
                "https://music.youtube.com/youtubei/v1/playlist/delete",
                payload
            )
            res != null
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    private fun executeInnerTubeRequest(urlStr: String, payload: JSONObject): String? {
        return try {
            val url = URL(urlStr)
            val token = accessToken?.takeIf { it.isNotBlank() } ?: profileAccessToken?.takeIf { it.isNotBlank() }
            val activeCookie = cookie?.takeIf { it.isNotBlank() }
            val clientName = payload.optJSONObject("context")
                ?.optJSONObject("client")
                ?.optString("clientName", "WEB_REMIX")
                ?: "WEB_REMIX"
            val isAndroidClient = clientName.startsWith("ANDROID")
            val origin = if (urlStr.contains("www.youtube.com")) "https://www.youtube.com" else "https://music.youtube.com"

            val connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                doOutput = true
                connectTimeout = 8000
                readTimeout = 8000
                setRequestProperty("Content-Type", "application/json")
                setRequestProperty("X-Goog-Api-Format-Version", "2")

                if (!isAndroidClient) {
                    setRequestProperty("Origin", origin)
                    setRequestProperty("Referer", "$origin/")
                    setRequestProperty("X-Origin", origin)
                    setRequestProperty(
                        "User-Agent",
                        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36"
                    )
                } else {
                    val clientVersion = payload.optJSONObject("context")
                        ?.optJSONObject("client")
                        ?.optString("clientVersion", "20.10.38")
                        ?: "20.10.38"
                    when (clientName) {
                        "ANDROID_MUSIC" -> {
                            setRequestProperty(
                                "User-Agent",
                                "com.google.android.apps.youtube.music/$clientVersion (Linux; U; Android 14) gzip"
                            )
                        }
                        "ANDROID_VR" -> {
                            setRequestProperty(
                                "User-Agent",
                                "com.google.android.apps.youtube.vr.oculus/$clientVersion (Linux; U; Android 12L; eureka-user Build/SQ3A.220605.009.A1) gzip"
                            )
                        }
                        else -> {
                            setRequestProperty(
                                "User-Agent",
                                "com.google.android.youtube/$clientVersion (Linux; U; Android 11) gzip"
                            )
                        }
                    }
                }

                if (token != null) {
                    setRequestProperty("Authorization", "Bearer $token")
                    setRequestProperty("X-Goog-AuthUser", "0")
                } else if (activeCookie != null) {
                    setRequestProperty("Cookie", activeCookie)
                    setRequestProperty("X-Goog-AuthUser", "0")
                    val authHeader = buildAuthorizationHeader(activeCookie, origin)
                    if (authHeader != null) {
                        setRequestProperty("Authorization", authHeader)
                    }
                }
            }

            OutputStreamWriter(connection.outputStream).use { writer ->
                writer.write(payload.toString())
                writer.flush()
            }

            if (connection.responseCode == 200) {
                BufferedReader(InputStreamReader(connection.inputStream)).use { it.readText() }
            } else {
                null
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun createClientContext(): JSONObject {
        return JSONObject().apply {
            put("client", JSONObject().apply {
                put("clientName", "WEB_REMIX")
                put("clientVersion", "1.20240101.01.00")
                put("hl", "en")
                put("gl", "US")
            })
        }
    }

    private fun createWebContext(): JSONObject {
        return JSONObject().apply {
            put("client", JSONObject().apply {
                put("clientName", "WEB")
                put("clientVersion", "2.20240101.01.00")
                put("hl", "en")
                put("gl", "US")
            })
        }
    }

    private fun createAndroidMusicContext(): JSONObject {
        return JSONObject().apply {
            put("client", JSONObject().apply {
                put("clientName", "ANDROID_MUSIC")
                put("clientVersion", "6.42.52")
                put("androidSdkVersion", 34)
                put("hl", "en")
                put("gl", "US")
            })
        }
    }

    private fun createAndroidContext(version: String = "20.10.38"): JSONObject {
        return JSONObject().apply {
            put("client", JSONObject().apply {
                put("clientName", "ANDROID")
                put("clientVersion", version)
                put("androidSdkVersion", 30)
                put("hl", "en")
                put("gl", "US")
            })
        }
    }

    private fun createAndroidVrContext(version: String = "1.65.10"): JSONObject {
        return JSONObject().apply {
            put("client", JSONObject().apply {
                put("clientName", "ANDROID_VR")
                put("clientVersion", version)
                put("deviceMake", "Oculus")
                put("deviceModel", "Quest 3")
                put("androidSdkVersion", 32)
                put("hl", "en")
                put("gl", "US")
            })
        }
    }

    private fun extractStreamFromJson(json: JSONObject): AudioStreamInfo? {
        val status = json.optJSONObject("playabilityStatus")?.optString("status")
        if (status != "OK") {
            return null
        }

        val streamingData = json.optJSONObject("streamingData") ?: return null

        // 1. Prioritize progressive formats (e.g. itag 18 = 360p MP4 container with embedded AAC stereo audio).
        // Progressive formats include 'ratebypass=yes', allowing continuous HTTP GET stream downloads of the entire track.
        val formats = streamingData.optJSONArray("formats")
        if (formats != null) {
            var bestProg: JSONObject? = null
            for (i in 0 until formats.length()) {
                val format = formats.getJSONObject(i)
                val url = format.optString("url", "")
                val itag = format.optInt("itag")
                if (url.isNotEmpty()) {
                    if (itag == 18) {
                        bestProg = format
                        break
                    }
                    if (bestProg == null) {
                        bestProg = format
                    }
                }
            }

            if (bestProg != null) {
                return AudioStreamInfo(
                    url = bestProg.getString("url"),
                    itag = bestProg.optInt("itag", 18),
                    mimeType = bestProg.optString("mimeType", "video/mp4"),
                    bitrate = bestProg.optLong("bitrate", 128000L),
                    durationMs = bestProg.optLong("approxDurationMs", 0L),
                    contentLength = bestProg.optLong("contentLength", 0L)
                )
            }
        }

        // 2. Fallback to adaptiveFormats if available with direct url
        val adaptiveFormats = streamingData.optJSONArray("adaptiveFormats")
        if (adaptiveFormats != null) {
            var bestAudio: JSONObject? = null
            var bestBitrate: Long = 0L

            for (i in 0 until adaptiveFormats.length()) {
                val format = adaptiveFormats.getJSONObject(i)
                val mimeType = format.optString("mimeType", "")
                val url = format.optString("url", "")
                if (mimeType.startsWith("audio/") && url.isNotEmpty()) {
                    val itag = format.optInt("itag")
                    val bitrate = format.optLong("bitrate", 0L)
                    if (itag == 140) {
                        bestAudio = format
                        break
                    }
                    if (bitrate > bestBitrate) {
                        bestBitrate = bitrate
                        bestAudio = format
                    }
                }
            }

            if (bestAudio != null) {
                return AudioStreamInfo(
                    url = bestAudio.getString("url"),
                    itag = bestAudio.optInt("itag", 140),
                    mimeType = bestAudio.optString("mimeType", "audio/mp4"),
                    bitrate = bestAudio.optLong("bitrate", 128000L),
                    durationMs = bestAudio.optLong("approxDurationMs", 0L),
                    contentLength = bestAudio.optLong("contentLength", 0L)
                )
            }
        }

        return null
    }

    suspend fun extractAudioStreamUrl(videoId: String): AudioStreamInfo? = withContext(Dispatchers.IO) {
        val clientConfigs = listOf(
            // Tier 1: Android v21.26.364 - returns progressive itag 18 stream with ratebypass=yes
            Pair("https://www.youtube.com/youtubei/v1/player", createAndroidContext("21.26.364")),
            // Tier 2: Android v20.10.38 - reliable fallback for music tracks
            Pair("https://www.youtube.com/youtubei/v1/player", createAndroidContext("20.10.38")),
            // Tier 3: Android VR v1.65.10 - fallback for standard YouTube videos
            Pair("https://www.youtube.com/youtubei/v1/player", createAndroidVrContext("1.65.10")),
            // Tier 4: Music endpoint fallback
            Pair("https://music.youtube.com/youtubei/v1/player", createAndroidContext("21.26.364"))
        )

        for ((endpoint, clientContext) in clientConfigs) {
            try {
                val payload = JSONObject().apply {
                    put("context", clientContext)
                    put("videoId", videoId)
                }

                val jsonStr = executeInnerTubeRequest(endpoint, payload)
                if (jsonStr != null) {
                    val json = JSONObject(jsonStr)
                    val status = json.optJSONObject("playabilityStatus")?.optString("status")
                    if (status == "OK") {
                        val streamInfo = extractStreamFromJson(json)
                        if (streamInfo != null) {
                            android.util.Log.d(
                                "YouTubeRepository",
                                "Resolved audio stream for $videoId (itag=${streamInfo.itag}, mime=${streamInfo.mimeType})"
                            )
                            return@withContext streamInfo
                        }
                    } else {
                        android.util.Log.w("YouTubeRepository", "Client status for $videoId: $status")
                    }
                }
            } catch (e: Exception) {
                android.util.Log.w("YouTubeRepository", "Stream resolution attempt failed for $videoId: ${e.message}")
            }
        }

        android.util.Log.e("YouTubeRepository", "Failed to extract audio stream for $videoId across all tiers")
        null
    }

    private fun parseCardShelf(
        card: JSONObject,
        artists: MutableList<Artist>,
        albums: MutableList<Album>,
        seenArtistNames: MutableSet<String>,
        seenAlbumTitles: MutableSet<String>
    ) {
        try {
            val titleRuns = card.optJSONObject("title")?.optJSONArray("runs") ?: return
            if (titleRuns.length() == 0) return
            val title = titleRuns.getJSONObject(0).optString("text", "").trim()
            if (title.isEmpty()) return

            val subRuns = card.optJSONObject("subtitle")?.optJSONArray("runs")
            val subtitleSb = StringBuilder()
            if (subRuns != null) {
                for (i in 0 until subRuns.length()) {
                    subtitleSb.append(subRuns.getJSONObject(i).optString("text", ""))
                }
            }
            val subtitle = subtitleSb.toString().trim()

            var thumbUrl: String? = null
            val thumbs = card.optJSONObject("thumbnail")
                ?.optJSONObject("musicThumbnailRenderer")
                ?.optJSONObject("thumbnail")
                ?.optJSONArray("thumbnails")
            if (thumbs != null && thumbs.length() > 0) {
                thumbUrl = upgradeThumbnailUrl(thumbs.getJSONObject(thumbs.length() - 1).optString("url"))
            }

            var browseId: String? = null
            var pageType: String? = null
            val nav = titleRuns.getJSONObject(0).optJSONObject("navigationEndpoint")
            if (nav != null) {
                val browseEp = nav.optJSONObject("browseEndpoint")
                if (browseEp != null) {
                    browseId = browseEp.optString("browseId", "").ifEmpty { null }
                    pageType = browseEp.optJSONObject("browseEndpointContextSupportedConfigs")
                        ?.optJSONObject("browseEndpointContextMusicConfig")
                        ?.optString("pageType", "")?.ifEmpty { null }
                }
            }

            val subLower = subtitle.lowercase()
            if (pageType == "MUSIC_PAGE_TYPE_ARTIST" || subLower.contains("artist") || browseId?.startsWith("UC") == true) {
                if (!seenArtistNames.contains(title)) {
                    seenArtistNames.add(title)
                    artists.add(0,
                        Artist(
                            id = browseId ?: "artist_$title",
                            name = title,
                            thumbnailUrl = thumbUrl,
                            subtitle = subtitle.ifEmpty { "Artist" },
                            browseId = browseId
                        )
                    )
                }
            } else if (pageType == "MUSIC_PAGE_TYPE_ALBUM" || subLower.contains("album") || subLower.contains("ep")) {
                if (!seenAlbumTitles.contains(title)) {
                    seenAlbumTitles.add(title)
                    albums.add(0,
                        Album(
                            id = browseId ?: "album_$title",
                            title = title,
                            artist = extractArtistFromSubtitle(subtitle),
                            thumbnailUrl = thumbUrl,
                            browseId = browseId,
                            year = extractYearFromSubtitle(subtitle)
                        )
                    )
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun parseTwoRowItem(
        item: JSONObject,
        artists: MutableList<Artist>,
        albums: MutableList<Album>,
        seenArtistNames: MutableSet<String>,
        seenAlbumTitles: MutableSet<String>
    ) {
        try {
            val titleRuns = item.optJSONObject("title")?.optJSONArray("runs") ?: return
            if (titleRuns.length() == 0) return
            val title = titleRuns.getJSONObject(0).optString("text", "").trim()
            if (title.isEmpty()) return

            val subRuns = item.optJSONObject("subtitle")?.optJSONArray("runs")
            val subtitleSb = StringBuilder()
            if (subRuns != null) {
                for (i in 0 until subRuns.length()) {
                    subtitleSb.append(subRuns.getJSONObject(i).optString("text", ""))
                }
            }
            val subtitle = subtitleSb.toString().trim()

            var thumbUrl: String? = null
            val thumbs = item.optJSONObject("thumbnailRenderer")
                ?.optJSONObject("musicThumbnailRenderer")
                ?.optJSONObject("thumbnail")
                ?.optJSONArray("thumbnails")
            if (thumbs != null && thumbs.length() > 0) {
                thumbUrl = upgradeThumbnailUrl(thumbs.getJSONObject(thumbs.length() - 1).optString("url"))
            }

            var browseId: String? = null
            var pageType: String? = null
            val nav = item.optJSONObject("navigationEndpoint")
            if (nav != null) {
                val browseEp = nav.optJSONObject("browseEndpoint")
                if (browseEp != null) {
                    browseId = browseEp.optString("browseId", "").ifEmpty { null }
                    pageType = browseEp.optJSONObject("browseEndpointContextSupportedConfigs")
                        ?.optJSONObject("browseEndpointContextMusicConfig")
                        ?.optString("pageType", "")?.ifEmpty { null }
                }
            }

            val subLower = subtitle.lowercase()
            if (pageType == "MUSIC_PAGE_TYPE_ARTIST" || subLower.contains("artist") || browseId?.startsWith("UC") == true) {
                if (!seenArtistNames.contains(title)) {
                    seenArtistNames.add(title)
                    artists.add(
                        Artist(
                            id = browseId ?: "artist_$title",
                            name = title,
                            thumbnailUrl = thumbUrl,
                            subtitle = subtitle.ifEmpty { "Artist" },
                            browseId = browseId
                        )
                    )
                }
            } else if (pageType == "MUSIC_PAGE_TYPE_ALBUM" || subLower.contains("album") || subLower.contains("ep")) {
                if (!seenAlbumTitles.contains(title)) {
                    seenAlbumTitles.add(title)
                    albums.add(
                        Album(
                            id = browseId ?: "album_$title",
                            title = title,
                            artist = extractArtistFromSubtitle(subtitle),
                            thumbnailUrl = thumbUrl,
                            browseId = browseId,
                            year = extractYearFromSubtitle(subtitle)
                        )
                    )
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun extractArtistFromSubtitle(subtitle: String): String {
        val parts = subtitle.split("•")
        return if (parts.size > 1) parts[1].trim() else "Artist"
    }

    private fun extractYearFromSubtitle(subtitle: String): String? {
        val match = Regex("""\b(19\d\d|20\d\d)\b""").find(subtitle)
        return match?.value
    }

    suspend fun fetchArtistInfo(artistName: String): Pair<String?, String?> = withContext(Dispatchers.IO) {
        try {
            val res = searchAll(artistName)
            val match = res.artists.firstOrNull { it.name.equals(artistName, ignoreCase = true) }
                ?: res.artists.firstOrNull()
            if (match != null) {
                Pair(upgradeThumbnailUrl(match.thumbnailUrl), match.browseId)
            } else {
                val thumb = res.albums.firstOrNull()?.thumbnailUrl ?: res.songs.firstOrNull()?.thumbnailUrl
                Pair(upgradeThumbnailUrl(thumb), null)
            }
        } catch (e: Exception) {
            Pair(null, null)
        }
    }

    suspend fun fetchArtistThumbnail(artistName: String): String? = fetchArtistInfo(artistName).first

    companion object {
        fun extractPlaylistId(input: String): String? {
            val trimmed = input.trim()
            if (trimmed.isEmpty()) return null

            // 1. Matches ?list=..., &list=...
            val listParamRegex = Regex("[?&]list=([a-zA-Z0-9_-]+)")
            val listMatch = listParamRegex.find(trimmed)
            if (listMatch != null) {
                return listMatch.groupValues[1]
            }

            // 2. Matches /browse/VL... or /browse/PL...
            val browseRegex = Regex("/browse/([a-zA-Z0-9_-]+)")
            val browseMatch = browseRegex.find(trimmed)
            if (browseMatch != null) {
                return browseMatch.groupValues[1]
            }

            // 3. Raw playlist IDs like PL..., VL..., OLAK..., RDCLAK...
            if (trimmed.matches(Regex("^(PL|VL|OLAK|RDCLAK)[a-zA-Z0-9_-]+$"))) {
                return trimmed
            }

            // 4. Any alphanumeric ID with length >= 12
            if (trimmed.length >= 12 && trimmed.matches(Regex("^[a-zA-Z0-9_-]+$"))) {
                return trimmed
            }

            return null
        }

        fun toLowResThumbnailUrl(url: String?): String? {
            if (url.isNullOrBlank()) return null
            var result = url
            if (result.contains("googleusercontent.com") || result.contains("ggpht.com")) {
                result = result.replace(Regex("=w\\d+-h\\d+[^\"\\s]*"), "=w120-h120-p-l90-rj")
                result = result.replace(Regex("=s\\d+[^\"\\s]*"), "=s120-c")
                if (!result.contains("=w") && !result.contains("=s")) {
                    result = "$result=w120-h120-p-l90-rj"
                }
            } else if (result.contains("i.ytimg.com") || result.contains("img.youtube.com")) {
                if (result.contains("maxresdefault.jpg")) {
                    result = result.replace("maxresdefault.jpg", "default.jpg")
                } else if (result.contains("hqdefault.jpg")) {
                    result = result.replace("hqdefault.jpg", "default.jpg")
                } else if (result.contains("mqdefault.jpg")) {
                    result = result.replace("mqdefault.jpg", "default.jpg")
                } else if (result.contains("sddefault.jpg")) {
                    result = result.replace("sddefault.jpg", "default.jpg")
                }
            }
            return result
        }

        fun toHighResThumbnailUrl(url: String?): String? {
            if (url.isNullOrBlank()) return null
            var result = url
            if (result.contains("googleusercontent.com") || result.contains("ggpht.com")) {
                result = result.replace(Regex("=w\\d+-h\\d+[^\"\\s]*"), "=w800-h800-p-l90-rj")
                result = result.replace(Regex("=s\\d+[^\"\\s]*"), "=s800-c")
                if (!result.contains("=w") && !result.contains("=s")) {
                    result = "$result=w800-h800-p-l90-rj"
                }
            } else if (result.contains("i.ytimg.com") || result.contains("img.youtube.com")) {
                if (result.contains("/default.jpg")) {
                    result = result.replace("/default.jpg", "/hqdefault.jpg")
                } else if (result.contains("/mqdefault.jpg")) {
                    result = result.replace("/mqdefault.jpg", "/hqdefault.jpg")
                }
            }
            return result
        }

        fun upgradeThumbnailUrl(url: String?): String? {
            return toHighResThumbnailUrl(url)
        }
        val DEFAULT_INITIAL_ARTISTS = listOf(
            Artist(
                id = "polyphia",
                name = "Polyphia",
                subtitle = "Progressive Instrumental Rock",
                thumbnailUrl = "https://yt3.googleusercontent.com/A-gcfY6ugVzt0jFkHKsV2TkGVnLInxAMEMh3_jyb7oXoZwbbK9xy1EL0emXdNeEPnbc9kpIAgqVq10I=w544-h544-p-l90-rj",
                browseId = "UCZhtK40axOw7MGLTfwQ1yVA"
            ),
            Artist(
                id = "unprocessed",
                name = "Unprocessed",
                subtitle = "Modern Progressive Metal",
                thumbnailUrl = "https://lh3.googleusercontent.com/djPOSMCgU-Qnx1VJnVHcfy9BqYNfhgAtzIVBEoeGIoch8xm0MI5lYbh6Zr9UBS3-nWugnTz-r4o4xYo=w544-h544-p-l90-rj",
                browseId = "UCeVxlm-6OLIxVCI4IUwKbDQ"
            ),
            Artist(
                id = "animals_as_leaders",
                name = "Animals as Leaders",
                subtitle = "Instrumental Djent / Jazz Fusion",
                thumbnailUrl = "https://lh3.googleusercontent.com/pi60YOpqEzVtsnOqjAeur_OUhfJ__ZNrxHOcaMiAarFew29kawbRuWVFotZ-1OqOEmOv2l1HmnRq8g=w544-h544-p-l90-rj",
                browseId = "UCh8E95ps6PJjgdS5XKzDEfg"
            ),
            Artist(
                id = "syncatto",
                name = "Syncatto",
                subtitle = "Flamenco Fusion / Prog Rock",
                thumbnailUrl = "https://yt3.googleusercontent.com/gE_48RfhPtSxPtci1E-Ln96T0BwZUCx-cTeZ7ChPMXnOdvpRs9Pj_ogw2JzUce35eTx0gAgw9q_CS1Q6=w544-h544-l90-rj",
                browseId = "UCs6hz1aQNlSBwAkxEGhx2-g"
            ),
            Artist(
                id = "sleep_token",
                name = "Sleep Token",
                subtitle = "Alternative Metal / Post-Rock",
                thumbnailUrl = "https://yt3.googleusercontent.com/xgIQtqQHmx9_KgfZW9Px0JFJsRAbV9ZO0r424yxAUgqyH1RTlD_xPfLZE-BZGjcrfaytG8vteRU=w544-h544-l90-rj",
                browseId = "UCjS9WiKfJgltFPDecfIHtDg"
            ),
            Artist(
                id = "bad_omens",
                name = "Bad Omens",
                subtitle = "Metalcore / Alternative Rock",
                thumbnailUrl = "https://lh3.googleusercontent.com/ls0eOZYTrMDaS44I6JU1Axd2iC8qiPj0YUw7T6IFnXrY_sAL8LuwAvnC_TDnwG_qP19dVjUe8ns2YA=w544-h544-p-l90-rj",
                browseId = "UCSvdCVniqK4gto1-Kg04Dmg"
            ),
            Artist(
                id = "guns_and_roses",
                name = "Guns and Roses",
                subtitle = "Hard Rock Classics",
                thumbnailUrl = "https://lh3.googleusercontent.com/vLoywVkkAeb-JQsJsURx1HCP4ihEnFtzI8RXxCkc5r3_q2Z-demzHSjzrOFB9T5_46Tm6kxXPfbJlAo=w544-h544-p-l90-rj",
                browseId = "UCSLbbBoUqpin6BE34whSOvA"
            ),
            Artist(
                id = "ac_dc",
                name = "AC/DC",
                subtitle = "Hard Rock / Heavy Metal",
                thumbnailUrl = "https://lh3.googleusercontent.com/IlNp_o9GKakp7qtaDAKaDxpW29qtP8sjqQXPcBQ9uAdOUU3AnJdB85xLRiYIGT3FlCmobm6oiMQX4GU=w544-h544-p-l90-rj",
                browseId = "UCVm4YdI3hobkwsHTTOMVJKg"
            ),
            Artist(
                id = "intervals",
                name = "Intervals",
                subtitle = "Progressive Instrumental Rock",
                thumbnailUrl = "https://lh3.googleusercontent.com/jvPd_D41-AQJYCf0FjtImAtU2sqq5l7Z2apiwjvqo84IuWE23fS6dDDyxhar9XEfpJuk352BfIIhVyM=w544-h544-p-l90-rj",
                browseId = "UCnMq5nACWDzdJAf1cn_dmfQ"
            ),
            Artist(
                id = "plini",
                name = "Plini",
                subtitle = "Progressive Rock / Ambient Fusion",
                thumbnailUrl = "https://yt3.googleusercontent.com/ALsRfwBVjF6GH0jAxOdft40I394oFy51b15BMVm2Usq-_5AG3e8eIEFothOg1z9v--SFQejU=w544-h544-l90-rj",
                browseId = "UCHHr_xQWzwLBYDQS-i_UoLQ"
            ),
            Artist(
                id = "chon",
                name = "CHON",
                subtitle = "Math Rock / Progressive Instrumental",
                thumbnailUrl = "https://yt3.ggpht.com/ytc/AIdro_ly3O9l85XHBrTj8qqkxDFDvcPVucKmcKs8bhjxbtM=w544-h544-l90-rj",
                browseId = "UC1KEavl3odS1A1BRh7tqgQg"
            ),
            Artist(
                id = "ichika_nito",
                name = "Ichika Nito",
                subtitle = "Fingerstyle & Prog Guitar",
                thumbnailUrl = "https://lh3.googleusercontent.com/694ULRnr7zFTgqkvbQ-1iIfZmEoJgstnC_B9GR3ZiaLnsJuvxbkasucQi1Iy2RX_GuMnbrGCOg4vkk4=w544-h544-p-l90-rj",
                browseId = "UCdE7j7GnH57x20N2A3otvgw"
            ),
            Artist(
                id = "linkin_park",
                name = "Linkin Park",
                subtitle = "Nu-Metal / Alternative Rock",
                thumbnailUrl = "https://lh3.googleusercontent.com/uE72emEZFH3TVtCZoIFYKmnf7vsb42RYQxb4X-lonyqPQuS_mLtKpLfBQ5JdHwUijfQo06BtSB7LoQ=w544-h544-p-l90-rj",
                browseId = "UCxgN32UVVztKAQd2HkXzBtw"
            )
        )
    }
}
