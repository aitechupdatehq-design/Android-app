package com.aitechupdate.app.data

/**
 * content.json is remote input. Before the app opens, embeds, or displays a
 * feed-supplied link, the value passes through here — the same checks the
 * iOS app applies:
 *
 * - A YouTube ID must match [A-Za-z0-9_-]{6,20}. Anything else is dropped,
 *   so a malformed feed entry cannot smuggle a string into a watch or
 *   embed URL.
 * - A story, image, website, or audio URL must be an absolute https URL
 *   with a host. Anything else degrades to "no link".
 */
object FeedLinkValidator {
    private val youtubeId = Regex("^[A-Za-z0-9_-]{6,20}$")

    fun sanitizedYouTubeId(raw: String?): String? {
        val value = raw?.trim().orEmpty()
        return value.takeIf { youtubeId.matches(it) }
    }

    fun sanitizedHttpsUrl(raw: String?): String? {
        val value = raw?.trim().orEmpty()
        if (value.isEmpty()) return null
        val uri = runCatching { java.net.URI(value) }.getOrNull() ?: return null
        val host = uri.host
        return if (uri.scheme.equals("https", ignoreCase = true) && !host.isNullOrBlank()) {
            value
        } else {
            null
        }
    }
}
