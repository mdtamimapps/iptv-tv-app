package com.example.myiptvtv

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.KeyEvent
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView

/**
 * Full-screen playback with Media3 ExoPlayer (HLS / DASH / MP4 auto-detected).
 *
 * Remote keys:
 *  - OK / Play-Pause : play / pause
 *  - D-pad Up / Channel Up   : next channel
 *  - D-pad Down / Channel Down: previous channel
 *  - Back : return to the channel list
 */
class PlayerActivity : AppCompatActivity() {

    private var player: ExoPlayer? = null
    private lateinit var playerView: PlayerView
    private lateinit var tvChannelName: TextView
    private lateinit var errorBox: LinearLayout
    private lateinit var tvError: TextView

    private val channels: List<Channel> get() = ChannelStore.channels
    private var index: Int = 0

    private val handler = Handler(Looper.getMainLooper())
    private val hideOverlay = Runnable { tvChannelName.visibility = View.GONE }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_player)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        hideSystemBars()

        playerView = findViewById(R.id.playerView)
        tvChannelName = findViewById(R.id.tvChannelName)
        errorBox = findViewById(R.id.playerErrorBox)
        tvError = findViewById(R.id.tvPlayerError)
        findViewById<Button>(R.id.btnPlayerRetry).setOnClickListener { playCurrent() }

        index = ChannelStore.startIndex
        if (channels.isEmpty()) {
            finish()
            return
        }
        initializePlayer()
    }

    private fun initializePlayer() {
        val exoPlayer = ExoPlayer.Builder(this).build()
        player = exoPlayer
        playerView.player = exoPlayer
        playerView.useController = true
        exoPlayer.addListener(object : Player.Listener {
            override fun onPlayerError(error: PlaybackException) {
                tvError.text = "Could not play this channel.\n" +
                    (error.message ?: "Stream error") +
                    "\n\nPress Up/Down to try another channel."
                errorBox.visibility = View.VISIBLE
                findViewById<Button>(R.id.btnPlayerRetry).requestFocus()
            }

            override fun onPlaybackStateChanged(state: Int) {
                if (state == Player.STATE_READY) errorBox.visibility = View.GONE
            }
        })
        playCurrent()
    }

    private fun playCurrent() {
        val channel = channels.getOrNull(index) ?: return
        errorBox.visibility = View.GONE
        Prefs(this).addRecent(channel)

        tvChannelName.text = "${index + 1}. ${channel.name}"
        tvChannelName.visibility = View.VISIBLE
        handler.removeCallbacks(hideOverlay)
        handler.postDelayed(hideOverlay, 3500)

        player?.apply {
            setMediaItem(MediaItem.fromUri(channel.streamUrl))
            prepare()
            playWhenReady = true
        }
    }

    private fun nextChannel() {
        if (channels.isEmpty()) return
        index = (index + 1) % channels.size
        playCurrent()
    }

    private fun previousChannel() {
        if (channels.isEmpty()) return
        index = (index - 1 + channels.size) % channels.size
        playCurrent()
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        return when (keyCode) {
            KeyEvent.KEYCODE_DPAD_UP, KeyEvent.KEYCODE_CHANNEL_UP,
            KeyEvent.KEYCODE_MEDIA_NEXT -> {
                nextChannel(); true
            }
            KeyEvent.KEYCODE_DPAD_DOWN, KeyEvent.KEYCODE_CHANNEL_DOWN,
            KeyEvent.KEYCODE_MEDIA_PREVIOUS -> {
                previousChannel(); true
            }
            KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE, KeyEvent.KEYCODE_SPACE -> {
                player?.let { if (it.isPlaying) it.pause() else it.play() }
                true
            }
            else -> super.onKeyDown(keyCode, event)
        }
    }

    override fun onStart() {
        super.onStart()
        if (player == null && channels.isNotEmpty()) initializePlayer()
    }

    override fun onStop() {
        super.onStop()
        releasePlayer()
    }

    override fun onDestroy() {
        handler.removeCallbacks(hideOverlay)
        releasePlayer()
        super.onDestroy()
    }

    private fun releasePlayer() {
        playerView.player = null
        player?.release()
        player = null
    }

    private fun hideSystemBars() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowInsetsControllerCompat(window, window.decorView).apply {
            hide(WindowInsetsCompat.Type.systemBars())
            systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
    }
}
