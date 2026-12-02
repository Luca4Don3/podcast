package com.podcastapp.data.feed

import org.junit.Assert.assertEquals
import org.junit.Test

/** 中文源常用 GBK/GB2312；之前一律按 UTF-8 解码会乱码甚至解析失败。 */
class FeedDecodingTest {
    private val rss = "<rss><channel><title>中文标题</title></channel></rss>"

    @Test fun decodesGbkDeclaredFeed() {
        val xml = "<?xml version=\"1.0\" encoding=\"GBK\"?>" + rss
        val decoded = decodeFeedBytes(xml.toByteArray(charset("GBK")), "text/xml")
        assertEquals("中文标题", PlatformFeedAdapter.parseFeedXml(decoded).getOrThrow().title)
    }

    @Test fun decodesUtf16WithBom() {
        val xml = "<?xml version=\"1.0\" encoding=\"UTF-16\"?>" + rss
        val withBom = byteArrayOf(0xFF.toByte(), 0xFE.toByte()) + xml.toByteArray(charset("UTF-16LE"))
        assertEquals(
            "中文标题",
            PlatformFeedAdapter.parseFeedXml(decodeFeedBytes(withBom, null)).getOrThrow().title,
        )
    }

    @Test fun usesContentTypeCharsetWhenDeclarationIsAbsent() {
        val latin = "<?xml version=\"1.0\"?><rss><channel><title>Café</title></channel></rss>"
        assertEquals(
            "Café",
            PlatformFeedAdapter.parseFeedXml(
                decodeFeedBytes(latin.toByteArray(charset("ISO-8859-1")), "application/rss+xml; charset=ISO-8859-1"),
            ).getOrThrow().title,
        )
    }

    @Test fun fallsBackToGb18030WhenBytesAreNotUtf8() {
        assertEquals(
            "中文标题",
            PlatformFeedAdapter.parseFeedXml(
                decodeFeedBytes(rss.toByteArray(charset("GB18030")), null),
            ).getOrThrow().title,
        )
    }

    @Test fun stripsUtf8Bom() {
        val xml = "<?xml version=\"1.0\"?><rss><channel><title>标题</title></channel></rss>"
        val withBom = byteArrayOf(0xEF.toByte(), 0xBB.toByte(), 0xBF.toByte()) +
            xml.toByteArray(Charsets.UTF_8)
        assertEquals("标题", PlatformFeedAdapter.parseFeedXml(decodeFeedBytes(withBom, null)).getOrThrow().title)
    }
}
