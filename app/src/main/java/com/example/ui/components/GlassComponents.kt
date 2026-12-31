package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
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
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.MediaItem
import com.example.ui.theme.LocalNytheriaTokens
import kotlin.math.sin

enum class NytheriaTab(val label: String) {
    HOME("Inicio"),
    LIBRARY("Biblioteca"),
    PLAYER("Player"),
    WIDGETS("Widgets"),
    SETTINGS("Ajustes")
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(22.dp),
    borderWidth: Dp = 1.dp,
    borderColor: Color? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val tokens = LocalNytheriaTokens.current
    val strokeColor = borderColor ?: tokens.glassBorder
    Surface(
        modifier = modifier,
        shape = shape,
        color = tokens.glassSurface,
        border = BorderStroke(
            width = borderWidth,
            brush = Brush.linearGradient(
                listOf(strokeColor.copy(alpha = 0.72f), tokens.secondary.copy(alpha = 0.35f), strokeColor.copy(alpha = 0.25f))
            )
        ),
        shadowElevation = 0.dp
    ) {
        Column(content = content)
    }
}

@Composable
fun MediaArtImage(
    @DrawableRes drawableRes: Int,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(14.dp)
) {
    val previewPainter = if (LocalInspectionMode.current) painterResource(drawableRes) else null
    AsyncImage(
        model = drawableRes,
        contentDescription = contentDescription,
        placeholder = previewPainter,
        error = previewPainter,
        contentScale = ContentScale.Crop,
        modifier = modifier.clip(shape)
    )
}

@Composable
fun LiveWaveformBars(
    isPlaying: Boolean,
    bassLevel: Float,
    modifier: Modifier = Modifier,
    barCount: Int = 24,
    accentStart: Color? = null,
    accentEnd: Color? = null
) {
    val tokens = LocalNytheriaTokens.current
    val c1 = accentStart ?: tokens.accent
    val c2 = accentEnd ?: tokens.secondary
    val inf = rememberInfiniteTransition(label = "wave")
    val t by inf.animateFloat(
        initialValue = 0f,
        targetValue = 6.28318f,
        animationSpec = infiniteRepeatable(tween(1400, easing = LinearEasing), RepeatMode.Restart),
        label = "wave_t"
    )
    Canvas(modifier = modifier) {
        val gap = 4f
        val barWidth = ((size.width - gap * (barCount - 1)) / barCount).coerceAtLeast(2f)
        for (i in 0 until barCount) {
            val norm = i.toFloat() / barCount.coerceAtLeast(1)
            val amp = if (isPlaying) {
                val s = (sin(t * 2f + i * 0.55f) * 0.5f + 0.5f)
                val env = (0.35f + bassLevel * 0.65f) * (0.4f + 0.6f * sin(norm * Math.PI).toFloat())
                (0.18f + s * env).coerceIn(0.12f, 1f)
            } else {
                (0.18f + 0.25f * sin(i * 0.8f).let { kotlin.math.abs(it) })
            }
            val barH = size.height * amp
            val x = i * (barWidth + gap)
            val y = (size.height - barH) / 2f
            val color = Color(
                red = c1.red + (c2.red - c1.red) * norm,
                green = c1.green + (c2.green - c1.green) * norm,
                blue = c1.blue + (c2.blue - c1.blue) * norm,
                alpha = 0.92f
            )
            drawRoundRect(
                color = color,
                topLeft = Offset(x, y),
                size = Size(barWidth, barH),
                cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
            )
        }
    }
}

