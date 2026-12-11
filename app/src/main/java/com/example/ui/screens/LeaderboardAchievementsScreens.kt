package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.OfflinePin
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.AchievementEntity
import com.example.data.local.ScoreRecordEntity
import com.example.ui.components.AvatarBadge
import com.example.ui.components.ScreenTopBar
import com.example.ui.theme.CoinGold
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldSpark
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.SuccessGreen

@Composable
fun LeaderboardScreen(
    globalScores: List<ScoreRecordEntity>,
    weeklyScores: List<ScoreRecordEntity>,
    monthlyScores: List<ScoreRecordEntity>,
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("All-Time", "Weekly", "Monthly")
    val activeList = when (selectedTab) {
        1 -> weeklyScores
        2 -> monthlyScores
        else -> globalScores
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("leaderboard_screen")
    ) {
        ScreenTopBar(
            title = "Leaderboard",
            subtitle = "Local Device Records · Offline-ready rankings",
            onBack = onBack
        )

        // Clear offline local-device banner per Section 11
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = EmeraldSpark.copy(alpha = 0.14f),
            border = BorderStroke(1.dp, EmeraldSpark.copy(alpha = 0.45f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.OfflinePin, contentDescription = null, tint = EmeraldSpark, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Showing Local Device Records (no online account required).",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = Color.Transparent,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
        ) {
            tabs.forEachIndexed { idx, label ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = { Text(label) }
                )
            }
        }

        if (activeList.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = SolarAmber, modifier = Modifier.size(56.dp))
                    Spacer(Modifier.height(12.dp))
                    Text("No Local Records Yet", style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Complete any puzzle level or daily challenge to post your top scores on this device!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                itemsIndexed(activeList, key = { _, rec -> rec.id }) { idx, rec ->
                    val rankColor = when (idx) {
                        0 -> CoinGold
                        1 -> Color(0xFFC0C9D9)
                        2 -> Color(0xFFCD7F32)
                        else -> ElectricCyan
                    }
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                        border = BorderStroke(1.dp, if (idx < 3) rankColor.copy(alpha = 0.6f) else MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(rankColor.copy(alpha = 0.22f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "#${idx + 1}",
                                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = MonoFontFamily),
                                    color = rankColor
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            AvatarBadge(avatarId = rec.avatarId, size = 40.dp)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(rec.playerNickname, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = "Lv.${rec.playerLevel} · ${rec.modeName} #${rec.levelId}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = "${rec.score}",
                                style = MaterialTheme.typography.titleMedium.copy(fontFamily = MonoFontFamily),
                                color = ElectricCyan,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AchievementsScreen(
    achievements: List<AchievementEntity>,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val unlockedCount = achievements.count { it.unlocked }

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("achievements_screen")
    ) {
        ScreenTopBar(
            title = "Achievements",
            subtitle = "$unlockedCount / ${achievements.size} unlocked · Auto-awards Brain Coins",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            itemsIndexed(achievements, key = { _, a -> a.id }) { _, ach ->
                val accent = if (ach.unlocked) SolarAmber else MaterialTheme.colorScheme.outline
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = if (ach.unlocked) SolarAmber.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                    border = BorderStroke(if (ach.unlocked) 1.4.dp else 1.dp, accent),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("achievement_${ach.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(if (ach.unlocked) SolarAmber.copy(alpha = 0.25f) else MaterialTheme.colorScheme.surfaceVariant),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (ach.unlocked) Icons.Filled.Star else Icons.Filled.Lock,
                                contentDescription = if (ach.unlocked) "Unlocked" else "Locked",
                                tint = if (ach.unlocked) SolarAmber else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = ach.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = ach.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Column(horizontalAlignment = Alignment.End) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.MonetizationOn, contentDescription = null, tint = CoinGold, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(3.dp))
                                Text("+${ach.coinReward}", style = MaterialTheme.typography.labelLarge, color = CoinGold)
                            }
                            Text(
                                text = if (ach.unlocked) "UNLOCKED" else "LOCKED",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (ach.unlocked) SuccessGreen else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}
