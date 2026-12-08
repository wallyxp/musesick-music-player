package com.wally.musesick.util

import com.wally.musesick.model.LyricLine
import org.w3c.dom.Element
import org.w3c.dom.Node
import org.xml.sax.InputSource
import java.io.StringReader
import javax.xml.parsers.DocumentBuilderFactory

/**
 * Parses Apple Music / BetterLyrics TTML XML documents into a sorted list of [LyricLine].
 *
 * Extracts `<p begin="..." ...>` elements and concatenates all descendant text nodes
 * (such as word-level `<span>` elements) into each line's text.
 */
object TtmlParser {

    /**
     * Parses a TTML XML string into a sorted list of [LyricLine] objects.
     */
    fun parse(ttmlContent: String?): List<LyricLine> {
        if (ttmlContent.isNullOrBlank()) return emptyList()

        return try {
            val factory = DocumentBuilderFactory.newInstance().apply {
                isNamespaceAware = false
                setFeature("http://apache.org/xml/features/disallow-doctype-decl", true)
            }
            val builder = factory.newDocumentBuilder()
            val document = builder.parse(InputSource(StringReader(ttmlContent)))
            val paragraphs = document.getElementsByTagName("p")

            val lines = mutableListOf<LyricLine>()
            for (i in 0 until paragraphs.length) {
                val node = paragraphs.item(i) as? Element ?: continue
                val beginAttr = node.getAttribute("begin").trim()
                if (beginAttr.isEmpty()) continue

                val timeMs = parseTtmlTimestamp(beginAttr) ?: continue
                val text = extractText(node).replace(Regex("""\s+"""), " ").trim()
                if (text.isEmpty()) continue

                lines.add(LyricLine(time = timeMs, text = text))
            }

            lines.sortedBy { it.time }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun extractText(node: Node): String {
        if (node.nodeType == Node.TEXT_NODE || node.nodeType == Node.CDATA_SECTION_NODE) {
            return node.nodeValue.orEmpty()
        }
        val sb = StringBuilder()
        val children = node.childNodes
        for (i in 0 until children.length) {
            sb.append(extractText(children.item(i)))
        }
        return sb.toString()
    }

    /**
     * Parses TTML timestamps in formats:
     * - `"27.395"` (seconds)
     * - `"1:27.395"` (mm:ss.fraction)
     * - `"0:01:27.395"` (hh:mm:ss.fraction)
     */
    internal fun parseTtmlTimestamp(timestamp: String): Long? {
        val clean = timestamp.trim().removeSuffix("s")
        if (clean.isEmpty()) return null

        val parts = clean.split(":")
        return try {
            when (parts.size) {
                1 -> (parts[0].toDouble() * 1000.0).toLong()
                2 -> {
                    val minutes = parts[0].toLong()
                    val seconds = parts[1].toDouble()
                    (minutes * 60_000L) + (seconds * 1000.0).toLong()
                }
                3 -> {
                    val hours = parts[0].toLong()
                    val minutes = parts[1].toLong()
                    val seconds = parts[2].toDouble()
                    (hours * 3_600_000L) + (minutes * 60_000L) + (seconds * 1000.0).toLong()
                }
                else -> null
            }
        } catch (_: NumberFormatException) {
            null
        }
    }
}
