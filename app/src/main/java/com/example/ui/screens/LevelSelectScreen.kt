package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.GameLevel
import com.example.game.SnakeGameUiState
import com.example.ui.components.CartoonCircleIconButton
import com.example.ui.components.CartoonStarRow
import com.example.ui.components.LushForestBackground
import com.example.ui.components.WoodenBannerSign
import com.example.ui.theme.ButtonPalette
import com.example.ui.theme.LocalCartoonColors

@Composable
fun LevelSelectScreen(
    uiState: SnakeGameUiState,
    onSelectLevel: (GameLevel) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val colors = LocalCartoonColors.current

    LushForestBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar with Back button + Wooden "Select Level" sign
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp)
            ) {
                CartoonCircleIconButton(
                    icon = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.cd_back),
                    palette = colors.amberButton,
                    onClick = onBack,
                    size = 50.dp,
                    modifier = Modifier.align(Alignment.CenterStart),
                    tag = "level_back_button"
                )
                WoodenBannerSign(
                    title = stringResource(R.string.select_level_title),
                    titleStyle = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Adaptive grid: 3 side-by-side cards on wide screens, clean vertical stack on narrow phones
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .widthIn(max = 760.dp),
                contentAlignment = Alignment.Center
            ) {
                val useRow = maxWidth >= 540.dp
                if (useRow) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        GameLevel.entries.forEach { level ->
                            LevelCardItem(
                                level = level,
                                isUnlocked = level.number <= uiState.unlockedLevel,
                                stars = uiState.levelStars[level] ?: 0,
                                bestScore = uiState.bestScores[level] ?: 0,
                                onClick = { onSelectLevel(level) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 380.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        GameLevel.entries.forEach { level ->
                            LevelCardItem(
                                level = level,
                                isUnlocked = level.number <= uiState.unlockedLevel,
                                stars = uiState.levelStars[level] ?: 0,
                                bestScore = uiState.bestScores[level] ?: 0,
                                onClick = { onSelectLevel(level) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            // Friendly locked hint banner if player taps a locked level
            AnimatedVisibility(
                visible = uiState.lockedLevelHint != null,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                val req = uiState.lockedLevelHint ?: 1
                Box(
                    modifier = Modifier
                        .padding(top = 12.dp)
                        .clip(RoundedCornerShape(50))
                        .background(colors.hudPill)
                        .border(1.5.dp, Color.White.copy(alpha = 0.45f), RoundedCornerShape(50))
                        .padding(horizontal = 20.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = stringResource(R.string.level_locked_hint, req),
                        style = MaterialTheme.typography.titleMedium.copy(color = Color.White),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun LevelCardItem(
    level: GameLevel,
    isUnlocked: Boolean,
    stars: Int,
    bestScore: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCartoonColors.current
    val palette: ButtonPalette = when {
        !isUnlocked -> colors.lockedButton
        level == GameLevel.LEVEL_1 -> colors.playButton
        level == GameLevel.LEVEL_2 -> colors.blueButton
        else -> colors.purpleButton
    }
    val difficultyLabel = when (level) {
        GameLevel.LEVEL_1 -> stringResource(R.string.level_easy)
        GameLevel.LEVEL_2 -> stringResource(R.string.level_medium)
        GameLevel.LEVEL_3 -> stringResource(R.string.level_hard)
    }

    val shape = RoundedCornerShape(24.dp)

    Box(
        modifier = modifier
            .testTag("level_card_${level.number}")
            .minimumInteractiveComponentSize()
            .shadow(elevation = 8.dp, shape = shape, clip = false)
            .clip(shape)
            .background(palette.rim)
            .clickable(onClick = onClick)
            .padding(bottom = 5.dp)
            .clip(shape)
            .background(Brush.verticalGradient(listOf(palette.top, palette.bottom)))
            .border(width = 2.5.dp, color = Color.White.copy(alpha = 0.72f), shape = shape)
            .padding(horizontal = 20.dp, vertical = 18.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = stringResource(R.string.level_label, level.number),
                style = MaterialTheme.typography.headlineMedium.copy(
                    color = Color.White,
                    shadow = Shadow(
                        color = palette.rim,
                        offset = Offset(0f, 3f),
                        blurRadius = 3f
                    )
                )
            )

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Color.Black.copy(alpha = 0.22f))
                    .padding(horizontal = 14.dp, vertical = 4.dp)
            ) {
                Text(
                    text = difficultyLabel,
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = Color(0xFFFFF8DC),
                        fontWeight = FontWeight.Bold
                    )
                )
            }

            if (isUnlocked) {
                CartoonStarRow(filledStars = stars, starSize = 28.dp)
                Text(
                    text = stringResource(R.string.level_goal_label, level.foodGoal),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = Color.White.copy(alpha = 0.94f),
                        fontWeight = FontWeight.Bold
                    )
                )
                if (bestScore > 0) {
                    Text(
                        text = stringResource(R.string.best_score_label, bestScore),
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = Color(0xFFFFF59D)
                        )
                    )
                }
            } else {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = stringResource(R.string.cd_locked_level),
                    tint = Color(0xFFFFE082),
                    modifier = Modifier.size(38.dp)
                )
                Text(
                    text = stringResource(R.string.level_goal_label, level.foodGoal),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = Color.White.copy(alpha = 0.80f)
                    )
                )
            }
        }
    }
}
