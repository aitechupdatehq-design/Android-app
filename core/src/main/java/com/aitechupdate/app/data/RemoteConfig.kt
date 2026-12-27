package com.aitechupdate.app.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.util.concurrent.TimeUnit

/**
 * Remote copy and link configuration published alongside content.json:
 * https://basxgjldmehvfoduhhfy.supabase.co/storage/v1/object/public/feed/remote-config.json
 *
 * Matches the Apple apps' RemoteConfig safety model:
 *  - Rejects unknown schema versions so future format changes cannot break older installs.
 *  - Validates every link with FeedLinkValidator before replacing cached/default values.
 *  - Keeps the last valid cached config on disk when offline or if a publish fails validation.
 */
@Serializable
data class RemoteConfigSet(
    val schemaVersion: Int = 1,
    val minimumVersion: String? = null,
    val updateMessage: String? = null,
    val links: Links? = null,
    val support: Support? = null,
    val banner: Banner? = null,
    val plus: Plus? = null
) {
    @Serializable
    data class Links(
        val website: String? = null,
        val support: String? = null,
        val privacy: String? = null,
        val channel: String? = null,
        val subscribe: String? = null,
        val donatePayPal: String? = null,
        val donateCard: String? = null,
        val merchStore: String? = null
    )

    @Serializable
    data class Support(
        val intro: String? = null,
        val donateSubtitle: String? = null,
        val helpSubtitle: String? = null,
        val merchTrackingNote: String? = null,
        val supportEmail: String? = null
    )

    @Serializable
    data class Banner(
        val enabled: Boolean? = null,
        val id: String? = null,
        val text: String? = null,
        val linkURL: String? = null
    )

    @Serializable
    data class Plus(
        val earlyAccessHours: Int? = null,
        val freeArchiveLimit: Int? = null,
        val showTrialCopy: Boolean? = null
    )

    fun validated(): RemoteConfigSet? {
        if (schemaVersion != SUPPORTED_SCHEMA_VERSION) return null
        if (links != null) {
            val urls = listOf(
                links.website,
                links.support,
                links.privacy,
                links.channel,
                links.subscribe,
                links.donatePayPal,
                links.donateCard,
                links.merchStore
            )
            if (urls.any { it != null && FeedLinkValidator.sanitizedHttpsUrl(it) == null }) {
                return null
            }
        }
        if (banner?.enabled == true) {
            if (banner.id.isNullOrBlank() || banner.text.isNullOrBlank()) return null
            if (banner.linkURL != null && FeedLinkValidator.sanitizedHttpsUrl(banner.linkURL) == null) {
                return null
            }
        }
        return this
    }

    val websiteUrl: String get() = safeUrl(links?.website) ?: ChannelLinks.WEBSITE
    val supportUrl: String get() = safeUrl(links?.support) ?: ChannelLinks.CONTACT
    val privacyUrl: String get() = safeUrl(links?.privacy) ?: ChannelLinks.PRIVACY
    val channelUrl: String get() = safeUrl(links?.channel) ?: ChannelLinks.CHANNEL
    val subscribeUrl: String get() = safeUrl(links?.subscribe) ?: ChannelLinks.SUBSCRIBE
    val donatePayPalUrl: String get() = safeUrl(links?.donatePayPal) ?: ChannelLinks.DONATE_PAYPAL
    val donateCardUrl: String get() = safeUrl(links?.donateCard) ?: ChannelLinks.DONATE_CARD
    val merchStoreUrl: String get() = safeUrl(links?.merchStore) ?: ChannelLinks.MERCH_STORE

    val plusShowTrialCopy: Boolean get() = plus?.showTrialCopy == true
    val plusEarlyAccessHours: Int get() = plus?.earlyAccessHours ?: 24
    val plusFreeArchiveLimit: Int get() = plus?.freeArchiveLimit ?: 20

    val supportIntro: String
        get() = support?.intro?.takeIf { it.isNotBlank() } ?: DEFAULT_SUPPORT_INTRO

    val donateSubtitle: String
        get() = support?.donateSubtitle?.takeIf { it.isNotBlank() }
            ?: "One-time support, handled securely on the web."

    val helpSubtitle: String
        get() = support?.helpSubtitle?.takeIf { it.isNotBlank() }
            ?: "Reports and feedback go straight to the team."

    val merchTrackingNote: String
        get() = support?.merchTrackingNote?.takeIf { it.isNotBlank() }
            ?: ChannelLinks.MERCH_TRACKING_NOTE

    val supportEmail: String
        get() = support?.supportEmail?.takeIf { it.isNotBlank() } ?: ChannelLinks.EMAIL

    val activeBanner: ActiveBanner?
        get() {
            val b = banner ?: return null
            if (b.enabled != true) return null
            val id = b.id?.trim().takeIf { !it.isNullOrEmpty() } ?: return null
            val text = b.text?.trim().takeIf { !it.isNullOrEmpty() } ?: return null
            return ActiveBanner(
                id = id,
                text = text,
                linkUrl = safeUrl(b.linkURL)
            )
        }

    private fun safeUrl(raw: String?): String? = FeedLinkValidator.sanitizedHttpsUrl(raw)

    companion object {
        const val SUPPORTED_SCHEMA_VERSION = 1
        private const val DEFAULT_SUPPORT_INTRO =
            "The channel is free for everyone, and it stays that way. If it has helped you, a membership or a one-time donation helps keep it going — no hype, no pressure."

        val DEFAULT = RemoteConfigSet(
            schemaVersion = SUPPORTED_SCHEMA_VERSION,
            links = Links(
                website = ChannelLinks.WEBSITE,
                support = ChannelLinks.CONTACT,
                privacy = ChannelLinks.PRIVACY,
                channel = ChannelLinks.CHANNEL,
                subscribe = ChannelLinks.SUBSCRIBE,
                donatePayPal = ChannelLinks.DONATE_PAYPAL,
                donateCard = ChannelLinks.DONATE_CARD,
                merchStore = ChannelLinks.MERCH_STORE
            ),
            support = Support(
                intro = DEFAULT_SUPPORT_INTRO,
                donateSubtitle = "One-time support, handled securely on the web.",
                helpSubtitle = "Reports and feedback go straight to the team.",
                merchTrackingNote = ChannelLinks.MERCH_TRACKING_NOTE,
                supportEmail = ChannelLinks.EMAIL
            ),
            banner = Banner(enabled = false, id = "", text = "", linkURL = null),
            plus = Plus(earlyAccessHours = 24, freeArchiveLimit = 20, showTrialCopy = false)
        )
    }
}

