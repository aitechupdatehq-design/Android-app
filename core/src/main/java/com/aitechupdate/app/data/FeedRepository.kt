package com.aitechupdate.app.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.util.concurrent.TimeUnit

/**
 * Fetches and parses the shared content feed. Read-only: the feed file is
 * public, exactly as the iOS app and the website consume it. The last good
 * response is kept on disk so a later launch can still show stories when
 * the network is down.
 */
class FeedRepository(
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
    private val cacheFile = File(context.filesDir, "feed-cache.json")

    suspend fun fetchFeed(): Feed = withContext(Dispatchers.IO) {
        val request = Request.Builder().url(FEED_URL).build()
        client.newCall(request).execute().use { response ->
            check(response.isSuccessful) { "Feed request failed: HTTP ${response.code}" }
            val body = response.body.string()
            val feed = decode(body)
            check(feed.stories.isNotEmpty()) { "Feed contained no stories" }
            cacheFile.writeText(body)
            feed
        }
    }

    suspend fun readCache(): Feed? = withContext(Dispatchers.IO) {
        if (!cacheFile.isFile) return@withContext null
        runCatching { decode(cacheFile.readText()) }
            .getOrNull()
            ?.takeIf { it.stories.isNotEmpty() }
    }

    suspend fun clearCache(): Boolean = withContext(Dispatchers.IO) {
        if (!cacheFile.exists()) return@withContext true
        cacheFile.delete()
    }

    private fun decode(body: String): Feed {
        val parsed = json.decodeFromString<Feed>(body)
        val stories = parsed.stories.mapNotNull { it.sanitized() }
            .distinctBy { it.id }
        return parsed.copy(stories = stories)
    }

    companion object {
        const val FEED_URL =
            "https://basxgjldmehvfoduhhfy.supabase.co/storage/v1/object/public/feed/content.json"
    }
}
