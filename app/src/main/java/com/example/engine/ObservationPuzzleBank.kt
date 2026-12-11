package com.example.engine

import com.example.domain.model.DifficultyTier
import com.example.domain.model.GamePuzzle
import com.example.domain.model.ObservationVariant
import com.example.domain.model.VisualShape
import com.example.domain.model.VisualTile
import kotlin.random.Random

object ObservationPuzzleBank {

    private val shapeNames = mapOf(
        VisualShape.CIRCLE to "Circle",
        VisualShape.SQUARE to "Square",
        VisualShape.TRIANGLE to "Triangle",
        VisualShape.DIAMOND to "Diamond",
        VisualShape.HEXAGON to "Hexagon",
        VisualShape.STAR to "Star",
        VisualShape.CROSS to "Cross",
        VisualShape.PENTAGON to "Pentagon"
    )

    private val colorNames = listOf("Cyan", "Coral", "Amber", "Emerald", "Violet", "Blue")

    fun buildLevel(levelId: Int, modeIndex: Int, difficulty: DifficultyTier): GamePuzzle.Observation {
        val rng = Random(levelId * 65537 + modeIndex * 15485863)
        val variant = ObservationVariant.entries[(modeIndex - 1) % ObservationVariant.entries.size]
        val scale = difficulty.ordinal // 0..4

        return when (variant) {
            ObservationVariant.FIND_HIDDEN -> {
                val cols = if (scale <= 1) 4 else 5
                val rows = if (scale <= 2) 4 else 5
                val total = rows * cols
                val baseShape = VisualShape.entries[rng.nextInt(VisualShape.entries.size)]
                val targetShape = VisualShape.entries.filter { it != baseShape }.random(rng)
                val baseColor = rng.nextInt(colorNames.size)
                val targetColor = if (scale >= 3) baseColor else (baseColor + rng.nextInt(1, colorNames.size)) % colorNames.size
                val targetIdx = rng.nextInt(total)
                val tiles = List(total) { i ->
                    if (i == targetIdx) {
                        VisualTile(
                            shape = targetShape,
                            colorIndex = targetColor,
                            rotationDegrees = if (scale >= 3) 45f else 0f,
                            filled = true
                        )
                    } else {
                        VisualTile(
                            shape = baseShape,
                            colorIndex = baseColor,
                            rotationDegrees = ((i * 30) % 180).toFloat(),
                            filled = true
                        )
                    }
                }
                val targetDesc = "${colorNames[targetColor]} ${shapeNames[targetShape]}"
                GamePuzzle.Observation(
                    levelId = levelId,
                    difficulty = difficulty,
                    title = "Hidden Target #$modeIndex",
                    variant = variant,
                    prompt = "Tap the hidden $targetDesc inside the grid!",
                    gridRows = rows,
                    gridCols = cols,
                    primaryTiles = tiles,
                    targetIndex = targetIdx,
                    targetDisplayLabel = targetDesc,
                    hint = "Scan row ${targetIdx / cols + 1} carefully.",
                    explanation = "Found the hidden $targetDesc at Row ${targetIdx / cols + 1}, Column ${targetIdx % cols + 1}!"
                )
            }
            ObservationVariant.IDENTIFY_DIFFERENCE -> {
                val rows = 3
                val cols = if (scale <= 1) 3 else 4
                val total = rows * cols
                val boardA = List(total) {
                    VisualTile(
                        shape = VisualShape.entries[rng.nextInt(VisualShape.entries.size)],
                        colorIndex = rng.nextInt(colorNames.size),
                        filled = rng.nextBoolean() || scale == 0
                    )
                }
                val diffIdx = rng.nextInt(total)
                val orig = boardA[diffIdx]
                val changedTile = when (modeIndex % 3) {
                    0 -> orig.copy(shape = VisualShape.entries.filter { it != orig.shape }.random(rng))
                    1 -> orig.copy(colorIndex = (orig.colorIndex + rng.nextInt(1, colorNames.size)) % colorNames.size)
                    else -> orig.copy(filled = !orig.filled, rotationDegrees = orig.rotationDegrees + 90f)
                }
                val boardB = boardA.toMutableList().apply { this[diffIdx] = changedTile }
                GamePuzzle.Observation(
                    levelId = levelId,
                    difficulty = difficulty,
                    title = "Spot Difference #$modeIndex",
                    variant = variant,
                    prompt = "Compare Grid A and Grid B. Tap the ONE tile on Grid B that changed!",
                    gridRows = rows,
                    gridCols = cols,
                    primaryTiles = boardA,
                    comparisonTiles = boardB,
                    targetIndex = diffIdx,
                    hint = "Check Row ${diffIdx / cols + 1} between both grids.",
                    explanation = "Tile at Row ${diffIdx / cols + 1}, Column ${diffIdx % cols + 1} differed between the two grids."
                )
            }
            ObservationVariant.SPOT_UNUSUAL_PATTERN -> {
                val rows = if (scale <= 1) 3 else 4
                val cols = if (scale <= 1) 3 else 4
                val total = rows * cols
                val shapeA = VisualShape.entries[modeIndex % VisualShape.entries.size]
                val shapeB = VisualShape.entries[(modeIndex + 3) % VisualShape.entries.size]
                val colorA = modeIndex % colorNames.size
                val colorB = (colorA + 2) % colorNames.size
                val anomalyIdx = rng.nextInt(total)
                val tiles = List(total) { i ->
                    val r = i / cols
                    val c = i % cols
                    val even = (r + c) % 2 == 0
                    val normal = VisualTile(
                        shape = if (even) shapeA else shapeB,
                        colorIndex = if (even) colorA else colorB
                    )
                    if (i == anomalyIdx) {
                        normal.copy(
                            shape = if (even) shapeB else shapeA,
                            colorIndex = if (scale >= 3) normal.colorIndex else if (even) colorB else colorA
                        )
                    } else {
                        normal
                    }
                }
                GamePuzzle.Observation(
                    levelId = levelId,
                    difficulty = difficulty,
                    title = "Pattern Glitch #$modeIndex",
                    variant = variant,
                    prompt = "This checkerboard follows a strict alternating rule—tap the ONE tile breaking the pattern!",
                    gridRows = rows,
                    gridCols = cols,
                    primaryTiles = tiles,
                    targetIndex = anomalyIdx,
                    hint = "Look at Row ${anomalyIdx / cols + 1}; one tile breaks the alternating rhythm.",
                    explanation = "Tile (${anomalyIdx / cols + 1}, ${anomalyIdx % cols + 1}) violated the alternating checkerboard."
                )
            }
            ObservationVariant.FIND_MISSING_ELEMENT -> {
                // 3x3 Latin grid where every row & column has 3 distinct shapes and 3 distinct colors; bottom-right or random cell is missing!
                val shapes3 = VisualShape.entries.shuffled(rng).take(3)
                val colors3 = (0 until colorNames.size).shuffled(rng).take(3)
                val missingIdx = rng.nextInt(9)
                val tiles = List(9) { i ->
                    val r = i / 3
                    val c = i % 3
                    VisualTile(
                        shape = shapes3[(r + c) % 3],
                        colorIndex = colors3[(r + 2 * c) % 3]
                    )
                }
                val answerTile = tiles[missingIdx]
                val answerLabel = "${colorNames[answerTile.colorIndex]} ${shapeNames[answerTile.shape]}"
                val wrongCandidates = buildList {
                    for (s in shapes3) {
                        for (col in colors3) {
                            val lbl = "${colorNames[col]} ${shapeNames[s]}"
                            if (lbl != answerLabel) add(lbl)
                        }
                    }
                }.shuffled(rng).take(3)
                val options = (wrongCandidates + answerLabel).shuffled(rng)
                GamePuzzle.Observation(
                    levelId = levelId,
                    difficulty = difficulty,
                    title = "Missing Element #$modeIndex",
                    variant = variant,
                    prompt = "Every row and column has each shape & color once. Which element belongs in the '?' slot?",
                    gridRows = 3,
                    gridCols = 3,
                    primaryTiles = tiles,
                    targetIndex = missingIdx,
                    targetDisplayLabel = answerLabel,
                    options = options,
                    correctOptionIndex = options.indexOf(answerLabel),
                    hint = "Check which color AND which shape are missing from Row ${missingIdx / 3 + 1}.",
                    explanation = "Row ${missingIdx / 3 + 1} and Column ${missingIdx % 3 + 1} both need the $answerLabel."
                )
            }
        }
    }
}
