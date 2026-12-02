package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

// Classic default typography preserved when Lux Design and custom fonts are disabled
val Typography = Typography(
    bodyLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.5.sp
    )
)

// Bundled local font families (via local font-util assets in res/font/)
val LuxArabicFontFamily = FontFamily(
    Font(R.font.cairo, FontWeight.Normal),
    Font(R.font.cairo, FontWeight.Medium),
    Font(R.font.cairo, FontWeight.SemiBold),
    Font(R.font.cairo, FontWeight.Bold),
    Font(R.font.cairo, FontWeight.ExtraBold)
)

val LuxDisplayFontFamily = FontFamily(
    Font(R.font.plus_jakarta_sans, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans, FontWeight.Bold),
    Font(R.font.plus_jakarta_sans, FontWeight.ExtraBold)
)

val LuxRoundedFontFamily = FontFamily(
    Font(R.font.nunito, FontWeight.Normal),
    Font(R.font.nunito, FontWeight.Medium),
    Font(R.font.nunito, FontWeight.SemiBold),
    Font(R.font.nunito, FontWeight.Bold),
    Font(R.font.nunito, FontWeight.ExtraBold)
)

val LuxMonoFontFamily = FontFamily(
    Font(R.font.jetbrains_mono, FontWeight.Normal),
    Font(R.font.jetbrains_mono, FontWeight.Medium),
    Font(R.font.jetbrains_mono, FontWeight.Bold)
)

fun resolvePreferredFontFamily(
    isArabic: Boolean,
    fontStylePreference: String,
    luxDesignEnabled: Boolean
): FontFamily = when (fontStylePreference) {
    "MODERN" -> if (isArabic) LuxArabicFontFamily else LuxDisplayFontFamily
    "ROUNDED" -> LuxRoundedFontFamily
    "MONO" -> LuxMonoFontFamily
    else -> if (luxDesignEnabled) {
        if (isArabic) LuxArabicFontFamily else LuxDisplayFontFamily
    } else {
        FontFamily.Default
    }
}

fun buildAppTypography(
    isArabic: Boolean,
    fontStylePreference: String = "DEFAULT",
    luxDesignEnabled: Boolean = false,
    tabularNumbersEnabled: Boolean = false
): Typography {
    if (!luxDesignEnabled && fontStylePreference == "DEFAULT" && !tabularNumbersEnabled) {
        return Typography
    }
    val primaryFamily = resolvePreferredFontFamily(
        isArabic = isArabic,
        fontStylePreference = fontStylePreference,
        luxDesignEnabled = luxDesignEnabled
    )
    val featureSettings = if (tabularNumbersEnabled || (luxDesignEnabled && fontStylePreference == "DEFAULT")) {
        "tnum"
    } else {
        null
    }

    return Typography(
        displayLarge = TextStyle(
            fontFamily = primaryFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 36.sp,
            lineHeight = 42.sp,
            letterSpacing = if (isArabic) 0.sp else (-0.5).sp,
            fontFeatureSettings = featureSettings
        ),
        headlineMedium = TextStyle(
            fontFamily = primaryFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 24.sp,
            lineHeight = 30.sp,
            fontFeatureSettings = featureSettings
        ),
        titleLarge = TextStyle(
            fontFamily = primaryFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            lineHeight = 26.sp,
            fontFeatureSettings = featureSettings
        ),
        titleMedium = TextStyle(
            fontFamily = primaryFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 16.sp,
            lineHeight = 22.sp,
            fontFeatureSettings = featureSettings
        ),
        bodyLarge = TextStyle(
            fontFamily = primaryFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 15.sp,
            lineHeight = 22.sp,
            fontFeatureSettings = featureSettings
        ),
        bodyMedium = TextStyle(
            fontFamily = primaryFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 13.5.sp,
            lineHeight = 19.sp,
            fontFeatureSettings = featureSettings
        ),
        labelLarge = TextStyle(
            fontFamily = primaryFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp,
            lineHeight = 18.sp,
            fontFeatureSettings = featureSettings
        ),
        labelSmall = TextStyle(
            fontFamily = primaryFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp,
            lineHeight = 15.sp,
            fontFeatureSettings = featureSettings
        )
    )
}

fun buildLuxTypography(isArabic: Boolean): Typography =
    buildAppTypography(
        isArabic = isArabic,
        fontStylePreference = "DEFAULT",
        luxDesignEnabled = true,
        tabularNumbersEnabled = true
    )
