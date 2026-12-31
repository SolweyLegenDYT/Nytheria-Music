package com.example.ui.theme

import androidx.compose.ui.graphics.Color

val NytheriaObsidian = Color(0xFF070511)
val NytheriaDeepSpace = Color(0xFF0E0A1F)
val NytheriaGlassSurface = Color(0xAA17122D)
val NytheriaGlassBorder = Color(0x44A78BFA)

val NytheriaViolet = Color(0xFF9B5CFF)
val NytheriaCyan = Color(0xFF22D3EE)
val NytheriaMagenta = Color(0xFFE040FB)
val NytheriaPink = Color(0xFFFF4F8B)
val NytheriaEmerald = Color(0xFF34D399)
val NytheriaAmber = Color(0xFFFBBF24)
val NytheriaCoral = Color(0xFFFF7A59)

val AccentSwatches = listOf(
    0xFF9B5CFFL, // Violeta Neón
    0xFF22D3EEL, // Cyan Eléctrico
    0xFFE040FBL, // Magenta
    0xFFFF7A59L, // Coral Atardecer
    0xFF34D399L, // Esmeralda
    0xFFFBBF24L, // Ámbar Dorado
    0xFFF8FAFCFFL.and(0xFFFFFFFFL) // Cristal Blanco
)

fun parseHexColor(hex: String, fallback: Color): Color = runCatching {
    Color(android.graphics.Color.parseColor(hex))
}.getOrDefault(fallback)
