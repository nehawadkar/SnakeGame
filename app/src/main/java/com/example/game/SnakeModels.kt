package com.example.game

import androidx.compose.runtime.Immutable

const val BOARD_COLS = 15
const val BOARD_ROWS = 13

@Immutable
data class GridPos(val x: Int, val y: Int)

enum class Direction(val dx: Int, val dy: Int, val angleDeg: Float) {
    UP(0, -1, -90f),
    DOWN(0, 1, 90f),
    LEFT(-1, 0, 180f),
    RIGHT(1, 0, 0f);

    fun isOpposite(other: Direction): Boolean =
        dx + other.dx == 0 && dy + other.dy == 0
}

enum class FruitType(val points: Int) {
    APPLE(10),
    STRAWBERRY(10),
    ORANGE(10),
    BANANA(10)
}

@Immutable
data class FoodItem(
    val id: Long,
    val pos: GridPos,
    val type: FruitType,
    val spawnedAtMs: Long
)

@Immutable
data class EatParticle(
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val colorArgb: Long,
    val life: Float,
    val radius: Float
)

@Immutable
data class ScorePopup(
    val x: Float,
    val y: Float,
    val text: String,
    val life: Float
)

enum class GameLevel(
    val number: Int,
    val foodGoal: Int,
    val initialTickMs: Long,
    val speedStepMs: Long,
    val minTickMs: Long,
    val initialSnakeLength: Int,
    val simultaneousFoods: Int
) {
    LEVEL_1(
        number = 1,
        foodGoal = 8,
        initialTickMs = 290L,
        speedStepMs = 12L,
        minTickMs = 155L,
        initialSnakeLength = 3,
        simultaneousFoods = 2
    ),
    LEVEL_2(
        number = 2,
        foodGoal = 12,
        initialTickMs = 225L,
        speedStepMs = 8L,
        minTickMs = 120L,
        initialSnakeLength = 4,
        simultaneousFoods = 2
    ),
    LEVEL_3(
        number = 3,
        foodGoal = 18,
        initialTickMs = 175L,
        speedStepMs = 5L,
        minTickMs = 92L,
        initialSnakeLength = 5,
        simultaneousFoods = 2
    );

    fun nextOrNull(): GameLevel? = when (this) {
        LEVEL_1 -> LEVEL_2
        LEVEL_2 -> LEVEL_3
        LEVEL_3 -> null
    }

    fun currentTickMs(foodCollected: Int): Long {
        val raw = initialTickMs - (foodCollected * speedStepMs)
        return raw.coerceAtLeast(minTickMs)
    }

    companion object {
        fun fromNumber(number: Int): GameLevel =
            entries.firstOrNull { it.number == number } ?: LEVEL_1
    }
}

enum class AppScreen {
    MAIN_MENU,
    LEVEL_SELECT,
    GAMEPLAY
}

enum class PlayStatus {
    PLAYING,
    PAUSED,
    LEVEL_COMPLETE,
    GAME_OVER
}

enum class GameOverReason {
    WALL,
    SELF
}

@Immutable
data class SnakeGameUiState(
    val screen: AppScreen = AppScreen.MAIN_MENU,
    val playStatus: PlayStatus = PlayStatus.PLAYING,
    val currentLevel: GameLevel = GameLevel.LEVEL_1,
    val unlockedLevel: Int = 1,
    val soundEnabled: Boolean = true,
    val showHowToPlay: Boolean = false,
    val lockedLevelHint: Int? = null,
    val snake: List<GridPos> = emptyList(),
    val previousSnake: List<GridPos> = emptyList(),
    val direction: Direction = Direction.RIGHT,
    val previousDirection: Direction = Direction.RIGHT,
    val moveProgress: Float = 0f,
    val foods: List<FoodItem> = emptyList(),
    val score: Int = 0,
    val foodCollected: Int = 0,
    val bestScores: Map<GameLevel, Int> = emptyMap(),
    val levelStars: Map<GameLevel, Int> = emptyMap(),
    val earnedStars: Int = 3,
    val gameOverReason: GameOverReason = GameOverReason.WALL,
    val particles: List<EatParticle> = emptyList(),
    val popups: List<ScorePopup> = emptyList(),
    val elapsedTimeSec: Float = 0f
)
