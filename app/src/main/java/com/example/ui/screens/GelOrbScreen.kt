package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.model.OracleStrings
import com.example.model.OrbImpulse
import com.example.ui.components.PlasmaBackground
import com.example.ui.theme.ArcanePurple
import com.example.ui.theme.DeepAmethyst
import com.example.ui.theme.ElectricOrchid
import com.example.ui.theme.EtherealAmethyst
import com.example.ui.theme.GelCoreDark
import com.example.ui.theme.GelRimGlow
import com.example.ui.theme.MistLavender
import com.example.ui.theme.RoyalViolet
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class SmokePuff(
    val seedAngle: Float,
    val radiusFactor: Float,
    val speed: Float,
    val drift: Float,
    val phaseOffset: Float
)

private data class HoverLight(
    val orbitX: Float,
    val orbitY: Float,
    val speedX: Float,
    val speedY: Float,
    val phase: Float,
    val sizeDp: Float
)

private data class MistShard(
    val angle: Float,
    val distance: Float,
    val sizeDp: Float,
    val alpha: Float
)

private data class CrackBranch(
    val points: List<Offset>, // normalized around (0,0) radius 1
    val threshold: Float
)

/**
 * Interactive smoking, mysterious gelatinous object with SHAKE ME inside the gel,
 * tiny omni-bright purple hovering lights, tactile accelerometer & press-and-hold response,
 * and multi-phase Ripple -> Crack -> Vanish shatter animation.
 */
