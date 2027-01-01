package com.echox.app

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.echox.app.data.SampleLibrary
import com.echox.app.model.Track

private val Ink = Color(0xFF101116)
private val Panel = Color(0xFF1A1C24)
private val Muted = Color(0xFF9A9CAA)
private val Accent = Color(0xFFB6A4FF)

@Composable
fun EchoXApp() {
    var selectedTab by remember { mutableStateOf("Listen") }
    MaterialTheme(colorScheme = darkColorScheme(
        background = Ink, surface = Panel, primary = Accent,
        onBackground = Color(0xFFF4F2FA), onSurface = Color(0xFFF4F2FA)
    )) {
        Surface(Modifier.fillMaxSize(), color = Ink) {
            Column(Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 22.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text("ECHOX", color = Accent, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
                        Text("Your sound, your space.", color = Muted, fontSize = 13.sp)
                    }
                    Text("•••", color = Muted, fontSize = 22.sp)
                }
                Spacer(Modifier.height(34.dp))
                Text(if (selectedTab == "Library") "Your library" else "Good music. No noise.", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(8.dp))
                Text(if (selectedTab == "Library") "A home for everything you listen to." else "Pick a track and settle into the moment.", color = Muted, fontSize = 14.sp)
                Spacer(Modifier.height(26.dp))
                Text("RECENTLY ADDED", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.8.sp)
                Spacer(Modifier.height(12.dp))
                LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(SampleLibrary.tracks, key = { it.id }) { track ->
                        TrackRow(track) { selectedTab = "Now playing" }
                    }
                }
                Row(Modifier.fillMaxWidth().background(Color(0xFF242331), RoundedCornerShape(16.dp)).padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("READY WHEN YOU ARE", color = Accent, fontSize = 9.sp, letterSpacing = 1.4.sp, fontWeight = FontWeight.Bold)
                        Text("Choose a song to begin", color = Color.White, fontSize = 13.sp)
                    }
                    Text("▶", color = Accent, fontSize = 18.sp)
                }
                Spacer(Modifier.height(14.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    listOf("Listen", "Library", "Search").forEach { tab ->
                        Text(tab, color = if (selectedTab == tab) Accent else Muted, fontSize = 13.sp,
                            fontWeight = if (selectedTab == tab) FontWeight.SemiBold else FontWeight.Normal,
                            modifier = Modifier.clickable { selectedTab = tab }.padding(10.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun TrackRow(track: Track, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(14.dp)).clickable(onClick = onClick).padding(12.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Surface(Modifier.size(44.dp), shape = RoundedCornerShape(10.dp), color = Color(0xFF302B42)) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Surface(Modifier.size(12.dp), shape = CircleShape, color = Accent) {}
            }
        }
        Column(Modifier.weight(1f).padding(start = 12.dp)) {
            Text(track.title, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            Text(track.artist, color = Muted, fontSize = 12.sp)
        }
        Text(track.durationLabel, color = Muted, fontSize = 12.sp)
    }
}
