package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.MediaItem
import com.example.data.MediaKind
import com.example.playback.PlaybackState
import com.example.ui.components.GlassCard
import com.example.ui.components.LiveWaveformBars
import com.example.ui.components.MediaArtImage
import com.example.ui.theme.LocalNytheriaTokens

@Composable
fun HomeScreen(
    playback: PlaybackState,
    onOpenSearch: () -> Unit,
    onOpenAiDj: () -> Unit,
    onOpenWidgets: () -> Unit,
    onOpenSettings: () -> Unit,
    onScanDevice: () -> Unit,
    onPlayTrack: (MediaItem) -> Unit,
    onToggleLike: (String) -> Unit,
    onOpenPlayer: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalNytheriaTokens.current
    val filters = listOf("Todo", "Música", "Videos", "En el Dispositivo", "Playlists")
    var selectedFilter by remember { mutableStateOf("Todo") }

    val audioCount = playback.queue.count { it.kind == MediaKind.AUDIO }
    val videoCount = playback.queue.count { it.kind == MediaKind.VIDEO }
    val localCount = playback.queue.count { it.isLocalDevice }

    val featured = playback.queue.firstOrNull { it.id == "demo_midnight_drive_4k" } ?: playback.currentTrack ?: playback.queue.first()
    val filteredList = remember(playback.queue, selectedFilter) {
        when (selectedFilter) {
            "Música" -> playback.queue.filter { it.kind == MediaKind.AUDIO }
            "Videos" -> playback.queue.filter { it.kind == MediaKind.VIDEO }
            "En el Dispositivo" -> playback.queue.filter { it.isLocalDevice }.ifEmpty { playback.queue }
            else -> playback.queue
        }
    }
    val visualVideos = remember(playback.queue) {
        playback.queue.filter { it.kind == MediaKind.VIDEO }.ifEmpty { playback.queue.take(4) }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 12.dp, bottom = 180.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Brand Header with gothic anime avatar
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MediaArtImage(
                    drawableRes = R.drawable.nytheria_icon_src,
                    contentDescription = "Avatar Nytheria",
                    modifier = Modifier
                        .size(44.dp)
                        .border(2.dp, Brush.linearGradient(listOf(tokens.accent, tokens.secondary)), CircleShape)
                        .clickable { onOpenSettings() },
                    shape = CircleShape
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "NYTHERIA",
                        style = MaterialTheme.typography.titleLarge,
                        letterSpacing = 2.sp,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "NEXT GEN • TU SONIDO",
                        style = MaterialTheme.typography.labelMedium,
                        color = tokens.secondary
                    )
                }
                IconButton(onClick = onOpenWidgets, modifier = Modifier.testTag("home_widgets_button")) {
                    Icon(Icons.Default.Widgets, contentDescription = "Widgets", tint = MaterialTheme.colorScheme.onBackground)
                }
                IconButton(onClick = onScanDevice, modifier = Modifier.testTag("home_scan_button")) {
                    Icon(Icons.Default.Refresh, contentDescription = "Escanear celular", tint = MaterialTheme.colorScheme.onBackground)
                }
            }
        }

        // Smart Search bar + AI pill
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GlassCard(
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .clickable(onClick = onOpenSearch)
                        .testTag("home_search_bar"),
                    shape = RoundedCornerShape(25.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.GraphicEq, contentDescription = null, tint = tokens.accent, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Icon(Icons.Default.Search, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Buscar canciones, videos, EV 1001…",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Surface(
                    modifier = Modifier
                        .height(50.dp)
                        .clickable(onClick = onOpenAiDj)
                        .testTag("home_ai_button"),
                    shape = RoundedCornerShape(25.dp),
                    color = tokens.accent.copy(alpha = 0.28f),
                    border = BorderStroke(1.dp, Brush.linearGradient(listOf(tokens.accent, tokens.secondary)))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = "DJ AI", tint = Color.White, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("AI", style = MaterialTheme.typography.labelLarge, color = Color.White)
                    }
                }
            }
        }

        // Filter Chips
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filters) { filter ->
                    val selected = filter == selectedFilter
                    Surface(
                        modifier = Modifier
                            .height(40.dp)
                            .clickable { selectedFilter = filter }
                            .testTag("home_filter_$filter"),
                        shape = RoundedCornerShape(20.dp),
                        color = if (selected) tokens.accent else tokens.glassSurface,
                        border = BorderStroke(1.dp, if (selected) tokens.secondary else tokens.glassBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val icon = when (filter) {
                                "Música" -> Icons.Default.MusicNote
                                "Videos" -> Icons.Default.Movie
                                "En el Dispositivo" -> Icons.Default.Smartphone
                                else -> null
                            }
                            if (icon != null) {
                                Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(5.dp))
                            }
                            Text(filter, style = MaterialTheme.typography.labelLarge, color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
            }
        }

        // Hero Featured Card (NOW FEATURING)
        item {
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(210.dp)
                    .clickable {
                        onPlayTrack(featured)
                        onOpenPlayer()
                    }
                    .testTag("home_hero_card"),
                shape = RoundedCornerShape(26.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    MediaArtImage(
                        drawableRes = R.drawable.img_bg_neon_city,
                        contentDescription = featured.title,
                        modifier = Modifier.fillMaxSize(),
                        shape = RoundedCornerShape(26.dp)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color.Black.copy(alpha = 0.18f), Color(0xCC0A071A))
                                )
                            )
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Surface(shape = RoundedCornerShape(14.dp), color = Color.Black.copy(alpha = 0.55f)) {
                            Text("✦ 98% MATCH", modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp), style = MaterialTheme.typography.labelMedium, color = tokens.secondary)
                        }
                        Surface(shape = RoundedCornerShape(14.dp), color = Color.Black.copy(alpha = 0.55f), border = BorderStroke(1.dp, tokens.secondary.copy(alpha = 0.6f))) {
                            Text("● LIVE WALL", modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp), style = MaterialTheme.typography.labelMedium, color = Color.White)
                        }
                    }
                    Row(
                        modifier = Modifier.align(Alignment.BottomStart).fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("DESTACADO AHORA", style = MaterialTheme.typography.labelMedium, color = tokens.secondary)
                            Text(featured.title, style = MaterialTheme.typography.headlineMedium, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("${if (featured.isLocalDevice) "Local" else "Demo HD"} • ${featured.format} • ${featured.durationText}", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.8f))
                        }
                        IconButton(onClick = { onToggleLike(featured.id) }) {
                            Icon(
                                if (featured.isLiked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = "Me gusta",
                                tint = if (featured.isLiked) Color(0xFFFF4F8B) else Color.White
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Brush.linearGradient(listOf(tokens.accent, tokens.secondary)))
                                .clickable {
                                    onPlayTrack(featured)
                                    onOpenPlayer()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = "Reproducir destacado", tint = Color.White, modifier = Modifier.size(30.dp))
                        }
                    }
                }
            }
        }

        // Dual Stats Cards
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                GlassCard(modifier = Modifier.weight(1f).clickable { onScanDevice() }) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("BIBLIOTECA", style = MaterialTheme.typography.labelMedium, color = tokens.secondary)
                            Text("$audioCount Canc. • $videoCount Vid.", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, maxLines = 1)
                        }
                        LiveWaveformBars(isPlaying = playback.isPlaying, bassLevel = playback.bassLevel, barCount = 7, modifier = Modifier.width(34.dp).height(24.dp))
                    }
                }
                GlassCard(modifier = Modifier.weight(1f).clickable { onScanDevice() }) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("EN TU CELULAR", style = MaterialTheme.typography.labelMedium, color = tokens.accent)
                            Text(if (localCount > 0) "$localCount Indexados" else "Toca escanear", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, maxLines = 1)
                        }
                        Icon(Icons.Default.Smartphone, contentDescription = null, tint = tokens.secondary, modifier = Modifier.size(22.dp))
                    }
                }
            }
        }

        // AI Recommendations Carousel
        item {
            SectionHeader("✦ Recomendaciones AI", "Para ti", actionLabel = "DJ AI", onAction = onOpenAiDj)
            Spacer(Modifier.height(8.dp))
            val aiCards = listOf(
                Triple("Neon Nights Mix", "Manejar de noche • 32 pistas", R.drawable.img_bg_neon_city),
                Triple("Enfoque Cinematográfico", "Visuales + Ambiente", R.drawable.img_bg_cosmic_drift),
                Triple("After Dark", "Lluvia neón y synthwave", R.drawable.img_cover_midnight)
            )
            LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(aiCards) { (title, sub, cover) ->
                    GlassCard(
                        modifier = Modifier.width(156.dp).clickable(onClick = onOpenAiDj),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Box(modifier = Modifier.height(106.dp).fillMaxWidth()) {
                            MediaArtImage(cover, title, modifier = Modifier.fillMaxSize(), shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Color.Black.copy(alpha = 0.58f),
                                modifier = Modifier.padding(8.dp).align(Alignment.TopStart)
                            ) {
                                Text("✦ AI 98%", modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp), style = MaterialTheme.typography.labelMedium, color = tokens.secondary)
                            }
                        }
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(sub, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }

        // Visual Videos Carousel
        item {
            SectionHeader("Buscar con Visuales", "MP4 • MKV • MOV", actionLabel = "Ver todo", onAction = onOpenSearch)
            Spacer(Modifier.height(8.dp))
            LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(visualVideos, key = { "vid_${it.id}" }) { vid ->
                    GlassCard(
                        modifier = Modifier.width(136.dp).clickable {
                            onPlayTrack(vid)
                            onOpenPlayer()
                        },
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        Box(modifier = Modifier.height(92.dp).fillMaxWidth()) {
                            MediaArtImage(vid.coverRes, vid.title, modifier = Modifier.fillMaxSize(), shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp))
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color.Black.copy(alpha = 0.65f),
                                modifier = Modifier.padding(6.dp).align(Alignment.TopEnd)
                            ) {
                                Text(vid.format, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp), style = MaterialTheme.typography.labelMedium, color = Color.White)
                            }
                        }
                        Column(modifier = Modifier.padding(8.dp)) {
                            Text(vid.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("${vid.artist} • ${vid.durationText}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                        }
                    }
                }
            }
        }

        // Device List Header
        item {
            SectionHeader("En tu Dispositivo", "Recientes", actionLabel = "Buscar", onAction = onOpenSearch)
        }

        items(filteredList.take(8), key = { it.id }) { track ->
            val isCurrent = track.id == playback.currentTrack?.id
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clickable { onPlayTrack(track) }
                    .testTag("home_track_${track.id}"),
                shape = RoundedCornerShape(18.dp),
                borderColor = if (isCurrent) tokens.accent else null
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MediaArtImage(track.coverRes, track.title, modifier = Modifier.size(48.dp), shape = RoundedCornerShape(12.dp))
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            track.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = if (isCurrent) tokens.secondary else MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            "${track.artist} • ${track.format} • ${track.durationText}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (isCurrent) {
                        LiveWaveformBars(isPlaying = playback.isPlaying, bassLevel = playback.bassLevel, barCount = 5, modifier = Modifier.width(24.dp).height(20.dp))
                    } else {
                        IconButton(onClick = { onToggleLike(track.id) }) {
                            Icon(
                                if (track.isLiked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = "Me gusta",
                                tint = if (track.isLiked) Color(0xFFFF4F8B) else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    subtitle: String,
    actionLabel: String,
    onAction: () -> Unit
) {
    val tokens = LocalNytheriaTokens.current
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
        Spacer(Modifier.width(8.dp))
        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
        Text(
            text = actionLabel,
            style = MaterialTheme.typography.labelLarge,
            color = tokens.secondary,
            modifier = Modifier.clickable(onClick = onAction).padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}
