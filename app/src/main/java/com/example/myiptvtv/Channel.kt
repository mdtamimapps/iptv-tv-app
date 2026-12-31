package com.example.myiptvtv

/** One playable channel parsed from an M3U playlist. */
data class Channel(
    val name: String,
    val streamUrl: String,
    val logoUrl: String? = null,
    val group: String = "General"
)
