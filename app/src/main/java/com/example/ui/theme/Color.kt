package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// STAMBH CLASSES Brand Palette (Inspired by Gold/Black Emblem + Royal Blue/Teal + Saffron Accent)
val StambhBluePrimary = Color(0xFF0E4DA4)
val StambhBlueOnPrimary = Color(0xFFFFFFFF)
val StambhBlueContainer = Color(0xFFD8E6FF)
val StambhOnBlueContainer = Color(0xFF001B3E)

val StambhTealSecondary = Color(0xFF006A6A)
val StambhTealOnSecondary = Color(0xFFFFFFFF)
val StambhTealContainer = Color(0xFF9CF1F0)
val StambhOnTealContainer = Color(0xFF002020)

val StambhSaffronTertiary = Color(0xFFE65100)
val StambhSaffronOnTertiary = Color(0xFFFFFFFF)
val StambhSaffronContainer = Color(0xFFFFDCC8)
val StambhOnSaffronContainer = Color(0xFF331100)

val StambhGold = Color(0xFFD4AF37)
val StambhGoldDark = Color(0xFF9A7B16)

val StambhLightBackground = Color(0xFFF7F9FC)
val StambhLightSurface = Color(0xFFFFFFFF)
val StambhLightSurfaceVariant = Color(0xFFE9EFF7)
val StambhLightOnBackground = Color(0xFF101828)
val StambhLightOnSurfaceVariant = Color(0xFF475467)
val StambhOutlineLight = Color(0xFFD0D5DD)

// Dark Theme Colors
val StambhDarkPrimary = Color(0xFF9ECAFF)
val StambhDarkOnPrimary = Color(0xFF003258)
val StambhDarkPrimaryContainer = Color(0xFF00497D)
val StambhDarkOnPrimaryContainer = Color(0xFFD1E4FF)

val StambhDarkSecondary = Color(0xFF80D5D4)
val StambhDarkOnSecondary = Color(0xFF003737)
val StambhDarkSecondaryContainer = Color(0xFF004F4F)
val StambhDarkOnSecondaryContainer = Color(0xFF9CF1F0)

val StambhDarkTertiary = Color(0xFFFFB74D)
val StambhDarkOnTertiary = Color(0xFF4A2800)
val StambhDarkTertiaryContainer = Color(0xFF6A3C00)
val StambhDarkOnTertiaryContainer = Color(0xFFFFDDB7)

val StambhDarkBackground = Color(0xFF0B121E)
val StambhDarkSurface = Color(0xFF111927)
val StambhDarkSurfaceVariant = Color(0xFF1D2939)
val StambhDarkOnBackground = Color(0xFFF2F4F7)
val StambhDarkOnSurfaceVariant = Color(0xFF98A2B3)
val StambhOutlineDark = Color(0xFF344054)

val SuccessGreen = Color(0xFF16A34A)
val WarningAmber = Color(0xFFD97706)
val ErrorRed = Color(0xFFDC2626)

fun parseColorOrNull(hex: String?): Color? {
    if (hex.isNullOrBlank()) return null
    val cleaned = hex.trim().removePrefix("#")
    return try {
        when (cleaned.length) {
            6 -> Color(("FF$cleaned").toLong(16))
            8 -> Color(cleaned.toLong(16))
            else -> null
        }
    } catch (_: Exception) {
        null
    }
}
