package com.wally.musesick.repository

import android.content.Context
import com.wally.musesick.model.Album
import com.wally.musesick.model.Artist
import com.wally.musesick.model.AudioFormat
import com.wally.musesick.model.Playlist
import com.wally.musesick.model.RecentSearchItem
import com.wally.musesick.model.RecentSearchType
import com.wally.musesick.model.Track
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

class SearchHistoryRepository(private val context: Context) {

    private val searchHistoryV2File: File
        get() = File(context.filesDir, "recent_searches_v2.json")

    private val legacyHistoryFile: File
        get() = File(context.filesDir, "recent_searches.json")

    private val mutex = Mutex()
    private val maxHistorySize = 20

    suspend fun getRecentSearches(): List<RecentSearchItem> = withContext(Dispatchers.IO) {
        mutex.withLock {
            loadInternal()
        }
    }

    suspend fun addItem(item: RecentSearchItem): List<RecentSearchItem> = withContext(Dispatchers.IO) {
        if (item.title.isBlank()) {
            return@withContext mutex.withLock { loadInternal() }
        }
        mutex.withLock {
            val current = loadInternal().toMutableList()
            current.removeAll { it.key.equals(item.key, ignoreCase = true) }
            current.add(0, item)
            val result = if (current.size > maxHistorySize) current.take(maxHistorySize) else current
            saveInternal(result)
            result
        }
    }

