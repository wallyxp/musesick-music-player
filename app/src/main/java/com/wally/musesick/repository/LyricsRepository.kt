package com.wally.musesick.repository

import com.wally.musesick.model.LyricLine
import com.wally.musesick.util.LrcParser
import com.wally.musesick.util.TtmlParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import java.util.Base64
import kotlin.math.abs

sealed class LyricsResult {
    data class Success(
        val lyrics: List<LyricLine>,
        val plainLyrics: String? = null,
        val isInstrumental: Boolean = false,
        val source: String? = null
    ) : LyricsResult()

    object Instrumental : LyricsResult()
    data class NotFound(val reason: String = "Lyrics not available") : LyricsResult()
    data class Error(val message: String) : LyricsResult()
}

/**
 * Multi-provider lyrics repository modeled after BitChord's fallback pipeline:
 * 1. Disk cache (when [cacheDir] is provided)
 * 2. LRCLib (synced LRC, instrumental, or plain fallback)
 * 3. BetterLyrics (Apple Music TTML)
 * 4. KuGou (synced LRC)
 * 5. LyricsPlus (Musixmatch/Spotify/Apple aggregator)
 * 6. Plain unsynced lyrics fallback (if collected from LRCLib)
 */
class LyricsRepository(
    private val cacheDir: File? = null
) {

    companion object {
        private const val LRCLIB_BASE_URL = "https://lrclib.net"
        private const val BETTER_LYRICS_BASE_URL = "https://lyrics-api.boidu.dev"
        private const val KUGOU_SEARCH_URL = "https://krcs.kugou.com/search"
        private const val KUGOU_DOWNLOAD_URL = "https://lyrics.kugou.com/download"
        private const val LYRICS_PLUS_BASE_URL = "https://lyricsplus.binimum.org"
        private const val USER_AGENT = "Musesick/2.0 (https://github.com/wallyxp/musesick-music-player)"
        private const val TIMEOUT_MS = 6000
    }

    /**
     * Fetches synchronized lyrics across multiple providers with disk caching.
     *
     * @param trackName The name/title of the track
     * @param artistName The artist of the track
     * @param durationSeconds Duration of the track in total seconds
     * @param forceRefresh Bypass disk cache when true
     */
    suspend fun fetchLyrics(
        trackName: String,
        artistName: String,
        durationSeconds: Long,
        forceRefresh: Boolean = false
    ): LyricsResult = withContext(Dispatchers.IO) {
        if (trackName.isBlank()) {
            return@withContext LyricsResult.NotFound("Lyrics not available")
        }

        val cleanTitle = cleanTrackTitle(trackName)
        val cleanArtist = cleanArtistName(artistName)

        if (!forceRefresh) {
            readFromCache(cleanTitle, cleanArtist)?.let { return@withContext it }
        }

        var plainFallback: LyricsResult.Success? = null

        // 1. LRCLib (exact -> raw title -> no duration -> search)
        val lrcLibResult = fetchFromLrcLib(trackName, cleanTitle, cleanArtist, durationSeconds)
        when {
            lrcLibResult is LyricsResult.Instrumental -> {
                writeToCache(cleanTitle, cleanArtist, lrcLibResult)
                return@withContext lrcLibResult
            }
            lrcLibResult is LyricsResult.Success -> {
                if (lrcLibResult.source == "LRCLib") {
                    writeToCache(cleanTitle, cleanArtist, lrcLibResult)
                    return@withContext lrcLibResult
                } else {
                    // Unsynced plain lyrics from LRCLib; keep as fallback while trying synced providers
                    plainFallback = lrcLibResult
                }
            }
        }

        // 2. BetterLyrics (TTML)
        fetchFromBetterLyrics(cleanTitle, cleanArtist)?.let { result ->
            writeToCache(cleanTitle, cleanArtist, result)
            return@withContext result
        }

        // 3. KuGou (LRC)
        fetchFromKuGou(cleanTitle, cleanArtist, durationSeconds)?.let { result ->
            writeToCache(cleanTitle, cleanArtist, result)
            return@withContext result
        }

        // 4. LyricsPlus (JSON aggregator)
        fetchFromLyricsPlus(cleanTitle, cleanArtist, durationSeconds)?.let { result ->
            if (result is LyricsResult.Success || result is LyricsResult.Instrumental) {
                writeToCache(cleanTitle, cleanArtist, result)
                return@withContext result
            }
        }

        // 5. Fallback to unsynced plain lyrics if LRCLib had them
        plainFallback?.let {
            writeToCache(cleanTitle, cleanArtist, it)
            return@withContext it
        }

        return@withContext LyricsResult.NotFound("Lyrics not available")
    }

    private fun fetchFromLrcLib(
        rawTitle: String,
        cleanTitle: String,
        cleanArtist: String,
        durationSeconds: Long
    ): LyricsResult? {
        var plainCandidate: LyricsResult.Success? = null

        fun handleResult(res: LyricsResult): LyricsResult? {
            return when (res) {
                is LyricsResult.Instrumental -> res
                is LyricsResult.Success -> {
                    if (res.source == "LRCLib") res
                    else {
                        if (plainCandidate == null) plainCandidate = res
                        null
                    }
                }
                else -> null
            }
        }

        // 1a. Exact query to /api/get with title, artist and duration
        handleResult(requestLrcLibGet(cleanTitle, cleanArtist, durationSeconds))?.let { return it }

        // 1b. Raw trackName if cleanTitle differed
        if (cleanTitle != rawTitle.trim()) {
            handleResult(requestLrcLibGet(rawTitle.trim(), cleanArtist, durationSeconds))?.let { return it }
        }

        // 1c. Without duration restriction (in case YouTube stream duration varies)
        if (durationSeconds > 0) {
            handleResult(requestLrcLibGet(cleanTitle, cleanArtist, 0L))?.let { return it }
        }

        // 1d. Search fallback
        requestLrcLibSearch(cleanTitle, cleanArtist)?.let { res ->
            handleResult(res)?.let { return it }
        }

        return plainCandidate
    }

    private fun requestLrcLibGet(
        trackName: String,
        artistName: String,
        durationSeconds: Long
    ): LyricsResult {
        val encodedTrack = URLEncoder.encode(trackName, "UTF-8")
        val encodedArtist = URLEncoder.encode(artistName, "UTF-8")
        var urlString = "$LRCLIB_BASE_URL/api/get?track_name=$encodedTrack&artist_name=$encodedArtist"
        if (durationSeconds > 0) {
            urlString += "&duration=$durationSeconds"
        }

        val response = httpGet(urlString) ?: return LyricsResult.Error("Network error while fetching lyrics")
        return if (response.first == 200) {
            parseLrcLibJsonObject(JSONObject(response.second))
        } else if (response.first == 404) {
            LyricsResult.NotFound("Lyrics not available")
        } else {
            LyricsResult.Error("Server returned code ${response.first}")
        }
    }

    private fun requestLrcLibSearch(
        trackName: String,
        artistName: String
    ): LyricsResult? {
        return try {
            val encodedTrack = URLEncoder.encode(trackName, "UTF-8")
            val encodedArtist = URLEncoder.encode(artistName, "UTF-8")
            val urlString = "$LRCLIB_BASE_URL/api/search?track_name=$encodedTrack&artist_name=$encodedArtist"

            val response = httpGet(urlString) ?: return null
            if (response.first != 200) return null

            val jsonArray = JSONArray(response.second)
            var plainFallback: LyricsResult.Success? = null
            for (i in 0 until jsonArray.length()) {
                val item = jsonArray.optJSONObject(i) ?: continue
                val result = parseLrcLibJsonObject(item)
                if (result is LyricsResult.Instrumental) return result
                if (result is LyricsResult.Success) {
                    if (result.source == "LRCLib") return result
                    if (plainFallback == null) plainFallback = result
                }
            }
            plainFallback
        } catch (_: Exception) {
            null
        }
    }

    internal fun parseLrcLibJsonObject(json: JSONObject): LyricsResult {
        val isInstrumental = json.optBoolean("instrumental", false)
        if (isInstrumental) {
            return LyricsResult.Instrumental
        }

        val syncedLrc = json.optString("syncedLyrics", "").takeIf { it.isNotBlank() && it != "null" }
        val plainLyrics = json.optString("plainLyrics", "").takeIf { it.isNotBlank() && it != "null" }

        if (!syncedLrc.isNullOrBlank()) {
            val lines = LrcParser.parse(syncedLrc)
            if (lines.isNotEmpty()) {
                return LyricsResult.Success(
                    lyrics = lines,
                    plainLyrics = plainLyrics,
                    isInstrumental = false,
                    source = "LRCLib"
                )
            }
        }

        if (!plainLyrics.isNullOrBlank()) {
            val rawLines = plainLyrics.lines().map { it.trim() }.filter { it.isNotEmpty() }
            if (rawLines.isNotEmpty()) {
                val lines = rawLines.mapIndexed { index, line ->
                    LyricLine(time = index * 3000L, text = line)
                }
                return LyricsResult.Success(
                    lyrics = lines,
                    plainLyrics = plainLyrics,
                    isInstrumental = false,
                    source = "LRCLib (Unsynced)"
                )
            }
        }

        return LyricsResult.NotFound("Lyrics not available")
    }

    private fun fetchFromBetterLyrics(title: String, artist: String): LyricsResult.Success? {
        return try {
            val encodedTitle = URLEncoder.encode(title, "UTF-8")
            val encodedArtist = URLEncoder.encode(artist, "UTF-8")
            val url = "$BETTER_LYRICS_BASE_URL/getLyrics?s=$encodedTitle&a=$encodedArtist"
            val response = httpGet(url) ?: return null
            if (response.first != 200) return null

            parseBetterLyricsJson(JSONObject(response.second))
        } catch (_: Exception) {
            null
        }
    }

    internal fun parseBetterLyricsJson(json: JSONObject): LyricsResult.Success? {
        val ttml = json.optString("ttml", "").takeIf { it.isNotBlank() && it != "null" } ?: return null
        val lines = TtmlParser.parse(ttml)
        if (lines.isEmpty()) return null
        return LyricsResult.Success(
            lyrics = lines,
            plainLyrics = lines.joinToString("\n") { it.text },
            isInstrumental = false,
            source = "BetterLyrics"
        )
    }

    private fun fetchFromKuGou(
        title: String,
        artist: String,
        durationSeconds: Long
    ): LyricsResult.Success? {
        return try {
            val keyword = if (artist.isNotBlank()) "$artist - $title" else title
            val encodedKeyword = URLEncoder.encode(keyword, "UTF-8")
            val durationMs = if (durationSeconds > 0) durationSeconds * 1000L else 0L
            var searchUrl = "$KUGOU_SEARCH_URL?ver=1&man=yes&client=mobi&keyword=$encodedKeyword"
            if (durationMs > 0) {
                searchUrl += "&duration=$durationMs"
            }

            val searchResp = httpGet(searchUrl) ?: return null
            if (searchResp.first != 200) return null

            val searchJson = JSONObject(searchResp.second)
            val candidates = searchJson.optJSONArray("candidates") ?: return null
            if (candidates.length() == 0) return null

            val bestCandidate = pickBestKuGouCandidate(candidates, durationMs) ?: return null
            val id = bestCandidate.optString("id", "")
            val accessKey = bestCandidate.optString("accesskey", "")
            if (id.isBlank() || accessKey.isBlank()) return null

            val downloadUrl = "$KUGOU_DOWNLOAD_URL?ver=1&client=pc&id=$id&accesskey=$accessKey&fmt=lrc&charset=utf8"
            val downloadResp = httpGet(downloadUrl) ?: return null
            if (downloadResp.first != 200) return null

            parseKuGouDownloadJson(JSONObject(downloadResp.second))
        } catch (_: Exception) {
            null
        }
    }

    internal fun pickBestKuGouCandidate(candidates: JSONArray, targetDurationMs: Long): JSONObject? {
        if (candidates.length() == 0) return null
        if (targetDurationMs <= 0L) return candidates.optJSONObject(0)

        var best: JSONObject? = null
        var bestDiff = Long.MAX_VALUE
        for (i in 0 until candidates.length()) {
            val candidate = candidates.optJSONObject(i) ?: continue
            val candDuration = candidate.optLong("duration", -1L)
            if (candDuration <= 0L) {
                if (best == null) best = candidate
                continue
            }
            val diff = abs(candDuration - targetDurationMs)
            if (diff < bestDiff) {
                bestDiff = diff
                best = candidate
            }
        }
        return best ?: candidates.optJSONObject(0)
    }

    internal fun parseKuGouDownloadJson(json: JSONObject): LyricsResult.Success? {
        val encodedContent = json.optString("content", "").takeIf { it.isNotBlank() && it != "null" } ?: return null
        val decodedLrc = try {
            String(Base64.getDecoder().decode(encodedContent), StandardCharsets.UTF_8)
        } catch (_: Exception) {
            return null
        }
        val lines = LrcParser.parse(decodedLrc)
        if (lines.isEmpty()) return null
        return LyricsResult.Success(
            lyrics = lines,
            plainLyrics = lines.joinToString("\n") { it.text },
            isInstrumental = false,
            source = "KuGou"
        )
    }

    private fun fetchFromLyricsPlus(
        title: String,
        artist: String,
        durationSeconds: Long
    ): LyricsResult? {
        return try {
            val encodedTitle = URLEncoder.encode(title, "UTF-8")
            val encodedArtist = URLEncoder.encode(artist, "UTF-8")
            var url = "$LYRICS_PLUS_BASE_URL/v2/lyrics/get?title=$encodedTitle&artist=$encodedArtist&source=apple,lyricsplus,musixmatch,spotify"
            if (durationSeconds > 0) {
                url += "&duration=$durationSeconds"
            }

            val response = httpGet(url) ?: return null
            if (response.first != 200) return null

            parseLyricsPlusJson(JSONObject(response.second))
        } catch (_: Exception) {
            null
        }
    }

    internal fun parseLyricsPlusJson(json: JSONObject): LyricsResult? {
        if (json.optBoolean("error", false)) return null
        if (json.optBoolean("instrumental", false)) {
            return LyricsResult.Instrumental
        }

        val lyricsArray = json.optJSONArray("lyrics") ?: return null
        val lines = mutableListOf<LyricLine>()
        for (i in 0 until lyricsArray.length()) {
            val item = lyricsArray.optJSONObject(i) ?: continue
            val startTime = item.optLong("startTime", -1L)
            val text = item.optString("text", "").trim()
            if (startTime >= 0L && text.isNotEmpty()) {
                lines.add(LyricLine(time = startTime, text = text))
            }
        }
        if (lines.isEmpty()) return null

        val provider = json.optString("provider", "").takeIf { it.isNotBlank() }
        val sourceLabel = if (provider != null) "LyricsPlus ($provider)" else "LyricsPlus"
        return LyricsResult.Success(
            lyrics = lines.sortedBy { it.time },
            plainLyrics = lines.joinToString("\n") { it.text },
            isInstrumental = false,
            source = sourceLabel
        )
    }

    private fun httpGet(urlString: String): Pair<Int, String>? {
        return try {
            val connection = (URL(urlString).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                setRequestProperty("User-Agent", USER_AGENT)
                setRequestProperty("Accept", "application/json")
                connectTimeout = TIMEOUT_MS
                readTimeout = TIMEOUT_MS
            }
            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val body = stream?.bufferedReader()?.use(BufferedReader::readText).orEmpty()
            code to body
        } catch (_: Exception) {
            null
        }
    }

    private fun cacheFileFor(cleanTitle: String, cleanArtist: String): File? {
        val dir = cacheDir ?: return null
        if (!dir.exists()) dir.mkdirs()
        val key = "${cleanArtist.lowercase()}|${cleanTitle.lowercase()}"
        val digest = MessageDigest.getInstance("SHA-256").digest(key.toByteArray(StandardCharsets.UTF_8))
        val hex = digest.joinToString("") { "%02x".format(it) }.take(32)
        return File(dir, "$hex.json")
    }

    private fun readFromCache(cleanTitle: String, cleanArtist: String): LyricsResult? {
        val file = cacheFileFor(cleanTitle, cleanArtist) ?: return null
        if (!file.exists()) return null
        return try {
            val json = JSONObject(file.readText(StandardCharsets.UTF_8))
            if (json.optBoolean("instrumental", false)) {
                return LyricsResult.Instrumental
            }
            val linesArray = json.optJSONArray("lines") ?: return null
            val lines = mutableListOf<LyricLine>()
            for (i in 0 until linesArray.length()) {
                val obj = linesArray.optJSONObject(i) ?: continue
                val time = obj.optLong("time", -1L)
                val text = obj.optString("text", "")
                if (time >= 0L && text.isNotEmpty()) {
                    lines.add(LyricLine(time = time, text = text))
                }
            }
            if (lines.isEmpty()) return null
            val plain = json.optString("plainLyrics", "").takeIf { it.isNotBlank() }
            val source = json.optString("source", "").takeIf { it.isNotBlank() }
            LyricsResult.Success(
                lyrics = lines,
                plainLyrics = plain,
                isInstrumental = false,
                source = source
            )
        } catch (_: Exception) {
            null
        }
    }

    private fun writeToCache(cleanTitle: String, cleanArtist: String, result: LyricsResult) {
        val file = cacheFileFor(cleanTitle, cleanArtist) ?: return
        try {
            val json = JSONObject()
            when (result) {
                is LyricsResult.Instrumental -> {
                    json.put("instrumental", true)
                }
                is LyricsResult.Success -> {
                    json.put("instrumental", false)
                    result.source?.let { json.put("source", it) }
                    result.plainLyrics?.let { json.put("plainLyrics", it) }
                    val linesArray = JSONArray()
                    for (line in result.lyrics) {
                        linesArray.put(JSONObject().apply {
                            put("time", line.time)
                            put("text", line.text)
                        })
                    }
                    json.put("lines", linesArray)
                }
                else -> return
            }
            file.writeText(json.toString(), StandardCharsets.UTF_8)
        } catch (_: Exception) {
            // Ignore cache write errors
        }
    }

    /**
     * Cleans metadata noise from YouTube Music titles, e.g. "(Official Audio)", "[Lyric Video]".
     */
    fun cleanTrackTitle(title: String): String {
        return title
            .replace(Regex("""(?i)\s*[\(\[](?:official\s*(?:music\s*)?(?:video|audio|visualizer)?|lyric\s*video|music\s*video|audio|lyrics?|visualizer|remastered(?:\s*\d{4})?)[\)\]]"""), "")
            .replace(Regex("""(?i)\s*[\(\[](?:feat|ft)\..*?[\)\]]"""), "")
            .trim()
    }

    /**
     * Cleans artist names (e.g. removes " - Topic" from YouTube generated artist channels).
     */
    fun cleanArtistName(artist: String): String {
        return artist
            .replace(Regex("""(?i)\s*-\s*Topic\s*$"""), "")
            .trim()
    }
}
