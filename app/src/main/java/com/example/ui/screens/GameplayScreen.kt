package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.Direction
import com.example.game.GameOverReason
import com.example.game.PlayStatus
import com.example.game.SnakeGameUiState
import com.example.ui.components.CartoonCircleIconButton
import com.example.ui.components.CartoonGlossyButton
import com.example.ui.components.CartoonSnakeMascot
import com.example.ui.components.CartoonStarRow
import com.example.ui.components.CreamScoreCard
import com.example.ui.components.LushForestBackground
import com.example.ui.components.MascotMood
import com.example.ui.components.WoodenBannerSign
import com.example.ui.game.SnakeBoardCanvas
import com.example.ui.theme.LocalCartoonColors

@Composable
fun GameplayScreen(
    uiState: SnakeGameUiState,
    onDirection: (Direction) -> Unit,
    onPauseToggle: () -> Unit,
    onRestart: () -> Unit,
    onNextLevel: () -> Unit,
    onOpenLevels: () -> Unit,
    onToggleSound: () -> Unit,
    onHome: () -> Unit
) {
    BackHandler {
        when (uiState.playStatus) {
            PlayStatus.PLAYING -> onPauseToggle()
            PlayStatus.PAUSED -> onHome()
            PlayStatus.LEVEL_COMPLETE, PlayStatus.GAME_OVER -> onHome()
        }
    }

    val haptic = LocalHapticFeedback.current
    val steer: (Direction) -> Unit = { dir ->
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        onDirection(dir)
    }

    LushForestBackground(darkened = true) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top HUD bar: Level + Fruit progress, Score, Restart, Pause
            GameTopHud(
                uiState = uiState,
                onRestart = onRestart,
                onPauseToggle = onPauseToggle
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Responsive layout: Portrait stacks Board + D-Pad; Landscape/Tablet places D-Pad beside Board
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                val isWide = maxWidth > maxHeight * 1.18f && maxWidth >= 600.dp

                if (isWide) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(20.dp, Alignment.CenterHorizontally)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            contentAlignment = Alignment.Center
                        ) {
                            SnakeBoardCanvas(
                                uiState = uiState,
                                onSwipeDirection = steer
                            )
                        }
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(end = 8.dp)
                        ) {
                            DirectionalControlPad(
                                onDirection = steer,
                                buttonSize = 62.dp
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = stringResource(R.string.controls_hint),
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = Color.White.copy(alpha = 0.78f)
                                ),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            SnakeBoardCanvas(
                                uiState = uiState,
                                onSwipeDirection = steer
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        DirectionalControlPad(
                            onDirection = steer,
                            buttonSize = 58.dp
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = stringResource(R.string.controls_hint),
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = Color.White.copy(alpha = 0.75f)
                            )
                        )
                    }
                }
            }
        }

        // Pause Overlay
        AnimatedVisibility(
            visible = uiState.playStatus == PlayStatus.PAUSED,
            enter = fadeIn() + scaleIn(initialScale = 0.92f),
            exit = fadeOut()
        ) {
            PauseOverlay(
                soundEnabled = uiState.soundEnabled,
                onResume = onPauseToggle,
                onRestart = onRestart,
                onLevels = onOpenLevels,
                onToggleSound = onToggleSound,
                onHome = onHome
            )
        }

        // Level Complete Overlay (Storyboard Panel 5)
        AnimatedVisibility(
            visible = uiState.playStatus == PlayStatus.LEVEL_COMPLETE,
            enter = fadeIn() + scaleIn(initialScale = 0.90f),
            exit = fadeOut()
        ) {
            LevelCompleteOverlay(
                uiState = uiState,
                onReplay = onRestart,
                onNextLevel = onNextLevel,
                onHome = onHome
            )
        }

        // Game Over Overlay (Storyboard Panel 6)
        AnimatedVisibility(
            visible = uiState.playStatus == PlayStatus.GAME_OVER,
            enter = fadeIn() + scaleIn(initialScale = 0.90f),
            exit = fadeOut()
        ) {
            GameOverOverlay(
                uiState = uiState,
                onRestart = onRestart,
                onHome = onHome
            )
        }
    }
}