    suspend fun addQuery(query: String): List<RecentSearchItem> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return getRecentSearches()
        return addItem(
            RecentSearchItem(
                key = "QUERY_${trimmed.lowercase()}",
                type = RecentSearchType.QUERY,
                title = trimmed
            )
        )
    }

    suspend fun removeItem(key: String): List<RecentSearchItem> = withContext(Dispatchers.IO) {
        mutex.withLock {
            val current = loadInternal().filterNot { it.key.equals(key, ignoreCase = true) }
            saveInternal(current)
            current
        }
    }

    suspend fun clearAll(): List<RecentSearchItem> = withContext(Dispatchers.IO) {
        mutex.withLock {
            try {
                if (searchHistoryV2File.exists()) searchHistoryV2File.delete()
                if (legacyHistoryFile.exists()) legacyHistoryFile.delete()
            } catch (e: Exception) {
                e.printStackTrace()
            }
            emptyList()
        }
    }

    private fun loadInternal(): List<RecentSearchItem> {
        if (searchHistoryV2File.exists()) {
            return try {
                val array = JSONArray(searchHistoryV2File.readText())
                val list = mutableListOf<RecentSearchItem>()
                for (i in 0 until array.length()) {
                    val obj = array.optJSONObject(i) ?: continue
                    parseItem(obj)?.let { list.add(it) }
                }
                list
            } catch (e: Exception) {
                e.printStackTrace()
                emptyList()
            }
        }

        // Migrate legacy plain-text query history once if present
        if (legacyHistoryFile.exists()) {
            return try {
                val array = JSONArray(legacyHistoryFile.readText())
                val migrated = mutableListOf<RecentSearchItem>()
                for (i in 0 until array.length()) {
                    val q = array.optString(i, "").trim()
                    if (q.isNotBlank()) {
                        migrated.add(
                            RecentSearchItem(
                                key = "QUERY_${q.lowercase()}",
                                type = RecentSearchType.QUERY,
                                title = q
                            )
                        )
                    }
                }
                if (migrated.isNotEmpty()) {
                    saveInternal(migrated.take(maxHistorySize))
                }
                migrated.take(maxHistorySize)
            } catch (e: Exception) {
                e.printStackTrace()
                emptyList()
            }
        }

        return emptyList()
    }

    private fun saveInternal(items: List<RecentSearchItem>) {
        try {
            val array = JSONArray()
            for (item in items) {
                array.put(serializeItem(item))
            }
            searchHistoryV2File.writeText(array.toString(2))
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun serializeItem(item: RecentSearchItem): JSONObject {
        return JSONObject().apply {
            put("key", item.key)
            put("type", item.type.name)
            put("title", item.title)
            put("subtitle", item.subtitle ?: "")
            put("thumbnailUrl", item.thumbnailUrl ?: "")
            item.artist?.let { a ->
                put("artist", JSONObject().apply {
                    put("id", a.id)
                    put("name", a.name)
                    put("thumbnailUrl", a.thumbnailUrl ?: "")
                    put("subtitle", a.subtitle ?: "")
                    put("browseId", a.browseId ?: "")
                })
            }
            item.album?.let { al ->
                put("album", JSONObject().apply {
                    put("id", al.id)
                    put("title", al.title)
                    put("artist", al.artist)
                    put("thumbnailUrl", al.thumbnailUrl ?: "")
                    put("year", al.year ?: "")
                    put("browseId", al.browseId ?: "")
                })
            }
            item.track?.let { t ->
                put("track", JSONObject().apply {
                    put("id", t.id)
                    put("title", t.title)
                    put("artist", t.artist)
                    put("durationMs", t.durationMs)
                    put("thumbnailUrl", t.thumbnailUrl ?: "")
                    put("audioFormat", t.audioFormat.name)
                })
            }
            item.playlist?.let { p ->
                put("playlist", JSONObject().apply {
                    put("id", p.id)
                    put("title", p.title)
                    put("imageUri", p.imageUri ?: "")
                })
            }
        }
    }

    private fun parseItem(obj: JSONObject): RecentSearchItem? {
        val key = obj.optString("key", "").trim()
        val title = obj.optString("title", "").trim()
        if (key.isEmpty() || title.isEmpty()) return null

        val type = try {
            RecentSearchType.valueOf(obj.optString("type", RecentSearchType.QUERY.name))
        } catch (_: Exception) {
            RecentSearchType.QUERY
        }
        val subtitle = obj.optString("subtitle", "").ifBlank { null }
        val thumb = obj.optString("thumbnailUrl", "").ifBlank { null }

        val artistObj = obj.optJSONObject("artist")
        val artist = artistObj?.let {
            Artist(
                id = it.optString("id"),
                name = it.optString("name"),
                thumbnailUrl = it.optString("thumbnailUrl").ifBlank { null },
                subtitle = it.optString("subtitle").ifBlank { null },
                browseId = it.optString("browseId").ifBlank { null }
            )
        }

        val albumObj = obj.optJSONObject("album")
        val album = albumObj?.let {
            Album(
                id = it.optString("id"),
                title = it.optString("title"),
                artist = it.optString("artist"),
                thumbnailUrl = it.optString("thumbnailUrl").ifBlank { null },
                year = it.optString("year").ifBlank { null },
                browseId = it.optString("browseId").ifBlank { null }
            )
        }

        val trackObj = obj.optJSONObject("track")
        val track = trackObj?.let {
            Track(
                id = it.optString("id"),
                title = it.optString("title"),
                artist = it.optString("artist"),
                durationMs = it.optLong("durationMs", 0L),
                thumbnailUrl = it.optString("thumbnailUrl").ifBlank { null },
                audioFormat = try {
                    AudioFormat.valueOf(it.optString("audioFormat", AudioFormat.YOUTUBE.name))
                } catch (_: Exception) {
                    AudioFormat.YOUTUBE
                }
            )
        }

        val plObj = obj.optJSONObject("playlist")
        val playlist = plObj?.let {
            Playlist(
                id = it.optString("id"),
                title = it.optString("title"),
                imageUri = it.optString("imageUri").ifBlank { null }
            )
        }

        return RecentSearchItem(
            key = key,
            type = type,
            title = title,
            subtitle = subtitle,
            thumbnailUrl = thumb,
            artist = artist,
            album = album,
            track = track,
            playlist = playlist
        )
    }
}
