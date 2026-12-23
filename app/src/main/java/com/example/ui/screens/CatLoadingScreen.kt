package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.res.stringResource
import com.example.R
import com.example.ui.theme.CatBlack
import com.example.ui.theme.CatEyeAmber
import com.example.ui.theme.CatEyeGold
import com.example.ui.theme.CatRimHighlight
import com.example.ui.theme.EtherealAmethyst
import com.example.ui.theme.NocturneVoid
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Loading screen:
 * Solid dark purple void where a sleek vector black cat walks from the left side
 * to the exact center, sits down smoothly, turns to face the player, and gazes directly
 * with glowing amber-yellow eyes (including one calm blink) before revealing the Menu.
 */
@Composable
fun CatLoadingScreen(
    onEyesGlow: () -> Unit,
    onLoadingComplete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val walkProgress = remember { Animatable(0f) }   // 0..1 walking left -> center
    val sitBlend = remember { Animatable(0f) }       // 0 = side walk, 1 = seated front gaze
    val eyeGlow = remember { Animatable(0f) }        // 0..1 glowing yellow eyes fade-in
    val blink = remember { Animatable(0f) }          // 0 = open, 1 = closed
    val catCd = stringResource(R.string.cd_cat_loading)

    LaunchedEffect(Unit) {
        // 1. Walk gracefully from left edge to center (~1.9s)
        walkProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1900, easing = FastOutSlowInEasing)
        )
        // 2. Smoothly sit and turn to face the player (~0.55s)
        sitBlend.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 550, easing = FastOutSlowInEasing)
        )
        // 3. Ignite glowing yellow eyes + soft nocturnal chime
        onEyesGlow()
        eyeGlow.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 500, easing = LinearEasing)
        )
        // 4. Calm piercing stare + one realistic blink
        delay(520L)
        blink.animateTo(1f, tween(durationMillis = 95))
        blink.animateTo(0f, tween(durationMillis = 150))
        delay(560L)
        onLoadingComplete()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(NocturneVoid)
            .semantics { contentDescription = catCd }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val floorY = h * 0.62f
            val unit = minOf(w, h) * 0.24f

            // Subtle dark-purple ground sheen right under center so the black cat silhouette reads clearly
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(
                        CatRimHighlight.copy(alpha = 0.68f),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.5f, floorY + unit * 0.14f),
                    radius = unit * 1.9f
                ),
                topLeft = Offset(w * 0.5f - unit * 1.6f, floorY - unit * 0.25f),
                size = Size(unit * 3.2f, unit * 0.8f)
            )

            // Subtle amethyst backlight halo behind center silhouette
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        EtherealAmethyst.copy(alpha = 0.12f * (0.4f + 0.6f * sitBlend.value)),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.5f, floorY - unit * 0.55f),
                    radius = unit * 1.55f
                ),
                center = Offset(w * 0.5f, floorY - unit * 0.55f),
                radius = unit * 1.55f
            )

            val catX = w * (-0.18f + 0.68f * walkProgress.value)
            val walkAlpha = (1f - sitBlend.value).coerceIn(0f, 1f)
            val sitAlpha = sitBlend.value.coerceIn(0f, 1f)

            if (walkAlpha > 0.01f) {
                drawWalkingBlackCat(
                    centerX = catX,
                    floorY = floorY,
                    unit = unit,
                    stridePhase = walkProgress.value * 5.2f * PI.toFloat(),
                    alpha = walkAlpha
                )
            }

            if (sitAlpha > 0.01f) {
                drawSeatedBlackCatFacingPlayer(
                    centerX = w * 0.5f,
                    floorY = floorY,
                    unit = unit,
                    alpha = sitAlpha,
                    eyeGlow = eyeGlow.value,
                    blink = blink.value
                )
            }
        }
    }
}

