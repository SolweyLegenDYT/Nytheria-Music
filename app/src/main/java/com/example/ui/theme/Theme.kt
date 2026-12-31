package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import com.example.data.AppFontChoice
import com.example.data.AppThemeMode
import com.example.data.ButtonShapeChoice

data class NytheriaTokens(
    val accent: Color = NytheriaViolet,
    val secondary: Color = NytheriaCyan,
    val glassSurface: Color = NytheriaGlassSurface,
    val glassBorder: Color = NytheriaGlassBorder,
    val isDark: Boolean = true,
    val buttonShapeChoice: ButtonShapeChoice = ButtonShapeChoice.ROUNDED
) {
    fun controlShape(): Shape = when (buttonShapeChoice) {
        ButtonShapeChoice.ROUNDED -> RoundedCornerShape(18.dp)
        ButtonShapeChoice.CAPSULE -> RoundedCornerShape(50)
        ButtonShapeChoice.SQUARE -> RoundedCornerShape(6.dp)
    }
}

val LocalNytheriaTokens = compositionLocalOf { NytheriaTokens() }

@Composable
fun NytheriaTheme(
    themeMode: AppThemeMode = AppThemeMode.DARK,
    accentHex: Long = 0xFF9B5CFF,
    secondaryHex: Long = 0xFF22D3EE,
    fontChoice: AppFontChoice = AppFontChoice.SORA,
    buttonShape: ButtonShapeChoice = ButtonShapeChoice.ROUNDED,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        AppThemeMode.DARK -> true
        AppThemeMode.LIGHT -> false
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val accent = Color(accentHex)
    val secondary = Color(secondaryHex)

    val colorScheme = if (isDark) {
        darkColorScheme(
            primary = accent,
            onPrimary = Color.White,
            secondary = secondary,
            onSecondary = NytheriaObsidian,
            tertiary = NytheriaMagenta,
            background = NytheriaObsidian,
            onBackground = Color(0xFFF8F6FF),
            surface = NytheriaDeepSpace,
            onSurface = Color(0xFFF8F6FF),
            surfaceVariant = Color(0xFF1A1434),
            onSurfaceVariant = Color(0xFFBDB4E0)
        )
    } else {
        lightColorScheme(
            primary = accent,
            onPrimary = Color.White,
            secondary = secondary,
            onSecondary = Color.White,
            tertiary = NytheriaMagenta,
            background = Color(0xFFF4F1FF),
            onBackground = Color(0xFF120C28),
            surface = Color(0xFFFFFFFF),
            onSurface = Color(0xFF120C28),
            surfaceVariant = Color(0xFFE9E2FF),
            onSurfaceVariant = Color(0xFF493E70)
        )
    }

    val tokens = NytheriaTokens(
        accent = accent,
        secondary = secondary,
        glassSurface = if (isDark) Color(0x9915102B) else Color(0xBFFFFFFF),
        glassBorder = accent.copy(alpha = if (isDark) 0.36f else 0.48f),
        isDark = isDark,
        buttonShapeChoice = buttonShape
    )

    val shapes = Shapes(
        small = RoundedCornerShape(12.dp),
        medium = RoundedCornerShape(20.dp),
        large = RoundedCornerShape(28.dp)
    )

    CompositionLocalProvider(LocalNytheriaTokens provides tokens) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = buildNytheriaTypography(fontChoice),
            shapes = shapes,
            content = content
        )
    }
}
