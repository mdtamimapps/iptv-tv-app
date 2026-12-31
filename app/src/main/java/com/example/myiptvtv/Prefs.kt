package com.example.myiptvtv

import android.content.Context
import android.content.SharedPreferences

/** Small SharedPreferences wrapper: playlist URL, favorites, recently watched. */
class Prefs(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("my_iptv_tv", Context.MODE_PRIVATE)

    var playlistUrl: String
        get() = prefs.getString(KEY_PLAYLIST_URL, "") ?: ""
        set(value) = prefs.edit().putString(KEY_PLAYLIST_URL, value).apply()

    /** Favorites are stored by stream URL so they survive playlist reloads. */
    fun favorites(): MutableSet<String> =
        (prefs.getStringSet(KEY_FAVORITES, emptySet()) ?: emptySet()).toMutableSet()

    fun isFavorite(channel: Channel): Boolean = favorites().contains(channel.streamUrl)

    fun toggleFavorite(channel: Channel): Boolean {
        val set = favorites()
        val nowFavorite = if (set.contains(channel.streamUrl)) {
            set.remove(channel.streamUrl); false
        } else {
            set.add(channel.streamUrl); true
        }
        prefs.edit().putStringSet(KEY_FAVORITES, set).apply()
        return nowFavorite
    }

    /** Most-recent-first list of stream URLs, capped at 20. */
    fun recentUrls(): List<String> =
        (prefs.getString(KEY_RECENT, "") ?: "").split("\n").filter { it.isNotBlank() }

    fun addRecent(channel: Channel) {
        val list = recentUrls().toMutableList()
        list.remove(channel.streamUrl)
        list.add(0, channel.streamUrl)
        prefs.edit().putString(KEY_RECENT, list.take(20).joinToString("\n")).apply()
    }

    companion object {
        private const val KEY_PLAYLIST_URL = "playlist_url"
        private const val KEY_FAVORITES = "favorites"
        private const val KEY_RECENT = "recent"
    }
}
