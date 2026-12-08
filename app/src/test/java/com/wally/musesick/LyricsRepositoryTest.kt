package com.wally.musesick

import com.wally.musesick.repository.LyricsRepository
import com.wally.musesick.repository.LyricsResult
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.nio.charset.StandardCharsets
import java.util.Base64

class LyricsRepositoryTest {

    private val repository = LyricsRepository()

    @Test
    fun testCleanTrackTitle_removesSuffixes() {
        assertEquals("Blinding Lights", repository.cleanTrackTitle("Blinding Lights (Official Video)"))
        assertEquals("Starboy", repository.cleanTrackTitle("Starboy [Official Audio]"))
        assertEquals("Save Your Tears", repository.cleanTrackTitle("Save Your Tears (Official Music Video)"))
        assertEquals("In Your Eyes", repository.cleanTrackTitle("In Your Eyes (Lyric Video)"))
        assertEquals("After Hours", repository.cleanTrackTitle("After Hours (Audio)"))
        assertEquals("Faith", repository.cleanTrackTitle("Faith (Visualizer)"))
        assertEquals("Yesterday", repository.cleanTrackTitle("Yesterday (Remastered 2009)"))
        assertEquals("Levitating", repository.cleanTrackTitle("Levitating (feat. DaBaby)"))
        assertEquals("Levitating", repository.cleanTrackTitle("Levitating [feat. DaBaby]"))
    }

    @Test
    fun testCleanArtistName_removesTopic() {
        assertEquals("The Weeknd", repository.cleanArtistName("The Weeknd - Topic"))
        assertEquals("Dua Lipa", repository.cleanArtistName("Dua Lipa"))
    }

    @Test
    fun testParseBetterLyricsJson_extractsSyncedLines() {
        val json = JSONObject().put(
            "ttml",
            """<tt><body><div><p begin="10.500" end="12.000"><span>Hello</span> <span>world</span></p></div></body></tt>"""
        )
        val result = repository.parseBetterLyricsJson(json)
        assertNotNull(result)
        assertEquals("BetterLyrics", result!!.source)
        assertEquals(1, result.lyrics.size)
        assertEquals(10_500L, result.lyrics[0].time)
        assertEquals("Hello world", result.lyrics[0].text)
    }

    @Test
    fun testParseKuGouDownloadJson_decodesBase64Lrc() {
        val lrc = "[00:12.50]First line\n[00:15.00]Second line"
        val encoded = Base64.getEncoder().encodeToString(lrc.toByteArray(StandardCharsets.UTF_8))
        val json = JSONObject().put("content", encoded)

        val result = repository.parseKuGouDownloadJson(json)
        assertNotNull(result)
        assertEquals("KuGou", result!!.source)
        assertEquals(2, result.lyrics.size)
        assertEquals(12_500L, result.lyrics[0].time)
        assertEquals("First line", result.lyrics[0].text)
    }

    @Test
    fun testPickBestKuGouCandidate_selectsClosestDuration() {
        val candidates = JSONArray()
            .put(JSONObject().put("id", "1").put("duration", 120_000L))
            .put(JSONObject().put("id", "2").put("duration", 200_100L))
            .put(JSONObject().put("id", "3").put("duration", 240_000L))

        val best = repository.pickBestKuGouCandidate(candidates, 200_000L)
        assertNotNull(best)
        assertEquals("2", best!!.getString("id"))
    }

    @Test
    fun testParseLyricsPlusJson_extractsLinesAndProvider() {
        val json = JSONObject()
            .put("provider", "apple")
            .put("instrumental", false)
            .put(
                "lyrics",
                JSONArray()
                    .put(JSONObject().put("startTime", 1500L).put("text", "Line one"))
                    .put(JSONObject().put("startTime", 4500L).put("text", "Line two"))
            )

        val result = repository.parseLyricsPlusJson(json)
        assertTrue(result is LyricsResult.Success)
        val success = result as LyricsResult.Success
        assertEquals("LyricsPlus (apple)", success.source)
        assertEquals(2, success.lyrics.size)
        assertEquals(1500L, success.lyrics[0].time)
        assertEquals("Line one", success.lyrics[0].text)
    }
}

