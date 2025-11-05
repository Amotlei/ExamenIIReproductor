package com.example.spotifychafa

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import android.widget.Toast

class MusicBroadcastReceiver : BroadcastReceiver() {

    companion object {
        const val ACTION_PLAY_PAUSE = "ACTION_PLAY_PAUSE"
        const val ACTION_STOP = "ACTION_STOP"
        const val ACTION_PLAY_FIRST = "ACTION_PLAY_FIRST"
        const val ACTION_UPDATE_WIDGET = "ACTION_UPDATE_WIDGET" // Agregar esta línea
    }

    override fun onReceive(context: Context, intent: Intent?) {
        Log.d("MusicBroadcastReceiver", "Action received: ${intent?.action}")

        val serviceIntent = Intent(context, MusicService::class.java)

        when (intent?.action) {
            ACTION_PLAY_PAUSE -> {
                Log.d("MusicBroadcastReceiver", "Play/Pause action")

                context.startForegroundService(serviceIntent.apply {
                    action = MusicService.ACTION_PLAY
                })
                Toast.makeText(context, "Reproduciendo", Toast.LENGTH_SHORT).show()
            }
            ACTION_STOP -> {
                Log.d("MusicBroadcastReceiver", "Stop action")
                context.startForegroundService(serviceIntent.apply {
                    action = MusicService.ACTION_STOP
                })
                Toast.makeText(context, "Detenido", Toast.LENGTH_SHORT).show()
            }
            ACTION_PLAY_FIRST -> {
                Log.d("MusicBroadcastReceiver", "Play first song action")
                context.startForegroundService(serviceIntent.apply {
                    action = MusicService.ACTION_PLAY_FIRST
                })
                Toast.makeText(context, "Reproduciendo primera canción", Toast.LENGTH_SHORT).show()
            }
            ACTION_UPDATE_WIDGET -> {
                Log.d("MusicBroadcastReceiver", "Update widget action")

                updateWidget(context)
            }
        }
    }

    private fun updateWidget(context: Context) {
        try {
            val intent = Intent(context, PlayerWidget::class.java).apply {
                action = "android.appwidget.action.APPWIDGET_UPDATE"
            }
            context.sendBroadcast(intent)
        } catch (e: Exception) {
            Log.e("MusicBroadcastReceiver", "Error updating widget: ${e.message}")
        }
    }
}