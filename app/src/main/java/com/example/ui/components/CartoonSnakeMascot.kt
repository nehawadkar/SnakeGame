package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.ui.theme.SnakeBellyYellow
import com.example.ui.theme.SnakeBodyLight
import com.example.ui.theme.SnakeBodyMid
import com.example.ui.theme.SnakeBodyShadow
import com.example.ui.theme.SnakeEyeDark
import com.example.ui.theme.SnakeHeadHighlight
import com.example.ui.theme.SnakeTongueRed
import kotlin.math.PI
import kotlin.math.sin

enum class MascotMood {
    HAPPY,
    CELEBRATING,
    SAD
}

@Composable
fun CartoonSnakeMascot(
    mood: MascotMood,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "snake_mascot")
    val bobPhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "bob"
    )
    val tongueCycle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "tongue"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val unit = minOf(w, h)
        val cx = w * 0.5f
        val bobY = sin(bobPhase) * unit * (if (mood == MascotMood.CELEBRATING) 0.035f else 0.018f)

        // Soft ambient ground shadow
        drawOval(
            color = Color(0x450B2E0D),
            topLeft = Offset(cx - unit * 0.42f, h * 0.78f),
            size = Size(unit * 0.84f, unit * 0.16f)
        )

        // Coiled plump 3D tail ring (back-to-front rounded segments)
        val coilPoints = listOf(
            Triple(cx - unit * 0.29f, h * 0.72f, unit * 0.095f),
            Triple(cx - unit * 0.16f, h * 0.76f, unit * 0.11f),
            Triple(cx + unit * 0.02f, h * 0.77f, unit * 0.12f),
            Triple(cx + unit * 0.20f, h * 0.73f, unit * 0.115f),
            Triple(cx + unit * 0.29f, h * 0.64f, unit * 0.105f),
            Triple(cx + unit * 0.16f, h * 0.59f, unit * 0.115f),
            Triple(cx + unit * 0.02f, h * 0.56f + bobY * 0.4f, unit * 0.12f),
            Triple(cx - unit * 0.02f, h * 0.48f + bobY * 0.7f, unit * 0.12f)
        )

        coilPoints.forEach { (px, py, r) ->
            // 3D sphere shading
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(SnakeHeadHighlight, SnakeBodyLight, SnakeBodyMid, SnakeBodyShadow),
                    center = Offset(px - r * 0.30f, py - r * 0.34f),
                    radius = r * 1.45f
                ),
                radius = r,
                center = Offset(px, py)
            )
            // Warm yellow cartoon belly underside
            drawOval(
                color = SnakeBellyYellow.copy(alpha = 0.82f),
                topLeft = Offset(px - r * 0.58f, py + r * 0.25f),
                size = Size(r * 1.16f, r * 0.48f)
            )
            // Specular highlight dot
            drawOval(
                color = Color.White.copy(alpha = 0.34f),
                topLeft = Offset(px - r * 0.46f, py - r * 0.64f),
                size = Size(r * 0.52f, r * 0.28f)
            )
        }

        // Cute 3D Rounded Head
        val headCenter = Offset(cx, h * 0.36f + bobY)
        val headRx = unit * 0.26f
        val headRy = unit * 0.22f

        // Head base oval with 3D radial shading
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(SnakeHeadHighlight, SnakeBodyLight, SnakeBodyMid, SnakeBodyShadow),
                center = Offset(headCenter.x - headRx * 0.25f, headCenter.y - headRy * 0.35f),
                radius = headRx * 1.5f
            ),
            topLeft = Offset(headCenter.x - headRx, headCenter.y - headRy),
            size = Size(headRx * 2f, headRy * 2f)
        )

        // Cute rounded cheeks
        drawCircle(
            color = Color(0x40FF8A80),
            radius = headRx * 0.19f,
            center = Offset(headCenter.x - headRx * 0.62f, headCenter.y + headRy * 0.22f)
        )
        drawCircle(
            color = Color(0x40FF8A80),
            radius = headRx * 0.19f,
            center = Offset(headCenter.x + headRx * 0.62f, headCenter.y + headRy * 0.22f)
        )

        // Glossy crown shine
        drawOval(
            color = Color.White.copy(alpha = 0.38f),
            topLeft = Offset(headCenter.x - headRx * 0.48f, headCenter.y - headRy * 0.78f),
            size = Size(headRx * 0.96f, headRy * 0.30f)
        )

        // Expressive Cartoon Eyes
        val leftEyeCenter = Offset(headCenter.x - headRx * 0.42f, headCenter.y - headRy * 0.14f)
        val rightEyeCenter = Offset(headCenter.x + headRx * 0.42f, headCenter.y - headRy * 0.14f)
        val eyeR = headRx * 0.30f

        when (mood) {
            MascotMood.CELEBRATING -> {
                // Happy smiling crescent eyes
                val eyeStroke = Stroke(width = unit * 0.028f, cap = StrokeCap.Round)
                val leftArc = Path().apply {
                    moveTo(leftEyeCenter.x - eyeR * 0.8f, leftEyeCenter.y + eyeR * 0.2f)
                    quadraticTo(leftEyeCenter.x, leftEyeCenter.y - eyeR * 0.85f, leftEyeCenter.x + eyeR * 0.8f, leftEyeCenter.y + eyeR * 0.2f)
                }
                val rightArc = Path().apply {
                    moveTo(rightEyeCenter.x - eyeR * 0.8f, rightEyeCenter.y + eyeR * 0.2f)
                    quadraticTo(rightEyeCenter.x, rightEyeCenter.y - eyeR * 0.85f, rightEyeCenter.x + eyeR * 0.8f, rightEyeCenter.y + eyeR * 0.2f)
                }
                drawPath(leftArc, color = SnakeEyeDark, style = eyeStroke)
                drawPath(rightArc, color = SnakeEyeDark, style = eyeStroke)
            }
            MascotMood.HAPPY, MascotMood.SAD -> {
                listOf(leftEyeCenter, rightEyeCenter).forEachIndexed { idx, ec ->
                    // Eye socket rim
                    drawCircle(color = SnakeBodyShadow, radius = eyeR * 1.12f, center = ec)
                    // White sclera
                    drawCircle(color = Color.White, radius = eyeR, center = ec)
                    // Big glossy pupil
                    val pupilOffsetX = if (idx == 0) eyeR * 0.12f else -eyeR * 0.12f
                    val pupilOffsetY = if (mood == MascotMood.SAD) eyeR * 0.18f else 0f
                    val pupilCenter = Offset(ec.x + pupilOffsetX, ec.y + pupilOffsetY)
                    drawCircle(color = SnakeEyeDark, radius = eyeR * 0.64f, center = pupilCenter)
                    // Large primary sparkle
                    drawCircle(
                        color = Color.White,
                        radius = eyeR * 0.26f,
                        center = Offset(pupilCenter.x - eyeR * 0.22f, pupilCenter.y - eyeR * 0.22f)
                    )
                    // Tiny secondary sparkle (extra glossy for sad puppy-dog eyes!)
                    drawCircle(
                        color = Color.White.copy(alpha = 0.85f),
                        radius = eyeR * 0.13f,
                        center = Offset(pupilCenter.x + eyeR * 0.22f, pupilCenter.y + eyeR * 0.22f)
                    )
                }

                // Sad tilted eyebrows for Game Over mood
                if (mood == MascotMood.SAD) {
                    val browStroke = Stroke(width = unit * 0.022f, cap = StrokeCap.Round)
                    drawLine(
                        color = SnakeBodyShadow,
                        start = Offset(leftEyeCenter.x - eyeR * 0.9f, leftEyeCenter.y - eyeR * 0.85f),
                        end = Offset(leftEyeCenter.x + eyeR * 0.5f, leftEyeCenter.y - eyeR * 1.25f),
                        strokeWidth = browStroke.width,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = SnakeBodyShadow,
                        start = Offset(rightEyeCenter.x + eyeR * 0.9f, rightEyeCenter.y - eyeR * 0.85f),
                        end = Offset(rightEyeCenter.x - eyeR * 0.5f, rightEyeCenter.y - eyeR * 1.25f),
                        strokeWidth = browStroke.width,
                        cap = StrokeCap.Round
                    )
                }
            }
        }

        // Cute nostrils
        drawCircle(SnakeBodyShadow, radius = unit * 0.011f, center = Offset(headCenter.x - headRx * 0.14f, headCenter.y + headRy * 0.18f))
        drawCircle(SnakeBodyShadow, radius = unit * 0.011f, center = Offset(headCenter.x + headRx * 0.14f, headCenter.y + headRy * 0.18f))

        // Expressive Mouth & Animated Forked Tongue
        when (mood) {
            MascotMood.HAPPY -> {
                val smilePath = Path().apply {
                    moveTo(headCenter.x - headRx * 0.42f, headCenter.y + headRy * 0.36f)
                    quadraticTo(
                        headCenter.x,
                        headCenter.y + headRy * 0.72f,
                        headCenter.x + headRx * 0.42f,
                        headCenter.y + headRy * 0.36f
                    )
                }
                drawPath(
                    path = smilePath,
                    color = SnakeBodyShadow,
                    style = Stroke(width = unit * 0.024f, cap = StrokeCap.Round)
                )

                // Cute red tongue flicking out
                val tongueExtend = 0.55f + 0.45f * tongueCycle
                val tBaseY = headCenter.y + headRy * 0.52f
                val tLen = headRy * 0.50f * tongueExtend
                val tonguePath = Path().apply {
                    moveTo(headCenter.x - headRx * 0.08f, tBaseY)
                    lineTo(headCenter.x + headRx * 0.08f, tBaseY)
                    lineTo(headCenter.x + headRx * 0.12f, tBaseY + tLen)
                    lineTo(headCenter.x, tBaseY + tLen * 0.72f)
                    lineTo(headCenter.x - headRx * 0.12f, tBaseY + tLen)
                    close()
                }
                drawPath(tonguePath, color = SnakeTongueRed)
            }
            MascotMood.CELEBRATING -> {
                // Big joyful open smile
                val openSmile = Path().apply {
                    moveTo(headCenter.x - headRx * 0.44f, headCenter.y + headRy * 0.32f)
                    quadraticTo(
                        headCenter.x,
                        headCenter.y + headRy * 0.88f,
                        headCenter.x + headRx * 0.44f,
                        headCenter.y + headRy * 0.32f
                    )
                    close()
                }
                drawPath(openSmile, color = Color(0xFF7D101A))
                drawOval(
                    color = SnakeTongueRed,
                    topLeft = Offset(headCenter.x - headRx * 0.22f, headCenter.y + headRy * 0.46f),
                    size = Size(headRx * 0.44f, headRy * 0.24f)
                )
            }
            MascotMood.SAD -> {
                // Cute downturned worried mouth
                val frownPath = Path().apply {
                    moveTo(headCenter.x - headRx * 0.30f, headCenter.y + headRy * 0.58f)
                    quadraticTo(
                        headCenter.x,
                        headCenter.y + headRy * 0.32f,
                        headCenter.x + headRx * 0.30f,
                        headCenter.y + headRy * 0.58f
                    )
                }
                drawPath(
                    path = frownPath,
                    color = SnakeBodyShadow,
                    style = Stroke(width = unit * 0.024f, cap = StrokeCap.Round)
                )
            }
        }
    }
}
