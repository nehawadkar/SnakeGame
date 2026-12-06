package com.example.ui.game

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import com.example.game.BOARD_COLS
import com.example.game.BOARD_ROWS
import com.example.game.Direction
import com.example.game.FoodItem
import com.example.game.FruitType
import com.example.game.PlayStatus
import com.example.game.SnakeGameUiState
import com.example.ui.theme.AppleRedBright
import com.example.ui.theme.AppleRedDark
import com.example.ui.theme.BananaYellowBright
import com.example.ui.theme.BananaYellowDark
import com.example.ui.theme.GrassDarkCell
import com.example.ui.theme.GrassLightCell
import com.example.ui.theme.GrassShadowTint
import com.example.ui.theme.OrangeFruitBright
import com.example.ui.theme.OrangeFruitDark
import com.example.ui.theme.SnakeBellyYellow
import com.example.ui.theme.SnakeBodyLight
import com.example.ui.theme.SnakeBodyMid
import com.example.ui.theme.SnakeBodyShadow
import com.example.ui.theme.SnakeEyeDark
import com.example.ui.theme.SnakeHeadHighlight
import com.example.ui.theme.SnakeTongueRed
import com.example.ui.theme.StoneFillDark
import com.example.ui.theme.StoneFillLight
import com.example.ui.theme.StoneFillMid
import com.example.ui.theme.StoneOutline
import com.example.ui.theme.StrawberryBright
import com.example.ui.theme.StrawberryDark
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

