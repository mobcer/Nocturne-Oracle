package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.model.OracleStrings
import com.example.ui.components.PlasmaBackground
import com.example.ui.theme.DeepAmethyst
import com.example.ui.theme.ElectricOrchid
import com.example.ui.theme.EtherealAmethyst
import com.example.ui.theme.MistLavender
import com.example.ui.theme.RoyalViolet

/**
 * Main menu screen:
 * Very dark purple + undulating dark-purple plasma gradient with a single centered START button.
 */
@Composable
fun PlasmaMenuScreen(
    strings: OracleStrings,
    onStartClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    val infinite = rememberInfiniteTransition(label = "menu_aura")
    val pulse by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "start_pulse"
    )

    Box(modifier = modifier.fillMaxSize()) {
        PlasmaBackground(intensity = 1.05f, showMotes = true)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Subtle mystical title floating softly above center
            Text(
                text = strings.appTitle,
                style = MaterialTheme.typography.headlineLarge.copy(
                    shadow = Shadow(
                        color = EtherealAmethyst.copy(alpha = 0.55f),
                        offset = Offset.Zero,
                        blurRadius = 26f
                    )
                ),
                color = ElectricOrchid.copy(alpha = 0.90f),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = strings.subtitle,
                style = MaterialTheme.typography.bodyLarge,
                color = MistLavender.copy(alpha = 0.56f),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(52.dp))

            // Single luminous centered START button with breathing aura
            Box(contentAlignment = Alignment.Center) {
                // Soft ambient radial halo behind button
                Box(
                    modifier = Modifier
                        .widthIn(min = 240.dp)
                        .height(92.dp)
                        .graphicsLayer {
                            val s = 0.96f + 0.14f * pulse
                            scaleX = s
                            scaleY = s
                            alpha = 0.35f + 0.30f * pulse
                        }
                        .background(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    EtherealAmethyst.copy(alpha = 0.65f),
                                    Color.Transparent
                                )
                            ),
                            shape = RoundedCornerShape(48.dp)
                        )
                )

                val interaction = remember { MutableInteractionSource() }
                Surface(
                    shape = RoundedCornerShape(40.dp),
                    color = Color.Transparent,
                    border = BorderStroke(
                        width = 1.5.dp,
                        brush = Brush.linearGradient(
                            colors = listOf(
                                ElectricOrchid.copy(alpha = 0.85f),
                                EtherealAmethyst.copy(alpha = 0.45f + 0.3f * pulse),
                                ElectricOrchid.copy(alpha = 0.85f)
                            )
                        )
                    ),
                    modifier = Modifier
                        .widthIn(min = 216.dp)
                        .height(64.dp)
                        .shadow(
                            elevation = (14 + (10 * pulse)).dp,
                            shape = RoundedCornerShape(40.dp),
                            ambientColor = EtherealAmethyst,
                            spotColor = EtherealAmethyst
                        )
                        .testTag("start_button")
                        .clickable(
                            interactionSource = interaction,
                            indication = ripple(color = ElectricOrchid),
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                onStartClicked()
                            }
                        )
                ) {
                    Box(
                        modifier = Modifier
                            .background(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(
                                        DeepAmethyst.copy(alpha = 0.90f),
                                        RoyalViolet.copy(alpha = 0.82f),
                                        DeepAmethyst.copy(alpha = 0.90f)
                                    )
                                )
                            )
                            .padding(horizontal = 42.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = strings.startButton,
                            style = MaterialTheme.typography.titleLarge.copy(
                                shadow = Shadow(
                                    color = EtherealAmethyst.copy(alpha = 0.7f),
                                    offset = Offset.Zero,
                                    blurRadius = 16f
                                )
                            ),
                            color = MistLavender,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}
