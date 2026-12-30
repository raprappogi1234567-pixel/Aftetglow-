package com.afterglow.music

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

private val Ink = Color(0xFF090B10)
private val Panel = Color(0xFF171B24)
private val Mint = Color(0xFFB8F2D0)
private val Soft = Color(0xFF9AA4B2)

data class Track(val id:String, val title:String, val artist:String, val artwork:String = "")

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val player = AfterglowPlayer(this)
        setContent { AfterglowApp(player) }
    }
}

@Composable
fun AfterglowApp(player: AfterglowPlayer) {
    var tab by remember { mutableStateOf("Home") }
    var query by remember { mutableStateOf("") }
    var tracks by remember { mutableStateOf(emptyList<Track>()) }
    var saved by remember { mutableStateOf(emptyList<Track>()) }
    var current by remember { mutableStateOf<Track?>(null) }
    var loading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    MaterialTheme(colorScheme = darkColorScheme(background = Ink, surface = Panel, primary = Mint)) {
        Column(Modifier.fillMaxSize().background(Ink).padding(horizontal = 18.dp)) {
            Spacer(Modifier.height(22.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("AFTERGLOW", color = Mint, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
                    Text(when(tab) { "Search" -> "Find your sound"; "Library" -> "Your collection"; "Downloads" -> "Saved for later"; else -> "Feel every moment" }, color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.Bold)
                }
                Icon(Icons.Default.GraphicEq, null, tint = Mint, modifier = Modifier.size(30.dp))
            }
            Spacer(Modifier.height(18.dp))
            when(tab) {
                "Search" -> {
                    OutlinedTextField(value=query, onValueChange={query=it}, modifier=Modifier.fillMaxWidth(), placeholder={Text("Artists, songs, moods…", color=Soft)}, singleLine=true, shape=RoundedCornerShape(16.dp), trailingIcon={ IconButton(onClick={
                        if(query.isNotBlank()) scope.launch { loading=true; tracks=player.search(query); loading=false }
                    }) { Icon(Icons.Default.Search, "Search", tint=Mint) } })
                    Spacer(Modifier.height(12.dp))
                    if(loading) CircularProgressIndicator(color=Mint)
                    TrackList(tracks, current, onPlay={ t -> current=t; player.play(t) }, onSave={t->if(saved.none{it.id==t.id}) saved=saved+t})
                }
                "Library" -> {
                    Text("Your saved tracks", color=Soft)
                    Spacer(Modifier.height(10.dp))
                    TrackList(saved, current, onPlay={t->current=t;player.play(t)}, onSave={})
                }
                "Downloads" -> {
                    Text("Offline downloads are being prepared. Only tracks whose providers permit downloads can be stored here.", color=Soft, lineHeight=22.sp)
                    Spacer(Modifier.height(14.dp))
                    TrackList(saved, current, onPlay={t->current=t;player.play(t)}, onSave={})
                }
                else -> {
                    Text("A place for the songs that move you.", color=Soft, fontSize=15.sp)
                    Spacer(Modifier.height(22.dp))
                    Box(Modifier.fillMaxWidth().height(150.dp).background(Panel, RoundedCornerShape(22.dp)).padding(18.dp)) {
                        Column(Modifier.align(Alignment.CenterStart)) {
                            Text("YOUR SOUND. YOUR SPACE.", color=Mint, fontWeight=FontWeight.Bold, letterSpacing=1.sp)
                            Spacer(Modifier.height(8.dp))
                            Text("Discover independent music and build your own library.", color=Color.White, fontSize=18.sp, fontWeight=FontWeight.SemiBold)
                        }
                    }
                    Spacer(Modifier.height(20.dp))
                    Text("Start listening", color=Color.White, fontSize=20.sp, fontWeight=FontWeight.Bold)
                    Spacer(Modifier.height(10.dp))
                    listOf("Christian worship","OPM","Hip-hop & R&B","Chill / late night").forEach { mood ->
                        Row(Modifier.fillMaxWidth().padding(vertical=5.dp).background(Panel, RoundedCornerShape(14.dp)).clickable { tab="Search"; query=mood }.padding(16.dp), verticalAlignment=Alignment.CenterVertically) {
                            Text(mood, color=Color.White, modifier=Modifier.weight(1f), fontWeight=FontWeight.Medium)
                            Icon(Icons.Default.ArrowForward, null, tint=Mint)
                        }
                    }
                }
            }
            Spacer(Modifier.weight(1f))
            current?.let { t ->
                Row(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(16.dp)).padding(12.dp), verticalAlignment=Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) { Text(t.title, color=Color.White, fontWeight=FontWeight.Bold, maxLines=1); Text(t.artist, color=Soft, fontSize=12.sp, maxLines=1) }
                    IconButton(onClick={ if(player.isPlaying()) player.pause() else player.resume() }) { Icon(if(player.isPlaying()) Icons.Default.Pause else Icons.Default.PlayArrow, "Play or pause", tint=Mint) }
                }
                Spacer(Modifier.height(8.dp))
            }
            Row(Modifier.fillMaxWidth().padding(bottom=12.dp), horizontalArrangement=Arrangement.SpaceAround) {
                listOf("Home","Search","Library","Downloads").forEach { name ->
                    Column(horizontalAlignment=Alignment.CenterHorizontally, modifier=Modifier.clickable { tab=name }.padding(5.dp)) {
                        Icon(when(name) { "Home"->Icons.Default.Home; "Search"->Icons.Default.Search; "Library"->Icons.Default.LibraryMusic; else->Icons.Default.Download }, name, tint=if(tab==name) Mint else Soft)
                        Text(name, color=if(tab==name) Mint else Soft, fontSize=10.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun TrackList(items:List<Track>, current:Track?, onPlay:(Track)->Unit, onSave:(Track)->Unit) {
    LazyColumn(verticalArrangement=Arrangement.spacedBy(8.dp)) {
        items(items) { track ->
            Row(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(14.dp)).clickable { onPlay(track) }.padding(12.dp), verticalAlignment=Alignment.CenterVertically) {
                Box(Modifier.size(44.dp).background(Color(0xFF27352F), RoundedCornerShape(10.dp)), contentAlignment=Alignment.Center) { Icon(Icons.Default.MusicNote, null, tint=Mint) }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) { Text(track.title, color=Color.White, fontWeight=FontWeight.SemiBold, maxLines=1); Text(track.artist, color=Soft, fontSize=12.sp, maxLines=1) }
                IconButton(onClick={onSave(track)}) { Icon(Icons.Default.Download, "Save track", tint=Mint) }
            }
        }
        if(items.isEmpty()) item { Text("Search for a track to get started.", color=Soft, modifier=Modifier.padding(12.dp)) }
    }
}
