package com.aitechupdate.app.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request

/**
 * Fetches and parses the shared content feed. Read-only: milestone 1 has no
 * accounts, no writes, and no API keys — the feed file is public, exactly as
 * the iOS app and the website consume it.
 */
class FeedRepository(
    private val client: OkHttpClient = OkHttpClient(),
    private val json: Json = Json { ignoreUnknownKeys = true }
) {
    suspend fun fetchFeed(): Feed = withContext(Dispatchers.IO) {
        val request = Request.Builder().url(FEED_URL).build()
        client.newCall(request).execute().use { response ->
            check(response.isSuccessful) { "Feed request failed: HTTP ${response.code}" }
            val body = response.body?.string() ?: error("Feed response was empty")
            json.decodeFromString<Feed>(body)
        }
    }

    companion object {
        const val FEED_URL =
            "https://basxgjldmehvfoduhhfy.supabase.co/storage/v1/object/public/feed/content.json"
    }
}
