package com.aitechupdate.app.data

import kotlinx.serialization.Serializable
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Models for the shared story feed — the same content.json the iOS app
 * and aitechupdate.ca read:
 * https://basxgjldmehvfoduhhfy.supabase.co/storage/v1/object/public/feed/content.json
 *
 * Top level is { generated, channel, stories: [...] }. Several fields are
 * routinely null and the UI degrades gracefully:
 *  - youtubeId / image: null on website-only articles
 *  - imageAlt: often null (cards fall back to the title)
 *  - label: null on many stories. A missing label is not Confirmed.
 *    Rumours stay Rumour; every other unlabelled story is shown as Reported.
 *  - summary / article: null together on older video and short entries
 *  - websiteUrl: the story's page on aitechupdate.ca
 *  - audioUrl: Chip-narrated audio, absent until a story has narration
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
    val article: String? = null,
    /** The story's own page on the website, e.g. https://aitechupdate.ca/#art-… */
    val websiteUrl: String? = null,
    /** Narrated MP3, when the feed publishes one. */
    val audioUrl: String? = null
) {
    /**
     * Honesty label shown on cards and in the reader. An explicit feed
     * label wins. Confirmed is reserved for an announcement. A rumours
     * story with no label stays Rumour; every other unlabelled story is
     * Reported, matching the iOS app.
     */
    val resolvedLabel: String
        get() {
            val explicit = label?.trim().orEmpty()
            if (explicit.isNotEmpty()) return explicit
            return if (category.equals("rumours", ignoreCase = true) ||
                category.equals("rumors", ignoreCase = true)
            ) {
                "Rumour"
            } else {
                "Reported"
            }
        }

    /** Individual honesty labels, splitting combined values like "Confirmed & Reported". */
    val labels: List<String>
        get() = resolvedLabel.split("&")
            .map { it.trim() }
            .filter { it.isNotEmpty() }

    val isVideo: Boolean get() = type == "video" || type == "short"

    val isShort: Boolean get() = type == "short" || category.equals("shorts", ignoreCase = true)

    val isArticle: Boolean get() = type == "article"

    /** Image to show on a card: the feed image, or the YouTube thumbnail. */
    val displayImage: String?
        get() = image ?: youtubeId?.let { "https://i.ytimg.com/vi/$it/hqdefault.jpg" }

    /** Page to open for this story: the website article when the feed has one. */
    val readerUrl: String
        get() = websiteUrl ?: url

    val watchUrl: String?
        get() = youtubeId?.let { "https://www.youtube.com/watch?v=$it" }

    val embedUrl: String?
        get() = youtubeId?.let { "https://www.youtube-nocookie.com/embed/$it?playsinline=1" }

    /** "December 1, 2026" — falls back to the raw feed value if it ever fails to parse. */
    val formattedDate: String
        get() = runCatching {
            LocalDate.parse(date).format(
                DateTimeFormatter.ofPattern("MMMM d, yyyy", Locale.CANADA)
            )
        }.getOrDefault(date)

    fun matchesQuery(query: String): Boolean {
        val needle = query.trim()
        if (needle.isEmpty()) return true
        return title.contains(needle, ignoreCase = true) ||
            summary?.contains(needle, ignoreCase = true) == true ||
            article?.contains(needle, ignoreCase = true) == true ||
            topics.any { it.contains(needle, ignoreCase = true) }
    }
}

/** Category tabs, matching the feed's category values and the iOS section names. */
enum class FeedCategory(val feedValue: String?, val tabTitle: String) {
    HOME(null, "All"),
    APPLE("apple", "Apple"),
    AI("ai", "AI"),
    RUMOURS("rumours", "Rumours"),
    SHORTS("shorts", "Shorts")
}

enum class HonestyFilter(val title: String) {
    ALL("All"),
    CONFIRMED("Confirmed"),
    REPORTED("Reported"),
    RUMOUR("Rumour");

    fun matches(story: Story): Boolean = when (this) {
        ALL -> true
        CONFIRMED -> story.resolvedLabel.contains("Confirmed")
        REPORTED -> story.resolvedLabel.contains("Reported")
        RUMOUR -> story.resolvedLabel == "Rumour"
    }
}

/**
 * Drop stories the app cannot open, and strip feed links that fail the
 * https / YouTube-ID checks. A video or short without a valid YouTube ID
 * is omitted from Watch; an article keeps its text and loses only the
 * bad video link.
 */
fun Story.sanitized(): Story? {
    val safeUrl = FeedLinkValidator.sanitizedHttpsUrl(url)
        ?: FeedLinkValidator.sanitizedHttpsUrl(websiteUrl)
        ?: return null
    val safeYoutube = FeedLinkValidator.sanitizedYouTubeId(youtubeId)
    if ((type == "video" || type == "short") && safeYoutube == null) return null
    val safeImage = FeedLinkValidator.sanitizedHttpsUrl(image)
    return copy(
        url = safeUrl,
        youtubeId = safeYoutube,
        image = safeImage,
        websiteUrl = FeedLinkValidator.sanitizedHttpsUrl(websiteUrl),
        audioUrl = FeedLinkValidator.sanitizedHttpsUrl(audioUrl),
        title = title.trim().ifEmpty { return null }
    )
}
