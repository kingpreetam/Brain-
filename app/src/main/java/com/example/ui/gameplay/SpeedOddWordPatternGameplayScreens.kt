package com.example.ui.gameplay

import android.app.Activity
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.GamePuzzle
import com.example.domain.model.WordVariant
import com.example.ui.components.PrimaryGradientButton
import com.example.ui.components.VisualTileGraphic
import com.example.ui.theme.CoinGold
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ErrorCoral
import com.example.ui.theme.ModeOddOneOutColor
import com.example.ui.theme.ModePatternColor
import com.example.ui.theme.ModeSpeedColor
import com.example.ui.theme.ModeWordColor
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.RoyalViolet
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.SuccessGreen
import kotlinx.coroutines.delay

@Composable
fun SpeedTestGameplayScreen(
    puzzle: GamePuzzle.Speed,
    isDailyChallenge: Boolean,
    hintsOwned: Int,
    brainCoins: Int,
    onSpendHint: ((Boolean, String) -> Unit) -> Unit,
    onWatchRewardedForHints: (Activity?) -> Unit,
    onWatchRewardedForContinue: (Activity?, () -> Unit) -> Unit,
    onWrongAttempt: () -> Unit,
    onCompleted: (elapsedSeconds: Int, mistakes: Int, usedHint: Boolean) -> Unit,
    onExit: () -> Unit
) {
    val activity = LocalContext.current as? Activity
    var remainingSeconds by remember(puzzle.levelId) { mutableIntStateOf(puzzle.totalSeconds) }
    var elapsedSeconds by remember(puzzle.levelId) { mutableIntStateOf(0) }
    var currentIndex by remember(puzzle.levelId) { mutableIntStateOf(0) }
    var combo by remember(puzzle.levelId) { mutableIntStateOf(0) }
    var mistakes by remember(puzzle.levelId) { mutableIntStateOf(0) }
    var isPaused by remember(puzzle.levelId) { mutableStateOf(false) }
    var timeUp by remember(puzzle.levelId) { mutableStateOf(false) }
    var solved by remember(puzzle.levelId) { mutableStateOf(false) }
    var revealedHint by remember(puzzle.levelId) { mutableStateOf<String?>(null) }
    var eliminatedForQuestion by remember(puzzle.levelId, currentIndex) { mutableStateOf(setOf<Int>()) }
    var feedback by remember(puzzle.levelId) { mutableStateOf<String?>(null) }
    var isError by remember(puzzle.levelId) { mutableStateOf(false) }

    LaunchedEffect(puzzle.levelId, isPaused, timeUp, solved) {
        while (!isPaused && !timeUp && !solved) {
            delay(1000)
            elapsedSeconds++
            if (remainingSeconds > 0) {
                remainingSeconds--
            }
            if (remainingSeconds == 0) {
                timeUp = true
                feedback = "Time's up! Restart for free or watch an optional ad for +12s!"
                isError = true
            }
        }
    }

    val currentQ = puzzle.questions[currentIndex.coerceIn(0, puzzle.questions.lastIndex)]
    val scoreEst = (puzzle.difficulty.basePoints + remainingSeconds * 12 + combo * 20 - mistakes * 15)
        .coerceAtLeast(puzzle.difficulty.basePoints / 2)

    GameplayScaffold(
        levelId = puzzle.levelId,
        mode = puzzle.mode,
        difficulty = puzzle.difficulty,
        isDailyChallenge = isDailyChallenge,
        timerText = "${remainingSeconds}s",
        timerProgress = remainingSeconds.toFloat() / puzzle.totalSeconds.coerceAtLeast(1),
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
                    val wrong = currentQ.options.indices.filter { it != currentQ.correctIndex }
                    eliminatedForQuestion = wrong.take(2).toSet()
                    feedback = "$msg · 2 wrong choices removed!"
                    isError = false
                } else {
                    feedback = msg
                    isError = true
                }
            }
        },
        onWatchRewardedForHints = onWatchRewardedForHints,
        onRestart = {
            remainingSeconds = puzzle.totalSeconds
            elapsedSeconds = 0
            currentIndex = 0
            combo = 0
            mistakes = 0
            timeUp = false
            solved = false
            revealedHint = null
            feedback = null
        },
        onExit = onExit
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Question ${currentIndex + 1} of ${puzzle.questions.size}",
                    style = MaterialTheme.typography.titleSmall,
                    color = ModeSpeedColor
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = SolarAmber.copy(alpha = 0.2f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.Bolt, contentDescription = null, tint = SolarAmber, modifier = Modifier.size(16.dp))
                        Text(
                            text = "Combo x${combo + 1}",
                            style = MaterialTheme.typography.labelMedium,
                            color = SolarAmber
                        )
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                border = BorderStroke(1.4.dp, ModeSpeedColor.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = currentQ.prompt,
                    style = MaterialTheme.typography.headlineMedium.copy(fontFamily = MonoFontFamily),
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 28.dp)
                )
            }

            if (!timeUp) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    currentQ.options.forEachIndexed { idx, opt ->
                        val eliminated = idx in eliminatedForQuestion
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = if (eliminated) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f)
                            else MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                            border = BorderStroke(1.2.dp, if (eliminated) MaterialTheme.colorScheme.outline.copy(0.3f) else ModeSpeedColor.copy(0.55f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = !eliminated && !solved) {
                                    if (idx == currentQ.correctIndex) {
                                        combo++
                                        isError = false
                                        if (currentIndex + 1 >= puzzle.questions.size) {
                                            solved = true
                                            feedback = "Lightning fast! Sprint cleared!"
                                            onCompleted(elapsedSeconds, mistakes, revealedHint != null)
                                        } else {
                                            currentIndex++
                                            feedback = "Fast hit! Keep going!"
                                        }
                                    } else {
                                        combo = 0
                                        mistakes++
                                        isError = true
                                        feedback = "Oops—tap the right answer quickly!"
                                        onWrongAttempt()
                                    }
                                }
                                .testTag("speed_option_$idx")
                        ) {
                            Text(
                                text = if (eliminated) "—" else opt,
                                style = MaterialTheme.typography.titleLarge.copy(fontFamily = MonoFontFamily),
                                textAlign = TextAlign.Center,
                                color = if (eliminated) MaterialTheme.colorScheme.onSurfaceVariant.copy(0.4f)
                                else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(vertical = 16.dp)
                            )
                        }
                    }
                }
            } else {
                // Time-up recovery card: Free retry OR voluntary rewarded ad continuation
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = ErrorCoral.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, ErrorCoral.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("Clock Hit Zero!", style = MaterialTheme.typography.headlineSmall, color = ErrorCoral)
                        Text(
                            text = "Retry the sprint anytime for free, or watch an optional rewarded ad for +12 bonus seconds!",
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedButton(onClick = {
                                remainingSeconds = puzzle.totalSeconds
                                elapsedSeconds = 0
                                currentIndex = 0
                                combo = 0
                                timeUp = false
                                feedback = null
                            }) {
                                Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Retry Free")
                            }
                            Button(onClick = {
                                onWatchRewardedForContinue(activity) {
                                    remainingSeconds = 12
                                    timeUp = false
                                    feedback = "+12 seconds added! Go!"
                                    isError = false
                                }
                            }) {
                                Icon(Icons.Filled.VideoLibrary, contentDescription = null, tint = CoinGold, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("+12s Ad")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun OddOneOutGameplayScreen(
    puzzle: GamePuzzle.OddOneOut,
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
    var selectedIdx by remember(puzzle.levelId) { mutableIntStateOf(-1) }
    var eliminated by remember(puzzle.levelId) { mutableStateOf(setOf<Int>()) }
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

    val cols = when {
        puzzle.tiles.size <= 4 -> 2
        else -> 3
    }
    val rows = (puzzle.tiles.size + cols - 1) / cols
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
                    val normalTiles = puzzle.tiles.indices.filter { it != puzzle.oddIndex && it !in eliminated }
                    eliminated = eliminated + normalTiles.take(2)
                    if (selectedIdx in eliminated) selectedIdx = -1
                    feedback = "$msg · 2 normal tiles dimmed!"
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
            selectedIdx = -1
            eliminated = emptySet()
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
                border = BorderStroke(1.2.dp, ModeOddOneOutColor.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = puzzle.prompt,
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(16.dp)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                for (r in 0 until rows) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        for (c in 0 until cols) {
                            val idx = r * cols + c
                            if (idx < puzzle.tiles.size) {
                                val isDimmed = idx in eliminated
                                val isSelected = selectedIdx == idx
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = when {
                                        isDimmed -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.22f)
                                        isSelected -> ModeOddOneOutColor.copy(alpha = 0.24f)
                                        else -> MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)
                                    },
                                    border = BorderStroke(
                                        if (isSelected) 2.5.dp else 1.dp,
                                        if (isSelected) ModeOddOneOutColor else MaterialTheme.colorScheme.outline
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .clickable(enabled = !isDimmed && !solved) {
                                            selectedIdx = idx
                                            feedback = null
                                        }
                                        .testTag("odd_tile_$idx")
                                ) {
                                    if (isDimmed) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text("—", color = MaterialTheme.colorScheme.onSurfaceVariant.copy(0.4f))
                                        }
                                    } else {
                                        VisualTileGraphic(tile = puzzle.tiles[idx])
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

        Spacer(modifier = Modifier.height(10.dp))

        PrimaryGradientButton(
            text = "Submit Odd One",
            icon = Icons.Filled.Check,
            enabled = selectedIdx >= 0 && !solved,
            gradientColors = listOf(ModeOddOneOutColor, RoyalViolet),
            onClick = {
                if (selectedIdx == puzzle.oddIndex) {
                    solved = true
                    isError = false
                    feedback = "Spotted it! ${puzzle.explanation}"
                    onCompleted(elapsedSeconds, mistakes, revealedHint != null)
                } else {
                    mistakes++
                    isError = true
                    feedback = "That tile matches the group rule—compare again!"
                    onWrongAttempt()
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("odd_submit_button")
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WordPuzzleGameplayScreen(
    puzzle: GamePuzzle.Word,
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
    var chosenTileIndices by remember(puzzle.levelId) { mutableStateOf(listOf<Int>()) }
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

    val isTileBuilder = puzzle.variant == WordVariant.UNSCRAMBLE || puzzle.variant == WordVariant.MISSING_LETTERS
    val builtString = chosenTileIndices.map { puzzle.letterTiles[it] }.joinToString("")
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
                    // For tile builder, also auto-fill the next correct letter if space remains!
                    if (isTileBuilder && chosenTileIndices.size < puzzle.answerWord.length) {
                        val nextChar = puzzle.answerWord[chosenTileIndices.size]
                        val matchingTile = puzzle.letterTiles.indices.firstOrNull {
                            it !in chosenTileIndices && puzzle.letterTiles[it] == nextChar
                        }
                        if (matchingTile != null) {
                            chosenTileIndices = chosenTileIndices + matchingTile
                        }
                    }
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
            chosenTileIndices = emptyList()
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
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                border = BorderStroke(1.2.dp, ModeWordColor.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = puzzle.clue,
                        style = MaterialTheme.typography.titleMedium,
                        color = ElectricCyan,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = puzzle.displayPrompt,
                        style = if (puzzle.variant == WordVariant.WORD_RIDDLE) MaterialTheme.typography.titleLarge
                        else MaterialTheme.typography.headlineSmall.copy(fontFamily = MonoFontFamily, letterSpacing = 2.sp),
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )
                }
            }

            if (isTileBuilder) {
                // Built Answer Slots
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    for (slot in puzzle.answerWord.indices) {
                        val char = builtString.getOrNull(slot)
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (char != null) ModeWordColor.copy(alpha = 0.25f) else MaterialTheme.colorScheme.surfaceVariant.copy(0.5f),
                            border = BorderStroke(1.5.dp, if (char != null) ModeWordColor else MaterialTheme.colorScheme.outline),
                            modifier = Modifier
                                .size(48.dp)
                                .clickable(enabled = char != null && !solved) {
                                    chosenTileIndices = chosenTileIndices.toMutableList().also { it.removeAt(slot) }
                                }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = char?.toString() ?: "",
                                    style = MaterialTheme.typography.titleLarge.copy(fontFamily = MonoFontFamily),
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                }

                // Letter Rack
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    puzzle.letterTiles.forEachIndexed { idx, letter ->
                        val used = idx in chosenTileIndices
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (used) MaterialTheme.colorScheme.surfaceVariant.copy(0.25f)
                            else MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                            border = BorderStroke(1.2.dp, if (used) MaterialTheme.colorScheme.outline.copy(0.3f) else ElectricCyan.copy(0.7f)),
                            modifier = Modifier
                                .size(50.dp)
                                .clickable(enabled = !used && chosenTileIndices.size < puzzle.answerWord.length && !solved) {
                                    chosenTileIndices = chosenTileIndices + idx
                                    feedback = null
                                }
                                .testTag("word_tile_$idx")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = letter.toString(),
                                    style = MaterialTheme.typography.titleLarge.copy(fontFamily = MonoFontFamily),
                                    color = if (used) MaterialTheme.colorScheme.onSurfaceVariant.copy(0.3f)
                                    else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = { if (chosenTileIndices.isNotEmpty()) chosenTileIndices = chosenTileIndices.dropLast(1) },
                        enabled = chosenTileIndices.isNotEmpty() && !solved
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Backspace, contentDescription = "Backspace", modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Undo")
                    }
                    OutlinedButton(
                        onClick = { chosenTileIndices = emptyList() },
                        enabled = chosenTileIndices.isNotEmpty() && !solved
                    ) {
                        Text("Clear")
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    puzzle.options.forEachIndexed { idx, opt ->
                        val isSelected = selectedOptionIdx == idx
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = if (isSelected) ModeWordColor.copy(alpha = 0.25f) else MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                            border = BorderStroke(if (isSelected) 2.dp else 1.dp, if (isSelected) ModeWordColor else MaterialTheme.colorScheme.outline),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = !solved) {
                                    selectedOptionIdx = idx
                                    feedback = null
                                }
                                .testTag("word_option_$idx")
                        ) {
                            Text(
                                text = opt,
                                style = MaterialTheme.typography.titleLarge.copy(fontFamily = MonoFontFamily),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        val canSubmit = if (isTileBuilder) chosenTileIndices.size == puzzle.answerWord.length else selectedOptionIdx >= 0
        PrimaryGradientButton(
            text = "Submit Word",
            icon = Icons.Filled.Check,
            enabled = canSubmit && !solved,
            gradientColors = listOf(ModeWordColor, ElectricCyan),
            onClick = {
                val isCorrect = if (isTileBuilder) {
                    builtString.equals(puzzle.answerWord, ignoreCase = true)
                } else {
                    selectedOptionIdx == puzzle.correctOptionIndex
                }
                if (isCorrect) {
                    solved = true
                    isError = false
                    feedback = "Word mastered! ${puzzle.explanation}"
                    onCompleted(elapsedSeconds, mistakes, revealedHint != null)
                } else {
                    mistakes++
                    isError = true
                    feedback = "Almost! Check the clue and rearrange your letters."
                    onWrongAttempt()
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("word_submit_button")
        )
    }
}

@Composable
fun PatternMasterGameplayScreen(
    puzzle: GamePuzzle.Pattern,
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
    var selectedIdx by remember(puzzle.levelId) { mutableIntStateOf(-1) }
    var eliminated by remember(puzzle.levelId) { mutableStateOf(setOf<Int>()) }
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
                    val wrong = puzzle.optionTiles.indices.filter { it != puzzle.correctIndex && it !in eliminated }
                    eliminated = eliminated + wrong.take(2)
                    if (selectedIdx in eliminated) selectedIdx = -1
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
            selectedIdx = -1
            eliminated = emptySet()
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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                border = BorderStroke(1.2.dp, ModePatternColor.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = puzzle.prompt,
                        style = MaterialTheme.typography.titleMedium,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    // Visual Pattern Sequence Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        puzzle.sequenceTiles.forEach { tile ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (tile == null) SolarAmber.copy(alpha = 0.2f)
                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                border = BorderStroke(
                                    if (tile == null) 2.dp else 1.dp,
                                    if (tile == null) SolarAmber else MaterialTheme.colorScheme.outline
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                            ) {
                                if (tile == null) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "?",
                                            style = MaterialTheme.typography.headlineSmall,
                                            color = SolarAmber,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                } else {
                                    VisualTileGraphic(tile = tile)
                                }
                            }
                        }
                    }
                }
            }

            Text(
                text = "Choose the tile that completes the pattern:",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // 2x2 Visual Candidate Options
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                for (r in 0..1) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        for (c in 0..1) {
                            val idx = r * 2 + c
                            if (idx < puzzle.optionTiles.size) {
                                val isDim = idx in eliminated
                                val isSelected = selectedIdx == idx
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = when {
                                        isDim -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)
                                        solved && idx == puzzle.correctIndex -> SuccessGreen.copy(alpha = 0.25f)
                                        isSelected -> ModePatternColor.copy(alpha = 0.25f)
                                        else -> MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)
                                    },
                                    border = BorderStroke(
                                        if (isSelected) 2.5.dp else 1.dp,
                                        if (isSelected) ModePatternColor else MaterialTheme.colorScheme.outline
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(104.dp)
                                        .clickable(enabled = !isDim && !solved) {
                                            selectedIdx = idx
                                            feedback = null
                                        }
                                        .testTag("pattern_option_$idx")
                                ) {
                                    if (isDim) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text("—", color = MaterialTheme.colorScheme.onSurfaceVariant.copy(0.4f))
                                        }
                                    } else {
                                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(10.dp)) {
                                            VisualTileGraphic(tile = puzzle.optionTiles[idx], modifier = Modifier.size(76.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        PrimaryGradientButton(
            text = "Lock In Pattern",
            icon = Icons.Filled.Check,
            enabled = selectedIdx >= 0 && !solved,
            gradientColors = listOf(ModePatternColor, ElectricCyan),
            onClick = {
                if (selectedIdx == puzzle.correctIndex) {
                    solved = true
                    isError = false
                    feedback = "Pattern decoded! ${puzzle.explanation}"
                    onCompleted(elapsedSeconds, mistakes, revealedHint != null)
                } else {
                    mistakes++
                    isError = true
                    feedback = "Check how each step changes from left to right and try again!"
                    onWrongAttempt()
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("pattern_submit_button")
        )
    }
}