@Composable
private fun GameTopHud(
    uiState: SnakeGameUiState,
    onRestart: () -> Unit,
    onPauseToggle: () -> Unit
) {
    val colors = LocalCartoonColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 820.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Level & Fruit Goal Pill
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(colors.hudPill)
                .border(1.5.dp, Color.White.copy(alpha = 0.4f), RoundedCornerShape(50))
                .padding(horizontal = 14.dp, vertical = 8.dp)
                .testTag("hud_level_badge")
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = stringResource(R.string.level_label, uiState.currentLevel.number),
                    style = MaterialTheme.typography.titleMedium.copy(color = Color(0xFFFFE57F))
                )
                Text(
                    text = "${uiState.foodCollected}/${uiState.currentLevel.foodGoal}",
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = Color(0xFFA8FF80),
                        fontWeight = FontWeight.ExtraBold
                    )
                )
            }
        }

        // Score Pill
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(colors.hudPill)
                .border(1.5.dp, Color.White.copy(alpha = 0.45f), RoundedCornerShape(50))
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .testTag("hud_score_badge")
        ) {
            Text(
                text = stringResource(R.string.score_label, uiState.score),
                style = MaterialTheme.typography.titleLarge.copy(
                    color = Color.White,
                    fontSize = 19.sp
                )
            )
        }

        // Restart & Pause Action Buttons
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CartoonCircleIconButton(
                icon = Icons.Rounded.Refresh,
                contentDescription = stringResource(R.string.cd_restart_game),
                palette = colors.purpleButton,
                onClick = onRestart,
                size = 48.dp,
                iconSize = 24.dp,
                tag = "hud_restart_button"
            )
            CartoonCircleIconButton(
                icon = if (uiState.playStatus == PlayStatus.PAUSED) {
                    Icons.Rounded.PlayArrow
                } else {
                    Icons.Rounded.Pause
                },
                contentDescription = stringResource(R.string.cd_pause_game),
                palette = colors.amberButton,
                onClick = onPauseToggle,
                size = 48.dp,
                iconSize = 26.dp,
                tag = "hud_pause_button"
            )
        }
    }
}

@Composable
private fun DirectionalControlPad(
    onDirection: (Direction) -> Unit,
    buttonSize: Dp
) {
    val colors = LocalCartoonColors.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        CartoonCircleIconButton(
            icon = Icons.Rounded.KeyboardArrowUp,
            contentDescription = stringResource(R.string.cd_move_up),
            palette = colors.purpleButton,
            onClick = { onDirection(Direction.UP) },
            size = buttonSize,
            iconSize = 34.dp,
            tag = "dpad_up_button"
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(buttonSize * 0.85f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CartoonCircleIconButton(
                icon = Icons.Rounded.KeyboardArrowLeft,
                contentDescription = stringResource(R.string.cd_move_left),
                palette = colors.purpleButton,
                onClick = { onDirection(Direction.LEFT) },
                size = buttonSize,
                iconSize = 34.dp,
                tag = "dpad_left_button"
            )
            CartoonCircleIconButton(
                icon = Icons.Rounded.KeyboardArrowRight,
                contentDescription = stringResource(R.string.cd_move_right),
                palette = colors.purpleButton,
                onClick = { onDirection(Direction.RIGHT) },
                size = buttonSize,
                iconSize = 34.dp,
                tag = "dpad_right_button"
            )
        }
        CartoonCircleIconButton(
            icon = Icons.Rounded.KeyboardArrowDown,
            contentDescription = stringResource(R.string.cd_move_down),
            palette = colors.purpleButton,
            onClick = { onDirection(Direction.DOWN) },
            size = buttonSize,
            iconSize = 34.dp,
            tag = "dpad_down_button"
        )
    }
}

@Composable
private fun PauseOverlay(
    soundEnabled: Boolean,
    onResume: () -> Unit,
    onRestart: () -> Unit,
    onLevels: () -> Unit,
    onToggleSound: () -> Unit,
    onHome: () -> Unit
) {
    val colors = LocalCartoonColors.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xAA0A200D))
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 360.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            WoodenBannerSign(title = stringResource(R.string.paused_title))
            Spacer(modifier = Modifier.height(6.dp))
            CartoonGlossyButton(
                text = stringResource(R.string.action_resume),
                palette = colors.playButton,
                icon = Icons.Rounded.PlayArrow,
                onClick = onResume,
                modifier = Modifier.fillMaxWidth(),
                tag = "pause_resume_button"
            )
            CartoonGlossyButton(
                text = stringResource(R.string.action_restart),
                palette = colors.purpleButton,
                icon = Icons.Rounded.Refresh,
                onClick = onRestart,
                modifier = Modifier.fillMaxWidth(),
                tag = "pause_restart_button"
            )
            CartoonGlossyButton(
                text = stringResource(R.string.action_levels),
                palette = colors.amberButton,
                icon = Icons.Rounded.Apps,
                onClick = onLevels,
                modifier = Modifier.fillMaxWidth(),
                tag = "pause_levels_button"
            )
            CartoonGlossyButton(
                text = if (soundEnabled) {
                    stringResource(R.string.action_sound_on)
                } else {
                    stringResource(R.string.action_sound_off)
                },
                palette = colors.blueButton,
                icon = if (soundEnabled) {
                    Icons.AutoMirrored.Rounded.VolumeUp
                } else {
                    Icons.AutoMirrored.Rounded.VolumeOff
                },
                onClick = onToggleSound,
                modifier = Modifier.fillMaxWidth(),
                tag = "pause_sound_button"
            )
            CartoonGlossyButton(
                text = stringResource(R.string.action_home),
                palette = colors.redButton,
                icon = Icons.Rounded.Home,
                onClick = onHome,
                modifier = Modifier.fillMaxWidth(),
                tag = "pause_home_button"
            )
        }
    }
}

