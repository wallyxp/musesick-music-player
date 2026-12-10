package com.wally.musesick.repository

import com.wally.musesick.model.Artist
import com.wally.musesick.model.AudioFormat
import com.wally.musesick.model.Playlist
import com.wally.musesick.model.Track
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

data class ITunesGenreInfo(
    val genreId: String,
    val genreName: String,
    val artistName: String
)

class ITunesGenreRepository {

    companion object {
        private const val ITUNES_SEARCH_URL = "https://itunes.apple.com/search"
        private const val ITUNES_GENRES_TREE_URL = "https://itunes.apple.com/WebObjects/MZStoreServices.woa/ws/genres?id=34"
        private const val ITUNES_RSS_TOP_SONGS = "https://itunes.apple.com/us/rss/topsongs/limit=25/genre="
        private val MZSTATIC_SIZE_REGEX = Regex("""/\d+x\d+bb\.[a-zA-Z0-9]+$""")
        private val NON_GENRE_LABELS = setOf(
            "artist", "band", "singer", "musician", "songwriter", "composer",
            "channel", "podcast", "episode", "video", "song", "songs",
            "album", "albums", "playlist", "playlists", "ep", "single",
            "music", "youtube music", "unknown", "unknown artist", "various artists"
        )
        private val NON_GENRE_PATTERNS = listOf(
            "subscribers", "monthly audience", "monthly listener",
            "listeners", "views", "plays", "tracks"
        )

        /**
         * Filters out YouTube Music metadata strings (such as "Artist", "Artist • 4.2M monthly audience",
         * "1.5M subscribers") and returns a clean music genre label or null.
         */
        fun sanitizeGenreLabel(raw: String?): String? {
            val cleaned = raw
                ?.substringBefore("•")
                ?.substringBefore("·")
                ?.trim()
                ?: return null
            if (cleaned.isBlank()) return null
            val lower = cleaned.lowercase()
            if (lower in NON_GENRE_LABELS) return null
            if (NON_GENRE_PATTERNS.any { lower.contains(it) }) return null
            if (lower.all { it.isDigit() || it == '.' || it == ',' || it == 'k' || it == 'm' || it == 'b' || it == ' ' }) {
                return null
            }
            return cleaned
        }

        /**
         * Normalizes a track's artist field (e.g. "Song • Artist • 3:20" or "Artist - Topic")
         * into a clean primary artist name for genre lookup.
         */
        fun normalizePrimaryArtistName(raw: String): String {
            val parts = raw.split("•", "·")
                .map { it.trim() }
                .filter { it.isNotBlank() }
            val candidate = parts.firstOrNull { part ->
                val l = part.lowercase()
                l != "song" && l != "video" && l != "album" && l != "ep" && l != "single" &&
                    !Regex("""^\d+(?::\d+)+$""").matches(l)
            } ?: return ""
            return candidate
                .removeSuffix(" - Topic")
                .substringBefore(" feat.")
                .substringBefore(" ft.")
                .substringBefore(",")
                .trim()
        }
    }

    @Volatile
    private var cachedGenreTreeMap: Map<String, String>? = null

    /**
     * Resolves real genres & subgenres from iTunes Search API for the given favourite artists in parallel.
     */
    suspend fun resolveGenresForArtists(artists: List<Artist>): List<ITunesGenreInfo> = withContext(Dispatchers.IO) {
        if (artists.isEmpty()) return@withContext emptyList()
        val semaphore = Semaphore(4)
        val treeMap = loadGenreTreeNameToIdMap()

        val allResolved = coroutineScope {
            artists.take(10).map { artist ->
                async {
                    semaphore.withPermit {
                        fetchArtistGenres(artist.name, treeMap)
                    }
                }
            }.awaitAll().flatten()
        }

        val deduped = mutableListOf<ITunesGenreInfo>()
        val seenNames = mutableSetOf<String>()
        for (item in allResolved) {
            val norm = item.genreName.trim().lowercase()
            if (norm.isNotBlank() && norm != "music" && seenNames.add(norm)) {
                deduped.add(item)
            }
        }
        deduped
    }

