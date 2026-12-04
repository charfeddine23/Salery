package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Liquid Glass v3 - Dark Obsidian & Neon Accents (Only 10% subtle transparency = 90% opacity)
val DarkBgStart = Color(0xFF090D16)
val DarkBgCenter = Color(0xFF0E1726)
val DarkBgEnd = Color(0xFF0B1220)

val GlassDarkSurface = Color(0xF2111C30) // 95% opacity (only 5% transparency, solid & readable)
val GlassDarkCard = Color(0xE814223E)    // 91% opacity (only 9% transparency)
val GlassDarkBorder = Color(0x5564B5F6)  // Specular neon cyan edge
val GlassDarkBorderSubtle = Color(0x3380D8FF)

// Liquid Glass v3 - Light Crystal & Daylight Editorial Accents
val LightBgStart = Color(0xFFF6F8FC)
val LightBgCenter = Color(0xFFEDF2F8)
val LightBgEnd = Color(0xFFE5ECF6)

val GlassLightSurface = Color(0xF5EEF3FA) // Distinct recessed cool mist inside cards
val GlassLightCard = Color(0xFAFFFFFF)    // Crisp frosted porcelain card lifted over canvas
val GlassLightBorder = Color(0x7094A3B8)
val GlassLightBorderSubtle = Color(0x47CBD5E1)

// Dark Mode Neon Accent Colors
val CyanNeon = Color(0xFF00E5FF)
val BlueNeon = Color(0xFF2979FF)
val EmeraldNeon = Color(0xFF00E676)
val AmberNeon = Color(0xFFFFAB00)
val RoseNeon = Color(0xFFFF1744)

// Light Mode Daylight Jewel Accent Colors (>= 4.5:1 WCAG AA on white & light frosted glass)
val CyanLight = Color(0xFF0369A1)
val BlueLight = Color(0xFF1D4ED8)
val EmeraldLight = Color(0xFF047857)
val AmberLight = Color(0xFFB45309)
val RoseLight = Color(0xFFBE123C)
val IndigoLight = Color(0xFF4338CA)

// Brand Logo Accent (matches the vibrant orange "X" in vaultix_brand_logo.png)
val VaultixBrandOrange = Color(0xFFFF9500)
val VaultixBrandOrangeLight = Color(0xFFC2410C)

// Quick Action Refined Palette
val IncomeBtnGradient = Brush.horizontalGradient(
    colors = listOf(Color(0xFF059669), Color(0xFF10B981))
)
val ExpenseBtnGradient = Brush.horizontalGradient(
    colors = listOf(Color(0xFFE11D48), Color(0xFFF43F5E))
)
val DebtBtnGradient = Brush.horizontalGradient(
    colors = listOf(Color(0xFF0284C7), Color(0xFF2563EB))
)

// Text Colors
val TextDarkPrimary = Color(0xFFF8FAFC)
val TextDarkSecondary = Color(0xFF94A3B8)
val TextDarkMuted = Color(0xFF64748B)

val TextLightPrimary = Color(0xFF0F172A)
val TextLightSecondary = Color(0xFF334155)
val TextLightMuted = Color(0xFF64748B)

// Gradients
val GlassHighlightGradient = Brush.linearGradient(
    colors = listOf(Color(0x55FFFFFF), Color(0x14FFFFFF), Color(0x00FFFFFF))
)
