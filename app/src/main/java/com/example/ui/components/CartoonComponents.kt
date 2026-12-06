package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ButtonPalette
import com.example.ui.theme.ForestDeep
import com.example.ui.theme.ForestMid
import com.example.ui.theme.LocalCartoonColors
import com.example.ui.theme.MeadowGreenBright
import com.example.ui.theme.MeadowGreenDark
import com.example.ui.theme.MeadowGreenMid
import com.example.ui.theme.SkyMeadowGlow
import com.example.ui.theme.SkyMeadowTop
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun LushForestBackground(
    modifier: Modifier = Modifier,
    darkened: Boolean = false,
    content: @Composable BoxScope.() -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "meadow_ambient")
    val drift by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 9000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "drift"
    )

    Box(modifier = modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Sunlit meadow sky-to-forest gradient
            drawRect(
                brush = Brush.verticalGradient(
                    colors = if (darkened) {
                        listOf(ForestDeep, ForestMid, Color(0xFF0A2A10))
                    } else {
                        listOf(SkyMeadowTop, SkyMeadowGlow, MeadowGreenMid, ForestMid)
                    }
                )
            )

            // Soft sunlit radial glow behind center
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0x55FFF9B0),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.5f, h * 0.22f),
                    radius = w * 0.68f
                ),
                center = Offset(w * 0.5f, h * 0.22f),
                radius = w * 0.68f
            )

            // Distant lush hills
            val hillBack = Path().apply {
                moveTo(0f, h * 0.66f)
                quadraticTo(w * 0.25f, h * 0.56f, w * 0.52f, h * 0.64f)
                quadraticTo(w * 0.78f, h * 0.72f, w, h * 0.60f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(
                path = hillBack,
                color = if (darkened) Color(0xFF144B1E) else Color(0xFF42B528)
            )

            val hillFront = Path().apply {
                moveTo(0f, h * 0.76f)
                quadraticTo(w * 0.32f, h * 0.68f, w * 0.64f, h * 0.76f)
                quadraticTo(w * 0.86f, h * 0.81f, w, h * 0.73f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(
                path = hillFront,
                color = if (darkened) Color(0xFF0D3815) else MeadowGreenDark
            )

            // Soft canopy silhouettes at top corners
            val canopyColor = if (darkened) Color(0xFF08260E) else ForestMid.copy(alpha = 0.78f)
            drawCircle(canopyColor, radius = w * 0.26f, center = Offset(0f, h * 0.04f))
            drawCircle(canopyColor, radius = w * 0.22f, center = Offset(w * 0.18f, -h * 0.02f))
            drawCircle(canopyColor, radius = w * 0.26f, center = Offset(w, h * 0.05f))
            drawCircle(canopyColor, radius = w * 0.20f, center = Offset(w * 0.82f, -h * 0.02f))

            // Gentle floating sunlit fireflies/pollen motes
            val moteCount = 10
            for (i in 0 until moteCount) {
                val baseX = ((i * 97 + 31) % 100) / 100f * w
                val baseY = ((i * 61 + 17) % 85) / 100f * h
                val offsetX = cos(drift + i * 0.9f) * 18f
                val offsetY = sin(drift * 1.2f + i * 1.3f) * 14f
                val radius = 3.5f + (i % 3) * 2.5f
                drawCircle(
                    color = Color(0x66FFF8B8),
                    radius = radius,
                    center = Offset(baseX + offsetX, baseY + offsetY)
                )
            }
        }
        content()
    }
}

@Composable
fun CartoonGlossyButton(
    text: String,
    palette: ButtonPalette,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    height: Dp = 56.dp,
    tag: String = ""
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.95f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 500f),
        label = "btn_scale"
    )
    val activePalette = if (enabled) palette else LocalCartoonColors.current.lockedButton
    val shape = RoundedCornerShape(percent = 50)

    Box(
        modifier = modifier
            .then(if (tag.isNotEmpty()) Modifier.testTag(tag) else Modifier)
            .minimumInteractiveComponentSize()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .height(height)
            .shadow(elevation = if (isPressed) 2.dp else 6.dp, shape = shape, clip = false)
            .clip(shape)
            .background(activePalette.rim)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = Color.White.copy(alpha = 0.35f)),
                enabled = enabled,
                onClick = onClick
            )
            .padding(bottom = 4.dp)
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(activePalette.top, activePalette.bottom)
                )
            )
            .border(width = 2.dp, color = Color.White.copy(alpha = 0.65f), shape = shape)
            .drawBehind {
                // Glossy top cartoon highlight reflection
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.28f),
                    topLeft = Offset(size.width * 0.08f, size.height * 0.10f),
                    size = Size(size.width * 0.84f, size.height * 0.34f),
                    cornerRadius = CornerRadius(size.height * 0.5f, size.height * 0.5f)
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 20.dp)
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = activePalette.content,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.titleLarge.copy(
                    color = activePalette.content,
                    shadow = Shadow(
                        color = activePalette.rim.copy(alpha = 0.9f),
                        offset = Offset(0f, 3f),
                        blurRadius = 3f
                    )
                ),
                maxLines = 1
            )
        }
    }
}

