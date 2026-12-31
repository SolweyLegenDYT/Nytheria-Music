package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.MediaItem
import com.example.data.MediaKind
import com.example.playback.PlaybackState
import com.example.ui.components.GlassCard
import com.example.ui.components.MediaArtImage
import com.example.ui.theme.LocalNytheriaTokens

@Composable
fun LibraryScreen(
    playback: PlaybackState,
    onScanDevice: () -> Unit,
    onImportFile: () -> Unit,
    onPlayTrack: (MediaItem) -> Unit,
    onOpenPlayer: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalNytheriaTokens.current
    val tabs = listOf("Todo", "Música", "Videos", "En el Dispositivo")
    var selectedTab by remember { mutableStateOf("Todo") }

    val list = remember(playback.queue, selectedTab) {
        when (selectedTab) {
            "Música" -> playback.queue.filter { it.kind == MediaKind.AUDIO }
            "Videos" -> playback.queue.filter { it.kind == MediaKind.VIDEO }
            "En el Dispositivo" -> playback.queue.filter { it.isLocalDevice }.ifEmpty { playback.queue }
            else -> playback.queue
        }
    }
    val videos = remember(playback.queue) { playback.queue.filter { it.kind == MediaKind.VIDEO } }
    val artists = remember(playback.queue) { playback.queue.groupBy { it.artist }.entries.toList() }
    val folders = remember(playback.queue) { playback.queue.groupBy { it.folder }.entries.toList() }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 12.dp, bottom = 180.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Text("Biblioteca", style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.onBackground)
                Text("MP3 • FLAC • WAV • M4A • MP4 • MKV • MOV", style = MaterialTheme.typography.bodySmall, color = tokens.secondary)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = onScanDevice,
                        colors = ButtonDefaults.buttonColors(containerColor = tokens.accent),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("library_scan_button")
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Escanear celular", maxLines = 1)
                    }
                    Button(
                        onClick = onImportFile,
                        colors = ButtonDefaults.buttonColors(containerColor = tokens.glassSurface),
                        border = BorderStroke(1.dp, tokens.secondary),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("library_import_button")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = tokens.secondary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Importar archivo", color = MaterialTheme.colorScheme.onSurface, maxLines = 1)
                    }
                }
            }
        }

        // Tabs
        item {
            LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(tabs) { tab ->
                    val selected = tab == selectedTab
                    Surface(
                        modifier = Modifier.clickable { selectedTab = tab },
                        shape = RoundedCornerShape(18.dp),
                        color = if (selected) tokens.accent else tokens.glassSurface,
                        border = BorderStroke(1.dp, if (selected) tokens.secondary else tokens.glassBorder)
                    ) {
                        Text(tab, modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp), style = MaterialTheme.typography.labelLarge, color = Color.White)
                    }
                }
            }
        }

        // Netflix-style "Seguir viendo" videos carousel
        if (videos.isNotEmpty() && selectedTab != "Música") {
            item {
                Text("Seguir viendo", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(horizontal = 16.dp))
                Spacer(Modifier.height(8.dp))
                LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(videos, key = { "lib_v_${it.id}" }) { vid ->
                        GlassCard(
                            modifier = Modifier.width(180.dp).clickable {
                                onPlayTrack(vid)
                                onOpenPlayer()
                            }
                        ) {
                            MediaArtImage(vid.coverRes, vid.title, modifier = Modifier.fillMaxWidth().height(102.dp), shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp))
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(vid.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("${vid.format} • ${vid.durationText}", style = MaterialTheme.typography.bodySmall, color = tokens.secondary)
                            }
                        }
                    }
                }
            }
        }

        // Artists Carousel
        item {
            Text("Artistas", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(horizontal = 16.dp))
            Spacer(Modifier.height(8.dp))
            LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(artists) { (artist, items) ->
                    GlassCard(
                        modifier = Modifier.width(116.dp).clickable { onPlayTrack(items.first()) }
                    ) {
                        Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            MediaArtImage(items.first().coverRes, artist, modifier = Modifier.size(64.dp), shape = RoundedCornerShape(32.dp))
                            Spacer(Modifier.height(6.dp))
                            Text(artist, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("${items.size} pistas", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }

        // Folders Carousel
        item {
            Text("Carpetas", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(horizontal = 16.dp))
            Spacer(Modifier.height(8.dp))
            LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(folders) { (folder, items) ->
                    GlassCard(modifier = Modifier.clickable { onPlayTrack(items.first()) }, shape = RoundedCornerShape(16.dp)) {
                        Row(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Folder, contentDescription = null, tint = tokens.accent, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text(folder.substringAfterLast('/'), style = MaterialTheme.typography.labelLarge)
                                Text("${items.size} archivos", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }

        item {
            Text("Recientes (${list.size})", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(horizontal = 16.dp))
        }

        items(list, key = { "lib_${it.id}" }) { item ->
            GlassCard(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).clickable { onPlayTrack(item) },
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    MediaArtImage(item.coverRes, item.title, modifier = Modifier.size(46.dp), shape = RoundedCornerShape(10.dp))
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(item.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("${item.artist} • ${item.album}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Icon(if (item.kind == MediaKind.VIDEO) Icons.Default.Movie else Icons.Default.MusicNote, contentDescription = null, tint = tokens.secondary, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(item.durationText, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}
