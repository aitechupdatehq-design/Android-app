package com.aitechupdate.app.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * On-device saves and reading preferences. Bookmarks stay on this phone
 * until accounts and saved-item sync are added; nothing here talks to a
 * server.
 */
class UserLibrary(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    private val _savedIds = MutableStateFlow(prefs.getStringSet(KEY_SAVED, emptySet()).orEmpty().toSet())
    val savedIds: StateFlow<Set<String>> = _savedIds.asStateFlow()

    private val _textSize = MutableStateFlow(prefs.getString(KEY_TEXT_SIZE, TEXT_SYSTEM) ?: TEXT_SYSTEM)
    val textSize: StateFlow<String> = _textSize.asStateFlow()

    private val _refreshOnLaunch = MutableStateFlow(prefs.getBoolean(KEY_REFRESH_ON_LAUNCH, true))
    val refreshOnLaunch: StateFlow<Boolean> = _refreshOnLaunch.asStateFlow()

    private val _dismissedBannerId = MutableStateFlow(prefs.getString(KEY_DISMISSED_BANNER_ID, "").orEmpty())
    val dismissedBannerId: StateFlow<String> = _dismissedBannerId.asStateFlow()

    fun isSaved(id: String): Boolean = id in _savedIds.value

    fun toggleSaved(id: String) {
        val next = _savedIds.value.toMutableSet()
        if (!next.add(id)) next.remove(id)
        prefs.edit().putStringSet(KEY_SAVED, next).apply()
        _savedIds.value = next
    }

    fun clearSaved() {
        prefs.edit().remove(KEY_SAVED).apply()
        _savedIds.value = emptySet()
    }

    fun setTextSize(value: String) {
        val normalized = when (value) {
            TEXT_SMALL, TEXT_LARGE, TEXT_XLARGE -> value
            else -> TEXT_SYSTEM
        }
        prefs.edit().putString(KEY_TEXT_SIZE, normalized).apply()
        _textSize.value = normalized
    }

    fun setRefreshOnLaunch(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_REFRESH_ON_LAUNCH, enabled).apply()
        _refreshOnLaunch.value = enabled
    }

    fun dismissBanner(id: String) {
        prefs.edit().putString(KEY_DISMISSED_BANNER_ID, id).apply()
        _dismissedBannerId.value = id
    }

    fun lastRefreshMillis(): Long = prefs.getLong(KEY_LAST_REFRESH, 0L)

    fun setLastRefreshMillis(value: Long) {
        prefs.edit().putLong(KEY_LAST_REFRESH, value).apply()
    }

    companion object {
        const val TEXT_SMALL = "small"
        const val TEXT_SYSTEM = "system"
        const val TEXT_LARGE = "large"
        const val TEXT_XLARGE = "xlarge"

        private const val PREFS = "ai_tech_update"
        private const val KEY_SAVED = "saved_story_ids"
        private const val KEY_TEXT_SIZE = "text_size"
        private const val KEY_LAST_REFRESH = "last_feed_refresh"
        private const val KEY_REFRESH_ON_LAUNCH = "refresh_on_launch"
        private const val KEY_DISMISSED_BANNER_ID = "dismissed_banner_id"
    }
}
