package com.example.ui.gameplay

import android.app.Activity
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.filled.Dialpad
import androidx.compose.material.icons.filled.List
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.GamePuzzle
import com.example.ui.components.PrimaryGradientButton
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ModeLogicColor
import com.example.ui.theme.ModeMathColor
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.RoyalViolet
import com.example.ui.theme.SuccessGreen
import kotlinx.coroutines.delay

@Composable
fun LogicPuzzleGameplayScreen(
    puzzle: GamePuzzle.Logic,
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
    var eliminatedIndices by remember(puzzle.levelId) { mutableStateOf(setOf<Int>()) }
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
                    // Eliminate up to 2 incorrect options!
                    val wrong = puzzle.options.indices.filter { it != puzzle.correctIndex && it !in eliminatedIndices }
                    eliminatedIndices = eliminatedIndices + wrong.take(2)
                    if (selectedIdx in eliminatedIndices) selectedIdx = -1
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
            eliminatedIndices = emptySet()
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
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                border = BorderStroke(1.2.dp, ModeLogicColor.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = ModeLogicColor.copy(alpha = 0.22f)
                    ) {
                        Text(
                            text = puzzle.categoryBadge.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = ModeLogicColor,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = puzzle.question,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            puzzle.options.forEachIndexed { idx, optionText ->
                val isEliminated = idx in eliminatedIndices
                val isSelected = selectedIdx == idx
                val borderColor = when {
                    solved && idx == puzzle.correctIndex -> SuccessGreen
                    isSelected -> ElectricCyan
                    else -> MaterialTheme.colorScheme.outline
                }
                val bgColor = when {
                    isEliminated -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f)
                    solved && idx == puzzle.correctIndex -> SuccessGreen.copy(alpha = 0.22f)
                    isSelected -> ElectricCyan.copy(alpha = 0.2f)
                    else -> MaterialTheme.colorScheme.surface.copy(alpha = 0.88f)
                }

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = bgColor,
                    border = BorderStroke(if (isSelected) 2.dp else 1.dp, borderColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = !isEliminated && !solved) {
                            selectedIdx = idx
                            feedback = null
                        }
                        .testTag("logic_option_$idx")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSelected) ElectricCyan else ModeLogicColor.copy(alpha = 0.22f)
                        ) {
                            Text(
                                text = ('A' + idx).toString(),
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else ModeLogicColor,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Spacer(modifier = Modifier.size(14.dp))
                        Text(
                            text = if (isEliminated) "Eliminated by Hint" else optionText,
                            style = MaterialTheme.typography.titleMedium,
                            color = if (isEliminated) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                            else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        PrimaryGradientButton(
            text = "Submit Answer",
            icon = Icons.Filled.Check,
            enabled = selectedIdx >= 0 && !solved,
            gradientColors = listOf(ModeLogicColor, ElectricCyan),
            onClick = {
                if (selectedIdx == puzzle.correctIndex) {
                    solved = true
                    isError = false
                    feedback = "Brilliant! ${puzzle.explanation}"
                    onCompleted(elapsedSeconds, mistakes, revealedHint != null)
                } else {
                    mistakes++
                    isError = true
                    feedback = "Not quite right—re-read the clue carefully and try another option!"
                    onWrongAttempt()
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("logic_submit_button")
        )
    }
}

@Composable
fun MathGameplayScreen(
    puzzle: GamePuzzle.Math,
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
    var useKeypad by remember(puzzle.levelId) { mutableStateOf(false) }
    var typedValue by remember(puzzle.levelId) { mutableStateOf("") }
    var selectedIdx by remember(puzzle.levelId) { mutableIntStateOf(-1) }
    var eliminatedIndices by remember(puzzle.levelId) { mutableStateOf(setOf<Int>()) }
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
                    val wrong = puzzle.options.indices.filter { it != puzzle.correctIndex && it !in eliminatedIndices }
                    eliminatedIndices = eliminatedIndices + wrong.take(2)
                    if (selectedIdx in eliminatedIndices) selectedIdx = -1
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
            typedValue = ""
            selectedIdx = -1
            eliminatedIndices = emptySet()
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
            // Expression Chalkboard Card
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                border = BorderStroke(1.3.dp, ModeMathColor.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = ModeMathColor.copy(alpha = 0.2f)
                    ) {
                        Text(
                            text = puzzle.subType.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = ModeMathColor,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = puzzle.expression,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontFamily = if (puzzle.expression.length <= 28) MonoFontFamily else MaterialTheme.typography.headlineMedium.fontFamily
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Input Style Toggle: Quick Choices vs Numeric Keypad
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = !useKeypad,
                    onClick = { useKeypad = false },
                    label = { Text("Choices") },
                    leadingIcon = { Icon(Icons.Filled.List, contentDescription = null, modifier = Modifier.size(16.dp)) }
                )
                Spacer(modifier = Modifier.size(10.dp))
                FilterChip(
                    selected = useKeypad,
                    onClick = { useKeypad = true },
                    label = { Text("Keypad") },
                    leadingIcon = { Icon(Icons.Filled.Dialpad, contentDescription = null, modifier = Modifier.size(16.dp)) }
                )
            }

            if (!useKeypad) {
                // 2x2 Choice Grid
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    for (row in 0..1) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            for (col in 0..1) {
                                val idx = row * 2 + col
                                if (idx < puzzle.options.size) {
                                    val eliminated = idx in eliminatedIndices
                                    val isSelected = selectedIdx == idx
                                    Surface(
                                        shape = RoundedCornerShape(18.dp),
                                        color = when {
                                            eliminated -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f)
                                            isSelected -> ModeMathColor.copy(alpha = 0.24f)
                                            else -> MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)
                                        },
                                        border = BorderStroke(
                                            width = if (isSelected) 2.2.dp else 1.dp,
                                            color = if (isSelected) ModeMathColor else MaterialTheme.colorScheme.outline
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(68.dp)
                                            .clickable(enabled = !eliminated && !solved) {
                                                selectedIdx = idx
                                                feedback = null
                                            }
                                            .testTag("math_option_$idx")
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = if (eliminated) "—" else puzzle.options[idx],
                                                style = MaterialTheme.typography.headlineSmall.copy(fontFamily = MonoFontFamily),
                                                color = if (eliminated) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
                                                else MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // Interactive Numeric Keypad
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    border = BorderStroke(1.dp, ModeMathColor.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = typedValue.ifEmpty { "Enter answer..." },
                        style = MaterialTheme.typography.headlineMedium.copy(fontFamily = MonoFontFamily, fontSize = 26.sp),
                        color = if (typedValue.isEmpty()) MaterialTheme.colorScheme.onSurfaceVariant else ModeMathColor,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 14.dp)
                    )
                }

                val rows = listOf(
                    listOf("1", "2", "3"),
                    listOf("4", "5", "6"),
                    listOf("7", "8", "9"),
                    listOf("C", "0", "DEL")
                )
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    rows.forEach { keyRow ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            keyRow.forEach { key ->
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(52.dp)
                                        .clickable(enabled = !solved) {
                                            feedback = null
                                            when (key) {
                                                "C" -> typedValue = ""
                                                "DEL" -> typedValue = typedValue.dropLast(1)
                                                else -> if (typedValue.length < 7) typedValue += key
                                            }
                                        }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        if (key == "DEL") {
                                            Icon(Icons.AutoMirrored.Filled.Backspace, contentDescription = "Backspace")
                                        } else {
                                            Text(
                                                text = key,
                                                style = MaterialTheme.typography.titleLarge.copy(fontFamily = MonoFontFamily),
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        val canSubmit = if (useKeypad) typedValue.isNotEmpty() else selectedIdx >= 0
        PrimaryGradientButton(
            text = "Submit Answer",
            icon = Icons.Filled.Check,
            enabled = canSubmit && !solved,
            gradientColors = listOf(ModeMathColor, RoyalViolet),
            onClick = {
                val isCorrect = if (useKeypad) {
                    typedValue.trim() == puzzle.exactAnswer
                } else {
                    selectedIdx == puzzle.correctIndex
                }
                if (isCorrect) {
                    solved = true
                    isError = false
                    feedback = "Exact! ${puzzle.explanation}"
                    onCompleted(elapsedSeconds, mistakes, revealedHint != null)
                } else {
                    mistakes++
                    isError = true
                    feedback = "Double-check your calculation and try again!"
                    onWrongAttempt()
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("math_submit_button")
        )
    }
}
