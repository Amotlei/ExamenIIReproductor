package com.example.spotifychafa

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.util.Log
import android.widget.RemoteViews

class PlayerWidget : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (widgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, widgetId)
        }
    }

    private fun updateAppWidget(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int
    ) {
        val views = RemoteViews(context.packageName, R.layout.widget_player)


        val mainIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }

        val mainPending = PendingIntent.getActivity(
            context,
            0,
            mainIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )


        views.setOnClickPendingIntent(R.id.widget_container, mainPending)


        val prefs = context.getSharedPreferences("PlayerPrefs", Context.MODE_PRIVATE)
        val title = prefs.getString("currentSongTitle", "Toca para abrir")
        views.setTextViewText(R.id.widget_title, title ?: "Toca para abrir")

        appWidgetManager.updateAppWidget(appWidgetId, views)

        Log.d("PlayerWidget", "Widget actualizado: $title")
    }

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        Log.d("PlayerWidget", "Widget habilitado")
    }

    override fun onDisabled(context: Context) {
        super.onDisabled(context)
        Log.d("PlayerWidget", "Widget deshabilitado")
    }
}