package com.example.engine

import com.example.domain.model.DifficultyTier
import com.example.domain.model.GamePuzzle
import com.example.domain.model.SpeedQuestion
import kotlin.random.Random

object SpeedPuzzleBank {

    private val quickLogicPairs = listOf(
        Triple("Which is larger?", "0.75 vs 2/3", Pair("0.75", "2/3")),
        Triple("Which is even?", "47 vs 64", Pair("64", "47")),
        Triple("Which is prime?", "17 vs 21", Pair("17", "21")),
        Triple("Which is heavier?", "2 kg vs 1500 g", Pair("2 kg", "1500 g")),
        Triple("Which is longer?", "120 sec vs 1.5 min", Pair("120 sec", "1.5 min")),
        Triple("Which is greater?", "3² vs 2³", Pair("3² (9)", "2³ (8)")),
        Triple("Which is smaller?", "-5 vs -2", Pair("-5", "-2")),
        Triple("Opposite of 'Expand'?", "Pick fast", Pair("Shrink", "Stretch")),
        Triple("Which shape has 6 sides?", "Pick fast", Pair("Hexagon", "Pentagon")),
        Triple("Half of 90?", "Pick fast", Pair("45", "40"))
    )

    fun buildLevel(levelId: Int, modeIndex: Int, difficulty: DifficultyTier): GamePuzzle.Speed {
        val rng = Random(levelId * 8191 + modeIndex * 265443576)
        val scale = difficulty.ordinal // 0..4
        val questionCount = (3 + scale / 2 + (modeIndex % 2)).coerceIn(3, 6)
        val totalSeconds = (questionCount * (7 - scale / 2)).coerceIn(16, 36)

        val questions = List(questionCount) { qIdx ->
            when ((modeIndex + qIdx) % 4) {
                0 -> { // Fast Addition
                    val a = rng.nextInt(5 + scale * 8, 22 + scale * 18)
                    val b = rng.nextInt(4 + scale * 6, 19 + scale * 16)
                    val ans = a + b
                    val opts = LogicPuzzleBank.buildUniqueNumericOptions(ans, rng, 0)
                    SpeedQuestion(
                        prompt = "$a + $b = ?",
                        options = opts.map { it.toString() },
                        correctIndex = opts.indexOf(ans)
                    )
                }
                1 -> { // Fast Subtraction
                    val b = rng.nextInt(4 + scale * 5, 18 + scale * 12)
                    val ans = rng.nextInt(6 + scale * 5, 25 + scale * 15)
                    val a = ans + b
                    val opts = LogicPuzzleBank.buildUniqueNumericOptions(ans, rng, 0)
                    SpeedQuestion(
                        prompt = "$a − $b = ?",
                        options = opts.map { it.toString() },
                        correctIndex = opts.indexOf(ans)
                    )
                }
                2 -> { // Fast Multiply / Double
                    val a = rng.nextInt(3 + scale, 9 + scale * 3)
                    val b = rng.nextInt(3, 8 + scale * 2)
                    val ans = a * b
                    val opts = LogicPuzzleBank.buildUniqueNumericOptions(ans, rng, 0)
                    SpeedQuestion(
                        prompt = "$a × $b = ?",
                        options = opts.map { it.toString() },
                        correctIndex = opts.indexOf(ans)
                    )
                }
                else -> { // Quick Reasoning Flash
                    val pair = quickLogicPairs[(modeIndex + qIdx * 3) % quickLogicPairs.size]
                    val wrongExtra1 = when (qIdx % 2) { 0 -> "Equal"; else -> "Neither" }
                    val wrongExtra2 = "Not sure"
                    val opts = listOf(pair.third.first, pair.third.second, wrongExtra1, wrongExtra2).shuffled(rng)
                    SpeedQuestion(
                        prompt = "${pair.first} (${pair.second})",
                        options = opts,
                        correctIndex = opts.indexOf(pair.third.first)
                    )
                }
            }
        }

        return GamePuzzle.Speed(
            levelId = levelId,
            difficulty = difficulty,
            title = "Speed Sprint #$modeIndex",
            totalSeconds = totalSeconds,
            questions = questions,
            hint = "Focus on the last digit first to eliminate wrong answers fast!",
            explanation = "Completed all $questionCount speed-test challenges before the timer hit zero!"
        )
    }
}
