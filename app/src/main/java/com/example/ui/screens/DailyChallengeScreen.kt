package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.DailyChallengeRecordEntity
import com.example.data.local.PlayerProfileEntity
import com.example.data.repository.GameRepository
import com.example.domain.model.GameMode
import com.example.engine.LevelEngine
import com.example.ui.components.PrimaryGradientButton
import com.example.ui.components.ScreenTopBar
import com.example.ui.theme.CoinGold
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.VividCoral

@Composable
fun DailyChallengeScreen(
    profile: PlayerProfileEntity,
    history: List<DailyChallengeRecordEntity>,
    dailyRewardAvailable: Boolean,
    todayCompleted: Boolean,
    onClaimDailyLogin: () -> Unit,
    onPlayTodayChallenge: (GameMode, Int) -> Unit,
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val todayKey = remember { GameRepository.todayDateKey() }
    val (todayMode, todayLevelNumber) = remember(todayKey) { LevelEngine.getDailyChallengeTarget(todayKey) }
    val todayPuzzle = remember(todayMode, todayLevelNumber) { LevelEngine.getPuzzle(todayMode, todayLevelNumber) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("daily_challenge_screen")
    ) {
        ScreenTopBar(
            title = "Daily Challenge",
            subtitle = "Date: $todayKey · Fresh puzzle every day",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.2.dp, SolarAmber.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(136.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_daily_banner_1796917677090),
                                contentDescription = "Daily Challenge Banner",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(Color(0x55120B2E), Color(0xEE120B2E))
                                        )
                                    )
                            )
                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(16.dp)
                            ) {
                                Text(
                                    text = "TODAY'S FEATURED MODE",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SolarAmber
                                )
                                Text(
                                    text = "${todayPuzzle.mode.title} · ${todayPuzzle.difficulty.title}",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = Color.White
                                )
                            }
                        }
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surface)
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.LocalFireDepartment, contentDescription = null, tint = VividCoral)
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = "Streak: ${profile.currentStreak}d (Best ${profile.bestStreak}d)",
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.MonetizationOn, contentDescription = null, tint = CoinGold, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("+75 Coins", style = MaterialTheme.typography.labelLarge, color = CoinGold)
                                }
                            }

                            PrimaryGradientButton(
                                text = if (todayCompleted) "Replay Today's Challenge" else "Play Today's Challenge",
                                icon = if (todayCompleted) Icons.Filled.CheckCircle else Icons.Filled.PlayArrow,
                                gradientColors = if (todayCompleted) listOf(SuccessGreen, ElectricCyan) else listOf(SolarAmber, VividCoral),
                                onClick = { onPlayTodayChallenge(todayMode, todayLevelNumber) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("daily_play_button")
                            )
                        }
                    }
                }
            }

            // Daily Login Reward
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                    border = BorderStroke(1.dp, CoinGold.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.CardGiftcard, contentDescription = null, tint = CoinGold, modifier = Modifier.size(30.dp))
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Daily Login Bonus", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = if (dailyRewardAvailable) "Claim up to +85 Brain Coins based on your streak!"
                                else "Claimed for $todayKey — come back tomorrow!",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Button(
                            onClick = onClaimDailyLogin,
                            enabled = dailyRewardAvailable,
                            modifier = Modifier.testTag("daily_claim_login_button")
                        ) {
                            Text(if (dailyRewardAvailable) "Claim" else "Done")
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Challenge History (${history.size})",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            if (history.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(modifier = Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.CalendarMonth, contentDescription = null, tint = ElectricCyan)
                            Spacer(Modifier.width(12.dp))
                            Text(
                                text = "Complete today's daily challenge to start your personal calendar log!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(history, key = { it.dateKey }) { rec ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                        border = BorderStroke(1.dp, SuccessGreen.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(rec.dateKey, style = MaterialTheme.typography.titleSmall.copy(fontFamily = MonoFontFamily))
                                Text("${rec.modeName} · ${rec.timeSeconds}s", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("${rec.score} pts", style = MaterialTheme.typography.titleSmall, color = ElectricCyan, fontWeight = FontWeight.Bold)
                                Text("+${rec.coinsEarned} Coins", style = MaterialTheme.typography.labelSmall, color = CoinGold)
                            }
                        }
                    }
                }
            }
        }
    }
}
