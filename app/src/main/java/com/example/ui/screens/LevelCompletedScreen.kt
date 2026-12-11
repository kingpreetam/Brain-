package com.example.ui.screens

import android.app.Activity
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ads.AdConsentManager
import com.example.ads.AdaptiveBannerAdSlot
import com.example.domain.model.GameMode
import com.example.domain.model.LevelResultSummary
import com.example.ui.components.GameGradientBackground
import com.example.ui.components.PrimaryGradientButton
import com.example.ui.theme.CoinGold
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldSpark
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.RoyalViolet
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.SuccessGreen

@Composable
fun LevelCompletedScreen(
    summary: LevelResultSummary,
    consentManager: AdConsentManager,
    onWatchBonusCoinsAd: (Activity?) -> Unit,
    onNextLevel: (Activity?, GameMode, Int) -> Unit,
    onReplayLevel: (Activity?, GameMode, Int) -> Unit,
    onGoHome: (Activity?) -> Unit
) {
    val activity = LocalContext.current as? Activity
    val popScale = remember { Animatable(0.5f) }

    LaunchedEffect(summary.mode, summary.levelId) {
        popScale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow
            )
        )
    }

    GameGradientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .testTag("level_completed_screen"),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .widthIn(max = 560.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.EmojiEvents,
                    contentDescription = "Victory Trophy",
                    tint = SolarAmber,
                    modifier = Modifier
                        .size(76.dp)
                        .scale(popScale.value)
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = if (summary.isDailyChallenge) "Daily Challenge Complete!" else "Level ${summary.levelId} Cleared!",
                    style = MaterialTheme.typography.displayMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = "${summary.mode.title} · ${summary.difficulty.title}",
                    style = MaterialTheme.typography.titleSmall,
                    color = summary.mode.accentColor
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Star Row
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    for (s in 1..3) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = "Star $s",
                            tint = if (s <= summary.stars) SolarAmber else MaterialTheme.colorScheme.outline,
                            modifier = Modifier
                                .size(44.dp)
                                .scale(popScale.value)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Score & Coins Summary Card
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                    border = BorderStroke(1.2.dp, SuccessGreen.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ResultStatRow("Score Earned", "+${summary.scoreEarned}", ElectricCyan)
                        ResultStatRow("Best Level Score", "${summary.bestScore}", MaterialTheme.colorScheme.onSurface)
                        ResultStatRow("Clear Time", "${summary.elapsedSeconds}s", EmeraldSpark)
                        ResultStatRow(
                            label = "Brain Coins",
                            value = if (summary.coinsEarned > 0) "+${summary.coinsEarned}" else "Already Claimed (Replay)",
                            accent = CoinGold
                        )
                    }
                }

                if (summary.newlyUnlockedAchievements.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = SolarAmber.copy(alpha = 0.18f),
                        border = BorderStroke(1.dp, SolarAmber.copy(alpha = 0.65f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Achievement Unlocked!", style = MaterialTheme.typography.labelLarge, color = SolarAmber)
                            Text(
                                text = summary.newlyUnlockedAchievements.joinToString(" · "),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Voluntary Rewarded Ad for +50 Bonus Brain Coins
                OutlinedButton(
                    onClick = { onWatchBonusCoinsAd(activity) },
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.2.dp, CoinGold.copy(alpha = 0.7f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("results_rewarded_coins_button")
                ) {
                    Icon(Icons.Filled.VideoLibrary, contentDescription = null, tint = CoinGold, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Icon(Icons.Filled.MonetizationOn, contentDescription = null, tint = CoinGold, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Watch Ad for +50 Bonus Brain Coins", color = CoinGold, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(14.dp))

                val nextId = summary.unlockedNextLevelId
                if (nextId != null) {
                    PrimaryGradientButton(
                        text = "Next Level (#$nextId)",
                        icon = Icons.AutoMirrored.Filled.ArrowForward,
                        gradientColors = listOf(SuccessGreen, ElectricCyan),
                        onClick = { onNextLevel(activity, summary.mode, nextId) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("results_next_level_button")
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { onReplayLevel(activity, summary.mode, summary.levelId) },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("results_replay_button")
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Replay")
                    }
                    OutlinedButton(
                        onClick = { onGoHome(activity) },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("results_home_button")
                    ) {
                        Icon(Icons.Filled.Home, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Home")
                    }
                }
            }

            // Adaptive Banner Ad cleanly placed at the bottom of the Results screen (never covering buttons)
            AdaptiveBannerAdSlot(consentManager = consentManager)
        }
    }
}

@Composable
private fun ResultStatRow(label: String, value: String, accent: androidx.compose.ui.graphics.Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(fontFamily = MonoFontFamily),
            color = accent,
            fontWeight = FontWeight.Bold
        )
    }
}
