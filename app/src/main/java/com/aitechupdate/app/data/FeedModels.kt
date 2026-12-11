package com.aitechupdate.app.data

import kotlinx.serialization.Serializable
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Models for the shared story feed — the exact same content.json the iOS app
 * and aitechupdate.ca read:
 * https://basxgjldmehvfoduhhfy.supabase.co/storage/v1/object/public/feed/content.json
 *
 * Real schema (verified against the live content.json, Dec 2, 2026):
 * top level is an object { generated, channel, stories: [...] }.
 * Every story carries all keys below, but several are routinely null:
 *  - youtubeId / image: null on website-only articles (17 of 78 stories)
 *  - imageAlt: null on every current story
 *  - label: null on 37 of 78 stories
 *  - summary / article: null together on 36 of 78 stories (older video/short
 *    entries that predate written articles) — the UI must degrade gracefully.
 */
@Serializable
data class Feed(
    val generated: String? = null,
    val channel: String? = null,
    val stories: List<Story> = emptyList()
)

@Serializable
data class Story(
    val id: String,
    val title: String,
    /** ISO date, "2026-12-01". */
    val date: String,
    /** apple | ai | rumours | shorts (lowercase in the feed). */
    val category: String,
    /** article | video | short */
    val type: String,
    val youtubeId: String? = null,
    /** YouTube watch/shorts URL for media stories; website or source URL for articles. */
    val url: String,
    val image: String? = null,
    val imageAlt: String? = null,
    /** Confirmed | Reported | Rumour | "Confirmed & Reported" | null */
    val label: String? = null,
    val topics: List<String> = emptyList(),
    val summary: String? = null,
    /** Full article text, paragraphs separated by blank lines. Null when summary is null. */
    val article: String? = null
) {
    /** Individual honesty labels, splitting combined values like "Confirmed & Reported". */
    val labels: List<String>
        get() = label?.split("&")
            ?.map { it.trim() }
            ?.filter { it.isNotEmpty() }
            ?: emptyList()

    val isVideo: Boolean get() = type == "video" || type == "short"

    /** "December 1, 2026" — falls back to the raw feed value if it ever fails to parse. */
    val formattedDate: String
        get() = runCatching {
            LocalDate.parse(date).format(
                DateTimeFormatter.ofPattern("MMMM d, yyyy", Locale.CANADA)
            )
        }.getOrDefault(date)
}

/** Category tabs, matching the feed's category values and the iOS section names. */
enum class FeedCategory(val feedValue: String?, val tabTitle: String) {
    HOME(null, "Home"),
    APPLE("apple", "Apple"),
    AI("ai", "AI"),
    RUMOURS("rumours", "Rumours"),
    SHORTS("shorts", "Shorts")
}