@Composable
fun SnakeBoardCanvas(
    uiState: SnakeGameUiState,
    onSwipeDirection: (Direction) -> Unit,
    modifier: Modifier = Modifier
) {
    var dragAccumX by remember { mutableFloatStateOf(0f) }
    var dragAccumY by remember { mutableFloatStateOf(0f) }
    var swipeTriggered by remember { mutableFloatStateOf(0f) }

    val popupPaint = remember {
        android.graphics.Paint().apply {
            isAntiAlias = true
            textAlign = android.graphics.Paint.Align.CENTER
            isFakeBoldText = true
            color = android.graphics.Color.WHITE
            setShadowLayer(6f, 0f, 3f, android.graphics.Color.argb(210, 20, 60, 12))
        }
    }

    Box(
        modifier = modifier
            .aspectRatio((BOARD_COLS + 1.3f) / (BOARD_ROWS + 1.3f))
            .testTag("snake_game_board")
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = {
                        dragAccumX = 0f
                        dragAccumY = 0f
                        swipeTriggered = 0f
                    },
                    onDragEnd = {
                        dragAccumX = 0f
                        dragAccumY = 0f
                        swipeTriggered = 0f
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        dragAccumX += dragAmount.x
                        dragAccumY += dragAmount.y
                        val threshold = 26f
                        if (abs(dragAccumX) > threshold || abs(dragAccumY) > threshold) {
                            val dir = if (abs(dragAccumX) > abs(dragAccumY)) {
                                if (dragAccumX > 0f) Direction.RIGHT else Direction.LEFT
                            } else {
                                if (dragAccumY > 0f) Direction.DOWN else Direction.UP
                            }
                            onSwipeDirection(dir)
                            // Allow continuous chaining of swipes without lifting finger
                            dragAccumX = 0f
                            dragAccumY = 0f
                            swipeTriggered = 1f
                        }
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val borderThickness = minOf(size.width, size.height) * 0.042f
            val boardLeft = borderThickness
            val boardTop = borderThickness
            val boardWidth = size.width - borderThickness * 2f
            val boardHeight = size.height - borderThickness * 2f
            val cellW = boardWidth / BOARD_COLS
            val cellH = boardHeight / BOARD_ROWS
            val cell = minOf(cellW, cellH)
            val actualBoardW = cell * BOARD_COLS
            val actualBoardH = cell * BOARD_ROWS
            val originX = (size.width - actualBoardW) * 0.5f
            val originY = (size.height - actualBoardH) * 0.5f

            // 1. Outer drop shadow & 3D cobblestone border wall
            drawCobblestoneFrame(
                originX = originX,
                originY = originY,
                boardW = actualBoardW,
                boardH = actualBoardH,
                wallThickness = borderThickness
            )

            // 2. Checkered light green grass arena with subtle tuft texture
            drawGrassField(
                originX = originX,
                originY = originY,
                cell = cell
            )

            // 3. Soft inner wall shadow cast onto grass
            drawRoundRect(
                color = GrassShadowTint,
                topLeft = Offset(originX, originY),
                size = Size(actualBoardW, cell * 0.35f),
                cornerRadius = CornerRadius(4f, 4f)
            )
            drawRoundRect(
                color = GrassShadowTint,
                topLeft = Offset(originX, originY),
                size = Size(cell * 0.28f, actualBoardH),
                cornerRadius = CornerRadius(4f, 4f)
            )

            // 4. Colorful animated 3D cartoon food items
            uiState.foods.forEach { food ->
                drawAnimatedFruit(
                    food = food,
                    originX = originX,
                    originY = originY,
                    cell = cell,
                    elapsedSec = uiState.elapsedTimeSec
                )
            }

            // 5. Cute smooth 3D cartoon snake
            if (uiState.snake.isNotEmpty()) {
                drawSmooth3DSnake(
                    uiState = uiState,
                    originX = originX,
                    originY = originY,
                    cell = cell
                )
            }

            // 6. Juicy chomp particles
            uiState.particles.forEach { p ->
                val px = originX + p.x * cell
                val py = originY + p.y * cell
                val r = p.radius * cell * p.life.coerceIn(0.15f, 1f)
                drawCircle(
                    color = Color(p.colorArgb.toInt()).copy(alpha = p.life.coerceIn(0f, 1f)),
                    radius = r,
                    center = Offset(px, py)
                )
            }

            // 7. Floating "+10" popups
            uiState.popups.forEach { popup ->
                val px = originX + popup.x * cell
                val py = originY + popup.y * cell
                popupPaint.textSize = cell * 0.68f
                popupPaint.alpha = (popup.life.coerceIn(0f, 1f) * 255).toInt()
                drawContext.canvas.nativeCanvas.drawText(popup.text, px, py, popupPaint)
            }

            // 8. Corner decorative bushes & meadow blossoms overlapping wall corners
            drawCornerFoliage(
                originX = originX,
                originY = originY,
                boardW = actualBoardW,
                boardH = actualBoardH,
                wallThickness = borderThickness
            )
        }
    }
}

