package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppLanguage
import com.example.model.OracleEntry
import com.example.model.OracleStrings
import com.example.ui.theme.DeepAmethyst
import com.example.ui.theme.ElectricOrchid
import com.example.ui.theme.EtherealAmethyst
import com.example.ui.theme.MidnightPlum
import com.example.ui.theme.MistLavender
import com.example.ui.theme.NocturneVoid
import com.example.ui.theme.RoyalViolet
import com.example.ui.theme.VelvetShadow

/**
 * Spotlight Answer Reveal Screen:
 * Overhead volumetric spotlight cone illuminating a large floating answer with an outer violet glow,
 * casting a soft grounded elliptical shadow beneath so it feels suspended above a surface.
 * REPEAT fades in slowly near the bottom after a dramatic pause.
 */
@Composable
fun AnswerRevealScreen(
    language: AppLanguage,
    strings: OracleStrings,
    answer: OracleEntry?,
    repeatVisible: Boolean,
    onRepeatClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    val infinite = rememberInfiniteTransition(label = "answer_levitate")
    val floatOffset by infinite.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "levitate_y"
    )
    val glowPulse by infinite.animateFloat(
        initialValue = 0.72f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "answer_glow_pulse"
    )

    val answerText = answer?.textFor(language).orEmpty()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(NocturneVoid)
    ) {
        // Volumetric overhead spotlight beam + velvet stage floor + floating shadow underneath text
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w * 0.5f

            // Subtle dark plum backdrop gradient
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        NocturneVoid,
                        MidnightPlum.copy(alpha = 0.72f),
                        VelvetShadow
                    )
                )
            )

            // Soft volumetric spotlight cone descending from top-center
            val conePath = Path().apply {
                moveTo(cx - w * 0.08f, 0f)
                lineTo(cx + w * 0.08f, 0f)
                lineTo(cx + w * 0.56f, h * 0.66f)
                lineTo(cx - w * 0.56f, h * 0.66f)
                close()
            }
            drawPath(
                path = conePath,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        ElectricOrchid.copy(alpha = 0.24f * glowPulse),
                        EtherealAmethyst.copy(alpha = 0.14f * glowPulse),
                        RoyalViolet.copy(alpha = 0.08f),
                        Color.Transparent
                    ),
                    startY = 0f,
                    endY = h * 0.68f
                )
            )

            // Bright overhead lamp core kiss
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        MistLavender.copy(alpha = 0.30f * glowPulse),
                        EtherealAmethyst.copy(alpha = 0.14f),
                        Color.Transparent
                    ),
                    center = Offset(cx, 0f),
                    radius = w * 0.36f
                ),
                center = Offset(cx, 0f),
                radius = w * 0.36f
            )

            // Illuminated implied floor stage pool beneath the floating answer
            val floorY = h * 0.61f
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(
                        RoyalViolet.copy(alpha = 0.42f * glowPulse),
                        DeepAmethyst.copy(alpha = 0.22f),
                        Color.Transparent
                    ),
                    center = Offset(cx, floorY),
                    radius = w * 0.48f
                ),
                topLeft = Offset(cx - w * 0.46f, floorY - h * 0.065f),
                size = Size(w * 0.92f, h * 0.13f)
            )

            // Soft grounded shadow right beneath the floating answer (shrinks slightly as text floats up)
            val shadowScale = 1f - (floatOffset / 60f)
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(
                        VelvetShadow.copy(alpha = 0.92f),
                        Color(0xFF040008).copy(alpha = 0.56f),
                        Color.Transparent
                    ),
                    center = Offset(cx, floorY - h * 0.008f),
                    radius = w * 0.30f * shadowScale
                ),
                topLeft = Offset(cx - w * 0.30f * shadowScale, floorY - h * 0.030f),
                size = Size(w * 0.60f * shadowScale, h * 0.052f)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(modifier = Modifier.height(72.dp))

            // Centered floating answer under spotlight with outer violet glow
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
                    .graphicsLayer {
                        translationY = floatOffset * density
                    },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = strings.answerHeader,
                    style = MaterialTheme.typography.labelMedium,
                    color = ElectricOrchid.copy(alpha = 0.64f),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(18.dp))

                Box(contentAlignment = Alignment.Center) {
                    // Wide ambient outer violet glow halo behind answer text
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.92f)
                            .height(140.dp)
                            .background(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        EtherealAmethyst.copy(alpha = 0.24f * glowPulse),
                                        Color.Transparent
                                    )
                                )
                            )
                    )

                    Text(
                        text = answerText,
                        style = MaterialTheme.typography.displayMedium.copy(
                            fontSize = if (language == AppLanguage.FA) 30.sp else 34.sp,
                            lineHeight = if (language == AppLanguage.FA) 48.sp else 44.sp,
                            shadow = Shadow(
                                color = EtherealAmethyst.copy(alpha = 0.92f * glowPulse),
                                offset = Offset.Zero,
                                blurRadius = 28f
                            )
                        ),
                        color = MistLavender,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .padding(horizontal = 12.dp)
                            .testTag("revealed_answer_text")
                    )
                }
            }

            // Bottom REPEAT button fading in slowly beneath the screen
            Box(
                modifier = Modifier
                    .padding(bottom = 36.dp)
                    .height(64.dp),
                contentAlignment = Alignment.Center
            ) {
                androidx.compose.animation.AnimatedVisibility(
                    visible = repeatVisible,
                    enter = fadeIn(animationSpec = tween(durationMillis = 1100, easing = FastOutSlowInEasing)) +
                        slideInVertically(
                            initialOffsetY = { it / 3 },
                            animationSpec = tween(durationMillis = 1100, easing = FastOutSlowInEasing)
                        ),
                    exit = fadeOut(animationSpec = tween(durationMillis = 320))
                ) {
                    val interaction = remember { MutableInteractionSource() }
                    Surface(
                        shape = RoundedCornerShape(32.dp),
                        color = Color.Transparent,
                        border = BorderStroke(
                            1.2.dp,
                            ElectricOrchid.copy(alpha = 0.65f)
                        ),
                        modifier = Modifier
                            .widthIn(min = 188.dp)
                            .height(54.dp)
                            .testTag("repeat_button")
                            .clickable(
                                interactionSource = interaction,
                                indication = ripple(color = ElectricOrchid),
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onRepeatClicked()
                                }
                            )
                    ) {
                        Box(
                            modifier = Modifier
                                .background(
                                    brush = Brush.horizontalGradient(
                                        colors = listOf(
                                            DeepAmethyst.copy(alpha = 0.78f),
                                            RoyalViolet.copy(alpha = 0.68f),
                                            DeepAmethyst.copy(alpha = 0.78f)
                                        )
                                    )
                                )
                                .padding(horizontal = 34.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = strings.repeatButton,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    shadow = Shadow(
                                        color = EtherealAmethyst.copy(alpha = 0.65f),
                                        offset = Offset.Zero,
                                        blurRadius = 14f
                                    )
                                ),
                                color = MistLavender
                            )
                        }
                    }
                }
            }
        }
    }
}
