package com.example.engine

import com.example.domain.model.DifficultyTier
import com.example.domain.model.GamePuzzle
import kotlin.random.Random

object LogicPuzzleBank {

    private data class CuratedLogic(
        val badge: String,
        val question: String,
        val options: List<String>,
        val correctIndex: Int,
        val hint: String,
        val explanation: String
    )

    private val curatedBank: List<CuratedLogic> = listOf(
        CuratedLogic("Brain Teaser", "If you pass the person in 2nd place in a race, what place are you in?", listOf("1st place", "2nd place", "3rd place", "4th place"), 1, "You took their spot, not the leader's.", "Passing 2nd place puts you in 2nd place."),
        CuratedLogic("Logical Deduction", "All Bloops are Razzies and all Razzies are Lazzies. Are all Bloops definitely Lazzies?", listOf("Yes, definitely", "No, never", "Only some", "Cannot tell"), 0, "Follow the chain: A → B → C.", "By transitivity, if A ⊂ B and B ⊂ C, then A ⊂ C."),
        CuratedLogic("Tricky Math Logic", "A bat and a ball cost $1.10 total. The bat costs $1.00 more than the ball. How much is the ball?", listOf("$0.10", "$0.05", "$0.15", "$0.01"), 1, "Check if $1.00 more than your answer adds up to $1.10.", "Ball = $0.05, Bat = $1.05; total = $1.10."),
        CuratedLogic("Calendar Logic", "Which month of the year has 28 days?", listOf("Only February", "February and April", "All 12 months", "Only leap years"), 2, "Think literally—does March have at least 28 days?", "Every month has at least 28 days."),
        CuratedLogic("Family Logic", "David's father has three sons: Snap, Crackle, and ___?", listOf("Pop", "David", "Sam", "Chris"), 1, "Re-read the very first two words.", "The question starts with 'David's father', so the third son is David."),
        CuratedLogic("Riddle Logic", "A farmer has 17 sheep. All but 9 run away. How many sheep are left?", listOf("8", "9", "17", "0"), 1, "'All but 9' means 9 stayed behind.", "Exactly 9 sheep did not run away."),
        CuratedLogic("Spatial Logic", "A rooster lays an egg on top of a slanted barn roof. Which way does it roll?", listOf("Left", "Right", "Straight down", "Roosters don't lay eggs"), 3, "Think about the bird itself.", "Roosters are male chickens and do not lay eggs."),
        CuratedLogic("Order Logic", "Maya is taller than Leo. Leo is taller than Sam. Who is the shortest?", listOf("Maya", "Leo", "Sam", "Maya and Sam"), 2, "Order them from tallest to shortest.", "Maya > Leo > Sam, so Sam is the shortest."),
        CuratedLogic("Time Logic", "If it takes 5 machines 5 minutes to make 5 widgets, how long do 100 machines take to make 100 widgets?", listOf("100 minutes", "20 minutes", "5 minutes", "1 minute"), 2, "How long does 1 machine take to make 1 widget?", "Each machine takes 5 minutes per widget, so 100 working together still take 5 minutes."),
        CuratedLogic("Growth Logic", "A lily pad doubles in size every day. It covers a pond on day 48. When was the pond half full?", listOf("Day 24", "Day 47", "Day 46", "Day 36"), 1, "Work backward one day from full.", "Because it doubles daily, half full is just one day before day 48: day 47."),
        CuratedLogic("Direction Logic", "You walk 10m North, 10m East, 10m South, then 10m West. How far are you from the start?", listOf("40m", "20m", "10m", "0m"), 3, "Trace the square you just walked.", "You formed a closed square and returned to the exact starting point."),
        CuratedLogic("Classic Teaser", "What weighs more: a kilogram of steel or a kilogram of feathers?", listOf("Steel", "Feathers", "Both weigh the same", "Depends on size"), 2, "Read the unit of measurement carefully.", "Both are exactly one kilogram."),
        CuratedLogic("Number Logic", "How many times can you subtract 5 from 25?", listOf("5 times", "Once", "4 times", "25 times"), 1, "After the first subtraction, what number do you have?", "Only once—after that you are subtracting from 20, not 25."),
        CuratedLogic("Clock Logic", "If the time is 3:15, what is the angle between the hour and minute hands?", listOf("0°", "7.5°", "15°", "30°"), 1, "The hour hand moves slightly past 3 by 3:15.", "In 15 minutes the hour hand moves 1/4 of 30° = 7.5°."),
        CuratedLogic("Truth Teller", "Alex says 'I always lie.' Can Alex be telling the truth?", listOf("Yes", "No, it's a paradox", "Only on Mondays", "Always"), 1, "If it were true, then he wouldn't always lie.", "It creates a contradiction, so the statement cannot be true."),
        CuratedLogic("Grouping Logic", "Every square is a rectangle, and every rectangle has 4 right angles. Therefore:", listOf("Every rectangle is a square", "Every square has 4 right angles", "Some squares have 3 angles", "No rectangle is a square"), 1, "Apply the property of rectangles to squares.", "Since squares are rectangles, they inherit having 4 right angles."),
        CuratedLogic("Coin Logic", "Two coins add up to 30 cents. One of them is NOT a nickel. What are the two coins?", listOf("Quarter and Nickel", "Dime and Dime", "Quarter and Penny", "Two Nickels"), 0, "Only ONE of them is not a nickel.", "The quarter is not a nickel; the other coin IS a nickel (25¢ + 5¢ = 30¢)."),
        CuratedLogic("Door Logic", "You have 3 boxes: Apples, Oranges, and Mixed. ALL labels are wrong. How many fruit must you pick to label all 3 correctly?", listOf("1 fruit", "2 fruits", "3 fruits", "4 fruits"), 0, "Start by picking from the box labeled 'Mixed'.", "Picking 1 fruit from 'Mixed' reveals its true pure fruit, forcing the other two labels."),
        CuratedLogic("Mirror Logic", "When you raise your right hand in front of a flat mirror, which side of your reflection moves?", listOf("Reflection's left side", "Reflection's right side", "Both hands", "Neither"), 0, "Imagine standing inside the mirror facing outward.", "The mirror flips front-to-back, making your right side look like the reflection's left."),
        CuratedLogic("Switch Logic", "A room has 1 bulb and 3 switches outside. You may enter once. How can you tell which switch controls it?", listOf("Turn all 3 on", "Leave one on briefly to warm the bulb", "Flip switches rapidly", "Impossible"), 1, "Light bulbs produce both light and heat.", "Leave Switch 1 on for a few minutes, turn it off, turn Switch 2 on, then check light & warmth."),
        CuratedLogic("Bridge Logic", "If 3 cats catch 3 mice in 3 minutes, how many cats catch 100 mice in 100 minutes?", listOf("100 cats", "33 cats", "3 cats", "1 cat"), 2, "How many mice does 1 cat catch in 3 minutes?", "Each cat catches 1 mouse every 3 minutes, so 3 cats catch 100 mice in 100 minutes."),
        CuratedLogic("Age Logic", "When Emma was 6, her brother was half her age. Now Emma is 40. How old is her brother?", listOf("20", "37", "34", "38"), 1, "The age gap never changes.", "Her brother is 3 years younger, so 40 - 3 = 37."),
        CuratedLogic("Sequence Logic", "J, F, M, A, M, J, J, ___. What letter comes next?", listOf("S", "O", "A", "N"), 2, "Think of the calendar.", "First letters of months: January through July, next is August (A)."),
        CuratedLogic("Letter Logic", "O, T, T, F, F, S, S, ___. What letter comes next?", listOf("E", "N", "T", "F"), 0, "Say the counting numbers out loud.", "One, Two, Three, Four, Five, Six, Seven, Eight (E)."),
        CuratedLogic("Water Jug Logic", "You have a 5L jug and a 3L jug. What is the minimum pours to measure exactly 4L?", listOf("2 steps", "4 steps", "6 steps", "Impossible"), 2, "Fill 5L -> pour into 3L (leaves 2L) -> empty 3L -> move 2L -> fill 5L -> top up 3L.", "Six standard transfer actions yield exactly 4L in the 5L jug."),
        CuratedLogic("Set Logic", "In a class of 30, 18 play chess and 15 play piano. Every student plays at least one. How many play both?", listOf("3", "5", "12", "15"), 0, "Add 18 + 15 and compare with 30.", "18 + 15 - 30 = 3 students play both."),
        CuratedLogic("Probability Logic", "A bag has 4 red socks and 4 blue socks. In the dark, what is the fewest socks you must pull to guarantee a matching pair?", listOf("2", "3", "4", "5"), 1, "Use the Pigeonhole Principle with 2 colors.", "With 2 colors, pulling 3 socks guarantees at least two share a color."),
        CuratedLogic("Weight Logic", "You have 8 identical balls, 1 is heavier. Using a balance scale, what is the fewest weighings to guarantee finding it?", listOf("1", "2", "3", "4"), 1, "Split into groups of 3, 3, and 2.", "Weigh 3 vs 3; then weigh 1 vs 1 from the heavier group—only 2 weighings needed."),
        CuratedLogic("Code Logic", "If CAT = 24 and DOG = 26 (using A=1..Z=26), what does BAT equal?", listOf("21", "23", "25", "22"), 1, "B is one less than C.", "B(2) + A(1) + T(20) = 23."),
        CuratedLogic("Logic Gate", "If 'It is raining' implies 'The street is wet', and the street is NOT wet, what must be true?", listOf("It is raining", "It is NOT raining", "It might be raining", "The street is icy"), 1, "Use the contrapositive rule.", "If P → Q and not Q, then definitely not P (it is not raining).")
    )

