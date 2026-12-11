package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "player_profile")
data class PlayerProfileEntity(
    @PrimaryKey val id: Int = 1,
    val nickname: String = "Brain Challenger",
    val avatarId: String = "avatar_bolt",
    val brainCoins: Int = 150,
    val totalPoints: Long = 0L,
    val hintsOwned: Int = 5,
    val currentStreak: Int = 1,
    val bestStreak: Int = 1,
    val lastLoginDate: String = "",
    val lastDailyRewardDate: String = "",
    val lastDailyChallengeDate: String = "",
    val levelsCompletedSinceAd: Int = 0,
    val activeThemeId: String = "theme_cosmic",
    val activeEffectId: String = "effect_spark",
    val activeBadgeId: String = "badge_rookie",
    val welcomeCompleted: Boolean = false,
    val consecutiveCorrectAnswers: Int = 0,
    val lastPlayedMode: String = "LOGIC",
    val lastPlayedLevel: Int = 1
)

@Entity(tableName = "level_progress")
data class LevelProgressEntity(
    @PrimaryKey val levelId: Int, // Composite storageId = mode.ordinal * 1000 + levelNumber
    val levelNumber: Int = 1,     // Sequential 1..150 level number within mode
    val modeName: String,
    val difficultyName: String,
    val completed: Boolean = false,
    val bestScore: Int = 0,
    val bestTimeSeconds: Int = 0,
    val stars: Int = 0,
    val attempts: Int = 0,
    val rewardClaimed: Boolean = false,
    val lastPlayedMillis: Long = 0L
)

@Entity(tableName = "achievements")
data class AchievementEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val iconKey: String,
    val coinReward: Int,
    val unlocked: Boolean = false,
    val unlockedAtMillis: Long = 0L,
    val rewardClaimed: Boolean = false
)

@Entity(tableName = "shop_items")
data class ShopItemEntity(
    @PrimaryKey val id: String,
    val category: String, // HINT_PACK, AVATAR, THEME, EFFECT, COSMETIC
    val name: String,
    val description: String,
    val priceCoins: Int,
    val owned: Boolean = false,
    val equipped: Boolean = false,
    val previewKey: String,
    val quantityGranted: Int = 1
)

@Entity(tableName = "daily_challenges")
data class DailyChallengeRecordEntity(
    @PrimaryKey val dateKey: String,
    val completed: Boolean,
    val score: Int,
    val coinsEarned: Int,
    val modeName: String,
    val timeSeconds: Int,
    val completedAtMillis: Long
)

@Entity(tableName = "score_records")
data class ScoreRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val playerNickname: String,
    val avatarId: String,
    val modeName: String,
    val levelId: Int,
    val score: Int,
    val playerLevel: Int,
    val timestampMillis: Long,
    val weekKey: String,
    val monthKey: String
)
