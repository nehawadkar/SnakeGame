package com.example.game

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SnakeSoundEngine
import com.example.data.GameProgressStore
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

class SnakeGameViewModel(application: Application) : AndroidViewModel(application) {

    private val progressStore = GameProgressStore(application.applicationContext)
    private val soundEngine = SnakeSoundEngine()
    private val directionQueue = ArrayDeque<Direction>()
    private var gameLoopJob: Job? = null
    private var hintDismissJob: Job? = null
    private var nextFoodId = 1L

    private val _uiState = MutableStateFlow(
        SnakeGameUiState(
            unlockedLevel = progressStore.getUnlockedLevel(),
            soundEnabled = progressStore.isSoundEnabled(),
            bestScores = progressStore.loadAllBestScores(),
            levelStars = progressStore.loadAllStars()
        )
    )
    val uiState: StateFlow<SnakeGameUiState> = _uiState.asStateFlow()

    init {
        soundEngine.enabled = _uiState.value.soundEnabled
    }

    fun onPlayFromMenu() {
        soundEngine.playButton()
        val highestUnlocked = GameLevel.fromNumber(_uiState.value.unlockedLevel)
        startLevel(highestUnlocked)
    }

    fun onOpenLevels() {
        soundEngine.playButton()
        stopGameLoop()
        _uiState.update {
            it.copy(
                screen = AppScreen.LEVEL_SELECT,
                lockedLevelHint = null
            )
        }
    }

    fun onSelectLevel(level: GameLevel) {
        if (level.number > _uiState.value.unlockedLevel) {
            soundEngine.playButton()
            _uiState.update { it.copy(lockedLevelHint = level.number - 1) }
            hintDismissJob?.cancel()
            hintDismissJob = viewModelScope.launch {
                delay(2200L)
                _uiState.update { it.copy(lockedLevelHint = null) }
            }
            return
        }
        soundEngine.playButton()
        startLevel(level)
    }

    fun onToggleSound() {
        val next = !_uiState.value.soundEnabled
        progressStore.setSoundEnabled(next)
        soundEngine.enabled = next
        _uiState.update { it.copy(soundEnabled = next) }
        if (next) soundEngine.playButton()
    }

    fun onToggleHowToPlay(show: Boolean) {
        soundEngine.playButton()
        _uiState.update { it.copy(showHowToPlay = show) }
    }

    fun onNavigateBack() {
        soundEngine.playButton()
        val current = _uiState.value
        when (current.screen) {
            AppScreen.MAIN_MENU -> {
                if (current.showHowToPlay) {
                    _uiState.update { it.copy(showHowToPlay = false) }
                }
            }
            AppScreen.LEVEL_SELECT -> {
                _uiState.update { it.copy(screen = AppScreen.MAIN_MENU, lockedLevelHint = null) }
            }
            AppScreen.GAMEPLAY -> {
                when (current.playStatus) {
                    PlayStatus.PLAYING -> onPauseToggle()
                    PlayStatus.PAUSED -> onGoHome()
                    PlayStatus.GAME_OVER, PlayStatus.LEVEL_COMPLETE -> onGoHome()
                }
            }
        }
    }

    fun onGoHome() {
        soundEngine.playButton()
        stopGameLoop()
        _uiState.update {
            it.copy(
                screen = AppScreen.MAIN_MENU,
                playStatus = PlayStatus.PAUSED,
                lockedLevelHint = null
            )
        }
    }

    fun onPauseToggle() {
        val state = _uiState.value
        if (state.screen != AppScreen.GAMEPLAY) return
        when (state.playStatus) {
            PlayStatus.PLAYING -> {
                soundEngine.playButton()
                _uiState.update { it.copy(playStatus = PlayStatus.PAUSED) }
            }
            PlayStatus.PAUSED -> {
                soundEngine.playButton()
                _uiState.update { it.copy(playStatus = PlayStatus.PLAYING) }
            }
            else -> Unit
        }
    }

    fun onPauseFromLifecycle() {
        val state = _uiState.value
        if (state.screen == AppScreen.GAMEPLAY && state.playStatus == PlayStatus.PLAYING) {
            _uiState.update { it.copy(playStatus = PlayStatus.PAUSED) }
        }
    }

    fun onRestartLevel() {
        soundEngine.playButton()
        startLevel(_uiState.value.currentLevel)
    }

