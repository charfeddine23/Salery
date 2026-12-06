package com.example

import android.content.Intent
import android.graphics.Color as AndroidColor
import android.os.Build
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.MainAppScreen
import com.example.ui.theme.LiquidGlassOpticsConfig
import com.example.ui.theme.LiquidGlassTheme
import com.example.ui.theme.VaultixTheme
import com.example.viewmodel.VaultixViewModel

class MainActivity : FragmentActivity() {
    private var pendingLaunchIntent by mutableStateOf<Intent?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        pendingLaunchIntent = intent
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.BLACK),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }

        setContent {
            val viewModel: VaultixViewModel = viewModel()
            val userSettings by viewModel.settings.collectAsState()

            val isDarkTheme = when (userSettings.themeMode) {
                "DARK" -> true
                "LIGHT" -> false
                else -> isSystemInDarkTheme()
            }

            VaultixTheme(
                darkTheme = isDarkTheme,
                designStyle = userSettings.designStyle,
                isArabic = userSettings.language == "ar",
                amoledBlackEnabled = userSettings.amoledBlackEnabled,
                glassIntensity = userSettings.glassIntensity,
                cornerStyle = userSettings.cornerStyle,
                fontStylePreference = userSettings.fontStylePreference,
                tabularNumbersEnabled = userSettings.tabularNumbersEnabled,
                layoutDensity = userSettings.layoutDensity,
                reduceMotionEnabled = userSettings.reduceMotionEnabled,
                powerSavingModeEnabled = userSettings.powerSavingModeEnabled,
                hapticFeedbackEnabled = userSettings.hapticFeedbackEnabled,
                liquidGlassOptics = LiquidGlassOpticsConfig(
                    enabled = userSettings.liquidGlassLabEnabled,
                    cornerRadiusDp = userSettings.liquidGlassCornerRadiusDp,
                    blurRadiusDp = userSettings.liquidGlassBlurRadiusDp,
                    refractionStrength = userSettings.liquidGlassRefractionStrength,
                    edgeFalloff = userSettings.liquidGlassEdgeFalloff,
                    lensZoom = userSettings.liquidGlassLensZoom,
                    refractionCurve = userSettings.liquidGlassRefractionCurve,
                    chromaticDispersion = userSettings.liquidGlassChromaticDispersion,
                    specularStrength = userSettings.liquidGlassSpecularStrength,
                    tintAlpha = userSettings.liquidGlassTintAlpha,
                    accentGlowAlpha = userSettings.liquidGlassAccentGlowAlpha
                )
            ) {
                val activeGlassColors = LiquidGlassTheme.colors
                val useLightSystemBarIcons = activeGlassColors.bgStart.luminance() >= 0.5f
                val solidStatusBarColor = if (useLightSystemBarIcons) Color.White else Color.Black
                val view = LocalView.current

                if (!view.isInEditMode) {
                    LaunchedEffect(useLightSystemBarIcons) {
                        enableEdgeToEdge(
                            statusBarStyle = if (useLightSystemBarIcons) {
                                SystemBarStyle.light(AndroidColor.WHITE, AndroidColor.BLACK)
                            } else {
                                SystemBarStyle.dark(AndroidColor.BLACK)
                            },
                            navigationBarStyle = if (useLightSystemBarIcons) {
                                SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                            } else {
                                SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                            }
                        )
                        val controller = WindowCompat.getInsetsController(window, view)
                        if (controller.isAppearanceLightStatusBars != useLightSystemBarIcons) {
                            controller.isAppearanceLightStatusBars = useLightSystemBarIcons
                        }
                        if (controller.isAppearanceLightNavigationBars != useLightSystemBarIcons) {
                            controller.isAppearanceLightNavigationBars = useLightSystemBarIcons
                        }
                    }
                }

                Column(modifier = Modifier.fillMaxSize()) {
                    Spacer(
                        modifier = Modifier
                            .fillMaxWidth()
                            .windowInsetsTopHeight(WindowInsets.statusBars)
                            .background(solidStatusBarColor)
                    )
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .consumeWindowInsets(WindowInsets.statusBars),
                        color = Color.Transparent
                    ) {
                        MainAppScreen(
                            viewModel = viewModel,
                            launchIntent = pendingLaunchIntent,
                            onConsumeLaunchIntent = { pendingLaunchIntent = null }
                        )
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        pendingLaunchIntent = intent
    }
}


