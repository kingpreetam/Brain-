package com.example.ui.screens

import android.app.Activity
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.PlayerProfileEntity
import com.example.data.local.ShopItemEntity
import com.example.data.repository.PlayerStats
import com.example.domain.model.GameMode
import com.example.ui.components.AvatarBadge
import com.example.ui.components.CoinPill
import com.example.ui.components.ScreenTopBar
import com.example.ui.theme.CoinGold
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.RoyalViolet
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.SuccessGreen

@Composable
fun ShopScreen(
    profile: PlayerProfileEntity,
    items: List<ShopItemEntity>,
    onPurchaseOrEquip: (String) -> Unit,
    onWatchAdForCoins: (Activity?) -> Unit,
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val activity = LocalContext.current as? Activity
    val categories = listOf(
        "ALL" to "All",
        "HINT_PACK" to "Hints",
        "AVATAR" to "Avatars",
        "THEME" to "Themes",
        "EFFECT" to "Effects",
        "COSMETIC" to "Badges"
    )
    var selectedCategory by remember { mutableStateOf("ALL") }
    val filtered = remember(items, selectedCategory) {
        if (selectedCategory == "ALL") items else items.filter { it.category == selectedCategory }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("shop_screen")
    ) {
        ScreenTopBar(
            title = "Brain Shop",
            subtitle = "Spend virtual Brain Coins · Fair fixed pricing",
            onBack = onBack,
            trailing = { CoinPill(coins = profile.brainCoins) }
        )

        // Optional Rewarded Ad Banner for Free Coins
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = CoinGold.copy(alpha = 0.16f),
            border = BorderStroke(1.dp, CoinGold.copy(alpha = 0.55f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp)
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.VideoLibrary, contentDescription = null, tint = CoinGold)
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Free +50 Brain Coins", style = MaterialTheme.typography.titleSmall)
                    Text("Watch an optional rewarded video anytime", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                OutlinedButton(
                    onClick = { onWatchAdForCoins(activity) },
                    modifier = Modifier.testTag("shop_rewarded_coins_button")
                ) {
                    Text("Watch")
                }
            }
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(categories) { (key, label) ->
                FilterChip(
                    selected = selectedCategory == key,
                    onClick = { selectedCategory = key },
                    label = { Text(label) }
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(filtered, key = { it.id }) { item ->
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                    border = BorderStroke(
                        1.2.dp,
                        if (item.equipped) SuccessGreen else MaterialTheme.colorScheme.outline
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("shop_item_${item.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        when (item.category) {
                            "AVATAR" -> AvatarBadge(avatarId = item.previewKey, size = 48.dp)
                            else -> {
                                val icon = when (item.category) {
                                    "HINT_PACK" -> Icons.Filled.Lightbulb
                                    "THEME" -> Icons.Filled.Palette
                                    "EFFECT" -> Icons.Filled.AutoAwesome
                                    else -> Icons.Filled.WorkspacePremium
                                }
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(RoyalViolet.copy(alpha = 0.22f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(icon, contentDescription = item.name, tint = ElectricCyan)
                                }
                            }
                        }

                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.name, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = item.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.width(10.dp))

                        Button(
                            onClick = { onPurchaseOrEquip(item.id) },
                            enabled = !item.equipped,
                            modifier = Modifier.testTag("shop_buy_${item.id}")
                        ) {
                            when {
                                item.equipped -> {
                                    Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Active")
                                }
                                item.owned && item.category != "HINT_PACK" -> {
                                    Text("Equip")
                                }
                                else -> {
                                    Icon(Icons.Filled.MonetizationOn, contentDescription = null, tint = CoinGold, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("${item.priceCoins}")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileScreen(
    profile: PlayerProfileEntity,
    stats: PlayerStats,
    ownedAvatars: List<ShopItemEntity>,
    unlockedAchievementsCount: Int,
    totalAchievementsCount: Int,
    onSaveProfile: (nickname: String, avatarId: String) -> Unit,
    onOpenAchievements: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var nicknameInput by remember(profile.nickname) { mutableStateOf(profile.nickname) }
    var selectedAvatar by remember(profile.avatarId) { mutableStateOf(profile.avatarId) }
    val avatarOptions = ownedAvatars.map { it.previewKey }.ifEmpty { listOf("avatar_bolt") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("profile_screen")
    ) {
        ScreenTopBar(
            title = "Player Profile",
            subtitle = "Local profile · Customize nickname & avatar",
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Identity & Customization Card
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    AvatarBadge(avatarId = selectedAvatar, badgeId = profile.activeBadgeId, size = 82.dp)

                    Text(
                        text = "Level ${stats.playerLevel} Thinker",
                        style = MaterialTheme.typography.titleLarge,
                        color = ElectricCyan
                    )

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(avatarOptions) { av ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(
                                    if (selectedAvatar == av) 2.5.dp else 1.dp,
                                    if (selectedAvatar == av) ElectricCyan else MaterialTheme.colorScheme.outline
                                ),
                                modifier = Modifier.clickable { selectedAvatar = av }
                            ) {
                                AvatarBadge(avatarId = av, size = 46.dp, modifier = Modifier.padding(6.dp))
                            }
                        }
                    }

                    OutlinedTextField(
                        value = nicknameInput,
                        onValueChange = { if (it.length <= 20) nicknameInput = it },
                        label = { Text("Nickname") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_nickname_field")
                    )

                    Button(
                        onClick = { onSaveProfile(nicknameInput, selectedAvatar) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_save_button")
                    ) {
                        Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Save Profile")
                    }
                }
            }

            // Core Stats Summary
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCard("Total Points", "${profile.totalPoints}", ElectricCyan, Modifier.weight(1f))
                StatCard("Brain Coins", "${profile.brainCoins}", CoinGold, Modifier.weight(1f))
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCard("Levels Cleared", "${stats.completedLevels}/${stats.totalLevels}", SuccessGreen, Modifier.weight(1f))
                StatCard("Best Score", "${stats.bestSingleScore}", SolarAmber, Modifier.weight(1f))
            }

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                border = BorderStroke(1.dp, SolarAmber.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenAchievements)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Achievements Unlocked", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "$unlockedAchievementsCount / $totalAchievementsCount",
                        style = MaterialTheme.typography.titleMedium.copy(fontFamily = MonoFontFamily),
                        color = SolarAmber,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Per-Mode Mastery Breakdown
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Game Statistics by Mode", style = MaterialTheme.typography.titleMedium)
                    GameMode.entries.forEach { mode ->
                        val count = stats.modeCompletedCounts[mode] ?: 0
                        Column {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(mode.title, style = MaterialTheme.typography.bodySmall)
                                Text("$count / 150", style = MaterialTheme.typography.labelSmall, color = mode.accentColor)
                            }
                            Spacer(Modifier.height(4.dp))
                            LinearProgressIndicator(
                                progress = { (count / 150f).coerceIn(0f, 1f) },
                                color = mode.accentColor,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(50))
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun StatCard(label: String, value: String, accent: androidx.compose.ui.graphics.Color, modifier: Modifier) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.4f)),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(4.dp))
            Text(value, style = MaterialTheme.typography.titleLarge.copy(fontFamily = MonoFontFamily), color = accent, fontWeight = FontWeight.Bold)
        }
    }
}