data class ActiveBanner(
    val id: String,
    val text: String,
    val linkUrl: String?
)

class RemoteConfigRepository(
    context: Context,
    private val client: OkHttpClient = OkHttpClient.Builder()
        .callTimeout(10, TimeUnit.SECONDS)
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build(),
    private val json: Json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
    }
) {
    private val cacheFile = File(context.filesDir, "remote-config-cache.json")

    suspend fun fetchConfig(): RemoteConfigSet? = withContext(Dispatchers.IO) {
        val request = Request.Builder().url(CONFIG_URL).build()
        runCatching {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@withContext null
                val body = response.body.string()
                val valid = decodeAndValidate(body) ?: return@withContext null
                cacheFile.writeText(body)
                valid
            }
        }.getOrNull()
    }

    suspend fun readCache(): RemoteConfigSet? = withContext(Dispatchers.IO) {
        if (!cacheFile.isFile) return@withContext null
        runCatching { decodeAndValidate(cacheFile.readText()) }.getOrNull()
    }

    internal fun decodeAndValidate(body: String): RemoteConfigSet? =
        runCatching { json.decodeFromString<RemoteConfigSet>(body).validated() }.getOrNull()

    companion object {
        const val CONFIG_URL =
            "https://basxgjldmehvfoduhhfy.supabase.co/storage/v1/object/public/feed/remote-config.json"
    }
}
