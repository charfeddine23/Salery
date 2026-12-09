package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AlgerianBankCardSpec
import com.example.data.AlgerianBankMotif
import com.example.data.UserSettings
import com.example.ui.i18n.AppStrings
import com.example.ui.i18n.LocalStealthMode
import com.example.ui.i18n.formatDzd
import com.example.ui.i18n.isolateLtr
import com.example.viewmodel.FinancialSummary
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

internal fun officialClassicBorderAccent(bankSpec: AlgerianBankCardSpec): Color =
    Color(bankSpec.accentHex)

internal fun officialVisaBorderAccent(provider: String): Color = when (provider.uppercase()) {
    "REDOTPAY" -> Color(0xFFFB7185)
    "BYBIT" -> Color(0xFFF7A600)
    "BINANCE" -> Color(0xFFF0B90B)
    else -> Color(0xFF38BDF8)
}

@Composable
internal fun OfficialClassicCardFace(
    summary: FinancialSummary,
    userSettings: UserSettings,
    bankSpec: AlgerianBankCardSpec,
    isArabic: Boolean,
    holdProgress: Float = 0f,
    modifier: Modifier = Modifier
) {
    val strings = AppStrings.current
    val isStealth = LocalStealthMode.current
    val isEdahabia = bankSpec.motif == AlgerianBankMotif.EDAHABIA_ZELLIGE
    val isMcaFan = bankSpec.motif == AlgerianBankMotif.MCA_FAN
    val bankAccent = Color(bankSpec.accentHex)
    val bankSecondary = Color(bankSpec.secondaryTextHex)
    val bankGlowPrimary = Color(bankSpec.glowPrimaryHex)

    Box(
        modifier = modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.linearGradient(
                    colors = bankSpec.gradientHexes.map { Color(it) },
                    start = Offset(0f, 0f),
                    end = Offset(1000f, 650f)
                )
            )
            .border(
                width = if (holdProgress > 0.05f) 2.dp else 1.1.dp,
                brush = if (holdProgress > 0.05f) {
                    Brush.linearGradient(
                        colors = listOf(Color(0xFF22D3EE), Color(0xFF10B981), Color.White)
                    )
                } else {
                    Brush.linearGradient(
                        colors = listOf(
                            bankSecondary.copy(alpha = 0.85f),
                            bankAccent.copy(alpha = 0.55f),
                            bankGlowPrimary.copy(alpha = 0.65f),
                            bankSecondary.copy(alpha = 0.45f)
                        )
                    )
                },
                shape = RoundedCornerShape(22.dp)
            )
    ) {
        val isRtlCard = LocalLayoutDirection.current == LayoutDirection.Rtl
        Canvas(modifier = Modifier.fillMaxSize()) {
            val drawArtwork: DrawScope.() -> Unit = {
                when {
                    isEdahabia -> drawOfficialClassicEdahabiaArtwork(holdProgress = holdProgress)
                    isMcaFan -> drawMcaFanCardBackground(holdProgress = holdProgress)
                    else -> drawOfficialAlgerianBankArtwork(bankSpec = bankSpec, holdProgress = holdProgress)
                }
            }
            if (isRtlCard && !isMcaFan) {
                scale(scaleX = -1f, scaleY = 1f, pivot = center) {
                    drawArtwork()
                }
            } else {
                drawArtwork()
            }
        }

        val hasSmsBal = userSettings.latestSmsBalanceUpdatedAt > 0L || userSettings.latestSmsBalanceAmount >= 0.0
        val hubCardBalance = if (hasSmsBal) {
            userSettings.latestSmsBalanceAmount
        } else {
            summary.totalBalance
        }
        val classicDigits = userSettings.classicCardNumber.filter { it.isDigit() }
        val classicDisplayNum = if (classicDigits.isEmpty()) {
            if (isStealth) "••••  ••••  ••••  ••••" else bankSpec.defaultNumberPrefix
        } else {
            formatCardDigitsDisplay(userSettings.classicCardNumber, isStealth)
        }
        val expFormatted = userSettings.classicCardExpiry
            .ifBlank { "11/29" }
            .replace("/", " / ")

        if (isMcaFan) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val cardW = maxWidth

                    Text(
                        text = "FAN",
                        color = McaChampagneGold,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.4.sp,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(start = 18.dp, top = 14.dp),
                        style = TextStyle(
                            shadow = Shadow(
                                color = Color(0xFF02341D).copy(alpha = 0.72f),
                                offset = Offset(0.8f, 1.4f),
                                blurRadius = 3f
                            )
                        )
                    )

                    McaShieldCrest(
                        modifier = Modifier
                            .offset(x = cardW * 0.515f, y = 10.dp)
                            .size(width = 58.dp, height = 74.dp)
                    )

                    OfficialAlgeriePosteWhiteLogo(
                        isArabic = false,
                        emblemTint = Color(0xFFFFF8E6),
                        subtitleTint = Color(0xFFFFEAB3),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 11.dp, end = 13.dp)
                    )

                    Row(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(start = 18.dp, top = 62.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OfficialEmvChipRealistic(modifier = Modifier.size(width = 42.dp, height = 31.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        McaClubCalligraphyMark()
                    }

                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 66.dp, end = 12.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF042214).copy(alpha = 0.62f))
                            .border(0.9.dp, McaChampagneGold.copy(alpha = 0.62f), RoundedCornerShape(10.dp))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = if (isArabic) "الرصيد" else "Balance",
                                color = McaChampagneGold,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.SemiBold,
                                lineHeight = 9.sp
                            )
                            Text(
                                text = if (isStealth) "••••••" else formatDzd(hubCardBalance),
                                color = if (!isStealth && hasSmsBal && hubCardBalance < 0.0) Color(0xFFFDA4AF) else Color.White,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.2.sp,
                                lineHeight = 13.sp
                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .padding(start = 18.dp, end = 18.dp, bottom = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = classicDisplayNum,
                            color = McaChampagneGold,
                            fontSize = 15.5.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 1.1.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = TextStyle(
                                shadow = Shadow(
                                    color = Color(0xFF02311A).copy(alpha = 0.85f),
                                    offset = Offset(1f, 1.5f),
                                    blurRadius = 2.5f
                                )
                            )
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Text(
                                text = userSettings.classicCardHolderName.ifBlank { "CARDHOLDER" }.uppercase(),
                                color = McaChampagneGold,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.9.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                                style = TextStyle(
                                    shadow = Shadow(
                                        color = Color(0xFF02311A).copy(alpha = 0.78f),
                                        offset = Offset(0.5f, 1f),
                                        blurRadius = 1.8f
                                    )
                                )
                            )

                            Spacer(modifier = Modifier.width(8.dp))

                            Row(
                                modifier = Modifier.padding(end = 40.dp),
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                                verticalAlignment = Alignment.Bottom
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "EXP DATE",
                                        color = Color(0xFFE7CE78),
                                        fontSize = 7.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.5.sp
                                    )
                                    Text(
                                        text = if (isStealth) "•• / ••" else expFormatted,
                                        color = McaChampagneGold,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }

                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "CVC",
                                        color = Color(0xFFE7CE78),
                                        fontSize = 7.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.5.sp
                                    )
                                    Text(
                                        text = if (isStealth || userSettings.classicCardCvc.isBlank()) "•••" else userSettings.classicCardCvc,
                                        color = McaChampagneGold,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(
                        start = 18.dp,
                        end = if (isEdahabia) 52.dp else 18.dp,
                        top = 14.dp,
                        bottom = 14.dp
                    ),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(horizontalAlignment = Alignment.Start) {
                        Text(
                            text = if (isEdahabia) "الذهبية" else bankSpec.nameAr,
                            color = bankSecondary,
                            fontSize = if (isEdahabia) 11.sp else 10.sp,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (isArabic) bankSpec.cardTypeLabelAr else bankSpec.cardTypeLabel,
                            color = Color.White,
                            fontSize = if (isEdahabia) 20.sp else 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = if (isArabic) 0.sp else 1.4.sp,
                            lineHeight = 21.sp,
                            style = TextStyle(
                                shadow = Shadow(
                                    color = Color(0xFF0F172A).copy(alpha = 0.45f),
                                    offset = Offset(0f, 1.5f),
                                    blurRadius = 3f
                                )
                            )
                        )
                    }

                    if (isEdahabia) {
                        OfficialAlgeriePosteWhiteLogo(isArabic = isArabic)
                    } else {
                        OfficialAlgerianCibBankBadge(bankSpec = bankSpec, isArabic = isArabic)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OfficialEmvChipRealistic(modifier = Modifier.size(width = 42.dp, height = 31.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        OfficialContactlessWaves(
                            modifier = Modifier.size(18.dp),
                            tint = bankSecondary.copy(alpha = 0.88f)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(11.dp))
                            .background(Color(0xFF090D16).copy(alpha = 0.56f))
                            .border(0.9.dp, bankAccent.copy(alpha = 0.5f), RoundedCornerShape(11.dp))
                            .padding(horizontal = 9.dp, vertical = 4.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = if (isArabic) "الرصيد" else "Balance",
                                color = bankSecondary,
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                lineHeight = 10.sp
                            )
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                Text(
                                    text = if (isStealth) "••••••" else formatDzd(hubCardBalance),
                                    color = if (!isStealth && hasSmsBal && hubCardBalance < 0.0) Color(0xFFFDA4AF) else Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 0.3.sp,
                                    lineHeight = 15.sp
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Start,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Text(
                            text = classicDisplayNum,
                            color = Color.White,
                            fontSize = 15.5.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 1.1.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = TextStyle(
                                shadow = Shadow(
                                    color = Color(0xFF0A1B4D).copy(alpha = 0.85f),
                                    offset = Offset(1f, 1.5f),
                                    blurRadius = 2f
                                )
                            )
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = userSettings.classicCardHolderName.ifBlank { "CARDHOLDER" }.uppercase(),
                            color = Color.White,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.9.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = TextStyle(
                                shadow = Shadow(
                                    color = Color(0xFF0A1B4D).copy(alpha = 0.7f),
                                    offset = Offset(0.5f, 1f),
                                    blurRadius = 1.5f
                                )
                            )
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Row(
                        modifier = Modifier.padding(end = 22.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = if (isArabic) strings.cardExpiryLabel else "EXP DATE",
                                color = Color(0xFFBAE6FD),
                                fontSize = if (isArabic) 8.sp else 7.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = if (isArabic) 0.sp else 0.5.sp
                            )
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                Text(
                                    text = if (isStealth) "•• / ••" else expFormatted,
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = if (isArabic) strings.cardCvcLabel else "CVC",
                                color = Color(0xFFBAE6FD),
                                fontSize = if (isArabic) 8.sp else 7.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = if (isArabic) 0.sp else 0.5.sp
                            )
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                Text(
                                    text = if (isStealth || userSettings.classicCardCvc.isBlank()) "•••" else userSettings.classicCardCvc,
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun OfficialVisaCardFace(
    provider: String,
    holderName: String,
    cardNumber: String,
    expiry: String,
    cvc: String,
    cardBalanceUsd: Double = 0.0,
    binancePortfolioTotalUsd: Double = 0.0,
    binanceHoldingsCount: Int = 0,
    isArabic: Boolean,
    isDark: Boolean,
    holdProgress: Float = 0f,
    modifier: Modifier = Modifier
) {
    val providerNorm = provider.uppercase()
    val isStealth = LocalStealthMode.current
    val stringsVisa = AppStrings.current
    val glowPrimary = officialVisaBorderAccent(providerNorm)

    val isDefaultLight = providerNorm == "DEFAULT" && !isDark
    val primaryTextColor = if (isDefaultLight) Color(0xFF0F172A) else Color.White
    val secondaryTextColor = when {
        providerNorm == "REDOTPAY" -> Color(0xFFFECDD3)
        providerNorm == "BYBIT" -> Color(0xFF9CA3AF)
        providerNorm == "BINANCE" -> Color(0xFFFDE68A).copy(alpha = 0.85f)
        isDark -> Color(0xFF94A3B8)
        else -> Color(0xFF64748B)
    }

    val cardBgBrush = when (providerNorm) {
        "REDOTPAY" -> Brush.linearGradient(
            colors = listOf(
                Color(0xFFE11D48),
                Color(0xFFBE123C),
                Color(0xFF881337),
                Color(0xFF2B0613)
            ),
            start = Offset(0f, 0f),
            end = Offset(900f, 600f)
        )
        "BYBIT" -> Brush.linearGradient(
            colors = listOf(
                Color(0xFF0B0E14),
                Color(0xFF151B26),
                Color(0xFF1E2533),
                Color(0xFF10141D)
            ),
            start = Offset(0f, 0f),
            end = Offset(900f, 600f)
        )
        "BINANCE" -> Brush.linearGradient(
            colors = listOf(
                Color(0xFF0B0E11),
                Color(0xFF181A20),
                Color(0xFF1E2329),
                Color(0xFF0B0E11)
            ),
            start = Offset(0f, 0f),
            end = Offset(900f, 600f)
        )
        else -> Brush.linearGradient(
            colors = listOf(
                Color(0xFF0F172A),
                Color(0xFF1E293B),
                Color(0xFF0F2B48),
                Color(0xFF075985)
            ),
            start = Offset(0f, 0f),
            end = Offset(900f, 600f)
        )
    }

    val cardBorderBrush = when (providerNorm) {
        "REDOTPAY" -> Brush.linearGradient(
            colors = listOf(
                Color(0xFFFDA4AF).copy(alpha = 0.72f),
                Color(0xFF881337).copy(alpha = 0.45f),
                Color(0xFFFB7185).copy(alpha = 0.70f)
            )
        )
        "BYBIT" -> Brush.linearGradient(
            colors = listOf(
                Color(0xFFF7A600).copy(alpha = 0.78f),
                Color(0xFF1E293B).copy(alpha = 0.55f),
                Color(0xFFFBBF24).copy(alpha = 0.65f)
            )
        )
        "BINANCE" -> Brush.linearGradient(
            colors = listOf(
                Color(0xFFF0B90B).copy(alpha = 0.85f),
                Color(0xFF2B3139).copy(alpha = 0.55f),
                Color(0xFFFCD535).copy(alpha = 0.78f)
            )
        )
        else -> Brush.linearGradient(
            colors = listOf(
                Color(0xFF38BDF8).copy(alpha = 0.65f),
                Color(0xFF0F172A).copy(alpha = 0.4f),
                Color(0xFF0284C7).copy(alpha = 0.6f)
            )
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(22.dp))
            .background(cardBgBrush)
            .border(width = 1.1.dp, brush = cardBorderBrush, shape = RoundedCornerShape(22.dp))
    ) {
        val isRtlVisaCard = LocalLayoutDirection.current == LayoutDirection.Rtl
        Canvas(modifier = Modifier.fillMaxSize()) {
            val drawVisaBg: DrawScope.() -> Unit = {
                when (providerNorm) {
                    "REDOTPAY" -> {
                        drawCircle(
                            color = Color.White.copy(alpha = 0.08f),
                            radius = size.height * 0.58f,
                            center = Offset(size.width * 0.90f, size.height * 0.44f),
                            style = Stroke(width = 24f)
                        )
                        drawCircle(
                            color = Color(0xFFFDA4AF).copy(alpha = 0.12f),
                            radius = size.height * 0.36f,
                            center = Offset(size.width * 0.90f, size.height * 0.44f),
                            style = Stroke(width = 14f)
                        )
                        val wave = Path().apply {
                            moveTo(0f, size.height * 0.65f)
                            quadraticTo(
                                size.width * 0.40f, size.height * 0.30f,
                                size.width, size.height * 0.18f
                            )
                            lineTo(size.width, 0f)
                            lineTo(0f, 0f)
                            close()
                        }
                        drawPath(
                            path = wave,
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.10f),
                                    Color.Transparent
                                )
                            )
                        )
                    }
                    "BYBIT" -> {
                        val ray1 = Path().apply {
                            moveTo(size.width * 0.56f, 0f)
                            lineTo(size.width * 0.74f, 0f)
                            lineTo(size.width * 0.46f, size.height)
                            lineTo(size.width * 0.28f, size.height)
                            close()
                        }
                        drawPath(
                            path = ray1,
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color(0xFFF7A600).copy(alpha = 0.15f),
                                    Color(0xFFF7A600).copy(alpha = 0.02f)
                                )
                            )
                        )
                        val ray2 = Path().apply {
                            moveTo(size.width * 0.78f, 0f)
                            lineTo(size.width * 0.85f, 0f)
                            lineTo(size.width * 0.57f, size.height)
                            lineTo(size.width * 0.50f, size.height)
                            close()
                        }
                        drawPath(path = ray2, color = Color(0xFFF7A600).copy(alpha = 0.22f))
                    }
                    "BINANCE" -> {
                        val cx = size.width * 0.82f
                        val cy = size.height * 0.48f
                        val r = size.height * 0.48f
                        val outer = Path().apply {
                            moveTo(cx, cy - r)
                            lineTo(cx + r, cy)
                            lineTo(cx, cy + r)
                            lineTo(cx - r, cy)
                            close()
                        }
                        drawPath(path = outer, color = Color(0xFFF0B90B).copy(alpha = 0.14f), style = Stroke(width = 8f))
                        val mid = Path().apply {
                            moveTo(cx, cy - r * 0.64f)
                            lineTo(cx + r * 0.64f, cy)
                            lineTo(cx, cy + r * 0.64f)
                            lineTo(cx - r * 0.64f, cy)
                            close()
                        }
                        drawPath(path = mid, color = Color(0xFFFCD535).copy(alpha = 0.11f), style = Stroke(width = 4f))
                        val core = Path().apply {
                            moveTo(cx, cy - r * 0.26f)
                            lineTo(cx + r * 0.26f, cy)
                            lineTo(cx, cy + r * 0.26f)
                            lineTo(cx - r * 0.26f, cy)
                            close()
                        }
                        drawPath(path = core, color = Color(0xFFF0B90B).copy(alpha = 0.20f))
                    }
                    else -> {
                        val path = Path().apply {
                            moveTo(size.width * 0.45f, 0f)
                            lineTo(size.width * 0.85f, 0f)
                            lineTo(size.width * 0.55f, size.height)
                            lineTo(size.width * 0.15f, size.height)
                            close()
                        }
                        drawPath(
                            path = path,
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.08f),
                                    Color.Transparent
                                )
                            )
                        )
                    }
                }
                if (holdProgress > 0.02f) {
                    drawRoundRect(
                        color = glowPrimary.copy(alpha = 0.95f),
                        topLeft = Offset(0f, size.height - 6f),
                        size = Size(size.width * holdProgress, 6f),
                        cornerRadius = CornerRadius(4f, 4f)
                    )
                }
            }
            if (isRtlVisaCard) {
                scale(scaleX = -1f, scaleY = 1f, pivot = center) { drawVisaBg() }
            } else {
                drawVisaBg()
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                when (providerNorm) {
                    "REDOTPAY" -> {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(20.dp)
                                        .clip(CircleShape)
                                        .background(Color.White),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(9.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFFE11D48))
                                    )
                                }
                                Spacer(modifier = Modifier.width(7.dp))
                                Text(
                                    text = if (isArabic) "ريدوت باي" else "RedotPay",
                                    color = Color.White,
                                    fontSize = 15.5.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = if (isArabic) 0.sp else 0.3.sp
                                )
                            }
                            Text(
                                text = if (isArabic) "بطاقة فيزا للعملات الرقمية" else "CRYPTO VISA CARD",
                                color = secondaryTextColor,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = if (isArabic) 0.sp else 0.8.sp
                            )
                        }
                    }
                    "BYBIT" -> {
                        Column {
                            if (isArabic) {
                                Text(
                                    text = "بايبت",
                                    color = Color(0xFFF7A600),
                                    fontSize = 17.5.sp,
                                    fontWeight = FontWeight.Black
                                )
                            } else {
                                Text(
                                    text = buildAnnotatedString {
                                        withStyle(SpanStyle(color = Color.White)) { append("BYB") }
                                        withStyle(SpanStyle(color = Color(0xFFF7A600))) { append("I") }
                                        withStyle(SpanStyle(color = Color.White)) { append("T") }
                                    },
                                    fontSize = 17.5.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 1.6.sp
                                )
                            }
                            Text(
                                text = if (isArabic) "بطاقة بايبت • خصم رقمي" else "BYBIT CARD • CRYPTO DEBIT",
                                color = Color(0xFFF7A600).copy(alpha = 0.88f),
                                fontSize = 7.8.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = if (isArabic) 0.sp else 0.7.sp
                            )
                        }
                    }
                    "BINANCE" -> {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Canvas(modifier = Modifier.size(18.dp)) {
                                    val cx = size.width / 2f
                                    val cy = size.height / 2f
                                    val r = size.minDimension * 0.45f
                                    val centerDiamond = Path().apply {
                                        moveTo(cx, cy - r * 0.42f)
                                        lineTo(cx + r * 0.42f, cy)
                                        lineTo(cx, cy + r * 0.42f)
                                        lineTo(cx - r * 0.42f, cy)
                                        close()
                                    }
                                    drawPath(centerDiamond, Color(0xFFF0B90B))
                                    val ringDiamond = Path().apply {
                                        moveTo(cx, cy - r)
                                        lineTo(cx + r, cy)
                                        lineTo(cx, cy + r)
                                        lineTo(cx - r, cy)
                                        close()
                                    }
                                    drawPath(ringDiamond, Color(0xFFFCD535), style = Stroke(width = 3.2f))
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isArabic) "بينانس" else "BINANCE",
                                    color = Color(0xFFF0B90B),
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = if (isArabic) 0.sp else 1.6.sp
                                )
                            }
                            Text(
                                text = if (isArabic) "بطاقة بينانس • فيزا رقمية" else "BINANCE CARD • CRYPTO VISA",
                                color = Color(0xFFFCD535).copy(alpha = 0.82f),
                                fontSize = 7.8.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = if (isArabic) 0.sp else 0.7.sp
                            )
                        }
                    }
                    else -> {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                VaultixLogoContainer(size = 20.dp, cornerRadius = 6.dp, padding = 2.dp)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Vaultix",
                                    color = primaryTextColor,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 0.4.sp
                                )
                            }
                            Text(
                                text = if (isArabic) "بطاقة خصم متميزة" else "PREMIER DEBIT",
                                color = secondaryTextColor,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = if (isArabic) 0.sp else 0.8.sp
                            )
                        }
                    }
                }

                if (providerNorm == "BYBIT") {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.width(34.dp).height(20.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFEB001B))
                            )
                            Box(
                                modifier = Modifier
                                    .padding(start = 13.dp)
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFF79E1B).copy(alpha = 0.90f))
                            )
                        }
                    }
                } else {
                    Text(
                        text = if (isArabic) "فيزا" else "VISA",
                        color = when (providerNorm) {
                            "BINANCE" -> Color(0xFFFCD535)
                            else -> Color.White
                        },
                        fontSize = if (isArabic) 20.sp else 24.sp,
                        fontWeight = FontWeight.Black,
                        fontStyle = if (isArabic) FontStyle.Normal else FontStyle.Italic,
                        letterSpacing = if (isArabic) 0.sp else 1.sp
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (providerNorm == "BYBIT" || providerNorm == "BINANCE") {
                        OfficialEmvChipRealistic(modifier = Modifier.size(width = 40.dp, height = 30.dp))
                    } else {
                        OfficialSilverEmvChip(modifier = Modifier.size(width = 40.dp, height = 30.dp))
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    OfficialContactlessWaves(
                        modifier = Modifier.size(18.dp),
                        tint = when (providerNorm) {
                            "REDOTPAY" -> Color.White.copy(alpha = 0.85f)
                            "BYBIT" -> Color(0xFFF7A600)
                            "BINANCE" -> Color(0xFFF0B90B)
                            else -> Color(0xFF94A3B8)
                        }
                    )
                }

                val formattedUsd = String.format(Locale.US, "$%,.2f", cardBalanceUsd)
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            when (providerNorm) {
                                "REDOTPAY" -> Color.White.copy(alpha = 0.16f)
                                "BYBIT" -> Color(0xFFF7A600).copy(alpha = 0.16f)
                                "BINANCE" -> Color(0xFFF0B90B).copy(alpha = 0.16f)
                                else -> Color(0xFF0284C7).copy(alpha = 0.25f)
                            }
                        )
                        .border(
                            1.dp,
                            when (providerNorm) {
                                "REDOTPAY" -> Color.White.copy(alpha = 0.45f)
                                "BYBIT" -> Color(0xFFF7A600).copy(alpha = 0.55f)
                                "BINANCE" -> Color(0xFFF0B90B).copy(alpha = 0.60f)
                                else -> Color(0xFF38BDF8).copy(alpha = 0.5f)
                            },
                            RoundedCornerShape(10.dp)
                        )
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (providerNorm == "DEFAULT") {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = null,
                                tint = Color(0xFF38BDF8),
                                modifier = Modifier.size(11.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                        }
                        Text(
                            text = when (providerNorm) {
                                "REDOTPAY" -> if (isStealth) "RedotPay • ••••" else if (isArabic) "ريدوت باي • ${isolateLtr(formattedUsd)}" else "RedotPay • $formattedUsd"
                                "BYBIT" -> if (isStealth) "Bybit • ••••" else if (isArabic) "بايبت • ${isolateLtr(formattedUsd)}" else "Bybit • $formattedUsd"
                                "BINANCE" -> when {
                                    isStealth -> if (isArabic) "بينانس • ••••" else "Binance • $ ••••"
                                    binanceHoldingsCount > 0 -> if (isArabic) {
                                        "${isolateLtr(String.format(Locale.US, "$%,.2f", binancePortfolioTotalUsd))} • $binanceHoldingsCount عملات"
                                    } else {
                                        String.format(Locale.US, "$%,.2f • %d Crypto", binancePortfolioTotalUsd, binanceHoldingsCount)
                                    }
                                    else -> if (isArabic) "محفظة العملات الرقمية" else "Crypto Wallet"
                                }
                                else -> if (isStealth) "Visa • ••••" else if (isArabic) "فيزا • ${isolateLtr(formattedUsd)}" else "Visa • $formattedUsd"
                            },
                            color = when (providerNorm) {
                                "REDOTPAY" -> Color.White
                                "BYBIT" -> Color(0xFFF7A600)
                                "BINANCE" -> Color(0xFFF0B90B)
                                else -> Color(0xFF38BDF8)
                            },
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            val displayNumber = formatOfficialVisaNumberDisplay(
                rawDigits = cardNumber,
                provider = providerNorm,
                isStealth = isStealth
            )
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Text(
                    text = displayNumber,
                    color = primaryTextColor,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 2.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isArabic) "صاحب البطاقة" else "CARDHOLDER",
                        color = secondaryTextColor,
                        fontSize = if (isArabic) 8.sp else 7.5.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = if (isArabic) 0.sp else 0.4.sp
                    )
                    Text(
                        text = holderName.ifBlank { "CARDHOLDER" }.uppercase(),
                        color = primaryTextColor,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = if (isArabic) stringsVisa.cardExpiryLabel else "VALID THRU",
                            color = secondaryTextColor,
                            fontSize = if (isArabic) 8.sp else 7.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Text(
                                text = if (isStealth) "••/••" else expiry.ifBlank { "08/28" },
                                color = primaryTextColor,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = if (isArabic) stringsVisa.cardCvcLabel else "CVC",
                            color = secondaryTextColor,
                            fontSize = if (isArabic) 8.sp else 7.5.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = if (isArabic) 0.sp else 0.5.sp
                        )
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Text(
                                text = if (isStealth || cvc.isBlank()) "•••" else cvc,
                                color = primaryTextColor,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun OfficialAddThirdCardFace(
    isArabic: Boolean,
    modifier: Modifier = Modifier
) {
    val font = hubDisplayFont(isArabic)
    val goldAccent = Color(0xFFF0B90B)
    Box(
        modifier = modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF17123B),
                        Color(0xFF281B68),
                        Color(0xFF3E269E)
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(900f, 600f)
                )
            )
            .border(1.1.dp, goldAccent.copy(alpha = 0.52f), RoundedCornerShape(22.dp))
            .padding(22.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(goldAccent.copy(alpha = 0.16f))
                    .border(1.2.dp, goldAccent.copy(alpha = 0.65f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = if (isArabic) "إضافة بطاقة ثالثة" else "Add Third Card",
                    tint = goldAccent,
                    modifier = Modifier.size(26.dp)
                )
            }
            Text(
                text = if (isArabic) "إضافة بطاقة ثالثة رسمية" else "Add Official Third Card",
                color = Color.White,
                fontFamily = font,
                fontSize = 17.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = if (isArabic) "اضغط لاختيار بينانس أو ريدوت باي أو بايبت أو فيزا" else "Tap to setup Binance, RedotPay, Bybit or Visa",
                color = Color.White.copy(alpha = 0.72f),
                fontFamily = font,
                fontSize = 12.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private fun formatOfficialVisaNumberDisplay(
    rawDigits: String,
    provider: String,
    isStealth: Boolean
): String {
    val digits = rawDigits.filter { it.isDigit() }
    if (digits.isEmpty()) {
        return when {
            isStealth -> "••••  ••••  ••••  ••••"
            provider == "BYBIT" -> "5316  ••••  ••••  8890"
            provider == "BINANCE" -> "4895  ••••  ••••  2026"
            else -> "4152  ••••  ••••  3120"
        }
    }
    if (isStealth) {
        val last4 = if (digits.length >= 4) digits.takeLast(4) else digits.padStart(4, '•')
        return "••••  ••••  ••••  $last4"
    }
    return digits.chunked(4).joinToString("  ")
}

@Composable
private fun OfficialEmvChipRealistic(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFFFEF08A),
                        Color(0xFFEAB308),
                        Color(0xFFCA8A04)
                    )
                )
            )
            .border(0.8.dp, Color(0xFF713F12).copy(alpha = 0.6f), RoundedCornerShape(6.dp))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeColor = Color(0xFF713F12).copy(alpha = 0.5f)
            drawLine(strokeColor, Offset(0f, size.height * 0.5f), Offset(size.width, size.height * 0.5f), strokeWidth = 1f)
            drawLine(strokeColor, Offset(size.width * 0.35f, 0f), Offset(size.width * 0.35f, size.height), strokeWidth = 1f)
            drawLine(strokeColor, Offset(size.width * 0.65f, 0f), Offset(size.width * 0.65f, size.height), strokeWidth = 1f)
        }
    }
}

