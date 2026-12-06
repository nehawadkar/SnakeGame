package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Gamepad
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.game.SnakeGameUiState
import com.example.ui.components.CartoonGlossyButton
import com.example.ui.components.CartoonSnakeMascot
import com.example.ui.components.CreamScoreCard
import com.example.ui.components.LushForestBackground
import com.example.ui.components.MascotMood
import com.example.ui.components.SnakeGameLogo
import com.example.ui.components.WoodenBannerSign
import com.example.ui.theme.LocalCartoonColors

@Composable
fun MainMenuScreen(
    uiState: SnakeGameUiState,
    onPlay: () -> Unit,
    onLevels: () -> Unit,
    onToggleSound: () -> Unit,
    onShowHowToPlay: () -> Unit,
    onDismissHowToPlay: () -> Unit
) {
    val colors = LocalCartoonColors.current

    LushForestBackground {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 420.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                SnakeGameLogo()

                Spacer(modifier = Modifier.height(12.dp))

                CartoonSnakeMascot(
                    mood = MascotMood.HAPPY,
                    modifier = Modifier.size(210.dp)
                )

                Spacer(modifier = Modifier.height(14.dp))

                CartoonGlossyButton(
                    text = stringResource(R.string.action_play),
                    palette = colors.playButton,
                    icon = Icons.Rounded.PlayArrow,
                    onClick = onPlay,
                    height = 60.dp,
                    modifier = Modifier.fillMaxWidth(0.86f),
                    tag = "play_button"
                )

                Spacer(modifier = Modifier.height(12.dp))

                CartoonGlossyButton(
                    text = stringResource(R.string.action_levels),
                    palette = colors.purpleButton,
                    icon = Icons.Rounded.Apps,
                    onClick = onLevels,
                    height = 54.dp,
                    modifier = Modifier.fillMaxWidth(0.82f),
                    tag = "levels_button"
                )

                Spacer(modifier = Modifier.height(12.dp))

                CartoonGlossyButton(
                    text = if (uiState.soundEnabled) {
                        stringResource(R.string.action_sound_on)
                    } else {
                        stringResource(R.string.action_sound_off)
                    },
                    palette = colors.blueButton,
                    icon = if (uiState.soundEnabled) {
                        Icons.AutoMirrored.Rounded.VolumeUp
                    } else {
                        Icons.AutoMirrored.Rounded.VolumeOff
                    },
                    onClick = onToggleSound,
                    height = 54.dp,
                    modifier = Modifier.fillMaxWidth(0.82f),
                    tag = "sound_toggle_button"
                )

                Spacer(modifier = Modifier.height(12.dp))

                CartoonGlossyButton(
                    text = stringResource(R.string.action_how_to_play),
                    palette = colors.amberButton,
                    icon = Icons.AutoMirrored.Rounded.HelpOutline,
                    onClick = onShowHowToPlay,
                    height = 54.dp,
                    modifier = Modifier.fillMaxWidth(0.82f),
                    tag = "how_to_play_button"
                )
            }
        }
    }

    if (uiState.showHowToPlay) {
        HowToPlayDialog(onDismiss = onDismissHowToPlay)
    }
}

@Composable
private fun HowToPlayDialog(onDismiss: () -> Unit) {
    val colors = LocalCartoonColors.current
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 400.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            WoodenBannerSign(
                title = stringResource(R.string.how_to_play_title),
                titleStyle = MaterialTheme.typography.headlineMedium
            )
            Spacer(modifier = Modifier.height(10.dp))
            CreamScoreCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.Start
                ) {
                    HelpRuleRow(
                        icon = Icons.Rounded.Gamepad,
                        tint = colors.purpleButton.bottom,
                        text = stringResource(R.string.how_to_play_controls)
                    )
                    HelpRuleRow(
                        icon = Icons.Rounded.Spa,
                        tint = colors.playButton.bottom,
                        text = stringResource(R.string.how_to_play_eat)
                    )
                    HelpRuleRow(
                        icon = Icons.Rounded.Speed,
                        tint = colors.redButton.bottom,
                        text = stringResource(R.string.how_to_play_speed)
                    )
                    HelpRuleRow(
                        icon = Icons.Rounded.EmojiEvents,
                        tint = colors.amberButton.bottom,
                        text = stringResource(R.string.how_to_play_levels)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    CartoonGlossyButton(
                        text = stringResource(R.string.action_got_it),
                        palette = colors.playButton,
                        onClick = onDismiss,
                        height = 50.dp,
                        modifier = Modifier.fillMaxWidth(),
                        tag = "how_to_play_close_button"
                    )
                }
            }
        }
    }
}

@Composable
private fun HelpRuleRow(
    icon: ImageVector,
    tint: Color,
    text: String
) {
    val colors = LocalCartoonColors.current
    Row(
        verticalAlignment = Alignment.Top,
        modifier = Modifier.fillMaxWidth()
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(22.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium.copy(
                color = colors.warmInk,
                fontWeight = FontWeight.SemiBold
            )
        )
    }
}
