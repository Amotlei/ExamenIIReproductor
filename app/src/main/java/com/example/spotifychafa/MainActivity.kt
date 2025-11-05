package com.example.spotifychafa

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.parse.ParseQuery

class MainActivity : AppCompatActivity() {
    private val songs = mutableListOf<Song>()
    private lateinit var adapter: SongAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val recycler = findViewById<RecyclerView>(R.id.recycler_view)
        recycler.layoutManager = LinearLayoutManager(this)

        adapter = SongAdapter(songs) { song ->
            val intent = Intent(this, PlayerActivity::class.java)
            intent.putExtra("songId", song.objectId)
            startActivity(intent)
        }
        recycler.adapter = adapter


        val query = ParseQuery.getQuery(Song::class.java)
        query.findInBackground { results, e ->
            if (e == null && results != null) {
                songs.clear()
                songs.addAll(results.filterIsInstance<Song>())
                adapter.notifyDataSetChanged()
            } else {
                Log.e("ParseError", "Error al obtener canciones: ${e?.message}")
            }
        }
    }
}