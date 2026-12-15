package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Royal Bahi-Khata & Wedding Studio Brand Palette (Light)
val KhataMaroon = Color(0xFF7A1935)
val KhataMaroonDeep = Color(0xFF540F23)
val KhataMaroonSoft = Color(0xFFFCE8EE)
val KhataOnMaroonSoft = Color(0xFF4A0D1F)

val StudioGold = Color(0xFFB87E1A)
val StudioGoldSoft = Color(0xFFFEF3DC)
val StudioOnGoldSoft = Color(0xFF452C00)

val PaperIvory = Color(0xFFFAF7F2)
val PaperWhite = Color(0xFFFFFFFF)
val PaperSand = Color(0xFFF2ECE2)
val PaperSandHigh = Color(0xFFEAE1D4)
val InkCharcoal = Color(0xFF1F1A18)
val InkMuted = Color(0xFF645A55)
val HairlineWarm = Color(0xFFE3D8C9)

// Royal Bahi-Khata & Wedding Studio Brand Palette (Dark)
val DarkMaroonPrimary = Color(0xFFFFB2C2)
val DarkOnMaroonPrimary = Color(0xFF5F0E26)
val DarkMaroonContainer = Color(0xFF6B1630)
val DarkOnMaroonContainer = Color(0xFFFFD9E1)

val DarkGoldSecondary = Color(0xFFECC06B)
val DarkOnGoldSecondary = Color(0xFF402B00)
val DarkGoldContainer = Color(0xFF5C4008)
val DarkOnGoldContainer = Color(0xFFFFE2AB)

val DarkCanvas = Color(0xFF151211)
val DarkSurface = Color(0xFF1F1B19)
val DarkSurfaceHigh = Color(0xFF2B2522)
val DarkInk = Color(0xFFF4ECE5)
val DarkInkMuted = Color(0xFFB5A8A0)
val DarkHairline = Color(0xFF3A322E)

@Immutable
data class KhataSemanticColors(
    val dueRed: Color,
    val dueRedContainer: Color,
    val partialAmber: Color,
    val partialAmberContainer: Color,
    val paidGreen: Color,
    val paidGreenContainer: Color,
    val billIndigo: Color,
    val billIndigoContainer: Color,
    val customerGold: Color,
    val customerGoldContainer: Color,
    val whatsappTeal: Color,
    val whatsappTealContainer: Color,
    val bannerOverlayStart: Color,
    val bannerOverlayEnd: Color
)

val LightKhataSemanticColors = KhataSemanticColors(
    dueRed = Color(0xFFC62828),
    dueRedContainer = Color(0xFFFDECEC),
    partialAmber = Color(0xFFB45309),
    partialAmberContainer = Color(0xFFFEF3C7),
    paidGreen = Color(0xFF15803D),
    paidGreenContainer = Color(0xFFE6F7ED),
    billIndigo = Color(0xFF1E3A5F),
    billIndigoContainer = Color(0xFFEBF2FA),
    customerGold = Color(0xFF9A6700),
    customerGoldContainer = Color(0xFFFDF5E2),
    whatsappTeal = Color(0xFF0F7A6C),
    whatsappTealContainer = Color(0xFFE2F5F2),
    bannerOverlayStart = Color(0xD94A0E21),
    bannerOverlayEnd = Color(0x886D1630)
)

val DarkKhataSemanticColors = KhataSemanticColors(
    dueRed = Color(0xFFFF8A80),
    dueRedContainer = Color(0xFF471717),
    partialAmber = Color(0xFFFBBF24),
    partialAmberContainer = Color(0xFF422A08),
    paidGreen = Color(0xFF6EE7B7),
    paidGreenContainer = Color(0xFF123823),
    billIndigo = Color(0xFF93C5FD),
    billIndigoContainer = Color(0xFF172A45),
    customerGold = Color(0xFFFCD34D),
    customerGoldContainer = Color(0xFF3E2D08),
    whatsappTeal = Color(0xFF4DD0B8),
    whatsappTealContainer = Color(0xFF103832),
    bannerOverlayStart = Color(0xE6340917),
    bannerOverlayEnd = Color(0xAA4E1023)
)

val LocalKhataSemanticColors = staticCompositionLocalOf { LightKhataSemanticColors }
