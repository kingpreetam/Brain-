package com.example

import com.example.data.local.AchievementEntity
import com.example.data.local.BrainBattleDao
import com.example.data.local.DailyChallengeRecordEntity
import com.example.data.local.LevelProgressEntity
import com.example.data.local.PlayerProfileEntity
import com.example.data.local.ScoreRecordEntity
import com.example.data.local.ShopItemEntity
import com.example.data.repository.GameRepository
import com.example.domain.model.GameMode
import com.example.engine.LevelEngine
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class BrainBattleRepositoryTest {

    private lateinit var repo: GameRepository

    @Before
    fun setup() {
        repo = GameRepository(InMemoryBrainBattleDao())
    }

    @Test
    fun `level completion awards coins once, triggers interstitial every 3 levels, and unlocks achievements`() = runTest {
        repo.ensureInitialized()
        val initialCoins = repo.profileFlow.first().brainCoins

        val firstRes = repo.recordLevelCompletion(
            mode = GameMode.LOGIC,
            levelNumber = 1,
            elapsedSeconds = 10,
            mistakes = 0,
            usedHint = false
        )
        assertTrue(firstRes.isFirstCompletion)
        assertTrue(firstRes.coinsEarned > 0)
        assertEquals(3, firstRes.stars)
        assertEquals(1, firstRes.levelId)
        assertEquals(2, firstRes.unlockedNextLevelId)
        assertFalse(firstRes.shouldShowInterstitial)
        assertTrue(firstRes.newlyUnlockedAchievements.contains("First Victory"))
        assertTrue(repo.profileFlow.first().brainCoins > initialCoins)

        // Replaying completed level prevents duplicate coin farming and does not advance level
        val coinsAfterFirst = repo.profileFlow.first().brainCoins
        val replayRes = repo.recordLevelCompletion(
            mode = GameMode.LOGIC,
            levelNumber = 1,
            elapsedSeconds = 8,
            mistakes = 0,
            usedHint = false
        )
        assertFalse(replayRes.isFirstCompletion)
        assertEquals(0, replayRes.coinsEarned)
        assertEquals(coinsAfterFirst, repo.profileFlow.first().brainCoins)
        assertEquals(2, repo.profileFlow.first().lastPlayedLevel)
        assertFalse(replayRes.shouldShowInterstitial)

        // 3rd completed level triggers interstitial cadence after results
        val thirdRes = repo.recordLevelCompletion(
            mode = GameMode.LOGIC,
            levelNumber = 2,
            elapsedSeconds = 12,
            mistakes = 0,
            usedHint = false
        )
        assertTrue(thirdRes.shouldShowInterstitial)
        assertEquals(3, thirdRes.unlockedNextLevelId)
    }

    @Test
    fun `completing level 138 advances strictly to 139 across all eight game modes without skipping`() = runTest {
        for (mode in GameMode.entries) {
            val freshRepo = GameRepository(InMemoryBrainBattleDao())
            freshRepo.ensureInitialized()

            // Before completing 138, 139 must be locked
            val initialCompleted = freshRepo.allProgressFlow.first().filter { it.completed }.map { it.levelId }.toSet()
            assertFalse("139 should be locked before 138 in $mode", freshRepo.isLevelUnlocked(mode, 139, initialCompleted))

            // Complete Level 138
            val res138 = freshRepo.recordLevelCompletion(
                mode = mode,
                levelNumber = 138,
                elapsedSeconds = 14,
                mistakes = 0,
                usedHint = false
            )
            assertEquals("Displayed cleared level must be 138 in $mode", 138, res138.levelId)
            assertEquals("Mode must remain $mode", mode, res138.mode)
            assertEquals("Next Level after 138 must be 139 (never 146!) in $mode", 139, res138.unlockedNextLevelId)
            assertTrue(res138.isFirstCompletion)
            assertTrue(res138.coinsEarned > 0)

            // Verify exact next puzzle loads level 139 in the same mode
            val nextPuzzle = LevelEngine.getPuzzle(res138.mode, res138.unlockedNextLevelId!!)
            assertEquals(mode, nextPuzzle.mode)
            assertEquals(139, nextPuzzle.levelId)

            // Verify unlock state: 139 is unlocked in this mode ONLY, 140 and 146 stay locked
            val completedAfter138 = freshRepo.allProgressFlow.first().filter { it.completed }.map { it.levelId }.toSet()
            assertTrue("139 must unlock after 138 in $mode", freshRepo.isLevelUnlocked(mode, 139, completedAfter138))
            assertFalse("140 must remain locked after 138 in $mode", freshRepo.isLevelUnlocked(mode, 140, completedAfter138))
            assertFalse("146 must remain locked after 138 in $mode", freshRepo.isLevelUnlocked(mode, 146, completedAfter138))

            // Verify other 7 modes are completely unaffected
            GameMode.entries.filter { it != mode }.forEach { otherMode ->
                assertFalse(
                    "Completing 138 in $mode must not unlock 139 in $otherMode",
                    freshRepo.isLevelUnlocked(otherMode, 139, completedAfter138)
                )
            }

            // Verify Play Now target points strictly to (mode, 139)
            val profileAfter138 = freshRepo.profileFlow.first()
            assertEquals(mode to 139, freshRepo.nextPlayNowTarget(profileAfter138, completedAfter138))

            // Replay Level 138: must NOT award coins, must NOT increase level number, must NOT unlock 140
            val coinsBeforeReplay = profileAfter138.brainCoins
            val completedCountBeforeReplay = freshRepo.statsFlow.first().completedLevels
            val replay138 = freshRepo.recordLevelCompletion(
                mode = mode,
                levelNumber = 138,
                elapsedSeconds = 10,
                mistakes = 0,
                usedHint = false
            )
            assertFalse("Replay must not be marked first completion", replay138.isFirstCompletion)
            assertEquals("Replay must award 0 duplicate coins", 0, replay138.coinsEarned)
            assertEquals("Replay must keep cleared level at 138", 138, replay138.levelId)
            assertEquals("Next Level after replaying 138 must still be 139", 139, replay138.unlockedNextLevelId)

            val profileAfterReplay = freshRepo.profileFlow.first()
            val completedAfterReplay = freshRepo.allProgressFlow.first().filter { it.completed }.map { it.levelId }.toSet()
            assertEquals("Coins must not change on replay", coinsBeforeReplay, profileAfterReplay.brainCoins)
            assertEquals("Completed level count must not increase on replay", completedCountBeforeReplay, freshRepo.statsFlow.first().completedLevels)
            assertEquals("Saved frontier must remain 139 after replay", 139, profileAfterReplay.lastPlayedLevel)
            assertFalse("140 must still be locked after replaying 138", freshRepo.isLevelUnlocked(mode, 140, completedAfterReplay))

            // Now complete Level 139 -> advances strictly to 140
            val res139 = freshRepo.recordLevelCompletion(
                mode = mode,
                levelNumber = 139,
                elapsedSeconds = 12,
                mistakes = 0,
                usedHint = false
            )
            assertEquals(139, res139.levelId)
            assertEquals(140, res139.unlockedNextLevelId)
            assertEquals(140, freshRepo.profileFlow.first().lastPlayedLevel)

            // Replaying earlier Level 138 when already at 140 must NOT regress or increase lastPlayedLevel
            freshRepo.recordLevelCompletion(
                mode = mode,
                levelNumber = 138,
                elapsedSeconds = 9,
                mistakes = 0,
                usedHint = false
            )
            assertEquals(140, freshRepo.profileFlow.first().lastPlayedLevel)

            // Final level (150) has no next level
            val res150 = freshRepo.recordLevelCompletion(
                mode = mode,
                levelNumber = 150,
                elapsedSeconds = 15,
                mistakes = 0,
                usedHint = false
            )
            assertEquals(150, res150.levelId)
            assertNull("Level 150 is the final level of $mode", res150.unlockedNextLevelId)
        }
    }

    @Test
    fun `cross tier progression advances smoothly from 20 to 21 without skipping`() = runTest {
        repo.ensureInitialized()
        val res20 = repo.recordLevelCompletion(
            mode = GameMode.MATH,
            levelNumber = 20,
            elapsedSeconds = 15,
            mistakes = 0,
            usedHint = false
        )
        assertEquals(20, res20.levelId)
        assertEquals(21, res20.unlockedNextLevelId)
        assertEquals(GameMode.MATH to 21, repo.nextPlayNowTarget(repo.profileFlow.first(), repo.allProgressFlow.first().filter { it.completed }.map { it.levelId }.toSet()))
    }

    @Test
    fun `daily login reward prevents double claims and hint spending deducts cleanly`() = runTest {
        repo.ensureInitialized()
        val (claimed1, bonus1) = repo.claimDailyLoginReward()
        assertTrue(claimed1)
        assertTrue(bonus1 >= 25)

        val (claimed2, bonus2) = repo.claimDailyLoginReward()
        assertFalse(claimed2)
        assertEquals(0, bonus2)

        val hintsBefore = repo.profileFlow.first().hintsOwned
        val (spent, _) = repo.spendHint()
        assertTrue(spent)
        assertEquals(hintsBefore - 1, repo.profileFlow.first().hintsOwned)
    }

    @Test
    fun `shop purchase deducts virtual coins, equips theme, and reset restores clean state`() = runTest {
        repo.ensureInitialized()
        val (ok, _) = repo.purchaseOrEquipShopItem("theme_solar")
        assertTrue(ok)
        val profile = repo.profileFlow.first()
        assertEquals("theme_solar", profile.activeThemeId)
        assertEquals(30, profile.brainCoins)

        repo.resetAllProgress()
        val resetProfile = repo.profileFlow.first()
        assertEquals(150, resetProfile.brainCoins)
        assertEquals("theme_cosmic", resetProfile.activeThemeId)
        assertEquals(1, resetProfile.lastPlayedLevel)
    }
}