    private val names = listOf(
        "Ava", "Liam", "Nora", "Zane", "Mila", "Owen", "Kira", "Ezra",
        "Luna", "Theo", "Maya", "Jude", "Iris", "Hugo", "Cora", "Finn",
        "Aria", "Milo", "Sora", "Omar", "Jade", "Nico", "Tessa", "Vince"
    )
    private val days = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")
    private val compassDirs = listOf("North", "East", "South", "West")
    private val artifacts = listOf(
        "emerald", "sapphire", "ruby", "topaz", "amber", "quartz", "jade", "opal",
        "diamond", "pearl", "garnet", "citrine", "onyx", "turquoise", "amethyst",
        "obsidian", "beryl", "zircon", "malachite", "moonstone", "sunstone", "peridot"
    )
    private val cipherWords = listOf(
        "BRAIN", "LOGIC", "SPARK", "SMART", "THINK", "PULSE", "QUEST", "FOCUS",
        "POWER", "NEXUS", "PRISM", "SOLVE", "ORBIT", "COMET", "FLAME", "SHARP",
        "SKILL", "MATCH", "CROWN", "TRAIL", "VIGOR", "GLEAM"
    )
    private val landmarks = listOf(
        "Clock Tower", "Harbor Gate", "Star Plaza", "North Bridge", "Crystal Arch",
        "Solar Dome", "Pine Square", "Metro Hub", "Beacon Hill", "Coral Pier",
        "Amber Court", "Prism Hall", "Summit Point", "River Crossing", "Aurora Park",
        "Echo Station", "Falcon Ridge", "Emerald Walk", "Zenith Plaza", "Quasar Gate",
        "Comet Lane", "Atlas Point"
    )

