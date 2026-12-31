package com.example.myiptvtv

import android.app.AlertDialog
import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors

class MainActivity : AppCompatActivity() {

    private lateinit var prefs: Prefs
    private lateinit var channelAdapter: ChannelAdapter
    private lateinit var categoryAdapter: CategoryAdapter

    private lateinit var progress: ProgressBar
    private lateinit var errorBox: LinearLayout
    private lateinit var tvError: TextView
    private lateinit var tvStatus: TextView
    private lateinit var etSearch: EditText

    private val executor = Executors.newSingleThreadExecutor()

    private var allChannels: List<Channel> = emptyList()
    private var visibleChannels: List<Channel> = emptyList()
    private var selectedCategory: String = CategoryAdapter.ALL
    private var favoritesOnly = false
    private var usingDemo = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        prefs = Prefs(this)

        progress = findViewById(R.id.progress)
        errorBox = findViewById(R.id.errorBox)
        tvError = findViewById(R.id.tvError)
        tvStatus = findViewById(R.id.tvStatus)
        etSearch = findViewById(R.id.etSearch)

        // ---- Channel grid (D-pad friendly) ----
        channelAdapter = ChannelAdapter(
            isFavorite = { prefs.isFavorite(it) },
            onClick = { openPlayer(it) },
            onLongClick = { channel ->
                val nowFavorite = prefs.toggleFavorite(channel)
                Toast.makeText(
                    this,
                    if (nowFavorite) "Added to favorites: ${channel.name}"
                    else "Removed from favorites: ${channel.name}",
                    Toast.LENGTH_SHORT
                ).show()
                applyFilters()
            }
        )
        val rvChannels = findViewById<RecyclerView>(R.id.rvChannels)
        val isTv = (resources.configuration.uiMode and Configuration.UI_MODE_TYPE_MASK) ==
            Configuration.UI_MODE_TYPE_TELEVISION
        val isLandscape =
            resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
        // Phone portrait: 2 columns. Phone landscape: 4. TV: 5.
        val spanCount = when {
            isTv -> 5
            isLandscape -> 4
            else -> 2
        }
        rvChannels.layoutManager = GridLayoutManager(this, spanCount)
        rvChannels.adapter = channelAdapter
        rvChannels.setHasFixedSize(true)

        // ---- Category chips ----
        categoryAdapter = CategoryAdapter { category ->
            selectedCategory = category
            favoritesOnly = false
            applyFilters()
        }
        val rvCategories = findViewById<RecyclerView>(R.id.rvCategories)
        rvCategories.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        rvCategories.adapter = categoryAdapter

        // ---- Top buttons ----
        findViewById<Button>(R.id.btnIptvidn).setOnClickListener {
            startActivity(Intent(this, WebViewActivity::class.java))
        }
        findViewById<Button>(R.id.btnPlaylist).setOnClickListener { showPlaylistDialog() }
        findViewById<Button>(R.id.btnFavorites).setOnClickListener {
            favoritesOnly = !favoritesOnly
            if (favoritesOnly) selectedCategory = CategoryAdapter.ALL
            applyFilters()
        }
        findViewById<Button>(R.id.btnRefresh).setOnClickListener { loadChannels() }
        findViewById<Button>(R.id.btnRetry).setOnClickListener { loadChannels() }

