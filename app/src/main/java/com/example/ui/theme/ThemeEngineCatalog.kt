package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

enum class ThemeCategory(val labelEn: String, val labelAr: String) {
    ALL("All", "الكل"),
    CLASSIC("Core", "الأساسية"),
    LUXURY("Luxury", "فاخر وداكن"),
    NEON_CYBER("Neon & Cyber", "نيون ومستقبلي"),
    GLASS_METAL("Glass & Metal", "زجاج ومعدن"),
    MINIMAL_WARM("Minimal & Warm", "بسيط ودافئ")
}

@Immutable
data class AppThemeSpec(
    val id: String,
    val nameEn: String,
    val nameAr: String,
    val taglineEn: String,
    val taglineAr: String,
    val category: ThemeCategory,
    val surfaceEffect: ThemeSurfaceEffect,
    val isExistingClassic: Boolean = false,
    val darkColors: LiquidGlassColors,
    val lightColors: LiquidGlassColors
) {
    fun colors(isDark: Boolean): LiquidGlassColors = if (isDark) darkColors else lightColors
}

private fun darkPalette(
    id: String,
    bgStart: Long,
    bgCenter: Long,
    bgEnd: Long,
    glassSurface: Long,
    glassCard: Long,
    dialogBg: Long,
    border: Long,
    borderSubtle: Long,
    primary: Long,
    secondary: Long,
    textPrimary: Long = 0xFFF8FAFC,
    textSecondary: Long = 0xFF94A3B8,
    textMuted: Long = 0xFF64748B,
    success: Long = 0xFF10B981,
    warning: Long = 0xFFF59E0B,
    error: Long = 0xFFF43F5E,
    effect: ThemeSurfaceEffect = ThemeSurfaceEffect.AURORA_GLASS
): LiquidGlassColors = LiquidGlassColors(
    isDark = true,
    designStyle = id,
    bgStart = Color(bgStart),
    bgCenter = Color(bgCenter),
    bgEnd = Color(bgEnd),
    glassSurface = Color(glassSurface),
    glassCard = Color(glassCard),
    dialogBackground = Color(dialogBg),
    glassBorder = Color(border),
    glassBorderSubtle = Color(borderSubtle),
    primaryNeon = Color(primary),
    secondaryNeon = Color(secondary),
    textPrimary = Color(textPrimary),
    textSecondary = Color(textSecondary),
    textMuted = Color(textMuted),
    successColor = Color(success),
    warningColor = Color(warning),
    errorColor = Color(error),
    glassHighlightBrush = Brush.linearGradient(
        colors = listOf(Color(0x55FFFFFF), Color(0x14FFFFFF), Color(0x00FFFFFF))
    ),
    surfaceEffect = effect
)

private fun lightPalette(
    id: String,
    bgStart: Long,
    bgCenter: Long,
    bgEnd: Long,
    glassSurface: Long = 0xF5EEF3FA,
    glassCard: Long = 0xFAFFFFFF,
    dialogBg: Long = 0xFCFFFFFF,
    border: Long,
    borderSubtle: Long,
    primary: Long,
    secondary: Long,
    textPrimary: Long = 0xFF0F172A,
    textSecondary: Long = 0xFF334155,
    textMuted: Long = 0xFF64748B,
    success: Long = 0xFF047857,
    warning: Long = 0xFFB45309,
    error: Long = 0xFFBE123C,
    effect: ThemeSurfaceEffect = ThemeSurfaceEffect.AURORA_GLASS
): LiquidGlassColors = LiquidGlassColors(
    isDark = false,
    designStyle = id,
    bgStart = Color(bgStart),
    bgCenter = Color(bgCenter),
    bgEnd = Color(bgEnd),
    glassSurface = Color(glassSurface),
    glassCard = Color(glassCard),
    dialogBackground = Color(dialogBg),
    glassBorder = Color(border),
    glassBorderSubtle = Color(borderSubtle),
    primaryNeon = Color(primary),
    secondaryNeon = Color(secondary),
    textPrimary = Color(textPrimary),
    textSecondary = Color(textSecondary),
    textMuted = Color(textMuted),
    successColor = Color(success),
    warningColor = Color(warning),
    errorColor = Color(error),
    glassHighlightBrush = Brush.linearGradient(
        colors = listOf(Color(0x55FFFFFF), Color(0x14FFFFFF), Color(0x00FFFFFF))
    ),
    surfaceEffect = effect
)

object ThemeEngineCatalog {