private fun DrawScope.drawCobblestoneFrame(
    originX: Float,
    originY: Float,
    boardW: Float,
    boardH: Float,
    wallThickness: Float
) {
    val outerLeft = originX - wallThickness
    val outerTop = originY - wallThickness
    val outerW = boardW + wallThickness * 2f
    val outerH = boardH + wallThickness * 2f
    val corner = wallThickness * 0.85f

    // Deep drop shadow under entire playing arena
    drawRoundRect(
        color = Color(0x5508220A),
        topLeft = Offset(outerLeft + 4f, outerTop + wallThickness * 0.42f),
        size = Size(outerW, outerH),
        cornerRadius = CornerRadius(corner, corner)
    )

    // Base stone mortar body
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(StoneFillLight, StoneFillMid, StoneFillDark)
        ),
        topLeft = Offset(outerLeft, outerTop),
        size = Size(outerW, outerH),
        cornerRadius = CornerRadius(corner, corner)
    )

    // Individual rounded 3D cobblestones along top & bottom edges
    val brickStep = wallThickness * 1.65f
    val topCount = (outerW / brickStep).toInt().coerceAtLeast(6)
    val brickW = outerW / topCount
    for (i in 0 until topCount) {
        val bx = outerLeft + i * brickW + 2f
        val shade = if (i % 2 == 0) StoneFillLight else StoneFillMid
        // Top stone
        drawRoundRect(
            color = shade,
            topLeft = Offset(bx, outerTop + 2f),
            size = Size(brickW - 4f, wallThickness - 3f),
            cornerRadius = CornerRadius(wallThickness * 0.35f, wallThickness * 0.35f)
        )
        drawRoundRect(
            color = Color.White.copy(alpha = 0.25f),
            topLeft = Offset(bx + 3f, outerTop + 4f),
            size = Size((brickW - 10f).coerceAtLeast(2f), wallThickness * 0.26f),
            cornerRadius = CornerRadius(4f, 4f)
        )
        // Bottom stone
        drawRoundRect(
            color = if (i % 2 == 0) StoneFillMid else StoneFillDark,
            topLeft = Offset(bx, originY + boardH + 1f),
            size = Size(brickW - 4f, wallThickness - 3f),
            cornerRadius = CornerRadius(wallThickness * 0.35f, wallThickness * 0.35f)
        )
    }

    // Left & right edge stones
    val sideCount = (boardH / brickStep).toInt().coerceAtLeast(5)
    val brickH = boardH / sideCount
    for (i in 0 until sideCount) {
        val by = originY + i * brickH + 2f
        val shade = if (i % 2 == 0) StoneFillLight else StoneFillMid
        drawRoundRect(
            color = shade,
            topLeft = Offset(outerLeft + 2f, by),
            size = Size(wallThickness - 3f, brickH - 4f),
            cornerRadius = CornerRadius(wallThickness * 0.32f, wallThickness * 0.32f)
        )
        drawRoundRect(
            color = if (i % 2 == 0) StoneFillMid else StoneFillDark,
            topLeft = Offset(originX + boardW + 1f, by),
            size = Size(wallThickness - 3f, brickH - 4f),
            cornerRadius = CornerRadius(wallThickness * 0.32f, wallThickness * 0.32f)
        )
    }

    // Crisp cartoon outline around outer wall and inner playing rim
    drawRoundRect(
        color = StoneOutline,
        topLeft = Offset(outerLeft, outerTop),
        size = Size(outerW, outerH),
        cornerRadius = CornerRadius(corner, corner),
        style = Stroke(width = 3f)
    )
    drawRect(
        color = StoneOutline.copy(alpha = 0.75f),
        topLeft = Offset(originX, originY),
        size = Size(boardW, boardH),
        style = Stroke(width = 2.5f)
    )
}

private fun DrawScope.drawGrassField(
    originX: Float,
    originY: Float,
    cell: Float
) {
    for (y in 0 until BOARD_ROWS) {
        for (x in 0 until BOARD_COLS) {
            val isLight = (x + y) % 2 == 0
            val cellLeft = originX + x * cell
            val cellTop = originY + y * cell
            drawRect(
                color = if (isLight) GrassLightCell else GrassDarkCell,
                topLeft = Offset(cellLeft, cellTop),
                size = Size(cell + 0.5f, cell + 0.5f)
            )
            // Subtle grass blade accents on select tiles for organic charm
            if ((x * 7 + y * 13) % 9 == 0) {
                val gx = cellLeft + cell * 0.35f
                val gy = cellTop + cell * 0.65f
                val bladeColor = if (isLight) Color(0x38287D12) else Color(0x40A8F55B)
                drawLine(
                    color = bladeColor,
                    start = Offset(gx, gy),
                    end = Offset(gx - cell * 0.08f, gy - cell * 0.18f),
                    strokeWidth = 2f,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = bladeColor,
                    start = Offset(gx + cell * 0.06f, gy),
                    end = Offset(gx + cell * 0.14f, gy - cell * 0.16f),
                    strokeWidth = 2f,
                    cap = StrokeCap.Round
                )
            }
        }
    }
}