private class InMemoryBrainBattleDao : BrainBattleDao {
    private val profile = MutableStateFlow<PlayerProfileEntity?>(null)
    private val progress = MutableStateFlow<Map<Int, LevelProgressEntity>>(emptyMap())
    private val achievements = MutableStateFlow<Map<String, AchievementEntity>>(emptyMap())
    private val shop = MutableStateFlow<Map<String, ShopItemEntity>>(emptyMap())
    private val daily = MutableStateFlow<Map<String, DailyChallengeRecordEntity>>(emptyMap())
    private val scores = MutableStateFlow<List<ScoreRecordEntity>>(emptyList())
    private var nextScoreId = 1L

    override fun observeProfile(): Flow<PlayerProfileEntity?> = profile
    override suspend fun getProfileOnce(): PlayerProfileEntity? = profile.value
    override suspend fun upsertProfile(profile: PlayerProfileEntity) { this.profile.value = profile }

    override fun observeAllLevelProgress(): Flow<List<LevelProgressEntity>> =
        progress.map { it.values.sortedBy { p -> p.levelId } }
    override fun observeModeProgress(modeName: String): Flow<List<LevelProgressEntity>> =
        progress.map { it.values.filter { p -> p.modeName == modeName }.sortedBy { p -> p.levelId } }
    override suspend fun getLevelProgress(levelId: Int): LevelProgressEntity? = progress.value[levelId]
    override suspend fun getAllLevelProgressOnce(): List<LevelProgressEntity> = progress.value.values.toList()
    override suspend fun upsertLevelProgress(progress: LevelProgressEntity) {
        this.progress.value = this.progress.value + (progress.levelId to progress)
    }
    override suspend fun clearAllLevelProgress() { progress.value = emptyMap() }