    fun buildLevel(levelId: Int, modeIndex: Int, difficulty: DifficultyTier): GamePuzzle.Logic {
        if (modeIndex <= curatedBank.size) {
            val c = curatedBank[modeIndex - 1]
            return GamePuzzle.Logic(
                levelId = levelId,
                difficulty = difficulty,
                title = "Logic Case #$modeIndex",
                categoryBadge = c.badge,
                question = c.question,
                options = c.options,
                correctIndex = c.correctIndex,
                hint = c.hint,
                explanation = c.explanation
            )
        }

        val rng = Random(levelId * 7919 + modeIndex * 104729)
        val genOffset = modeIndex - curatedBank.size - 1
        val template = genOffset % 6
        val ordinal = genOffset / 6 // Strictly unique 0..19 per template!
        val tierScale = difficulty.ordinal + 1

        return when (template) {
            0 -> buildOrderDeduction(levelId, modeIndex, ordinal, difficulty, rng)
            1 -> buildCalendarDeduction(levelId, modeIndex, ordinal, difficulty, rng)
            2 -> buildVennDeduction(levelId, modeIndex, ordinal, difficulty, rng)
            3 -> buildDirectionTurnDeduction(levelId, modeIndex, ordinal, difficulty, rng, tierScale)
            4 -> buildTruthBoxDeduction(levelId, modeIndex, ordinal, difficulty, rng)
            else -> buildCodeWordDeduction(levelId, modeIndex, ordinal, difficulty, rng, tierScale)
        }
    }