@Composable
fun GelOrbScreen(
    strings: OracleStrings,
    shakeProgress: Float,
    isHolding: Boolean,
    orbImpulse: OrbImpulse,
    revealPhase: Float, // 0f while idle/charging; 0..1 during Revealing
    isRevealing: Boolean,
    onHoldChanged: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current

    val infinite = rememberInfiniteTransition(label = "gel_orb_loop")
    val timePhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 8200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "gel_time"
    )
    val smokePhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "smoke_time"
    )
    val lightPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "hover_lights"
    )

    // Spring-damped wobble driven by real phone shake or press-and-hold jitter
    val wobbleX = remember { Animatable(0f) }
    val wobbleY = remember { Animatable(0f) }

    LaunchedEffect(orbImpulse.seq) {
        if (orbImpulse.seq == 0L) return@LaunchedEffect
        launch {
            wobbleX.snapTo(orbImpulse.x.coerceIn(-1.2f, 1.2f))
            wobbleX.animateTo(0f, spring(dampingRatio = 0.28f, stiffness = 260f))
        }
        launch {
            wobbleY.snapTo(orbImpulse.y.coerceIn(-1.2f, 1.2f))
            wobbleY.animateTo(0f, spring(dampingRatio = 0.28f, stiffness = 260f))
        }
    }

    // Subtle haptic heartbeat while charging via hold or shake
    LaunchedEffect(isHolding, shakeProgress > 0.25f) {
        if (isHolding) {
            while (true) {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                delay(150L)
            }
        }
    }

    // Crisp impact burst when orb cracks
    LaunchedEffect(isRevealing) {
        if (isRevealing) {
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }

    val smokePuffs = remember {
        val rng = Random(303)
        List(18) { i ->
            SmokePuff(
                seedAngle = -PI.toFloat() * 0.85f + (i / 17f) * PI.toFloat() * 0.7f,
                radiusFactor = 0.30f + rng.nextFloat() * 0.36f,
                speed = 0.7f + rng.nextFloat() * 0.8f,
                drift = (rng.nextFloat() - 0.5f) * 0.42f,
                phaseOffset = rng.nextFloat()
            )
        }
    }

    val hoverLights = remember {
        val rng = Random(811)
        List(14) {
            HoverLight(
                orbitX = 0.16f + rng.nextFloat() * 0.42f,
                orbitY = 0.12f + rng.nextFloat() * 0.28f,
                speedX = (if (rng.nextBoolean()) 1f else -1f) * (0.8f + rng.nextFloat() * 1.4f),
                speedY = (if (rng.nextBoolean()) 1f else -1f) * (0.9f + rng.nextFloat() * 1.5f),
                phase = rng.nextFloat() * (2.0 * PI).toFloat(),
                sizeDp = 1.6f + rng.nextFloat() * 2.5f
            )
        }
    }

    val crackBranches = remember {
        val rng = Random(419)
        List(9) { idx ->
            val baseAngle = (idx / 9f) * (2.0 * PI).toFloat() + (rng.nextFloat() - 0.5f) * 0.35f
            val pts = mutableListOf<Offset>()
            var r = 0.04f
            var a = baseAngle
            pts.add(Offset(cos(a) * r, sin(a) * r))
            repeat(5) {
                r += 0.18f + rng.nextFloat() * 0.07f
                a += (rng.nextFloat() - 0.5f) * 0.42f
                pts.add(Offset(cos(a) * r.coerceAtMost(0.98f), sin(a) * r.coerceAtMost(0.98f)))
            }
            CrackBranch(points = pts, threshold = 0.28f + idx * 0.032f)
        }
    }

    val mistShards = remember {
        val rng = Random(991)
        List(36) {
            MistShard(
                angle = rng.nextFloat() * (2.0 * PI).toFloat(),
                distance = 0.45f + rng.nextFloat() * 1.15f,
                sizeDp = 2.0f + rng.nextFloat() * 5.2f,
                alpha = 0.4f + rng.nextFloat() * 0.55f
            )
        }
    }

    // Derived animation alphas across Ripple (0..0.34) -> Crack (0.32..0.74) -> Vanish (0.68..1.0)
    val rippleStrength = if (isRevealing) {
        (revealPhase / 0.36f).coerceIn(0f, 1f)
    } else {
        shakeProgress * 0.25f
    }
    val crackProgress = if (isRevealing) {
        ((revealPhase - 0.26f) / 0.46f).coerceIn(0f, 1f)
    } else {
        ((shakeProgress - 0.65f) / 0.35f).coerceIn(0f, 0.35f)
    }
    val vanishProgress = if (isRevealing) {
        ((revealPhase - 0.64f) / 0.36f).coerceIn(0f, 1f)
    } else {
        0f
    }
    val orbAlpha = (1f - vanishProgress).coerceIn(0f, 1f)

    Box(modifier = modifier.fillMaxSize()) {
        PlasmaBackground(
            intensity = 0.85f + shakeProgress * 0.35f,
            showMotes = true
        )

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            val orbSize = minOf(maxWidth * 0.82f, maxHeight * 0.48f, 320.dp)

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Interactive Orb Container
                Box(
                    modifier = Modifier
                        .size(orbSize)
                        .testTag("shake_orb_target")
                        .semantics { contentDescription = strings.orbDescription }
                        .pointerInput(isRevealing) {
                            if (isRevealing) return@pointerInput
                            detectTapGestures(
                                onPress = {
                                    onHoldChanged(true)
                                    try {
                                        awaitRelease()
                                    } finally {
                                        onHoldChanged(false)
                                    }
                                }
                            )
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val cx = size.width * 0.5f
                        val cy = size.height * 0.5f
                        val baseR = minOf(size.width, size.height) * 0.35f

                        // 1. Rising translucent purple smoke plumes surrounding and lifting off the gel
                        drawSmokePlumes(
                            cx = cx,
                            cy = cy,
                            baseR = baseR,
                            smokePuffs = smokePuffs,
                            smokePhase = smokePhase,
                            energy = shakeProgress + vanishProgress * 0.8f,
                            alphaScale = 1f - vanishProgress * 0.4f
                        )

                        // 2. Ambient outer glow halo pulsing with shake charge
                        val glowRadius = baseR * (1.55f + 0.25f * shakeProgress + 0.4f * vanishProgress)
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    EtherealAmethyst.copy(alpha = (0.34f + 0.28f * shakeProgress) * orbAlpha),
                                    ArcanePurple.copy(alpha = 0.16f * orbAlpha),
                                    Color.Transparent
                                ),
                                center = Offset(cx, cy),
                                radius = glowRadius
                            ),
                            center = Offset(cx, cy),
                            radius = glowRadius
                        )

                        // 3. Concentric shockwave ripples during reveal / high charge
                        if (rippleStrength > 0.02f) {
                            repeat(3) { ring ->
                                val ringOffset = ((rippleStrength + ring * 0.28f) % 1.1f)
                                val rRadius = baseR * (0.72f + ringOffset * 0.95f)
                                val rAlpha = ((1f - ringOffset / 1.1f).coerceIn(0f, 1f)) *
                                    (if (isRevealing) 0.72f else 0.30f) * orbAlpha
                                drawCircle(
                                    color = ElectricOrchid.copy(alpha = rAlpha),
                                    radius = rRadius,
                                    center = Offset(cx, cy),
                                    style = Stroke(width = (3.0f - ring * 0.7f).coerceAtLeast(1f) * density)
                                )
                            }
                        }

                        // 4. Organic gelatinous soft-body orb
                        if (orbAlpha > 0.01f) {
                            val wobbleAmp = baseR * (0.045f + 0.045f * shakeProgress + 0.06f * crackProgress)
                            val shiftX = wobbleX.value * baseR * 0.14f
                            val shiftY = wobbleY.value * baseR * 0.14f
                            val orbCenter = Offset(cx + shiftX, cy + shiftY)
                            val scaleExpand = 1f + shakeProgress * 0.05f + vanishProgress * 0.28f

                            val gelPath = buildGelPath(
                                center = orbCenter,
                                radius = baseR * scaleExpand,
                                wobbleAmp = wobbleAmp,
                                phase = timePhase + shakeProgress * 2.5f,
                                impulseX = wobbleX.value,
                                impulseY = wobbleY.value
                            )

                            // Translucent deep gel body fill
                            drawPath(
                                path = gelPath,
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        RoyalViolet.copy(alpha = (0.72f + 0.16f * shakeProgress) * orbAlpha),
                                        DeepAmethyst.copy(alpha = 0.86f * orbAlpha),
                                        GelCoreDark.copy(alpha = 0.92f * orbAlpha)
                                    ),
                                    center = Offset(
                                        orbCenter.x - baseR * 0.16f,
                                        orbCenter.y - baseR * 0.20f
                                    ),
                                    radius = baseR * 1.25f * scaleExpand
                                )
                            )

                            // Subsurface luminous core bloom
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        EtherealAmethyst.copy(alpha = (0.34f + 0.34f * shakeProgress) * orbAlpha),
                                        Color.Transparent
                                    ),
                                    center = orbCenter,
                                    radius = baseR * 0.78f * scaleExpand
                                ),
                                center = orbCenter,
                                radius = baseR * 0.78f * scaleExpand
                            )

                            // Translucent outer gelatinous membrane sheen
                            drawPath(
                                path = gelPath,
                                brush = Brush.linearGradient(
                                    colors = listOf(
                                        ElectricOrchid.copy(alpha = 0.78f * orbAlpha),
                                        GelRimGlow.copy(alpha = 0.32f * orbAlpha),
                                        EtherealAmethyst.copy(alpha = 0.68f * orbAlpha)
                                    ),
                                    start = Offset(orbCenter.x - baseR, orbCenter.y - baseR),
                                    end = Offset(orbCenter.x + baseR, orbCenter.y + baseR)
                                ),
                                style = Stroke(width = 2.6f * density)
                            )

                            // Specular glossy crescent reflection top-left
                            val glossPath = Path().apply {
                                val gx = orbCenter.x - baseR * 0.42f * scaleExpand
                                val gy = orbCenter.y - baseR * 0.34f * scaleExpand
                                moveTo(gx, gy + baseR * 0.26f)
                                quadraticTo(
                                    orbCenter.x - baseR * 0.36f * scaleExpand,
                                    orbCenter.y - baseR * 0.56f * scaleExpand,
                                    orbCenter.x + baseR * 0.04f * scaleExpand,
                                    orbCenter.y - baseR * 0.62f * scaleExpand
                                )
                            }
                            drawPath(
                                path = glossPath,
                                color = MistLavender.copy(alpha = 0.44f * orbAlpha),
                                style = Stroke(width = 5.5f * density, cap = StrokeCap.Round)
                            )

                            // Subtle radial charge arc ring hugging the rim
                            if (shakeProgress > 0.04f && !isRevealing) {
                                drawCircle(
                                    color = ElectricOrchid.copy(alpha = 0.35f * shakeProgress),
                                    radius = baseR * 1.12f,
                                    center = orbCenter,
                                    style = Stroke(width = (1.5f + 2.5f * shakeProgress) * density)
                                )
                            }

                            // 5. Jagged glowing electric-orchid cracks branching out
                            if (crackProgress > 0.01f) {
                                drawCracks(
                                    center = orbCenter,
                                    radius = baseR * scaleExpand,
                                    branches = crackBranches,
                                    progress = crackProgress,
                                    alpha = orbAlpha
                                )
                            }
                        }

                        // 6. Vanishing luminous mist shards expanding outward
                        if (vanishProgress > 0.02f) {
                            mistShards.forEach { shard ->
                                val dist = baseR * (0.25f + shard.distance * vanishProgress * 1.45f)
                                val sx = cx + cos(shard.angle) * dist
                                val sy = cy + sin(shard.angle) * dist
                                val sAlpha = shard.alpha * (1f - vanishProgress).coerceIn(0f, 1f)
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        colors = listOf(
                                            ElectricOrchid.copy(alpha = sAlpha),
                                            EtherealAmethyst.copy(alpha = sAlpha * 0.45f),
                                            Color.Transparent
                                        ),
                                        center = Offset(sx, sy),
                                        radius = shard.sizeDp * density * 2.2f
                                    ),
                                    center = Offset(sx, sy),
                                    radius = shard.sizeDp * density * 2.2f
                                )
                            }
                        }
                    }

                    // SHAKE ME text floating inside the gel + hovering omni-bright purple lights over it
                    Text(
                        text = strings.shakeMe,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            shadow = Shadow(
                                color = EtherealAmethyst.copy(alpha = 0.90f),
                                offset = Offset.Zero,
                                blurRadius = 22f
                            )
                        ),
                        color = MistLavender.copy(alpha = orbAlpha * (0.90f + 0.10f * shakeProgress)),
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .padding(horizontal = 36.dp)
                            .graphicsLayer {
                                translationX = wobbleX.value * 14f
                                translationY = wobbleY.value * 14f
                                val sc = 1f + shakeProgress * 0.08f + vanishProgress * 0.18f
                                scaleX = sc
                                scaleY = sc
                                alpha = orbAlpha
                            }
                    )

                    // Tiny omni-bright purple lights hovering in front of/around the SHAKE ME text inside the gel
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        if (orbAlpha <= 0.02f) return@Canvas
                        val cx = size.width * 0.5f + wobbleX.value * size.width * 0.04f
                        val cy = size.height * 0.5f + wobbleY.value * size.height * 0.04f
                        val baseR = minOf(size.width, size.height) * 0.34f
                        val excitement = 1f + shakeProgress * 1.4f

                        hoverLights.forEach { light ->
                            val lx = cx + cos(lightPhase * light.speedX + light.phase) * baseR * light.orbitX * (1f + shakeProgress * 0.25f)
                            val ly = cy + sin(lightPhase * light.speedY + light.phase * 1.3f) * baseR * light.orbitY * (1f + shakeProgress * 0.25f)
                            val twinkle = 0.55f + 0.45f * sin(lightPhase * 3.2f * excitement + light.phase)
                            val r = light.sizeDp * density * (0.85f + 0.45f * shakeProgress)
                            val alpha = (twinkle * orbAlpha).coerceIn(0f, 1f)

                            // Soft omni purple halo
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        ElectricOrchid.copy(alpha = 0.95f * alpha),
                                        EtherealAmethyst.copy(alpha = 0.55f * alpha),
                                        Color.Transparent
                                    ),
                                    center = Offset(lx, ly),
                                    radius = r * 4.2f
                                ),
                                center = Offset(lx, ly),
                                radius = r * 4.2f
                            )
                            // Bright core pinpoint
                            drawCircle(
                                color = Color.White.copy(alpha = 0.92f * alpha),
                                radius = r * 0.85f,
                                center = Offset(lx, ly)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))

                // Subtle hint beneath the orb
                Text(
                    text = strings.holdHint,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MistLavender.copy(alpha = 0.52f * orbAlpha),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 24.dp)
                )
            }
        }
    }
}

