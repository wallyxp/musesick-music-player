package com.wally.musesick.repository

import android.content.Context
import com.wally.musesick.model.AudioFormat
import com.wally.musesick.model.Track
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

enum class StatsTimeframe(val label: String, val durationMs: Long?) {
    WEEK("7 days", 7L * 24 * 60 * 60 * 1000L),
    MONTH("4 weeks", 28L * 24 * 60 * 60 * 1000L),
    SIX_MONTHS("6 months", 180L * 24 * 60 * 60 * 1000L),
    ALL_TIME("All time", null)
}

data class PlaySessionRecord(
    val trackId: String,
    val title: String,
    val artist: String,
    val durationMs: Long,
    val thumbnailUrl: String?,
    val listenedMs: Long,
    val playCount: Int,
    val timestampMs: Long
)

data class PlayRecord(
    val trackId: String,
    val title: String,
    val artist: String,
    val durationMs: Long,
    val thumbnailUrl: String?,
    val audioFormat: AudioFormat,
    val playCount: Int,
    val lastPlayedAt: Long,
    val totalListenedMs: Long = 0L
)

class PlayCountRepository(private val context: Context) {

    private val playCountsFile: File
        get() = File(context.filesDir, "play_counts.json")

    private val sessionsFile: File
        get() = File(context.filesDir, "play_sessions_v1.json")

    private val mutex = Mutex()
    private val maxStoredSessions = 4000

    suspend fun recordPlay(track: Track): Unit = withContext(Dispatchers.IO) {
        mutex.withLock {
            val records = loadRecordsInternal().toMutableList()
            val index = records.indexOfFirst { it.trackId == track.id }
            val now = System.currentTimeMillis()
            val cleanArtist = track.artist.ifBlank { "Unknown Artist" }

            if (index >= 0) {
                val existing = records[index]
                records[index] = existing.copy(
                    title = track.title,
                    artist = cleanArtist,
                    durationMs = if (track.durationMs > 0) track.durationMs else existing.durationMs,
                    thumbnailUrl = track.thumbnailUrl ?: existing.thumbnailUrl,
                    audioFormat = track.audioFormat,
                    playCount = existing.playCount + 1,
                    lastPlayedAt = now
                )
            } else {
                records.add(
                    PlayRecord(
                        trackId = track.id,
                        title = track.title,
                        artist = cleanArtist,
                        durationMs = track.durationMs,
                        thumbnailUrl = track.thumbnailUrl,
                        audioFormat = track.audioFormat,
                        playCount = 1,
                        lastPlayedAt = now,
                        totalListenedMs = 0L
                    )
                )
            }

            saveRecordsInternal(records)

            // Record timestamped play session event for time-windowed stats
            val sessions = loadSessionsInternal().toMutableList()
            sessions.add(
                PlaySessionRecord(
                    trackId = track.id,
                    title = track.title,
                    artist = cleanArtist,
                    durationMs = track.durationMs,
                    thumbnailUrl = track.thumbnailUrl,
                    listenedMs = 0L,
                    playCount = 1,
                    timestampMs = now
                )
            )
            saveSessionsInternal(if (sessions.size > maxStoredSessions) sessions.takeLast(maxStoredSessions) else sessions)
        }
    }

    suspend fun recordListeningTime(track: Track, deltaMs: Long): Unit = withContext(Dispatchers.IO) {
        if (deltaMs <= 0L) return@withContext
        mutex.withLock {
            val records = loadRecordsInternal().toMutableList()
            val index = records.indexOfFirst { it.trackId == track.id }
            val now = System.currentTimeMillis()
            val cleanArtist = track.artist.ifBlank { "Unknown Artist" }
            if (index >= 0) {
                val existing = records[index]
                records[index] = existing.copy(
                    durationMs = if (track.durationMs > 0) track.durationMs else existing.durationMs,
                    thumbnailUrl = track.thumbnailUrl ?: existing.thumbnailUrl,
                    totalListenedMs = existing.totalListenedMs + deltaMs,
                    lastPlayedAt = now
                )
            } else {
                records.add(
                    PlayRecord(
                        trackId = track.id,
                        title = track.title,
                        artist = cleanArtist,
                        durationMs = track.durationMs,
                        thumbnailUrl = track.thumbnailUrl,
                        audioFormat = track.audioFormat,
                        playCount = 1,
                        lastPlayedAt = now,
                        totalListenedMs = deltaMs
                    )
                )
            }
            saveRecordsInternal(records)

            // Attach listenedMs to the latest session for this track (within same day/2h window), or append a new slice
            val sessions = loadSessionsInternal().toMutableList()
            val lastIdx = sessions.indexOfLast {
                it.trackId == track.id && (now - it.timestampMs) < 2 * 60 * 60 * 1000L
            }
            if (lastIdx >= 0) {
                val last = sessions[lastIdx]
                sessions[lastIdx] = last.copy(
                    listenedMs = last.listenedMs + deltaMs,
                    durationMs = if (track.durationMs > 0) track.durationMs else last.durationMs,
                    thumbnailUrl = track.thumbnailUrl ?: last.thumbnailUrl
                )
            } else {
                sessions.add(
                    PlaySessionRecord(
                        trackId = track.id,
                        title = track.title,
                        artist = cleanArtist,
                        durationMs = track.durationMs,
                        thumbnailUrl = track.thumbnailUrl,
                        listenedMs = deltaMs,
                        playCount = 1,
                        timestampMs = now
                    )
                )
            }
            saveSessionsInternal(if (sessions.size > maxStoredSessions) sessions.takeLast(maxStoredSessions) else sessions)
        }
    }