        // ---- Search ----
        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) = Unit
            override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) = Unit
            override fun afterTextChanged(s: Editable?) = applyFilters()
        })

        loadChannels()
    }

    override fun onResume() {
        super.onResume()
        // Refresh favorite / recent state after returning from the player.
        if (allChannels.isNotEmpty()) applyFilters()
    }

    override fun onDestroy() {
        executor.shutdownNow()
        super.onDestroy()
    }

    // ------------------------------------------------------------------ data

    private fun loadChannels() {
        val url = prefs.playlistUrl.trim()
        if (url.isEmpty()) {
            usingDemo = true
            allChannels = DemoChannels.channels
            showContent()
            tvStatus.text =
                "Showing demo test streams. Tap \"Playlist URL\" to add your own M3U playlist."
            return
        }
        usingDemo = false
        showLoading()
        executor.execute {
            try {
                val text = download(url)
                val parsed = M3uParser.parse(text)
                runOnUiThread {
                    if (parsed.isEmpty()) {
                        showError("No channels found in that playlist.\nCheck the URL and try again.")
                    } else {
                        allChannels = parsed
                        showContent()
                    }
                }
            } catch (e: Exception) {
                runOnUiThread {
                    showError("Could not load the playlist.\n${e.message ?: "Network error"}")
                }
            }
        }
    }

    private fun download(urlString: String): String {
        val connection = URL(urlString).openConnection() as HttpURLConnection
        connection.connectTimeout = 15_000
        connection.readTimeout = 20_000
        connection.setRequestProperty("User-Agent", "MyIptvTv/1.0")
        connection.instanceFollowRedirects = true
        return connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
    }

    // -------------------------------------------------------------------- UI

    private fun showLoading() {
        progress.visibility = View.VISIBLE
        errorBox.visibility = View.GONE
    }

    private fun showError(message: String) {
        progress.visibility = View.GONE
        errorBox.visibility = View.VISIBLE
        tvError.text = message
        tvStatus.text = ""
        findViewById<Button>(R.id.btnRetry).requestFocus()
    }

    private fun showContent() {
        progress.visibility = View.GONE
        errorBox.visibility = View.GONE
        selectedCategory = CategoryAdapter.ALL
        favoritesOnly = false
        applyFilters()
    }

    private fun applyFilters() {
        // Build the category list: All + Favorites + Recently Watched + groups.
        val groups = allChannels.map { it.group }.distinct().sorted()
        val categories = mutableListOf(CategoryAdapter.ALL)
        if (allChannels.any { prefs.isFavorite(it) }) categories.add(CategoryAdapter.FAVORITES)
        if (prefs.recentUrls().isNotEmpty()) categories.add(CategoryAdapter.RECENT)
        categories.addAll(groups)
        if (selectedCategory !in categories) selectedCategory = CategoryAdapter.ALL
        categoryAdapter.submit(categories, selectedCategory)

        val query = etSearch.text?.toString()?.trim()?.lowercase() ?: ""
        visibleChannels = allChannels.filter { channel ->
            val categoryOk = when {
                favoritesOnly -> prefs.isFavorite(channel)
                selectedCategory == CategoryAdapter.ALL -> true
                selectedCategory == CategoryAdapter.FAVORITES -> prefs.isFavorite(channel)
                selectedCategory == CategoryAdapter.RECENT ->
                    prefs.recentUrls().contains(channel.streamUrl)
                else -> channel.group == selectedCategory
            }
            val searchOk = query.isEmpty() ||
                channel.name.lowercase().contains(query) ||
                channel.group.lowercase().contains(query)
            categoryOk && searchOk
        }.let { list ->
            if (selectedCategory == CategoryAdapter.RECENT && !favoritesOnly) {
                val order = prefs.recentUrls()
                list.sortedBy { order.indexOf(it.streamUrl) }
            } else list
        }

        channelAdapter.submit(visibleChannels)
        tvStatus.text = when {
            visibleChannels.isEmpty() && favoritesOnly ->
                "No favorites yet. Long-press a channel (or long-press OK on the remote) to add one."
            visibleChannels.isEmpty() -> "No channels match your search/filter."
            usingDemo -> "Demo test streams • ${visibleChannels.size} channels • " +
                "Add your own M3U playlist with the \"Playlist URL\" button."
            else -> "${visibleChannels.size} of ${allChannels.size} channels" +
                if (favoritesOnly) " • Favorites" else ""
        }
    }

    private fun showPlaylistDialog() {
        val input = EditText(this).apply {
            hint = "https://example.com/playlist.m3u"
            setText(prefs.playlistUrl)
            setSingleLine(true)
            setPadding(48, 32, 48, 32)
        }
        AlertDialog.Builder(this)
            .setTitle("M3U Playlist URL")
            .setMessage("Paste your M3U playlist link. Only use playlists you have the rights to watch. Leave empty to use the demo streams.")
            .setView(input)
            .setPositiveButton("Save & Load") { _, _ ->
                prefs.playlistUrl = input.text.toString().trim()
                loadChannels()
            }
            .setNegativeButton("Cancel", null)
            .setNeutralButton("Use Demo") { _, _ ->
                prefs.playlistUrl = ""
                loadChannels()
            }
            .show()
    }

    private fun openPlayer(channel: Channel) {
        prefs.addRecent(channel)
        ChannelStore.channels = visibleChannels
        ChannelStore.startIndex = visibleChannels.indexOf(channel).coerceAtLeast(0)
        startActivity(Intent(this, PlayerActivity::class.java))
    }
}
