package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.nytheriaStore: DataStore<Preferences> by preferencesDataStore(name = "nytheria_settings")

class SettingsDataStore(private val context: Context) {

    private object Keys {
        val CUSTOM_BG_URI = stringPreferencesKey("custom_bg_uri")
        val CUSTOM_BG_IS_VIDEO = booleanPreferencesKey("custom_bg_is_video")
        val BG_PRESET = stringPreferencesKey("bg_preset")
        val SAME_BG = booleanPreferencesKey("same_bg")
        val AI_BG = booleanPreferencesKey("ai_bg")
        val BG_BLUR = floatPreferencesKey("bg_blur")
        val BG_BRIGHTNESS = floatPreferencesKey("bg_brightness")
        val BG_OPACITY = floatPreferencesKey("bg_opacity")
        val BG_DIM = floatPreferencesKey("bg_dim")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ACCENT_HEX = longPreferencesKey("accent_hex")
        val VISUAL_THEME = stringPreferencesKey("visual_theme")
        val FONT_CHOICE = stringPreferencesKey("font_choice")
        val BUTTON_SHAPE = stringPreferencesKey("button_shape")
        val SHOW_LYRICS = booleanPreferencesKey("show_lyrics")
        val SHOW_QUEUE = booleanPreferencesKey("show_queue")
        val LOCK_CONTROLS = booleanPreferencesKey("lock_controls")
        val SPATIAL_AUDIO = booleanPreferencesKey("spatial_audio")
        val LOSSLESS = booleanPreferencesKey("lossless")
        val WIDGET_SELECTED = stringPreferencesKey("widget_selected")
        val WIDGET_SHOW_HOME = booleanPreferencesKey("widget_show_home")
        val WIDGET_SYNC_LIVE = booleanPreferencesKey("widget_sync_live")
        val WIDGET_OPACITY = floatPreferencesKey("widget_opacity")
        val WIDGET_BLUR = floatPreferencesKey("widget_blur")
        val WIDGET_SHAPE = stringPreferencesKey("widget_shape")
        val WIDGET_TEXT_COLOR = longPreferencesKey("widget_text_color")
        val LOCK_AUTOPLAY = booleanPreferencesKey("lock_autoplay")
        val LOCK_REDUCE_MOTION = booleanPreferencesKey("lock_reduce_motion")
        val LOCK_SHOW_LYRICS = booleanPreferencesKey("lock_show_lyrics")
    }