    private fun buildOrderDeduction(
        levelId: Int,
        modeIndex: Int,
        ordinal: Int,
        difficulty: DifficultyTier,
        rng: Random
    ): GamePuzzle.Logic {
        val start = (ordinal * 3) % names.size
        val picked = List(4) { i -> names[(start + i * 2) % names.size] }
        val (a, b, c, d) = picked
        val askHighest = ordinal % 2 == 0
        val metric = listOf(
            "scored higher than",
            "finished faster than",
            "climbed higher than",
            "collected more stars than",
            "solved more puzzles than"
        )[ordinal % 5]
        val question = "Round ${ordinal + 1}: $a $metric $b. $c $metric $d. $b $metric $c. Who ranked ${if (askHighest) "1st (highest)" else "4th (lowest)"}?"
        val options = picked.shuffled(rng)
        val correct = if (askHighest) a else d
        return GamePuzzle.Logic(
            levelId = levelId,
            difficulty = difficulty,
            title = "Rank Deduction #$modeIndex",
            categoryBadge = "Ordering",
            question = question,
            options = options,
            correctIndex = options.indexOf(correct),
            hint = "Chain the clues together: $a > $b > $c > $d.",
            explanation = "The full order from highest to lowest is $a, $b, $c, $d—so $correct is ${if (askHighest) "1st" else "4th"}."
        )
    }

    private fun buildCalendarDeduction(
        levelId: Int,
        modeIndex: Int,
        ordinal: Int,
        difficulty: DifficultyTier,
        rng: Random
    ): GamePuzzle.Logic {
        val startIdx = ordinal % days.size
        val offset = 9 + ordinal * 4 // Strictly unique day count 9, 13, 17, ..., 85
        val forward = ordinal % 2 == 0
        val targetIdx = if (forward) (startIdx + offset) % 7 else ((startIdx - offset) % 7 + 7) % 7
        val targetDay = days[targetIdx]
        val question = "If today is ${days[startIdx]}, what day of the week ${if (forward) "will it be $offset days from now" else "was it $offset days ago"}?"
        val distractors = days.filter { it != targetDay }.shuffled(rng).take(3)
        val options = (distractors + targetDay).shuffled(rng)
        val rem = offset % 7
        return GamePuzzle.Logic(
            levelId = levelId,
            difficulty = difficulty,
            title = "Calendar Shift #$modeIndex",
            categoryBadge = "Day Logic",
            question = question,
            options = options,
            correctIndex = options.indexOf(targetDay),
            hint = "Divide $offset by 7 and use the remainder ($rem).",
            explanation = "$offset mod 7 = $rem. Shifting $rem days ${if (forward) "forward" else "back"} from ${days[startIdx]} lands on $targetDay."
        )
    }

    private fun buildVennDeduction(
        levelId: Int,
        modeIndex: Int,
        ordinal: Int,
        difficulty: DifficultyTier,
        rng: Random
    ): GamePuzzle.Logic {
        val total = 26 + ordinal * 3 // Strictly unique group sizes 26, 29, 32, ..., 83
        val both = 4 + (ordinal % 9)
        val onlyA = 7 + (ordinal % 10)
        val onlyB = total - both - onlyA
        val countA = onlyA + both
        val countB = onlyB + both
        val clubA = listOf("Robotics", "Chess", "Coding", "Astronomy", "Art")[ordinal % 5]
        val clubB = listOf("Music", "Debate", "Drama", "Tennis", "Quiz")[(ordinal + 2) % 5]
        val question = "In a group of $total players, $countA join $clubA and $countB join $clubB. Everyone joins at least one club. How many join BOTH?"
        val correct = both
        val options = buildUniqueNumericOptions(correct, rng, minValue = 1)
        return GamePuzzle.Logic(
            levelId = levelId,
            difficulty = difficulty,
            title = "Overlap Logic #$modeIndex",
            categoryBadge = "Set Reasoning",
            question = question,
            options = options.map { "$it players" },
            correctIndex = options.indexOf(correct),
            hint = "Add both club sizes ($countA + $countB) and subtract the total ($total).",
            explanation = "$countA + $countB - $total = $both players are counted in both clubs."
        )
    }

    private fun buildDirectionTurnDeduction(
        levelId: Int,
        modeIndex: Int,
        ordinal: Int,
        difficulty: DifficultyTier,
        rng: Random,
        tierScale: Int
    ): GamePuzzle.Logic {
        val start = ordinal % 4
        val landmark = landmarks[ordinal % landmarks.size]
        val turns = List(2 + (tierScale.coerceAtMost(3))) { if (rng.nextBoolean()) 1 else -1 }
        val turnLabels = turns.map { if (it == 1) "90° Right" else "90° Left" }
        val finalDir = ((start + turns.sum()) % 4 + 4) % 4
        val answer = compassDirs[finalDir]
        val question = "At $landmark, you start facing ${compassDirs[start]}. You turn ${turnLabels.joinToString(", then ")}. Which direction are you facing now?"
        val options = compassDirs.shuffled(rng)
        return GamePuzzle.Logic(
            levelId = levelId,
            difficulty = difficulty,
            title = "Compass Logic #$modeIndex",
            categoryBadge = "Spatial",
            question = question,
            options = options,
            correctIndex = options.indexOf(answer),
            hint = "Each Right turn moves clockwise (N→E→S→W); each Left moves counter-clockwise.",
            explanation = "Starting ${compassDirs[start]} at $landmark and applying the turns ends facing $answer."
        )
    }