private fun buildGelPath(
    center: Offset,
    radius: Float,
    wobbleAmp: Float,
    phase: Float,
    impulseX: Float,
    impulseY: Float
): Path {
    val count = 28
    val points = Array(count) { i ->
        val angle = (i.toFloat() / count) * (2.0 * PI).toFloat()
        val harmonic1 = sin(angle * 3f + phase) * wobbleAmp * 0.65f
        val harmonic2 = cos(angle * 5f - phase * 1.4f) * wobbleAmp * 0.35f
        val harmonic3 = sin(angle * 2f + phase * 0.8f) * wobbleAmp * 0.45f
        val stretch = (cos(angle) * impulseX + sin(angle) * impulseY) * radius * 0.085f
        val r = radius + harmonic1 + harmonic2 + harmonic3 + stretch
        Offset(center.x + cos(angle) * r, center.y + sin(angle) * r)
    }

    val path = Path()
    for (i in 0 until count) {
        val prev = points[(i - 1 + count) % count]
        val curr = points[i]
        val mid = Offset((prev.x + curr.x) * 0.5f, (prev.y + curr.y) * 0.5f)
        if (i == 0) {
            val last = points[count - 1]
            path.moveTo((last.x + curr.x) * 0.5f, (last.y + curr.y) * 0.5f)
        } else {
            path.quadraticTo(prev.x, prev.y, mid.x, mid.y)
        }
    }
    val last = points[count - 1]
    val first = points[0]
    path.quadraticTo(last.x, last.y, (last.x + first.x) * 0.5f, (last.y + first.y) * 0.5f)
    path.close()
    return path
}

