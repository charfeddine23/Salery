package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BlurOn
import androidx.compose.material.icons.filled.Contrast
import androidx.compose.material.icons.filled.FontDownload
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.Pin
import androidx.compose.material.icons.filled.RoundedCorner
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.UserSettings
import com.example.ui.i18n.isolateLtr
import com.example.ui.theme.LiquidGlassTheme
import com.example.ui.theme.LocalAdaptiveDimens
import com.example.ui.theme.LocalAdaptiveTypography
import com.example.ui.theme.resolveCornerRadiusOverride
import com.example.ui.theme.resolvePreferredFontFamily
import com.example.ui.theme.solidOver

data class AppearanceOptionItem(
    val id: String,
    val labelEn: String,
    val labelAr: String,
    val previewFontFamily: FontFamily? = null
)

@Composable
fun AppearanceSectionHeader(
    title: String,
    modifier: Modifier = Modifier
) {
    val colors = LiquidGlassTheme.colors
    Text(
        text = title.uppercase(),
        color = colors.textMuted,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.8.sp,
        modifier = modifier.padding(horizontal = 4.dp, vertical = 2.dp)
    )
}

@Composable
fun AppearanceLivePreviewCard(
    userSettings: UserSettings,
    isArabic: Boolean,
    modifier: Modifier = Modifier
) {
    val colors = LiquidGlassTheme.colors
    val dimens = LocalAdaptiveDimens.current
    val typo = LocalAdaptiveTypography.current
    val haptic = LocalHapticFeedback.current
    var previewHidden by remember(userSettings.stealthOnLaunch) {
        mutableStateOf(userSettings.stealthMode || userSettings.stealthOnLaunch)
    }
    LaunchedEffect(userSettings.stealthMode, userSettings.stealthOnLaunch) {
        previewHidden = userSettings.stealthMode || userSettings.stealthOnLaunch
    }

    val previewFont = resolvePreferredFontFamily(
        isArabic = isArabic,
        fontStylePreference = userSettings.fontStylePreference
    )
    val tnumFeature = if (userSettings.tabularNumbersEnabled) "tnum" else null

    GlassCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("appearance_live_preview_card"),
        backgroundColor = colors.glassCard,
        borderColor = colors.primaryNeon.copy(alpha = 0.45f).solidOver(colors.glassCard),
        shape = RoundedCornerShape(22.dp),
        isHero = true
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimens.cardPadding)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(colors.primaryNeon)
                    )
                    Text(
                        text = if (isArabic) "معاينة حيّة فورية" else "LIVE PREVIEW",
                        color = colors.primaryNeon,
                        fontSize = typo.bodyXs,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.6.sp
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (userSettings.liquidGlassLabEnabled) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(colors.secondaryNeon.copy(alpha = 0.18f).solidOver(colors.glassCard))
                                .border(1.dp, colors.secondaryNeon.copy(alpha = 0.50f).solidOver(colors.glassCard), CircleShape)
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "GLASS LAB",
                                color = colors.secondaryNeon,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                    if (userSettings.amoledBlackEnabled && colors.isDark) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color.Black)
                                .border(1.dp, colors.primaryNeon.copy(alpha = 0.4f).solidOver(Color.Black), CircleShape)
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "AMOLED",
                                color = colors.primaryNeon,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    IconButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            previewHidden = !previewHidden
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("preview_stealth_toggle_button")
                    ) {
                        Icon(
                            imageVector = if (previewHidden) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            contentDescription = if (isArabic) "إخفاء أو إظهار المعاينة" else "Toggle preview balance visibility",
                            tint = colors.textSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(dimens.spacingSm))

            // Simulated Hero Vault Card inside the preview
            val innerCorner = resolveCornerRadiusOverride(16.dp, userSettings.cornerStyle)
            val heroGradStart = colors.primaryNeon.copy(alpha = if (colors.isDark) 0.16f else 0.11f).solidOver(colors.glassCard)
            val heroGradEnd = colors.secondaryNeon.copy(alpha = if (colors.isDark) 0.12f else 0.08f).solidOver(colors.glassCard)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(innerCorner))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(heroGradStart, heroGradEnd)
                        )
                    )
                    .border(
                        width = 1.dp,
                        color = colors.primaryNeon.copy(alpha = 0.32f).solidOver(colors.glassCard),
                        shape = RoundedCornerShape(innerCorner)
                    )
                    .padding(horizontal = dimens.cardPadding, vertical = dimens.cardPaddingSmall + 2.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isArabic) "الرصيد المتاح" else "Available Balance",
                            color = colors.textSecondary,
                            fontSize = typo.bodySm,
                            fontFamily = previewFont
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(colors.adaptiveEmerald.copy(alpha = 0.16f).solidOver(heroGradEnd))
                                .padding(horizontal = 7.dp, vertical = 2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.TrendingUp,
                                contentDescription = null,
                                tint = colors.adaptiveEmerald,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = "+12.4%",
                                color = colors.adaptiveEmerald,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                style = TextStyle(fontFamily = previewFont, fontFeatureSettings = tnumFeature)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = if (previewHidden) {
                            isolateLtr("•••••• DZD")
                        } else {
                            isolateLtr("148,750.00 DZD")
                        },
                        color = colors.textPrimary,
                        fontSize = typo.headline,
                        fontWeight = FontWeight.ExtraBold,
                        style = TextStyle(
                            fontFamily = previewFont,
                            fontFeatureSettings = tnumFeature
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(dimens.spacingSm))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(dimens.spacingSm)
                    ) {
                        PreviewMiniTransactionChip(
                            title = if (isArabic) "راتب شهري" else "Monthly Salary",
                            amount = if (previewHidden) "••••" else "+85,000",
                            accentColor = colors.adaptiveEmerald,
                            icon = Icons.Default.ArrowDownward,
                            fontFamily = previewFont,
                            fontFeatureSettings = tnumFeature,
                            cornerStyle = userSettings.cornerStyle,
                            modifier = Modifier.weight(1f)
                        )
                        PreviewMiniTransactionChip(
                            title = if (isArabic) "مشتريات" else "Market",
                            amount = if (previewHidden) "••••" else "-2,450",
                            accentColor = colors.adaptiveRose,
                            icon = Icons.Default.ArrowUpward,
                            fontFamily = previewFont,
                            fontFeatureSettings = tnumFeature,
                            cornerStyle = userSettings.cornerStyle,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PreviewMiniTransactionChip(
    title: String,
    amount: String,
    accentColor: Color,
    icon: ImageVector,
    fontFamily: FontFamily,
    fontFeatureSettings: String?,
    cornerStyle: String,
    modifier: Modifier = Modifier
) {
    val colors = LiquidGlassTheme.colors
    val typo = LocalAdaptiveTypography.current
    val radius = resolveCornerRadiusOverride(12.dp, cornerStyle)
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(radius))
            .background(colors.glassSurface)
            .border(0.75.dp, colors.glassBorderSubtle, RoundedCornerShape(radius))
            .padding(horizontal = 9.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(accentColor.copy(alpha = 0.16f).solidOver(colors.glassSurface)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(13.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = colors.textSecondary,
                fontSize = 10.sp,
                fontFamily = fontFamily,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = isolateLtr(amount),
                color = accentColor,
                fontSize = typo.bodySm,
                fontWeight = FontWeight.Bold,
                style = TextStyle(fontFamily = fontFamily, fontFeatureSettings = fontFeatureSettings),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun AppearanceSegmentedCard(
    title: String,
    subtitle: String? = null,
    icon: ImageVector,
    options: List<AppearanceOptionItem>,
    selectedId: String,
    isArabic: Boolean,
    onSelect: (String) -> Unit,
    testTagPrefix: String,
    modifier: Modifier = Modifier,
    extraBottomContent: (@Composable () -> Unit)? = null
) {
    val colors = LiquidGlassTheme.colors
    val dimens = LocalAdaptiveDimens.current
    val typo = LocalAdaptiveTypography.current
    val haptic = LocalHapticFeedback.current

    GlassCard(
        modifier = modifier.fillMaxWidth(),
        backgroundColor = colors.glassCard,
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimens.cardPadding)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(colors.glassSurface),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = colors.primaryNeon,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        color = colors.textPrimary,
                        fontSize = typo.bodyLg,
                        fontWeight = FontWeight.Bold
                    )
                    if (!subtitle.isNullOrBlank()) {
                        Text(
                            text = subtitle,
                            color = colors.textMuted,
                            fontSize = typo.bodyXs,
                            lineHeight = 15.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                options.forEach { option ->
                    val isSelected = option.id == selectedId
                    val pillRadius = resolveCornerRadiusOverride(12.dp, if (testTagPrefix == "corner_style") option.id else "ROUNDED")
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(pillRadius))
                            .background(
                                if (isSelected) colors.primaryNeon.copy(alpha = 0.22f).solidOver(colors.glassCard)
                                else colors.glassSurface
                            )
                            .border(
                                BorderStroke(
                                    width = if (isSelected) 1.3.dp else 0.9.dp,
                                    color = if (isSelected) colors.primaryNeon else colors.glassBorderSubtle
                                ),
                                shape = RoundedCornerShape(pillRadius)
                            )
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(color = colors.primaryNeon),
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelect(option.id)
                                }
                            )
                            .padding(horizontal = 6.dp, vertical = 10.dp)
                            .testTag("${testTagPrefix}_${option.id.lowercase()}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isArabic) option.labelAr else option.labelEn,
                            color = if (isSelected) colors.primaryNeon else colors.textSecondary,
                            fontSize = typo.bodySm,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            fontFamily = option.previewFontFamily,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            if (extraBottomContent != null) {
                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = colors.glassBorderSubtle.copy(alpha = 0.55f))
                Spacer(modifier = Modifier.height(10.dp))
                extraBottomContent()
            }
        }
    }
}

@Composable
fun AppearanceToggleItemRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
    accentColor: Color = LiquidGlassTheme.colors.primaryNeon,
    badgeText: String? = null
) {
    val colors = LiquidGlassTheme.colors
    val typo = LocalAdaptiveTypography.current
    val haptic = LocalHapticFeedback.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = accentColor),
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onCheckedChange(!checked)
                }
            )
            .padding(vertical = 6.dp)
            .testTag("${testTag}_row"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(
                    if (checked) accentColor.copy(alpha = 0.16f).solidOver(colors.glassCard) else colors.glassSurface
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (checked) accentColor else colors.textMuted,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = title,
                    color = colors.textPrimary,
                    fontSize = typo.bodyLg,
                    fontWeight = FontWeight.Bold
                )
                if (!badgeText.isNullOrBlank()) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(colors.glassSurface)
                            .border(0.8.dp, colors.glassBorderSubtle, CircleShape)
                            .padding(horizontal = 6.dp, vertical = 1.dp)
                    ) {
                        Text(
                            text = badgeText,
                            color = if (checked) accentColor else colors.textSecondary,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                color = if (checked) accentColor.copy(alpha = 0.9f) else colors.textMuted,
                fontSize = typo.bodyXs,
                lineHeight = 15.sp
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onCheckedChange(it)
            },
            modifier = Modifier.testTag(testTag),
            colors = SwitchDefaults.colors(
                checkedThumbColor = if (colors.isDark) accentColor else Color.White,
                checkedTrackColor = if (colors.isDark) accentColor.copy(alpha = 0.35f) else accentColor,
                uncheckedThumbColor = colors.textMuted,
                uncheckedTrackColor = colors.glassSurface
            )
        )
    }
}

