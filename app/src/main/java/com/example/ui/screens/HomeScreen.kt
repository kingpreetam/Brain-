package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.PlayerProfileEntity
import com.example.data.repository.PlayerStats
import com.example.domain.model.GameMode
import com.example.ui.components.AnimatedBrainHero
import com.example.ui.components.AvatarBadge
import com.example.ui.components.CoinPill
import com.example.ui.components.PrimaryGradientButton
import com.example.ui.components.StreakPill
import com.example.ui.components.modeIcon
import com.example.ui.theme.CoinGold
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldSpark
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.RoyalViolet
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.VividCoral

@Composable
fun HomeScreen(
    profile: PlayerProfileEntity,
    stats: PlayerStats,
    dailyRewardAvailable: Boolean,
    dailyChallengeCompleted: Boolean,
    nextLevelId: Int,
    onPlayNow: () -> Unit,
    onClaimDailyReward: () -> Unit,
    onOpenMode: (GameMode) -> Unit,
    onOpenAllModes: () -> Unit,
    onOpenDailyChallenge: () -> Unit,
    onOpenLeaderboard: () -> Unit,
    onOpenAchievements: () -> Unit,
    onOpenShop: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .testTag("home_screen"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header: Logo + Profile + Coins + Settings
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(onClick = onOpenProfile)
                    .padding(end = 8.dp, top = 4.dp, bottom = 4.dp)
                    .testTag("home_profile_button")
            ) {
                AvatarBadge(
                    avatarId = profile.avatarId,
                    badgeId = profile.activeBadgeId,
                    size = 46.dp
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = profile.nickname,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Lv.${stats.playerLevel} · ${profile.totalPoints} pts",
                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFontFamily),
                        color = ElectricCyan
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StreakPill(streak = profile.currentStreak)
                CoinPill(coins = profile.brainCoins, onClick = onOpenShop)
                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.8f))
                        .testTag("home_settings_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Settings,
                        contentDescription = "Settings",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        // Hero Banner Card with Animated Brain Illustration + Play Now
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
            border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.35f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "BRAIN BATTLE",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Train Your Brain. Challenge Your Limits!",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "${stats.completedLevels} / ${stats.totalLevels} Levels Cleared",
                            style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFontFamily),
                            color = SolarAmber
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { (stats.completionPercent / 100f).coerceIn(0f, 1f) },
                            color = ElectricCyan,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(50))
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    AnimatedBrainHero(size = 104.dp)
                }

                Spacer(modifier = Modifier.height(16.dp))

                PrimaryGradientButton(
                    text = "Play Now · Level $nextLevelId",
                    icon = Icons.Filled.PlayArrow,
                    gradientColors = listOf(ElectricCyan, RoyalViolet),
                    onClick = onPlayNow,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_play_now_button")
                )
            }
        }

        // Daily Login Reward Bar
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = if (dailyRewardAvailable) CoinGold.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
            border = BorderStroke(
                1.dp,
                if (dailyRewardAvailable) CoinGold.copy(alpha = 0.7f) else MaterialTheme.colorScheme.outline
            ),
            modifier = Modifier
                .fillMaxWidth()
                .clickable(enabled = dailyRewardAvailable, onClick = onClaimDailyReward)
                .testTag("home_daily_reward_card")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(CoinGold.copy(alpha = 0.25f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.CardGiftcard,
                        contentDescription = "Daily Reward",
                        tint = CoinGold
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (dailyRewardAvailable) "Daily Login Reward Ready!" else "Daily Login Reward Claimed",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (dailyRewardAvailable) "Tap to collect bonus Brain Coins (Day ${profile.currentStreak} Streak)"
                        else "Come back tomorrow to extend your ${profile.currentStreak}-day streak!",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (dailyRewardAvailable) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = CoinGold
                    ) {
                        Text(
                            text = "CLAIM",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFF1A1040),
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        // Daily Challenge Spotlight Banner
        Surface(
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(1.dp, SolarAmber.copy(alpha = 0.45f)),
            modifier = Modifier
                .fillMaxWidth()
                .height(112.dp)
                .clickable(onClick = onOpenDailyChallenge)
                .testTag("home_daily_challenge_card")
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Image(
                    painter = painterResource(id = R.drawable.img_daily_banner_1796917677090),
                    contentDescription = "Daily Challenge Arena",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(Color(0xDD110B2E), Color(0x88110B2E), Color(0x44110B2E))
                            )
                        )
                )
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.CalendarMonth,
                                contentDescription = null,
                                tint = SolarAmber,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "DAILY CHALLENGE",
                                style = MaterialTheme.typography.labelMedium,
                                color = SolarAmber
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (dailyChallengeCompleted) "Today's Challenge Cleared!" else "Earn +75 Bonus Brain Coins",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White
                        )
                        Text(
                            text = "Fresh rotating puzzle every date · Streak tracker",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                }
            }
        }

        // 8 Game Modes Carousel
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "8 Game Modes",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "See All",
                style = MaterialTheme.typography.labelLarge,
                color = ElectricCyan,
                modifier = Modifier
                    .clickable(onClick = onOpenAllModes)
                    .padding(horizontal = 8.dp, vertical = 6.dp)
                    .testTag("home_see_all_modes")
            )
        }

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(horizontal = 2.dp)
        ) {
            items(GameMode.entries) { mode ->
                val cleared = stats.modeCompletedCounts[mode] ?: 0
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                    border = BorderStroke(1.2.dp, mode.accentColor.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .width(146.dp)
                        .clickable { onOpenMode(mode) }
                        .testTag("home_mode_${mode.routeKey}")
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(mode.accentColor.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = modeIcon(mode),
                                contentDescription = mode.title,
                                tint = mode.accentColor
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = mode.shortTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1
                        )
                        Text(
                            text = "$cleared / 150 cleared",
                            style = MaterialTheme.typography.labelSmall,
                            color = mode.accentColor
                        )
                    }
                }
            }
        }

        // Quick Action Grid: Achievements, Leaderboard, Shop, All Modes
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            QuickTile(
                title = "Achievements",
                subtitle = "11 Badges",
                icon = Icons.Filled.EmojiEvents,
                accent = SolarAmber,
                onClick = onOpenAchievements,
                modifier = Modifier.weight(1f).testTag("home_achievements_button")
            )
            QuickTile(
                title = "Leaderboard",
                subtitle = "Top Records",
                icon = Icons.Filled.Leaderboard,
                accent = EmeraldSpark,
                onClick = onOpenLeaderboard,
                modifier = Modifier.weight(1f).testTag("home_leaderboard_button")
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            QuickTile(
                title = "Shop",
                subtitle = "Hints & Themes",
                icon = Icons.Filled.ShoppingBag,
                accent = VividCoral,
                onClick = onOpenShop,
                modifier = Modifier.weight(1f).testTag("home_shop_button")
            )
            QuickTile(
                title = "Game Modes",
                subtitle = "1,200 Levels",
                icon = Icons.Filled.SportsEsports,
                accent = RoyalViolet,
                onClick = onOpenAllModes,
                modifier = Modifier.weight(1f).testTag("home_modes_button")
            )
        }

        // Star Summary Footer
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Star, contentDescription = null, tint = SolarAmber, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("${stats.totalStars} Stars", style = MaterialTheme.typography.labelLarge)
                }
                Text("·", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("Best Score: ${stats.bestSingleScore}", style = MaterialTheme.typography.labelLarge)
                Text("·", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("${profile.hintsOwned} Hints", style = MaterialTheme.typography.labelLarge, color = ElectricCyan)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun QuickTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.4f)),
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = title, tint = accent)
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
