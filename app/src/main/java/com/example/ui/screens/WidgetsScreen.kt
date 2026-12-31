package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.QueueMusic
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import com.example.data.ButtonShapeChoice
import com.example.data.NytheriaSettings
import com.example.data.WidgetSizeType
import com.example.data.formatDuration
import com.example.playback.PlaybackState
import com.example.ui.components.GlassCard
import com.example.ui.components.LiveWaveformBars
import com.example.ui.components.MediaArtImage
import com.example.ui.theme.LocalNytheriaTokens

@Composable
fun WidgetsScreen(
    playback: PlaybackState,
    settings: NytheriaSettings,
    onUpdateSettings: (NytheriaSettings) -> Unit,
    onPinWidget: (WidgetSizeType) -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrev: () -> Unit,
    onToggleLike: () -> Unit,
    onToggleShuffle: () -> Unit,
    onJumpToIndex: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalNytheriaTokens.current
    val track = playback.currentTrack ?: playback.queue.first()
    var fullWidgetSearchMode by remember { mutableStateOf(false) }
    var fullWidgetQuery by remember { mutableStateOf("") }

    val cornerShape = when (settings.widgetShape) {
        ButtonShapeChoice.ROUNDED -> RoundedCornerShape(24.dp)
        ButtonShapeChoice.CAPSULE -> RoundedCornerShape(34.dp)
        ButtonShapeChoice.SQUARE -> RoundedCornerShape(8.dp)
    }

    val widgetList = remember(playback.queue, fullWidgetSearchMode, fullWidgetQuery) {
        val indexed = playback.queue.mapIndexed { idx, item -> idx to item }
        if (fullWidgetSearchMode && fullWidgetQuery.isNotBlank()) {
            val q = fullWidgetQuery.trim().lowercase()
            indexed.filter { (_, item) ->
                item.title.lowercase().contains(q) ||
                    item.artist.lowercase().contains(q) ||
                    item.album.lowercase().contains(q)
            }
        } else {
            indexed
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(top = 12.dp, bottom = 180.dp, start = 16.dp, end = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Widgets", style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.onBackground)
                    Text("Estilo Musicolet Mejorado • Mismo fondo vivo", style = MaterialTheme.typography.bodySmall, color = tokens.secondary)
                }
                Surface(shape = RoundedCornerShape(14.dp), color = tokens.accent.copy(alpha = 0.25f), border = BorderStroke(1.dp, tokens.secondary)) {
                    Text("● EN VIVO", modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp), style = MaterialTheme.typography.labelMedium, color = Color.White)
                }
            }
        }

        // 01 Compacto 3x1
        item {
            WidgetSectionBadge("01", "Compacto", "3 × 1") { onPinWidget(WidgetSizeType.COMPACT) }
            Spacer(Modifier.height(8.dp))
            GlassCard(modifier = Modifier.fillMaxWidth(), shape = cornerShape, borderColor = tokens.secondary.copy(alpha = 0.55f)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MediaArtImage(track.coverRes, track.title, modifier = Modifier.size(48.dp), shape = RoundedCornerShape(12.dp))
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(track.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(track.artist, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                    }
                    IconButton(onClick = onToggleLike) {
                        Icon(if (track.isLiked) Icons.Default.Favorite else Icons.Default.FavoriteBorder, contentDescription = "Like", tint = if (track.isLiked) Color(0xFFFF4F8B) else Color.White, modifier = Modifier.size(20.dp))
                    }
                    IconButton(onClick = onPrev) { Icon(Icons.Default.SkipPrevious, contentDescription = "Anterior", tint = Color.White, modifier = Modifier.size(20.dp)) }
                    Box(
                        modifier = Modifier.size(38.dp).clip(CircleShape).background(Color.White).clickable(onClick = onPlayPause),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(if (playback.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow, contentDescription = "Play/Pausa", tint = Color(0xFF0E0A20))
                    }
                    IconButton(onClick = onNext) { Icon(Icons.Default.SkipNext, contentDescription = "Siguiente", tint = Color.White, modifier = Modifier.size(20.dp)) }
                    IconButton(onClick = { fullWidgetSearchMode = false }) { Icon(Icons.Default.QueueMusic, contentDescription = "Cola", tint = Color.White, modifier = Modifier.size(20.dp)) }
                }
            }
        }

        // 02 Avanzado 4x1
        item {
            WidgetSectionBadge("02", "Avanzado", "4 × 1") { onPinWidget(WidgetSizeType.ADVANCED) }
            Spacer(Modifier.height(8.dp))
            GlassCard(modifier = Modifier.fillMaxWidth(), shape = cornerShape, borderColor = tokens.accent) {
                Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    MediaArtImage(track.coverRes, track.title, modifier = Modifier.size(72.dp), shape = RoundedCornerShape(16.dp))
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(track.title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("${track.artist} • ${track.album}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                            }
                            IconButton(onClick = onToggleLike) {
                                Icon(if (track.isLiked) Icons.Default.Favorite else Icons.Default.FavoriteBorder, contentDescription = "Like", tint = if (track.isLiked) Color(0xFFFF4F8B) else Color.White)
                            }
                        }
                        LinearProgressIndicator(
                            progress = { playback.progress },
                            color = tokens.accent,
                            trackColor = Color.White.copy(alpha = 0.2f),
                            modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp))
                        )
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            IconButton(onClick = onToggleShuffle) { Icon(Icons.Default.Shuffle, contentDescription = "Aleatorio", tint = if (playback.shuffle) tokens.secondary else Color.White.copy(alpha = 0.7f), modifier = Modifier.size(18.dp)) }
                            IconButton(onClick = onPrev) { Icon(Icons.Default.SkipPrevious, contentDescription = "Anterior", tint = Color.White) }
                            Box(
                                modifier = Modifier.size(40.dp).clip(CircleShape).background(Color.White).clickable(onClick = onPlayPause),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(if (playback.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow, contentDescription = "Play/Pausa", tint = Color(0xFF0E0A20))
                            }
                            IconButton(onClick = onNext) { Icon(Icons.Default.SkipNext, contentDescription = "Siguiente", tint = Color.White) }
                            LiveWaveformBars(playback.isPlaying, playback.bassLevel, barCount = 5, modifier = Modifier.width(24.dp).height(18.dp))
                        }
                    }
                }
            }
        }

        // 03 Completo 4x3 — MUSICOLET STYLE INTERACTIVE PREVIEW
        item {
            WidgetSectionBadge("03", "Completo (Musicolet)", "4 × 3") { onPinWidget(WidgetSizeType.FULL) }
            Spacer(Modifier.height(8.dp))
            GlassCard(
                modifier = Modifier.fillMaxWidth().testTag("widget_full_preview"),
                shape = cornerShape,
                borderWidth = 1.5.dp,
                borderColor = tokens.accent
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    // Top Mode Switcher Tabs: Búsqueda | Cola actual
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Surface(
                            modifier = Modifier.clickable { fullWidgetSearchMode = true }.testTag("widget_tab_search"),
                            shape = RoundedCornerShape(16.dp),
                            color = if (fullWidgetSearchMode) tokens.accent.copy(alpha = 0.55f) else Color.White.copy(alpha = 0.08f)
                        ) {
                            Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Search, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(5.dp))
                                Text("Búsqueda", style = MaterialTheme.typography.labelLarge, color = Color.White)
                            }
                        }
                        Spacer(Modifier.width(8.dp))
                        Surface(
                            modifier = Modifier.clickable { fullWidgetSearchMode = false }.testTag("widget_tab_queue"),
                            shape = RoundedCornerShape(16.dp),
                            color = if (!fullWidgetSearchMode) tokens.accent.copy(alpha = 0.55f) else Color.White.copy(alpha = 0.08f)
                        ) {
                            Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.LibraryMusic, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(5.dp))
                                Text("Cola actual", style = MaterialTheme.typography.labelLarge, color = Color.White)
                            }
                        }
                        Spacer(Modifier.weight(1f))
                        Text("NYTHERIA", style = MaterialTheme.typography.labelMedium, color = tokens.secondary, letterSpacing = 1.2.sp)
                    }

                    Spacer(Modifier.height(12.dp))

                    // Now Playing Header inside 4x3 widget
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        MediaArtImage(track.coverRes, track.title, modifier = Modifier.size(76.dp), shape = RoundedCornerShape(16.dp))
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("REPRODUCIENDO AHORA", style = MaterialTheme.typography.labelMedium, color = tokens.secondary)
                            Text(track.title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(track.artist, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                            Spacer(Modifier.height(5.dp))
                            LinearProgressIndicator(
                                progress = { playback.progress },
                                color = tokens.accent,
                                trackColor = Color.White.copy(alpha = 0.2f),
                                modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp))
                            )
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(formatDuration(playback.positionMs), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("-${formatDuration((playback.durationMs - playback.positionMs).coerceAtLeast(0L))}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        IconButton(onClick = onToggleLike) { Icon(if (track.isLiked) Icons.Default.Favorite else Icons.Default.FavoriteBorder, contentDescription = "Like", tint = if (track.isLiked) Color(0xFFFF4F8B) else Color.White) }
                        IconButton(onClick = onPrev) { Icon(Icons.Default.SkipPrevious, contentDescription = "Anterior", tint = Color.White) }
                        Box(
                            modifier = Modifier.size(46.dp).clip(CircleShape).background(Brush.linearGradient(listOf(tokens.accent, tokens.secondary))).clickable(onClick = onPlayPause),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(if (playback.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow, contentDescription = "Play/Pausa", tint = Color.White, modifier = Modifier.size(26.dp))
                        }
                        IconButton(onClick = onNext) { Icon(Icons.Default.SkipNext, contentDescription = "Siguiente", tint = Color.White) }
                        IconButton(onClick = { fullWidgetSearchMode = false }) { Icon(Icons.Default.QueueMusic, contentDescription = "Cola+", tint = Color.White) }
                    }

                    // Mini search bar when in Búsqueda mode
                    if (fullWidgetSearchMode) {
                        OutlinedTextField(
                            value = fullWidgetQuery,
                            onValueChange = { fullWidgetQuery = it },
                            placeholder = { Text("Buscar en widget (ej. EV 1001)…", style = MaterialTheme.typography.bodySmall) },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = tokens.secondary, unfocusedBorderColor = tokens.glassBorder),
                            modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp).testTag("widget_search_input")
                        )
                    }

                    Text(
                        text = if (fullWidgetSearchMode) "Resultados (${widgetList.size})" else "Cola actual (${playback.currentIndex + 1}/${playback.queue.size})",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White.copy(alpha = 0.9f),
                        modifier = Modifier.padding(vertical = 6.dp)
                    )

                    // Scrollable Numbered Rows without leaving screen
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth().heightIn(min = 180.dp, max = 300.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        itemsIndexed(widgetList, key = { _, pair -> "wq_${pair.second.id}" }) { displayPos, (origIdx, item) ->
                            val isNow = origIdx == playback.currentIndex
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onJumpToIndex(origIdx) }
                                    .testTag("widget_row_${displayPos + 1}"),
                                shape = RoundedCornerShape(12.dp),
                                color = if (isNow) tokens.accent.copy(alpha = 0.34f) else Color.White.copy(alpha = 0.04f),
                                border = if (isNow) BorderStroke(1.dp, tokens.accent) else null
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(modifier = Modifier.width(26.dp), contentAlignment = Alignment.Center) {
                                        if (isNow) {
                                            LiveWaveformBars(playback.isPlaying, playback.bassLevel, barCount = 4, modifier = Modifier.width(18.dp).height(16.dp))
                                        } else {
                                            Text("${displayPos + 1}", style = MaterialTheme.typography.labelLarge, color = Color.White.copy(alpha = 0.72f))
                                        }
                                    }
                                    Spacer(Modifier.width(6.dp))
                                    MediaArtImage(item.coverRes, item.title, modifier = Modifier.size(34.dp), shape = RoundedCornerShape(8.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(item.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis, color = Color.White)
                                        Text(item.artist, style = MaterialTheme.typography.labelMedium, color = Color.White.copy(alpha = 0.68f), maxLines = 1)
                                    }
                                    Text(item.durationText, style = MaterialTheme.typography.labelMedium, color = tokens.secondary)
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = { onPinWidget(WidgetSizeType.FULL) },
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("pin_widget_full_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = tokens.accent)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Fijar Widget 4×3 en pantalla de inicio")
                    }
                }
            }
        }

        // Widget Customization Panel
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Personalizar Widgets", style = MaterialTheme.typography.titleMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ButtonShapeChoice.entries.forEach { shape ->
                            val sel = settings.widgetShape == shape
                            Surface(
                                modifier = Modifier.weight(1f).clickable { onUpdateSettings(settings.copy(widgetShape = shape)) },
                                shape = RoundedCornerShape(12.dp),
                                color = if (sel) tokens.accent else Color.White.copy(alpha = 0.08f)
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 8.dp)) {
                                    Text(shape.label, style = MaterialTheme.typography.labelLarge, color = Color.White)
                                }
                            }
                        }
                    }
                    Text("Opacidad fondo: ${(settings.widgetOpacity * 100).toInt()}%", style = MaterialTheme.typography.bodySmall)
                    Slider(
                        value = settings.widgetOpacity,
                        onValueChange = { onUpdateSettings(settings.copy(widgetOpacity = it)) },
                        colors = SliderDefaults.colors(activeTrackColor = tokens.accent, thumbColor = Color.White)
                    )
                    Text("Desenfoque: ${(settings.widgetBlur * 100).toInt()}%", style = MaterialTheme.typography.bodySmall)
                    Slider(
                        value = settings.widgetBlur,
                        onValueChange = { onUpdateSettings(settings.copy(widgetBlur = it)) },
                        colors = SliderDefaults.colors(activeTrackColor = tokens.secondary, thumbColor = Color.White)
                    )
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text("Mostrar en inicio", modifier = Modifier.weight(1f))
                        Switch(checked = settings.showWidgetOnHome, onCheckedChange = { onUpdateSettings(settings.copy(showWidgetOnHome = it)) })
                    }
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text("Sincronizar Live Activity", modifier = Modifier.weight(1f))
                        Switch(checked = settings.syncLiveActivity, onCheckedChange = { onUpdateSettings(settings.copy(syncLiveActivity = it)) })
                    }
                }
            }
        }
    }
}

@Composable
private fun WidgetSectionBadge(
    index: String,
    title: String,
    sizeLabel: String,
    onAdd: () -> Unit
) {
    val tokens = LocalNytheriaTokens.current
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Surface(shape = RoundedCornerShape(8.dp), color = tokens.accent.copy(alpha = 0.28f)) {
            Text(index, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp), style = MaterialTheme.typography.labelLarge, color = tokens.secondary)
        }
        Spacer(Modifier.width(8.dp))
        Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
        Surface(shape = RoundedCornerShape(10.dp), color = Color.White.copy(alpha = 0.08f)) {
            Text(sizeLabel, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp), style = MaterialTheme.typography.labelMedium, color = Color.White)
        }
        IconButton(onClick = onAdd) {
            Icon(Icons.Default.Add, contentDescription = "Añadir widget $sizeLabel", tint = tokens.secondary)
        }
    }
}