@Composable
private fun LevelCompleteOverlay(
    uiState: SnakeGameUiState,
    onReplay: () -> Unit,
    onNextLevel: () -> Unit,
    onHome: () -> Unit
) {
    val colors = LocalCartoonColors.current
    val hasNextLevel = uiState.currentLevel.nextOrNull() != null

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xB30B260F))
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 380.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CartoonStarRow(filledStars = uiState.earnedStars, starSize = 44.dp)
            Spacer(modifier = Modifier.height(8.dp))
            WoodenBannerSign(
                title = stringResource(R.string.level_completed_title, uiState.currentLevel.number),
                titleStyle = MaterialTheme.typography.headlineMedium
            )
            Spacer(modifier = Modifier.height(8.dp))
            CartoonSnakeMascot(
                mood = MascotMood.CELEBRATING,
                modifier = Modifier.size(150.dp)
            )
            CreamScoreCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = stringResource(R.string.score_label, uiState.score),
                        style = MaterialTheme.typography.headlineMedium.copy(color = colors.warmInk)
                    )
                    Text(
                        text = stringResource(R.string.food_collected_label, uiState.foodCollected),
                        style = MaterialTheme.typography.titleMedium.copy(color = colors.warmInkSecondary)
                    )
                    if (!hasNextLevel) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = stringResource(R.string.all_levels_completed_subtitle),
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = colors.playButton.bottom,
                                fontWeight = FontWeight.ExtraBold
                            ),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CartoonGlossyButton(
                    text = stringResource(R.string.action_replay),
                    palette = colors.purpleButton,
                    icon = Icons.Rounded.Refresh,
                    onClick = onReplay,
                    modifier = Modifier.weight(1f),
                    tag = "level_complete_replay_button"
                )
                if (hasNextLevel) {
                    CartoonGlossyButton(
                        text = stringResource(R.string.action_next_level),
                        palette = colors.playButton,
                        icon = Icons.AutoMirrored.Rounded.ArrowForward,
                        onClick = onNextLevel,
                        modifier = Modifier.weight(1f),
                        tag = "level_complete_next_button"
                    )
                } else {
                    CartoonGlossyButton(
                        text = stringResource(R.string.action_home),
                        palette = colors.blueButton,
                        icon = Icons.Rounded.Home,
                        onClick = onHome,
                        modifier = Modifier.weight(1f),
                        tag = "level_complete_home_button"
                    )
                }
            }
        }
    }
}

@Composable
private fun GameOverOverlay(
    uiState: SnakeGameUiState,
    onRestart: () -> Unit,
    onHome: () -> Unit
) {
    val colors = LocalCartoonColors.current
    val bestForLevel = uiState.bestScores[uiState.currentLevel] ?: uiState.score
    val reasonText = when (uiState.gameOverReason) {
        GameOverReason.WALL -> stringResource(R.string.game_over_wall_reason)
        GameOverReason.SELF -> stringResource(R.string.game_over_self_reason)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xBA1A0B0B))
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 380.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            WoodenBannerSign(
                title = stringResource(R.string.game_over_title),
                textColor = Color(0xFFFF6B63),
                titleStyle = MaterialTheme.typography.displayMedium
            )
            Spacer(modifier = Modifier.height(8.dp))
            CartoonSnakeMascot(
                mood = MascotMood.SAD,
                modifier = Modifier.size(150.dp)
            )
            CreamScoreCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = stringResource(R.string.your_score_label),
                        style = MaterialTheme.typography.titleMedium.copy(color = colors.warmInkSecondary)
                    )
                    Text(
                        text = uiState.score.toString(),
                        style = MaterialTheme.typography.displayMedium.copy(
                            color = colors.warmInk,
                            fontWeight = FontWeight.ExtraBold
                        )
                    )
                    Text(
                        text = stringResource(R.string.best_score_label, bestForLevel),
                        style = MaterialTheme.typography.labelMedium.copy(color = colors.amberButton.bottom)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = reasonText,
                        style = MaterialTheme.typography.bodyMedium.copy(color = colors.warmInkSecondary),
                        textAlign = TextAlign.Center
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CartoonGlossyButton(
                    text = stringResource(R.string.action_restart),
                    palette = colors.playButton,
                    icon = Icons.Rounded.Refresh,
                    onClick = onRestart,
                    modifier = Modifier.weight(1f),
                    tag = "game_over_restart_button"
                )
                CartoonGlossyButton(
                    text = stringResource(R.string.action_home),
                    palette = colors.blueButton,
                    icon = Icons.Rounded.Home,
                    onClick = onHome,
                    modifier = Modifier.weight(1f),
                    tag = "game_over_home_button"
                )
            }
        }
    }
}