    val settingsFlow: Flow<NytheriaSettings> = context.nytheriaStore.data.map { p ->
        val presetName = p[Keys.BG_PRESET]
        val visualThemeName = p[Keys.VISUAL_THEME]
        NytheriaSettings(
            customBgUri = p[Keys.CUSTOM_BG_URI]?.takeIf { it.isNotBlank() },
            customBgIsVideo = p[Keys.CUSTOM_BG_IS_VIDEO] ?: false,
            backgroundPreset = BackgroundPreset.entries.firstOrNull { it.id == presetName } ?: BackgroundPreset.NEON_CITY,
            useSameBgEverywhere = p[Keys.SAME_BG] ?: true,
            aiLiveBgEnabled = p[Keys.AI_BG] ?: true,
            bgBlur = p[Keys.BG_BLUR] ?: 0.28f,
            bgBrightness = p[Keys.BG_BRIGHTNESS] ?: 0.72f,
            bgOpacity = p[Keys.BG_OPACITY] ?: 0.65f,
            bgDim = p[Keys.BG_DIM] ?: 0.35f,
            themeMode = AppThemeMode.entries.firstOrNull { it.name == p[Keys.THEME_MODE] } ?: AppThemeMode.DARK,
            accentHex = p[Keys.ACCENT_HEX] ?: 0xFF9B5CFF,
            visualThemePreset = VisualThemePreset.entries.firstOrNull { it.id == visualThemeName } ?: VisualThemePreset.NEON,
            fontChoice = AppFontChoice.entries.firstOrNull { it.id == p[Keys.FONT_CHOICE] } ?: AppFontChoice.SORA,
            buttonShape = ButtonShapeChoice.entries.firstOrNull { it.id == p[Keys.BUTTON_SHAPE] } ?: ButtonShapeChoice.ROUNDED,
            showLyrics = p[Keys.SHOW_LYRICS] ?: true,
            showQueue = p[Keys.SHOW_QUEUE] ?: true,
            lockScreenControls = p[Keys.LOCK_CONTROLS] ?: true,
            spatialAudio = p[Keys.SPATIAL_AUDIO] ?: true,
            losslessEnabled = p[Keys.LOSSLESS] ?: true,
            selectedWidget = WidgetSizeType.entries.firstOrNull { it.id == p[Keys.WIDGET_SELECTED] } ?: WidgetSizeType.FULL,
            showWidgetOnHome = p[Keys.WIDGET_SHOW_HOME] ?: true,
            syncLiveActivity = p[Keys.WIDGET_SYNC_LIVE] ?: true,
            widgetOpacity = p[Keys.WIDGET_OPACITY] ?: 0.78f,
            widgetBlur = p[Keys.WIDGET_BLUR] ?: 0.55f,
            widgetShape = ButtonShapeChoice.entries.firstOrNull { it.id == p[Keys.WIDGET_SHAPE] } ?: ButtonShapeChoice.ROUNDED,
            widgetTextColorHex = p[Keys.WIDGET_TEXT_COLOR] ?: 0xFFFFFFFF,
            lockAutoplayVideo = p[Keys.LOCK_AUTOPLAY] ?: true,
            lockReduceMotion = p[Keys.LOCK_REDUCE_MOTION] ?: false,
            lockShowLyrics = p[Keys.LOCK_SHOW_LYRICS] ?: true
        )
    }

    suspend fun save(s: NytheriaSettings) {
        context.nytheriaStore.edit { p ->
            p[Keys.CUSTOM_BG_URI] = s.customBgUri.orEmpty()
            p[Keys.CUSTOM_BG_IS_VIDEO] = s.customBgIsVideo
            p[Keys.BG_PRESET] = s.backgroundPreset.id
            p[Keys.SAME_BG] = s.useSameBgEverywhere
            p[Keys.AI_BG] = s.aiLiveBgEnabled
            p[Keys.BG_BLUR] = s.bgBlur
            p[Keys.BG_BRIGHTNESS] = s.bgBrightness
            p[Keys.BG_OPACITY] = s.bgOpacity
            p[Keys.BG_DIM] = s.bgDim
            p[Keys.THEME_MODE] = s.themeMode.name
            p[Keys.ACCENT_HEX] = s.accentHex
            p[Keys.VISUAL_THEME] = s.visualThemePreset.id
            p[Keys.FONT_CHOICE] = s.fontChoice.id
            p[Keys.BUTTON_SHAPE] = s.buttonShape.id
            p[Keys.SHOW_LYRICS] = s.showLyrics
            p[Keys.SHOW_QUEUE] = s.showQueue
            p[Keys.LOCK_CONTROLS] = s.lockScreenControls
            p[Keys.SPATIAL_AUDIO] = s.spatialAudio
            p[Keys.LOSSLESS] = s.losslessEnabled
            p[Keys.WIDGET_SELECTED] = s.selectedWidget.id
            p[Keys.WIDGET_SHOW_HOME] = s.showWidgetOnHome
            p[Keys.WIDGET_SYNC_LIVE] = s.syncLiveActivity
            p[Keys.WIDGET_OPACITY] = s.widgetOpacity
            p[Keys.WIDGET_BLUR] = s.widgetBlur
            p[Keys.WIDGET_SHAPE] = s.widgetShape.id
            p[Keys.WIDGET_TEXT_COLOR] = s.widgetTextColorHex
            p[Keys.LOCK_AUTOPLAY] = s.lockAutoplayVideo
            p[Keys.LOCK_REDUCE_MOTION] = s.lockReduceMotion
            p[Keys.LOCK_SHOW_LYRICS] = s.lockShowLyrics
        }
    }
}
