package com.example.data

import androidx.annotation.DrawableRes
import com.example.R

enum class MediaKind { AUDIO, VIDEO }

enum class PlayerMode(val label: String) {
    CONCERT("Concierto"),
    CINEMA("Cine"),
    NIGHT("Noche"),
    FOCUS("Enfoque")
}

enum class BackgroundPreset(
    val id: String,
    val label: String,
    val subtitle: String,
    @param:DrawableRes val drawableRes: Int,
    val defaultMood: String
) {
    NEON_CITY("neon_city", "Neon City", "Loop • 0:12", R.drawable.img_bg_neon_city, "hype"),
    OCEAN_SUNSET("ocean_sunset", "Ocean Waves", "Loop • 0:08", R.drawable.img_bg_ocean_sunset, "chill"),
    COSMIC_DRIFT("cosmic_drift", "Cosmic Drift", "Loop • 0:15", R.drawable.img_bg_cosmic_drift, "sad"),
    AURORA_FLOW("aurora_flow", "Aurora Flow", "Loop • 0:10", R.drawable.img_bg_aurora_flow, "chill")
}

enum class AppThemeMode(val label: String) {
    DARK("Oscuro"),
    LIGHT("Claro"),
    SYSTEM("Sistema")
}

enum class AppFontChoice(val id: String, val label: String, val tagline: String) {
    INTER("inter", "Inter", "Moderno • Limpio"),
    SORA("sora", "Sora", "Futurista • Sleek"),
    PLAYFAIR("playfair", "Playfair", "Elegante • Serif")
}

enum class ButtonShapeChoice(val id: String, val label: String) {
    ROUNDED("rounded", "Redondo"),
    CAPSULE("capsule", "Cápsula"),
    SQUARE("square", "Cuadrado")
}

enum class VisualThemePreset(
    val id: String,
    val label: String,
    val accentHex: Long,
    val secondaryHex: Long,
    val backgroundPreset: BackgroundPreset
) {
    NEON("neon", "Neón", 0xFF9B5CFF, 0xFF22D3EE, BackgroundPreset.AURORA_FLOW),
    CYBERPUNK("cyberpunk", "Cyberpunk", 0xFFFF2E93, 0xFF00F0FF, BackgroundPreset.NEON_CITY),
    SUNSET("sunset", "Atardecer", 0xFFFF7A59, 0xFFD946EF, BackgroundPreset.OCEAN_SUNSET),
    OCEAN("ocean", "Océano", 0xFF38BDF8, 0xFF818CF8, BackgroundPreset.COSMIC_DRIFT)
}

enum class WidgetSizeType(val id: String, val label: String, val sizeLabel: String) {
    COMPACT("3x1", "Compacto", "3 × 1"),
    ADVANCED("4x1", "Avanzado", "4 × 1"),
    FULL("4x3", "Completo", "4 × 3")
}

data class LyricLine(
    val timestampMs: Long,
    val text: String
)

data class MediaItem(
    val id: String,
    val title: String,
    val artist: String,
    val album: String,
    val folder: String,
    val format: String,
    val kind: MediaKind,
    val durationMs: Long,
    val sizeBytes: Long = 0L,
    val contentUri: String? = null,
    @param:DrawableRes val coverRes: Int = R.drawable.img_cover_midnight,
    val moodTag: String = "chill",
    val isLocalDevice: Boolean = false,
    val isLiked: Boolean = false,
    val lyrics: List<LyricLine> = emptyList(),
    val bassFrequencyHz: Double = 110.0,
    val bpm: Int = 118
) {
    val durationText: String get() = formatDuration(durationMs)
    val sizeText: String
        get() = if (sizeBytes > 0) {
            val mb = sizeBytes / (1024.0 * 1024.0)
            String.format("%.1f MB", mb)
        } else {
            when (format.uppercase()) {
                "FLAC" -> "28.4 MB"
                "WAV" -> "42.1 MB"
                "MP4", "MKV", "MOV" -> "148.0 MB"
                else -> "8.6 MB"
            }
        }
}

data class AiMoodVisual(
    val mood: String = "chill",
    val sceneName: String = "Aurora Neón",
    val accentHex: String = "#9B5CFF",
    val secondaryHex: String = "#22D3EE",
    val description: String = "Atmósfera cinematográfica sincronizada con la pista."
)

data class AiPlaylistResult(
    val title: String,
    val djIntro: String,
    val transitionNote: String,
    val trackIds: List<String>
)

data class NytheriaSettings(
    val customBgUri: String? = null,
    val customBgIsVideo: Boolean = false,
    val backgroundPreset: BackgroundPreset = BackgroundPreset.NEON_CITY,
    val useSameBgEverywhere: Boolean = true,
    val aiLiveBgEnabled: Boolean = true,
    val bgBlur: Float = 0.28f,
    val bgBrightness: Float = 0.72f,
    val bgOpacity: Float = 0.65f,
    val bgDim: Float = 0.35f,
    val themeMode: AppThemeMode = AppThemeMode.DARK,
    val accentHex: Long = 0xFF9B5CFF,
    val visualThemePreset: VisualThemePreset = VisualThemePreset.NEON,
    val fontChoice: AppFontChoice = AppFontChoice.SORA,
    val buttonShape: ButtonShapeChoice = ButtonShapeChoice.ROUNDED,
    val showLyrics: Boolean = true,
    val showQueue: Boolean = true,
    val lockScreenControls: Boolean = true,
    val spatialAudio: Boolean = true,
    val losslessEnabled: Boolean = true,
    val selectedWidget: WidgetSizeType = WidgetSizeType.FULL,
    val showWidgetOnHome: Boolean = true,
    val syncLiveActivity: Boolean = true,
    val widgetOpacity: Float = 0.78f,
    val widgetBlur: Float = 0.55f,
    val widgetTextColorHex: Long = 0xFFFFFFFF,
    val widgetShape: ButtonShapeChoice = ButtonShapeChoice.ROUNDED,
    val widgetShowLike: Boolean = true,
    val widgetShowShuffle: Boolean = true,
    val widgetShowQueue: Boolean = true,
    val lockAutoplayVideo: Boolean = true,
    val lockReduceMotion: Boolean = false,
    val lockShowLyrics: Boolean = true,
    val eqBands: List<Float> = listOf(0.65f, 0.72f, 0.52f, 0.68f, 0.78f)
)

fun formatDuration(ms: Long): String {
    val totalSec = (ms.coerceAtLeast(0L) / 1000L)
    val min = totalSec / 60L
    val sec = totalSec % 60L
    return String.format("%d:%02d", min, sec)
}
