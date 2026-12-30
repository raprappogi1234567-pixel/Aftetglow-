package com.afterglow.music

import android.content.Context
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.net.URLEncoder

class AfterglowPlayer(context: Context) {
    private val player = ExoPlayer.Builder(context).build()
    private val client = OkHttpClient()
    fun play(track: Track) {
        val url = "https://discoveryprovider.audius.co/v1/tracks/${track.id}/stream?app_name=Afterglow"
        player.setMediaItem(MediaItem.fromUri(url))
        player.prepare()
        player.play()
    }
    fun pause() = player.pause()
    fun resume() = player.play()
    fun isPlaying() = player.isPlaying

    suspend fun search(term: String): List<Track> = withContext(Dispatchers.IO) {
        try {
            val encoded = URLEncoder.encode(term, "UTF-8")
            val request = Request.Builder().url("https://discoveryprovider.audius.co/v1/tracks/search?query=$encoded&limit=30&app_name=Afterglow").build()
            client.newCall(request).execute().use { response ->
                if(!response.isSuccessful) return@withContext emptyList()
                val root = JSONObject(response.body?.string() ?: return@withContext emptyList())
                val data = root.optJSONArray("data") ?: return@withContext emptyList()
                (0 until data.length()).mapNotNull { i ->
                    val obj = data.optJSONObject(i) ?: return@mapNotNull null
                    val user = obj.optJSONObject("user")
                    Track(obj.optString("id"), obj.optString("title","Untitled"), user?.optString("name") ?: "Audius artist", obj.optString("artwork"))
                }
            }
        } catch (_: Exception) { emptyList() }
    }
}