    private fun buildTruthBoxDeduction(
        levelId: Int,
        modeIndex: Int,
        ordinal: Int,
        difficulty: DifficultyTier,
        rng: Random
    ): GamePuzzle.Logic {
        val gem = artifacts[ordinal % artifacts.size] // Strictly unique artifact per puzzle!
        val boxes = listOf("Box A", "Box B", "Box C")
        val trueBoxIdx = rng.nextInt(3)
        val bA = boxes[trueBoxIdx]
        val bB = boxes[(trueBoxIdx + 1) % 3]
        val bC = boxes[(trueBoxIdx + 2) % 3]
        val statements = listOf(
            "Clue 1: The $gem is in $bA.",
            "Clue 2: The $gem is NOT in $bB.",
            "Clue 3: The $gem is NOT in $bA."
        ).shuffled(rng)
        val question = "One hidden $gem is inside $bA, $bB, or $bC. Exactly ONE clue is true:\n${statements.joinToString("\n")}\nWhere is the $gem?"
        val options = listOf(bA, bB, bC, "None of them").shuffled(rng)
        return GamePuzzle.Logic(
            levelId = levelId,
            difficulty = difficulty,
            title = "Truth Vault #$modeIndex",
            categoryBadge = "Truth Logic",
            question = question,
            options = options,
            correctIndex = options.indexOf(bB),
            hint = "Test each box one by one and count how many clues become true.",
            explanation = "Only when the $gem is in $bB is exactly one clue true ('not in $bA')."
        )
    }

    private fun buildCodeWordDeduction(
        levelId: Int,
        modeIndex: Int,
        ordinal: Int,
        difficulty: DifficultyTier,
        rng: Random,
        tierScale: Int
    ): GamePuzzle.Logic {
        val shift = 1 + (ordinal % 4) + (tierScale / 2)
        val target = cipherWords[ordinal % cipherWords.size] // Strictly unique target word per puzzle!
        val sample = cipherWords[(ordinal + 7) % cipherWords.size]
        fun encode(w: String): String = w.map { ch ->
            val idx = ((ch - 'A') + shift) % 26
            ('A' + idx)
        }.joinToString("")
        val correct = encode(target)
        val wrong1 = target.map { ch -> ('A' + ((ch - 'A') + shift + 1) % 26) }.joinToString("")
        val wrong2 = target.map { ch -> ('A' + ((ch - 'A') + shift + 25) % 26) }.joinToString("")
        val wrong3 = target.map { ch -> ('A' + ((ch - 'A') + shift + 2) % 26) }.joinToString("")
        val options = listOf(correct, wrong1, wrong2, wrong3).distinct().let { list ->
            if (list.size == 4) list.shuffled(rng) else listOf(correct, "X${correct.drop(1)}", "Z${correct.drop(1)}", "Q${correct.drop(1)}").shuffled(rng)
        }
        return GamePuzzle.Logic(
            levelId = levelId,
            difficulty = difficulty,
            title = "Cipher Logic #$modeIndex",
            categoryBadge = "Cipher",
            question = "In a letter code, $sample becomes ${encode(sample)}. Using the exact same rule, what does $target become?",
            options = options,
            correctIndex = options.indexOf(correct),
            hint = "Each letter shifts forward by +$shift step(s) in the alphabet.",
            explanation = "Shifting every letter of $target forward by $shift produces $correct."
        )
    }

    internal fun buildUniqueNumericOptions(correct: Int, rng: Random, minValue: Int = Int.MIN_VALUE): List<Int> {
        val set = linkedSetOf(correct)
        val deltas = listOf(-4, -3, -2, -1, 1, 2, 3, 4, 5, -5, 6, 8, -6, 10, -10).shuffled(rng)
        for (d in deltas) {
            if (set.size >= 4) break
            val candidate = correct + d
            if (candidate >= minValue) set.add(candidate)
        }
        var extra = 1
        while (set.size < 4) {
            val candidate = correct + extra
            if (candidate >= minValue) set.add(candidate)
            extra++
        }
        return set.toList().shuffled(rng)
    }
}
