package com.example.engine

import com.example.domain.model.DifficultyTier
import com.example.domain.model.GameMode
import com.example.domain.model.GamePuzzle
import kotlin.math.abs

/**
 * Structured 1,200-level engine spanning all 8 game modes (150 strictly sequential levels 1..150 per mode)
 * across Easy (1–20), Medium (21–50), Hard (51–90), Expert (91–130), and Master (131–150).
 */
object LevelEngine {

    const val LEVELS_PER_MODE: Int = DifficultyTier.LEVELS_PER_MODE // 150 sequential levels per mode
    const val TOTAL_LEVELS: Int = DifficultyTier.TOTAL_LEVELS // 1,200 unique levels across 8 modes

    /**
     * Stable unique database primary key for (mode, levelNumber) pairs.
     * Example: LOGIC lv 1 -> 1, MATH lv 138 -> 1138, PATTERN lv 150 -> 7150.
     */
    fun storageId(mode: GameMode, levelNumber: Int): Int {
        val safeNumber = levelNumber.coerceIn(1, LEVELS_PER_MODE)
        return (mode.ordinal * 1000) + safeNumber
    }

    fun difficultyForLevel(levelNumber: Int): DifficultyTier =
        DifficultyTier.forLevel(levelNumber.coerceIn(1, LEVELS_PER_MODE))

    fun getLevelsFor(difficulty: DifficultyTier? = null): List<Int> =
        (difficulty?.levelRange ?: (1..LEVELS_PER_MODE)).toList()

    fun getLevelsFor(mode: GameMode, difficulty: DifficultyTier? = null): List<Int> =
        getLevelsFor(difficulty)

    fun firstLevelNumberFor(difficulty: DifficultyTier = DifficultyTier.EASY): Int =
        difficulty.levelRange.first

    /**
     * Returns the exact next sequential playable level in the same game mode (always +1, never skipping).
     * Returns null when already at the final level (150).
     */
    fun nextLevelNumber(currentLevelNumber: Int): Int? {
        return if (currentLevelNumber in 1 until LEVELS_PER_MODE) currentLevelNumber + 1 else null
    }

    fun getPuzzle(mode: GameMode, levelNumber: Int): GamePuzzle {
        val safeNumber = levelNumber.coerceIn(1, LEVELS_PER_MODE)
        val difficulty = difficultyForLevel(safeNumber)
        return when (mode) {
            GameMode.LOGIC -> LogicPuzzleBank.buildLevel(safeNumber, safeNumber, difficulty)
            GameMode.MATH -> MathPuzzleBank.buildLevel(safeNumber, safeNumber, difficulty)
            GameMode.MEMORY -> MemoryPuzzleBank.buildLevel(safeNumber, safeNumber, difficulty)
            GameMode.OBSERVATION -> ObservationPuzzleBank.buildLevel(safeNumber, safeNumber, difficulty)
            GameMode.SPEED -> SpeedPuzzleBank.buildLevel(safeNumber, safeNumber, difficulty)
            GameMode.ODD_ONE_OUT -> OddOneOutPuzzleBank.buildLevel(safeNumber, safeNumber, difficulty)
            GameMode.WORD -> WordPuzzleBank.buildLevel(safeNumber, safeNumber, difficulty)
            GameMode.PATTERN -> PatternPuzzleBank.buildLevel(safeNumber, safeNumber, difficulty)
        }
    }

    /**
     * Rotates daily challenge deterministically across modes and levels 21..130 based on YYYY-MM-DD date string.
     */
    fun getDailyChallengeTarget(dateKey: String): Pair<GameMode, Int> {
        val hash = abs(dateKey.hashCode())
        val mode = GameMode.entries[hash % GameMode.entries.size]
        val levelNumber = 21 + ((hash / GameMode.entries.size) % 110) // Medium/Hard/Expert band (21..130)
        return mode to levelNumber
    }

    fun getDailyChallengePuzzle(dateKey: String): GamePuzzle {
        val (mode, levelNumber) = getDailyChallengeTarget(dateKey)
        return getPuzzle(mode, levelNumber)
    }
}
