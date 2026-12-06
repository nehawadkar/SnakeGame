package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.game.AppScreen
import com.example.game.Direction
import com.example.game.SnakeGameViewModel
import com.example.ui.screens.GameplayScreen
import com.example.ui.screens.LevelSelectScreen
import com.example.ui.screens.MainMenuScreen
import com.example.ui.theme.SnakeGameTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SnakeGameTheme {
                SnakeGameApp()
            }
        }
    }
}

@Composable
fun SnakeGameApp(
    viewModel: SnakeGameViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current
    val focusRequester = remember { FocusRequester() }

    // Auto-pause when the app moves into the background
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE) {
                viewModel.onPauseFromLifecycle()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(uiState.screen) {
        runCatching { focusRequester.requestFocus() }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .focusRequester(focusRequester)
            .focusable()
            .onPreviewKeyEvent { event ->
                if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                when (event.key) {
                    Key.DirectionUp, Key.W -> {
                        viewModel.onDirectionInput(Direction.UP)
                        true
                    }
                    Key.DirectionDown, Key.S -> {
                        viewModel.onDirectionInput(Direction.DOWN)
                        true
                    }
                    Key.DirectionLeft, Key.A -> {
                        viewModel.onDirectionInput(Direction.LEFT)
                        true
                    }
                    Key.DirectionRight, Key.D -> {
                        viewModel.onDirectionInput(Direction.RIGHT)
                        true
                    }
                    Key.Spacebar, Key.P -> {
                        viewModel.onPauseToggle()
                        true
                    }
                    Key.R -> {
                        if (uiState.screen == AppScreen.GAMEPLAY) {
                            viewModel.onRestartLevel()
                            true
                        } else false
                    }
                    else -> false
                }
            }
    ) {
        Crossfade(targetState = uiState.screen, label = "screen_crossfade") { screen ->
            when (screen) {
                AppScreen.MAIN_MENU -> MainMenuScreen(
                    uiState = uiState,
                    onPlay = viewModel::onPlayFromMenu,
                    onLevels = viewModel::onOpenLevels,
                    onToggleSound = viewModel::onToggleSound,
                    onShowHowToPlay = { viewModel.onToggleHowToPlay(true) },
                    onDismissHowToPlay = { viewModel.onToggleHowToPlay(false) }
                )

                AppScreen.LEVEL_SELECT -> LevelSelectScreen(
                    uiState = uiState,
                    onSelectLevel = viewModel::onSelectLevel,
                    onBack = viewModel::onNavigateBack
                )

                AppScreen.GAMEPLAY -> GameplayScreen(
                    uiState = uiState,
                    onDirection = viewModel::onDirectionInput,
                    onPauseToggle = viewModel::onPauseToggle,
                    onRestart = viewModel::onRestartLevel,
                    onNextLevel = viewModel::onNextLevel,
                    onOpenLevels = viewModel::onOpenLevels,
                    onToggleSound = viewModel::onToggleSound,
                    onHome = viewModel::onGoHome
                )
            }
        }
    }
}