private fun DrawScope.drawAnimatedFruit(
    food: FoodItem,
    originX: Float,
    originY: Float,
    cell: Float,
    elapsedSec: Float
) {
    val phase = elapsedSec * 4.2f + (food.id % 7) * 1.1f
    val bobOffset = sin(phase) * cell * 0.09f
    val pulse = 1f + sin(phase * 1.2f) * 0.05f

    val cx = originX + (food.pos.x + 0.5f) * cell
    val groundY = originY + (food.pos.y + 0.78f) * cell
    val cy = originY + (food.pos.y + 0.48f) * cell + bobOffset
    val r = cell * 0.38f * pulse

    // Soft elliptical ground shadow that pulses opposite to the bob
    val shadowScale = 1f - (bobOffset / (cell * 0.25f)).coerceIn(-0.2f, 0.2f)
    drawOval(
        color = Color(0x44103B09),
        topLeft = Offset(cx - r * 0.85f * shadowScale, groundY - r * 0.26f),
        size = Size(r * 1.70f * shadowScale, r * 0.52f)
    )

    when (food.type) {
        FruitType.APPLE -> {
            // Glossy 3D red cartoon apple
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFF8A80), AppleRedBright, AppleRedDark),
                    center = Offset(cx - r * 0.28f, cy - r * 0.28f),
                    radius = r * 1.45f
                ),
                radius = r,
                center = Offset(cx, cy + r * 0.04f)
            )
            // Specular highlight
            drawOval(
                color = Color.White.copy(alpha = 0.52f),
                topLeft = Offset(cx - r * 0.56f, cy - r * 0.54f),
                size = Size(r * 0.38f, r * 0.52f)
            )
            // Brown stem
            drawLine(
                color = Color(0xFF6B3A12),
                start = Offset(cx, cy - r * 0.78f),
                end = Offset(cx + r * 0.14f, cy - r * 1.24f),
                strokeWidth = cell * 0.075f,
                cap = StrokeCap.Round
            )
            // Bright lime leaf
            val leaf = Path().apply {
                moveTo(cx + r * 0.06f, cy - r * 0.96f)
                quadraticTo(cx + r * 0.72f, cy - r * 1.38f, cx + r * 0.86f, cy - r * 0.80f)
                quadraticTo(cx + r * 0.42f, cy - r * 0.68f, cx + r * 0.06f, cy - r * 0.96f)
                close()
            }
            drawPath(leaf, color = Color(0xFF6CF238))
            drawPath(leaf, color = Color(0xFF1F7A14), style = Stroke(width = 1.6f))
        }

        FruitType.STRAWBERRY -> {
            // Plump 3D cartoon strawberry heart shape
            val berry = Path().apply {
                moveTo(cx, cy - r * 0.82f)
                cubicTo(cx + r * 1.05f, cy - r * 0.92f, cx + r * 1.05f, cy + r * 0.28f, cx, cy + r * 1.08f)
                cubicTo(cx - r * 1.05f, cy + r * 0.28f, cx - r * 1.05f, cy - r * 0.92f, cx, cy - r * 0.82f)
                close()
            }
            drawPath(
                path = berry,
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFF7A93), StrawberryBright, StrawberryDark),
                    center = Offset(cx - r * 0.25f, cy - r * 0.25f),
                    radius = r * 1.55f
                )
            )
            // Tiny golden strawberry seeds
            val seeds = listOf(
                Offset(-0.34f, -0.18f), Offset(0.0f, -0.05f), Offset(0.34f, -0.18f),
                Offset(-0.24f, 0.28f), Offset(0.24f, 0.28f), Offset(0.0f, 0.56f)
            )
            seeds.forEach { s ->
                drawCircle(
                    color = Color(0xFFFFE57F),
                    radius = r * 0.085f,
                    center = Offset(cx + s.x * r, cy + s.y * r)
                )
            }
            // Specular highlight
            drawOval(
                color = Color.White.copy(alpha = 0.40f),
                topLeft = Offset(cx - r * 0.52f, cy - r * 0.50f),
                size = Size(r * 0.26f, r * 0.42f)
            )
            // Green leafy crown
            val crown = Path().apply {
                moveTo(cx - r * 0.62f, cy - r * 0.72f)
                lineTo(cx - r * 0.22f, cy - r * 0.56f)
                lineTo(cx, cy - r * 1.12f)
                lineTo(cx + r * 0.22f, cy - r * 0.56f)
                lineTo(cx + r * 0.62f, cy - r * 0.72f)
                lineTo(cx + r * 0.34f, cy - r * 0.38f)
                lineTo(cx - r * 0.34f, cy - r * 0.38f)
                close()
            }
            drawPath(crown, color = Color(0xFF4BE02B))
        }

        FruitType.ORANGE -> {
            // Vibrant 3D juicy orange
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFFDE73), OrangeFruitBright, OrangeFruitDark),
                    center = Offset(cx - r * 0.30f, cy - r * 0.30f),
                    radius = r * 1.45f
                ),
                radius = r,
                center = Offset(cx, cy)
            )
            // Subtle dimple speckles
            drawCircle(OrangeFruitDark.copy(alpha = 0.35f), r * 0.07f, Offset(cx + r * 0.35f, cy + r * 0.18f))
            drawCircle(OrangeFruitDark.copy(alpha = 0.35f), r * 0.06f, Offset(cx + r * 0.16f, cy + r * 0.42f))
            drawCircle(OrangeFruitDark.copy(alpha = 0.35f), r * 0.06f, Offset(cx - r * 0.28f, cy + r * 0.35f))
            // Glossy shine
            drawOval(
                color = Color.White.copy(alpha = 0.50f),
                topLeft = Offset(cx - r * 0.56f, cy - r * 0.58f),
                size = Size(r * 0.44f, r * 0.32f)
            )
            // Tiny green leaf & calyx
            drawCircle(Color(0xFF2E8B1A), r * 0.15f, Offset(cx, cy - r * 0.90f))
            val leaf = Path().apply {
                moveTo(cx, cy - r * 0.92f)
                quadraticTo(cx + r * 0.68f, cy - r * 1.32f, cx + r * 0.80f, cy - r * 0.78f)
                quadraticTo(cx + r * 0.36f, cy - r * 0.68f, cx, cy - r * 0.92f)
                close()
            }
            drawPath(leaf, color = Color(0xFF56E332))
        }

        FruitType.BANANA -> {
            // Playful golden curved 3D cartoon banana
            rotate(degrees = -16f, pivot = Offset(cx, cy)) {
                val bananaPath = Path().apply {
                    moveTo(cx - r * 0.85f, cy - r * 0.45f)
                    quadraticTo(cx - r * 0.10f, cy + r * 1.15f, cx + r * 0.95f, cy - r * 0.22f)
                    quadraticTo(cx + r * 0.15f, cy + r * 0.45f, cx - r * 0.55f, cy - r * 0.65f)
                    close()
                }
                drawPath(
                    path = bananaPath,
                    brush = Brush.linearGradient(
                        colors = listOf(Color(0xFFFFF89A), BananaYellowBright, BananaYellowDark),
                        start = Offset(cx - r, cy - r),
                        end = Offset(cx + r, cy + r)
                    )
                )
                drawPath(
                    path = bananaPath,
                    color = Color(0xFFA86F00),
                    style = Stroke(width = 2f)
                )
                // Brown stem tip
                drawCircle(
                    color = Color(0xFF6B3A12),
                    radius = r * 0.14f,
                    center = Offset(cx - r * 0.70f, cy - r * 0.56f)
                )
            }
        }
    }
}