    val allThemes: List<AppThemeSpec> = listOf(
        // 0: Aura Royal Indigo (Unified Default Signature Identity)
        AppThemeSpec(
            id = "AURA_FINTECH",
            nameEn = "Aura Royal Indigo",
            nameAr = "أورا النيلي الملكي",
            taglineEn = "Royal indigo hero gradients paired with pure porcelain sheets",
            taglineAr = "تدرجات نيلية ملكية متناسقة مع صفحات بيضاء نقية ووضع ليلي عميق",
            category = ThemeCategory.CLASSIC,
            surfaceEffect = ThemeSurfaceEffect.MINIMAL_FLAT,
            isExistingClassic = true,
            darkColors = darkPalette(
                id = "AURA_FINTECH",
                bgStart = 0xFF0A0D1A, bgCenter = 0xFF0E1122, bgEnd = 0xFF090B16,
                glassSurface = 0xFF171B30, glassCard = 0xFF13162A, dialogBg = 0xFF111424,
                border = 0x667C5CFF, borderSubtle = 0xFF232842,
                primary = 0xFF9E82FF, secondary = 0xFF5D34FF,
                textPrimary = 0xFFF8FAFC, textSecondary = 0xFFCBD5E1, textMuted = 0xFF94A3B8,
                success = 0xFF10B981, warning = 0xFFF59E0B, error = 0xFFF43F5E,
                effect = ThemeSurfaceEffect.MINIMAL_FLAT
            ),
            lightColors = lightPalette(
                id = "AURA_FINTECH",
                bgStart = 0xFFF6F7FB, bgCenter = 0xFFF2F4F9, bgEnd = 0xFFECEFF7,
                glassSurface = 0xFFF3F4F8, glassCard = 0xFFFFFFFF, dialogBg = 0xFFFFFFFF,
                border = 0xFFE2E6F0, borderSubtle = 0xFFECEFF6,
                primary = 0xFF471BE0, secondary = 0xFF3914CC,
                textPrimary = 0xFF11131D, textSecondary = 0xFF4B5563, textMuted = 0xFF6B7280,
                success = 0xFF059669, warning = 0xFFB45309, error = 0xFFDC2626,
                effect = ThemeSurfaceEffect.MINIMAL_FLAT
            )
        ),
        // 1-2: Existing Classic Themes
        AppThemeSpec(
            id = "LIQUID_GLASS",
            nameEn = "Liquid Glass",
            nameAr = "الزجاج السائل",
            taglineEn = "Translucent aurora glass & royal indigo luminous glow",
            taglineAr = "زجاج شفاف متوهج مع هالة نيلية ملكية",
            category = ThemeCategory.CLASSIC,
            surfaceEffect = ThemeSurfaceEffect.AURORA_GLASS,
            isExistingClassic = true,
            darkColors = DarkLiquidGlassColors,
            lightColors = LightLiquidGlassColors
        ),
        AppThemeSpec(
            id = "NEUMORPHISM",
            nameEn = "Neumorphism",
            nameAr = "النيومورفيزم",
            taglineEn = "Tactile soft-extruded surfaces & dual bevel shadows",
            taglineAr = "أسطح مجسمة ناعمة بظلال ثلاثية الأبعاد",
            category = ThemeCategory.CLASSIC,
            surfaceEffect = ThemeSurfaceEffect.NEUMORPHIC,
            isExistingClassic = true,
            darkColors = DarkNeumorphicColors,
            lightColors = LightNeumorphicColors
        ),

        // 30 New Signature Themes
        AppThemeSpec(
            id = "DARK_LUXURY",
            nameEn = "Dark Luxury",
            nameAr = "الفخامة الداكنة",
            taglineEn = "Obsidian satin paired with burnished 24K gold",
            taglineAr = "أسود مخملي فخم مع لمسات الذهب الخالص",
            category = ThemeCategory.LUXURY,
            surfaceEffect = ThemeSurfaceEffect.AURORA_GLASS,
            darkColors = darkPalette(
                id = "DARK_LUXURY",
                bgStart = 0xFF0A0908, bgCenter = 0xFF14110E, bgEnd = 0xFF080706,
                glassSurface = 0xF517130F, glassCard = 0xED1E1812, dialogBg = 0xFA17130E,
                border = 0x77D4AF37, borderSubtle = 0x38D4AF37,
                primary = 0xFFE5C158, secondary = 0xFFC59B27,
                textPrimary = 0xFFFAF6EE, textSecondary = 0xFFD6CBB8, textMuted = 0xFF9E917C
            ),
            lightColors = lightPalette(
                id = "DARK_LUXURY",
                bgStart = 0xFFFCF9F4, bgCenter = 0xFFF5EFE3, bgEnd = 0xFFECE2CE,
                glassSurface = 0xF5F3EDE1, glassCard = 0xFAFFFDF9, dialogBg = 0xFCFFFFFF,
                border = 0x66B08A2E, borderSubtle = 0x42C2A56B,
                primary = 0xFF926612, secondary = 0xFF6B4E0E,
                textPrimary = 0xFF1C1710, textSecondary = 0xFF4D4132, textMuted = 0xFF7A6C58
            )
        ),
        AppThemeSpec(
            id = "NEO_GLASSMORPHISM",
            nameEn = "Neo-Glassmorphism",
            nameAr = "الزجاج الحديث",
            taglineEn = "Crisp crystal layers with electric iris & sky frost",
            taglineAr = "طبقات زجاجية حديثة بتوهج أزرق وبنفسجي",
            category = ThemeCategory.GLASS_METAL,
            surfaceEffect = ThemeSurfaceEffect.AURORA_GLASS,
            darkColors = darkPalette(
                id = "NEO_GLASSMORPHISM",
                bgStart = 0xFF0C1226, bgCenter = 0xFF151C3B, bgEnd = 0xFF0B1022,
                glassSurface = 0xE81B254B, glassCard = 0xDC222D5C, dialogBg = 0xF7161E3D,
                border = 0x70A5B4FC, borderSubtle = 0x3A818CF8,
                primary = 0xFF67E8F9, secondary = 0xFFA78BFA
            ),
            lightColors = lightPalette(
                id = "NEO_GLASSMORPHISM",
                bgStart = 0xFFF4F6FF, bgCenter = 0xFFEBEEFE, bgEnd = 0xFFE3EBFF,
                glassSurface = 0xF4EDF0FE, glassCard = 0xFAFFFFFF, dialogBg = 0xFCFFFFFF,
                border = 0x666366F1, borderSubtle = 0x3D818CF8,
                primary = 0xFF4338CA, secondary = 0xFF0369A1
            )
        ),
        AppThemeSpec(
            id = "CYBERPUNK_NEON",
            nameEn = "Cyberpunk Neon",
            nameAr = "النيوبنك المستقبلي",
            taglineEn = "High-voltage magenta, cyan & electric night grid",
            taglineAr = "تباين نيون مستقبلي بالماجينتا والسماوي المشع",
            category = ThemeCategory.NEON_CYBER,
            surfaceEffect = ThemeSurfaceEffect.AURORA_GLASS,
            darkColors = darkPalette(
                id = "CYBERPUNK_NEON",
                bgStart = 0xFF090414, bgCenter = 0xFF160729, bgEnd = 0xFF060C1F,
                glassSurface = 0xF0170B2B, glassCard = 0xE820103D, dialogBg = 0xFA140926,
                border = 0x88FF2A85, borderSubtle = 0x4400F0FF,
                primary = 0xFF00F0FF, secondary = 0xFFFF2A85,
                textPrimary = 0xFFFDF4FF, textSecondary = 0xFFE2B8FF, textMuted = 0xFF9F75B8,
                success = 0xFF00FFA3, warning = 0xFFFCEE09, error = 0xFFFF2A6D
            ),
            lightColors = lightPalette(
                id = "CYBERPUNK_NEON",
                bgStart = 0xFFF8F4FC, bgCenter = 0xFFF1F7FD, bgEnd = 0xFFFAEFF7,
                glassSurface = 0xF4F3EEF8, glassCard = 0xFAFFFFFF, dialogBg = 0xFCFFFFFF,
                border = 0x66BE185D, borderSubtle = 0x380369A1,
                primary = 0xFFBE185D, secondary = 0xFF0369A1,
                textPrimary = 0xFF1A0B2E, textSecondary = 0xFF4A2B66, textMuted = 0xFF6E5385
            )
        ),
        AppThemeSpec(
            id = "MINIMALIST_MONOCHROME",
            nameEn = "Minimalist Monochrome",
            nameAr = "الأحادي البسيط",
            taglineEn = "Pure grayscale balance with crisp typographic poise",
            taglineAr = "توازن أحادي نقي بتدرجات الرمادي والأبيض",
            category = ThemeCategory.MINIMAL_WARM,
            surfaceEffect = ThemeSurfaceEffect.MINIMAL_FLAT,
            darkColors = darkPalette(
                id = "MINIMALIST_MONOCHROME",
                bgStart = 0xFF0D0D0D, bgCenter = 0xFF141414, bgEnd = 0xFF0A0A0A,
                glassSurface = 0xF51A1A1A, glassCard = 0xF0222222, dialogBg = 0xFA181818,
                border = 0x55FFFFFF, borderSubtle = 0x26FFFFFF,
                primary = 0xFFF5F5F5, secondary = 0xFFA3A3A3,
                textPrimary = 0xFFFAFAFA, textSecondary = 0xFFB5B5B5, textMuted = 0xFF7A7A7A
            ),
            lightColors = lightPalette(
                id = "MINIMALIST_MONOCHROME",
                bgStart = 0xFFF6F6F7, bgCenter = 0xFFEFEFF1, bgEnd = 0xFFE8E8EC,
                glassSurface = 0xF5F0F0F2, glassCard = 0xFAFFFFFF, dialogBg = 0xFCFFFFFF,
                border = 0x44171717, borderSubtle = 0x26525252,
                primary = 0xFF171717, secondary = 0xFF404040,
                textPrimary = 0xFF111111, textSecondary = 0xFF3F3F46, textMuted = 0xFF6B7280
            )
        ),
        AppThemeSpec(
            id = "EMERALD_OPULENCE",
            nameEn = "Emerald Opulence",
            nameAr = "الزمرد الفاخر",
            taglineEn = "Deep imperial malachite velvet & gilded mint sheen",
            taglineAr = "زمرد ملكي عميق مع بريق ذهبي وأخضر فخم",
            category = ThemeCategory.LUXURY,
            surfaceEffect = ThemeSurfaceEffect.AURORA_GLASS,
            darkColors = darkPalette(
                id = "EMERALD_OPULENCE",
                bgStart = 0xFF041410, bgCenter = 0xFF07231C, bgEnd = 0xFF03100D,
                glassSurface = 0xF20A2920, glassCard = 0xEB0E362B, dialogBg = 0xFA08211A,
                border = 0x6634D399, borderSubtle = 0x33D4AF37,
                primary = 0xFF34D399, secondary = 0xFFEAB308,
                textPrimary = 0xFFECFDF5, textSecondary = 0xFFA7F3D0, textMuted = 0xFF6EE7B7
            ),
            lightColors = lightPalette(
                id = "EMERALD_OPULENCE",
                bgStart = 0xFFF4FBF8, bgCenter = 0xFFE8F6EF, bgEnd = 0xFFDDF0E7,
                glassSurface = 0xF5EAF4EF, glassCard = 0xFAFFFFFF, dialogBg = 0xFCFFFFFF,
                border = 0x66047857, borderSubtle = 0x38059669,
                primary = 0xFF047857, secondary = 0xFFB45309,
                textPrimary = 0xFF062C22, textSecondary = 0xFF1E4D3F, textMuted = 0xFF477265
            )
        ),
        AppThemeSpec(
            id = "CHAMPAGNE_GOLD",
            nameEn = "Champagne Gold",
            nameAr = "الذهب الشمباني",
            taglineEn = "Warm rose-gold luster on espresso & ivory silk",
            taglineAr = "بريق الذهب الشمباني الدافئ على خلفية حريرية",
            category = ThemeCategory.LUXURY,
            surfaceEffect = ThemeSurfaceEffect.METALLIC_SHEEN,
            darkColors = darkPalette(
                id = "CHAMPAGNE_GOLD",
                bgStart = 0xFF15110E, bgCenter = 0xFF211A14, bgEnd = 0xFF120E0B,
                glassSurface = 0xF2241D17, glassCard = 0xEA2E251D, dialogBg = 0xFA1E1813,
                border = 0x70F3D5A5, borderSubtle = 0x35E6C28A,
                primary = 0xFFF3D5A5, secondary = 0xFFD4A373,
                textPrimary = 0xFFFFFBF4, textSecondary = 0xFFEADBC8, textMuted = 0xFFAC9B86
            ),
            lightColors = lightPalette(
                id = "CHAMPAGNE_GOLD",
                bgStart = 0xFFFDF9F3, bgCenter = 0xFFF6EFE2, bgEnd = 0xFFEFE4D0,
                glassSurface = 0xF5F5EDE0, glassCard = 0xFAFFFEFB, dialogBg = 0xFCFFFFFF,
                border = 0x66B08444, borderSubtle = 0x3CC8A46C,
                primary = 0xFF8A5D24, secondary = 0xFFB45309,
                textPrimary = 0xFF2B2115, textSecondary = 0xFF574632, textMuted = 0xFF7D6B53
            )
        ),
        AppThemeSpec(
            id = "OLED_MIDNIGHT",
            nameEn = "OLED Midnight",
            nameAr = "منتصف الليل الداكن",
            taglineEn = "True #000000 AMOLED void with laser cobalt rim",
            taglineAr = "أسود أموليد حقيقي موفر للطاقة بإضاءة زرقاء",
            category = ThemeCategory.LUXURY,
            surfaceEffect = ThemeSurfaceEffect.MINIMAL_FLAT,
            darkColors = darkPalette(
                id = "OLED_MIDNIGHT",
                bgStart = 0xFF000000, bgCenter = 0xFF000000, bgEnd = 0xFF020409,
                glassSurface = 0xFF0B0E14, glassCard = 0xFF111622, dialogBg = 0xFF0D111A,
                border = 0x6038BDF8, borderSubtle = 0x2E38BDF8,
                primary = 0xFF38BDF8, secondary = 0xFF818CF8,
                textPrimary = 0xFFFFFFFF, textSecondary = 0xFFA5B4CE, textMuted = 0xFF64748B
            ),
            lightColors = lightPalette(
                id = "OLED_MIDNIGHT",
                bgStart = 0xFFF4F7FC, bgCenter = 0xFFEAF0FA, bgEnd = 0xFFE1EAF7,
                glassSurface = 0xF5EDF2FA, glassCard = 0xFAFFFFFF, dialogBg = 0xFCFFFFFF,
                border = 0x660369A1, borderSubtle = 0x3864748B,
                primary = 0xFF0369A1, secondary = 0xFF4338CA
            )
        ),
        AppThemeSpec(
            id = "ROYAL_VELVET",
            nameEn = "Royal Velvet",
            nameAr = "القطيفة الملكية",
            taglineEn = "Imperial indigo-violet plush with gold accents",
            taglineAr = "أزرق ملكي مخملي مع أرجواني فاخر ولمعان ذهبي",
            category = ThemeCategory.LUXURY,
            surfaceEffect = ThemeSurfaceEffect.AURORA_GLASS,
            darkColors = darkPalette(
                id = "ROYAL_VELVET",
                bgStart = 0xFF0F0A24, bgCenter = 0xFF1B1240, bgEnd = 0xFF120A2A,
                glassSurface = 0xF21E1542, glassCard = 0xEA281B57, dialogBg = 0xFA191138,
                border = 0x68C084FC, borderSubtle = 0x34FBBF24,
                primary = 0xFFC084FC, secondary = 0xFFFBBF24,
                textPrimary = 0xFFFAF5FF, textSecondary = 0xFFD8B4FE, textMuted = 0xFF9F7AEA
            ),
            lightColors = lightPalette(
                id = "ROYAL_VELVET",
                bgStart = 0xFFF7F5FD, bgCenter = 0xFFEEEBFA, bgEnd = 0xFFE6E0F7,
                glassSurface = 0xF5EFEBF9, glassCard = 0xFAFFFFFF, dialogBg = 0xFCFFFFFF,
                border = 0x666D28D9, borderSubtle = 0x3C8B5CF6,
                primary = 0xFF5B21B6, secondary = 0xFFB45309,
                textPrimary = 0xFF1E103C, textSecondary = 0xFF442F6E, textMuted = 0xFF6A5291
            )
        ),
        AppThemeSpec(
            id = "TITANIUM_METAL",
            nameEn = "Titanium Metal",
            nameAr = "التيتانيوم المعدني",
            taglineEn = "Precision aerospace grade 5 brushed alloy finish",
            taglineAr = "مظهر معدن التيتانيوم المصقول بدقة عالية",
            category = ThemeCategory.GLASS_METAL,
            surfaceEffect = ThemeSurfaceEffect.METALLIC_SHEEN,
            darkColors = darkPalette(
                id = "TITANIUM_METAL",
                bgStart = 0xFF16191E, bgCenter = 0xFF21262D, bgEnd = 0xFF13161B,
                glassSurface = 0xF2242931, glassCard = 0xEC2B313B, dialogBg = 0xFA1E232A,
                border = 0x66B0BAC9, borderSubtle = 0x338B949E,
                primary = 0xFFD0D7DE, secondary = 0xFF79C0FF,
                textPrimary = 0xFFF0F6FC, textSecondary = 0xFFB1BAC4, textMuted = 0xFF7D8590
            ),
            lightColors = lightPalette(
                id = "TITANIUM_METAL",
                bgStart = 0xFFEDF0F4, bgCenter = 0xFFE3E7ED, bgEnd = 0xFFD8DFE7,
                glassSurface = 0xF5EAEFF5, glassCard = 0xFAFCFDFF, dialogBg = 0xFCFFFFFF,
                border = 0x5557606A, borderSubtle = 0x358B949E,
                primary = 0xFF1F2328, secondary = 0xFF0969DA,
                textPrimary = 0xFF1F2328, textSecondary = 0xFF374151, textMuted = 0xFF57606A
            )
        ),
        AppThemeSpec(
            id = "ROSE_QUARTZ_SLATE",
            nameEn = "Rose Quartz & Slate",
            nameAr = "الكوارتز الوردي والرمادي",
            taglineEn = "Blush mineral rose softened against cool slate",
            taglineAr = "تناغم الكوارتز الوردي الرقيق مع الرمادي الهادئ",
            category = ThemeCategory.MINIMAL_WARM,
            surfaceEffect = ThemeSurfaceEffect.AURORA_GLASS,
            darkColors = darkPalette(
                id = "ROSE_QUARTZ_SLATE",
                bgStart = 0xFF161822, bgCenter = 0xFF21202E, bgEnd = 0xFF151620,
                glassSurface = 0xF2242333, glassCard = 0xEB2D2B3E, dialogBg = 0xFA1F1E2C,
                border = 0x66F9A8D4, borderSubtle = 0x3494A3B8,
                primary = 0xFFF9A8D4, secondary = 0xFF94A3B8,
                textPrimary = 0xFFFDF2F8, textSecondary = 0xFFE2D4DE, textMuted = 0xFF9CA3AF
            ),
            lightColors = lightPalette(
                id = "ROSE_QUARTZ_SLATE",
                bgStart = 0xFFFDF5F8, bgCenter = 0xFFF5EEF2, bgEnd = 0xFFECEEF3,
                glassSurface = 0xF5F4EDF1, glassCard = 0xFAFFFFFF, dialogBg = 0xFCFFFFFF,
                border = 0x5CBE185D, borderSubtle = 0x3894A3B8,
                primary = 0xFF9D174D, secondary = 0xFF334155,
                textPrimary = 0xFF1E293B, textSecondary = 0xFF334155, textMuted = 0xFF64748B
            )
        ),
        AppThemeSpec(
            id = "CYBER_ORGANIC",
            nameEn = "Cyber Organic",
            nameAr = "الطبيعي السيبراني",
            taglineEn = "Botanical forest moss infused with acid lime synth",
            taglineAr = "مزيج حيوي بين الطبيعة الخضراء والنبض السيبراني",
            category = ThemeCategory.NEON_CYBER,
            surfaceEffect = ThemeSurfaceEffect.AURORA_GLASS,
            darkColors = darkPalette(
                id = "CYBER_ORGANIC",
                bgStart = 0xFF07150F, bgCenter = 0xFF0E2419, bgEnd = 0xFF09140E,
                glassSurface = 0xF010281C, glassCard = 0xE8163625, dialogBg = 0xFA0E2217,
                border = 0x7084CC16, borderSubtle = 0x362DD4BF,
                primary = 0xFFA3E635, secondary = 0xFF2DD4BF,
                textPrimary = 0xFFF7FEE7, textSecondary = 0xFFBEF264, textMuted = 0xFF65A30D
            ),
            lightColors = lightPalette(
                id = "CYBER_ORGANIC",
                bgStart = 0xFFF5FAF0, bgCenter = 0xFFEBF5E3, bgEnd = 0xFFE2EFE7,
                glassSurface = 0xF5ECF3E8, glassCard = 0xFAFFFFFF, dialogBg = 0xFCFFFFFF,
                border = 0x5C4D7C0F, borderSubtle = 0x380F766E,
                primary = 0xFF3F6212, secondary = 0xFF0F766E,
                textPrimary = 0xFF13260C, textSecondary = 0xFF365314, textMuted = 0xFF536F32
            )
        ),
        AppThemeSpec(
            id = "SUNSET_GRADIENT",
            nameEn = "Sunset Gradient",
            nameAr = "تدرجات غروب الشمس",
            taglineEn = "Dusk coral horizon melting into golden tangerine",
            taglineAr = "تدرجات الغروب الدافئة من المرجاني إلى الذهبي",
            category = ThemeCategory.MINIMAL_WARM,
            surfaceEffect = ThemeSurfaceEffect.AURORA_GLASS,
            darkColors = darkPalette(
                id = "SUNSET_GRADIENT",
                bgStart = 0xFF1F0D1D, bgCenter = 0xFF2E1420, bgEnd = 0xFF1C1018,
                glassSurface = 0xEE2B1626, glassCard = 0xE5391C2B, dialogBg = 0xFA261221,
                border = 0x77FB923C, borderSubtle = 0x3DF43F5E,
                primary = 0xFFFB923C, secondary = 0xFFF43F5E,
                textPrimary = 0xFFFFF7ED, textSecondary = 0xFFFED7AA, textMuted = 0xFFC28E85
            ),
            lightColors = lightPalette(
                id = "SUNSET_GRADIENT",
                bgStart = 0xFFFFF8F2, bgCenter = 0xFFFAEEE4, bgEnd = 0xFFF6E9EE,
                glassSurface = 0xF5F8EFE9, glassCard = 0xFAFFFFFF, dialogBg = 0xFCFFFFFF,
                border = 0x5CC2410C, borderSubtle = 0x3CBE123C,
                primary = 0xFFC2410C, secondary = 0xFFBE123C,
                textPrimary = 0xFF2B120C, textSecondary = 0xFF6C2912, textMuted = 0xFF874E40
            )
        ),
        AppThemeSpec(
            id = "DEEP_AMETHYST",
            nameEn = "Deep Amethyst",
            nameAr = "الجمشت العضوي",
            taglineEn = "Translucent geode violet crystal & orchid radiance",
            taglineAr = "بلورات الجمشت العميق مع وهج بنفسجي فاخر",
            category = ThemeCategory.LUXURY,
            surfaceEffect = ThemeSurfaceEffect.AURORA_GLASS,
            darkColors = darkPalette(
                id = "DEEP_AMETHYST",
                bgStart = 0xFF13091F, bgCenter = 0xFF221036, bgEnd = 0xFF11081C,
                glassSurface = 0xF2231238, glassCard = 0xEB2D1747, dialogBg = 0xFA1D0E30,
                border = 0x70D946EF, borderSubtle = 0x38A855F7,
                primary = 0xFFE879F9, secondary = 0xFFA855F7,
                textPrimary = 0xFFFDF4FF, textSecondary = 0xFFF0ABFC, textMuted = 0xFFA876B8
            ),
            lightColors = lightPalette(
                id = "DEEP_AMETHYST",
                bgStart = 0xFFFAF6FC, bgCenter = 0xFFF2EAF8, bgEnd = 0xFFEDE2F5,
                glassSurface = 0xF5F1EAF8, glassCard = 0xFAFFFFFF, dialogBg = 0xFCFFFFFF,
                border = 0x5C86198F, borderSubtle = 0x387E22CE,
                primary = 0xFF86198F, secondary = 0xFF6D28D9,
                textPrimary = 0xFF270B33, textSecondary = 0xFF4C1D72, textMuted = 0xFF734896
            )
        ),
        AppThemeSpec(
            id = "NEO_BRUTALIST_LUXURY",
            nameEn = "Neo-Brutalist Luxury",
            nameAr = "البروتاليزم المطور",
            taglineEn = "Architectural raw stone framed with bold saffron ink",
            taglineAr = "تصميم معماري حاد بحدود واضحة ولمسات فاخرة",
            category = ThemeCategory.LUXURY,
            surfaceEffect = ThemeSurfaceEffect.BRUTALIST_LUXURY,
            darkColors = darkPalette(
                id = "NEO_BRUTALIST_LUXURY",
                bgStart = 0xFF111111, bgCenter = 0xFF181818, bgEnd = 0xFF101010,
                glassSurface = 0xFF1E1E1E, glassCard = 0xFF252525, dialogBg = 0xFF1D1D1D,
                border = 0xFFFACC15, borderSubtle = 0x80FACC15,
                primary = 0xFFFACC15, secondary = 0xFFFB7185,
                textPrimary = 0xFFFAFAFA, textSecondary = 0xFFD4D4D8, textMuted = 0xFF9CA3AF,
                effect = ThemeSurfaceEffect.BRUTALIST_LUXURY
            ),
            lightColors = lightPalette(
                id = "NEO_BRUTALIST_LUXURY",
                bgStart = 0xFFF6F2E9, bgCenter = 0xFFEEE8DA, bgEnd = 0xFFE6DEC9,
                glassSurface = 0xFFF2ECE0, glassCard = 0xFFFFFDF9, dialogBg = 0xFFFFFFFF,
                border = 0xFF18181B, borderSubtle = 0x7718181B,
                primary = 0xFFB45309, secondary = 0xFF18181B,
                textPrimary = 0xFF111111, textSecondary = 0xFF3F3F46, textMuted = 0xFF6B6B73,
                effect = ThemeSurfaceEffect.BRUTALIST_LUXURY
            )
        ),
        AppThemeSpec(
            id = "LIQUID_METAL",
            nameEn = "Liquid Metal",
            nameAr = "المعدن السائل",
            taglineEn = "Molten mercury chrome reflections & specular sheen",
            taglineAr = "انسيابية الكروم السائل والانعكاسات المعدنية",
            category = ThemeCategory.GLASS_METAL,
            surfaceEffect = ThemeSurfaceEffect.METALLIC_SHEEN,
            darkColors = darkPalette(
                id = "LIQUID_METAL",
                bgStart = 0xFF10141B, bgCenter = 0xFF1D2430, bgEnd = 0xFF0E1218,
                glassSurface = 0xF21E2532, glassCard = 0xEC262F3F, dialogBg = 0xFA1A202B,
                border = 0x80E2E8F0, borderSubtle = 0x3D94A3B8,
                primary = 0xFFE2E8F0, secondary = 0xFF38BDF8,
                textPrimary = 0xFFF8FAFC, textSecondary = 0xFFCBD5E1, textMuted = 0xFF8896AA
            ),
            lightColors = lightPalette(
                id = "LIQUID_METAL",
                bgStart = 0xFFECF0F6, bgCenter = 0xFFE1E7F0, bgEnd = 0xFFD6DFEB,
                glassSurface = 0xF5E9EEF5, glassCard = 0xFAFCFDFF, dialogBg = 0xFCFFFFFF,
                border = 0x5C64748B, borderSubtle = 0x3894A3B8,
                primary = 0xFF334155, secondary = 0xFF0369A1
            )
        ),
        AppThemeSpec(
            id = "FROSTED_GLASS",
            nameEn = "Frosted Glass",
            nameAr = "الزجاج المصنفر",
            taglineEn = "Arctic glacier mist with soft diffused ice highlights",
            taglineAr = "زجاج جليدي مصنفر بإضاءة قطبية ناعمة",
            category = ThemeCategory.GLASS_METAL,
            surfaceEffect = ThemeSurfaceEffect.AURORA_GLASS,
            darkColors = darkPalette(
                id = "FROSTED_GLASS",
                bgStart = 0xFF0C1824, bgCenter = 0xFF15293B, bgEnd = 0xFF0D1B28,
                glassSurface = 0xDC1C354C, glassCard = 0xD223415C, dialogBg = 0xF515293B,
                border = 0x77BAE6FD, borderSubtle = 0x3D7DD3FC,
                primary = 0xFFBAE6FD, secondary = 0xFF7DD3FC,
                textPrimary = 0xFFF0F9FF, textSecondary = 0xFFBAE6FD, textMuted = 0xFF7FA6C4
            ),
            lightColors = lightPalette(
                id = "FROSTED_GLASS",
                bgStart = 0xFFF4F9FE, bgCenter = 0xFFE9F3FB, bgEnd = 0xFFDFECF8,
                glassSurface = 0xF2EBF3FA, glassCard = 0xFAFFFFFF, dialogBg = 0xFCFFFFFF,
                border = 0x660369A1, borderSubtle = 0x3D64748B,
                primary = 0xFF0369A1, secondary = 0xFF1D4ED8
            )
        ),
        AppThemeSpec(
            id = "PLATINUM_MINIMAL",
            nameEn = "Platinum Minimal",
            nameAr = "البلاتيني البسيط",
            taglineEn = "Refined silver platinum poise with cerulean whisper",
            taglineAr = "بساطة البلاتين الراقي بلمسات فضية صافية",
            category = ThemeCategory.MINIMAL_WARM,
            surfaceEffect = ThemeSurfaceEffect.MINIMAL_FLAT,
            darkColors = darkPalette(
                id = "PLATINUM_MINIMAL",
                bgStart = 0xFF121417, bgCenter = 0xFF1A1D22, bgEnd = 0xFF101215,
                glassSurface = 0xF51E2228, glassCard = 0xF0252A31, dialogBg = 0xFA191C21,
                border = 0x55CBD5E1, borderSubtle = 0x2A94A3B8,
                primary = 0xFFE5E7EB, secondary = 0xFF60A5FA
            ),
            lightColors = lightPalette(
                id = "PLATINUM_MINIMAL",
                bgStart = 0xFFF7F9FC, bgCenter = 0xFFEFF3F8, bgEnd = 0xFFE6ECF3,
                glassSurface = 0xF5EEF2F7, glassCard = 0xFAFFFFFF, dialogBg = 0xFCFFFFFF,
                border = 0x5594A3B8, borderSubtle = 0x35CBD5E1,
                primary = 0xFF334155, secondary = 0xFF1D4ED8
            )
        ),
        AppThemeSpec(
            id = "COSMIC_NEBULA",
            nameEn = "Cosmic Nebula",
            nameAr = "السديم الكوني",
            taglineEn = "Deep space violet dust & starlight aurora bloom",
            taglineAr = "أعماق الفضاء الكوني بألوان السديم والنجوم",
            category = ThemeCategory.NEON_CYBER,
            surfaceEffect = ThemeSurfaceEffect.AURORA_GLASS,
            darkColors = darkPalette(
                id = "COSMIC_NEBULA",
                bgStart = 0xFF07051A, bgCenter = 0xFF140C36, bgEnd = 0xFF09122E,
                glassSurface = 0xED151038, glassCard = 0xE51E164D, dialogBg = 0xFA120C2E,
                border = 0x70A78BFA, borderSubtle = 0x3D38BDF8,
                primary = 0xFF38BDF8, secondary = 0xFFF472B6,
                textPrimary = 0xFFF5F3FF, textSecondary = 0xFFC4B5FD, textMuted = 0xFF8B7EC8
            ),
            lightColors = lightPalette(
                id = "COSMIC_NEBULA",
                bgStart = 0xFFF6F4FE, bgCenter = 0xFFEDEAF9, bgEnd = 0xFFE5EEFB,
                glassSurface = 0xF5EFEBF8, glassCard = 0xFAFFFFFF, dialogBg = 0xFCFFFFFF,
                border = 0x5C5B21B6, borderSubtle = 0x381D4ED8,
                primary = 0xFF5B21B6, secondary = 0xFFBE185D
            )
        ),
        AppThemeSpec(
            id = "RETRO_NOIR",
            nameEn = "Retro Noir",
            nameAr = "النوير الكلاسيكي",
            taglineEn = "1950s cinema grain with warm amber spotlight",
            taglineAr = "كلاسيكية أفلام النوير بإضاءة عنبرية دافئة",
            category = ThemeCategory.LUXURY,
            surfaceEffect = ThemeSurfaceEffect.RETRO_NOIR,
            darkColors = darkPalette(
                id = "RETRO_NOIR",
                bgStart = 0xFF0C0B09, bgCenter = 0xFF171410, bgEnd = 0xFF0A0908,
                glassSurface = 0xF51A1713, glassCard = 0xF0221E18, dialogBg = 0xFA171410,
                border = 0x60D97706, borderSubtle = 0x30A8A29E,
                primary = 0xFFF59E0B, secondary = 0xFFD6D3D1,
                textPrimary = 0xFFF5F0E6, textSecondary = 0xFFD6CFC2, textMuted = 0xFF8C8477,
                effect = ThemeSurfaceEffect.RETRO_NOIR
            ),
            lightColors = lightPalette(
                id = "RETRO_NOIR",
                bgStart = 0xFFF4F1E8, bgCenter = 0xFFEAE3D5, bgEnd = 0xFFE0D7C5,
                glassSurface = 0xF5EFEAE0, glassCard = 0xFAFCF9F2, dialogBg = 0xFCFFFDF8,
                border = 0x5C78350F, borderSubtle = 0x3878716C,
                primary = 0xFF92400E, secondary = 0xFF44403C,
                textPrimary = 0xFF1C1917, textSecondary = 0xFF44403C, textMuted = 0xFF6B6560,
                effect = ThemeSurfaceEffect.RETRO_NOIR
            )
        ),
        AppThemeSpec(
            id = "WARM_EARTHY_TONES",
            nameEn = "Warm Earthy Tones",
            nameAr = "درجات الأرض الدافئة",
            taglineEn = "Terracotta clay, roasted cedar & olive sage",
            taglineAr = "درجات الطين الدافئ والخشب والزيتون الطبيعي",
            category = ThemeCategory.MINIMAL_WARM,
            surfaceEffect = ThemeSurfaceEffect.MINIMAL_FLAT,
            darkColors = darkPalette(
                id = "WARM_EARTHY_TONES",
                bgStart = 0xFF18110D, bgCenter = 0xFF261A14, bgEnd = 0xFF16100C,
                glassSurface = 0xF2291D16, glassCard = 0xEC33241C, dialogBg = 0xFA221712,
                border = 0x68E07A5F, borderSubtle = 0x3581B29A,
                primary = 0xFFE07A5F, secondary = 0xFF81B29A,
                textPrimary = 0xFFFAF3EB, textSecondary = 0xFFE5D2C1, textMuted = 0xFFA68F7E
            ),
            lightColors = lightPalette(
                id = "WARM_EARTHY_TONES",
                bgStart = 0xFFFAF5EE, bgCenter = 0xFFF3E9DE, bgEnd = 0xFFEBE0D4,
                glassSurface = 0xF5F3EAE1, glassCard = 0xFAFFFCF8, dialogBg = 0xFCFFFFFF,
                border = 0x5CB44C32, borderSubtle = 0x382E5C4E,
                primary = 0xFFB44C32, secondary = 0xFF2E5C4E,
                textPrimary = 0xFF2A1C15, textSecondary = 0xFF543D31, textMuted = 0xFF7A6355
            )
        ),
        AppThemeSpec(
            id = "CYBER_METALLIC",
            nameEn = "Cyber Metallic",
            nameAr = "المعدني السيبراني",
            taglineEn = "Gunmetal armor edges charged with electric teal",
            taglineAr = "معدن سيبراني صلب مع إضاءة فيروزية عالية التقنية",
            category = ThemeCategory.GLASS_METAL,
            surfaceEffect = ThemeSurfaceEffect.METALLIC_SHEEN,
            darkColors = darkPalette(
                id = "CYBER_METALLIC",
                bgStart = 0xFF0E131A, bgCenter = 0xFF18212C, bgEnd = 0xFF0B1016,
                glassSurface = 0xF21B2531, glassCard = 0xEC222E3D, dialogBg = 0xFA161F2A,
                border = 0x772DD4BF, borderSubtle = 0x3894A3B8,
                primary = 0xFF2DD4BF, secondary = 0xFF60A5FA
            ),
            lightColors = lightPalette(
                id = "CYBER_METALLIC",
                bgStart = 0xFFECF2F6, bgCenter = 0xFFE1EAF0, bgEnd = 0xFFD6E2EA,
                glassSurface = 0xF5EAEFF4, glassCard = 0xFAFCFDFF, dialogBg = 0xFCFFFFFF,
                border = 0x5C0F766E, borderSubtle = 0x3864748B,
                primary = 0xFF0F766E, secondary = 0xFF1D4ED8
            )
        ),
        AppThemeSpec(
            id = "DEEP_BURGUNDY",
            nameEn = "Deep Burgundy",
            nameAr = "العنابي العميق",
            taglineEn = "Rich Bordeaux crimson blended with antique brass",
            taglineAr = "عنابي فاخر عميق متناغم مع لمسات النحاس الدافئة",
            category = ThemeCategory.LUXURY,
            surfaceEffect = ThemeSurfaceEffect.AURORA_GLASS,
            darkColors = darkPalette(
                id = "DEEP_BURGUNDY",
                bgStart = 0xFF18070C, bgCenter = 0xFF2B0C16, bgEnd = 0xFF14050A,
                glassSurface = 0xF22B0E18, glassCard = 0xEC381320, dialogBg = 0xFA230B13,
                border = 0x70FB7185, borderSubtle = 0x38F59E0B,
                primary = 0xFFFB7185, secondary = 0xFFFBBF24,
                textPrimary = 0xFFFFF1F2, textSecondary = 0xFFFECDD3, textMuted = 0xFFB87E8B
            ),
            lightColors = lightPalette(
                id = "DEEP_BURGUNDY",
                bgStart = 0xFFFDF5F6, bgCenter = 0xFFF6EAEC, bgEnd = 0xFFF0DFE3,
                glassSurface = 0xF5F5EAEB, glassCard = 0xFAFFFAFB, dialogBg = 0xFCFFFFFF,
                border = 0x5C881337, borderSubtle = 0x3CBE123C,
                primary = 0xFF881337, secondary = 0xFFB45309,
                textPrimary = 0xFF2F0814, textSecondary = 0xFF5C1C2E, textMuted = 0xFF844658
            )
        ),
        AppThemeSpec(
            id = "NEON_BLUEPRINT",
            nameEn = "Neon Blueprint",
            nameAr = "المخطط الازرق النيوني",
            taglineEn = "CAD architectural draft grid glowing in cobalt cyan",
            taglineAr = "مخطط هندسي تقني يتوهج بخطوط أزرق نيوني",
            category = ThemeCategory.NEON_CYBER,
            surfaceEffect = ThemeSurfaceEffect.BLUEPRINT_GRID,
            darkColors = darkPalette(
                id = "NEON_BLUEPRINT",
                bgStart = 0xFF04142E, bgCenter = 0xFF07214A, bgEnd = 0xFF031126,
                glassSurface = 0xEB09244D, glassCard = 0xE50C2D5E, dialogBg = 0xFA071D3D,
                border = 0x8000E5FF, borderSubtle = 0x4538BDF8,
                primary = 0xFF00E5FF, secondary = 0xFF60A5FA,
                textPrimary = 0xFFECF8FF, textSecondary = 0xFFBAE6FD, textMuted = 0xFF6796C4,
                effect = ThemeSurfaceEffect.BLUEPRINT_GRID
            ),
            lightColors = lightPalette(
                id = "NEON_BLUEPRINT",
                bgStart = 0xFFF2F7FE, bgCenter = 0xFFE7F0FC, bgEnd = 0xFFDDE9FA,
                glassSurface = 0xF5ECF2FA, glassCard = 0xFAFFFFFF, dialogBg = 0xFCFFFFFF,
                border = 0x660369A1, borderSubtle = 0x3D1D4ED8,
                primary = 0xFF0369A1, secondary = 0xFF1D4ED8,
                effect = ThemeSurfaceEffect.BLUEPRINT_GRID
            )
        ),
        AppThemeSpec(
            id = "SOFT_PASTELS",
            nameEn = "Soft Pastels",
            nameAr = "الباستيل الناعم",
            taglineEn = "Dreamy lavender, mint cloud & peach macaron tones",
            taglineAr = "ألوان باستيل هادئة من اللافندر والنعناع الناعم",
            category = ThemeCategory.MINIMAL_WARM,
            surfaceEffect = ThemeSurfaceEffect.AURORA_GLASS,
            darkColors = darkPalette(
                id = "SOFT_PASTELS",
                bgStart = 0xFF181726, bgCenter = 0xFF212034, bgEnd = 0xFF171A26,
                glassSurface = 0xEE242338, glassCard = 0xE82D2B42, dialogBg = 0xFA201F32,
                border = 0x66C4B5FD, borderSubtle = 0x3899F6E4,
                primary = 0xFFC4B5FD, secondary = 0xFF99F6E4,
                textPrimary = 0xFFFDFBFF, textSecondary = 0xFFDDD6FE, textMuted = 0xFFA39DC4
            ),
            lightColors = lightPalette(
                id = "SOFT_PASTELS",
                bgStart = 0xFFFAF7FD, bgCenter = 0xFFF1F9F6, bgEnd = 0xFFFBF3F4,
                glassSurface = 0xF5F2F1F8, glassCard = 0xFAFFFFFF, dialogBg = 0xFCFFFFFF,
                border = 0x5C6D28D9, borderSubtle = 0x380F766E,
                primary = 0xFF6D28D9, secondary = 0xFF0F766E,
                textPrimary = 0xFF1F1D36, textSecondary = 0xFF423E61, textMuted = 0xFF676385
            )
        ),
        AppThemeSpec(
            id = "INDUSTRIAL_STEEL",
            nameEn = "Industrial Steel",
            nameAr = "الفولاذ الصناعي",
            taglineEn = "Forged iron chassis highlighted with hazard amber",
            taglineAr = "فولاذ صناعي صلب مع لمسات تحذير برتقالية أنيقة",
            category = ThemeCategory.GLASS_METAL,
            surfaceEffect = ThemeSurfaceEffect.METALLIC_SHEEN,
            darkColors = darkPalette(
                id = "INDUSTRIAL_STEEL",
                bgStart = 0xFF141618, bgCenter = 0xFF1E2226, bgEnd = 0xFF121417,
                glassSurface = 0xF522262B, glassCard = 0xF02B3036, dialogBg = 0xFA1C2024,
                border = 0x689CA3AF, borderSubtle = 0x38F97316,
                primary = 0xFFF97316, secondary = 0xFF9CA3AF,
                textPrimary = 0xFFF3F4F6, textSecondary = 0xFFD1D5DB, textMuted = 0xFF9CA3AF
            ),
            lightColors = lightPalette(
                id = "INDUSTRIAL_STEEL",
                bgStart = 0xFFEDF0F2, bgCenter = 0xFFE3E6EA, bgEnd = 0xFFD9DEE4,
                glassSurface = 0xF5EAECEF, glassCard = 0xFAFCFDFF, dialogBg = 0xFCFFFFFF,
                border = 0x5C4B5563, borderSubtle = 0x38C2410C,
                primary = 0xFFC2410C, secondary = 0xFF374151
            )
        ),
        AppThemeSpec(
            id = "HOLOGRAPHIC_HOLOGRAM",
            nameEn = "Holographic Hologram",
            nameAr = "الهولوغرافي المضيء",
            taglineEn = "Iridescent spectral prism shimmer across glass facets",
            taglineAr = "انعكاسات طيفية هولوغرافية مضيئة متعددة الألوان",
            category = ThemeCategory.NEON_CYBER,
            surfaceEffect = ThemeSurfaceEffect.HOLOGRAPHIC_PRISM,
            darkColors = darkPalette(
                id = "HOLOGRAPHIC_HOLOGRAM",
                bgStart = 0xFF0A1024, bgCenter = 0xFF191338, bgEnd = 0xFF091E2A,
                glassSurface = 0xE8161C3B, glassCard = 0xDE1E244A, dialogBg = 0xF7131833,
                border = 0x8067E8F9, borderSubtle = 0x45F472B6,
                primary = 0xFF5EEAD4, secondary = 0xFFF472B6,
                textPrimary = 0xFFF8FAFC, textSecondary = 0xFFBAE6FD, textMuted = 0xFF94A3D8,
                effect = ThemeSurfaceEffect.HOLOGRAPHIC_PRISM
            ),
            lightColors = lightPalette(
                id = "HOLOGRAPHIC_HOLOGRAM",
                bgStart = 0xFFF3FAFC, bgCenter = 0xFFF4F1FC, bgEnd = 0xFFFCF2F7,
                glassSurface = 0xF4F0F2FA, glassCard = 0xFAFFFFFF, dialogBg = 0xFCFFFFFF,
                border = 0x5C0369A1, borderSubtle = 0x38BE185D,
                primary = 0xFF0369A1, secondary = 0xFFBE185D,
                effect = ThemeSurfaceEffect.HOLOGRAPHIC_PRISM
            )
        ),
        AppThemeSpec(
            id = "OBSIDIAN_BLACK",
            nameEn = "Obsidian Black",
            nameAr = "الأسود البركاني",
            taglineEn = "Volcanic glass jet black with molten ember core",
            taglineAr = "أسود بركاني حاد مع توهج الجمر البرتقالي",
            category = ThemeCategory.LUXURY,
            surfaceEffect = ThemeSurfaceEffect.AURORA_GLASS,
            darkColors = darkPalette(
                id = "OBSIDIAN_BLACK",
                bgStart = 0xFF050506, bgCenter = 0xFF0C0B0D, bgEnd = 0xFF040405,
                glassSurface = 0xF5111013, glassCard = 0xF018161A, dialogBg = 0xFA0E0D10,
                border = 0x68FF5722, borderSubtle = 0x3052525B,
                primary = 0xFFFF6D3A, secondary = 0xFFFFAB40,
                textPrimary = 0xFFFAFAFA, textSecondary = 0xFFD4D4D8, textMuted = 0xFF71717A
            ),
            lightColors = lightPalette(
                id = "OBSIDIAN_BLACK",
                bgStart = 0xFFF4F4F6, bgCenter = 0xFFE8E8EC, bgEnd = 0xFFDCDCE2,
                glassSurface = 0xF5ECECF0, glassCard = 0xFAFFFFFF, dialogBg = 0xFCFFFFFF,
                border = 0x5CC2410C, borderSubtle = 0x3552525B,
                primary = 0xFFC2410C, secondary = 0xFF27272A
            )
        ),
        AppThemeSpec(
            id = "DUAL_TONE_CONTRAST",
            nameEn = "Dual-Tone Contrast",
            nameAr = "التباين الثنائي",
            taglineEn = "High-clarity electric cobalt versus crisp coral",
            taglineAr = "تباين ثنائي جريء بين الأزرق النابض والمرجاني",
            category = ThemeCategory.MINIMAL_WARM,
            surfaceEffect = ThemeSurfaceEffect.MINIMAL_FLAT,
            darkColors = darkPalette(
                id = "DUAL_TONE_CONTRAST",
                bgStart = 0xFF090E1A, bgCenter = 0xFF10182E, bgEnd = 0xFF0B1120,
                glassSurface = 0xF5131E38, glassCard = 0xF0192747, dialogBg = 0xFA10192E,
                border = 0x703B82F6, borderSubtle = 0x45FB7185,
                primary = 0xFF3B82F6, secondary = 0xFFFB7185
            ),
            lightColors = lightPalette(
                id = "DUAL_TONE_CONTRAST",
                bgStart = 0xFFF6F8FC, bgCenter = 0xFFEEF3FB, bgEnd = 0xFFFAEEF0,
                glassSurface = 0xF5EFF2F8, glassCard = 0xFAFFFFFF, dialogBg = 0xFCFFFFFF,
                border = 0x661D4ED8, borderSubtle = 0x3CBE123C,
                primary = 0xFF1D4ED8, secondary = 0xFFBE123C
            )
        ),
        AppThemeSpec(
            id = "BIO_LUMINESCENT",
            nameEn = "Bio-Luminescent",
            nameAr = "الإضاءة الحيوية",
            taglineEn = "Abyssal ocean trench pulsing with aqua bioluminescence",
            taglineAr = "إضاءة بحرية حيوية بألوان الفيروزي والزمرد المشع",
            category = ThemeCategory.NEON_CYBER,
            surfaceEffect = ThemeSurfaceEffect.AURORA_GLASS,
            darkColors = darkPalette(
                id = "BIO_LUMINESCENT",
                bgStart = 0xFF020C14, bgCenter = 0xFF031D29, bgEnd = 0xFF021118,
                glassSurface = 0xF0052230, glassCard = 0xE8072D3E, dialogBg = 0xFA041B26,
                border = 0x7700FFCC, borderSubtle = 0x3D00B4D8,
                primary = 0xFF00FFCC, secondary = 0xFF38BDF8,
                textPrimary = 0xFFECFEFF, textSecondary = 0xFFA5F3FC, textMuted = 0xFF5EA8B8
            ),
            lightColors = lightPalette(
                id = "BIO_LUMINESCENT",
                bgStart = 0xFFF2FBFC, bgCenter = 0xFFE7F6F5, bgEnd = 0xFFDEF1EC,
                glassSurface = 0xF5EBF5F3, glassCard = 0xFAFFFFFF, dialogBg = 0xFCFFFFFF,
                border = 0x5C0F766E, borderSubtle = 0x380369A1,
                primary = 0xFF0F766E, secondary = 0xFF0369A1
            )
        ),
        AppThemeSpec(
            id = "MODERN_SWISS",
            nameEn = "Modern Swiss",
            nameAr = "السويسري الحديث",
            taglineEn = "Clean International Typographic grid & Swiss vermilion",
            taglineAr = "المدرسة السويسرية الحديثة بدقة ونقاء أحمر سويسري",
            category = ThemeCategory.MINIMAL_WARM,
            surfaceEffect = ThemeSurfaceEffect.MINIMAL_FLAT,
            darkColors = darkPalette(
                id = "MODERN_SWISS",
                bgStart = 0xFF101113, bgCenter = 0xFF17181B, bgEnd = 0xFF101113,
                glassSurface = 0xFF1C1D21, glassCard = 0xFF23252A, dialogBg = 0xFF1A1B1F,
                border = 0x77EF4444, borderSubtle = 0x35FFFFFF,
                primary = 0xFFEF4444, secondary = 0xFFF8FAFC,
                textPrimary = 0xFFFFFFFF, textSecondary = 0xFFD1D5DB, textMuted = 0xFF9CA3AF
            ),
            lightColors = lightPalette(
                id = "MODERN_SWISS",
                bgStart = 0xFFFAF9F7, bgCenter = 0xFFF2F1EE, bgEnd = 0xFFEAE8E3,
                glassSurface = 0xF5F0EFEA, glassCard = 0xFFFFFFFF, dialogBg = 0xFFFFFFFF,
                border = 0x5CBE123C, borderSubtle = 0x3318181B,
                primary = 0xFFBE123C, secondary = 0xFF111111,
                textPrimary = 0xFF111111, textSecondary = 0xFF333333, textMuted = 0xFF666666
            )
        )
    )

    private val themesById: Map<String, AppThemeSpec> = allThemes.associateBy { it.id }

    fun findById(designStyle: String): AppThemeSpec {
        return themesById[designStyle] ?: allThemes.first()
    }

    fun resolveColors(designStyle: String, isDark: Boolean): LiquidGlassColors {
        return findById(designStyle).colors(isDark)
    }
}
