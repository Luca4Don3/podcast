package com.podcastapp.ui.discover

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ImportInputTest {
    @Test fun splitsLinesAndDropsBlankAndDuplicate() {
        val input = " https://a.example.test/feed.xml \r\n\n" +
            "https://a.example.test/feed.xml\nhttps://b.example.test/atom.xml"
        assertEquals(
            listOf("https://a.example.test/feed.xml", "https://b.example.test/atom.xml"),
            splitImportInputs(input),
        )
    }

    @Test fun extractsUrlFromShareTextAndTrimsTrailingPunctuation() {
        val input = "某节目 https://feeds.example.test:8443/rss/abc，\n标题 https://other.example.test/atom.xml。"
        assertEquals(
            listOf("https://feeds.example.test:8443/rss/abc", "https://other.example.test/atom.xml"),
            splitImportInputs(input),
        )
    }

    @Test fun capsAtFiftyLinks() {
        val input = (1..80).joinToString("\n") { "https://example.test/" + it + ".xml" }
        assertEquals(MAX_IMPORT_LINKS, splitImportInputs(input).size)
    }

    @Test fun blankInputYieldsNothing() {
        assertTrue(splitImportInputs("  \n\t\n").isEmpty())
    }
}