private fun DrawScope.drawSmokePlumes(
    cx: Float,
    cy: Float,
    baseR: Float,
    smokePuffs: List<SmokePuff>,
    smokePhase: Float,
    energy: Float,
    alphaScale: Float
) {
    smokePuffs.forEach { puff ->
        val p = (smokePhase * puff.speed + puff.phaseOffset) % 1f
        val rise = baseR * (0.35f + p * (1.25f + energy * 0.45f))
        val spreadX = cos(puff.seedAngle) * baseR * (0.48f + p * 0.35f) +
            sin(p * 2f * PI.toFloat() + puff.phaseOffset * 5f) * baseR * puff.drift
        val sx = cx + spreadX
        val sy = cy - baseR * 0.25f - rise * 0.85f
        val puffRadius = baseR * (puff.radiusFactor + p * 0.34f)
        val envAlpha = sin(p * PI.toFloat()).coerceIn(0f, 1f)
        val alpha = envAlpha * (0.20f + 0.14f * energy) * alphaScale

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    EtherealAmethyst.copy(alpha = alpha * 0.72f),
                    RoyalViolet.copy(alpha = alpha * 0.48f),
                    Color.Transparent
                ),
                center = Offset(sx, sy),
                radius = puffRadius
            ),
            center = Offset(sx, sy),
            radius = puffRadius
        )
    }
}

private fun DrawScope.drawCracks(
    center: Offset,
    radius: Float,
    branches: List<CrackBranch>,
    progress: Float,
    alpha: Float
) {
    branches.forEach { branch ->
        val local = ((progress - branch.threshold * 0.4f) / 0.55f).coerceIn(0f, 1f)
        if (local <= 0.02f) return@forEach
        val maxSeg = ((branch.points.size - 1) * local).toInt().coerceAtLeast(1)
        val path = Path().apply {
            val p0 = branch.points[0]
            moveTo(center.x + p0.x * radius, center.y + p0.y * radius)
            for (i in 1..maxSeg) {
                val p = branch.points[i]
                lineTo(center.x + p.x * radius, center.y + p.y * radius)
            }
        }
        // Wide soft glow behind crack
        drawPath(
            path = path,
            color = EtherealAmethyst.copy(alpha = 0.68f * alpha * local),
            style = Stroke(width = 6.5f * density, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        // Bright sharp crystal fracture line
        drawPath(
            path = path,
            color = MistLavender.copy(alpha = 0.95f * alpha * local),
            style = Stroke(width = 1.9f * density, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}
