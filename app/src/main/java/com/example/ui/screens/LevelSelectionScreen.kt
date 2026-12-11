package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ads.AdConsentManager
import com.example.ads.AdaptiveBannerAdSlot
import com.example.data.local.LevelProgressEntity
import com.example.domain.model.DifficultyTier
import com.example.domain.model.GameMode
import com.example.engine.LevelEngine
import com.example.ui.components.ScreenTopBar
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.SuccessGreen

@Composable
fun LevelSelectionScreen(
    mode: GameMode,
    difficulty: DifficultyTier,
    progressMap: Map<Int, LevelProgressEntity>,
    isUnlocked: (Int) -> Boolean,
    consentManager: AdConsentManager,
    onSelectLevel: (Int) -> Unit,
    onLockedClick: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val levelNumbers = remember(mode, difficulty) {
        LevelEngine.getLevelsFor(mode, difficulty)
    }
    val completedCount = levelNumbers.count { levelNum ->
        progressMap[LevelEngine.storageId(mode, levelNum)]?.completed == true
    }
    val tierAccent = difficultyColor(difficulty)

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("level_selection_screen")
    ) {
        ScreenTopBar(
            title = "${mode.shortTitle} · ${difficulty.title}",
            subtitle = "$completedCount / ${levelNumbers.size} levels completed · Tap any unlocked level to play or replay",
            onBack = onBack
        )

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 84.dp),
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(levelNumbers, key = { it }) { levelNumber ->
                val storageId = LevelEngine.storageId(mode, levelNumber)
                val progress = progressMap[storageId]
                val completed = progress?.completed == true
                val unlocked = isUnlocked(levelNumber)
                val stars = progress?.stars ?: 0

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = when {
                        completed -> SuccessGreen.copy(alpha = 0.16f)
                        unlocked -> MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)
                        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                    },
                    border = BorderStroke(
                        width = if (unlocked) 1.3.dp else 1.dp,
                        color = when {
                            completed -> SuccessGreen.copy(alpha = 0.65f)
                            unlocked -> tierAccent.copy(alpha = 0.65f)
                            else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                        }
                    ),
                    modifier = Modifier
                        .aspectRatio(0.95f)
                        .clickable {
                            if (unlocked) onSelectLevel(levelNumber) else onLockedClick()
                        }
                        .testTag("level_tile_$levelNumber")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(8.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "LV",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (completed) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = "Completed",
                                    tint = SuccessGreen,
                                    modifier = Modifier.size(15.dp)
                                )
                            } else if (!unlocked) {
                                Icon(
                                    imageVector = Icons.Filled.Lock,
                                    contentDescription = "Locked",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }

                        Text(
                            text = levelNumber.toString(),
                            style = MaterialTheme.typography.titleLarge.copy(fontFamily = MonoFontFamily),
                            fontWeight = FontWeight.ExtraBold,
                            color = if (unlocked) MaterialTheme.colorScheme.onSurface
                            else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            for (s in 1..3) {
                                Icon(
                                    imageVector = Icons.Filled.Star,
                                    contentDescription = null,
                                    tint = if (s <= stars) SolarAmber else MaterialTheme.colorScheme.outline,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Adaptive Banner Ad cleanly docked below level grid (never overlaps grid items or buttons)
        Spacer(modifier = Modifier.height(4.dp))
        AdaptiveBannerAdSlot(consentManager = consentManager)
    }
}