@Composable
fun CartoonCircleIconButton(
    icon: ImageVector,
    contentDescription: String,
    palette: ButtonPalette,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 50.dp,
    iconSize: Dp = 26.dp,
    tag: String = ""
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.90f else 1f,
        animationSpec = spring(dampingRatio = 0.5f, stiffness = 600f),
        label = "circle_btn_scale"
    )

    Box(
        modifier = modifier
            .then(if (tag.isNotEmpty()) Modifier.testTag(tag) else Modifier)
            .minimumInteractiveComponentSize()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .size(size)
            .shadow(elevation = if (isPressed) 2.dp else 6.dp, shape = CircleShape, clip = false)
            .clip(CircleShape)
            .background(palette.rim)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = Color.White.copy(alpha = 0.4f)),
                onClick = onClick
            )
            .padding(bottom = 3.5.dp)
            .clip(CircleShape)
            .background(Brush.verticalGradient(listOf(palette.top, palette.bottom)))
            .border(width = 2.dp, color = Color.White.copy(alpha = 0.72f), shape = CircleShape)
            .drawBehind {
                drawOval(
                    color = Color.White.copy(alpha = 0.30f),
                    topLeft = Offset(this.size.width * 0.18f, this.size.height * 0.10f),
                    size = Size(this.size.width * 0.64f, this.size.height * 0.34f)
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = palette.content,
            modifier = Modifier.size(iconSize)
        )
    }
}

@Composable
fun WoodenBannerSign(
    title: String,
    modifier: Modifier = Modifier,
    textColor: Color = Color(0xFFFFF8DC),
    titleStyle: TextStyle = MaterialTheme.typography.headlineLarge
) {
    val colors = LocalCartoonColors.current
    val shape = RoundedCornerShape(20.dp)

    Box(
        modifier = modifier
            .shadow(elevation = 8.dp, shape = shape, clip = false)
            .clip(shape)
            .background(colors.woodBorder)
            .padding(bottom = 5.dp)
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(colors.woodHighlight, colors.woodMid, colors.woodDark)
                )
            )
            .border(width = 2.5.dp, color = colors.woodBorder, shape = shape)
            .drawBehind {
                // Subtle cartoon wood grain streaks
                val lineColor = colors.woodDark.copy(alpha = 0.45f)
                drawLine(
                    color = lineColor,
                    start = Offset(size.width * 0.08f, size.height * 0.28f),
                    end = Offset(size.width * 0.42f, size.height * 0.24f),
                    strokeWidth = 3f,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = lineColor,
                    start = Offset(size.width * 0.58f, size.height * 0.74f),
                    end = Offset(size.width * 0.92f, size.height * 0.70f),
                    strokeWidth = 3f,
                    cap = StrokeCap.Round
                )
                // Decorative bolt dots on corners
                val nailColor = Color(0xFF5A2B09)
                drawCircle(nailColor, radius = 5.5f, center = Offset(22f, 22f))
                drawCircle(nailColor, radius = 5.5f, center = Offset(size.width - 22f, 22f))
                drawCircle(nailColor, radius = 5.5f, center = Offset(22f, size.height - 22f))
                drawCircle(nailColor, radius = 5.5f, center = Offset(size.width - 22f, size.height - 22f))
            }
            .padding(horizontal = 28.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = title,
            style = titleStyle.copy(
                color = textColor,
                textAlign = TextAlign.Center,
                shadow = Shadow(
                    color = colors.woodBorder,
                    offset = Offset(0f, 4f),
                    blurRadius = 3f
                )
            )
        )
    }
}

