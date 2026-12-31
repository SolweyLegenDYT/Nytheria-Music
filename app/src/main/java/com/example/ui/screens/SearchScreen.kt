package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.MediaItem
import com.example.data.MediaKind
import com.example.playback.PlaybackState
import com.example.ui.components.GlassCard
import com.example.ui.components.LiveWaveformBars
import com.example.ui.components.MediaArtImage
import com.example.ui.theme.LocalNytheriaTokens

@Composable
fun SearchScreen(
    playback: PlaybackState,
    onBack: () -> Unit,
    onPlayTrack: (MediaItem) -> Unit,
    onOpenAiDj: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val tokens = LocalNytheriaTokens.current
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf("Todo") }
    val filters = listOf("Todo", "Canciones", "Videos", "Artistas", "Álbumes", "Playlists")
    val quickTags = listOf("EV 1001", "Angel", "KAIRO", "4K", "The Weeknd")

    val results = remember(query, filter, playback.queue) {
        val base = when (filter) {
            "Canciones" -> playback.queue.filter { it.kind == MediaKind.AUDIO }
            "Videos" -> playback.queue.filter { it.kind == MediaKind.VIDEO }
            else -> playback.queue
        }
        val q = query.trim().lowercase()
        if (q.isEmpty()) base
        else base.filter {
            it.title.lowercase().contains(q) ||
                it.artist.lowercase().contains(q) ||
                it.album.lowercase().contains(q) ||
                it.format.lowercase().contains(q) ||
                it.folder.lowercase().contains(q)
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 12.dp, bottom = 180.dp, start = 16.dp, end = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("search_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver", tint = MaterialTheme.colorScheme.onBackground)
                }
                Text("Búsqueda Inteligente", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onBackground, modifier = Modifier.weight(1f))
                IconButton(onClick = onOpenAiDj, modifier = Modifier.testTag("search_ai_button")) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = "DJ AI", tint = tokens.secondary)
                }
            }
        }

        // Giant glowing search field
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Busca canciones, videos o \"EV 1001\"…") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = tokens.secondary) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Default.Close, contentDescription = "Limpiar")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(24.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = tokens.secondary,
                    unfocusedBorderColor = tokens.glassBorder,
                    focusedContainerColor = tokens.glassSurface,
                    unfocusedContainerColor = tokens.glassSurface
                ),
                modifier = Modifier.fillMaxWidth().testTag("search_query_input")
            )
        }

        // Quick Search Suggestion Chips
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(quickTags) { tag ->
                    Surface(
                        modifier = Modifier.clickable { query = tag }.testTag("search_chip_$tag"),
                        shape = RoundedCornerShape(16.dp),
                        color = if (query.equals(tag, ignoreCase = true)) tokens.accent else tokens.glassSurface,
                        border = BorderStroke(1.dp, tokens.glassBorder)
                    ) {
                        Text(tag, modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp), style = MaterialTheme.typography.labelLarge, color = Color.White)
                    }
                }
            }
        }

        // Category Filter Pills
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(filters) { f ->
                    val selected = f == filter
                    Surface(
                        modifier = Modifier.clickable { filter = f },
                        shape = RoundedCornerShape(16.dp),
                        color = if (selected) tokens.secondary.copy(alpha = 0.25f) else Color.Transparent,
                        border = BorderStroke(1.dp, if (selected) tokens.secondary else tokens.glassBorder)
                    ) {
                        Text(f, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), style = MaterialTheme.typography.bodySmall, color = if (selected) tokens.secondary else MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        item {
            Text(
                text = if (query.isBlank()) "${results.size} archivos listos (música + videos)" else "${results.size} coincidencias para \"$query\" (incluye homónimos)",
                style = MaterialTheme.typography.labelLarge,
                color = tokens.secondary
            )
        }

        items(results, key = { "sr_${it.id}" }) { item ->
            val isCurrent = item.id == playback.currentTrack?.id
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onPlayTrack(item) }
                    .testTag("search_result_${item.id}"),
                shape = RoundedCornerShape(18.dp),
                borderColor = if (isCurrent) tokens.accent else null
            ) {
                Row(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    MediaArtImage(item.coverRes, item.title, modifier = Modifier.size(54.dp), shape = RoundedCornerShape(12.dp))
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(
                                if (item.kind == MediaKind.VIDEO) Icons.Default.Movie else Icons.Default.MusicNote,
                                contentDescription = null,
                                tint = if (item.kind == MediaKind.VIDEO) tokens.secondary else tokens.accent,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                item.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = if (isCurrent) tokens.secondary else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text("${item.artist} • ${item.album}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Spacer(Modifier.height(2.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Surface(shape = RoundedCornerShape(6.dp), color = tokens.accent.copy(alpha = 0.28f)) {
                                Text(item.format, modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp), style = MaterialTheme.typography.labelMedium, color = Color.White)
                            }
                            Text(item.sizeText, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    if (isCurrent) {
                        LiveWaveformBars(playback.isPlaying, playback.bassLevel, barCount = 4, modifier = Modifier.width(20.dp).height(18.dp))
                        Spacer(Modifier.width(6.dp))
                    }
                    Text(item.durationText, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = tokens.secondary)
                }
            }
        }
    }
}