@Composable
fun AppearanceMotionAndPrivacySection(
    userSettings: UserSettings,
    isArabic: Boolean,
    breathingGlowTitle: String,
    breathingGlowSubtitle: String,
    onToggleBreathingGlow: (Boolean) -> Unit,
    onToggleReduceMotion: (Boolean) -> Unit,
    onToggleHapticFeedback: (Boolean) -> Unit,
    onToggleStealthOnLaunch: (Boolean) -> Unit
) {
    val colors = LiquidGlassTheme.colors
    val dimens = LocalAdaptiveDimens.current

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        AppearanceSectionHeader(
            title = if (isArabic) "الحركة والتفاعل" else "Motion & Haptics"
        )
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            backgroundColor = colors.glassCard,
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = dimens.cardPadding, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                AppearanceToggleItemRow(
                    title = breathingGlowTitle,
                    subtitle = breathingGlowSubtitle,
                    icon = Icons.Default.AutoAwesome,
                    checked = userSettings.breathingGlowEnabled,
                    onCheckedChange = onToggleBreathingGlow,
                    testTag = "breathing_glow_switch"
                )
                HorizontalDivider(color = colors.glassBorderSubtle.copy(alpha = 0.45f))
                AppearanceToggleItemRow(
                    title = if (isArabic) "تقليل الحركة والانيميشن" else "Reduce Motion",
                    subtitle = if (isArabic) {
                        "إيقاف حركة الخلفية والتنقل الفوري لتوفير البطارية وسلاسة أكبر"
                    } else {
                        "Disable ambient background motion & transitions for battery and speed"
                    },
                    icon = Icons.Default.Speed,
                    checked = userSettings.reduceMotionEnabled,
                    onCheckedChange = onToggleReduceMotion,
                    testTag = "reduce_motion_switch"
                )
                HorizontalDivider(color = colors.glassBorderSubtle.copy(alpha = 0.45f))
                AppearanceToggleItemRow(
                    title = if (isArabic) "الاهتزاز التفاعلي (Haptics)" else "Haptic Feedback",
                    subtitle = if (isArabic) {
                        "استجابة لمسية لطيفة عند لمس الأزرار والتبديل"
                    } else {
                        "Subtle tactile vibration on switches, tabs, and actions"
                    },
                    icon = Icons.Default.Vibration,
                    checked = userSettings.hapticFeedbackEnabled,
                    onCheckedChange = onToggleHapticFeedback,
                    testTag = "haptic_feedback_switch"
                )
            }
        }

        AppearanceSectionHeader(
            title = if (isArabic) "الخصوصية البصرية" else "Visual Privacy"
        )
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            backgroundColor = colors.glassCard,
            borderColor = if (userSettings.stealthOnLaunch) colors.primaryNeon.copy(alpha = 0.48f).solidOver(colors.glassCard) else colors.glassBorderSubtle,
            shape = RoundedCornerShape(20.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = dimens.cardPadding, vertical = 10.dp)
            ) {
                AppearanceToggleItemRow(
                    title = if (isArabic) "إخفاء الأرصدة عند الفتح" else "Start in Stealth Mode",
                    subtitle = if (isArabic) {
                        "تغطية المبالغ تلقائياً عند تشغيل التطبيق أو فتح القفل بالبصمة"
                    } else {
                        "Automatically mask all balances on app launch or biometric unlock"
                    },
                    icon = Icons.Default.VisibilityOff,
                    checked = userSettings.stealthOnLaunch,
                    onCheckedChange = onToggleStealthOnLaunch,
                    testTag = "stealth_on_launch_switch"
                )
            }
        }
    }
}

