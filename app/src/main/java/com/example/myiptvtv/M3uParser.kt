package com.example.myiptvtv

/**
 * Minimal M3U / M3U8 playlist parser.
 *
 * Understands lines like:
 *   #EXTINF:-1 tvg-logo="https://example.com/logo.png" group-title="News",Channel Name
 *   https://example.com/stream.m3u8
 */
object M3uParser {

    private val logoRegex = Regex("""tvg-logo\s*=\s*"([^"]*)"""", RegexOption.IGNORE_CASE)
    private val groupRegex = Regex("""group-title\s*=\s*"([^"]*)"""", RegexOption.IGNORE_CASE)

    fun parse(text: String): List<Channel> {
        val channels = mutableListOf<Channel>()
        var pendingName: String? = null
        var pendingLogo: String? = null
        var pendingGroup: String? = null

        for (rawLine in text.lineSequence()) {
            val line = rawLine.trim()
            if (line.isEmpty()) continue

            when {
                line.startsWith("#EXTINF", ignoreCase = true) -> {
                    pendingLogo = logoRegex.find(line)?.groupValues?.get(1)?.takeIf { it.isNotBlank() }
                    pendingGroup = groupRegex.find(line)?.groupValues?.get(1)?.takeIf { it.isNotBlank() }
                    // Channel name is everything after the first comma that is
                    // not inside quotes (names may themselves contain commas).
                    pendingName = extractName(line)
                }
                line.startsWith("#") -> {
                    // Other directives (#EXTM3U, #EXTVLCOPT, ...) are ignored.
                }
                else -> {
                    // A non-comment line is a stream URL.
                    val name = pendingName ?: "Channel ${channels.size + 1}"
                    channels.add(
                        Channel(
                            name = name,
                            streamUrl = line,
                            logoUrl = pendingLogo,
                            group = pendingGroup ?: "General"
                        )
                    )
                    pendingName = null
                    pendingLogo = null
                    pendingGroup = null
                }
            }
        }
        return channels
    }

    private fun extractName(extinfLine: String): String? {
        var inQuotes = false
        for (i in extinfLine.indices) {
            val c = extinfLine[i]
            if (c == '"') inQuotes = !inQuotes
            if (c == ',' && !inQuotes) {
                return extinfLine.substring(i + 1).trim().takeIf { it.isNotBlank() }
            }
        }
        return null
    }
}
