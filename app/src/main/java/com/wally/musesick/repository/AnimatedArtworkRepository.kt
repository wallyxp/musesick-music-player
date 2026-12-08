package com.wally.musesick.repository

import android.content.Context
import com.wally.musesick.model.Track
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.concurrent.ConcurrentHashMap

class AnimatedArtworkRepository(private val context: Context) {

    private val cacheFile: File
        get() = File(context.filesDir, "animated_artwork_cache_v1.json")

    private val memoryCache = ConcurrentHashMap<String, CacheEntry>()
    private val cacheMutex = Mutex()
    private val networkSemaphore = Semaphore(3)

    @Volatile
    private var diskLoaded = false

    private data class CacheEntry(
        val url: String?, // null means confirmed absent
        val cachedAtMs: Long
    )

    companion object {
        private const val HIT_TTL_MS = 7L * 24 * 60 * 60 * 1000L
        private const val MISS_TTL_MS = 24L * 60 * 60 * 1000L
        private const val ITUNES_SEARCH_URL = "https://itunes.apple.com/search"
        private const val ARTWORK_SEARCH_URL = "https://artwork.m8tec.top/api/v1/artwork/search"
        private const val ARTWORK_BY_URL = "https://artwork.m8tec.top/api/v1/artwork/url"

        private val M3U8_REGEX = Regex("""https://mvod\.itunes\.apple\.com/[^"\\<>]+\.m3u8[^"\\<>]*""")
        private val BRACKET_NOISE_REGEX = Regex("""\s*[\(\[](?:feat\.?|ft\.?|official.*?|lyric.*?|audio|video|remaster.*?|explicit|clean|deluxe.*?)[\)\]]""", RegexOption.IGNORE_CASE)
    }

    suspend fun getAnimatedArtworkUrl(track: Track): String? = withContext(Dispatchers.IO) {
        if (track.title.isBlank()) return@withContext null
        ensureDiskCacheLoaded()

        val cleanArtist = sanitizeArtist(track.artist)
        val cleanTitle = sanitizeTitle(track.title)
        if (cleanArtist.isBlank() || cleanTitle.isBlank()) return@withContext null

        val key = "${cleanArtist.lowercase()}|${cleanTitle.lowercase()}"
        val now = System.currentTimeMillis()
        memoryCache[key]?.let { existing ->
            val ttl = if (existing.url != null) HIT_TTL_MS else MISS_TTL_MS
            if (now - existing.cachedAtMs < ttl) {
                return@withContext existing.url
            }
        }

        val resolvedUrl = networkSemaphore.withPermit {
            // Double-check cache after waiting on semaphore
            memoryCache[key]?.let { existing ->
                val ttl = if (existing.url != null) HIT_TTL_MS else MISS_TTL_MS
                if (System.currentTimeMillis() - existing.cachedAtMs < ttl) {
                    return@withPermit existing.url
                }
            }
            resolveAnimatedArtworkRemote(cleanArtist, cleanTitle)
        }

        memoryCache[key] = CacheEntry(url = resolvedUrl, cachedAtMs = System.currentTimeMillis())
        persistCache()
        resolvedUrl
    }

    private fun resolveAnimatedArtworkRemote(artist: String, title: String): String? {
        val candidates = findAlbumCandidatesFromItunes(artist, title)
        for (candidate in candidates) {
            val fromSearch = queryArtworkApiBySearch(candidate.artistName, candidate.albumName)
            if (!fromSearch.isNullOrBlank()) return fromSearch

            val cleanAlbum = stripAlbumEditionSuffix(candidate.albumName)
            if (cleanAlbum != candidate.albumName && cleanAlbum.isNotBlank()) {
                val fromCleanSearch = queryArtworkApiBySearch(candidate.artistName, cleanAlbum)
                if (!fromCleanSearch.isNullOrBlank()) return fromCleanSearch
            }

            if (candidate.collectionViewUrl.isNotBlank()) {
                val fromUrl = queryArtworkApiByUrl(candidate.collectionViewUrl)
                if (!fromUrl.isNullOrBlank()) return fromUrl

                val fromHtml = scrapeAppleAlbumHtmlForM3u8(candidate.collectionViewUrl)
                if (!fromHtml.isNullOrBlank()) return fromHtml
            }
        }
        return null
    }

    private data class AlbumCandidate(
        val score: Int,
        val artistName: String,
        val albumName: String,
        val collectionViewUrl: String
    )

