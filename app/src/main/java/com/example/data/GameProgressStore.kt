package com.example.data

import android.content.Context
import com.example.game.GameLevel

class GameProgressStore(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun getUnlockedLevel(): Int = prefs.getInt(KEY_UNLOCKED_LEVEL, 1).coerceIn(1, 3)

    fun setUnlockedLevel(levelNumber: Int) {
        val current = getUnlockedLevel()
        if (levelNumber > current) {
            prefs.edit().putInt(KEY_UNLOCKED_LEVEL, levelNumber.coerceIn(1, 3)).apply()
        }
    }

    fun isSoundEnabled(): Boolean = prefs.getBoolean(KEY_SOUND_ENABLED, true)

    fun setSoundEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_SOUND_ENABLED, enabled).apply()
    }

    fun getBestScore(level: GameLevel): Int = prefs.getInt(bestScoreKey(level), 0)

    fun updateBestScore(level: GameLevel, score: Int): Int {
        val existing = getBestScore(level)
        if (score > existing) {
            prefs.edit().putInt(bestScoreKey(level), score).apply()
            return score
        }
        return existing
    }

    fun getStars(level: GameLevel): Int = prefs.getInt(starsKey(level), 0).coerceIn(0, 3)

    fun updateStars(level: GameLevel, stars: Int): Int {
        val existing = getStars(level)
        val clamped = stars.coerceIn(0, 3)
        if (clamped > existing) {
            prefs.edit().putInt(starsKey(level), clamped).apply()
            return clamped
        }
        return existing
    }

    fun loadAllBestScores(): Map<GameLevel, Int> =
        GameLevel.entries.associateWith { getBestScore(it) }

    fun loadAllStars(): Map<GameLevel, Int> =
        GameLevel.entries.associateWith { getStars(it) }

    private fun bestScoreKey(level: GameLevel) = "best_score_level_${level.number}"
    private fun starsKey(level: GameLevel) = "stars_level_${level.number}"

    companion object {
        private const val PREFS_NAME = "cartoon_snake_progress"
        private const val KEY_UNLOCKED_LEVEL = "unlocked_level"
        private const val KEY_SOUND_ENABLED = "sound_enabled"
    }
}
