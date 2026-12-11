package com.example.engine

import com.example.domain.model.DifficultyTier
import com.example.domain.model.GamePuzzle
import com.example.domain.model.VisualShape
import com.example.domain.model.VisualTile
import kotlin.random.Random

object PatternPuzzleBank {

    private val symbols = listOf("★", "◆", "▲", "●", "✚", "✦", "⚡", "❖")

    fun buildLevel(levelId: Int, modeIndex: Int, difficulty: DifficultyTier): GamePuzzle.Pattern {
        val rng = Random(levelId * 91939 + modeIndex * 100003)
        val scale = difficulty.ordinal // 0..4
        val patternVariant = (modeIndex - 1) % 4

        return when (patternVariant) {
            0 -> { // Number Pattern Sequence
                val base = 2 + (modeIndex % 11) + scale * 2
                val ruleChoice = (modeIndex / 4) % 3
                val nums: List<Int>
                val ruleText: String
                val hint: String
                when (ruleChoice) {
                    0 -> { // Alternating +a, +b
                        val stepA = 2 + (modeIndex % 5) + scale
                        val stepB = stepA + 2 + (modeIndex % 3)
                        val n1 = base
                        val n2 = n1 + stepA
                        val n3 = n2 + stepB
                        val n4 = n3 + stepA
                        val n5 = n4 + stepB
                        nums = listOf(n1, n2, n3, n4, n5)
                        hint = "Watch the alternating jumps: +$stepA, then +$stepB, then +$stepA..."
                        ruleText = "Alternating +$stepA and +$stepB yields $n5."
                    }
                    1 -> { // Multiply then add
                        val n1 = 2 + (modeIndex % 4)
                        val add = 1 + (modeIndex % 4) + scale
                        val n2 = n1 * 2 + add
                        val n3 = n2 * 2 + add
                        val n4 = n3 * 2 + add
                        nums = listOf(n1, n2, n3, n4)
                        hint = "Double the previous number and add $add."
                        ruleText = "Rule: (previous × 2) + $add → $n4."
                    }
                    else -> { // Increasing difference (+d, +2d, +3d, +4d)
                        val d = 1 + (modeIndex % 4) + (scale / 2)
                        val n1 = base
                        val n2 = n1 + d
                        val n3 = n2 + 2 * d
                        val n4 = n3 + 3 * d
                        val n5 = n4 + 4 * d
                        nums = listOf(n1, n2, n3, n4, n5)
                        hint = "Differences grow by +$d each step: +$d, +${2 * d}, +${3 * d}..."
                        ruleText = "Adding +${4 * d} to $n4 completes the sequence with $n5."
                    }
                }
                val answer = nums.last()
                val optionValues = LogicPuzzleBank.buildUniqueNumericOptions(answer, rng, minValue = 1)
                val shape = VisualShape.entries[modeIndex % VisualShape.entries.size]
                val seqTiles: List<VisualTile?> = nums.dropLast(1).mapIndexed { idx, v ->
                    VisualTile(shape = shape, colorIndex = idx % 6, label = v.toString())
                } + null
                val optionTiles = optionValues.map { v ->
                    VisualTile(shape = shape, colorIndex = (nums.size - 1) % 6, label = v.toString())
                }
                GamePuzzle.Pattern(
                    levelId = levelId,
                    difficulty = difficulty,
                    title = "Number Pattern #$modeIndex",
                    prompt = "Decode the numeric progression and choose the missing tile:",
                    sequenceTiles = seqTiles,
                    optionTiles = optionTiles,
                    correctIndex = optionValues.indexOf(answer),
                    hint = hint,
                    explanation = ruleText
                )
            }
            1 -> { // Shape + Color Cyclic Sequence
                val shapes3 = VisualShape.entries.shuffled(rng).take(3)
                val colors2 = (0 until 6).shuffled(rng).take(if (scale >= 2) 3 else 2)
                val seqLen = 5
                val full = List(seqLen) { i ->
                    VisualTile(
                        shape = shapes3[i % shapes3.size],
                        colorIndex = colors2[i % colors2.size]
                    )
                }
                val answerTile = full.last()
                val distractors = buildList {
                    for (s in shapes3) {
                        for (c in colors2) {
                            val t = VisualTile(shape = s, colorIndex = c)
                            if (t != answerTile) add(t)
                        }
                    }
                }.shuffled(rng).take(3)
                val options = (distractors + answerTile).shuffled(rng)
                GamePuzzle.Pattern(
                    levelId = levelId,
                    difficulty = difficulty,
                    title = "Shape Cycle #$modeIndex",
                    prompt = "Track BOTH the shape cycle and color cycle to predict the next tile:",
                    sequenceTiles = full.dropLast(1) + null,
                    optionTiles = options,
                    correctIndex = options.indexOf(answerTile),
                    hint = "Shapes repeat every 3 tiles; colors repeat every ${colors2.size} tiles.",
                    explanation = "Matching both the shape and color cycles gives the exact next tile."
                )
            }
            2 -> { // Rotation + Symbol Progression
                val shape = VisualShape.TRIANGLE
                val stepDeg = if (scale >= 2) 45f else 90f
                val startDeg = (modeIndex % 4) * 90f
                val color = modeIndex % 6
                val full = List(5) { i ->
                    VisualTile(
                        shape = shape,
                        colorIndex = (color + (if (scale >= 3) i % 2 else 0)) % 6,
                        rotationDegrees = (startDeg + i * stepDeg) % 360f
                    )
                }
                val answerTile = full.last()
                val wrongRotations = listOf(90f, 180f, 270f).map { delta ->
                    answerTile.copy(rotationDegrees = (answerTile.rotationDegrees + delta) % 360f)
                }
                val options = (wrongRotations + answerTile).shuffled(rng)
                GamePuzzle.Pattern(
                    levelId = levelId,
                    difficulty = difficulty,
                    title = "Rotation Rule #$modeIndex",
                    prompt = "Notice how the triangle rotates each step. Which orientation comes next?",
                    sequenceTiles = full.dropLast(1) + null,
                    optionTiles = options,
                    correctIndex = options.indexOf(answerTile),
                    hint = "Each tile turns clockwise by ${stepDeg.toInt()}°.",
                    explanation = "Rotating the previous tile another ${stepDeg.toInt()}° lands at ${answerTile.rotationDegrees.toInt()}°."
                )
            }
            else -> { // Missing Middle Symbol Pattern
                val syms = symbols.shuffled(rng).take(3)
                val full = List(5) { i ->
                    VisualTile(
                        shape = VisualShape.HEXAGON,
                        colorIndex = (i % 3 + modeIndex) % 6,
                        label = syms[i % 3]
                    )
                }
                val missingPos = 2 // middle slot!
                val answerTile = full[missingPos]
                val distractors = listOf(
                    VisualTile(VisualShape.HEXAGON, (answerTile.colorIndex + 1) % 6, syms[0]),
                    VisualTile(VisualShape.HEXAGON, (answerTile.colorIndex + 2) % 6, syms[1]),
                    VisualTile(VisualShape.HEXAGON, answerTile.colorIndex, syms.first { it != answerTile.label })
                )
                val options = (distractors + answerTile).shuffled(rng)
                val seqWithHole: List<VisualTile?> = full.mapIndexed { idx, t -> if (idx == missingPos) null else t }
                GamePuzzle.Pattern(
                    levelId = levelId,
                    difficulty = difficulty,
                    title = "Missing Symbol #$modeIndex",
                    prompt = "Find the missing middle symbol that completes the repeating triplet:",
                    sequenceTiles = seqWithHole,
                    optionTiles = options,
                    correctIndex = options.indexOf(answerTile),
                    hint = "Compare position #1 and #4—the symbols repeat every 3 steps!",
                    explanation = "The triplet repeats '${syms[0]} → ${syms[1]} → ${syms[2]}', so '${answerTile.label}' fills the gap."
                )
            }
        }
    }
}