@Composable
private fun OfficialSilverEmvChip(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFFF8FAFC),
                        Color(0xFFCBD5E1),
                        Color(0xFF94A3B8)
                    )
                )
            )
            .border(0.8.dp, Color(0xFF475569).copy(alpha = 0.6f), RoundedCornerShape(6.dp))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeColor = Color(0xFF334155).copy(alpha = 0.5f)
            drawLine(strokeColor, Offset(0f, size.height * 0.5f), Offset(size.width, size.height * 0.5f), strokeWidth = 1f)
            drawLine(strokeColor, Offset(size.width * 0.35f, 0f), Offset(size.width * 0.35f, size.height), strokeWidth = 1f)
            drawLine(strokeColor, Offset(size.width * 0.65f, 0f), Offset(size.width * 0.65f, size.height), strokeWidth = 1f)
        }
    }
}

@Composable
private fun OfficialContactlessWaves(modifier: Modifier = Modifier, tint: Color = Color.White) {
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    Canvas(modifier = modifier) {
        val drawWaves: DrawScope.() -> Unit = {
            val stroke = Stroke(width = 1.8f)
            val cy = size.height / 2f
            drawArc(
                color = tint,
                startAngle = -45f,
                sweepAngle = 90f,
                useCenter = false,
                topLeft = Offset(-size.width * 0.2f, cy - size.height * 0.25f),
                size = Size(size.width * 0.5f, size.height * 0.5f),
                style = stroke
            )
            drawArc(
                color = tint,
                startAngle = -45f,
                sweepAngle = 90f,
                useCenter = false,
                topLeft = Offset(-size.width * 0.2f, cy - size.height * 0.45f),
                size = Size(size.width * 0.9f, size.height * 0.9f),
                style = stroke
            )
        }
        if (isRtl) {
            scale(scaleX = -1f, scaleY = 1f, pivot = center) { drawWaves() }
        } else {
            drawWaves()
        }
    }
}

