package com.aitechupdate.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FeedRulesTest {
    @Test
    fun missingLabelIsReportedExceptRumours() {
        assertEquals("Reported", story(category = "apple", label = null).resolvedLabel)
        assertEquals("Reported", story(category = "ai", label = "  ").resolvedLabel)
        assertEquals("Rumour", story(category = "rumours", label = null).resolvedLabel)
        assertEquals("Confirmed", story(category = "apple", label = "Confirmed").resolvedLabel)
    }

    @Test
    fun honestyFilterTreatsCombinedLabelsAsBoth() {
        val combined = story(label = "Confirmed & Reported")
        assertTrue(HonestyFilter.CONFIRMED.matches(combined))
        assertTrue(HonestyFilter.REPORTED.matches(combined))
        assertFalse(HonestyFilter.RUMOUR.matches(combined))
    }

    @Test
    fun rejectsUnsafeFeedLinks() {
        assertNull(FeedLinkValidator.sanitizedYouTubeId("https://evil.example/watch"))
        assertNull(FeedLinkValidator.sanitizedYouTubeId("abc"))
        assertEquals("dQw4w9wgGcQ", FeedLinkValidator.sanitizedYouTubeId("dQw4w9wgGcQ"))
        assertNull(FeedLinkValidator.sanitizedHttpsUrl("http://aitechupdate.ca/story"))
        assertNull(FeedLinkValidator.sanitizedHttpsUrl("javascript:alert(1)"))
        assertEquals(
            "https://aitechupdate.ca/#art-skydive",
            FeedLinkValidator.sanitizedHttpsUrl("https://aitechupdate.ca/#art-skydive")
        )
    }

    @Test
    fun dropsVideosWithoutAValidYouTubeId() {
        assertNull(story(type = "video", youtubeId = "not a valid id").sanitized())
        val article = story(type = "article", youtubeId = "bad id", url = "https://openai.com/index/example/")
            .sanitized()
        assertEquals(null, article?.youtubeId)
        assertEquals("https://openai.com/index/example/", article?.url)
    }

    private fun story(
        category: String = "apple",
        type: String = "article",
        label: String? = "Confirmed",
        youtubeId: String? = null,
        url: String = "https://aitechupdate.ca/#art-example"
    ) = Story(
        id = "example",
        title = "Example",
        date = "2026-12-18",
        category = category,
        type = type,
        youtubeId = youtubeId,
        url = url,
        label = label
    )
}
