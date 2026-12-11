package com.example.domain.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.ModeLogicColor
import com.example.ui.theme.ModeMathColor
import com.example.ui.theme.ModeMemoryColor
import com.example.ui.theme.ModeObservationColor
import com.example.ui.theme.ModeOddOneOutColor
import com.example.ui.theme.ModePatternColor
import com.example.ui.theme.ModeSpeedColor
import com.example.ui.theme.ModeWordColor

enum class GameMode(
    val title: String,
    val shortTitle: String,
    val subtitle: String,
    val accentColor: Color,
    val routeKey: String
) {
    LOGIC(
        title = "Logic Puzzles",
        shortTitle = "Logic",
        subtitle = "Deduction, riddles & brain teasers",
        accentColor = ModeLogicColor,
        routeKey = "logic"
    ),
    MATH(
        title = "Mathematics Challenge",
        shortTitle = "Math",
        subtitle = "Equations, missing numbers & sequences",
        accentColor = ModeMathColor,
        routeKey = "math"
    ),
    MEMORY(
        title = "Memory Master",
        shortTitle = "Memory",
        subtitle = "Numbers, colors, positions & pairs",
        accentColor = ModeMemoryColor,
        routeKey = "memory"
    ),
    OBSERVATION(
        title = "Observation Test",
        shortTitle = "Observe",
        subtitle = "Hidden targets, differences & anomalies",
        accentColor = ModeObservationColor,
        routeKey = "observation"
    ),
    SPEED(
        title = "Speed Test",
        shortTitle = "Speed",
        subtitle = "Rapid-fire countdown mental sprint",
        accentColor = ModeSpeedColor,
        routeKey = "speed"
    ),
    ODD_ONE_OUT(
        title = "Odd One Out",
        shortTitle = "Odd One",
        subtitle = "Spot unique shapes, numbers & symbols",
        accentColor = ModeOddOneOutColor,
        routeKey = "odd_one_out"
    ),
    WORD(
        title = "Word Puzzles",
        shortTitle = "Words",
        subtitle = "Unscramble, missing letters & word clues",
        accentColor = ModeWordColor,
        routeKey = "word"
    ),
    PATTERN(
        title = "Pattern Master",
        shortTitle = "Patterns",
        subtitle = "Predict numbers, shapes & symbol rules",
        accentColor = ModePatternColor,
        routeKey = "pattern"
    );

    companion object {
        fun fromKey(key: String): GameMode =
            entries.firstOrNull { it.routeKey.equals(key, ignoreCase = true) || it.name.equals(key, ignoreCase = true) }
                ?: LOGIC
    }
}

enum class DifficultyTier(
    val title: String,
    val levelRange: IntRange,
    val basePoints: Int,
    val coinReward: Int,
    val timeAllowanceSeconds: Int,
    val description: String
) {
    EASY(
        title = "Easy",
        levelRange = 1..20,
        basePoints = 100,
        coinReward = 15,
        timeAllowanceSeconds = 45,
        description = "Levels 1–20 · Warm-up fundamentals"
    ),
    MEDIUM(
        title = "Medium",
        levelRange = 21..50,
        basePoints = 180,
        coinReward = 22,
        timeAllowanceSeconds = 40,
        description = "Levels 21–50 · Sharper mental twists"
    ),
    HARD(
        title = "Hard",
        levelRange = 51..90,
        basePoints = 280,
        coinReward = 32,
        timeAllowanceSeconds = 35,
        description = "Levels 51–90 · Multi-step challenges"
    ),
    EXPERT(
        title = "Expert",
        levelRange = 91..130,
        basePoints = 400,
        coinReward = 45,
        timeAllowanceSeconds = 32,
        description = "Levels 91–130 · Elite cognitive trials"
    ),
    MASTER(
        title = "Master",
        levelRange = 131..150,
        basePoints = 550,
        coinReward = 60,
        timeAllowanceSeconds = 28,
        description = "Levels 131–150 · Grandmaster arena"
    );

    companion object {
        const val LEVELS_PER_MODE = 150
        const val TOTAL_LEVELS = LEVELS_PER_MODE * 8 // 1,200 levels across 8 modes

        fun forLevel(levelNumber: Int): DifficultyTier = when (levelNumber) {
            in 1..20 -> EASY
            in 21..50 -> MEDIUM
            in 51..90 -> HARD
            in 91..130 -> EXPERT
            else -> MASTER
        }

        fun fromName(name: String): DifficultyTier =
            entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: EASY
    }
}

enum class VisualShape {
    CIRCLE, SQUARE, TRIANGLE, DIAMOND, HEXAGON, STAR, CROSS, PENTAGON
}

data class VisualTile(
    val shape: VisualShape,
    val colorIndex: Int,
    val label: String = "",
    val rotationDegrees: Float = 0f,
    val filled: Boolean = true,
    val dots: Int = 0
)

