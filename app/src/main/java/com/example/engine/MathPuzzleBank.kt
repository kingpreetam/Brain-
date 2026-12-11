package com.example.engine

import com.example.domain.model.DifficultyTier
import com.example.domain.model.GamePuzzle
import kotlin.random.Random

object MathPuzzleBank {

    fun buildLevel(levelId: Int, modeIndex: Int, difficulty: DifficultyTier): GamePuzzle.Math {
        val rng = Random(levelId * 31337 + modeIndex * 9973)
        val subTypeIdx = (modeIndex - 1) % 7
        val ordinalInType = (modeIndex - 1) / 7 // Strictly unique 0..21 for each subtype!
        val scale = difficulty.ordinal // 0..4

        val subType: String
        val expression: String
        val answer: Int
        val hint: String
        val explanation: String

        when (subTypeIdx) {
            0 -> { // Addition (strictly increasing a by ordinalInType guarantees 100% uniqueness)
                subType = "Addition"
                val a = 15 + ordinalInType * 7 + (ordinalInType % 3)
                val b = 9 + ordinalInType * 4 + rng.nextInt(1, 7)
                if (scale >= 3) {
                    val c = 11 + ordinalInType * 2 + rng.nextInt(1, 9)
                    answer = a + b + c
                    expression = "$a + $b + $c = ?"
                    hint = "First add $a + $b = ${a + b}, then add $c."
                    explanation = "$a + $b = ${a + b}, plus $c equals $answer."
                } else {
                    answer = a + b
                    expression = "$a + $b = ?"
                    hint = "Break $b into tens and ones to add quickly."
                    explanation = "$a + $b = $answer."
                }
            }
            1 -> { // Subtraction (strictly increasing minuend guarantees uniqueness)
                subType = "Subtraction"
                val b = 12 + ordinalInType * 3 + rng.nextInt(1, 6)
                val diff = 14 + ordinalInType * 5 + rng.nextInt(2, 9)
                val a = b + diff
                answer = diff
                expression = "$a − $b = ?"
                hint = "Ask yourself: $b + what equals $a?"
                explanation = "$a − $b = $answer."
            }
            2 -> { // Multiplication (strictly increasing first factor guarantees uniqueness)
                subType = "Multiplication"
                val a = 4 + ordinalInType * 2 // 4, 6, 8, ..., 46 (never repeats!)
                val b = 3 + (ordinalInType % 7) + scale * 2 + rng.nextInt(1, 4)
                answer = a * b
                expression = "$a × $b = ?"
                hint = "Split $b into parts: $a × ${b - 1} + $a."
                explanation = "$a × $b = $answer."
            }
            3 -> { // Exact Division (strictly increasing quotient guarantees uniqueness)
                subType = "Division"
                val divisor = 3 + (ordinalInType % 9) + scale
                val quotient = 6 + ordinalInType * 3 // 6, 9, 12, ..., 69 (never repeats!)
                val dividend = divisor * quotient
                answer = quotient
                expression = "$dividend ÷ $divisor = ?"
                hint = "Multiply $divisor by a number near ${quotient - 1} to reach $dividend."
                explanation = "$divisor × $quotient = $dividend, so $dividend ÷ $divisor = $answer."
            }
            4 -> { // Missing Number (strictly increasing x guarantees uniqueness)
                subType = "Missing Number"
                val x = 5 + ordinalInType * 3 // 5, 8, 11, ..., 68 (never repeats!)
                val k = 3 + (ordinalInType % 6) + scale
                if (scale >= 2) {
                    val offset = 7 + ordinalInType * 2
                    val total = k * x + offset
                    answer = x
                    expression = "$k × ? + $offset = $total"
                    hint = "Subtract $offset from $total first, then divide by $k."
                    explanation = "$total − $offset = ${total - offset}, and ${total - offset} ÷ $k = $answer."
                } else {
                    val b = 13 + ordinalInType * 4
                    val total = x + b
                    answer = x
                    expression = "? + $b = $total"
                    hint = "Subtract $b from $total."
                    explanation = "$total − $b = $answer."
                }
            }
            5 -> { // Number Sequence (strictly increasing start guarantees uniqueness)
                subType = "Number Sequence"
                val start = 3 + ordinalInType * 5 // 3, 8, 13, ..., 108 (never repeats!)
                val step = 3 + (ordinalInType % 7) + scale
                if (scale >= 3) {
                    val n1 = start
                    val n2 = n1 + step
                    val n3 = n2 + step + 2
                    val n4 = n3 + step + 4
                    answer = n4 + step + 6
                    expression = "$n1,  $n2,  $n3,  $n4,  ?"
                    hint = "Notice the gap grows by +2 each step: +$step, +${step + 2}, +${step + 4}..."
                    explanation = "Add ${step + 6} to $n4 to get $answer."
                } else {
                    val n1 = start
                    val n2 = n1 + step
                    val n3 = n2 + step
                    val n4 = n3 + step
                    answer = n4 + step
                    expression = "$n1,  $n2,  $n3,  $n4,  ?"
                    hint = "Find the constant difference between neighboring numbers."
                    explanation = "Each term increases by +$step, so $n4 + $step = $answer."
                }
            }
            else -> { // Mathematical Reasoning (strictly increasing base guarantees uniqueness)
                subType = "Math Reasoning"
                val multiplier = 2 + (ordinalInType % 5) + (scale / 2)
                val base = 7 + ordinalInType * 4 // 7, 11, 15, ..., 91 (never repeats!)
                val bonus = 5 + ordinalInType * 2 + scale
                answer = base * multiplier + bonus
                expression = "A number is $multiplier times $base, plus $bonus. What is it?"
                hint = "Compute $multiplier × $base first, then add $bonus."
                explanation = "$multiplier × $base = ${base * multiplier}; adding $bonus gives $answer."
            }
        }

        val options = LogicPuzzleBank.buildUniqueNumericOptions(answer, rng, minValue = 0)
        val optionStrings = options.map { it.toString() }

        return GamePuzzle.Math(
            levelId = levelId,
            difficulty = difficulty,
            title = "Math Level #$modeIndex",
            subType = subType,
            expression = expression,
            options = optionStrings,
            correctIndex = options.indexOf(answer),
            exactAnswer = answer.toString(),
            hint = hint,
            explanation = explanation
        )
    }
}