private fun DrawScope.drawWalkingBlackCat(
    centerX: Float,
    floorY: Float,
    unit: Float,
    stridePhase: Float,
    alpha: Float
) {
    val bodyColor = CatBlack.copy(alpha = alpha)
    val rimColor = CatRimHighlight.copy(alpha = alpha * 0.85f)
    val bob = sin(stridePhase * 2f) * unit * 0.03f
    val bodyY = floorY - unit * 0.48f + bob

    // Soft ground contact shadow
    drawOval(
        color = Color(0xFF020005).copy(alpha = 0.65f * alpha),
        topLeft = Offset(centerX - unit * 0.58f, floorY - unit * 0.05f),
        size = Size(unit * 1.16f, unit * 0.14f)
    )

    // Elegant S-curve flowing tail behind the body
    val tailWag = sin(stridePhase * 0.9f) * unit * 0.12f
    val tailPath = Path().apply {
        moveTo(centerX - unit * 0.46f, bodyY - unit * 0.04f)
        cubicTo(
            centerX - unit * 0.78f, bodyY - unit * 0.14f + tailWag * 0.4f,
            centerX - unit * 0.84f, bodyY - unit * 0.56f + tailWag,
            centerX - unit * 0.64f, bodyY - unit * 0.72f + tailWag
        )
    }
    drawPath(
        path = tailPath,
        color = bodyColor,
        style = Stroke(width = unit * 0.095f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
    drawPath(
        path = tailPath,
        color = rimColor,
        style = Stroke(width = unit * 0.025f, cap = StrokeCap.Round)
    )

    // Articulated 4 legs (alternating feline gait)
    val frontSwingA = sin(stridePhase) * unit * 0.18f
    val frontSwingB = sin(stridePhase + PI.toFloat()) * unit * 0.18f
    val backSwingA = sin(stridePhase + PI.toFloat() * 0.5f) * unit * 0.19f
    val backSwingB = sin(stridePhase + PI.toFloat() * 1.5f) * unit * 0.19f

    val legStroke = Stroke(width = unit * 0.105f, cap = StrokeCap.Round)
    val backLegStroke = Stroke(width = unit * 0.12f, cap = StrokeCap.Round)

    // Rear back leg & front back leg
    drawLine(bodyColor, Offset(centerX - unit * 0.34f, bodyY + unit * 0.04f), Offset(centerX - unit * 0.36f + backSwingB, floorY - unit * 0.01f), backLegStroke.width, StrokeCap.Round)
    drawLine(bodyColor, Offset(centerX + unit * 0.30f, bodyY + unit * 0.06f), Offset(centerX + unit * 0.30f + frontSwingB, floorY - unit * 0.01f), legStroke.width, StrokeCap.Round)

    // Sleek torso capsule
    val torso = Path().apply {
        moveTo(centerX - unit * 0.50f, bodyY - unit * 0.06f)
        cubicTo(
            centerX - unit * 0.25f, bodyY - unit * 0.22f,
            centerX + unit * 0.20f, bodyY - unit * 0.20f,
            centerX + unit * 0.44f, bodyY - unit * 0.10f
        )
        cubicTo(
            centerX + unit * 0.54f, bodyY + unit * 0.02f,
            centerX + unit * 0.48f, bodyY + unit * 0.18f,
            centerX + unit * 0.26f, bodyY + unit * 0.18f
        )
        cubicTo(
            centerX - unit * 0.06f, bodyY + unit * 0.16f,
            centerX - unit * 0.32f, bodyY + unit * 0.20f,
            centerX - unit * 0.48f, bodyY + unit * 0.08f
        )
        close()
    }
    drawPath(torso, bodyColor)
    drawPath(torso, rimColor, style = Stroke(width = unit * 0.018f))

    // Foreground legs
    drawLine(bodyColor, Offset(centerX - unit * 0.28f, bodyY + unit * 0.05f), Offset(centerX - unit * 0.28f + backSwingA, floorY), backLegStroke.width, StrokeCap.Round)
    drawLine(bodyColor, Offset(centerX + unit * 0.35f, bodyY + unit * 0.06f), Offset(centerX + unit * 0.36f + frontSwingA, floorY), legStroke.width, StrokeCap.Round)

    // Raised neck & graceful side-profile head
    val headX = centerX + unit * 0.54f
    val headY = bodyY - unit * 0.32f + bob * 0.5f

    drawLine(bodyColor, Offset(centerX + unit * 0.36f, bodyY - unit * 0.06f), Offset(headX - unit * 0.05f, headY + unit * 0.08f), unit * 0.22f, StrokeCap.Round)

    // Head circle + muzzle
    drawCircle(bodyColor, radius = unit * 0.18f, center = Offset(headX, headY))
    drawOval(bodyColor, topLeft = Offset(headX + unit * 0.05f, headY - unit * 0.05f), size = Size(unit * 0.20f, unit * 0.15f))

    // Pointed ears
    val earBack = Path().apply {
        moveTo(headX - unit * 0.12f, headY - unit * 0.06f)
        lineTo(headX - unit * 0.15f, headY - unit * 0.34f)
        lineTo(headX + unit * 0.02f, headY - unit * 0.14f)
        close()
    }
    val earFront = Path().apply {
        moveTo(headX - unit * 0.02f, headY - unit * 0.10f)
        lineTo(headX + unit * 0.06f, headY - unit * 0.33f)
        lineTo(headX + unit * 0.12f, headY - unit * 0.08f)
        close()
    }
    drawPath(earBack, bodyColor)
    drawPath(earFront, bodyColor)
    drawPath(earFront, rimColor, style = Stroke(width = unit * 0.015f))

    // Faint glowing profile eye glinting as it walks
    drawCircle(
        color = CatEyeGold.copy(alpha = 0.55f * alpha),
        radius = unit * 0.032f,
        center = Offset(headX + unit * 0.10f, headY - unit * 0.02f)
    )
}

private fun DrawScope.drawSeatedBlackCatFacingPlayer(
    centerX: Float,
    floorY: Float,
    unit: Float,
    alpha: Float,
    eyeGlow: Float,
    blink: Float
) {
    val bodyColor = CatBlack.copy(alpha = alpha)
    val rimColor = CatRimHighlight.copy(alpha = alpha)

    // Soft dark shadow beneath seated cat
    drawOval(
        color = Color(0xFF020005).copy(alpha = 0.72f * alpha),
        topLeft = Offset(centerX - unit * 0.56f, floorY - unit * 0.07f),
        size = Size(unit * 1.12f, unit * 0.18f)
    )

    // Curled tail wrapping neatly around the right side & front paws
    val tailPath = Path().apply {
        moveTo(centerX + unit * 0.28f, floorY - unit * 0.08f)
        cubicTo(
            centerX + unit * 0.58f, floorY - unit * 0.08f,
            centerX + unit * 0.62f, floorY + unit * 0.08f,
            centerX + unit * 0.24f, floorY + unit * 0.06f
        )
        cubicTo(
            centerX - unit * 0.02f, floorY + unit * 0.06f,
            centerX - unit * 0.28f, floorY + unit * 0.07f,
            centerX - unit * 0.34f, floorY + unit * 0.02f
        )
    }
    drawPath(tailPath, bodyColor, style = Stroke(width = unit * 0.105f, cap = StrokeCap.Round))
    drawPath(tailPath, rimColor.copy(alpha = alpha * 0.65f), style = Stroke(width = unit * 0.02f, cap = StrokeCap.Round))

    // Graceful symmetrical seated body silhouette
    val bodyPath = Path().apply {
        moveTo(centerX - unit * 0.36f, floorY)
        cubicTo(
            centerX - unit * 0.44f, floorY - unit * 0.34f,
            centerX - unit * 0.30f, floorY - unit * 0.58f,
            centerX - unit * 0.18f, floorY - unit * 0.76f
        )
        lineTo(centerX + unit * 0.18f, floorY - unit * 0.76f)
        cubicTo(
            centerX + unit * 0.30f, floorY - unit * 0.58f,
            centerX + unit * 0.44f, floorY - unit * 0.34f,
            centerX + unit * 0.36f, floorY
        )
        close()
    }
    drawPath(bodyPath, bodyColor)
    drawPath(bodyPath, rimColor.copy(alpha = alpha * 0.78f), style = Stroke(width = unit * 0.022f))

    // Subtle chest highlight line to give sculpted elegance
    val chestLine = Path().apply {
        moveTo(centerX - unit * 0.08f, floorY - unit * 0.58f)
        quadraticTo(centerX, floorY - unit * 0.46f, centerX + unit * 0.08f, floorY - unit * 0.58f)
    }
    drawPath(chestLine, rimColor.copy(alpha = alpha * 0.42f), style = Stroke(width = unit * 0.016f, cap = StrokeCap.Round))

    // Head facing straight at the player
    val headCenterY = floorY - unit * 0.90f
    val headRadiusX = unit * 0.255f
    val headRadiusY = unit * 0.225f

    // Ears
    val leftEar = Path().apply {
        moveTo(centerX - unit * 0.22f, headCenterY - unit * 0.05f)
        lineTo(centerX - unit * 0.25f, headCenterY - unit * 0.38f)
        lineTo(centerX - unit * 0.05f, headCenterY - unit * 0.17f)
        close()
    }
    val rightEar = Path().apply {
        moveTo(centerX + unit * 0.22f, headCenterY - unit * 0.05f)
        lineTo(centerX + unit * 0.25f, headCenterY - unit * 0.38f)
        lineTo(centerX + unit * 0.05f, headCenterY - unit * 0.17f)
        close()
    }
    drawPath(leftEar, bodyColor)
    drawPath(rightEar, bodyColor)
    drawPath(leftEar, rimColor.copy(alpha = alpha * 0.85f), style = Stroke(width = unit * 0.018f))
    drawPath(rightEar, rimColor.copy(alpha = alpha * 0.85f), style = Stroke(width = unit * 0.018f))

    // Head oval
    drawOval(
        color = bodyColor,
        topLeft = Offset(centerX - headRadiusX, headCenterY - headRadiusY),
        size = Size(headRadiusX * 2f, headRadiusY * 2f)
    )
    drawOval(
        color = rimColor.copy(alpha = alpha * 0.85f),
        topLeft = Offset(centerX - headRadiusX, headCenterY - headRadiusY),
        size = Size(headRadiusX * 2f, headRadiusY * 2f),
        style = Stroke(width = unit * 0.02f)
    )

    // Delicate inner ear amethyst whisper
    val leftInnerEar = Path().apply {
        moveTo(centerX - unit * 0.19f, headCenterY - unit * 0.10f)
        lineTo(centerX - unit * 0.21f, headCenterY - unit * 0.29f)
        lineTo(centerX - unit * 0.10f, headCenterY - unit * 0.17f)
        close()
    }
    val rightInnerEar = Path().apply {
        moveTo(centerX + unit * 0.19f, headCenterY - unit * 0.10f)
        lineTo(centerX + unit * 0.21f, headCenterY - unit * 0.29f)
        lineTo(centerX + unit * 0.10f, headCenterY - unit * 0.17f)
        close()
    }
    drawPath(leftInnerEar, EtherealAmethyst.copy(alpha = 0.14f * alpha))
    drawPath(rightInnerEar, EtherealAmethyst.copy(alpha = 0.14f * alpha))

    // Glowing yellow-gold piercing feline eyes looking directly at player
    val openness = (1f - blink).coerceIn(0.08f, 1f)
    val eyeOffsetX = unit * 0.105f
    val eyeY = headCenterY - unit * 0.02f
    val eyeW = unit * 0.11f
    val eyeH = unit * 0.068f * openness

    val glowAlpha = (eyeGlow * alpha).coerceIn(0f, 1f)
    if (glowAlpha > 0.02f) {
        listOf(-1f, 1f).forEach { side ->
            val ex = centerX + side * eyeOffsetX

            // Outer warm amber halo
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        CatEyeAmber.copy(alpha = 0.55f * glowAlpha),
                        CatEyeGold.copy(alpha = 0.18f * glowAlpha),
                        Color.Transparent
                    ),
                    center = Offset(ex, eyeY),
                    radius = unit * 0.19f
                ),
                center = Offset(ex, eyeY),
                radius = unit * 0.19f
            )

            // Almond-shaped glowing yellow iris
            val symmetricEye = Path().apply {
                val outerX = ex + side * eyeW * 0.55f
                val innerX = ex - side * eyeW * 0.52f
                val outerY = eyeY - eyeH * 0.25f
                val innerY = eyeY + eyeH * 0.15f
                moveTo(innerX, innerY)
                quadraticTo(ex, eyeY - eyeH * 0.92f, outerX, outerY)
                quadraticTo(ex, eyeY + eyeH * 0.90f, innerX, innerY)
                close()
            }
            drawPath(
                path = symmetricEye,
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFFFF8B5).copy(alpha = glowAlpha),
                        CatEyeGold.copy(alpha = glowAlpha),
                        CatEyeAmber.copy(alpha = glowAlpha)
                    ),
                    center = Offset(ex, eyeY),
                    radius = eyeW * 0.7f
                )
            )
            // Vertical feline slit pupil
            if (openness > 0.22f) {
                drawOval(
                    color = CatBlack.copy(alpha = glowAlpha * 0.94f),
                    topLeft = Offset(ex - unit * 0.011f, eyeY - eyeH * 0.52f),
                    size = Size(unit * 0.022f, eyeH * 1.04f)
                )
                // Tiny specular catchlight
                drawCircle(
                    color = Color.White.copy(alpha = 0.85f * glowAlpha),
                    radius = unit * 0.012f,
                    center = Offset(ex - side * unit * 0.018f, eyeY - eyeH * 0.22f)
                )
            }
        }
    }
}
