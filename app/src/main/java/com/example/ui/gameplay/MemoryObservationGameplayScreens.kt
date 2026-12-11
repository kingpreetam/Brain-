package com.example.ui.gameplay

import android.app.Activity
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.GamePuzzle
import com.example.domain.model.MemoryVariant
import com.example.domain.model.ObservationVariant
import com.example.ui.components.PrimaryGradientButton
import com.example.ui.components.TilePaletteColors
import com.example.ui.components.VisualTileGraphic
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldSpark
import com.example.ui.theme.ModeMemoryColor
import com.example.ui.theme.ModeObservationColor
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.SuccessGreen
import kotlinx.coroutines.delay

@Composable
fun MemoryGameplayScreen(
    puzzle: GamePuzzle.Memory,
    isDailyChallenge: Boolean,
    hintsOwned: Int,
    brainCoins: Int,
    onSpendHint: ((Boolean, String) -> Unit) -> Unit,
    onWatchRewardedForHints: (Activity?) -> Unit,
    onWrongAttempt: () -> Unit,
    onCompleted: (elapsedSeconds: Int, mistakes: Int, usedHint: Boolean) -> Unit,
    onExit: () -> Unit
) {
    var phaseMemorize by remember(puzzle.levelId) { mutableStateOf(true) }
    var memCountdown by remember(puzzle.levelId) { mutableIntStateOf(puzzle.memorizeSeconds) }
    var elapsedSeconds by remember(puzzle.levelId) { mutableIntStateOf(0) }
    var isPaused by remember(puzzle.levelId) { mutableStateOf(false) }
    var mistakes by remember(puzzle.levelId) { mutableIntStateOf(0) }
    var solved by remember(puzzle.levelId) { mutableStateOf(false) }
    var revealedHint by remember(puzzle.levelId) { mutableStateOf<String?>(null) }
    var feedback by remember(puzzle.levelId) { mutableStateOf<String?>(null) }
    var isError by remember(puzzle.levelId) { mutableStateOf(false) }

    // Variant-specific interactive state
    var typedNumber by remember(puzzle.levelId) { mutableStateOf("") }
    var colorInput by remember(puzzle.levelId) { mutableStateOf(listOf<Int>()) }
    var activeFlashStep by remember(puzzle.levelId) { mutableIntStateOf(-1) }
    var selectedGridCells by remember(puzzle.levelId) { mutableStateOf(setOf<Int>()) }
    var matchedPairIndices by remember(puzzle.levelId) { mutableStateOf(setOf<Int>()) }
    var flippedCards by remember(puzzle.levelId) { mutableStateOf(listOf<Int>()) }
    var restartNonce by remember(puzzle.levelId) { mutableIntStateOf(0) }

    // Memorize phase countdown & color pulse animation
    LaunchedEffect(puzzle.levelId, restartNonce, isPaused) {
        if (phaseMemorize) {
            if (puzzle.variant == MemoryVariant.REMEMBER_COLORS || puzzle.variant == MemoryVariant.REPEAT_SEQUENCE) {
                for (step in puzzle.colorSequence.indices) {
                    while (isPaused) delay(150)
                    activeFlashStep = step
                    delay(650)
                    activeFlashStep = -1
                    delay(200)
                }
                phaseMemorize = false
            } else {
                while (memCountdown > 0) {
                    if (!isPaused) {
                        delay(1000)
                        memCountdown--
                    } else {
                        delay(150)
                    }
                }
                phaseMemorize = false
            }
        }
    }

    // Active play timer after memorize phase finishes
    LaunchedEffect(puzzle.levelId, phaseMemorize, isPaused, solved) {
        while (!phaseMemorize && !isPaused && !solved) {
            delay(1000)
            elapsedSeconds++
        }
    }

    // Resolve pair matching flip delay
    LaunchedEffect(flippedCards) {
        if (flippedCards.size == 2) {
            val (first, second) = flippedCards
            delay(500)
            if (puzzle.pairSymbols[first] == puzzle.pairSymbols[second]) {
                val updated = matchedPairIndices + first + second
                matchedPairIndices = updated
                flippedCards = emptyList()
                feedback = "Pair matched! (${updated.size / 2}/${puzzle.pairSymbols.size / 2})"
                isError = false
                if (updated.size == puzzle.pairSymbols.size) {
                    solved = true
                    onCompleted(elapsedSeconds, mistakes, revealedHint != null)
                }
            } else {
                mistakes++
                flippedCards = emptyList()
                feedback = "Not a match—remember those two positions!"
                isError = true
                onWrongAttempt()
            }
        }
    }

    val scoreEst = (puzzle.difficulty.basePoints + ((puzzle.difficulty.timeAllowanceSeconds - elapsedSeconds).coerceAtLeast(0) * 5) - mistakes * 15)
        .coerceAtLeast(puzzle.difficulty.basePoints / 2)

    GameplayScaffold(
        levelId = puzzle.levelId,
        mode = puzzle.mode,
        difficulty = puzzle.difficulty,
        isDailyChallenge = isDailyChallenge,
        timerText = if (phaseMemorize) "Peek ${memCountdown}s" else "${elapsedSeconds}s",
        timerProgress = if (phaseMemorize) memCountdown.toFloat() / puzzle.memorizeSeconds.coerceAtLeast(1) else null,
        scoreEstimate = scoreEst,
        hintsOwned = hintsOwned,
        brainCoins = brainCoins,
        revealedHint = revealedHint,
        feedbackMessage = feedback,
        isErrorFeedback = isError,
        isPaused = isPaused,
        onTogglePause = { isPaused = it },
        onRequestHint = {
            onSpendHint { ok, msg ->
                if (ok) {
                    revealedHint = puzzle.hint
                    // Grant a brief peek on memory recall hints!
                    if (!phaseMemorize && puzzle.variant != MemoryVariant.MATCH_PAIRS) {
                        memCountdown = 2
                        phaseMemorize = true
                        restartNonce++
                    }
                    feedback = "$msg · Quick peek enabled!"
                    isError = false
                } else {
                    feedback = msg
                    isError = true
                }
            }
        },
        onWatchRewardedForHints = onWatchRewardedForHints,
        onRestart = {
            phaseMemorize = true
            memCountdown = puzzle.memorizeSeconds
            elapsedSeconds = 0
            mistakes = 0
            solved = false
            typedNumber = ""
            colorInput = emptyList()
            selectedGridCells = emptySet()
            matchedPairIndices = emptySet()
            flippedCards = emptyList()
            revealedHint = null
            feedback = null
            restartNonce++
        },
        onExit = onExit
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                border = BorderStroke(1.2.dp, ModeMemoryColor.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Filled.Visibility, contentDescription = null, tint = ModeMemoryColor, modifier = Modifier.size(18.dp))
                        Text(
                            text = if (phaseMemorize) "MEMORIZE NOW" else "YOUR TURN · RECALL!",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (phaseMemorize) SolarAmber else ElectricCyan
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = puzzle.prompt,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )
                }
            }

            when (puzzle.variant) {
                MemoryVariant.REMEMBER_NUMBERS -> {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                        border = BorderStroke(1.5.dp, if (phaseMemorize) SolarAmber else ModeMemoryColor),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (phaseMemorize) puzzle.numberTarget.toList().joinToString(" ")
                            else typedNumber.padEnd(puzzle.numberTarget.length, '•').toList().joinToString(" "),
                            style = MaterialTheme.typography.displayMedium.copy(fontFamily = MonoFontFamily, letterSpacing = 4.sp),
                            color = if (phaseMemorize) SolarAmber else ElectricCyan,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 22.dp)
                        )
                    }

                    if (!phaseMemorize) {
                        val rows = listOf(
                            listOf("1", "2", "3"),
                            listOf("4", "5", "6"),
                            listOf("7", "8", "9"),
                            listOf("C", "0", "DEL")
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            rows.forEach { row ->
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    row.forEach { key ->
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(52.dp)
                                                .clickable(enabled = !solved) {
                                                    when (key) {
                                                        "C" -> typedNumber = ""
                                                        "DEL" -> typedNumber = typedNumber.dropLast(1)
                                                        else -> if (typedNumber.length < puzzle.numberTarget.length) typedNumber += key
                                                    }
                                                }
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                if (key == "DEL") Icon(Icons.AutoMirrored.Filled.Backspace, contentDescription = "Delete")
                                                else Text(key, style = MaterialTheme.typography.titleLarge.copy(fontFamily = MonoFontFamily))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                MemoryVariant.REMEMBER_COLORS, MemoryVariant.REPEAT_SEQUENCE -> {
                    val padCount = if (puzzle.variant == MemoryVariant.REMEMBER_COLORS) 6 else 4
                    val cols = if (padCount == 6) 3 else 2
                    val rows = padCount / cols

                    // Progress dots
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        puzzle.colorSequence.forEachIndexed { idx, colorIdx ->
                            val filled = if (phaseMemorize) idx <= activeFlashStep else idx < colorInput.size
                            val dotColor = if (filled) {
                                val shownIdx = if (phaseMemorize) colorIdx else colorInput[idx]
                                TilePaletteColors[shownIdx % TilePaletteColors.size]
                            } else {
                                MaterialTheme.colorScheme.outline
                            }
                            Box(
                                modifier = Modifier
                                    .size(14.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(dotColor)
                            )
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        for (r in 0 until rows) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                for (c in 0 until cols) {
                                    val padIdx = r * cols + c
                                    val padColor = TilePaletteColors[padIdx % TilePaletteColors.size]
                                    val isLit = phaseMemorize && activeFlashStep in puzzle.colorSequence.indices &&
                                        puzzle.colorSequence[activeFlashStep] == padIdx
                                    Surface(
                                        shape = RoundedCornerShape(20.dp),
                                        color = if (isLit) padColor else padColor.copy(alpha = 0.34f),
                                        border = BorderStroke(if (isLit) 3.dp else 1.5.dp, if (isLit) Color.White else padColor),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(88.dp)
                                            .clickable(enabled = !phaseMemorize && !solved) {
                                                val nextStep = colorInput.size
                                                if (nextStep < puzzle.colorSequence.size) {
                                                    if (puzzle.colorSequence[nextStep] == padIdx) {
                                                        val updated = colorInput + padIdx
                                                        colorInput = updated
                                                        feedback = "Step ${updated.size}/${puzzle.colorSequence.size} matched!"
                                                        isError = false
                                                        if (updated.size == puzzle.colorSequence.size) {
                                                            solved = true
                                                            onCompleted(elapsedSeconds, mistakes, revealedHint != null)
                                                        }
                                                    } else {
                                                        mistakes++
                                                        colorInput = emptyList()
                                                        feedback = "Wrong pad—sequence reset! Tap from step 1."
                                                        isError = true
                                                        onWrongAttempt()
                                                    }
                                                }
                                            }
                                            .testTag("memory_pad_$padIdx")
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = "#${padIdx + 1}",
                                                style = MaterialTheme.typography.titleLarge.copy(fontFamily = MonoFontFamily),
                                                color = Color.White,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                MemoryVariant.REMEMBER_POSITIONS -> {
                    val n = puzzle.gridSize
                    Text(
                        text = if (phaseMemorize) "Memorize ${puzzle.targetPositions.size} glowing cells"
                        else "Selected ${selectedGridCells.size} / ${puzzle.targetPositions.size} cells",
                        style = MaterialTheme.typography.labelLarge,
                        color = ElectricCyan
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        for (r in 0 until n) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                for (c in 0 until n) {
                                    val cellIdx = r * n + c
                                    val litTarget = phaseMemorize && cellIdx in puzzle.targetPositions
                                    val picked = !phaseMemorize && cellIdx in selectedGridCells
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = when {
                                            litTarget -> ElectricCyan
                                            picked -> ModeMemoryColor
                                            else -> MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
                                        },
                                        border = BorderStroke(
                                            1.5.dp,
                                            if (litTarget || picked) Color.White else MaterialTheme.colorScheme.outline
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                            .clickable(enabled = !phaseMemorize && !solved) {
                                                selectedGridCells = if (cellIdx in selectedGridCells) {
                                                    selectedGridCells - cellIdx
                                                } else if (selectedGridCells.size < puzzle.targetPositions.size) {
                                                    selectedGridCells + cellIdx
                                                } else selectedGridCells
                                            }
                                            .testTag("memory_grid_$cellIdx")
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            if (litTarget || picked) {
                                                Text("★", fontSize = 22.sp, color = Color.White)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                MemoryVariant.MATCH_PAIRS -> {
                    val total = puzzle.pairSymbols.size
                    val cols = if (total <= 6) 3 else 4
                    val rows = (total + cols - 1) / cols
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        for (r in 0 until rows) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                for (c in 0 until cols) {
                                    val idx = r * cols + c
                                    if (idx < total) {
                                        val isMatched = idx in matchedPairIndices
                                        val isRevealed = phaseMemorize || isMatched || idx in flippedCards
                                        Surface(
                                            shape = RoundedCornerShape(16.dp),
                                            color = when {
                                                isMatched -> SuccessGreen.copy(alpha = 0.25f)
                                                isRevealed -> ModeMemoryColor.copy(alpha = 0.25f)
                                                else -> MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)
                                            },
                                            border = BorderStroke(
                                                1.5.dp,
                                                if (isMatched) SuccessGreen else if (isRevealed) ModeMemoryColor else MaterialTheme.colorScheme.outline
                                            ),
                                            modifier = Modifier
                                                .weight(1f)
                                                .aspectRatio(1f)
                                                .clickable(
                                                    enabled = !phaseMemorize && !isMatched && idx !in flippedCards && flippedCards.size < 2 && !solved
                                                ) {
                                                    flippedCards = flippedCards + idx
                                                }
                                                .testTag("memory_pair_$idx")
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(
                                                    text = if (isRevealed) puzzle.pairSymbols[idx] else "?",
                                                    fontSize = 26.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (isRevealed) MaterialTheme.colorScheme.onSurface else ElectricCyan
                                                )
                                            }
                                        }
                                    } else {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Submit button for Number Recall & Spatial Positions
        if (puzzle.variant == MemoryVariant.REMEMBER_NUMBERS || puzzle.variant == MemoryVariant.REMEMBER_POSITIONS) {
            Spacer(modifier = Modifier.height(10.dp))
            val ready = when (puzzle.variant) {
                MemoryVariant.REMEMBER_NUMBERS -> !phaseMemorize && typedNumber.length == puzzle.numberTarget.length
                MemoryVariant.REMEMBER_POSITIONS -> !phaseMemorize && selectedGridCells.size == puzzle.targetPositions.size
                else -> false
            }
            PrimaryGradientButton(
                text = "Submit Recall",
                icon = Icons.Filled.Check,
                enabled = ready && !solved,
                gradientColors = listOf(ModeMemoryColor, SolarAmber),
                onClick = {
                    val isRight = when (puzzle.variant) {
                        MemoryVariant.REMEMBER_NUMBERS -> typedNumber == puzzle.numberTarget
                        MemoryVariant.REMEMBER_POSITIONS -> selectedGridCells == puzzle.targetPositions.toSet()
                        else -> false
                    }
                    if (isRight) {
                        solved = true
                        isError = false
                        feedback = "Photographic memory! ${puzzle.explanation}"
                        onCompleted(elapsedSeconds, mistakes, revealedHint != null)
                    } else {
                        mistakes++
                        isError = true
                        feedback = "Close! Adjust your recall or use a Hint for a quick peek."
                        onWrongAttempt()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("memory_submit_button")
            )
        }
    }
}

@Composable
fun ObservationGameplayScreen(
    puzzle: GamePuzzle.Observation,
    isDailyChallenge: Boolean,
    hintsOwned: Int,
    brainCoins: Int,
    onSpendHint: ((Boolean, String) -> Unit) -> Unit,
    onWatchRewardedForHints: (Activity?) -> Unit,
    onWrongAttempt: () -> Unit,
    onCompleted: (elapsedSeconds: Int, mistakes: Int, usedHint: Boolean) -> Unit,
    onExit: () -> Unit
) {
    var elapsedSeconds by remember(puzzle.levelId) { mutableIntStateOf(0) }
    var isPaused by remember(puzzle.levelId) { mutableStateOf(false) }
    var selectedTileIdx by remember(puzzle.levelId) { mutableIntStateOf(-1) }
    var selectedOptionIdx by remember(puzzle.levelId) { mutableIntStateOf(-1) }
    var revealedHint by remember(puzzle.levelId) { mutableStateOf<String?>(null) }
    var feedback by remember(puzzle.levelId) { mutableStateOf<String?>(null) }
    var isError by remember(puzzle.levelId) { mutableStateOf(false) }
    var mistakes by remember(puzzle.levelId) { mutableIntStateOf(0) }
    var solved by remember(puzzle.levelId) { mutableStateOf(false) }

    LaunchedEffect(puzzle.levelId, isPaused, solved) {
        while (!isPaused && !solved) {
            delay(1000)
            elapsedSeconds++
        }
    }

    val scoreEst = (puzzle.difficulty.basePoints + ((puzzle.difficulty.timeAllowanceSeconds - elapsedSeconds).coerceAtLeast(0) * 5) - mistakes * 20)
        .coerceAtLeast(puzzle.difficulty.basePoints / 2)

    GameplayScaffold(
        levelId = puzzle.levelId,
        mode = puzzle.mode,
        difficulty = puzzle.difficulty,
        isDailyChallenge = isDailyChallenge,
        timerText = "${elapsedSeconds}s",
        timerProgress = null,
        scoreEstimate = scoreEst,
        hintsOwned = hintsOwned,
        brainCoins = brainCoins,
        revealedHint = revealedHint,
        feedbackMessage = feedback,
        isErrorFeedback = isError,
        isPaused = isPaused,
        onTogglePause = { isPaused = it },
        onRequestHint = {
            onSpendHint { ok, msg ->
                if (ok) {
                    revealedHint = puzzle.hint
                    feedback = msg
                    isError = false
                } else {
                    feedback = msg
                    isError = true
                }
            }
        },
        onWatchRewardedForHints = onWatchRewardedForHints,
        onRestart = {
            elapsedSeconds = 0
            selectedTileIdx = -1
            selectedOptionIdx = -1
            revealedHint = null
            feedback = null
            mistakes = 0
            solved = false
        },
        onExit = onExit
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                border = BorderStroke(1.2.dp, ModeObservationColor.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = puzzle.prompt,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(14.dp)
                )
            }

            if (puzzle.variant == ObservationVariant.IDENTIFY_DIFFERENCE) {
                Text("Grid A (Original)", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                ObservationTileGrid(
                    rows = puzzle.gridRows,
                    cols = puzzle.gridCols,
                    tiles = puzzle.primaryTiles,
                    selectedIdx = -1,
                    missingIdx = -1,
                    interactive = false,
                    onTileClick = {}
                )
                Text("Grid B (Tap the 1 changed tile)", style = MaterialTheme.typography.labelMedium, color = ModeObservationColor)
                ObservationTileGrid(
                    rows = puzzle.gridRows,
                    cols = puzzle.gridCols,
                    tiles = puzzle.comparisonTiles,
                    selectedIdx = selectedTileIdx,
                    missingIdx = -1,
                    interactive = !solved,
                    onTileClick = {
                        selectedTileIdx = it
                        feedback = null
                    }
                )
            } else if (puzzle.variant == ObservationVariant.FIND_MISSING_ELEMENT) {
                ObservationTileGrid(
                    rows = puzzle.gridRows,
                    cols = puzzle.gridCols,
                    tiles = puzzle.primaryTiles,
                    selectedIdx = -1,
                    missingIdx = puzzle.targetIndex,
                    interactive = false,
                    onTileClick = {}
                )
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    puzzle.options.forEachIndexed { idx, label ->
                        val isSelected = selectedOptionIdx == idx
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (isSelected) ModeObservationColor.copy(alpha = 0.24f) else MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                            border = BorderStroke(if (isSelected) 2.dp else 1.dp, if (isSelected) ModeObservationColor else MaterialTheme.colorScheme.outline),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = !solved) {
                                    selectedOptionIdx = idx
                                    feedback = null
                                }
                                .testTag("obs_option_$idx")
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }
                }
            } else {
                ObservationTileGrid(
                    rows = puzzle.gridRows,
                    cols = puzzle.gridCols,
                    tiles = puzzle.primaryTiles,
                    selectedIdx = selectedTileIdx,
                    missingIdx = -1,
                    interactive = !solved,
                    onTileClick = {
                        selectedTileIdx = it
                        feedback = null
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        val canSubmit = if (puzzle.variant == ObservationVariant.FIND_MISSING_ELEMENT) selectedOptionIdx >= 0 else selectedTileIdx >= 0
        PrimaryGradientButton(
            text = "Confirm Selection",
            icon = Icons.Filled.Check,
            enabled = canSubmit && !solved,
            gradientColors = listOf(ModeObservationColor, ElectricCyan),
            onClick = {
                val isCorrect = if (puzzle.variant == ObservationVariant.FIND_MISSING_ELEMENT) {
                    selectedOptionIdx == puzzle.correctOptionIndex
                } else {
                    selectedTileIdx == puzzle.targetIndex
                }
                if (isCorrect) {
                    solved = true
                    isError = false
                    feedback = "Eagle eyes! ${puzzle.explanation}"
                    onCompleted(elapsedSeconds, mistakes, revealedHint != null)
                } else {
                    mistakes++
                    isError = true
                    feedback = "Look closer at each row and column—try another tile!"
                    onWrongAttempt()
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("obs_submit_button")
        )
    }
}

@Composable
private fun ObservationTileGrid(
    rows: Int,
    cols: Int,
    tiles: List<com.example.domain.model.VisualTile>,
    selectedIdx: Int,
    missingIdx: Int,
    interactive: Boolean,
    onTileClick: (Int) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
        for (r in 0 until rows) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                for (c in 0 until cols) {
                    val idx = r * cols + c
                    if (idx < tiles.size) {
                        val isSelected = idx == selectedIdx
                        val isMissing = idx == missingIdx
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = when {
                                isMissing -> SolarAmber.copy(alpha = 0.22f)
                                isSelected -> EmeraldSpark.copy(alpha = 0.28f)
                                else -> MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)
                            },
                            border = BorderStroke(
                                width = if (isSelected || isMissing) 2.2.dp else 1.dp,
                                color = if (isMissing) SolarAmber else if (isSelected) EmeraldSpark else MaterialTheme.colorScheme.outline
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .then(if (interactive) Modifier.clickable { onTileClick(idx) } else Modifier)
                                .testTag("obs_tile_$idx")
                        ) {
                            if (isMissing) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text("?", style = MaterialTheme.typography.headlineMedium, color = SolarAmber, fontWeight = FontWeight.ExtraBold)
                                }
                            } else {
                                VisualTileGraphic(tile = tiles[idx])
                            }
                        }
                    }
                }
            }
        }
    }
}
