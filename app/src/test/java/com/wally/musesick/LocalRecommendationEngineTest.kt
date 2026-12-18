package com.wally.musesick

import com.wally.musesick.model.Artist
import com.wally.musesick.model.AudioFormat
import com.wally.musesick.model.Track
import com.wally.musesick.repository.LocalRecommendationEngine
import com.wally.musesick.repository.PlaySessionRecord
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class LocalRecommendationEngineTest {

    private val engine = LocalRecommendationEngine()
    private val now = 1_735_000_000_000L

    private fun track(id: String, artist: String) = Track(
        id = id,
        title = "Song $id",
        artist = artist,
        durationMs = 180_000L,
        thumbnailUrl = null,
        audioFormat = AudioFormat.YOUTUBE
    )

    @Test
    fun timeDecayAndSkipPenaltyPreferCompletedRecentArtists() {
        val sessions = listOf(
            // Recent completed plays for Artist A
            PlaySessionRecord("1", "Song 1", "Artist A", 180_000L, null, 175_000L, 1, now - 3_600_000L),
            PlaySessionRecord("2", "Song 2", "Artist A", 180_000L, null, 170_000L, 1, now - 1_800_000L),
            // Frequent early skips for Artist B
            PlaySessionRecord("3", "Song 3", "Artist B", 180_000L, null, 5_000L, 1, now - 2_000_000L),
            PlaySessionRecord("4", "Song 4", "Artist B", 180_000L, null, 4_000L, 1, now - 1_000_000L),
            // Stale 60-day-old play for Artist C
            PlaySessionRecord("5", "Song 5", "Artist C", 180_000L, null, 180_000L, 1, now - 60L * 86_400_000L)
        )
        val profile = engine.buildTasteProfile(
            sessions = sessions,
            records = emptyList(),
            favoriteArtists = emptyList(),
            lovedTracks = emptyList(),
            artistGenreMap = emptyMap(),
            nowMs = now
        )

        val scoreA = profile.artistScores["artist a"] ?: 0.0
        val scoreB = profile.artistScores["artist b"] ?: 0.0
        val scoreC = profile.artistScores["artist c"] ?: 0.0

        assertTrue("Expected completed recent Artist A ($scoreA) > stale Artist C ($scoreC)", scoreA > scoreC)
        assertTrue("Expected Artist C ($scoreC) > heavily skipped Artist B ($scoreB)", scoreC > scoreB)
    }

    @Test
    fun mmrPreventsBackToBackArtistClustering() {
        val profile = engine.buildTasteProfile(
            sessions = listOf(
                PlaySessionRecord("1", "S1", "Alpha", 180_000L, null, 180_000L, 1, now - 10_000L),
                PlaySessionRecord("2", "S2", "Beta", 180_000L, null, 180_000L, 1, now - 5_000L)
            ),
            records = emptyList(),
            favoriteArtists = listOf(Artist("a", "Alpha", null)),
            lovedTracks = emptyList(),
            artistGenreMap = mapOf("Alpha" to "Rock", "Beta" to "Metal"),
            nowMs = now
        )

        val candidates = listOf(
            track("a1", "Alpha"),
            track("a2", "Alpha"),
            track("a3", "Alpha"),
            track("b1", "Beta"),
            track("g1", "Gamma")
        )

        val ranked = engine.rankTracksWithMmr(
            candidates = candidates,
            profile = profile,
            artistGenreMap = mapOf("Alpha" to "Rock", "Beta" to "Metal", "Gamma" to "Indie"),
            random = Random(42)
        )

        assertEquals(5, ranked.size)
        // First two picks should not both be Alpha due to MMR artist diversity penalty
        assertNotEquals(ranked[0].artist, ranked[1].artist)
    }
}