    fun onNextLevel() {
        soundEngine.playButton()
        val next = _uiState.value.currentLevel.nextOrNull() ?: GameLevel.LEVEL_1
        startLevel(next)
    }

    fun onDirectionInput(requested: Direction) {
        val state = _uiState.value
        if (state.screen != AppScreen.GAMEPLAY || state.playStatus != PlayStatus.PLAYING) return

        val referenceDir = directionQueue.lastOrNull() ?: state.direction
        if (requested == referenceDir || requested.isOpposite(referenceDir)) return

        if (directionQueue.size < 2) {
            directionQueue.addLast(requested)
            soundEngine.playTurn()
        } else {
            directionQueue.removeLast()
            val prevRef = directionQueue.lastOrNull() ?: state.direction
            if (requested != prevRef && !requested.isOpposite(prevRef)) {
                directionQueue.addLast(requested)
                soundEngine.playTurn()
            }
        }
    }

    private fun startLevel(level: GameLevel) {
        stopGameLoop()
        directionQueue.clear()

        val startY = BOARD_ROWS / 2
        val startHeadX = 5
        val initialSnake = List(level.initialSnakeLength) { index ->
            GridPos(startHeadX - index, startY)
        }
        val initialFoods = spawnInitialFoods(initialSnake, level.simultaneousFoods)

        _uiState.update {
            it.copy(
                screen = AppScreen.GAMEPLAY,
                playStatus = PlayStatus.PLAYING,
                currentLevel = level,
                lockedLevelHint = null,
                snake = initialSnake,
                previousSnake = initialSnake,
                direction = Direction.RIGHT,
                previousDirection = Direction.RIGHT,
                moveProgress = 0f,
                foods = initialFoods,
                score = 0,
                foodCollected = 0,
                particles = emptyList(),
                popups = emptyList(),
                elapsedTimeSec = 0f
            )
        }
        startGameLoop()
    }

    private fun startGameLoop() {
        gameLoopJob?.cancel()
        gameLoopJob = viewModelScope.launch {
            var lastTimeNs = System.nanoTime()
            var accumulatorMs = 0f

            while (isActive) {
                delay(16L) // ~60 FPS smooth animation & interpolation
                val nowNs = System.nanoTime()
                val dtMs = ((nowNs - lastTimeNs) / 1_000_000f).coerceIn(0f, 64f)
                lastTimeNs = nowNs

                val state = _uiState.value
                if (state.screen != AppScreen.GAMEPLAY) {
                    accumulatorMs = 0f
                    continue
                }

                // Always gently advance elapsed time & particles for smooth animations
                val dtSec = dtMs / 1000f
                val updatedParticles = stepParticles(state.particles, dtSec)
                val updatedPopups = stepPopups(state.popups, dtSec)

                if (state.playStatus != PlayStatus.PLAYING) {
                    if (updatedParticles != state.particles || updatedPopups != state.popups) {
                        _uiState.update {
                            it.copy(
                                particles = updatedParticles,
                                popups = updatedPopups,
                                elapsedTimeSec = it.elapsedTimeSec + dtSec
                            )
                        }
                    }
                    accumulatorMs = 0f
                    continue
                }

                val tickMs = state.currentLevel.currentTickMs(state.foodCollected).toFloat()
                accumulatorMs += dtMs

                if (accumulatorMs >= tickMs) {
                    accumulatorMs -= tickMs
                    if (accumulatorMs > tickMs) accumulatorMs = 0f
                    performGridStep(
                        dtSec = dtSec,
                        particles = updatedParticles,
                        popups = updatedPopups,
                        remainderProgress = (accumulatorMs / tickMs).coerceIn(0f, 0.99f)
                    )
                } else {
                    val progress = (accumulatorMs / tickMs).coerceIn(0f, 1f)
                    _uiState.update {
                        it.copy(
                            moveProgress = progress,
                            particles = updatedParticles,
                            popups = updatedPopups,
                            elapsedTimeSec = it.elapsedTimeSec + dtSec
                        )
                    }
                }
            }
        }
    }

