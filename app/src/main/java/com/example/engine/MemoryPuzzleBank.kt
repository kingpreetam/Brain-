package com.example.engine

import com.example.domain.model.DifficultyTier
import com.example.domain.model.GamePuzzle
import com.example.domain.model.MemoryVariant
import kotlin.random.Random

object MemoryPuzzleBank {

    private val pairPool = listOf(
        "★", "◆", "▲", "●", "✚", "✦", "⬟", "⬢",
        "⚡", "☀", "☾", "♦", "♣", "♠", "♥", "❖"
    )

    fun buildLevel(levelId: Int, modeIndex: Int, difficulty: DifficultyTier): GamePuzzle.Memory {
        val rng = Random(levelId * 524287 + modeIndex * 1299709)
        val variant = MemoryVariant.entries[(modeIndex - 1) % MemoryVariant.entries.size]
        val scale = difficulty.ordinal // 0..4

        return when (variant) {
            MemoryVariant.REMEMBER_NUMBERS -> {
                val length = (4 + scale + (modeIndex % 2)).coerceIn(4, 9)
                val digits = buildString {
                    // First digit 1..9 so leading zero doesn't confuse
                    append(rng.nextInt(1, 10))
                    repeat(length - 1) { append(rng.nextInt(0, 10)) }
                }
                val memSec = (3 + length / 2).coerceIn(3, 7)
                GamePuzzle.Memory(
                    levelId = levelId,
                    difficulty = difficulty,
                    title = "Number Recall #$modeIndex",
                    variant = variant,
                    prompt = "Memorize this $length-digit code, then enter it from memory!",
                    memorizeSeconds = memSec,
                    numberTarget = digits,
                    hint = "Chunk the digits into pairs: starts with '${digits.take(2)}' and ends with '${digits.takeLast(2)}'.",
                    explanation = "The target code was $digits."
                )
            }
            MemoryVariant.REMEMBER_COLORS -> {
                val length = (3 + scale + (modeIndex % 2)).coerceIn(3, 7)
                val seq = List(length) { rng.nextInt(0, 6) }
                GamePuzzle.Memory(
                    levelId = levelId,
                    difficulty = difficulty,
                    title = "Color Sequence #$modeIndex",
                    variant = variant,
                    prompt = "Watch the $length-color sequence carefully, then tap the colors in exact order!",
                    memorizeSeconds = (length + 2).coerceIn(4, 8),
                    colorSequence = seq,
                    hint = "The sequence starts with color #${seq.first() + 1} and ends with color #${seq.last() + 1}.",
                    explanation = "Replaying the exact $length-step color sequence completes the neural link."
                )
            }
            MemoryVariant.REMEMBER_POSITIONS -> {
                val gridSize = if (scale <= 1) 3 else 4
                val targetCount = (3 + scale + (modeIndex % 2)).coerceIn(3, gridSize * gridSize / 2)
                val positions = (0 until gridSize * gridSize).shuffled(rng).take(targetCount).sorted()
                GamePuzzle.Memory(
                    levelId = levelId,
                    difficulty = difficulty,
                    title = "Spatial Grid #$modeIndex",
                    variant = variant,
                    prompt = "Memorize all $targetCount glowing tile positions, then tap them after they hide!",
                    memorizeSeconds = (3 + scale / 2).coerceIn(3, 6),
                    gridSize = gridSize,
                    targetPositions = positions,
                    hint = "One of the hidden glowing tiles is in row ${positions.first() / gridSize + 1}, column ${positions.first() % gridSize + 1}.",
                    explanation = "All $targetCount spatial positions matched!"
                )
            }
            MemoryVariant.REPEAT_SEQUENCE -> {
                val length = (4 + scale).coerceIn(4, 8)
                val seq = List(length) { rng.nextInt(0, 4) }
                GamePuzzle.Memory(
                    levelId = levelId,
                    difficulty = difficulty,
                    title = "Pulse Echo #$modeIndex",
                    variant = variant,
                    prompt = "Memorize the $length-pad pulse order, then repeat it step by step!",
                    memorizeSeconds = (length + 1).coerceIn(4, 8),
                    colorSequence = seq,
                    hint = "First pad is #${seq.first() + 1}, second pad is #${seq[1] + 1}.",
                    explanation = "Flawless echo of all $length steps!"
                )
            }
            MemoryVariant.MATCH_PAIRS -> {
                val pairCount = when (scale) {
                    0 -> 3
                    1 -> 4
                    2 -> 6
                    3 -> 6
                    else -> 8
                }
                val chosen = pairPool.shuffled(rng).take(pairCount)
                val deck = (chosen + chosen).shuffled(rng)
                GamePuzzle.Memory(
                    levelId = levelId,
                    difficulty = difficulty,
                    title = "Memory Pairs #$modeIndex",
                    variant = variant,
                    prompt = "Peek at the board, then flip and match all $pairCount symbol pairs!",
                    memorizeSeconds = (3 + pairCount / 2).coerceIn(3, 6),
                    pairSymbols = deck,
                    hint = "Look closely at matching '${chosen.first()}' cards first to reduce the board.",
                    explanation = "All $pairCount pairs matched cleanly!"
                )
            }
        }
    }
}