    override fun observeAchievements(): Flow<List<AchievementEntity>> = achievements.map { it.values.toList() }
    override suspend fun getAchievementsOnce(): List<AchievementEntity> = achievements.value.values.toList()
    override suspend fun upsertAchievements(items: List<AchievementEntity>) {
        achievements.value = achievements.value + items.associateBy { it.id }
    }
    override suspend fun upsertAchievement(item: AchievementEntity) {
        achievements.value = achievements.value + (item.id to item)
    }
    override suspend fun clearAllAchievements() { achievements.value = emptyMap() }

    override fun observeShopItems(): Flow<List<ShopItemEntity>> = shop.map { it.values.toList() }
    override suspend fun getShopItemsOnce(): List<ShopItemEntity> = shop.value.values.toList()
    override suspend fun getShopItem(id: String): ShopItemEntity? = shop.value[id]
    override suspend fun upsertShopItems(items: List<ShopItemEntity>) {
        shop.value = shop.value + items.associateBy { it.id }
    }
    override suspend fun upsertShopItem(item: ShopItemEntity) {
        shop.value = shop.value + (item.id to item)
    }
    override suspend fun clearAllShopItems() { shop.value = emptyMap() }

    override fun observeDailyHistory(): Flow<List<DailyChallengeRecordEntity>> =
        daily.map { it.values.sortedByDescending { d -> d.dateKey } }
    override suspend fun getDailyRecord(dateKey: String): DailyChallengeRecordEntity? = daily.value[dateKey]
    override suspend fun upsertDailyRecord(record: DailyChallengeRecordEntity) {
        daily.value = daily.value + (record.dateKey to record)
    }
    override suspend fun clearDailyHistory() { daily.value = emptyMap() }

    override fun observeGlobalLocalScores(): Flow<List<ScoreRecordEntity>> =
        scores.map { it.sortedByDescending { s -> s.score } }
    override fun observeWeeklyLocalScores(weekKey: String): Flow<List<ScoreRecordEntity>> =
        scores.map { it.filter { s -> s.weekKey == weekKey }.sortedByDescending { s -> s.score } }
    override fun observeMonthlyLocalScores(monthKey: String): Flow<List<ScoreRecordEntity>> =
        scores.map { it.filter { s -> s.monthKey == monthKey }.sortedByDescending { s -> s.score } }
    override suspend fun insertScoreRecord(record: ScoreRecordEntity) {
        scores.value = scores.value + record.copy(id = nextScoreId++)
    }
    override suspend fun clearAllScoreRecords() { scores.value = emptyList() }
}
