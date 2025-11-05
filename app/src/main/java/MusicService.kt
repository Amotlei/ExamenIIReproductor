package com.example.spotifychafa

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Binder
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.parse.ParseQuery

class MusicService : Service() {
    private val binder = MusicBinder()
    private lateinit var player: ExoPlayer
    private var currentSong: Song? = null

    // Constantes para el canal de notificación
    companion object {
        const val CHANNEL_ID = "music_channel"
        const val NOTIFICATION_ID = 1
        const val ACTION_PLAY = "PLAY"
        const val ACTION_PAUSE = "PAUSE"
        const val ACTION_STOP = "STOP"
        const val ACTION_PLAY_FIRST = "PLAY_FIRST"
    }

    inner class MusicBinder : Binder() {
        fun getService(): MusicService = this@MusicService
    }

    override fun onCreate() {
        super.onCreate()
        Log.d("MusicService", "Service created")
        initializePlayer()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Log.d("MusicService", "onStartCommand: ${intent?.action}")

        when (intent?.action) {
            ACTION_PLAY -> play()
            ACTION_PAUSE -> pause()
            ACTION_STOP -> stopPlayback()
            ACTION_PLAY_FIRST -> playFirstSong()
        }


        startForeground(NOTIFICATION_ID, createNotification())

        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder = binder

    private fun initializePlayer() {
        player = ExoPlayer.Builder(this).build()

        player.addListener(object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                when (playbackState) {
                    Player.STATE_READY -> {
                        Log.d("MusicService", "Player ready")
                        updateNotification()
                    }
                    Player.STATE_ENDED -> {
                        Log.d("MusicService", "Playback ended")
                        updateNotification()
                    }
                }
            }
        })
    }

    private fun createNotificationChannel() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Music Player",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Music playback controls"
            }

            val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun createNotification(): Notification {
        val playIntent = Intent(this, MusicService::class.java).apply {
            action = ACTION_PLAY
        }
        val pauseIntent = Intent(this, MusicService::class.java).apply {
            action = ACTION_PAUSE
        }
        val stopIntent = Intent(this, MusicService::class.java).apply {
            action = ACTION_STOP
        }

        val playPending = PendingIntent.getService(
            this, 0, playIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val pausePending = PendingIntent.getService(
            this, 1, pauseIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val stopPending = PendingIntent.getService(
            this, 2, stopIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val title = currentSong?.getTitle() ?: "Sin canción"

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("SpotifyChafa")
            .setContentText(title)
            .setSmallIcon(R.drawable.ic_music_note)
            .addAction(R.drawable.ic_play, "Play", playPending)
            .addAction(R.drawable.ic_pause, "Pause", pausePending)
            .addAction(R.drawable.ic_stop, "Stop", stopPending)
            .setOngoing(true)
            .build()
    }

    private fun updateNotification() {
        val notification = createNotification()
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(NOTIFICATION_ID, notification)
    }

    fun playFirstSong() {
        Log.d("MusicService", "Playing first song")
        val query = ParseQuery.getQuery(Song::class.java)
        query.findInBackground { results, e ->
            if (e == null && results != null && results.isNotEmpty()) {
                val firstSong = results[0]
                playSong(firstSong)
            } else {
                Log.e("MusicService", "Error loading songs: ${e?.message}")
            }
        }
    }

    private fun playSong(song: Song) {
        currentSong = song
        val audioUrl = song.getAudioUrl()
        if (!audioUrl.isNullOrBlank()) {
            val mediaItem = MediaItem.fromUri(audioUrl)
            player.setMediaItem(mediaItem)
            player.prepare()
            player.play()

            // Guardar en preferencias para el widget
            val prefs = getSharedPreferences("PlayerPrefs", Context.MODE_PRIVATE)
            prefs.edit().apply {
                putString("currentSongTitle", song.getTitle())
                putString("currentSongId", song.objectId)
                apply()
            }

            updateNotification()
            updateWidget()
        }
    }

    fun play() {
        if (player.playbackState == Player.STATE_IDLE && currentSong == null) {
            playFirstSong()
        } else if (player.playbackState == Player.STATE_READY) {
            player.play()
        }
        updateNotification()
    }

    fun pause() {
        player.pause()
        updateNotification()
    }

    fun stopPlayback() {
        player.stop()
        updateNotification()
    }

    fun isPlaying(): Boolean = player.isPlaying

    fun getCurrentSong(): Song? = currentSong

    private fun updateWidget() {
        val intent = Intent(this, PlayerWidget::class.java).apply {
            action = "android.appwidget.action.APPWIDGET_UPDATE"
        }
        sendBroadcast(intent)
    }

    override fun onDestroy() {
        super.onDestroy()
        player.release()
        Log.d("MusicService", "Service destroyed")
    }
}