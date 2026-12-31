package com.example.ui.screens

import android.net.Uri
import android.widget.VideoView
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Lyrics
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.QueueMusic
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.AiMoodVisual
import com.example.data.MediaItem
import com.example.data.NytheriaSettings
import com.example.data.PlayerMode
import com.example.data.formatDuration
import com.example.playback.PlaybackState
import com.example.ui.components.GlassCard
import com.example.ui.components.LiveWaveformBars
import com.example.ui.components.MediaArtImage
import com.example.ui.theme.LocalNytheriaTokens

@Composable
fun PlayerScreen(
    playback: PlaybackState,
    settings: NytheriaSettings,
    aiMood: AiMoodVisual?,
    aiMoodLoading: Boolean,
    onBack: () -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrev: () -> Unit,
    onSeek: (Long) -> Unit,
    onToggleLike: () -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    onToggleVideoMode: () -> Unit,
    onSelectSpeed: (Float, String) -> Unit,
    onSelectTrack: (MediaItem) -> Unit,
    onAnalyzeAiMood: () -> Unit,
    onOpenEq: () -> Unit,
    onOpenTimer: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val tokens = LocalNytheriaTokens.current
    val track = playback.currentTrack ?: return
    var selectedMode by remember { mutableStateOf(PlayerMode.CONCERT) }
    var showLyricsOverlay by remember { mutableStateOf(false) }

    val pulseScale by animateFloatAsState(
        targetValue = if (playback.isPlaying) 1f + playback.bassLevel * 0.045f else 0.96f,
        label = "cover_bass_scale"
    )
    val tiltY = when (selectedMode) {
        PlayerMode.CONCERT -> 10f
        PlayerMode.CINEMA -> -8f
        PlayerMode.NIGHT -> 6f
        PlayerMode.FOCUS -> 0f
    }

    val activeLyricIndex = remember(playback.positionMs, track.lyrics) {
        if (track.lyrics.isEmpty()) 0
        else {
            val looped = playback.positionMs % (track.lyrics.last().timestampMs + 8000L).coerceAtLeast(1L)
            track.lyrics.indexOfLast { it.timestampMs <= looped }.coerceAtLeast(0)
        }
    }

    val upNext = remember(playback.queue, playback.currentIndex) {
        if (playback.queue.size <= 1) emptyList()
        else (1..minOf(5, playback.queue.size - 1)).map { offset ->
            playback.queue[(playback.currentIndex + offset) % playback.queue.size]
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 10.dp, bottom = 120.dp, start = 18.dp, end = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Top Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("player_back_button")) {
                    Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Volver", tint = Color.White, modifier = Modifier.size(30.dp))
                }
                Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("REPRODUCIENDO AHORA", style = MaterialTheme.typography.labelMedium, color = Color.White.copy(alpha = 0.72f), letterSpacing = 1.6.sp)
                    Text(
                        text = "● LIVE • ${if (settings.spatialAudio) "AUDIO ESPACIAL" else "ESTÉREO"}",
                        style = MaterialTheme.typography.labelMedium,
                        color = tokens.secondary
                    )
                }
                IconButton(onClick = onAnalyzeAiMood, modifier = Modifier.testTag("player_ai_mood_button")) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = "Generar fondo vivo IA", tint = if (aiMoodLoading) tokens.secondary else tokens.accent)
                }
            }
        }

        // Floating 3D Glass Cover OR Live Video View with Radial Neon Spectrum Ring
        item {
            val ringInf = rememberInfiniteTransition(label = "radial_ring")
            val ringAngle by ringInf.animateFloat(
                initialValue = 0f,
                targetValue = 6.28318f,
                animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing), RepeatMode.Restart),
                label = "ring_angle"
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .padding(6.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val center = androidx.compose.ui.geometry.Offset(size.width / 2f, size.height / 2f)
                    val baseRadius = size.minDimension * 0.39f
                    val bars = 48
                    for (i in 0 until bars) {
                        val angle = (i.toFloat() / bars) * 6.28318f + ringAngle * 0.25f
                        val wave = if (playback.isPlaying) {
                            (kotlin.math.sin(ringAngle * 2f + i * 0.65f) * 0.5f + 0.5f) * (0.35f + playback.bassLevel * 0.65f)
                        } else {
                            0.14f
                        }
                        val barLen = size.minDimension * (0.025f + wave * 0.085f)
                        val cosA = kotlin.math.cos(angle.toDouble()).toFloat()
                        val sinA = kotlin.math.sin(angle.toDouble()).toFloat()
                        val start = androidx.compose.ui.geometry.Offset(center.x + cosA * baseRadius, center.y + sinA * baseRadius)
                        val end = androidx.compose.ui.geometry.Offset(center.x + cosA * (baseRadius + barLen), center.y + sinA * (baseRadius + barLen))
                        val frac = i.toFloat() / bars
                        val col = Color(
                            red = tokens.accent.red + (tokens.secondary.red - tokens.accent.red) * frac,
                            green = tokens.accent.green + (tokens.secondary.green - tokens.accent.green) * frac,
                            blue = tokens.accent.blue + (tokens.secondary.blue - tokens.accent.blue) * frac,
                            alpha = if (playback.isPlaying) 0.90f else 0.45f
                        )
                        drawLine(color = col, start = start, end = end, strokeWidth = 4f, cap = androidx.compose.ui.graphics.StrokeCap.Round)
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.73f)
                        .aspectRatio(1f)
                        .graphicsLayer {
                            scaleX = pulseScale
                            scaleY = pulseScale
                            rotationY = tiltY
                            cameraDistance = 14f * density
                        }
                        .shadow(
                            elevation = (12f + playback.bassLevel * 20f).dp,
                            shape = RoundedCornerShape(30.dp),
                            ambientColor = tokens.accent,
                            spotColor = tokens.secondary
                        )
                        .clip(RoundedCornerShape(30.dp))
                        .border(
                            width = 2.dp,
                            brush = Brush.linearGradient(
                                listOf(Color.White.copy(alpha = 0.75f), tokens.accent, tokens.secondary)
                            ),
                            shape = RoundedCornerShape(30.dp)
                        )
                        .clickable { showLyricsOverlay = !showLyricsOverlay },
                    contentAlignment = Alignment.Center
                ) {
                if (playback.isVideoMode && track.contentUri != null) {
                    AndroidView(
                        factory = { ctx ->
                            VideoView(ctx).apply {
                                setOnPreparedListener { mp ->
                                    mp.isLooping = true
                                    start()
                                }
                            }
                        },
                        update = { vv ->
                            val u = track.contentUri
                            if (vv.tag != u) {
                                vv.tag = u
                                runCatching {
                                    vv.setVideoURI(Uri.parse(u))
                                    vv.start()
                                }
                            }
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    MediaArtImage(
                        drawableRes = track.coverRes,
                        contentDescription = track.title,
                        modifier = Modifier.fillMaxSize(),
                        shape = RoundedCornerShape(30.dp)
                    )
                    // Subtle glass reflection sheen
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.linearGradient(
                                    listOf(Color.White.copy(alpha = 0.14f), Color.Transparent, tokens.accent.copy(alpha = 0.22f))
                                )
                            )
                    )
                }

                if (showLyricsOverlay && settings.showLyrics && track.lyrics.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0xBB0A061A))
                            .padding(18.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            val start = (activeLyricIndex - 1).coerceAtLeast(0)
                            val end = (activeLyricIndex + 2).coerceAtMost(track.lyrics.lastIndex)
                            for (i in start..end) {
                                val active = i == activeLyricIndex
                                Text(
                                    text = track.lyrics[i].text,
                                    color = if (active) Color.White else Color.White.copy(alpha = 0.45f),
                                    fontSize = if (active) 17.sp else 13.sp,
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }
            }
        }

        // Giant Title + Artist + Badges
        item {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = track.title.uppercase(),
                    style = MaterialTheme.typography.displayLarge.copy(fontSize = 28.sp, lineHeight = 32.sp),
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "${track.artist} • ${track.album}",
                    style = MaterialTheme.typography.titleSmall,
                    color = Color.White.copy(alpha = 0.78f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color.Black.copy(alpha = 0.36f),
                    border = BorderStroke(1.dp, tokens.secondary.copy(alpha = 0.55f))
                ) {
                    Text(
                        text = buildString {
                            append(if (settings.losslessEnabled) "LOSSLESS • " else "")
                            append(track.format)
                            append(" • ")
                            append(aiMood?.sceneName ?: "AI Live Mood")
                        },
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        style = MaterialTheme.typography.labelMedium,
                        color = tokens.secondary
                    )
                }
            }
        }

        // Live Audio Waveform + Seek Bar
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                LiveWaveformBars(
                    isPlaying = playback.isPlaying,
                    bassLevel = playback.bassLevel,
                    barCount = 34,
                    modifier = Modifier.fillMaxWidth().height(42.dp)
                )
                Slider(
                    value = playback.progress,
                    onValueChange = { onSeek((it * playback.durationMs).toLong()) },
                    colors = SliderDefaults.colors(
                        thumbColor = Color.White,
                        activeTrackColor = tokens.accent,
                        inactiveTrackColor = Color.White.copy(alpha = 0.22f)
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("player_seek_slider")
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(formatDuration(playback.positionMs), style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.78f))
                    Text("-${formatDuration((playback.durationMs - playback.positionMs).coerceAtLeast(0L))}", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.78f))
                }
            }
        }

        // Primary Transport Controls
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                IconButton(onClick = onToggleLike, modifier = Modifier.testTag("player_like_button")) {
                    Icon(
                        if (track.isLiked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Me gusta",
                        tint = if (track.isLiked) Color(0xFFFF4F8B) else Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
                IconButton(onClick = onPrev, modifier = Modifier.testTag("player_prev_button")) {
                    Icon(Icons.Default.SkipPrevious, contentDescription = "Anterior", tint = Color.White, modifier = Modifier.size(36.dp))
                }
                Box(
                    modifier = Modifier
                        .size(78.dp)
                        .shadow(22.dp, CircleShape, ambientColor = tokens.accent, spotColor = tokens.secondary)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(tokens.accent, Color(0xFFE040FB), tokens.secondary)))
                        .border(2.dp, Color.White.copy(alpha = 0.75f), CircleShape)
                        .clickable(onClick = onPlayPause)
                        .testTag("player_play_pause_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        if (playback.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = if (playback.isPlaying) "Pausar" else "Reproducir",
                        tint = Color.White,
                        modifier = Modifier.size(40.dp)
                    )
                }
                IconButton(onClick = onNext, modifier = Modifier.testTag("player_next_button")) {
                    Icon(Icons.Default.SkipNext, contentDescription = "Siguiente", tint = Color.White, modifier = Modifier.size(36.dp))
                }
                IconButton(onClick = onToggleShuffle, modifier = Modifier.testTag("player_shuffle_button")) {
                    Icon(Icons.Default.Shuffle, contentDescription = "Aleatorio", tint = if (playback.shuffle) tokens.secondary else Color.White.copy(alpha = 0.7f), modifier = Modifier.size(24.dp))
                }
            }
        }

        // Secondary Actions Row: Letras | Video/Audio | Repetir | EQ | Timer
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                PlayerActionChip(Icons.Default.Lyrics, "Letras", showLyricsOverlay) { showLyricsOverlay = !showLyricsOverlay }
                PlayerActionChip(Icons.Default.Videocam, if (playback.isVideoMode) "Video" else "Audio", playback.isVideoMode, onToggleVideoMode)
                PlayerActionChip(if (playback.repeatMode == 2) Icons.Default.RepeatOne else Icons.Default.Repeat, "Repetir", playback.repeatMode > 0, onCycleRepeat)
                PlayerActionChip(Icons.Default.Equalizer, "EQ", false, onOpenEq)
                PlayerActionChip(Icons.Default.Timer, "Timer", playback.sleepTimerRemainingSec != null, onOpenTimer)
            }
        }

        // Modes: Concierto | Cine | Noche | Enfoque
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(PlayerMode.entries) { mode ->
                    val active = mode == selectedMode
                    Surface(
                        modifier = Modifier.clickable { selectedMode = mode }.testTag("player_mode_${mode.name}"),
                        shape = RoundedCornerShape(16.dp),
                        color = if (active) tokens.accent.copy(alpha = 0.42f) else tokens.glassSurface,
                        border = BorderStroke(1.dp, if (active) tokens.secondary else tokens.glassBorder)
                    ) {
                        Text(mode.label, modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp), style = MaterialTheme.typography.labelLarge, color = Color.White)
                    }
                }
            }
        }

        // Speed / Vibe Engine: Slowed | Chill | Normal | Nightcore
        item {
            val speedPresets = listOf(
                Triple(0.85f, "0.85x", "Slowed"),
                Triple(0.92f, "0.92x", "Chill"),
                Triple(1.0f, "1.0x", "Normal"),
                Triple(1.18f, "1.18x", "Nightcore")
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(speedPresets) { (spd, badge, title) ->
                    val active = playback.speedLabel == badge
                    Surface(
                        modifier = Modifier
                            .clickable { onSelectSpeed(spd, badge) }
                            .testTag("player_speed_$title"),
                        shape = RoundedCornerShape(16.dp),
                        color = if (active) tokens.secondary.copy(alpha = 0.30f) else Color.White.copy(alpha = 0.06f),
                        border = BorderStroke(1.dp, if (active) tokens.secondary else tokens.glassBorder)
                    ) {
                        Text(
                            text = "$title ($badge)",
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            style = MaterialTheme.typography.labelMedium,
                            color = if (active) tokens.secondary else Color.White.copy(alpha = 0.85f)
                        )
                    }
                }
            }
        }

        // Karaoke Synced Lyrics Card
        item {
            AnimatedVisibility(visible = settings.showLyrics && track.lyrics.isNotEmpty()) {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("✦ Letras sincronizadas", style = MaterialTheme.typography.labelLarge, color = tokens.secondary)
                        track.lyrics.take(5).forEachIndexed { idx, line ->
                            val isNow = idx == activeLyricIndex
                            Text(
                                text = line.text,
                                style = if (isNow) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
                                color = if (isNow) Color.White else Color.White.copy(alpha = 0.48f)
                            )
                        }
                    }
                }
            }
        }

        // Up Next Queue
        if (settings.showQueue && upNext.isNotEmpty()) {
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("LO QUE SIGUE", style = MaterialTheme.typography.labelLarge, color = Color.White.copy(alpha = 0.85f), letterSpacing = 1.4.sp)
                    Text("${upNext.size} PISTAS →", style = MaterialTheme.typography.labelMedium, color = tokens.secondary)
                }
            }
            items(upNext, key = { "next_${it.id}" }) { item ->
                GlassCard(
                    modifier = Modifier.fillMaxWidth().clickable { onSelectTrack(item) },
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Row(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        MediaArtImage(item.coverRes, item.title, modifier = Modifier.size(44.dp), shape = RoundedCornerShape(12.dp))
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.title, style = MaterialTheme.typography.titleSmall, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("${item.artist} • ${item.album}", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.68f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Text(item.durationText, style = MaterialTheme.typography.bodySmall, color = tokens.secondary)
                    }
                }
            }
        }
    }
}

@Composable
private fun PlayerActionChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    active: Boolean,
    onClick: () -> Unit
) {
    val tokens = LocalNytheriaTokens.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 6.dp)
    ) {
        Icon(icon, contentDescription = label, tint = if (active) tokens.secondary else Color.White.copy(alpha = 0.8f), modifier = Modifier.size(22.dp))
        Spacer(Modifier.height(2.dp))
        Text(label, style = MaterialTheme.typography.labelMedium, color = if (active) tokens.secondary else Color.White.copy(alpha = 0.72f))
    }
}
