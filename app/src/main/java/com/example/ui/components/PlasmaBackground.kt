package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.example.ui.theme.ArcanePurple
import com.example.ui.theme.DeepAmethyst
import com.example.ui.theme.ElectricOrchid
import com.example.ui.theme.EtherealAmethyst
import com.example.ui.theme.MidnightPlum
import com.example.ui.theme.NocturneVoid
import com.example.ui.theme.RoyalViolet
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class StarMote(
    val xFrac: Float,
    val yFrac: Float,
    val radiusDp: Float,
    val speed: Float,
    val phase: Float,
    val baseAlpha: Float
)

@Composable
fun PlasmaBackground(
    modifier: Modifier = Modifier,
    intensity: Float = 1f,
    showMotes: Boolean = true
) {
    val infinite = rememberInfiniteTransition(label = "plasma_field")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 18000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "plasma_phase"
    )
    val slowPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 29000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "plasma_slow"
    )

    val motes = remember {
        val rng = Random(719)
        List(34) {
            StarMote(
                xFrac = rng.nextFloat(),
                yFrac = rng.nextFloat(),
                radiusDp = 0.8f + rng.nextFloat() * 1.9f,
                speed = 0.5f + rng.nextFloat() * 1.1f,
                phase = rng.nextFloat() * (2.0 * PI).toFloat(),
                baseAlpha = 0.14f + rng.nextFloat() * 0.42f
            )
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val maxDim = maxOf(w, h)

        // Base deep dark-purple gradient
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    NocturneVoid,
                    MidnightPlum.copy(alpha = 0.92f),
                    NocturneVoid
                )
            )
        )

        // Plasma lobe 1: Deep Amethyst slow orbit
        val c1 = Offset(
            x = w * (0.28f + 0.24f * cos(phase)),
            y = h * (0.34f + 0.16f * sin(slowPhase * 2f))
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    RoyalViolet.copy(alpha = (0.58f * intensity).coerceIn(0f, 1f)),
                    DeepAmethyst.copy(alpha = (0.28f * intensity).coerceIn(0f, 1f)),
                    Color.Transparent
                ),
                center = c1,
                radius = maxDim * 0.72f
            ),
            center = c1,
            radius = maxDim * 0.72f
        )

        // Plasma lobe 2: Arcane Purple counter-orbit
        val c2 = Offset(
            x = w * (0.74f + 0.20f * sin(phase + 1.2f)),
            y = h * (0.64f + 0.18f * cos(slowPhase + 0.7f))
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    ArcanePurple.copy(alpha = (0.34f * intensity).coerceIn(0f, 1f)),
                    DeepAmethyst.copy(alpha = (0.20f * intensity).coerceIn(0f, 1f)),
                    Color.Transparent
                ),
                center = c2,
                radius = maxDim * 0.64f
            ),
            center = c2,
            radius = maxDim * 0.64f
        )

        // Plasma lobe 3: Subtle shimmering amethyst mist ribbon
        val c3 = Offset(
            x = w * (0.50f + 0.30f * cos(slowPhase * 2f + 2.4f)),
            y = h * (0.48f + 0.22f * sin(phase + 3.1f))
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    EtherealAmethyst.copy(alpha = (0.16f * intensity).coerceIn(0f, 1f)),
                    Color.Transparent
                ),
                center = c3,
                radius = maxDim * 0.50f
            ),
            center = c3,
            radius = maxDim * 0.50f
        )

        // Plasma lobe 4: Bottom velvet anchor vignette
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    NocturneVoid.copy(alpha = 0.55f),
                    Color.Transparent,
                    Color.Transparent,
                    NocturneVoid.copy(alpha = 0.78f)
                )
            )
        )

        // Subtle drifting stardust motes
        if (showMotes) {
            motes.forEach { mote ->
                val driftY = (mote.yFrac - (phase / (2.0 * PI).toFloat()) * 0.08f * mote.speed) % 1f
                val wrappedY = if (driftY < 0f) driftY + 1f else driftY
                val driftX = mote.xFrac + 0.015f * sin(slowPhase * mote.speed + mote.phase)
                val twinkle = 0.45f + 0.55f * sin(phase * 3f + mote.phase)
                val alpha = (mote.baseAlpha * twinkle * intensity).coerceIn(0f, 1f)
                drawCircle(
                    color = ElectricOrchid.copy(alpha = alpha),
                    radius = mote.radiusDp * density,
                    center = Offset(driftX * w, wrappedY * h)
                )
            }
        }
    }
}
