package com.example.engine

import com.example.domain.model.DifficultyTier
import com.example.domain.model.GamePuzzle
import com.example.domain.model.VisualShape
import com.example.domain.model.VisualTile
import kotlin.random.Random

object OddOneOutPuzzleBank {

    private val primes = listOf(11, 13, 17, 19, 23, 29, 31, 37, 41, 43, 47, 53, 59, 61, 67, 71, 73, 79, 83, 89)
    private val composites = listOf(12, 14, 15, 16, 18, 20, 21, 22, 24, 25, 26, 27, 28, 30, 32, 33, 34, 35, 36, 39)
    private val symbolGroups = listOf(
        Pair("Math Operators", listOf("+", "−", "×", "÷", "=", "%")),
        Pair("Music & Stars", listOf("♪", "♫", "♬", "♩", "♭", "♯")),
        Pair("Card Suits", listOf("♠", "♥", "♦", "♣")),
        Pair("Arrows", listOf("↑", "↓", "←", "→", "↗", "↘")),
        Pair("Greek Letters", listOf("α", "β", "γ", "δ", "Ω", "π"))
    )

    fun buildLevel(levelId: Int, modeIndex: Int, difficulty: DifficultyTier): GamePuzzle.OddOneOut {
        val rng = Random(levelId * 131071 + modeIndex * 7919)
        val scale = difficulty.ordinal // 0..4
        val tileCount = when (scale) {
            0 -> 4
            1 -> 6
            2 -> 6
            3 -> 9
            else -> 9
        }
        val oddIdx = rng.nextInt(tileCount)
        val ruleType = (modeIndex - 1) % 5

        return when (ruleType) {
            0 -> { // Unusual Shape
                val commonShape = VisualShape.entries[rng.nextInt(VisualShape.entries.size)]
                val oddShape = VisualShape.entries.filter { it != commonShape }.random(rng)
                val color = rng.nextInt(6)
                val tiles = List(tileCount) { i ->
                    VisualTile(
                        shape = if (i == oddIdx) oddShape else commonShape,
                        colorIndex = if (scale >= 2) rng.nextInt(6) else color,
                        rotationDegrees = ((i * 45) % 360).toFloat()
                    )
                }
                GamePuzzle.OddOneOut(
                    levelId = levelId,
                    difficulty = difficulty,
                    title = "Shape Outlier #$modeIndex",
                    prompt = "Tap the ONE tile with a different geometric shape!",
                    tiles = tiles,
                    oddIndex = oddIdx,
                    hint = "Ignore colors and rotations—count the corners on each shape.",
                    explanation = "Tile #${oddIdx + 1} is the only ${oddShape.name.lowercase()} among ${commonShape.name.lowercase()}s."
                )
            }
            1 -> { // Different Number Property (Multiples or Primes)
                val usePrimes = scale >= 2
                val numbers: List<Int>
                val ruleDesc: String
                val hint: String
                if (usePrimes) {
                    val oddNum = primes[(modeIndex + rng.nextInt(primes.size)) % primes.size]
                    val others = composites.shuffled(rng).take(tileCount - 1)
                    numbers = MutableList(tileCount) { 0 }.also { list ->
                        var k = 0
                        for (i in 0 until tileCount) {
                            list[i] = if (i == oddIdx) oddNum else others[k++]
                        }
                    }
                    ruleDesc = "$oddNum is the only prime number!"
                    hint = "Check which number cannot be divided evenly by anything except 1 and itself."
                } else {
                    val mult = 3 + (modeIndex % 6)
                    val baseMultiples = (2..18).map { it * mult }.shuffled(rng).take(tileCount - 1)
                    val oddNum = (baseMultiples.first() + 1).let { if (it % mult == 0) it + 1 else it }
                    numbers = MutableList(tileCount) { 0 }.also { list ->
                        var k = 0
                        for (i in 0 until tileCount) {
                            list[i] = if (i == oddIdx) oddNum else baseMultiples[k++]
                        }
                    }
                    ruleDesc = "Every other number is a multiple of $mult, except $oddNum."
                    hint = "Test dividing each number by $mult."
                }
                val shape = VisualShape.entries[modeIndex % VisualShape.entries.size]
                val tiles = numbers.mapIndexed { idx, num ->
                    VisualTile(
                        shape = shape,
                        colorIndex = idx % 6,
                        label = num.toString(),
                        filled = true
                    )
                }
                GamePuzzle.OddOneOut(
                    levelId = levelId,
                    difficulty = difficulty,
                    title = "Number Outlier #$modeIndex",
                    prompt = "All numbers share a math rule except ONE. Tap the odd number!",
                    tiles = tiles,
                    oddIndex = oddIdx,
                    hint = hint,
                    explanation = ruleDesc
                )
            }
            2 -> { // Different Symbol Category
                val mainGroupIdx = modeIndex % symbolGroups.size
                val oddGroupIdx = (mainGroupIdx + 1 + rng.nextInt(symbolGroups.size - 1)) % symbolGroups.size
                val mainSymbols = symbolGroups[mainGroupIdx].second
                val oddSymbol = symbolGroups[oddGroupIdx].second.random(rng)
                val tiles = List(tileCount) { i ->
                    VisualTile(
                        shape = VisualShape.SQUARE,
                        colorIndex = (modeIndex + i) % 6,
                        label = if (i == oddIdx) oddSymbol else mainSymbols[i % mainSymbols.size]
                    )
                }
                GamePuzzle.OddOneOut(
                    levelId = levelId,
                    difficulty = difficulty,
                    title = "Symbol Outlier #$modeIndex",
                    prompt = "Spot the ONE symbol that does not belong to the group!",
                    tiles = tiles,
                    oddIndex = oddIdx,
                    hint = "Most tiles are ${symbolGroups[mainGroupIdx].first}.",
                    explanation = "'$oddSymbol' belongs to ${symbolGroups[oddGroupIdx].first}, not ${symbolGroups[mainGroupIdx].first}."
                )
            }
            3 -> { // Fill / Hollow Anomaly
                val shapes = VisualShape.entries.shuffled(rng)
                val oddFilled = modeIndex % 2 == 0
                val tiles = List(tileCount) { i ->
                    VisualTile(
                        shape = shapes[i % shapes.size],
                        colorIndex = i % 6,
                        filled = if (i == oddIdx) oddFilled else !oddFilled
                    )
                }
                GamePuzzle.OddOneOut(
                    levelId = levelId,
                    difficulty = difficulty,
                    title = "Style Outlier #$modeIndex",
                    prompt = "Look closely at the shape styling—tap the ONE tile that stands out!",
                    tiles = tiles,
                    oddIndex = oddIdx,
                    hint = "Compare solid filled shapes versus hollow outlined shapes.",
                    explanation = "Tile #${oddIdx + 1} is the only ${if (oddFilled) "solid" else "hollow"} tile."
                )
            }
            else -> { // Dot Count / Rotation Rule
                val baseDots = 2 + (modeIndex % 4)
                val oddDots = if (baseDots >= 5) baseDots - 1 else baseDots + 1
                val shape = VisualShape.entries[(modeIndex + 2) % VisualShape.entries.size]
                val tiles = List(tileCount) { i ->
                    VisualTile(
                        shape = shape,
                        colorIndex = (i + modeIndex) % 6,
                        dots = if (i == oddIdx) oddDots else baseDots
                    )
                }
                GamePuzzle.OddOneOut(
                    levelId = levelId,
                    difficulty = difficulty,
                    title = "Dot Count Outlier #$modeIndex",
                    prompt = "Count the bright dots inside each tile and tap the odd one out!",
                    tiles = tiles,
                    oddIndex = oddIdx,
                    hint = "Most tiles contain exactly $baseDots dots.",
                    explanation = "Tile #${oddIdx + 1} has $oddDots dots while every other tile has $baseDots."
                )
            }
        }
    }
}
