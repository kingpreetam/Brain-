package com.example

import com.example.domain.model.DifficultyTier
import com.example.domain.model.GameMode
import com.example.domain.model.GamePuzzle
import com.example.domain.model.MemoryVariant
import com.example.domain.model.ObservationVariant
import com.example.domain.model.WordVariant
import com.example.engine.LevelEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BrainBattleEngineTest {

    @Test
    fun `validate all 1200 levels across all 8 game modes sequentially`() {
        assertEquals(150, LevelEngine.LEVELS_PER_MODE)
        assertEquals(1200, LevelEngine.TOTAL_LEVELS)

        val storageIds = mutableSetOf<Int>()
        val logicQuestions = mutableSetOf<String>()
        val mathExpressions = mutableSetOf<String>()
        val wordAnswers = mutableSetOf<String>()

        for (mode in GameMode.entries) {
            val allModeLevels = LevelEngine.getLevelsFor(mode)
            assertEquals((1..150).toList(), allModeLevels)

            for (levelNumber in 1..LevelEngine.LEVELS_PER_MODE) {
                val sid = LevelEngine.storageId(mode, levelNumber)
                assertTrue("Storage ID must be unique for $mode lv $levelNumber", storageIds.add(sid))

                val puzzle = LevelEngine.getPuzzle(mode, levelNumber)
                assertEquals(levelNumber, puzzle.levelId)
                assertEquals(mode, puzzle.mode)
                assertEquals(LevelEngine.difficultyForLevel(levelNumber), puzzle.difficulty)
                assertTrue("Hint must not be blank on $mode lv $levelNumber", puzzle.hint.isNotBlank())
                assertTrue("Explanation must not be blank on $mode lv $levelNumber", puzzle.explanation.isNotBlank())

                // Verify nextLevelNumber never skips and advances strictly by +1
                val expectedNext = if (levelNumber < 150) levelNumber + 1 else null
                assertEquals(expectedNext, LevelEngine.nextLevelNumber(levelNumber))

                when (puzzle) {
                    is GamePuzzle.Logic -> {
                        assertEquals(4, puzzle.options.size)
                        assertTrue(puzzle.correctIndex in puzzle.options.indices)
                        assertTrue("Duplicate Logic question at lv $levelNumber: ${puzzle.question}", logicQuestions.add(puzzle.question))
                    }
                    is GamePuzzle.Math -> {
                        assertEquals(4, puzzle.options.size)
                        assertEquals(4, puzzle.options.toSet().size)
                        assertTrue(puzzle.correctIndex in puzzle.options.indices)
                        assertEquals(puzzle.exactAnswer, puzzle.options[puzzle.correctIndex])
                        assertTrue("Duplicate Math expression at lv $levelNumber: ${puzzle.expression}", mathExpressions.add(puzzle.expression))
                    }
                    is GamePuzzle.Memory -> {
                        assertTrue(puzzle.memorizeSeconds >= 3)
                        when (puzzle.variant) {
                            MemoryVariant.REMEMBER_NUMBERS -> assertTrue(puzzle.numberTarget.length in 4..9)
                            MemoryVariant.REMEMBER_COLORS, MemoryVariant.REPEAT_SEQUENCE -> assertTrue(puzzle.colorSequence.size >= 3)
                            MemoryVariant.REMEMBER_POSITIONS -> assertTrue(puzzle.targetPositions.size >= 3)
                            MemoryVariant.MATCH_PAIRS -> assertEquals(0, puzzle.pairSymbols.size % 2)
                        }
                    }
                    is GamePuzzle.Observation -> {
                        assertEquals(puzzle.gridRows * puzzle.gridCols, puzzle.primaryTiles.size)
                        assertTrue(puzzle.targetIndex in puzzle.primaryTiles.indices)
                        if (puzzle.variant == ObservationVariant.IDENTIFY_DIFFERENCE) {
                            assertEquals(puzzle.primaryTiles.size, puzzle.comparisonTiles.size)
                            assertNotEquals(puzzle.primaryTiles[puzzle.targetIndex], puzzle.comparisonTiles[puzzle.targetIndex])
                        }
                        if (puzzle.variant == ObservationVariant.FIND_MISSING_ELEMENT) {
                            assertEquals(4, puzzle.options.size)
                            assertTrue(puzzle.correctOptionIndex in puzzle.options.indices)
                        }
                    }
                    is GamePuzzle.Speed -> {
                        assertTrue(puzzle.questions.size in 3..6)
                        assertTrue(puzzle.totalSeconds >= 16)
                        puzzle.questions.forEach { q ->
                            assertEquals(4, q.options.size)
                            assertTrue(q.correctIndex in q.options.indices)
                        }
                    }
                    is GamePuzzle.OddOneOut -> {
                        assertTrue(puzzle.tiles.size in 4..9)
                        assertTrue(puzzle.oddIndex in puzzle.tiles.indices)
                    }
                    is GamePuzzle.Word -> {
                        assertTrue(puzzle.answerWord.isNotBlank())
                        if (puzzle.variant == WordVariant.UNSCRAMBLE || puzzle.variant == WordVariant.MISSING_LETTERS) {
                            assertTrue(puzzle.letterTiles.size >= puzzle.answerWord.length)
                        } else {
                            assertEquals(4, puzzle.options.size)
                            assertTrue(puzzle.correctOptionIndex in puzzle.options.indices)
                        }
                        assertTrue("Duplicate Word level at lv $levelNumber", wordAnswers.add(puzzle.explanation))
                    }
                    is GamePuzzle.Pattern -> {
                        assertTrue(puzzle.sequenceTiles.any { it == null })
                        assertEquals(4, puzzle.optionTiles.size)
                        assertTrue(puzzle.correctIndex in puzzle.optionTiles.indices)
                    }
                }
            }
        }

        assertEquals(1200, storageIds.size)

        // Verify per-mode difficulty tier boundaries (no gaps, strictly contiguous 1..150)
        assertEquals(DifficultyTier.EASY, LevelEngine.difficultyForLevel(1))
        assertEquals(DifficultyTier.EASY, LevelEngine.difficultyForLevel(20))
        assertEquals(DifficultyTier.MEDIUM, LevelEngine.difficultyForLevel(21))
        assertEquals(DifficultyTier.MEDIUM, LevelEngine.difficultyForLevel(50))
        assertEquals(DifficultyTier.HARD, LevelEngine.difficultyForLevel(51))
        assertEquals(DifficultyTier.HARD, LevelEngine.difficultyForLevel(90))
        assertEquals(DifficultyTier.EXPERT, LevelEngine.difficultyForLevel(91))
        assertEquals(DifficultyTier.EXPERT, LevelEngine.difficultyForLevel(130))
        assertEquals(DifficultyTier.MASTER, LevelEngine.difficultyForLevel(131))
        assertEquals(DifficultyTier.MASTER, LevelEngine.difficultyForLevel(138))
        assertEquals(DifficultyTier.MASTER, LevelEngine.difficultyForLevel(139))
        assertEquals(DifficultyTier.MASTER, LevelEngine.difficultyForLevel(150))
    }

    @Test
    fun `daily challenge rotates across dates deterministically`() {
        val d1 = LevelEngine.getDailyChallengeTarget("2026-12-10")
        val d1Repeat = LevelEngine.getDailyChallengeTarget("2026-12-10")
        val d2 = LevelEngine.getDailyChallengeTarget("2026-12-11")
        assertEquals(d1, d1Repeat)
        assertNotEquals(d1, d2)
        assertTrue(d1.second in 21..130)
    }
}
