package com.example.spotifychafa

import com.parse.ParseClassName
import com.parse.ParseFile
import com.parse.ParseObject

@ParseClassName("Song")
class Song : ParseObject() {

    fun getTitle(): String = getString("title") ?: ""
    fun getDuration(): Int = getInt("duration")


    fun getAudioFile(): ParseFile? = getParseFile("file")
    fun getAudioUrl(): String? = getAudioFile()?.url


    fun getIconFile(): ParseFile? = getParseFile("icon")
    fun getIconUrl(): String? = getIconFile()?.url
}