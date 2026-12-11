package com.example.ui.gameplay

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.model.DifficultyTier
import com.example.domain.model.GameMode
import com.example.ui.components.GameGradientBackground
import com.example.ui.theme.CoinGold
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ErrorCoral
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.SuccessGreen

/**
 * Shared distraction-free gameplay frame for all 8 game modes.
 * IMPORTANT: No banner or interstitial ads are ever displayed inside active gameplay.
 */
@Composable
fun GameplayScaffold(
    levelId: Int,
    mode: GameMode,
    difficulty: DifficultyTier,
    isDailyChallenge: Boolean,
    timerText: String,
    timerProgress: Float?,
    scoreEstimate: Int,
    hintsOwned: Int,
    brainCoins: Int,
    revealedHint: String?,
    feedbackMessage: String?,
    isErrorFeedback: Boolean,
    isPaused: Boolean,
    onTogglePause: (Boolean) -> Unit,
    onRequestHint: () -> Unit,
    onWatchRewardedForHints: (Activity?) -> Unit,
    onRestart: () -> Unit,
    onExit: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    val context = LocalContext.current
    val activity = context as? Activity
    var showHintModal by remember { mutableStateOf(false) }

    BackHandler {
        onTogglePause(true)
    }

    GameGradientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp)
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter)
                .testTag("gameplay_${mode.routeKey}")
        ) {
            // Top HUD Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = { onTogglePause(true) },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.85f))
                        .testTag("gameplay_pause_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Pause,
                        contentDescription = "Pause game",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (isDailyChallenge) "DAILY CHALLENGE" else "${mode.shortTitle.uppercase()} · LV.$levelId",
                        style = MaterialTheme.typography.titleMedium,
                        color = mode.accentColor,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "${difficulty.title} · Est. $scoreEstimate pts",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Timer Pill + Hint Button
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Timer,
                                contentDescription = "Timer",
                                tint = ElectricCyan,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = timerText,
                                style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFontFamily),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    IconButton(
                        onClick = { showHintModal = true },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(SolarAmber.copy(alpha = 0.2f))
                            .testTag("gameplay_hint_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Lightbulb,
                                contentDescription = "Use hint",
                                tint = SolarAmber
                            )
                        }
                    }
                }
            }

            if (timerProgress != null) {
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { timerProgress.coerceIn(0f, 1f) },
                    color = if (timerProgress < 0.25f) ErrorCoral else mode.accentColor,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(50))
                )
            }

            // Revealed Hint Banner (only shown AFTER player chooses to spend a hint)
            AnimatedVisibility(visible = !revealedHint.isNullOrBlank(), enter = fadeIn(), exit = fadeOut()) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SolarAmber.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, SolarAmber.copy(alpha = 0.65f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Lightbulb,
                            contentDescription = "Hint",
                            tint = SolarAmber,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = revealedHint.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            // Friendly Feedback Banner (Correct / Try Again)
            AnimatedVisibility(visible = !feedbackMessage.isNullOrBlank(), enter = fadeIn(), exit = fadeOut()) {
                val accent = if (isErrorFeedback) ErrorCoral else SuccessGreen
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = accent.copy(alpha = 0.18f),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.7f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (isErrorFeedback) Icons.Filled.ErrorOutline else Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = feedbackMessage.orEmpty(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Main Puzzle Canvas / Controls
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                content = content
            )
        }
    }

    // Hint Confirmation Dialog (never auto-reveals answers without player action)
    if (showHintModal) {
        AlertDialog(
            onDismissRequest = { showHintModal = false },
            title = { Text("Puzzle Hint") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (hintsOwned > 0) {
                            "Use 1 Hint ($hintsOwned available) to get a helpful clue and narrow down options?"
                        } else {
                            "No stored hints left. Spend 20 Brain Coins (Balance: $brainCoins) or watch an optional rewarded video for +2 free Hints!"
                        }
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showHintModal = false
                        onRequestHint()
                    },
                    modifier = Modifier.testTag("confirm_use_hint_button")
                ) {
                    Text(if (hintsOwned > 0) "Use 1 Hint" else "Use 20 Coins")
                }
            },
            dismissButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(
                        onClick = {
                            showHintModal = false
                            onWatchRewardedForHints(activity)
                        }
                    ) {
                        Icon(Icons.Filled.VideoLibrary, contentDescription = null, modifier = Modifier.size(16.dp), tint = CoinGold)
                        Spacer(Modifier.width(4.dp))
                        Text("+2 Hints Ad")
                    }
                    TextButton(onClick = { showHintModal = false }) {
                        Text("Cancel")
                    }
                }
            }
        )
    }

    // Pause Overlay Dialog
    if (isPaused) {
        AlertDialog(
            onDismissRequest = { onTogglePause(false) },
            title = { Text("Game Paused") },
            text = { Text("Level $levelId · ${mode.title}\nTake a breather—your timer is paused.") },
            confirmButton = {
                Button(
                    onClick = { onTogglePause(false) },
                    modifier = Modifier.testTag("pause_resume_button")
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Resume")
                }
            },
            dismissButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            onTogglePause(false)
                            onRestart()
                        }
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Restart")
                    }
                    TextButton(
                        onClick = {
                            onTogglePause(false)
                            onExit()
                        },
                        colors = ButtonDefaults.textButtonColors(contentColor = ErrorCoral)
                    ) {
                        Text("Quit")
                    }
                }
            }
        )
    }
}
