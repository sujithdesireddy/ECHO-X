package com.echox.app

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import com.echox.app.model.Track

private val Ink = Color(0xFF101116)
private val Panel = Color(0xFF1A1C24)
private val Muted = Color(0xFF9A9CAA)
private val Accent = Color(0xFFB6A4FF)

private enum class AppTab(val label: String) {
    LISTEN("Listen"),
    LIBRARY("Library"),
    SEARCH("Search"),
    NOW_PLAYING("Playing"),
    SETTINGS("Settings")
}

@Composable
fun EchoXApp(
    onScanLibrary: (((List<Track>) -> Unit) -> Unit)? = null,
    onTogglePlayback: ((Track) -> Unit)? = null
) {
    var selectedTab by remember { mutableStateOf(AppTab.LISTEN) }
    var selectedTrack by remember { mutableStateOf<Track?>(null) }
    var libraryTracks by remember { mutableStateOf(emptyList<Track>()) }
    var searchQuery by remember { mutableStateOf("") }

    MaterialTheme(
        colorScheme = darkColorScheme(
            background = Ink,
            surface = Panel,
            primary = Accent,
            onBackground = Color(0xFFF4F2FA),
            onSurface = Color(0xFFF4F2FA)
        )
    ) {
        Surface(modifier = Modifier.fillMaxSize(), color = Ink) {
            Column(
                modifier = Modifier.fillMaxSize().padding(horizontal = 22.dp, vertical = 20.dp)
            ) {
                Header()
                Spacer(Modifier.height(30.dp))

                when (selectedTab) {
                    AppTab.LISTEN -> {
                        ScreenHeading("Good music. No noise.", "A quieter place for the music you love.")
                        Spacer(Modifier.height(24.dp))
                        ScreenHeading("Your music", "Your collection, ready when you are.")
                        Spacer(Modifier.height(12.dp))
                        if (onScanLibrary != null) {
                            ScanLibraryAction {
                                onScanLibrary { scanned -> libraryTracks = scanned }
                            }
                            Spacer(Modifier.height(10.dp))
                        }
                        if (libraryTracks.isEmpty()) {
                            EmptyState("Your first listen starts here", "Scan your music folder or device to build your library.")
                        } else {
                            TrackList(libraryTracks.take(8)) { selectedTrack = it }
                        }
                    }
                    AppTab.LIBRARY -> {
                        ScreenHeading("Your library", "Your collection, organized your way.")
                        Spacer(Modifier.height(12.dp))
                        if (onScanLibrary != null) {
                            Text(
                                "SCAN THIS DEVICE  ↗",
                                color = Accent,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.2.sp,
                                modifier = Modifier.clickable {
                                    onScanLibrary { scanned -> libraryTracks = scanned }
                                }.padding(vertical = 10.dp)
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        if (libraryTracks.isEmpty()) {
                            EmptyState("Your library is waiting", "Scan this device to find your local music.")
                        } else {
                            TrackList(libraryTracks) { selectedTrack = it }
                        }
                    }
                    AppTab.SEARCH -> {
                        ScreenHeading("Find your sound", "Search your music collection.")
                        Spacer(Modifier.height(14.dp))
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            placeholder = { Text("Search songs, artists, albums…", color = Muted) },
                            shape = RoundedCornerShape(14.dp)
                        )
                        Spacer(Modifier.height(14.dp))
                        val matches = libraryTracks.filter {
                            it.title.contains(searchQuery, ignoreCase = true) ||
                                it.artist.contains(searchQuery, ignoreCase = true) ||
                                it.album.contains(searchQuery, ignoreCase = true)
                        }
                        if (libraryTracks.isEmpty()) {
                            EmptyState("No local library yet", "Scan your device from the Library tab first.")
                        } else {
                            TrackList(matches) { selectedTrack = it }
                        }
                    }
                    AppTab.NOW_PLAYING -> {
                        ScreenHeading("Now playing", if (onTogglePlayback != null) "Choose PLAY / PAUSE from the mini player." else "Windows playback integration is coming next.")
                        Spacer(Modifier.height(30.dp))
                        if (selectedTrack == null) {
                            EmptyState("Nothing selected yet", "Choose a track from your library.")
                        } else {
                            TrackDetail(selectedTrack!!)
                        }
                    }
                    AppTab.SETTINGS -> {
                        ScreenHeading("Settings", "Simple controls. Your music stays yours.")
                        Spacer(Modifier.height(18.dp))
                        SettingRow("Library", "Local-first. No account required.")
                        SettingRow("Privacy", "Your collection stays on your device.")
                        SettingRow("Playback", "Android Media3 and a provisional Windows VLC adapter are connected.")
                        SettingRow("Appearance", "EchoX dark theme preview")
                    }
                }

                Spacer(Modifier.weight(1f))
                if (selectedTrack != null) {
                    MiniPlayer(selectedTrack!!, onOpen = { selectedTab = AppTab.NOW_PLAYING }, onPlay = onTogglePlayback)
                    Spacer(Modifier.height(12.dp))
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AppTab.entries.forEach { tab ->
                        Text(
                            text = tab.label,
                            color = if (selectedTab == tab) Accent else Muted,
                            fontSize = 11.sp,
                            fontWeight = if (selectedTab == tab) FontWeight.SemiBold else FontWeight.Normal,
                            modifier = Modifier.clickable { selectedTab = tab }.padding(vertical = 10.dp, horizontal = 3.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun Header() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text("ECHOX", color = Accent, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
            Text("Your sound, your space.", color = Muted, fontSize = 13.sp)
        }
        Text("v0.1", color = Muted, fontSize = 11.sp)
    }
}

@Composable
private fun ScreenHeading(title: String, subtitle: String) {
    Column {
        Text(title, color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(6.dp))
        Text(subtitle, color = Muted, fontSize = 13.sp)
    }
}

@Composable
private fun ScanLibraryAction(onClick: () -> Unit) {
    Text(
        "SCAN YOUR MUSIC  ↗",
        color = Accent,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.2.sp,
        modifier = Modifier.clickable(onClick = onClick).padding(vertical = 10.dp)
    )
}

@Composable
private fun TrackList(tracks: List<Track>, onSelect: (Track) -> Unit) {
    if (tracks.isEmpty()) {
        EmptyState("No matches", "Try another song, artist, or album.")
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(tracks, key = { it.id }) { track ->
                TrackRow(track = track, onClick = { onSelect(track) })
            }
        }
    }
}

@Composable
private fun TrackRow(track: Track, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth()
            .background(Panel, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            modifier = Modifier.size(44.dp),
            shape = RoundedCornerShape(10.dp),
            color = Color(0xFF302B42)
        ) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Surface(Modifier.size(12.dp), shape = CircleShape, color = Accent) {}
            }
        }
        Column(modifier = Modifier.weight(1f).padding(start = 12.dp)) {
            Text(track.title, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            Text(track.artist, color = Muted, fontSize = 12.sp)
        }
        Text(track.durationLabel, color = Muted, fontSize = 12.sp)
    }
}

@Composable
private fun MiniPlayer(track: Track, onOpen: () -> Unit, onPlay: ((Track) -> Unit)?) {
    Row(
        modifier = Modifier.fillMaxWidth()
            .background(Color(0xFF242331), RoundedCornerShape(16.dp))
            .clickable(onClick = onOpen)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text("SELECTED TRACK", color = Accent, fontSize = 9.sp, letterSpacing = 1.4.sp, fontWeight = FontWeight.Bold)
            Text(track.title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
            Text(
                if (onPlay != null && track.sourceUri != null) "Tap PLAY / PAUSE to control audio"
                else "Select a local track from your library",
                color = Muted,
                fontSize = 10.sp
            )
        }
        if (onPlay != null && track.sourceUri != null) {
            Text(
                "PLAY / PAUSE",
                color = Accent,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable { onPlay(track) }.padding(10.dp)
            )
        } else {
            Text("›", color = Accent, fontSize = 24.sp)
        }
    }
}

@Composable
private fun TrackDetail(track: Track) {
    Column(
        modifier = Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(20.dp)).padding(22.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(Modifier.size(150.dp), shape = RoundedCornerShape(24.dp), color = Color(0xFF302B42)) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Surface(Modifier.size(42.dp), shape = CircleShape, color = Accent) {}
            }
        }
        Spacer(Modifier.height(20.dp))
        Text(track.title, color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.SemiBold)
        Text(track.artist, color = Muted, fontSize = 14.sp)
        Spacer(Modifier.height(8.dp))
        Text("Selected track · use the mini player controls", color = Accent, fontSize = 11.sp)
    }
}

@Composable
private fun SettingRow(title: String, description: String) {
    Column(
        modifier = Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(14.dp)).padding(15.dp)
    ) {
        Text(title, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
        Spacer(Modifier.height(4.dp))
        Text(description, color = Muted, fontSize = 12.sp)
    }
    Spacer(Modifier.height(8.dp))
}

@Composable
private fun EmptyState(title: String, subtitle: String) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 30.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(title, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Medium)
        Spacer(Modifier.height(5.dp))
        Text(subtitle, color = Muted, fontSize = 12.sp)
    }
}