    /**
     * Fetches live iTunes Top Songs RSS chart for a given genreId and converts entries into playable Tracks.
     */
    suspend fun fetchTopSongsPlaylistForGenre(
        genreId: String,
        genreName: String,
        now: Long = System.currentTimeMillis()
    ): Playlist? = withContext(Dispatchers.IO) {
        if (genreId.isBlank() || genreName.isBlank()) return@withContext null
        try {
            val body = httpGet("$ITUNES_RSS_TOP_SONGS$genreId/json", timeoutMs = 6000)
                ?: return@withContext null
            val entries = JSONObject(body)
                .optJSONObject("feed")
                ?.optJSONArray("entry")
                ?: return@withContext null

            val tracks = mutableListOf<Track>()
            val seenTrackKeys = mutableSetOf<String>()
            var bestCoverUrl: String? = null

            for (i in 0 until entries.length()) {
                val obj = entries.optJSONObject(i) ?: continue
                val title = obj.optJSONObject("im:name")?.optString("label", "")?.trim().orEmpty()
                val artist = obj.optJSONObject("im:artist")?.optString("label", "")?.trim().orEmpty()
                if (title.isBlank() || artist.isBlank()) continue

                val key = "${title.lowercase()}|${artist.lowercase()}"
                if (!seenTrackKeys.add(key)) continue

                val images = obj.optJSONArray("im:image")
                val rawImg = if (images != null && images.length() > 0) {
                    images.optJSONObject(images.length() - 1)?.optString("label", "")?.trim()
                } else null
                val hdImg = upgradeMzStaticImage(rawImg)
                if (bestCoverUrl == null && !hdImg.isNullOrBlank()) {
                    bestCoverUrl = hdImg
                }

                val stableId = "itunes_${genreId}_${title.lowercase().hashCode()}_${artist.lowercase().hashCode()}"
                tracks.add(
                    Track(
                        id = stableId,
                        title = title,
                        artist = artist,
                        thumbnailUrl = hdImg,
                        audioFormat = AudioFormat.YOUTUBE
                    )
                )
            }

            if (tracks.size < 4) return@withContext null
            Playlist(
                id = "explore_itunes_$genreId",
                title = "Top $genreName",
                imageUri = bestCoverUrl,
                tracks = tracks,
                createdAt = now
            )
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun fetchArtistGenres(artistName: String, treeMap: Map<String, String>): List<ITunesGenreInfo> {
        val out = mutableListOf<ITunesGenreInfo>()
        try {
            val encoded = URLEncoder.encode(artistName, "UTF-8")

            // 1. Primary artist genre
            val artistJson = httpGet("$ITUNES_SEARCH_URL?term=$encoded&entity=musicArtist&limit=2", timeoutMs = 5000)
            if (artistJson != null) {
                val results = JSONObject(artistJson).optJSONArray("results")
                if (results != null && results.length() > 0) {
                    val first = results.optJSONObject(0)
                    val gName = first?.optString("primaryGenreName", "")?.trim().orEmpty()
                    val gId = first?.optInt("primaryGenreId", 0)?.takeIf { it > 0 }?.toString()
                        ?: treeMap[gName.lowercase()].orEmpty()
                    if (gName.isNotBlank() && gId.isNotBlank()) {
                        out.add(ITunesGenreInfo(genreId = gId, genreName = gName, artistName = artistName))
                    }
                }
            }

            // 2. Album sub-genres (often much more specific, e.g. "Prog-Rock/Art Rock")
            val albumJson = httpGet("$ITUNES_SEARCH_URL?term=$encoded&entity=album&limit=4", timeoutMs = 5000)
            if (albumJson != null) {
                val results = JSONObject(albumJson).optJSONArray("results")
                if (results != null) {
                    for (i in 0 until results.length()) {
                        val obj = results.optJSONObject(i) ?: continue
                        val resArtist = obj.optString("artistName", "")
                        if (!resArtist.contains(artistName, ignoreCase = true) &&
                            !artistName.contains(resArtist, ignoreCase = true)
                        ) continue
                        val gName = obj.optString("primaryGenreName", "").trim()
                        if (gName.isBlank()) continue
                        val gId = treeMap[gName.lowercase()].orEmpty()
                        if (out.none { it.genreName.equals(gName, ignoreCase = true) }) {
                            out.add(ITunesGenreInfo(genreId = gId, genreName = gName, artistName = artistName))
                        }
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return out
    }

    private fun loadGenreTreeNameToIdMap(): Map<String, String> {
        cachedGenreTreeMap?.let { return it }
        return try {
            val body = httpGet(ITUNES_GENRES_TREE_URL, timeoutMs = 6000) ?: return emptyMap()
            val root = JSONObject(body)
            val map = mutableMapOf<String, String>()
            fun walk(obj: JSONObject?) {
                if (obj == null) return
                val keys = obj.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    val node = obj.optJSONObject(key) ?: continue
                    val id = node.optString("id", key)
                    val name = node.optString("name", "")
                    if (name.isNotBlank() && id.isNotBlank()) {
                        map[name.trim().lowercase()] = id
                    }
                    walk(node.optJSONObject("subgenres"))
                }
            }
            walk(root)
            cachedGenreTreeMap = map
            map
        } catch (_: Exception) {
            emptyMap()
        }
    }

    private fun upgradeMzStaticImage(url: String?): String? {
        if (url.isNullOrBlank()) return null
        return MZSTATIC_SIZE_REGEX.replace(url, "/800x800bb.jpg")
    }

    /**
     * Fetches a lightweight 200x200 album artwork URL for a genre/browse search query.
     */
    suspend fun fetchCompactArtworkForQuery(query: String): String? = withContext(Dispatchers.IO) {
        if (query.isBlank()) return@withContext null
        try {
            val encoded = URLEncoder.encode(query, "UTF-8")
            val body = httpGet("$ITUNES_SEARCH_URL?term=$encoded&entity=song&limit=1", timeoutMs = 4500)
                ?: return@withContext null
            val first = JSONObject(body).optJSONArray("results")?.optJSONObject(0)
                ?: return@withContext null
            val raw = first.optString("artworkUrl100", "").trim()
            if (raw.isBlank()) null
            else MZSTATIC_SIZE_REGEX.replace(raw, "/200x200bb.jpg")
        } catch (_: Exception) {
            null
        }
    }

    /**
     * Resolves a single real primary genre for an artist name via the iTunes Search API.
     */
    suspend fun fetchArtistPrimaryGenre(artistName: String): String? = withContext(Dispatchers.IO) {
        val cleanName = normalizePrimaryArtistName(artistName)
        if (cleanName.isBlank() || cleanName.equals("Unknown Artist", ignoreCase = true)) {
            return@withContext null
        }
        try {
            val encoded = URLEncoder.encode(cleanName, "UTF-8")
            val artistJson = httpGet("$ITUNES_SEARCH_URL?term=$encoded&entity=musicArtist&limit=3", timeoutMs = 4500)
            if (artistJson != null) {
                val results = JSONObject(artistJson).optJSONArray("results")
                if (results != null && results.length() > 0) {
                    var bestGenre: String? = null
                    for (i in 0 until results.length()) {
                        val obj = results.optJSONObject(i) ?: continue
                        val resName = obj.optString("artistName", "")
                        val candidateGenre = sanitizeGenreLabel(obj.optString("primaryGenreName", ""))
                        if (candidateGenre != null) {
                            if (resName.equals(cleanName, ignoreCase = true)) {
                                return@withContext candidateGenre
                            }
                            if (bestGenre == null) bestGenre = candidateGenre
                        }
                    }
                    if (bestGenre != null) return@withContext bestGenre
                }
            }
            // Fallback: check song result if musicArtist returned generic "Music" or empty
            val songJson = httpGet("$ITUNES_SEARCH_URL?term=$encoded&entity=song&limit=2", timeoutMs = 4500)
            if (songJson != null) {
                val results = JSONObject(songJson).optJSONArray("results")
                if (results != null) {
                    for (i in 0 until results.length()) {
                        val obj = results.optJSONObject(i) ?: continue
                        val candidate = sanitizeGenreLabel(obj.optString("primaryGenreName", ""))
                        if (candidate != null) return@withContext candidate
                    }
                }
            }
        } catch (_: Exception) {
        }
        null
    }

    /**
     * Looks up a track's album/collection name via the iTunes Search API.
     */
    suspend fun fetchTrackAlbumName(title: String, artistName: String): String? = withContext(Dispatchers.IO) {
        val cleanTitle = title.replace(Regex("""\s*[\(\[](?:feat\.?|ft\.?|official.*?|lyric.*?|audio|video)[\)\]]""", RegexOption.IGNORE_CASE), "").trim()
        val cleanArtist = normalizePrimaryArtistName(artistName)
        if (cleanTitle.isBlank()) return@withContext null
        try {
            val query = if (cleanArtist.isNotBlank() && !cleanArtist.equals("Unknown Artist", ignoreCase = true)) {
                "$cleanTitle $cleanArtist"
            } else cleanTitle
            val encoded = URLEncoder.encode(query, "UTF-8")
            val body = httpGet("$ITUNES_SEARCH_URL?term=$encoded&entity=song&limit=2", timeoutMs = 4500)
                ?: return@withContext null
            val first = JSONObject(body).optJSONArray("results")?.optJSONObject(0)
                ?: return@withContext null
            val collection = first.optString("collectionName", "").trim()
            if (collection.isBlank()) null else collection
        } catch (_: Exception) {
            null
        }
    }

    private fun httpGet(urlString: String, timeoutMs: Int): String? {
        var conn: HttpURLConnection? = null
        return try {
            conn = (URL(urlString).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = timeoutMs
                readTimeout = timeoutMs
                instanceFollowRedirects = true
                setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36")
            }
            if (conn.responseCode in 200..299) {
                conn.inputStream.bufferedReader().use { it.readText() }
            } else {
                null
            }
        } catch (_: Exception) {
            null
        } finally {
            conn?.disconnect()
        }
    }
}