@Composable
fun AuraDynamicIsland(
    track: MediaItem,
    isPlaying: Boolean,
    bassLevel: Float,
    lyricText: String,
    speedLabel: String,
    onClickOpenPlayer: () -> Unit,
    onTogglePlay: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalNytheriaTokens.current
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .clickable(onClick = onClickOpenPlayer)
            .testTag("aura_dynamic_island"),
        shape = RoundedCornerShape(28.dp),
        color = Color(0xE80A0716),
        border = BorderStroke(
            width = 1.dp,
            brush = Brush.horizontalGradient(
                listOf(tokens.accent.copy(alpha = 0.85f), tokens.secondary.copy(alpha = 0.75f))
            )
        ),
        shadowElevation = 0.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            MediaArtImage(
                drawableRes = track.coverRes,
                contentDescription = track.title,
                modifier = Modifier.size(30.dp),
                shape = CircleShape
            )
            Spacer(Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${track.title} • $speedLabel",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (lyricText.isNotBlank()) {
                    Text(
                        text = "♪ $lyricText",
                        style = MaterialTheme.typography.labelMedium,
                        color = tokens.secondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(Modifier.width(6.dp))
            LiveWaveformBars(
                isPlaying = isPlaying,
                bassLevel = bassLevel,
                barCount = 6,
                modifier = Modifier.width(24.dp).height(18.dp)
            )
            Spacer(Modifier.width(6.dp))
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(tokens.accent, tokens.secondary)))
                    .clickable(onClick = onTogglePlay),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = if (isPlaying) "Pausar" else "Reproducir",
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
fun MiniPlayerBar(
    track: MediaItem,
    isPlaying: Boolean,
    progress: Float,
    onClickOpen: () -> Unit,
    onPrev: () -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalNytheriaTokens.current
    GlassCard(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClickOpen)
            .testTag("mini_player_bar"),
        shape = RoundedCornerShape(22.dp)
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MediaArtImage(
                    drawableRes = track.coverRes,
                    contentDescription = track.title,
                    modifier = Modifier.size(44.dp),
                    shape = RoundedCornerShape(12.dp)
                )
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = track.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${track.artist} • ${track.format}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(onClick = onPrev, modifier = Modifier.testTag("mini_prev_button")) {
                    Icon(Icons.Default.SkipPrevious, contentDescription = "Anterior", tint = MaterialTheme.colorScheme.onSurface)
                }
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(tokens.accent, tokens.secondary)))
                        .clickable(onClick = onPlayPause)
                        .testTag("mini_play_pause_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = if (isPlaying) "Pausar" else "Reproducir",
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }
                IconButton(onClick = onNext, modifier = Modifier.testTag("mini_next_button")) {
                    Icon(Icons.Default.SkipNext, contentDescription = "Siguiente", tint = MaterialTheme.colorScheme.onSurface)
                }
            }
            // Thin glowing progress line
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.5.dp)
                    .background(Color.White.copy(alpha = 0.1f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress.coerceIn(0f, 1f))
                        .height(2.5.dp)
                        .background(Brush.horizontalGradient(listOf(tokens.accent, tokens.secondary)))
                )
            }
        }
    }
}

@Composable
fun FloatingGlassBottomBar(
    currentTab: NytheriaTab,
    isPlaying: Boolean,
    onSelectTab: (NytheriaTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalNytheriaTokens.current
    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth().height(64.dp),
            shape = RoundedCornerShape(30.dp),
            color = if (tokens.isDark) Color(0xD90E0A20) else Color(0xEBFFFFFF),
            border = BorderStroke(
                1.dp,
                Brush.horizontalGradient(
                    listOf(tokens.accent.copy(alpha = 0.45f), tokens.secondary.copy(alpha = 0.3f), tokens.accent.copy(alpha = 0.45f))
                )
            )
        ) {
            Row(
                modifier = Modifier.fillMaxSize().padding(horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                BottomNavItem(NytheriaTab.HOME, currentTab == NytheriaTab.HOME, onSelectTab)
                BottomNavItem(NytheriaTab.LIBRARY, currentTab == NytheriaTab.LIBRARY, onSelectTab)
                Spacer(Modifier.width(62.dp))
                BottomNavItem(NytheriaTab.WIDGETS, currentTab == NytheriaTab.WIDGETS, onSelectTab)
                BottomNavItem(NytheriaTab.SETTINGS, currentTab == NytheriaTab.SETTINGS, onSelectTab)
            }
        }

        // Center glowing Player orb
        Box(
            modifier = Modifier
                .offset(y = (-12).dp)
                .size(62.dp)
                .shadow(16.dp, CircleShape, ambientColor = tokens.accent, spotColor = tokens.secondary)
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(tokens.accent, Color(0xFFE040FB), tokens.secondary)))
                .border(2.dp, Color.White.copy(alpha = 0.6f), CircleShape)
                .clickable { onSelectTab(NytheriaTab.PLAYER) }
                .testTag("nav_center_player_button"),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.GraphicEq,
                contentDescription = "Abrir reproductor",
                tint = Color.White,
                modifier = Modifier.size(if (isPlaying) 30.dp else 26.dp)
            )
        }
    }
}

@Composable
private fun BottomNavItem(
    tab: NytheriaTab,
    selected: Boolean,
    onSelect: (NytheriaTab) -> Unit
) {
    val tokens = LocalNytheriaTokens.current
    val tint = if (selected) tokens.accent else MaterialTheme.colorScheme.onSurfaceVariant
    val icon = when (tab) {
        NytheriaTab.HOME -> if (selected) Icons.Filled.Home else Icons.Outlined.Home
        NytheriaTab.LIBRARY -> if (selected) Icons.Filled.LibraryMusic else Icons.Outlined.LibraryMusic
        NytheriaTab.WIDGETS -> if (selected) Icons.Filled.Widgets else Icons.Outlined.Widgets
        NytheriaTab.SETTINGS -> if (selected) Icons.Filled.Settings else Icons.Outlined.Settings
        NytheriaTab.PLAYER -> Icons.Filled.GraphicEq
    }
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable { onSelect(tab) }
            .padding(horizontal = 10.dp, vertical = 6.dp)
            .testTag("nav_tab_${tab.name.lowercase()}"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(icon, contentDescription = tab.label, tint = tint, modifier = Modifier.size(22.dp))
        Text(
            text = tab.label,
            fontSize = 10.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = tint,
            maxLines = 1
        )
    }
}
