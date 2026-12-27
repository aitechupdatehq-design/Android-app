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

    @Test
    fun validatesRemoteConfigAndMerchDefaults() {
        val valid = RemoteConfigSet(
            schemaVersion = 1,
            links = RemoteConfigSet.Links(
                merchStore = "https://aitechupdate-merch.netlify.app",
                privacy = "https://aitechupdate.ca/#privacy"
            ),
            banner = RemoteConfigSet.Banner(
                enabled = true,
                id = "holiday-merch",
                text = "Holiday merch is open.",
                linkURL = "https://aitechupdate-merch.netlify.app"
            )
        ).validated()
        assertEquals("https://aitechupdate-merch.netlify.app", valid?.merchStoreUrl)
        assertEquals("holiday-merch", valid?.activeBanner?.id)

        val badLink = RemoteConfigSet(
            schemaVersion = 1,
            links = RemoteConfigSet.Links(merchStore = "http://insecure.example")
        ).validated()
        assertNull(badLink)

        val futureSchema = RemoteConfigSet(schemaVersion = 99).validated()
        assertNull(futureSchema)

        assertEquals(ChannelLinks.MERCH_STORE, RemoteConfigSet.DEFAULT.merchStoreUrl)
        assertEquals(ChannelLinks.MERCH_TRACKING_NOTE, RemoteConfigSet.DEFAULT.merchTrackingNote)
    }

    @Test
    fun plusProductIdsAndRemoteConfigMatchAppleParity() {
        assertEquals(
            "com.aitechupdate.app.plus.monthly",
            com.aitechupdate.app.billing.PlusProducts.MONTHLY_PRODUCT_ID
        )
        assertEquals(
            "com.aitechupdate.app.plus.annual",
            com.aitechupdate.app.billing.PlusProducts.ANNUAL_PRODUCT_ID
        )
        assertEquals(2, com.aitechupdate.app.billing.PlusProducts.ALL_PRODUCT_IDS.size)

        val config = RemoteConfigSet(
            schemaVersion = 1,
            plus = RemoteConfigSet.Plus(
                earlyAccessHours = 24,
                freeArchiveLimit = 20,
                showTrialCopy = true
            )
        ).validated()
        assertTrue(config?.plusShowTrialCopy == true)
        assertEquals(24, config?.plusEarlyAccessHours)
        assertEquals(20, config?.plusFreeArchiveLimit)
        assertFalse(RemoteConfigSet.DEFAULT.plusShowTrialCopy)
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
