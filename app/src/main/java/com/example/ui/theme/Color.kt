package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Aura Royal Indigo + Deep Midnight Night Palette
val DarkBgStart = Color(0xFF0A0D1A)
val DarkBgCenter = Color(0xFF0E1122)
val DarkBgEnd = Color(0xFF090B16)

val GlassDarkSurface = Color(0xF515192D)
val GlassDarkCard = Color(0xF2191E36)
val GlassDarkBorder = Color(0x557C5CFF)
val GlassDarkBorderSubtle = Color(0x382B3152)

// Aura Royal Indigo + Pure Porcelain Daylight Palette
val LightBgStart = Color(0xFFF6F7FB)
val LightBgCenter = Color(0xFFF1F3F9)
val LightBgEnd = Color(0xFFECEFF7)

val GlassLightSurface = Color(0xFFF3F4F8)
val GlassLightCard = Color(0xFFFFFFFF)
val GlassLightBorder = Color(0x66C7CDE0)
val GlassLightBorderSubtle = Color(0xFFE5E7F0)

// Aura Royal Indigo Shared Signature Constants
val AuraHeroTop = Color(0xFF3914CC)
val AuraHeroMid = Color(0xFF270B9A)
val AuraHeroBottom = Color(0xFF180566)
val AuraVioletButtonStart = Color(0xFF5D34FF)
val AuraVioletButtonEnd = Color(0xFF3410BE)
val AuraIndigoSurfaceDark = Color(0xFF13162A)
val AuraIndigoInputLight = Color(0xFFF4F5F8)
val AuraIndigoInputDark = Color(0xFF1B1F34)

// Dark Mode Accent Colors (Electric Iris + Emerald/Amber/Rose)
val CyanNeon = Color(0xFF9E82FF)
val BlueNeon = Color(0xFF5D34FF)
val EmeraldNeon = Color(0xFF10B981)
val AmberNeon = Color(0xFFF59E0B)
val RoseNeon = Color(0xFFF43F5E)

// Light Mode Daylight Jewel Accent Colors (>= 4.5:1 WCAG AA on white & light surfaces)
val CyanLight = Color(0xFF471BE0)
val BlueLight = Color(0xFF3914CC)
val EmeraldLight = Color(0xFF059669)
val AmberLight = Color(0xFFB45309)
val RoseLight = Color(0xFFDC2626)
val IndigoLight = Color(0xFF471BE0)

// Brand Logo Accent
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