@Composable
fun CreamScoreCard(
    modifier: Modifier = Modifier,
    paddingValues: PaddingValues = PaddingValues(horizontal = 24.dp, vertical = 18.dp),
    content: @Composable () -> Unit
) {
    val colors = LocalCartoonColors.current
    val shape = RoundedCornerShape(22.dp)

    Box(
        modifier = modifier
            .shadow(elevation = 6.dp, shape = shape, clip = false)
            .clip(shape)
            .background(colors.parchmentEdge)
            .padding(bottom = 4.dp)
            .clip(shape)
            .background(colors.parchmentFill)
            .border(width = 2.dp, color = Color.White.copy(alpha = 0.85f), shape = shape)
            .padding(paddingValues),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

@Composable
fun CartoonStarRow(
    filledStars: Int,
    modifier: Modifier = Modifier,
    starSize: Dp = 36.dp
) {
    val colors = LocalCartoonColors.current
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (i in 1..3) {
            val isFilled = i <= filledStars
            val scaleFactor = if (i == 2) 1.22f else 1f
            Canvas(modifier = Modifier.size(starSize * scaleFactor)) {
                val cx = size.width / 2f
                val cy = size.height / 2f
                val outerR = size.minDimension * 0.46f
                val innerR = outerR * 0.46f
                val path = Path()
                for (p in 0 until 10) {
                    val angle = -PI / 2.0 + p * PI / 5.0
                    val r = if (p % 2 == 0) outerR else innerR
                    val px = cx + (r * cos(angle)).toFloat()
                    val py = cy + (r * sin(angle)).toFloat()
                    if (p == 0) path.moveTo(px, py) else path.lineTo(px, py)
                }
                path.close()

                drawPath(
                    path = path,
                    brush = if (isFilled) {
                        Brush.verticalGradient(listOf(colors.starBright, colors.starMid))
                    } else {
                        Brush.verticalGradient(listOf(Color(0xFF9EA8B3), Color(0xFF6B7580)))
                    }
                )
                drawPath(
                    path = path,
                    color = if (isFilled) colors.starBorder else Color(0xFF424B54),
                    style = Stroke(width = 3.5f)
                )
            }
        }
    }
}

@Composable
fun SnakeGameLogo(modifier: Modifier = Modifier) {
    val colors = LocalCartoonColors.current
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Playful double-layered cartoon title like storyboard Panel 1
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = "Snake",
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = 54.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = colors.woodBorder,
                    shadow = Shadow(
                        color = Color(0xAA2B1202),
                        offset = Offset(0f, 6f),
                        blurRadius = 4f
                    )
                )
            )
            Text(
                text = "Snake",
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = 52.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFFFFD93B),
                    shadow = Shadow(
                        color = Color(0xFFC76300),
                        offset = Offset(0f, 4f),
                        blurRadius = 2f
                    )
                )
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        WoodenBannerSign(
            title = "GAME",
            textColor = Color(0xFFFFFBF0),
            titleStyle = MaterialTheme.typography.headlineMedium.copy(
                letterSpacing = 2.sp,
                fontWeight = FontWeight.ExtraBold
            )
        )
    }
}