object AppearanceOptionCatalog {
    val glassIntensityOptions = listOf(
        AppearanceOptionItem("TRANSLUCENT", "Translucent", "شفافة"),
        AppearanceOptionItem("BALANCED", "Balanced", "متوازنة"),
        AppearanceOptionItem("SOLID", "Solid", "صلبة")
    )

    val cornerStyleOptions = listOf(
        AppearanceOptionItem("SHARP", "Sharp", "حادة"),
        AppearanceOptionItem("MEDIUM", "Medium", "متوسطة"),
        AppearanceOptionItem("ROUNDED", "Rounded", "مستديرة"),
        AppearanceOptionItem("PILL", "Pill", "دائرية")
    )

    fun fontStyleOptions(isArabic: Boolean) = listOf(
        AppearanceOptionItem("DEFAULT", "Default", "افتراضي", FontFamily.Default),
        AppearanceOptionItem(
            "MODERN",
            "Modern",
            "عصري",
            if (isArabic) com.example.ui.theme.LuxArabicFontFamily else com.example.ui.theme.LuxDisplayFontFamily
        ),
        AppearanceOptionItem("ROUNDED", "Rounded", "ناعم", com.example.ui.theme.LuxRoundedFontFamily),
        AppearanceOptionItem("MONO", "Mono", "رقمي", com.example.ui.theme.LuxMonoFontFamily)
    )

    val layoutDensityOptions = listOf(
        AppearanceOptionItem("COMPACT", "Compact", "مدمج"),
        AppearanceOptionItem("COMFORTABLE", "Normal", "مريح"),
        AppearanceOptionItem("LARGE", "Large", "كبير")
    )

    val surfaceIcons = mapOf(
        "GLASS" to Icons.Default.BlurOn,
        "CORNER" to Icons.Default.RoundedCorner,
        "FONT" to Icons.Default.FontDownload,
        "DENSITY" to Icons.Default.FormatSize,
        "TABULAR" to Icons.Default.Pin,
        "AMOLED" to Icons.Default.Contrast
    )
}
