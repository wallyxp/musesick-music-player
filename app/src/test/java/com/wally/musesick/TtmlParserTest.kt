package com.wally.musesick

import com.wally.musesick.util.TtmlParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TtmlParserTest {

    @Test
    fun testParse_wordLevelSpans_combinesLineAndParsesTimestamp() {
        val ttml = """
            <tt xmlns="http://www.w3.org/ns/ttml">
              <body>
                <div>
                  <p begin="27.395" end="28.960"><span begin="27.395" end="27.549">I</span> <span begin="27.549" end="27.740">been</span> <span begin="27.740" end="28.960">tryna call</span></p>
                  <p begin="1:05.500" end="1:08.000">Second line</p>
                </div>
              </body>
            </tt>
        """.trimIndent()

        val lines = TtmlParser.parse(ttml)
        assertEquals(2, lines.size)
        assertEquals(27_395L, lines[0].time)
        assertEquals("I been tryna call", lines[0].text)
        assertEquals(65_500L, lines[1].time)
        assertEquals("Second line", lines[1].text)
    }

    @Test
    fun testParse_emptyOrMalformed_returnsEmptyList() {
        assertTrue(TtmlParser.parse(null).isEmpty())
        assertTrue(TtmlParser.parse("   ").isEmpty())
        assertTrue(TtmlParser.parse("<not-valid-xml").isEmpty())
    }
}