    private fun performGridStep(
        dtSec: Float,
        particles: List<EatParticle>,
        popups: List<ScorePopup>,
        remainderProgress: Float
    ) {
        val state = _uiState.value
        val currentSnake = state.snake
        if (currentSnake.isEmpty()) return

        val nextDirection = if (directionQueue.isNotEmpty()) {
            val queued = directionQueue.removeFirst()
            if (queued.isOpposite(state.direction)) state.direction else queued
        } else {
            state.direction
        }

        val head = currentSnake.first()
        val nextHead = GridPos(head.x + nextDirection.dx, head.y + nextDirection.dy)

        // Wall collision check
        if (nextHead.x !in 0 until BOARD_COLS || nextHead.y !in 0 until BOARD_ROWS) {
            triggerGameOver(GameOverReason.WALL, particles, popups)
            return
        }

        val eatenFood = state.foods.firstOrNull { it.pos == nextHead }
        val willEat = eatenFood != null

        // Self-collision check (tail tip vacates if not growing on this step)
        val occupiedBody = if (willEat) currentSnake else currentSnake.dropLast(1)
        if (occupiedBody.contains(nextHead)) {
            triggerGameOver(GameOverReason.SELF, particles, popups)
            return
        }

        val nextSnake = if (willEat) {
            listOf(nextHead) + currentSnake
        } else {
            listOf(nextHead) + currentSnake.dropLast(1)
        }

        val nextPreviousSnake = if (willEat) {
            // Keep tail anchored smoothly during growth interpolation
            currentSnake + currentSnake.last()
        } else {
            currentSnake
        }

        var nextScore = state.score
        var nextFoodCollected = state.foodCollected
        var nextFoods = state.foods
        var nextParticles = particles
        var nextPopups = popups

        if (eatenFood != null) {
            soundEngine.playEat()
            nextScore += eatenFood.type.points
            nextFoodCollected += 1

            // Burst colorful juice particles + floating "+10" popup
            nextParticles = nextParticles + createEatParticles(eatenFood)
            nextPopups = nextPopups + ScorePopup(
                x = eatenFood.pos.x + 0.5f,
                y = eatenFood.pos.y + 0.35f,
                text = "+${eatenFood.type.points}",
                life = 1f
            )

            // Remove eaten food and spawn a fresh colorful fruit at a random free position
            val remainingFoods = state.foods.filterNot { it.id == eatenFood.id }
            val replacement = spawnSingleFood(
                snake = nextSnake,
                existingFoods = remainingFoods,
                avoidType = eatenFood.type
            )
            nextFoods = if (replacement != null) remainingFoods + replacement else remainingFoods
        }

        val updatedBest = progressStore.updateBestScore(state.currentLevel, nextScore)
        val bestScoresMap = state.bestScores + (state.currentLevel to updatedBest)

        // Check Level Completion!
        if (nextFoodCollected >= state.currentLevel.foodGoal) {
            soundEngine.playLevelComplete()
            val nextUnlocked = (state.currentLevel.number + 1).coerceAtMost(3)
            progressStore.setUnlockedLevel(nextUnlocked)
            val earnedStars = 3
            val savedStars = progressStore.updateStars(state.currentLevel, earnedStars)
            val updatedStarsMap = state.levelStars + (state.currentLevel to savedStars)

            _uiState.update {
                it.copy(
                    snake = nextSnake,
                    previousSnake = nextSnake,
                    direction = nextDirection,
                    previousDirection = nextDirection,
                    moveProgress = 1f,
                    foods = nextFoods,
                    score = nextScore,
                    foodCollected = nextFoodCollected,
                    bestScores = bestScoresMap,
                    unlockedLevel = maxOf(it.unlockedLevel, nextUnlocked),
                    levelStars = updatedStarsMap,
                    earnedStars = earnedStars,
                    playStatus = PlayStatus.LEVEL_COMPLETE,
                    particles = nextParticles,
                    popups = nextPopups,
                    elapsedTimeSec = it.elapsedTimeSec + dtSec
                )
            }
            return
        }

        _uiState.update {
            it.copy(
                snake = nextSnake,
                previousSnake = nextPreviousSnake,
                direction = nextDirection,
                previousDirection = state.direction,
                moveProgress = remainderProgress,
                foods = nextFoods,
                score = nextScore,
                foodCollected = nextFoodCollected,
                bestScores = bestScoresMap,
                particles = nextParticles,
                popups = nextPopups,
                elapsedTimeSec = it.elapsedTimeSec + dtSec
            )
        }
    }