    suspend fun getAllPlayRecords(): List<PlayRecord> = withContext(Dispatchers.IO) {
        mutex.withLock {
            loadRecordsInternal()
        }
    }

    suspend fun getAllSessions(): List<PlaySessionRecord> = withContext(Dispatchers.IO) {
        mutex.withLock {
            loadSessionsInternal()
        }
    }

    suspend fun getMostPlayedTracks(limit: Int = 30): List<Track> = withContext(Dispatchers.IO) {
        mutex.withLock {
            val records = loadRecordsInternal()
            records
                .sortedWith(compareByDescending<PlayRecord> { it.playCount }.thenByDescending { it.lastPlayedAt })
                .take(limit)
                .map { record ->
                    Track(
                        id = record.trackId,
                        title = record.title,
                        artist = record.artist,
                        durationMs = record.durationMs,
                        thumbnailUrl = record.thumbnailUrl,
                        audioFormat = record.audioFormat
                    )
                }
        }
    }

    suspend fun clearCounts(): Unit = withContext(Dispatchers.IO) {
        mutex.withLock {
            if (playCountsFile.exists()) {
                playCountsFile.delete()
            }
            if (sessionsFile.exists()) {
                sessionsFile.delete()
            }
        }
    }

    private fun loadRecordsInternal(): List<PlayRecord> {
        if (!playCountsFile.exists()) return emptyList()
        return try {
            val content = playCountsFile.readText()
            val array = JSONArray(content)
            val result = mutableListOf<PlayRecord>()
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                result.add(
                    PlayRecord(
                        trackId = obj.getString("trackId"),
                        title = obj.getString("title"),
                        artist = obj.getString("artist"),
                        durationMs = obj.optLong("durationMs", 0L),
                        thumbnailUrl = obj.optString("thumbnailUrl").ifEmpty { null },
                        audioFormat = try {
                            AudioFormat.valueOf(obj.optString("audioFormat", AudioFormat.YOUTUBE.name))
                        } catch (e: Exception) {
                            AudioFormat.YOUTUBE
                        },
                        playCount = obj.optInt("playCount", 1),
                        lastPlayedAt = obj.optLong("lastPlayedAt", 0L),
                        totalListenedMs = obj.optLong("totalListenedMs", 0L)
                    )
                )
            }
            result
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    private fun saveRecordsInternal(records: List<PlayRecord>) {
        try {
            val array = JSONArray()
            for (r in records) {
                val obj = JSONObject().apply {
                    put("trackId", r.trackId)
                    put("title", r.title)
                    put("artist", r.artist)
                    put("durationMs", r.durationMs)
                    put("thumbnailUrl", r.thumbnailUrl ?: "")
                    put("audioFormat", r.audioFormat.name)
                    put("playCount", r.playCount)
                    put("lastPlayedAt", r.lastPlayedAt)
                    put("totalListenedMs", r.totalListenedMs)
                }
                array.put(obj)
            }
            playCountsFile.writeText(array.toString(2))
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun loadSessionsInternal(): List<PlaySessionRecord> {
        if (!sessionsFile.exists()) return emptyList()
        return try {
            val array = JSONArray(sessionsFile.readText())
            val result = mutableListOf<PlaySessionRecord>()
            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: continue
                val trackId = obj.optString("trackId", "")
                if (trackId.isBlank()) continue
                result.add(
                    PlaySessionRecord(
                        trackId = trackId,
                        title = obj.optString("title", ""),
                        artist = obj.optString("artist", ""),
                        durationMs = obj.optLong("durationMs", 0L),
                        thumbnailUrl = obj.optString("thumbnailUrl").ifEmpty { null },
                        listenedMs = obj.optLong("listenedMs", 0L),
                        playCount = obj.optInt("playCount", 1),
                        timestampMs = obj.optLong("timestampMs", 0L)
                    )
                )
            }
            result
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    private fun saveSessionsInternal(sessions: List<PlaySessionRecord>) {
        try {
            val array = JSONArray()
            for (s in sessions) {
                array.put(
                    JSONObject().apply {
                        put("trackId", s.trackId)
                        put("title", s.title)
                        put("artist", s.artist)
                        put("durationMs", s.durationMs)
                        put("thumbnailUrl", s.thumbnailUrl ?: "")
                        put("listenedMs", s.listenedMs)
                        put("playCount", s.playCount)
                        put("timestampMs", s.timestampMs)
                    }
                )
            }
            sessionsFile.writeText(array.toString(2))
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}

