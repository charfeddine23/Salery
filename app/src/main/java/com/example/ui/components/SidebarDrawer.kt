package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.BatterySaver
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.CurrencyExchange
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.ManageAccounts
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cloud.GoogleAuthUiState
import com.example.data.UserSettings
import com.example.ui.i18n.APP_NAME
import com.example.ui.i18n.APP_VERSION
import com.example.ui.i18n.AppStrings
import com.example.ui.i18n.ArabicStrings
import com.example.ui.i18n.DEVELOPER_CONTACT_TITLE
import com.example.ui.i18n.DEVELOPER_CONTACT_URL
import com.example.ui.i18n.DEVELOPER_NAME
import com.example.ui.i18n.isolateLtr
import com.example.ui.theme.LiquidGlassTheme
import com.example.ui.theme.LocalAdaptiveDimens
import com.example.ui.theme.ProvideOpaqueSettingsSurface
import com.example.ui.theme.VaultixBrandOrange
import com.example.ui.theme.VaultixBrandOrangeLight
import com.example.ui.theme.contrastInk
import com.example.ui.theme.solidOver
import com.example.update.AppUpdateUiState

@Composable
fun SidebarDrawer(
    selectedRoute: String,
    onNavigate: (String) -> Unit,
    userSettings: UserSettings,
    pendingSmsCount: Int = 0,
    updateUiState: AppUpdateUiState = AppUpdateUiState.Idle,
    onCheckForUpdates: () -> Unit = {},
    onTogglePowerSaving: (Boolean) -> Unit = {},
    onBeforeExternalFlow: () -> Unit = {},
    googleAuthState: GoogleAuthUiState = GoogleAuthUiState.SignedOut,
    modifier: Modifier = Modifier
) {
    ProvideOpaqueSettingsSurface {
    val strings = AppStrings.current
    val colors = LiquidGlassTheme.colors
    val context = LocalContext.current
    val dimens = LocalAdaptiveDimens.current
    val isArabic = strings is ArabicStrings
    val signedIn = googleAuthState as? GoogleAuthUiState.SignedIn

    Box(
        modifier = modifier
            .fillMaxHeight()
            .fillMaxWidth()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        colors.bgStart.copy(alpha = 1f),
                        colors.bgCenter.copy(alpha = 1f),
                        colors.bgEnd.copy(alpha = 1f)
                    )
                )
            )
            .padding(horizontal = dimens.cardPadding, vertical = dimens.cardPaddingLarge)
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // 1. Royal Indigo Brand Header Card matching Aura identity
            AuraHeroSurfaceCard(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    VaultixLogoContainer(
                        size = 48.dp,
                        cornerRadius = 15.dp,
                        padding = 5.dp
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = APP_NAME,
                            color = Color.White,
                            fontFamily = hubDisplayFont(isArabic),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.4.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        val accountBadge = signedIn?.displayName?.takeIf { it.isNotBlank() }
                            ?: userSettings.localUsername.takeIf { it.isNotBlank() }
                            ?: if (isArabic) "الوضع الضيف" else "Guest Mode"
                        Text(
                            text = accountBadge,
                            color = Color.White.copy(alpha = 0.78f),
                            fontFamily = hubDisplayFont(isArabic),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 2. Main 4 Navigation Pages (kept as-is)
            val isInsideCard = selectedRoute in listOf(
                "dashboard_details", "income", "expenses", "debts", "baridimob_sync", "insights", "assets_vault", "gold_asset_editor"
            )

            DrawerNavItem(
                icon = Icons.Default.CreditCard,
                title = if (isInsideCard) strings.navDashboard else if (isArabic) "مركز البطاقات" else "Card Hub",
                isSelected = selectedRoute == "cards" || selectedRoute == "visa_coming_soon",
                onClick = { onNavigate("cards") }
            )

            if (!isInsideCard) {
                DrawerNavItem(
                    icon = Icons.Default.VpnKey,
                    title = if (isArabic) "المفاتيح" else "Keys",
                    iconTint = colors.adaptiveAmber,
                    isSelected = selectedRoute == "keys",
                    onClick = { onNavigate("keys") }
                )
                DrawerNavItem(
                    icon = Icons.Default.AccountBalance,
                    title = if (isArabic) "الحسابات البريدية" else "CCP's",
                    iconTint = colors.adaptiveEmerald,
                    isSelected = selectedRoute == "ccps",
                    onClick = { onNavigate("ccps") }
                )
                DrawerNavItem(
                    icon = Icons.Default.CurrencyExchange,
                    title = if (isArabic) "السكوار" else "Square",
                    iconTint = colors.adaptiveAmber,
                    isSelected = selectedRoute == "square",
                    onClick = { onNavigate("square") }
                )
            } else {
                DrawerNavItem(
                    icon = Icons.Default.Dashboard,
                    title = if (isArabic) "لوحة التحكم" else "Dashboard",
                    isSelected = selectedRoute == "dashboard_details",
                    onClick = { onNavigate("dashboard_details") }
                )
                DrawerNavItem(
                    icon = Icons.AutoMirrored.Filled.TrendingUp,
                    title = strings.navIncome,
                    iconTint = colors.adaptiveEmerald,
                    isSelected = selectedRoute == "income",
                    onClick = { onNavigate("income") }
                )
                DrawerNavItem(
                    icon = Icons.AutoMirrored.Filled.TrendingDown,
                    title = strings.navExpenses,
                    iconTint = colors.adaptiveRose,
                    isSelected = selectedRoute == "expenses",
                    onClick = { onNavigate("expenses") }
                )
                DrawerNavItem(
                    icon = Icons.Default.AccountBalanceWallet,
                    title = strings.navDebts,
                    iconTint = colors.adaptiveCyan,
                    isSelected = selectedRoute == "debts",
                    onClick = { onNavigate("debts") }
                )
                DrawerNavItem(
                    icon = Icons.Default.Sms,
                    title = if (isArabic) "مزامنة بريدي موب" else "BaridiMob SMS Sync",
                    iconTint = colors.adaptiveIndigo,
                    isSelected = selectedRoute == "baridimob_sync",
                    badgeCount = pendingSmsCount,
                    onClick = { onNavigate("baridimob_sync") }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = colors.glassBorderSubtle, thickness = 0.8.dp)
            Spacer(modifier = Modifier.height(16.dp))

            // 3. Reorganized Settings Category Buttons
            Text(
                text = strings.settingsTitle,
                color = colors.textMuted,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(horizontal = 8.dp)
            )

            Spacer(modifier = Modifier.height(10.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                // Button 1: Account
                DrawerCategoryButton(
                    icon = Icons.Default.ManageAccounts,
                    title = if (isArabic) "الحساب (Account)" else "Account",
                    iconTint = if (signedIn != null) colors.adaptiveEmerald else colors.primaryNeon,
                    isSelected = selectedRoute == "settings_account",
                    testTag = "settings_category_account",
                    onClick = { onNavigate("settings_account") }
                )

                // Button 2: Authorisation
                DrawerCategoryButton(
                    icon = Icons.Default.AdminPanelSettings,
                    title = if (isArabic) "التراخيص (Authorisation)" else "Authorisation",
                    iconTint = colors.adaptiveAmber,
                    isSelected = selectedRoute == "settings_authorisation" || selectedRoute == "access_permissions",
                    testTag = "settings_category_authorisation",
                    onClick = { onNavigate("settings_authorisation") }
                )

                // Button 3: Appearance
                DrawerCategoryButton(
                    icon = Icons.Default.Palette,
                    title = if (isArabic) "المظهر (Appearance)" else "Appearance",
                    iconTint = colors.secondaryNeon,
                    isSelected = selectedRoute == "settings_appearance" || selectedRoute == "theme_engine" || selectedRoute == "liquid_glass_demo",
                    badgeText = if (userSettings.liquidGlassLabEnabled) "GLASS" else null,
                    testTag = "settings_category_appearance",
                    onClick = { onNavigate("settings_appearance") }
                )

                // Button 4: Security
                DrawerCategoryButton(
                    icon = Icons.Default.Shield,
                    title = if (isArabic) "الأمان (Security)" else "Security",
                    iconTint = colors.adaptiveEmerald,
                    isSelected = selectedRoute == "settings_security",
                    testTag = "settings_category_security",
                    onClick = { onNavigate("settings_security") }
                )

                // Button 5: Language
                DrawerCategoryButton(
                    icon = Icons.Default.Translate,
                    title = if (isArabic) "اللغة (Language)" else "Language",
                    iconTint = colors.adaptiveCyan,
                    isSelected = selectedRoute == "settings_language",
                    testTag = "settings_category_language",
                    onClick = { onNavigate("settings_language") }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Quick Power Saving Toggle Card
            val powerSavingOn = userSettings.powerSavingModeEnabled
            val powerAccent = if (powerSavingOn) colors.adaptiveEmerald else colors.adaptiveAmber
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("drawer_power_saving_card"),
                backgroundColor = if (powerSavingOn) {
                    powerAccent.copy(alpha = 0.13f).solidOver(colors.glassCard)
                } else {
                    colors.glassCard
                },
                borderColor = if (powerSavingOn) {
                    powerAccent.copy(alpha = 0.58f).solidOver(colors.glassCard)
                } else {
                    colors.glassBorderSubtle
                },
                shape = RoundedCornerShape(18.dp),
                onClick = { onTogglePowerSaving(!powerSavingOn) }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(11.dp))
                            .background(powerAccent.copy(alpha = 0.16f).solidOver(colors.glassCard)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.BatterySaver,
                            contentDescription = if (isArabic) "توفير الطاقة" else "Power Saving",
                            tint = powerAccent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isArabic) "وضع توفير الطاقة" else "Power Saving",
                            color = colors.textPrimary,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isArabic) {
                                if (powerSavingOn) "مفعل • إيقاف الحركة والتمويه والحساس" else "إلغاء الحركة والبلور والحساس والتحديث التلقائي"
                            } else {
                                if (powerSavingOn) "Active • Animations, blur & sensors off" else "Disable animations, blur, sensors & polling"
                            },
                            color = if (powerSavingOn) powerAccent else colors.textMuted,
                            fontSize = 11.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Switch(
                        checked = powerSavingOn,
                        onCheckedChange = onTogglePowerSaving,
                        modifier = Modifier.testTag("drawer_power_saving_switch"),
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = if (colors.isDark) powerAccent else Color.White,
                            checkedTrackColor = if (colors.isDark) powerAccent.copy(alpha = 0.35f) else powerAccent,
                            uncheckedThumbColor = colors.textMuted,
                            uncheckedTrackColor = colors.glassSurface
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 4. Check for Updates (kept as-is below settings buttons)
            val hasPendingUpdate = updateUiState is AppUpdateUiState.Available ||
                updateUiState is AppUpdateUiState.Downloading ||
                updateUiState is AppUpdateUiState.ReadyToInstall
            val updateSubtitle = when (updateUiState) {
                is AppUpdateUiState.Available -> "${strings.updateBadgeLabel} • ${isolateLtr(updateUiState.release.tagName)}"
                is AppUpdateUiState.Downloading -> strings.downloadingUpdate
                is AppUpdateUiState.ReadyToInstall -> strings.installUpdateButton
                else -> if (isArabic) "${isolateLtr("v$APP_VERSION")} • إصدارات جيت هب" else "v$APP_VERSION • GitHub Releases"
            }

            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("check_updates_drawer_button"),
                backgroundColor = if (hasPendingUpdate) colors.adaptiveRose.copy(alpha = 0.14f).solidOver(colors.glassCard) else colors.glassCard,
                borderColor = if (hasPendingUpdate) colors.adaptiveRose.copy(alpha = 0.55f).solidOver(colors.glassCard) else colors.glassBorderSubtle,
                shape = RoundedCornerShape(18.dp),
                onClick = onCheckForUpdates
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(11.dp))
                            .background(
                                (if (hasPendingUpdate) colors.adaptiveRose.copy(alpha = 0.22f)
                                else colors.primaryNeon.copy(alpha = 0.14f)).solidOver(colors.glassCard)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.SystemUpdate,
                            contentDescription = null,
                            tint = if (hasPendingUpdate) colors.adaptiveRose else colors.primaryNeon,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.checkForUpdates,
                            color = colors.textPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = updateSubtitle,
                            color = if (hasPendingUpdate) colors.adaptiveRose else colors.textMuted,
                            fontSize = 11.sp
                        )
                    }
                    if (hasPendingUpdate) {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(colors.adaptiveRose)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 4b. Quick Open Web Portal (HTML) in any browser
            val webPortalUrl = WebVaultPortalHelper.getUrl(context)
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("drawer_web_portal_button"),
                backgroundColor = colors.glassCard,
                borderColor = colors.adaptiveCyan.copy(alpha = 0.35f).solidOver(colors.glassCard),
                shape = RoundedCornerShape(18.dp),
                onClick = {
                    onBeforeExternalFlow()
                    WebVaultPortalHelper.openInAnyBrowser(context, webPortalUrl, isArabic)
                }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(11.dp))
                            .background(colors.adaptiveCyan.copy(alpha = 0.14f).solidOver(colors.glassCard)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Language,
                            contentDescription = null,
                            tint = colors.adaptiveCyan,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isArabic) "نسخة الويب (HTML)" else "Web Version (HTML)",
                            color = colors.textPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = isolateLtr(webPortalUrl),
                            color = colors.adaptiveCyan,
                            fontSize = 10.8.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                        contentDescription = if (isArabic) "فتح في المتصفح" else "Open in browser",
                        tint = colors.adaptiveCyan,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 5. Dynamic Developer Footer & App Info Card
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
                    .testTag("drawer_developer_card"),
                backgroundColor = colors.glassSurface,
                shape = RoundedCornerShape(18.dp),
                onClick = { onNavigate("settings_developer") }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        VaultixLogoContainer(
                            size = 42.dp,
                            cornerRadius = 13.dp,
                            padding = 4.dp
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = null,
                                    tint = colors.adaptiveEmerald,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = isolateLtr("Developed by: $DEVELOPER_NAME"),
                                    color = colors.textPrimary,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(modifier = Modifier.height(3.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = isolateLtr("v$APP_VERSION"),
                                    color = colors.primaryNeon,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "•",
                                    color = colors.textMuted,
                                    fontSize = 11.sp
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "${strings.updatedLabel}: ${strings.buildDate}",
                                    color = colors.textMuted,
                                    fontSize = 10.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = colors.textMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.adaptiveEmerald.copy(alpha = 0.13f).solidOver(colors.glassSurface))
                            .border(1.dp, colors.adaptiveEmerald.copy(alpha = 0.42f).solidOver(colors.glassSurface), RoundedCornerShape(12.dp))
                            .clickable {
                                runCatching {
                                    context.startActivity(
                                        Intent(
                                            Intent.ACTION_VIEW,
                                            Uri.parse(DEVELOPER_CONTACT_URL)
                                        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    )
                                }
                            }
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                            .testTag("drawer_developer_whatsapp_link"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        WhatsAppLogoIcon(
                            tint = colors.adaptiveEmerald,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = isolateLtr(DEVELOPER_CONTACT_TITLE),
                            color = colors.adaptiveEmerald,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                            contentDescription = null,
                            tint = colors.adaptiveEmerald,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }
        }
    }
    }
}

@Composable
private fun DrawerCategoryButton(
    icon: ImageVector,
    title: String,
    iconTint: Color,
    isSelected: Boolean,
    testTag: String,
    badgeText: String? = null,
    onClick: () -> Unit
) {
    val colors = LiquidGlassTheme.colors
    val cardBg = if (isSelected) {
        colors.primaryNeon.copy(alpha = 0.16f).solidOver(colors.glassCard)
    } else {
        colors.glassCard.copy(alpha = 1f)
    }
    val cardBorderColor = if (isSelected) {
        colors.primaryNeon.copy(alpha = 0.55f).solidOver(cardBg)
    } else {
        colors.glassBorderSubtle.solidOver(cardBg)
    }
    val isArabic = AppStrings.current is ArabicStrings
    val font = hubDisplayFont(isArabic)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(18.dp))
            .background(cardBg)
            .border(
                width = if (isSelected) 1.1.dp else 0.9.dp,
                color = cardBorderColor,
                shape = RoundedCornerShape(18.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(iconTint.copy(alpha = 0.14f).solidOver(cardBg)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(19.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = title,
            color = if (isSelected) colors.primaryNeon else colors.textPrimary,
            fontFamily = font,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (!badgeText.isNullOrBlank()) {
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(colors.adaptiveEmerald.copy(alpha = 0.18f).solidOver(cardBg))
                    .border(1.dp, colors.adaptiveEmerald.copy(alpha = 0.55f).solidOver(cardBg), CircleShape)
                    .padding(horizontal = 7.dp, vertical = 2.dp)
            ) {
                Text(
                    text = badgeText,
                    color = colors.adaptiveEmerald,
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = if (isSelected) colors.primaryNeon else colors.textMuted,
            modifier = Modifier.size(19.dp)
        )
    }
}

@Composable
private fun DrawerNavItem(
    icon: ImageVector,
    title: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    iconTint: Color = LiquidGlassTheme.colors.primaryNeon,
    badgeCount: Int = 0
) {
    val colors = LiquidGlassTheme.colors
    val itemBg = if (isSelected) {
        colors.primaryNeon.copy(alpha = 0.18f).solidOver(colors.bgCenter)
    } else {
        colors.bgCenter.copy(alpha = 1f)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(itemBg)
            .then(
                if (isSelected) {
                    Modifier.border(
                        width = 1.dp,
                        color = colors.primaryNeon.copy(alpha = 0.48f).solidOver(itemBg),
                        shape = RoundedCornerShape(14.dp)
                    )
                } else Modifier
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (isSelected) colors.primaryNeon else iconTint,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = title,
            color = if (isSelected) colors.primaryNeon else colors.textPrimary,
            fontSize = 14.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            modifier = Modifier.weight(1f)
        )
        if (badgeCount > 0) {
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(colors.adaptiveRose)
                    .padding(horizontal = 7.dp, vertical = 2.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = badgeCount.toString(),
                    color = colors.adaptiveRose.contrastInk(),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}
