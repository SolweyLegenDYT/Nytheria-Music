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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppFontChoice
import com.example.data.AppThemeMode
import com.example.data.BackgroundPreset
import com.example.data.ButtonShapeChoice
import com.example.data.NytheriaSettings
import com.example.data.VisualThemePreset
import com.example.playback.PlaybackState
import com.example.ui.components.GlassCard
import com.example.ui.components.LiveBackground
import com.example.ui.components.MediaArtImage
import com.example.ui.theme.AccentSwatches
import com.example.ui.theme.LocalNytheriaTokens
import com.example.ui.theme.fontFamilyFor
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SettingsScreen(
    settings: NytheriaSettings,
    playback: PlaybackState,
    onUpdateSettings: (NytheriaSettings) -> Unit,
    onPickImage: () -> Unit,
    onPickVideo: () -> Unit,
    onOpenLockPreview: () -> Unit,
    onLaunchRealLockScreen: () -> Unit,
    onShowNotification: () -> Unit,
    onOpenEq: () -> Unit,
    onOpenTimer: () -> Unit,
    onApplyChanges: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalNytheriaTokens.current
    val track = playback.currentTrack ?: playback.queue.first()
    val timeNow = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
    val dateNow = SimpleDateFormat("EEEE, d MMM", Locale.getDefault()).format(Date())

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 12.dp, bottom = 180.dp, start = 16.dp, end = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Ajustes", style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.onBackground)
                    Text("Personaliza tu sonido, fondo vivo y bloqueo", style = MaterialTheme.typography.bodySmall, color = tokens.secondary)
                }
                Surface(shape = RoundedCornerShape(14.dp), color = tokens.accent.copy(alpha = 0.25f)) {
                    Text("● v2.4.1", modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp), style = MaterialTheme.typography.labelMedium, color = Color.White)
                }
            }
        }

        // 1. FONDO VIVO PERSONALIZABLE
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Fondo Vivo (en toda la app)", style = MaterialTheme.typography.titleMedium)

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = onPickImage,
                            modifier = Modifier.weight(1f).height(48.dp).testTag("settings_pick_image"),
                            colors = ButtonDefaults.buttonColors(containerColor = tokens.accent)
                        ) {
                            Icon(Icons.Default.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Elegir Imagen", maxLines = 1)
                        }
                        Button(
                            onClick = onPickVideo,
                            modifier = Modifier.weight(1f).height(48.dp).testTag("settings_pick_video"),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.14f)),
                            border = BorderStroke(1.dp, tokens.secondary)
                        ) {
                            Icon(Icons.Default.Videocam, contentDescription = null, tint = tokens.secondary, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Elegir Video", color = Color.White, maxLines = 1)
                        }
                    }

                    // Preset wallpaper thumbnails
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(BackgroundPreset.entries) { preset ->
                            val selected = settings.customBgUri == null && settings.backgroundPreset == preset
                            Box(
                                modifier = Modifier
                                    .size(72.dp, 88.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .border(if (selected) 2.5.dp else 1.dp, if (selected) tokens.secondary else tokens.glassBorder, RoundedCornerShape(14.dp))
                                    .clickable {
                                        onUpdateSettings(settings.copy(backgroundPreset = preset, customBgUri = null, customBgIsVideo = false))
                                    }
                            ) {
                                MediaArtImage(preset.drawableRes, preset.label, modifier = Modifier.fillMaxSize(), shape = RoundedCornerShape(14.dp))
                                if (selected) {
                                    Box(modifier = Modifier.padding(4.dp).size(20.dp).align(Alignment.TopEnd).clip(CircleShape).background(tokens.accent), contentAlignment = Alignment.Center) {
                                        Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(12.dp))
                                    }
                                }
                            }
                        }
                        item {
                            Box(
                                modifier = Modifier
                                    .size(72.dp, 88.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color.White.copy(alpha = 0.08f))
                                    .border(1.dp, tokens.glassBorder, RoundedCornerShape(14.dp))
                                    .clickable(onClick = onPickImage),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(Icons.Default.Add, contentDescription = "Galería", tint = Color.White)
                                    Text("Galería", style = MaterialTheme.typography.labelMedium, color = Color.White)
                                }
                            }
                        }
                    }

                    LabeledSlider("Desenfoque (Blur)", settings.bgBlur, tokens.accent) { onUpdateSettings(settings.copy(bgBlur = it)) }
                    LabeledSlider("Brillo", settings.bgBrightness, tokens.secondary) { onUpdateSettings(settings.copy(bgBrightness = it)) }
                    LabeledSlider("Opacidad", settings.bgOpacity, tokens.accent) { onUpdateSettings(settings.copy(bgOpacity = it)) }
                    LabeledSlider("Oscurecer fondo", settings.bgDim, tokens.secondary) { onUpdateSettings(settings.copy(bgDim = it)) }

                    ToggleRow("Usar mismo fondo en toda la app", settings.useSameBgEverywhere) {
                        onUpdateSettings(settings.copy(useSameBgEverywhere = it))
                    }
                    ToggleRow("Fondo LIVE con IA según canción", settings.aiLiveBgEnabled) {
                        onUpdateSettings(settings.copy(aiLiveBgEnabled = it))
                    }
                }
            }
        }

        // 2. APARIENCIA & TEMAS
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Apariencia", style = MaterialTheme.typography.titleMedium)

                    Text("Tema rápido", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        VisualThemePreset.entries.forEach { preset ->
                            val sel = settings.visualThemePreset == preset
                            Surface(
                                modifier = Modifier.weight(1f).clickable {
                                    onUpdateSettings(
                                        settings.copy(
                                            visualThemePreset = preset,
                                            accentHex = preset.accentHex,
                                            backgroundPreset = preset.backgroundPreset,
                                            customBgUri = null
                                        )
                                    )
                                },
                                shape = RoundedCornerShape(12.dp),
                                color = if (sel) Color(preset.accentHex).copy(alpha = 0.42f) else Color.White.copy(alpha = 0.08f),
                                border = BorderStroke(1.dp, if (sel) Color(preset.secondaryHex) else Color.Transparent)
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 8.dp)) {
                                    Text(preset.label, style = MaterialTheme.typography.labelMedium, color = Color.White, maxLines = 1)
                                }
                            }
                        }
                    }

                    Text("Modo", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        AppThemeMode.entries.forEach { mode ->
                            val sel = settings.themeMode == mode
                            Surface(
                                modifier = Modifier.weight(1f).clickable { onUpdateSettings(settings.copy(themeMode = mode)) },
                                shape = RoundedCornerShape(12.dp),
                                color = if (sel) tokens.accent else Color.White.copy(alpha = 0.08f)
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 9.dp)) {
                                    Text(mode.label, style = MaterialTheme.typography.labelLarge, color = Color.White)
                                }
                            }
                        }
                    }

                    Text("Color de acento", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        AccentSwatches.forEach { hex ->
                            val sel = settings.accentHex == hex
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(Color(hex))
                                    .border(if (sel) 2.5.dp else 0.dp, Color.White, CircleShape)
                                    .clickable { onUpdateSettings(settings.copy(accentHex = hex)) },
                                contentAlignment = Alignment.Center
                            ) {
                                if (sel) Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            }
                        }
                    }

                    Text("Fuente", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        AppFontChoice.entries.forEach { font ->
                            val sel = settings.fontChoice == font
                            Surface(
                                modifier = Modifier.weight(1f).clickable { onUpdateSettings(settings.copy(fontChoice = font)) },
                                shape = RoundedCornerShape(14.dp),
                                color = if (sel) tokens.accent.copy(alpha = 0.35f) else Color.White.copy(alpha = 0.06f),
                                border = BorderStroke(1.dp, if (sel) tokens.secondary else tokens.glassBorder)
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp)) {
                                    Text(font.label, fontFamily = fontFamilyFor(font), fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                    Text(font.tagline, style = MaterialTheme.typography.labelMedium, color = Color.White.copy(alpha = 0.65f), maxLines = 1)
                                }
                            }
                        }
                    }

                    Text("Forma de botones", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        ButtonShapeChoice.entries.forEach { shape ->
                            val sel = settings.buttonShape == shape
                            Surface(
                                modifier = Modifier.weight(1f).clickable { onUpdateSettings(settings.copy(buttonShape = shape)) },
                                shape = RoundedCornerShape(12.dp),
                                color = if (sel) tokens.accent else Color.White.copy(alpha = 0.08f)
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 8.dp)) {
                                    Text(shape.label, style = MaterialTheme.typography.labelLarge, color = Color.White)
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3. REPRODUCTOR & AUDIO PRO
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Reproductor", style = MaterialTheme.typography.titleMedium)
                    ToggleRow("Mostrar letras sincronizadas", settings.showLyrics) { onUpdateSettings(settings.copy(showLyrics = it)) }
                    ToggleRow("Mostrar cola (Lo que sigue)", settings.showQueue) { onUpdateSettings(settings.copy(showQueue = it)) }
                    ToggleRow("Controles en pantalla de bloqueo", settings.lockScreenControls) { onUpdateSettings(settings.copy(lockScreenControls = it)) }
                    ToggleRow("Audio Espacial", settings.spatialAudio) { onUpdateSettings(settings.copy(spatialAudio = it)) }
                    ToggleRow("Calidad Lossless (Hi-Res)", settings.losslessEnabled) { onUpdateSettings(settings.copy(losslessEnabled = it)) }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth().padding(top = 6.dp)) {
                        Button(onClick = onOpenEq, modifier = Modifier.weight(1f).height(48.dp), colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.14f))) {
                            Icon(Icons.Default.Equalizer, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Ecualizador")
                        }
                        Button(onClick = onOpenTimer, modifier = Modifier.weight(1f).height(48.dp), colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.14f))) {
                            Icon(Icons.Default.Timer, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Temporizador")
                        }
                    }
                }
            }
        }

        // 4. PANTALLA DE BLOQUEO CON VISTA PREVIA EN VIVO
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Lock, contentDescription = null, tint = tokens.secondary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Pantalla de Bloqueo", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                        Surface(shape = RoundedCornerShape(10.dp), color = tokens.accent.copy(alpha = 0.3f)) {
                            Text("VISTA PREVIA", modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp), style = MaterialTheme.typography.labelMedium, color = Color.White)
                        }
                    }

                    // Live Lock Screen Mini Preview
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(176.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .border(1.5.dp, tokens.secondary.copy(alpha = 0.6f), RoundedCornerShape(22.dp))
                            .clickable(onClick = onOpenLockPreview)
                            .testTag("settings_lock_preview_card")
                    ) {
                        LiveBackground(settings = settings, aiMood = null, bassLevel = playback.bassLevel, reduceMotion = settings.lockReduceMotion)
                        Column(
                            modifier = Modifier.fillMaxSize().padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(dateNow, style = MaterialTheme.typography.labelMedium, color = Color.White.copy(alpha = 0.85f))
                                Text(timeNow, fontSize = 36.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                            Surface(shape = RoundedCornerShape(18.dp), color = Color.Black.copy(alpha = 0.45f), border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)), modifier = Modifier.fillMaxWidth()) {
                                Row(modifier = Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                    MediaArtImage(track.coverRes, track.title, modifier = Modifier.size(40.dp), shape = RoundedCornerShape(10.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(track.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = Color.White, maxLines = 1)
                                        Text(track.artist, style = MaterialTheme.typography.labelMedium, color = Color.White.copy(alpha = 0.75f), maxLines = 1)
                                    }
                                    Icon(Icons.Default.SkipPrevious, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Icon(if (playback.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow, contentDescription = null, tint = tokens.secondary, modifier = Modifier.size(22.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Icon(Icons.Default.SkipNext, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Icon(Icons.Default.Favorite, contentDescription = null, tint = Color(0xFFFF4F8B), modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }

                    ToggleRow("Autoplay video en bloqueo", settings.lockAutoplayVideo) { onUpdateSettings(settings.copy(lockAutoplayVideo = it)) }
                    ToggleRow("Ahorrar batería (reducir movimiento)", settings.lockReduceMotion) { onUpdateSettings(settings.copy(lockReduceMotion = it)) }
                    ToggleRow("Mostrar letras en bloqueo", settings.lockShowLyrics) { onUpdateSettings(settings.copy(lockShowLyrics = it)) }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = onShowNotification,
                            modifier = Modifier.weight(1f).height(48.dp).testTag("settings_show_notif_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = tokens.accent.copy(alpha = 0.35f)),
                            border = BorderStroke(1.dp, tokens.secondary)
                        ) {
                            Text("Panel Notific.", maxLines = 1, color = Color.White)
                        }
                        Button(
                            onClick = onLaunchRealLockScreen,
                            modifier = Modifier.weight(1f).height(48.dp).testTag("settings_real_lock_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.14f))
                        ) {
                            Text("Bloqueo Real", maxLines = 1, color = Color.White)
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = onOpenLockPreview,
                            modifier = Modifier.weight(1f).height(48.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.10f))
                        ) {
                            Text("Vista previa", maxLines = 1)
                        }
                        Button(
                            onClick = onApplyChanges,
                            modifier = Modifier.weight(1f).height(48.dp).testTag("settings_apply_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                            contentPadding = PaddingValues()
                        ) {
                            Box(
                                modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(24.dp)).background(Brush.horizontalGradient(listOf(tokens.accent, tokens.secondary))),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("Aplicar Cambios ✓", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LabeledSlider(
    label: String,
    value: Float,
    color: Color,
    onValueChange: (Float) -> Unit
) {
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.bodySmall)
            Text("${(value * 100).toInt()}%", style = MaterialTheme.typography.labelLarge, color = color)
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            colors = SliderDefaults.colors(activeTrackColor = color, thumbColor = Color.White)
        )
    }
}

@Composable
private fun ToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
