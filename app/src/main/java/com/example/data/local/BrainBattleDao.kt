package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface BrainBattleDao {

    // Player Profile
    @Query("SELECT * FROM player_profile WHERE id = 1")
    fun observeProfile(): Flow<PlayerProfileEntity?>

    @Query("SELECT * FROM player_profile WHERE id = 1")
    suspend fun getProfileOnce(): PlayerProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: PlayerProfileEntity)

    // Level Progress
    @Query("SELECT * FROM level_progress ORDER BY levelId ASC")
    fun observeAllLevelProgress(): Flow<List<LevelProgressEntity>>

    @Query("SELECT * FROM level_progress WHERE modeName = :modeName ORDER BY levelId ASC")
    fun observeModeProgress(modeName: String): Flow<List<LevelProgressEntity>>

    @Query("SELECT * FROM level_progress WHERE levelId = :levelId")
    suspend fun getLevelProgress(levelId: Int): LevelProgressEntity?

    @Query("SELECT * FROM level_progress")
    suspend fun getAllLevelProgressOnce(): List<LevelProgressEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLevelProgress(progress: LevelProgressEntity)

    @Query("DELETE FROM level_progress")
    suspend fun clearAllLevelProgress()

    // Achievements
    @Query("SELECT * FROM achievements ORDER BY unlocked DESC, coinReward ASC")
    fun observeAchievements(): Flow<List<AchievementEntity>>

    @Query("SELECT * FROM achievements")
    suspend fun getAchievementsOnce(): List<AchievementEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAchievements(items: List<AchievementEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAchievement(item: AchievementEntity)

    @Query("DELETE FROM achievements")
    suspend fun clearAllAchievements()

    // Shop Items
    @Query("SELECT * FROM shop_items ORDER BY category ASC, priceCoins ASC")
    fun observeShopItems(): Flow<List<ShopItemEntity>>

    @Query("SELECT * FROM shop_items")
    suspend fun getShopItemsOnce(): List<ShopItemEntity>

    @Query("SELECT * FROM shop_items WHERE id = :id")
    suspend fun getShopItem(id: String): ShopItemEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertShopItems(items: List<ShopItemEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertShopItem(item: ShopItemEntity)

    @Query("DELETE FROM shop_items")
    suspend fun clearAllShopItems()

    // Daily Challenges
    @Query("SELECT * FROM daily_challenges ORDER BY dateKey DESC")
    fun observeDailyHistory(): Flow<List<DailyChallengeRecordEntity>>

    @Query("SELECT * FROM daily_challenges WHERE dateKey = :dateKey")
    suspend fun getDailyRecord(dateKey: String): DailyChallengeRecordEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyRecord(record: DailyChallengeRecordEntity)

    @Query("DELETE FROM daily_challenges")
    suspend fun clearDailyHistory()

    // Local Leaderboard Score Records
    @Query("SELECT * FROM score_records ORDER BY score DESC, timestampMillis DESC LIMIT 50")
    fun observeGlobalLocalScores(): Flow<List<ScoreRecordEntity>>

    @Query("SELECT * FROM score_records WHERE weekKey = :weekKey ORDER BY score DESC, timestampMillis DESC LIMIT 50")
    fun observeWeeklyLocalScores(weekKey: String): Flow<List<ScoreRecordEntity>>

    @Query("SELECT * FROM score_records WHERE monthKey = :monthKey ORDER BY score DESC, timestampMillis DESC LIMIT 50")
    fun observeMonthlyLocalScores(monthKey: String): Flow<List<ScoreRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScoreRecord(record: ScoreRecordEntity)

    @Query("DELETE FROM score_records")
    suspend fun clearAllScoreRecords()
}