    private fun triggerGameOver(
        reason: GameOverReason,
        particles: List<EatParticle>,
        popups: List<ScorePopup>
    ) {
        soundEngine.playGameOver()
        val state = _uiState.value
        val updatedBest = progressStore.updateBestScore(state.currentLevel, state.score)
        _uiState.update {
            it.copy(
                playStatus = PlayStatus.GAME_OVER,
                gameOverReason = reason,
                bestScores = it.bestScores + (it.currentLevel to updatedBest),
                particles = particles,
                popups = popups
            )
        }
    }

    private fun spawnInitialFoods(snake: List<GridPos>, count: Int): List<FoodItem> {
        val result = mutableListOf<FoodItem>()
        repeat(count) { idx ->
            val preferredType = FruitType.entries[idx % FruitType.entries.size]
            val item = spawnSingleFood(
                snake = snake,
                existingFoods = result,
                forcedType = preferredType
            )
            if (item != null) result.add(item)
        }
        return result
    }

    private fun spawnSingleFood(
        snake: List<GridPos>,
        existingFoods: List<FoodItem>,
        avoidType: FruitType? = null,
        forcedType: FruitType? = null
    ): FoodItem? {
        val occupied = HashSet<GridPos>(snake.size + existingFoods.size)
        occupied.addAll(snake)
        existingFoods.forEach { occupied.add(it.pos) }

        val freeCells = ArrayList<GridPos>(BOARD_COLS * BOARD_ROWS)
        for (y in 0 until BOARD_ROWS) {
            for (x in 0 until BOARD_COLS) {
                val cell = GridPos(x, y)
                if (cell !in occupied) freeCells.add(cell)
            }
        }
        if (freeCells.isEmpty()) return null

        val chosenCell = freeCells[Random.nextInt(freeCells.size)]
        val candidateTypes = FruitType.entries.filter { it != avoidType }
        val chosenType = forcedType ?: candidateTypes[Random.nextInt(candidateTypes.size)]
        return FoodItem(
            id = nextFoodId++,
            pos = chosenCell,
            type = chosenType,
            spawnedAtMs = System.currentTimeMillis()
        )
    }

    private fun createEatParticles(food: FoodItem): List<EatParticle> {
        val baseColor = when (food.type) {
            FruitType.APPLE -> 0xFFFF4646L
            FruitType.STRAWBERRY -> 0xFFFF2E63L
            FruitType.ORANGE -> 0xFFFFA924L
            FruitType.BANANA -> 0xFFFFEA47L
        }
        return List(10) { idx ->
            val angle = (idx / 10.0) * 2.0 * Math.PI + Random.nextDouble(-0.25, 0.25)
            val speed = Random.nextFloat() * 2.8f + 1.4f
            EatParticle(
                x = food.pos.x + 0.5f,
                y = food.pos.y + 0.5f,
                vx = (cos(angle) * speed).toFloat(),
                vy = (sin(angle) * speed).toFloat(),
                colorArgb = if (idx % 3 == 0) 0xFFFFFFFFL else baseColor,
                life = 1f,
                radius = Random.nextFloat() * 0.12f + 0.08f
            )
        }
    }

    private fun stepParticles(particles: List<EatParticle>, dtSec: Float): List<EatParticle> {
        if (particles.isEmpty()) return emptyList()
        return particles.mapNotNull { p ->
            val nextLife = p.life - dtSec * 2.4f
            if (nextLife <= 0f) null
            else p.copy(
                x = p.x + p.vx * dtSec,
                y = p.y + p.vy * dtSec,
                vy = p.vy + 2.8f * dtSec,
                life = nextLife
            )
        }
    }

    private fun stepPopups(popups: List<ScorePopup>, dtSec: Float): List<ScorePopup> {
        if (popups.isEmpty()) return emptyList()
        return popups.mapNotNull { pop ->
            val nextLife = pop.life - dtSec * 1.45f
            if (nextLife <= 0f) null
            else pop.copy(
                y = pop.y - 1.25f * dtSec,
                life = nextLife
            )
        }
    }

    private fun stopGameLoop() {
        gameLoopJob?.cancel()
        gameLoopJob = null
    }

    override fun onCleared() {
        stopGameLoop()
        hintDismissJob?.cancel()
        soundEngine.release()
        super.onCleared()
    }
}