@Composable
private fun OfficialAlgeriePosteWhiteLogo(
    isArabic: Boolean = false,
    emblemTint: Color = Color.White,
    subtitleTint: Color = Color(0xFFBAE6FD),
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Canvas(modifier = Modifier.size(width = 40.dp, height = 26.dp)) {
            val w = size.width
            val h = size.height
            val crescentPath = Path().apply {
                moveTo(w * 0.08f, h * 0.30f)
                cubicTo(w * 0.36f, h * 0.02f, w * 0.92f, h * 0.06f, w * 0.90f, h * 0.46f)
                cubicTo(w * 0.88f, h * 0.84f, w * 0.40f, h * 0.92f, w * 0.16f, h * 0.68f)
                cubicTo(w * 0.34f, h * 0.66f, w * 0.64f, h * 0.56f, w * 0.64f, h * 0.36f)
                cubicTo(w * 0.64f, h * 0.22f, w * 0.36f, h * 0.24f, w * 0.08f, h * 0.30f)
                close()
            }
            drawPath(path = crescentPath, color = emblemTint)
            drawLine(
                color = emblemTint,
                start = Offset(w * 0.18f, h * 0.88f),
                end = Offset(w * 0.82f, h * 0.72f),
                strokeWidth = 3.2f,
                cap = StrokeCap.Round
            )
        }
        Spacer(modifier = Modifier.height(1.dp))
        Text(
            text = "بريد الجزائر",
            color = emblemTint,
            fontSize = 8.5.sp,
            fontWeight = FontWeight.ExtraBold,
            lineHeight = 9.sp
        )
        if (!isArabic) {
            Text(
                text = "ALGÉRIE POSTE",
                color = subtitleTint,
                fontSize = 5.8.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.4.sp,
                lineHeight = 7.sp
            )
        }
    }
}

