package com.example.spotifychafa

import android.content.Context
import android.os.Bundle
import android.util.Log
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import coil.load
import com.parse.ParseQuery

class PlayerActivity : AppCompatActivity() {
    private lateinit var player: ExoPlayer
    private lateinit var playerView: PlayerView
    private lateinit var artworkView: ImageView
    private lateinit var btnPlay: ImageButton
    private lateinit var btnPause: ImageButton
    private lateinit var btnStop: ImageButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_player)

        playerView = findViewById(R.id.player_view)
        artworkView = findViewById(R.id.song_artwork)
        btnPlay = findViewById(R.id.btn_play)
        btnPause = findViewById(R.id.btn_pause)
        btnStop = findViewById(R.id.btn_stop)


        initializePlayer()

        val songId = intent.getStringExtra("songId")
        if (songId != null) {
            loadSong(songId)
        } else {
            Toast.makeText(this, "Error: No se encontró la canción", Toast.LENGTH_SHORT).show()
            finish()
        }

        setupButtonListeners()
    }

    private fun initializePlayer() {
        player = ExoPlayer.Builder(this)
            .setSeekBackIncrementMs(5000)
            .setSeekForwardIncrementMs(5000)
            .build()

        playerView.player = player


        player.addListener(object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                when (playbackState) {
                    Player.STATE_BUFFERING -> {
                        Log.d("PlayerActivity", "Buffering...")
                    }
                    Player.STATE_READY -> {
                        Log.d("PlayerActivity", "Reproductor listo")
                        updateButtonStates()
                    }
                    Player.STATE_ENDED -> {
                        Log.d("PlayerActivity", "Reproducción terminada")
                        updateButtonStates()
                    }
                    Player.STATE_IDLE -> {
                        Log.d("PlayerActivity", "Reproductor inactivo")
                        updateButtonStates()
                    }
                }
            }

            // CORRECCIÓN: Método correcto para manejar errores
            override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
                Log.e("PlayerActivity", "Error del reproductor: ${error.errorCodeName}")
                Toast.makeText(this@PlayerActivity, "Error al reproducir el audio: ${error.errorCodeName}", Toast.LENGTH_LONG).show()
                updateButtonStates()
            }
        })
    }

    private fun loadSong(songId: String) {
        val query = ParseQuery.getQuery(Song::class.java)
        query.getInBackground(songId) { song, e ->
            if (song != null && e == null) {
                val audioUrl = song.getAudioUrl()
                if (!audioUrl.isNullOrBlank()) {
                    try {
                        val mediaItem = MediaItem.fromUri(audioUrl)
                        player.setMediaItem(mediaItem)
                        player.prepare()


                        val iconUrl = song.getIconUrl()
                        if (!iconUrl.isNullOrBlank()) {
                            artworkView.load(iconUrl) {
                                placeholder(R.drawable.ic_music_note)
                                error(R.drawable.ic_music_note)
                            }
                        } else {
                            artworkView.setImageResource(R.drawable.ic_music_note)
                        }


                        val prefs = getSharedPreferences("PlayerPrefs", Context.MODE_PRIVATE)
                        prefs.edit().putString("currentSongTitle", song.getTitle()).apply()


                        updateWidget()

                    } catch (ex: Exception) {
                        Log.e("PlayerActivity", "Error al configurar media: ${ex.message}")
                        Toast.makeText(this, "Error al cargar el audio", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Toast.makeText(this, "URL de audio no disponible", Toast.LENGTH_SHORT).show()
                }
            } else {
                Log.e("PlayerActivity", "Error al cargar canción: ${e?.message}")
                Toast.makeText(this, "Error al cargar la canción", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupButtonListeners() {
        btnPlay.setOnClickListener {
            if (player.playbackState != Player.STATE_READY) {

                player.prepare()
            }
            player.play()
            updateButtonStates()
        }

        btnPause.setOnClickListener {
            player.pause()
            updateButtonStates()
        }

        btnStop.setOnClickListener {
            player.stop()
            updateButtonStates()
        }
    }

    private fun updateButtonStates() {
        val isPlaying = player.isPlaying
        val isPlaybackReady = player.playbackState == Player.STATE_READY

        btnPlay.isEnabled = !isPlaying && isPlaybackReady
        btnPause.isEnabled = isPlaying
        btnStop.isEnabled = isPlaybackReady


        btnPlay.alpha = if (btnPlay.isEnabled) 1.0f else 0.5f
        btnPause.alpha = if (btnPause.isEnabled) 1.0f else 0.5f
        btnStop.alpha = if (btnStop.isEnabled) 1.0f else 0.5f
    }

    private fun updateWidget() {
        try {
            val intent = android.content.Intent(this, PlayerWidget::class.java)
            intent.action = android.appwidget.AppWidgetManager.ACTION_APPWIDGET_UPDATE
            sendBroadcast(intent)
        } catch (e: Exception) {
            Log.e("PlayerActivity", "Error al actualizar widget: ${e.message}")
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::player.isInitialized) {
            player.release()
        }
    }
}