enum class MemoryVariant {
    REMEMBER_NUMBERS,
    REMEMBER_COLORS,
    REMEMBER_POSITIONS,
    REPEAT_SEQUENCE,
    MATCH_PAIRS
}

enum class ObservationVariant {
    FIND_HIDDEN,
    IDENTIFY_DIFFERENCE,
    SPOT_UNUSUAL_PATTERN,
    FIND_MISSING_ELEMENT
}

enum class WordVariant {
    UNSCRAMBLE,
    MISSING_LETTERS,
    HIDDEN_WORD,
    WORD_RIDDLE
}

data class SpeedQuestion(
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int
)

sealed class GamePuzzle {
    abstract val levelId: Int
    abstract val mode: GameMode
    abstract val difficulty: DifficultyTier
    abstract val title: String
    abstract val hint: String
    abstract val explanation: String

    data class Logic(
        override val levelId: Int,
        override val difficulty: DifficultyTier,
        override val title: String,
        val categoryBadge: String,
        val question: String,
        val options: List<String>,
        val correctIndex: Int,
        override val hint: String,
        override val explanation: String
    ) : GamePuzzle() {
        override val mode: GameMode = GameMode.LOGIC
    }

    data class Math(
        override val levelId: Int,
        override val difficulty: DifficultyTier,
        override val title: String,
        val subType: String,
        val expression: String,
        val options: List<String>,
        val correctIndex: Int,
        val exactAnswer: String,
        override val hint: String,
        override val explanation: String
    ) : GamePuzzle() {
        override val mode: GameMode = GameMode.MATH
    }

    data class Memory(
        override val levelId: Int,
        override val difficulty: DifficultyTier,
        override val title: String,
        val variant: MemoryVariant,
        val prompt: String,
        val memorizeSeconds: Int,
        val numberTarget: String = "",
        val colorSequence: List<Int> = emptyList(),
        val gridSize: Int = 3,
        val targetPositions: List<Int> = emptyList(),
        val pairSymbols: List<String> = emptyList(),
        override val hint: String,
        override val explanation: String
    ) : GamePuzzle() {
        override val mode: GameMode = GameMode.MEMORY
    }

    data class Observation(
        override val levelId: Int,
        override val difficulty: DifficultyTier,
        override val title: String,
        val variant: ObservationVariant,
        val prompt: String,
        val gridRows: Int,
        val gridCols: Int,
        val primaryTiles: List<VisualTile>,
        val comparisonTiles: List<VisualTile> = emptyList(),
        val targetIndex: Int,
        val targetDisplayLabel: String = "",
        val options: List<String> = emptyList(),
        val correctOptionIndex: Int = -1,
        override val hint: String,
        override val explanation: String
    ) : GamePuzzle() {
        override val mode: GameMode = GameMode.OBSERVATION
    }

    data class Speed(
        override val levelId: Int,
        override val difficulty: DifficultyTier,
        override val title: String,
        val totalSeconds: Int,
        val questions: List<SpeedQuestion>,
        override val hint: String,
        override val explanation: String
    ) : GamePuzzle() {
        override val mode: GameMode = GameMode.SPEED
    }

    data class OddOneOut(
        override val levelId: Int,
        override val difficulty: DifficultyTier,
        override val title: String,
        val prompt: String,
        val tiles: List<VisualTile>,
        val oddIndex: Int,
        override val hint: String,
        override val explanation: String
    ) : GamePuzzle() {
        override val mode: GameMode = GameMode.ODD_ONE_OUT
    }

    data class Word(
        override val levelId: Int,
        override val difficulty: DifficultyTier,
        override val title: String,
        val variant: WordVariant,
        val clue: String,
        val displayPrompt: String,
        val answerWord: String,
        val letterTiles: List<Char>,
        val options: List<String> = emptyList(),
        val correctOptionIndex: Int = -1,
        override val hint: String,
        override val explanation: String
    ) : GamePuzzle() {
        override val mode: GameMode = GameMode.WORD
    }

    data class Pattern(
        override val levelId: Int,
        override val difficulty: DifficultyTier,
        override val title: String,
        val prompt: String,
        val sequenceTiles: List<VisualTile?>, // null indicates the '?' slot to solve
        val optionTiles: List<VisualTile>,
        val correctIndex: Int,
        override val hint: String,
        override val explanation: String
    ) : GamePuzzle() {
        override val mode: GameMode = GameMode.PATTERN
    }
}

data class LevelResultSummary(
    val levelId: Int,
    val mode: GameMode,
    val difficulty: DifficultyTier,
    val scoreEarned: Int,
    val bestScore: Int,
    val coinsEarned: Int,
    val stars: Int,
    val elapsedSeconds: Int,
    val isFirstCompletion: Boolean,
    val isDailyChallenge: Boolean = false,
    val unlockedNextLevelId: Int? = null,
    val newlyUnlockedAchievements: List<String> = emptyList(),
    val shouldShowInterstitial: Boolean = false
)