    private fun findAlbumCandidatesFromItunes(artist: String, title: String): List<AlbumCandidate> {
        return try {
            val query = URLEncoder.encode("$artist $title", "UTF-8")
            val body = httpGet("$ITUNES_SEARCH_URL?term=$query&entity=song&limit=10", timeoutMs = 6000)
                ?: return emptyList()
            val results = JSONObject(body).optJSONArray("results") ?: return emptyList()

            val primaryArtistLower = artist.lowercase()
            val titleLower = title.lowercase()
            val seenAlbums = mutableSetOf<String>()
            val ranked = mutableListOf<AlbumCandidate>()

            for (i in 0 until results.length()) {
                val obj = results.optJSONObject(i) ?: continue
                val artistName = obj.optString("artistName", "")
                val albumName = obj.optString("collectionName", "")
                val trackName = obj.optString("trackName", "")
                val rawUrl = obj.optString("collectionViewUrl", "").substringBefore("?")
                val trackCount = obj.optInt("trackCount", 0)

                if (albumName.isBlank() || artistName.isBlank()) continue
                val dedupKey = "${artistName.lowercase()}|${albumName.lowercase()}"
                if (dedupKey in seenAlbums) continue
                seenAlbums.add(dedupKey)

                val anLower = artistName.lowercase()
                val alLower = albumName.lowercase()
                val tnLower = trackName.lowercase()

                var score = 0
                if (anLower == primaryArtistLower) score += 12
                else if (anLower.contains(primaryArtistLower) || primaryArtistLower.contains(anLower)) score += 7

                if (tnLower == titleLower) score += 8
                else if (tnLower.contains(titleLower) || titleLower.contains(tnLower)) score += 4

                if (trackCount >= 7) score += 5
                if (alLower.contains(" - single") || alLower.contains(" - ep")) score -= 4
                if (alLower.contains("live") || tnLower.contains("live")) score -= 12
                if (alLower.contains("remix") || tnLower.contains("remix")) score -= 12
                if (alLower.contains("highlights") || alLower.contains("greatest hits") || alLower.contains("best of")) score -= 10
                if (alLower.contains("instrumental") || alLower.contains("karaoke") || alLower.contains("sped up") || alLower.contains("slowed")) score -= 12

                ranked.add(
                    AlbumCandidate(
                        score = score,
                        artistName = artistName,
                        albumName = albumName,
                        collectionViewUrl = rawUrl
                    )
                )
            }
            ranked.sortedByDescending { it.score }.take(3)
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    private fun queryArtworkApiBySearch(artist: String, album: String): String? {
        return try {
            val a = URLEncoder.encode(artist, "UTF-8")
            val al = URLEncoder.encode(album, "UTF-8")
            val body = httpGet("$ARTWORK_SEARCH_URL?artist=$a&album=$al", timeoutMs = 6000) ?: return null
            val json = JSONObject(body)
            val squareUrl = json.optString("url", "").trim()
            val tallUrl = json.optString("url_tall", "").trim()
            squareUrl.takeIf { it.startsWith("https://") && it.contains(".m3u8") }
                ?: tallUrl.takeIf { it.startsWith("https://") && it.contains(".m3u8") }
        } catch (_: Exception) {
            null
        }
    }

    private fun queryArtworkApiByUrl(albumUrl: String): String? {
        return try {
            val encoded = URLEncoder.encode(albumUrl, "UTF-8")
            val body = httpGet("$ARTWORK_BY_URL?url=$encoded", timeoutMs = 6000) ?: return null
            val json = JSONObject(body)
            val squareUrl = json.optString("url", "").trim()
            val tallUrl = json.optString("url_tall", "").trim()
            squareUrl.takeIf { it.startsWith("https://") && it.contains(".m3u8") }
                ?: tallUrl.takeIf { it.startsWith("https://") && it.contains(".m3u8") }
        } catch (_: Exception) {
            null
        }
    }

    private fun scrapeAppleAlbumHtmlForM3u8(albumUrl: String): String? {
        return try {
            val html = httpGet(albumUrl, timeoutMs = 8000) ?: return null
            val matches = M3U8_REGEX.findAll(html).map { it.value }.toList()
            matches.firstOrNull()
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
                setRequestProperty("Accept", "application/json,text/html,*/*")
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

    private fun sanitizeArtist(raw: String): String {
        return raw
            .replace(" - Topic", "", ignoreCase = true)
            .split(",", "&", " feat.", " ft.", " x ", " X ")
            .firstOrNull()
            ?.trim()
            .orEmpty()
    }

    private fun sanitizeTitle(raw: String): String {
        return BRACKET_NOISE_REGEX.replace(raw, "").trim()
    }

    private fun stripAlbumEditionSuffix(album: String): String {
        return album
            .replace(Regex("""\s*[\(\[](?:Deluxe|Explicit|Clean|Expanded|Complete|Special|Anniversary|Alternate World|Collector).*?[\)\]]""", RegexOption.IGNORE_CASE), "")
            .replace(Regex("""\s*-\s*(?:Single|EP)$""", RegexOption.IGNORE_CASE), "")
            .trim()
    }

    private suspend fun ensureDiskCacheLoaded() {
        if (diskLoaded) return
        cacheMutex.withLock {
            if (diskLoaded) return
            try {
                if (cacheFile.exists()) {
                    val root = JSONObject(cacheFile.readText())
                    val keys = root.keys()
                    while (keys.hasNext()) {
                        val k = keys.next()
                        val obj = root.optJSONObject(k) ?: continue
                        val rawUrl = obj.optString("url", "")
                        val ts = obj.optLong("ts", 0L)
                        memoryCache[k] = CacheEntry(
                            url = rawUrl.takeIf { it.isNotBlank() },
                            cachedAtMs = ts
                        )
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
            diskLoaded = true
        }
    }

    private suspend fun persistCache() {
        cacheMutex.withLock {
            try {
                val root = JSONObject()
                memoryCache.entries.take(250).forEach { (k, v) ->
                    root.put(k, JSONObject().apply {
                        put("url", v.url ?: "")
                        put("ts", v.cachedAtMs)
                    })
                }
                cacheFile.writeText(root.toString())
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