private fun DrawScope.drawSmooth3DSnake(
    uiState: SnakeGameUiState,
    originX: Float,
    originY: Float,
    cell: Float
) {
    val current = uiState.snake
    val previous = uiState.previousSnake
    val t = uiState.moveProgress.coerceIn(0f, 1f)

    // Compute smoothly interpolated center points for every segment
    val points = ArrayList<Offset>(current.size)
    for (i in current.indices) {
        val curr = current[i]
        val prev = previous.getOrElse(i) { curr }
        val ix = prev.x + (curr.x - prev.x) * t
        val iy = prev.y + (curr.y - prev.y) * t
        points.add(Offset(originX + (ix + 0.5f) * cell, originY + (iy + 0.5f) * cell))
    }

    val baseBodyRadius = cell * 0.43f

    // Pass 1: Soft continuous contact shadow beneath entire snake
    for (i in points.lastIndex downTo 0) {
        val segRadius = segmentRadius(i, points.size, baseBodyRadius)
        val p = points[i]
        drawCircle(
            color = Color(0x3D0D3308),
            radius = segRadius * 1.02f,
            center = Offset(p.x + cell * 0.08f, p.y + cell * 0.14f)
        )
        if (i > 0) {
            val next = points[i - 1]
            val mid = Offset((p.x + next.x) * 0.5f, (p.y + next.y) * 0.5f)
            drawCircle(
                color = Color(0x3D0D3308),
                radius = segRadius * 0.96f,
                center = Offset(mid.x + cell * 0.08f, mid.y + cell * 0.14f)
            )
        }
    }

    // Pass 2: Smooth connected 3D rounded body spheres from tail to neck
    val subSteps = 3
    for (i in points.lastIndex downTo 1) {
        val from = points[i]
        val to = points[i - 1]
        val rFrom = segmentRadius(i, points.size, baseBodyRadius)
        val rTo = segmentRadius(i - 1, points.size, baseBodyRadius)

        for (step in 0 until subSteps) {
            val frac = step.toFloat() / subSteps
            val px = from.x + (to.x - from.x) * frac
            val py = from.y + (to.y - from.y) * frac
            val r = rFrom + (rTo - rFrom) * frac

            // Alternate subtle lime/emerald stripes for playful cartoon depth
            val isStripe = (i % 2 == 0 && step == 1)
            val mainLight = if (isStripe) SnakeBodyMid else SnakeBodyLight
            val mainMid = if (isStripe) SnakeBodyShadow else SnakeBodyMid

            // 3D sphere body
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(SnakeHeadHighlight, mainLight, mainMid, SnakeBodyShadow),
                    center = Offset(px - r * 0.30f, py - r * 0.34f),
                    radius = r * 1.48f
                ),
                radius = r,
                center = Offset(px, py)
            )

            // Warm yellow belly rim on lower curve
            if (step == 0) {
                drawArc(
                    color = SnakeBellyYellow.copy(alpha = 0.55f),
                    startAngle = 25f,
                    sweepAngle = 130f,
                    useCenter = false,
                    topLeft = Offset(px - r * 0.78f, py - r * 0.78f),
                    size = Size(r * 1.56f, r * 1.56f),
                    style = Stroke(width = r * 0.24f, cap = StrokeCap.Round)
                )
            }

            // Glossy cartoon top highlight
            if (step == 0) {
                drawOval(
                    color = Color.White.copy(alpha = 0.28f),
                    topLeft = Offset(px - r * 0.44f, py - r * 0.62f),
                    size = Size(r * 0.48f, r * 0.26f)
                )
            }
        }
    }

    // Pass 3: Cute 3D Rounded Snake Head with expressive eyes & animated tongue
    val headCenter = points.first()
    val headRadius = cell * 0.52f
    val headAngle = interpolateAngleDeg(
        from = uiState.previousDirection.angleDeg,
        to = uiState.direction.angleDeg,
        fraction = (t * 2.4f).coerceIn(0f, 1f)
    )

    // Check distance to nearest fruit so the snake looks eagerly & flicks its tongue!
    val nearestFood = uiState.foods.minByOrNull { f ->
        val fx = originX + (f.pos.x + 0.5f) * cell
        val fy = originY + (f.pos.y + 0.5f) * cell
        hypot(fx - headCenter.x, fy - headCenter.y)
    }
    val distToFruitCells = if (nearestFood != null) {
        val fx = originX + (nearestFood.pos.x + 0.5f) * cell
        val fy = originY + (nearestFood.pos.y + 0.5f) * cell
        hypot(fx - headCenter.x, fy - headCenter.y) / cell
    } else 99f

    val tongueWave = sin(uiState.elapsedTimeSec * 4.5f)
    val showTongue = uiState.playStatus == PlayStatus.PLAYING &&
        (distToFruitCells < 2.3f || tongueWave > 0.55f)
    val tongueLenFactor = if (distToFruitCells < 2.3f) {
        0.95f
    } else {
        ((tongueWave - 0.55f) / 0.45f).coerceIn(0f, 1f)
    }

    val blinkCycle = uiState.elapsedTimeSec % 4.2f
    val isBlinking = uiState.playStatus == PlayStatus.PLAYING && blinkCycle > 4.05f

    rotate(degrees = headAngle, pivot = headCenter) {
        // Cute forked red tongue poking out ahead of the snout
        if (showTongue && tongueLenFactor > 0.05f) {
            val tStart = headCenter.x + headRadius * 0.85f
            val tLen = headRadius * 0.68f * tongueLenFactor
            val tW = headRadius * 0.15f
            val tonguePath = Path().apply {
                moveTo(tStart, headCenter.y - tW)
                lineTo(tStart + tLen, headCenter.y - tW * 1.45f)
                lineTo(tStart + tLen * 0.72f, headCenter.y)
                lineTo(tStart + tLen, headCenter.y + tW * 1.45f)
                lineTo(tStart, headCenter.y + tW)
                close()
            }
            drawPath(tonguePath, color = SnakeTongueRed)
        }

        // Rounded 3D head oval (slightly elongated toward snout)
        val headRx = headRadius * 1.12f
        val headRy = headRadius * 0.98f
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(SnakeHeadHighlight, SnakeBodyLight, SnakeBodyMid, SnakeBodyShadow),
                center = Offset(headCenter.x - headRx * 0.22f, headCenter.y - headRy * 0.28f),
                radius = headRx * 1.45f
            ),
            topLeft = Offset(headCenter.x - headRx, headCenter.y - headRy),
            size = Size(headRx * 2f, headRy * 2f)
        )

        // Glossy cartoon sheen on forehead
        drawOval(
            color = Color.White.copy(alpha = 0.34f),
            topLeft = Offset(headCenter.x - headRx * 0.48f, headCenter.y - headRy * 0.66f),
            size = Size(headRx * 0.72f, headRy * 0.34f)
        )

        // Rosy cute cheeks
        drawCircle(
            color = Color(0x45FF7B7B),
            radius = headRadius * 0.18f,
            center = Offset(headCenter.x + headRadius * 0.28f, headCenter.y - headRadius * 0.62f)
        )
        drawCircle(
            color = Color(0x45FF7B7B),
            radius = headRadius * 0.18f,
            center = Offset(headCenter.x + headRadius * 0.28f, headCenter.y + headRadius * 0.62f)
        )

        // Cute nostrils near snout tip
        drawCircle(
            color = SnakeBodyShadow,
            radius = headRadius * 0.085f,
            center = Offset(headCenter.x + headRadius * 0.74f, headCenter.y - headRadius * 0.22f)
        )
        drawCircle(
            color = SnakeBodyShadow,
            radius = headRadius * 0.085f,
            center = Offset(headCenter.x + headRadius * 0.74f, headCenter.y + headRadius * 0.22f)
        )

        // Big expressive cartoon eyes
        val eyeX = headCenter.x + headRadius * 0.10f
        val eyeSpread = headRadius * 0.46f
        val eyeR = headRadius * 0.34f
        val topEye = Offset(eyeX, headCenter.y - eyeSpread)
        val botEye = Offset(eyeX, headCenter.y + eyeSpread)

        if (isBlinking) {
            listOf(topEye, botEye).forEach { ec ->
                drawLine(
                    color = SnakeBodyShadow,
                    start = Offset(ec.x, ec.y - eyeR * 0.65f),
                    end = Offset(ec.x, ec.y + eyeR * 0.65f),
                    strokeWidth = headRadius * 0.12f,
                    cap = StrokeCap.Round
                )
            }
        } else {
            // Subtle pupil tracking toward the forward direction (or fruit)
            val lookX = eyeR * 0.22f
            listOf(topEye, botEye).forEach { ec ->
                drawCircle(color = SnakeBodyShadow, radius = eyeR * 1.12f, center = ec)
                drawCircle(color = Color.White, radius = eyeR, center = ec)

                if (uiState.playStatus == PlayStatus.GAME_OVER) {
                    // Dizzy X-style cute knocked-out eyes on crash
                    val d = eyeR * 0.45f
                    drawLine(
                        color = SnakeEyeDark,
                        start = Offset(ec.x - d, ec.y - d),
                        end = Offset(ec.x + d, ec.y + d),
                        strokeWidth = headRadius * 0.11f,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = SnakeEyeDark,
                        start = Offset(ec.x + d, ec.y - d),
                        end = Offset(ec.x - d, ec.y + d),
                        strokeWidth = headRadius * 0.11f,
                        cap = StrokeCap.Round
                    )
                } else {
                    val pupilCenter = Offset(ec.x + lookX, ec.y)
                    drawCircle(color = SnakeEyeDark, radius = eyeR * 0.60f, center = pupilCenter)
                    // Primary eye sparkle
                    drawCircle(
                        color = Color.White,
                        radius = eyeR * 0.25f,
                        center = Offset(pupilCenter.x - eyeR * 0.16f, pupilCenter.y - eyeR * 0.18f)
                    )
                    // Secondary tiny catchlight
                    drawCircle(
                        color = Color.White.copy(alpha = 0.85f),
                        radius = eyeR * 0.11f,
                        center = Offset(pupilCenter.x + eyeR * 0.18f, pupilCenter.y + eyeR * 0.16f)
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawCornerFoliage(
    originX: Float,
    originY: Float,
    boardW: Float,
    boardH: Float,
    wallThickness: Float
) {
    val bushR = wallThickness * 0.72f
    val corners = listOf(
        Offset(originX - wallThickness * 0.45f, originY - wallThickness * 0.45f),
        Offset(originX + boardW + wallThickness * 0.45f, originY - wallThickness * 0.45f),
        Offset(originX - wallThickness * 0.45f, originY + boardH + wallThickness * 0.45f),
        Offset(originX + boardW + wallThickness * 0.45f, originY + boardH + wallThickness * 0.45f)
    )
    corners.forEachIndexed { idx, c ->
        drawCircle(Color(0xFF1D7A17), radius = bushR * 1.05f, center = c)
        drawCircle(
            Color(0xFF47CC2A),
            radius = bushR * 0.76f,
            center = Offset(c.x - bushR * 0.22f, c.y - bushR * 0.22f)
        )
        // Tiny playful meadow flower dot
        val flowerColor = if (idx % 2 == 0) Color(0xFFFFE047) else Color(0xFFFF7EB6)
        drawCircle(
            color = flowerColor,
            radius = bushR * 0.26f,
            center = Offset(c.x + bushR * 0.24f, c.y + bushR * 0.16f)
        )
        drawCircle(
            color = Color.White,
            radius = bushR * 0.11f,
            center = Offset(c.x + bushR * 0.24f, c.y + bushR * 0.16f)
        )
    }
}

private fun segmentRadius(index: Int, total: Int, baseRadius: Float): Float {
    val fromTail = total - 1 - index
    return when {
        fromTail == 0 -> baseRadius * 0.62f
        fromTail == 1 -> baseRadius * 0.76f
        fromTail == 2 -> baseRadius * 0.89f
        else -> baseRadius
    }
}

private fun interpolateAngleDeg(from: Float, to: Float, fraction: Float): Float {
    var diff = ((to - from + 540f) % 360f) - 180f
    if (diff < -180f) diff += 360f
    return from + diff * fraction
}
