package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.AiPlaylistResult
import com.example.data.MediaItem
import com.example.ui.theme.LocalNytheriaTokens

sealed interface AiUiState<out T> {
    data object Idle : AiUiState<Nothing>
    data object Loading : AiUiState<Nothing>
    data class Success<T>(val data: T) : AiUiState<T>
    data class Error(val message: String) : AiUiState<Nothing>
}

@Composable
fun EqualizerDialog(
    bands: List<Float>,
    onUpdateBand: (Int, Float) -> Unit,
    onDismiss: () -> Unit
) {
    val tokens = LocalNytheriaTokens.current
    val labels = listOf("60Hz", "230Hz", "910Hz", "3.6kHz", "14kHz")
    Dialog(onDismissRequest = onDismiss) {
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Text("Ecualizador Spatial", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Cerrar")
                    }
                }
                Text("Ajusta la respuesta de frecuencia Lossless", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(12.dp))
                bands.forEachIndexed { idx, value ->
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Text(labels.getOrElse(idx) { "B${idx + 1}" }, modifier = Modifier.width(52.dp), style = MaterialTheme.typography.labelLarge)
                        Slider(
                            value = value,
                            onValueChange = { onUpdateBand(idx, it) },
                            colors = SliderDefaults.colors(thumbColor = tokens.secondary, activeTrackColor = tokens.accent),
                            modifier = Modifier.weight(1f)
                        )
                        Text("${((value - 0.5f) * 24).toInt()}dB", modifier = Modifier.width(42.dp), style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

@Composable
fun SleepTimerDialog(
    remainingSec: Int?,
    onSelectMinutes: (Int?) -> Unit,
    onDismiss: () -> Unit
) {
    val tokens = LocalNytheriaTokens.current
    val options = listOf(15, 30, 45, 60)
    Dialog(onDismissRequest = onDismiss) {
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.Timer, contentDescription = null, tint = tokens.secondary)
                    Spacer(Modifier.width(8.dp))
                    Text("Temporizador", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Cerrar")
                    }
                }
                if (remainingSec != null) {
                    Text(
                        "Activo: ${remainingSec / 60}m ${remainingSec % 60}s restantes",
                        color = tokens.secondary,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    options.forEach { min ->
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clickable {
                                    onSelectMinutes(min)
                                    onDismiss()
                                },
                            shape = RoundedCornerShape(14.dp),
                            color = tokens.accent.copy(alpha = 0.25f)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("${min}m", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = {
                        onSelectMinutes(null)
                        onDismiss()
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.14f))
                ) {
                    Text("Desactivar temporizador")
                }
            }
        }
    }
}

@Composable
fun AiDjDialog(
    state: AiUiState<AiPlaylistResult>,
    catalog: List<MediaItem>,
    onGenerate: (String) -> Unit,
    onPlayPlaylist: (List<MediaItem>) -> Unit,
    onDismiss: () -> Unit
) {
    val tokens = LocalNytheriaTokens.current
    var prompt by remember { mutableStateOf("Hazme una playlist para manejar de noche") }
    Dialog(onDismissRequest = onDismiss) {
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Brush.linearGradient(listOf(tokens.accent, tokens.secondary))),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                    Spacer(Modifier.width(10.dp))
                    Text("DJ AI de Nytheria", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Cerrar")
                    }
                }
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = prompt,
                    onValueChange = { prompt = it },
                    label = { Text("Describe tu momento o vibra") },
                    modifier = Modifier.fillMaxWidth().testTag("ai_dj_prompt_input"),
                    maxLines = 2
                )
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Noche neón", "Gym hype", "Chill lluvia").forEach { chip ->
                        Surface(
                            modifier = Modifier.clickable { prompt = "Hazme una playlist estilo $chip con mi música local" },
                            shape = RoundedCornerShape(12.dp),
                            color = tokens.accent.copy(alpha = 0.22f)
                        ) {
                            Text(chip, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = { onGenerate(prompt) },
                    enabled = state !is AiUiState.Loading && prompt.isNotBlank(),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("ai_dj_generate_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = tokens.accent)
                ) {
                    if (state is AiUiState.Loading) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                        Spacer(Modifier.width(8.dp))
                        Text("Mezclando sesión…")
                    } else {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Generar Mix con IA")
                    }
                }

                when (state) {
                    is AiUiState.Error -> {
                        Spacer(Modifier.height(10.dp))
                        Text(state.message, color = Color(0xFFFF7A90), style = MaterialTheme.typography.bodySmall)
                    }
                    is AiUiState.Success -> {
                        val tracks = state.data.trackIds.mapNotNull { id -> catalog.firstOrNull { it.id == id } }
                        Spacer(Modifier.height(12.dp))
                        Text(state.data.title, style = MaterialTheme.typography.titleMedium, color = tokens.secondary)
                        Text(state.data.djIntro, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                        Text(state.data.transitionNote, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(8.dp))
                        tracks.forEachIndexed { idx, t ->
                            Text("${idx + 1}. ${t.title} — ${t.artist} (${t.durationText})", style = MaterialTheme.typography.bodySmall)
                        }
                        if (tracks.isNotEmpty()) {
                            Spacer(Modifier.height(10.dp))
                            Button(
                                onClick = {
                                    onPlayPlaylist(tracks)
                                    onDismiss()
                                },
                                modifier = Modifier.fillMaxWidth().height(48.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = tokens.secondary)
                            ) {
                                Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.Black)
                                Spacer(Modifier.width(6.dp))
                                Text("Reproducir sesión AI", color = Color.Black, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    else -> Unit
                }
            }
        }
    }
}