@Composable
private fun OfficialAlgerianCibBankBadge(bankSpec: AlgerianBankCardSpec, isArabic: Boolean = false) {
    val accent = Color(bankSpec.accentHex)
    Column(horizontalAlignment = Alignment.End) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .background(Color.White.copy(alpha = 0.14f))
                .border(1.dp, accent.copy(alpha = 0.65f), RoundedCornerShape(10.dp))
                .padding(horizontal = 9.dp, vertical = 4.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(accent)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = if (isArabic) bankSpec.shortCodeAr else bankSpec.shortCode,
                    color = Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = if (isArabic) 0.sp else 0.6.sp
                )
            }
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = if (isArabic) "الشبكة البنكية المشتركة" else "CIB INTERBANK",
            color = accent.copy(alpha = 0.90f),
            fontSize = 7.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = if (isArabic) 0.sp else 0.7.sp
        )
    }
}

private fun DrawScope.drawOfficialClassicEdahabiaArtwork(holdProgress: Float) {
    val glossPath = Path().apply {
        moveTo(0f, size.height * 0.56f)
        quadraticTo(size.width * 0.30f, size.height * 0.32f, size.width * 0.78f, size.height * 0.24f)
        lineTo(size.width * 0.84f, 0f)
        lineTo(0f, 0f)
        close()
    }
    drawPath(
        path = glossPath,
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF60A5FA).copy(alpha = 0.20f), Color(0xFF93C5FD).copy(alpha = 0.04f))
        )
    )

    val step = 16f
    var diagX = -size.height
    while (diagX < size.width + size.height) {
        drawLine(
            color = Color.White.copy(alpha = 0.025f),
            start = Offset(diagX, 0f),
            end = Offset(diagX + size.height, size.height),
            strokeWidth = 1f
        )
        diagX += step
    }

    val watermarkStroke = Stroke(width = 1.6f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    val landmarkTint = Color(0xFF93C5FD).copy(alpha = 0.22f)
    val landmarkFaint = Color(0xFFBAE6FD).copy(alpha = 0.14f)

    val maqamBaseY = size.height * 0.97f
    val maqamCenterX = size.width * 0.13f
    val maqamTopY = size.height * 0.56f
    drawPath(
        path = Path().apply {
            moveTo(maqamCenterX - size.width * 0.055f, maqamBaseY)
            quadraticTo(maqamCenterX - size.width * 0.015f, size.height * 0.72f, maqamCenterX - size.width * 0.008f, maqamTopY)
            lineTo(maqamCenterX + size.width * 0.008f, maqamTopY)
            quadraticTo(maqamCenterX + size.width * 0.015f, size.height * 0.72f, maqamCenterX + size.width * 0.055f, maqamBaseY)
        },
        color = landmarkTint,
        style = watermarkStroke
    )
    drawLine(landmarkFaint, Offset(maqamCenterX, maqamTopY + 4f), Offset(maqamCenterX, maqamBaseY), strokeWidth = 1.4f)

    val minaretX = size.width * 0.42f
    val minaretW = size.width * 0.042f
    val minaretTopY = size.height * 0.28f
    drawRect(landmarkTint, Offset(minaretX, minaretTopY), Size(minaretW, size.height - minaretTopY), style = watermarkStroke)
    drawPath(
        path = Path().apply {
            moveTo(minaretX, minaretTopY)
            lineTo(minaretX + minaretW / 2f, minaretTopY - size.height * 0.06f)
            lineTo(minaretX + minaretW, minaretTopY)
        },
        color = landmarkTint,
        style = watermarkStroke
    )
    for (tier in 1..4) {
        val ty = minaretTopY + (size.height - minaretTopY) * (tier * 0.2f)
        drawLine(landmarkFaint, Offset(minaretX, ty), Offset(minaretX + minaretW, ty), strokeWidth = 1.2f)
    }

    val archStartX = size.width * 0.22f
    val archWidth = size.width * 0.032f
    for (i in 0..4) {
        val ax = archStartX + i * (archWidth + 4f)
        val ay = size.height * 0.78f
        drawPath(
            path = Path().apply {
                moveTo(ax, size.height)
                lineTo(ax, ay + 10f)
                quadraticTo(ax + archWidth / 2f, ay, ax + archWidth, ay + 10f)
                lineTo(ax + archWidth, size.height)
            },
            color = landmarkFaint,
            style = watermarkStroke
        )
    }

    val domeLeftX = size.width * 0.56f
    val domeRightX = size.width * 0.80f
    drawPath(
        path = Path().apply {
            moveTo(domeLeftX, size.height * 0.94f)
            quadraticTo((domeLeftX + domeRightX) / 2f, size.height * 0.70f, domeRightX, size.height * 0.94f)
        },
        color = landmarkTint,
        style = watermarkStroke
    )
    drawPath(
        path = Path().apply {
            moveTo(domeLeftX + 18f, size.height * 0.94f)
            quadraticTo((domeLeftX + domeRightX) / 2f, size.height * 0.76f, domeRightX - 18f, size.height * 0.94f)
        },
        color = landmarkFaint,
        style = watermarkStroke
    )

    val mosaicBoundaryPath = Path().apply {
        moveTo(size.width * 0.835f, 0f)
        quadraticTo(size.width * 0.895f, size.height * 0.45f, size.width * 0.845f, size.height)
    }
    val mosaicClipPath = Path().apply {
        addPath(mosaicBoundaryPath)
        lineTo(size.width, size.height)
        lineTo(size.width, 0f)
        close()
    }
    drawPath(mosaicBoundaryPath, Color(0xFF09163A).copy(alpha = 0.55f), style = Stroke(width = 7f))

    clipPath(mosaicClipPath) {
        drawRect(Color(0xFF1E3A8A), Offset(size.width * 0.81f, 0f), Size(size.width * 0.22f, size.height))
        val tilePalette = listOf(
            Color(0xFFFACC15), Color(0xFFFFFFFF), Color(0xFF38BDF8), Color(0xFF1D4ED8),
            Color(0xFFFDE047), Color(0xFFE0F2FE), Color(0xFF0284C7), Color(0xFF1E3A8A)
        )
        val cellW = size.width * 0.068f
        val cellH = size.height / 5.4f
        val startX = size.width * 0.81f
        for (r in -1..7) {
            for (c in 0..4) {
                val cx = startX + c * cellW + (if (r % 2 == 0) 0f else cellW * 0.5f)
                val cy = r * cellH
                val baseIdx = (r * 3 + c * 5 + 10).let { if (it < 0) -it else it }
                val diamond = Path().apply {
                    moveTo(cx, cy - cellH * 0.5f)
                    lineTo(cx + cellW * 0.5f, cy)
                    lineTo(cx, cy + cellH * 0.5f)
                    lineTo(cx - cellW * 0.5f, cy)
                    close()
                }
                drawPath(diamond, tilePalette[baseIdx % tilePalette.size])
                drawPath(diamond, Color(0xFF0F2566).copy(alpha = 0.45f), style = Stroke(width = 1.2f))
                if ((r + c) % 2 == 0) {
                    val starColor = when ((r + c * 2) % 3) {
                        0 -> Color(0xFFFACC15)
                        1 -> Color.White
                        else -> Color(0xFF38BDF8)
                    }
                    val outerR = cellW * 0.36f
                    val innerR = cellW * 0.18f
                    val starPath = Path()
                    for (p in 0 until 16) {
                        val angle = (p * PI / 8.0).toFloat()
                        val rad = if (p % 2 == 0) outerR else innerR
                        val sx = cx + cos(angle) * rad
                        val sy = cy + sin(angle) * rad
                        if (p == 0) starPath.moveTo(sx, sy) else starPath.lineTo(sx, sy)
                    }
                    starPath.close()
                    drawPath(starPath, starColor)
                    drawPath(starPath, Color(0xFF1E3A8A).copy(alpha = 0.55f), style = Stroke(width = 1.0f))
                }
            }
        }
    }

    drawPath(mosaicBoundaryPath, Color(0xFF93C5FD).copy(alpha = 0.45f), style = Stroke(width = 1.4f))

    if (holdProgress > 0.02f) {
        drawRoundRect(
            color = Color(0xFF22D3EE).copy(alpha = 0.9f),
            topLeft = Offset(0f, size.height - 6f),
            size = Size(size.width * holdProgress, 6f),
            cornerRadius = CornerRadius(4f, 4f)
        )
    }
}

