package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.LocalPowerSavingMode
import com.example.ui.theme.LocalReduceMotionEnabled
import com.example.viewmodel.AuthTransitionKind
import com.example.viewmodel.AuthTransitionState
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val TransitionSansFont = FontFamily(
    Font(R.font.plus_jakarta_sans, FontWeight.Normal)
)

private val TransitionArabicFont = FontFamily(
    Font(R.font.cairo, FontWeight.Normal)
)

@Composable
fun AuthTransitionLuxuryScreen(
    state: AuthTransitionState.Active,
    isArabic: Boolean,
    modifier: Modifier = Modifier
) {
    BackHandler(enabled = true) {}

    val font = if (isArabic) TransitionArabicFont else TransitionSansFont
    val isCompleted = state.isCompleted
    val isSignUp = state.kind == AuthTransitionKind.SIGN_UP
    val reduceMotion = LocalReduceMotionEnabled.current || LocalPowerSavingMode.current

    val burstAnim = remember(state.kind, state.displayName) { Animatable(0f) }

    LaunchedEffect(state.kind, state.displayName, isCompleted) {
        if (isCompleted && !reduceMotion) {
            burstAnim.snapTo(0f)
            burstAnim.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing)
            )
        }
    }

    val emblemScale by animateFloatAsState(
        targetValue = if (isCompleted) 1.08f else 0.96f,
        animationSpec = if (reduceMotion) tween(0) else spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "auth_transition_emblem_scale"
    )

    val statusLabel = remember(isSignUp, isCompleted, isArabic, state.displayName) {
        when {
            !isCompleted && isSignUp -> if (isArabic) "جاري إنشاء حسابك..." else "Creating your account..."
            !isCompleted && !isSignUp -> if (isArabic) "جاري تسجيل الدخول..." else "Signing you in..."
            isCompleted && isSignUp -> {
                val name = state.displayName.trim()
                if (name.isNotBlank()) {
                    if (isArabic) "مرحباً بك، $name" else "Welcome, $name"
                } else {
                    if (isArabic) "تم إنشاء الحساب بنجاح" else "Welcome to Vaultix"
                }
            }
            else -> {
                val name = state.displayName.trim()
                if (name.isNotBlank()) {
                    if (isArabic) "مرحباً بعودتك، $name" else "Welcome back, $name"
                } else {
                    if (isArabic) "مرحباً بعودتك" else "Welcome back"
                }
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF170B46),
                        Color(0xFF0A061C),
                        Color(0xFF05040C)
                    )
                )
            )
            .testTag("auth_transition_luxury_screen"),
        contentAlignment = Alignment.Center
    ) {
        // Subtle radial spotlight + completion micro-particles matching the video frames 00:12 - 00:13
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width * 0.5f
            val cy = size.height * 0.46f

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF5D34FF).copy(alpha = if (isCompleted) 0.24f else 0.14f),
                        Color(0xFF28107D).copy(alpha = 0.08f),
                        Color.Transparent
                    ),
                    center = Offset(cx, cy),
                    radius = size.minDimension * 0.65f
                ),
                center = Offset(cx, cy),
                radius = size.minDimension * 0.65f
            )

            if (isCompleted && burstAnim.value > 0.02f && burstAnim.value < 0.99f) {
                val t = burstAnim.value
                val alpha = (1f - t).coerceIn(0f, 1f)
                val baseRadius = 44.dp.toPx()
                val spreadRadius = 76.dp.toPx()
                for (i in 0 until 8) {
                    val angle = (i * 45.0) * (PI / 180.0)
                    val dist = baseRadius + spreadRadius * t
                    val px = cx + (cos(angle) * dist).toFloat()
                    val py = cy + (sin(angle) * dist).toFloat()
                    drawCircle(
                        color = if (i % 2 == 0) Color(0xFFB79BFF).copy(alpha = alpha) else Color.White.copy(alpha = alpha * 0.85f),
                        radius = (3.dp.toPx()) * (1f - t * 0.5f),
                        center = Offset(px, py)
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .graphicsLayer {
                        scaleX = emblemScale
                        scaleY = emblemScale
                    },
                contentAlignment = Alignment.Center
            ) {
                AuraGeometricMark(modifier = Modifier.size(46.dp))
            }

            Spacer(modifier = Modifier.height(22.dp))

            AnimatedContent(
                targetState = statusLabel,
                transitionSpec = {
                    if (reduceMotion) {
                        fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                    } else {
                        (fadeIn(tween(260)) + slideInVertically(tween(280, easing = FastOutSlowInEasing)) { it / 4 } +
                            scaleIn(initialScale = 0.96f, animationSpec = tween(260)))
                            .togetherWith(
                                fadeOut(tween(180)) + slideOutVertically(tween(180)) { -it / 5 } +
                                    scaleOut(targetScale = 0.97f, animationSpec = tween(180))
                            )
                    }
                },
                label = "auth_transition_status"
            ) { labelText ->
                Text(
                    text = labelText,
                    color = Color.White,
                    fontFamily = font,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("auth_transition_title")
                )
            }
        }
    }
}
