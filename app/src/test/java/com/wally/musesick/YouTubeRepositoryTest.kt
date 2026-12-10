package com.wally.musesick

import com.wally.musesick.repository.YouTubeRepository
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class YouTubeRepositoryTest {

    @Test
    fun testExtractPlaylistId_standardYtMusicUrl() {
        val url = "https://music.youtube.com/playlist?list=PL4fGSIzQ845UqYvXw8c-tM8S1vGj3P"
        val id = YouTubeRepository.extractPlaylistId(url)
        assertEquals("PL4fGSIzQ845UqYvXw8c-tM8S1vGj3P", id)
    }

    @Test
    fun testExtractPlaylistId_standardYouTubeUrl() {
        val url = "https://www.youtube.com/playlist?list=PL4fGSIzQ845UqYvXw8c-tM8S1vGj3P"
        val id = YouTubeRepository.extractPlaylistId(url)
        assertEquals("PL4fGSIzQ845UqYvXw8c-tM8S1vGj3P", id)
    }

    @Test
    fun testExtractPlaylistId_watchUrlWithList() {
        val url = "https://www.youtube.com/watch?v=dQw4w9WgXcQ&list=PL4fGSIzQ845UqYvXw8c-tM8S1vGj3P&index=2"
        val id = YouTubeRepository.extractPlaylistId(url)
        assertEquals("PL4fGSIzQ845UqYvXw8c-tM8S1vGj3P", id)
    }

    @Test
    fun testExtractPlaylistId_shortUrlWithList() {
        val url = "https://youtu.be/dQw4w9WgXcQ?list=PL4fGSIzQ845UqYvXw8c-tM8S1vGj3P"
        val id = YouTubeRepository.extractPlaylistId(url)
        assertEquals("PL4fGSIzQ845UqYvXw8c-tM8S1vGj3P", id)
    }

    @Test
    fun testExtractPlaylistId_browseUrl() {
        val url = "https://music.youtube.com/browse/VLPL4fGSIzQ845UqYvXw8c-tM8S1vGj3P"
        val id = YouTubeRepository.extractPlaylistId(url)
        assertEquals("VLPL4fGSIzQ845UqYvXw8c-tM8S1vGj3P", id)
    }

    @Test
    fun testExtractPlaylistId_rawIds() {
        assertEquals("PL4fGSIzQ845UqYvXw8c-tM8S1vGj3P", YouTubeRepository.extractPlaylistId("PL4fGSIzQ845UqYvXw8c-tM8S1vGj3P"))
        assertEquals("OLAK5uy_kXfU5rL9z6X1xY1w5e4", YouTubeRepository.extractPlaylistId("OLAK5uy_kXfU5rL9z6X1xY1w5e4"))
        assertEquals("RDCLAK5uy_kXfU5rL9z6X1xY1w5e4", YouTubeRepository.extractPlaylistId("RDCLAK5uy_kXfU5rL9z6X1xY1w5e4"))
    }

    @Test
    fun testExtractPlaylistId_invalidInputs() {
        assertNull(YouTubeRepository.extractPlaylistId(""))
        assertNull(YouTubeRepository.extractPlaylistId("   "))
        assertNull(YouTubeRepository.extractPlaylistId("invalid"))
    }

    @Test
    fun testScoreVerifiedVideoMatch_rejectsDifferentArtistSameTitle() {
        val score = YouTubeRepository.scoreVerifiedVideoMatch(
            candidateTitle = "Stay (Official Music Video)",
            candidateChannel = "RihannaVEVO",
            expectedTitle = "Stay",
            expectedArtist = "The Kid LAROI & Justin Bieber"
        )
        assertNull("Different artist with identical song name must be rejected", score)
    }

    @Test
    fun testScoreVerifiedVideoMatch_rejectsDifferentSongSameArtist() {
        val score = YouTubeRepository.scoreVerifiedVideoMatch(
            candidateTitle = "Bad Omens - Like A Villain (Official Music Video)",
            candidateChannel = "Sumerian Records",
            expectedTitle = "Just Pretend",
            expectedArtist = "Bad Omens"
        )
        assertNull("Different song by same artist must be rejected", score)
    }

    @Test
    fun testScoreVerifiedVideoMatch_matchesOfficialChannelHandleAndCleanSubtitle() {
        val score = YouTubeRepository.scoreVerifiedVideoMatch(
            candidateTitle = "JUST PRETEND (Official Music Video)",
            candidateChannel = "BadOmensVEVO",
            expectedTitle = "Just Pretend",
            expectedArtist = "Single • Bad Omens • 2023 • 3:24"
        )
        assertNotNull("Should match artist via VEVO channel handle even with noisy subtitle", score)
        assertTrue(score!! >= 50)
    }

    @Test
    fun testScoreVerifiedVideoMatch_rejectsCoversAndShortHandlesFalsePositives() {
        assertNull(
            YouTubeRepository.scoreVerifiedVideoMatch(
                candidateTitle = "V - Fri(end)s Guitar Cover",
                candidateChannel = "GuitarCoversDaily",
                expectedTitle = "Fri(end)s",
                expectedArtist = "V"
            )
        )
        assertFalse(
            YouTubeRepository.isVerifiedTrackMatch(
                candidateTitle = "Video Games (Official Video)",
                candidateArtist = "Lana Del Rey",
                expectedTitle = "Video Games",
                expectedArtist = "V"
            )
        )
    }

    @Test
    fun testCleanArtistQueryPart_stripsYouTubeMetadataNoise() {
        assertEquals(
            "Sleep Token",
            YouTubeRepository.cleanArtistQueryPart("Song • Sleep Token • 3:45")
        )
        assertEquals(
            "Linkin Park",
            YouTubeRepository.cleanArtistQueryPart("Single • Linkin Park • 2024")
        )
        assertEquals(
            "",
            YouTubeRepository.cleanArtistQueryPart("Song")
        )
    }

    @Test
    fun testExtractSongMetadataFromColumns_ignoresSongLabelAndReadsMultiColumnArtist() {
        // Case 1: flexColumns[1] only says "Song", while flexColumns[2] has the artist and album
        val colsMulti = JSONArray(
            """
            [
              {"musicResponsiveListItemFlexColumnRenderer":{"text":{"runs":[{"text":"Playing God"}]}}},
              {"musicResponsiveListItemFlexColumnRenderer":{"text":{"runs":[{"text":"Song"}]}}},
              {"musicResponsiveListItemFlexColumnRenderer":{"text":{"runs":[
                {"text":"Polyphia","navigationEndpoint":{"browseEndpoint":{"browseId":"UC123","browseEndpointContextSupportedConfigs":{"browseEndpointContextMusicConfig":{"pageType":"MUSIC_PAGE_TYPE_ARTIST"}}}}},
                {"text":" • "},
                {"text":"Remember That You Will Die","navigationEndpoint":{"browseEndpoint":{"browseId":"MPREb_123","browseEndpointContextSupportedConfigs":{"browseEndpointContextMusicConfig":{"pageType":"MUSIC_PAGE_TYPE_ALBUM"}}}}}
              ]}}}
            ]
            """.trimIndent()
        )
        val fixedCols = JSONArray(
            """
            [{"musicResponsiveListItemFixedColumnRenderer":{"text":{"runs":[{"text":"3:25"}]}}}]
            """.trimIndent()
        )
        val (artistMulti, durationMulti) = YouTubeRepository.extractSongMetadataFromColumns(
            flexCols = colsMulti,
            fixedCols = fixedCols,
            defaultArtist = "YouTube Music"
        )
        assertEquals("Polyphia", artistMulti)
        assertEquals(205_000L, durationMulti)

        // Case 2: unlinked "Song • Sleep Token • Take Me Back To Eden • 8:20"
        val colsUnlinked = JSONArray(
            """
            [
              {"musicResponsiveListItemFlexColumnRenderer":{"text":{"runs":[{"text":"Take Me Back To Eden"}]}}},
              {"musicResponsiveListItemFlexColumnRenderer":{"text":{"runs":[
                {"text":"Song"},{"text":" • "},{"text":"Sleep Token"},{"text":" • "},{"text":"Take Me Back To Eden"},{"text":" • "},{"text":"8:20"}
              ]}}}
            ]
            """.trimIndent()
        )
        val (artistUnlinked, durationUnlinked) = YouTubeRepository.extractSongMetadataFromColumns(
            flexCols = colsUnlinked,
            defaultArtist = "YouTube Music"
        )
        assertEquals("Sleep Token", artistUnlinked)
        assertEquals(500_000L, durationUnlinked)

        // Case 3: Pure "Song" noise falls back cleanly to defaultArtist and never returns "Song"
        val colsNoiseOnly = JSONArray(
            """
            [
              {"musicResponsiveListItemFlexColumnRenderer":{"text":{"runs":[{"text":"Some Track"}]}}},
              {"musicResponsiveListItemFlexColumnRenderer":{"text":{"runs":[{"text":"Song"}]}}}
            ]
            """.trimIndent()
        )
        val (artistFallback, _) = YouTubeRepository.extractSongMetadataFromColumns(
            flexCols = colsNoiseOnly,
            defaultArtist = "YouTube Music"
        )
        assertEquals("YouTube Music", artistFallback)
    }
}