private fun DrawScope.drawOfficialAlgerianBankArtwork(
    bankSpec: AlgerianBankCardSpec,
    holdProgress: Float
) {
    val accent = Color(bankSpec.accentHex)
    val secondary = Color(bankSpec.secondaryTextHex)

    when (bankSpec.motif) {
        AlgerianBankMotif.MCA_FAN -> drawMcaFanCardBackground(holdProgress = holdProgress)
        AlgerianBankMotif.EMERALD_ARCS,
        AlgerianBankMotif.EDAHABIA_ZELLIGE -> {
            drawCircle(accent.copy(alpha = 0.12f), size.height * 0.62f, Offset(size.width * 0.88f, size.height * 0.42f), style = Stroke(width = 24f))
            drawCircle(secondary.copy(alpha = 0.10f), size.height * 0.40f, Offset(size.width * 0.88f, size.height * 0.42f), style = Stroke(width = 12f))
        }
        AlgerianBankMotif.SOVEREIGN_RINGS -> {
            for (ring in 1..3) {
                drawCircle(accent.copy(alpha = 0.15f - ring * 0.03f), size.height * (0.28f + ring * 0.18f), Offset(size.width * 0.84f, size.height * 0.48f), style = Stroke(width = 6f))
            }
        }
        AlgerianBankMotif.DIAGONAL_RIBBONS -> {
            val ray1 = Path().apply {
                moveTo(size.width * 0.54f, 0f)
                lineTo(size.width * 0.74f, 0f)
                lineTo(size.width * 0.46f, size.height)
                lineTo(size.width * 0.26f, size.height)
                close()
            }
            drawPath(ray1, accent.copy(alpha = 0.11f))
            val ray2 = Path().apply {
                moveTo(size.width * 0.78f, 0f)
                lineTo(size.width * 0.88f, 0f)
                lineTo(size.width * 0.60f, size.height)
                lineTo(size.width * 0.50f, size.height)
                close()
            }
            drawPath(ray2, Color.White.copy(alpha = 0.08f))
        }
        AlgerianBankMotif.ISLAMIC_STAR_LATTICE -> {
            val cx = size.width * 0.84f
            val cy = size.height * 0.48f
            val r = size.height * 0.38f
            val star = Path()
            for (p in 0 until 16) {
                val angle = (p * PI / 8.0).toFloat()
                val rad = if (p % 2 == 0) r else r * 0.52f
                val px = cx + cos(angle) * rad
                val py = cy + sin(angle) * rad
                if (p == 0) star.moveTo(px, py) else star.lineTo(px, py)
            }
            star.close()
            drawPath(star, accent.copy(alpha = 0.16f), style = Stroke(width = 4.5f))
            drawCircle(accent.copy(alpha = 0.12f), r * 0.34f, Offset(cx, cy), style = Stroke(width = 3f))
        }
        AlgerianBankMotif.SPLIT_DYNAMIC -> {
            val split = Path().apply {
                moveTo(size.width * 0.58f, 0f)
                lineTo(size.width, 0f)
                lineTo(size.width, size.height)
                lineTo(size.width * 0.36f, size.height)
                close()
            }
            drawPath(split, Color.Black.copy(alpha = 0.22f))
            drawLine(accent.copy(alpha = 0.38f), Offset(size.width * 0.58f, 0f), Offset(size.width * 0.36f, size.height), strokeWidth = 3f)
        }
    }

    if (holdProgress > 0.02f) {
        drawRoundRect(
            color = accent.copy(alpha = 0.92f),
            topLeft = Offset(0f, size.height - 6f),
            size = Size(size.width * holdProgress, 6f),
            cornerRadius = CornerRadius(4f, 4f)
        )
    }
}
