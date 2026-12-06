package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.CurrencyExchange
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.GlassCard
import com.example.ui.components.edgeFadeVerticalContentPadding
import com.example.ui.i18n.AppStrings
import com.example.ui.i18n.ArabicStrings
import com.example.ui.i18n.isolateLtr
import com.example.ui.theme.LiquidGlassTheme
import com.example.ui.theme.LocalAdaptiveDimens
import com.example.ui.theme.LocalAdaptiveLayoutInfo
import com.example.ui.theme.LocalAdaptiveTypography
import com.example.ui.theme.contrastInk

/**
 * Modern Neumorphic "Coming Soon" screen for the Visa International Card.
 * Adheres strictly to Neumorphism / Liquid Glass v3 design standards.
 */
@Composable
fun VisaComingSoonScreen(
    provider: String = "DEFAULT",
    holderName: String = "CARDHOLDER",
    cardNumber: String = "",
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackClick() }

    val strings = AppStrings.current
    val colors = LiquidGlassTheme.colors
    val isArabic = strings is ArabicStrings
    val isDark = colors.isDark
    val layoutInfo = LocalAdaptiveLayoutInfo.current
    val dimens = LocalAdaptiveDimens.current
    val typo = LocalAdaptiveTypography.current

    val reduceOrPowerSaving = com.example.ui.theme.LocalReduceMotionEnabled.current ||
        com.example.ui.theme.LocalPowerSavingMode.current
    val glowScale: Float
    val glowAlpha: Float
    if (reduceOrPowerSaving) {
        glowScale = 1.0f
        glowAlpha = 0.55f
    } else {
        val infiniteTransition = rememberInfiniteTransition(label = "VisaComingSoonGlow")
        val animScale by infiniteTransition.animateFloat(
            initialValue = 0.94f,
            targetValue = 1.06f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2600, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "haloScale"
        )
        val animAlpha by infiniteTransition.animateFloat(
            initialValue = 0.35f,
            targetValue = 0.85f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2600, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "haloAlpha"
        )
        glowScale = animScale
        glowAlpha = animAlpha
    }

    val visaHeroCard: @Composable () -> Unit = {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = dimens.spacingSm),
            contentAlignment = Alignment.Center
        ) {
            // Breathing radial halo behind the card
            Box(
                modifier = Modifier
                    .size(width = 320.dp, height = 210.dp)
                    .scale(glowScale)
                    .background(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0xFF2563EB).copy(alpha = glowAlpha * 0.45f),
                                Color(0xFF06B6D4).copy(alpha = glowAlpha * 0.25f),
                                Color.Transparent
                            )
                        ),
                        shape = RoundedCornerShape(32.dp)
                    )
            )

            // The 3D Visa Card Container
            Box(
                modifier = Modifier
                    .widthIn(max = 420.dp)
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 205.dp)
                    .shadow(
                        elevation = if (isDark) 16.dp else 12.dp,
                        shape = RoundedCornerShape(22.dp),
                        spotColor = Color(0xFF1D4ED8).copy(alpha = 0.5f),
                        ambientColor = if (isDark) Color(0xFF000000) else Color(0xFF94A3B8)
                    )
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color(0xFF0B192C),
                                Color(0xFF1E3E62),
                                Color(0xFF000000)
                            ),
                            start = Offset(0f, 0f),
                            end = Offset(600f, 400f)
                        )
                    )
                    .border(
                        width = 1.2.dp,
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color(0xFF60A5FA).copy(alpha = 0.8f),
                                Color(0xFF38BDF8).copy(alpha = 0.4f),
                                Color(0xFF1E293B).copy(alpha = 0.6f)
                            )
                        ),
                        shape = RoundedCornerShape(22.dp)
                    )
                    .padding(dimens.cardPaddingLarge)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    // Top row: Brand & Status Tag
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Vaultix",
                            color = Color.White.copy(alpha = 0.9f),
                            fontSize = typo.bodyLg,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.2.sp
                        )

                        // Coming soon pill badge
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(Color(0xFF2563EB), Color(0xFF06B6D4))
                                    )
                                )
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = if (isArabic) "قريباً" else "COMING SOON",
                                color = Color.White,
                                fontSize = typo.caption,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.8.sp
                            )
                        }
                    }

                    // Middle: Card Number Mask & EMV Chip placeholder
                    val cleanDigits = cardNumber.filter { it.isDigit() }
                    val maskedNumber = if (cleanDigits.length >= 4) {
                        val first4 = if (cleanDigits.length >= 8) cleanDigits.take(4) else "••••"
                        val last4 = cleanDigits.takeLast(4)
                        "$first4  ••••  ••••  $last4"
                    } else {
                        "••••  ••••  ••••  ••••"
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = isolateLtr(maskedNumber),
                            color = Color(0xFFE2E8F0),
                            fontSize = typo.titleSm,
                            fontWeight = FontWeight.SemiBold,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 1.6.sp,
                            maxLines = 1,
                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.Default.Language,
                            contentDescription = null,
                            tint = Color(0xFF38BDF8),
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    // Bottom row: Cardholder Name & Official Provider Logo
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isArabic) "صاحب البطاقة" else "CARDHOLDER",
                                color = Color(0xFF94A3B8),
                                fontSize = typo.caption,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = holderName.trim().ifBlank { "CARDHOLDER" }.uppercase(),
                                color = Color.White,
                                fontSize = typo.bodySm,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.sp,
                                maxLines = 1,
                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                            )
                        }

                        val brandLabel = when (provider.uppercase()) {
                            "REDOTPAY" -> "RedotPay"
                            "BYBIT" -> "BYBIT"
                            "BINANCE" -> "BINANCE"
                            else -> if (isArabic) "فيزا" else "VISA"
                        }
                        Text(
                            text = brandLabel,
                            color = Color.White,
                            fontSize = typo.titleLg,
                            fontWeight = FontWeight.Black,
                            fontStyle = if (isArabic && provider.equals("DEFAULT", ignoreCase = true)) FontStyle.Normal else FontStyle.Italic,
                            letterSpacing = if (isArabic) 0.sp else 2.sp
                        )
                    }
                }
            }
        }
    }

    val announcementCard: @Composable () -> Unit = {
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            backgroundColor = colors.glassCard,
            borderColor = Color(0xFF2563EB).copy(alpha = 0.4f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(dimens.cardPaddingLarge),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF2563EB), Color(0xFF06B6D4))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.CreditCard,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = strings.visaCardSubtitle,
                    color = colors.textPrimary,
                    fontSize = typo.title,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = strings.visaComingSoonDesc,
                    color = colors.textMuted,
                    fontSize = typo.body,
                    textAlign = TextAlign.Center
                )
            }
        }
    }

    val capabilitiesList: @Composable () -> Unit = {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(dimens.spacingSm)
        ) {
            Text(
                text = if (isArabic) "المميزات القادمة" else "Upcoming Capabilities",
                color = colors.textPrimary,
                fontSize = typo.titleSm,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            )
            FeaturePreviewItem(
                icon = Icons.Default.CurrencyExchange,
                iconTint = colors.adaptiveEmerald,
                title = if (isArabic) "محافظ متعددة العملات (دولار / يورو)" else "Multi-Currency Wallets (USD / EUR)",
                subtitle = if (isArabic) "شحن مباشر بالدينار الجزائري والدفع بالدولار واليورو" else "Direct top-up with DZD and spend in USD / EUR without hidden fees"
            )
            FeaturePreviewItem(
                icon = Icons.Default.ShoppingBag,
                iconTint = colors.adaptiveCyan,
                title = if (isArabic) "الدفع الإلكتروني والاشتراكات" else "Online Subscriptions & Purchases",
                subtitle = if (isArabic) "تفعيل اشتراكات نتفليكس وسبوتيفاي والشراء من علي إكسبريس وجوجل بلاي" else "Seamless payments on Google Play, AliExpress, Spotify & Netflix"
            )
            FeaturePreviewItem(
                icon = Icons.Default.Security,
                iconTint = colors.adaptiveBlue,
                title = if (isArabic) "حماية ثلاثية الأبعاد للمدفوعات" else "3D Secure Fraud Protection",
                subtitle = if (isArabic) "تأكيد فوري للعمليات عبر إشعار الهاتف مع إمكانية التجميد اللحظي" else "Instant OTP notifications and one-tap in-app card freeze"
            )
        }
    }

    val returnButton: @Composable () -> Unit = {
        Button(
            onClick = onBackClick,
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = dimens.buttonHeight)
                .padding(vertical = 2.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = colors.primaryNeon,
                contentColor = colors.primaryNeon.contrastInk()
            ),
            shape = RoundedCornerShape(dimens.cornerRadiusMd)
        ) {
            Text(
                text = strings.backToCards,
                fontSize = typo.bodyLg,
                fontWeight = FontWeight.Bold
            )
        }
    }

    if (layoutInfo.columns >= 2) {
        Row(
            modifier = modifier
                .fillMaxSize()
                .padding(horizontal = dimens.screenPaddingH),
            horizontalArrangement = Arrangement.spacedBy(dimens.spacingLg)
        ) {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                contentPadding = edgeFadeVerticalContentPadding(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(dimens.spacingLg)
            ) {
                item { Spacer(modifier = Modifier.height(dimens.spacingXs)) }
                item { visaHeroCard() }
                item { returnButton() }
                item { Spacer(modifier = Modifier.height(dimens.spacingXl)) }
            }
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                contentPadding = edgeFadeVerticalContentPadding(),
                verticalArrangement = Arrangement.spacedBy(dimens.spacingMd)
            ) {
                item { Spacer(modifier = Modifier.height(dimens.spacingXs)) }
                item { announcementCard() }
                item { capabilitiesList() }
                item { Spacer(modifier = Modifier.height(dimens.spacingXl)) }
            }
        }
    } else {
        LazyColumn(
            modifier = modifier
                .fillMaxSize()
                .padding(horizontal = dimens.screenPaddingH),
            contentPadding = edgeFadeVerticalContentPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(dimens.spacingLg)
        ) {
            item { Spacer(modifier = Modifier.height(dimens.spacingXs)) }
            item { visaHeroCard() }
            item { announcementCard() }
            item { capabilitiesList() }
            item { returnButton() }
            item { Spacer(modifier = Modifier.height(dimens.spacingXl)) }
        }
    }
}

@Composable
private fun FeaturePreviewItem(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String
) {
    val colors = LiquidGlassTheme.colors
    val typo = LocalAdaptiveTypography.current

    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        backgroundColor = colors.glassCard
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(iconTint.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = colors.textPrimary,
                    fontSize = typo.body,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    color = colors.textMuted,
                    fontSize = typo.caption,
                    lineHeight = 16.sp
                )
            }
        }
    }
}
