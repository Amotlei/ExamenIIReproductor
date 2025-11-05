package com.example.spotifychafa

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import coil.load

class SongAdapter(
    private val songs: List<Song>,
    private val clickListener: (Song) -> Unit
) : RecyclerView.Adapter<SongAdapter.ViewHolder>() {

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val title: TextView = view.findViewById(R.id.song_title)
        val duration: TextView = view.findViewById(R.id.song_duration)
        val icon: ImageView = view.findViewById(R.id.song_icon)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_song, parent, false)
        val holder = ViewHolder(view)
        view.setOnClickListener {
            val position = holder.bindingAdapterPosition
            if (position != RecyclerView.NO_POSITION) {
                clickListener(songs[position])
            }
        }
        return holder
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val song = songs[position]
        holder.title.text = song.getTitle()
        holder.duration.text = formatDuration(song.getDuration())


        val iconUrl = song.getIconUrl()
        if (!iconUrl.isNullOrBlank()) {
            holder.icon.load(iconUrl) {
                placeholder(R.drawable.ic_music_note)
                error(R.drawable.ic_music_note)
            }
        } else {
            holder.icon.setImageResource(R.drawable.ic_music_note)
        }
    }

    override fun getItemCount() = songs.size

    private fun formatDuration(msOrSec: Int): String {

        val totalSeconds = if (msOrSec > 1000) msOrSec / 1000 else msOrSec
        val min = totalSeconds / 60
        val sec = totalSeconds % 60
        return String.format("%02d:%02d", min, sec)
    }
}