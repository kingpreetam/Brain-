package com.example.data.repository

import com.example.data.local.AchievementEntity
import com.example.data.local.BrainBattleDao
import com.example.data.local.DailyChallengeRecordEntity
import com.example.data.local.LevelProgressEntity
import com.example.data.local.PlayerProfileEntity
import com.example.data.local.ScoreRecordEntity
import com.example.data.local.ShopItemEntity
import com.example.domain.model.DifficultyTier
import com.example.domain.model.GameMode
import com.example.domain.model.LevelResultSummary
import com.example.engine.LevelEngine
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class PlayerStats(
    val completedLevels: Int = 0,
    val totalLevels: Int = LevelEngine.TOTAL_LEVELS,
    val completionPercent: Float = 0f,
    val playerLevel: Int = 1,
    val bestSingleScore: Int = 0,
    val totalStars: Int = 0,
    val modeCompletedCounts: Map<GameMode, Int> = emptyMap()
)

class GameRepository(private val dao: BrainBattleDao) {

    val profileFlow: Flow<PlayerProfileEntity> = dao.observeProfile().map { it ?: PlayerProfileEntity() }
    val allProgressFlow: Flow<List<LevelProgressEntity>> = dao.observeAllLevelProgress()
    val achievementsFlow: Flow<List<AchievementEntity>> = dao.observeAchievements()
    val shopItemsFlow: Flow<List<ShopItemEntity>> = dao.observeShopItems()
    val dailyHistoryFlow: Flow<List<DailyChallengeRecordEntity>> = dao.observeDailyHistory()
    val globalLocalScoresFlow: Flow<List<ScoreRecordEntity>> = dao.observeGlobalLocalScores()

    fun weeklyLocalScoresFlow(): Flow<List<ScoreRecordEntity>> = dao.observeWeeklyLocalScores(currentWeekKey())
    fun monthlyLocalScoresFlow(): Flow<List<ScoreRecordEntity>> = dao.observeMonthlyLocalScores(currentMonthKey())

    val statsFlow: Flow<PlayerStats> = allProgressFlow.map { list ->
        val completed = list.filter { it.completed }
        val byMode = GameMode.entries.associateWith { mode ->
            completed.count { it.modeName == mode.name }
        }
        val playerLv = (completed.size / 3) + 1
        PlayerStats(
            completedLevels = completed.size,
            totalLevels = LevelEngine.TOTAL_LEVELS,
            completionPercent = (completed.size.toFloat() / LevelEngine.TOTAL_LEVELS.toFloat()) * 100f,
            playerLevel = playerLv,
            bestSingleScore = list.maxOfOrNull { it.bestScore } ?: 0,
            totalStars = completed.sumOf { it.stars },
            modeCompletedCounts = byMode
        )
    }

    suspend fun ensureInitialized() {
        val today = todayDateKey()
        val existingProfile = dao.getProfileOnce()
        if (existingProfile == null) {
            dao.upsertProfile(
                PlayerProfileEntity(
                    id = 1,
                    nickname = "Brain Challenger",
                    avatarId = "avatar_bolt",
                    brainCoins = 150,
                    totalPoints = 0L,
                    hintsOwned = 5,
                    currentStreak = 1,
                    bestStreak = 1,
                    lastLoginDate = today
                )
            )
        } else if (existingProfile.lastLoginDate != today) {
            val yesterday = yesterdayDateKey()
            val nextStreak = if (existingProfile.lastLoginDate == yesterday) {
                existingProfile.currentStreak + 1
            } else {
                1
            }
            dao.upsertProfile(
                existingProfile.copy(
                    currentStreak = nextStreak,
                    bestStreak = maxOf(existingProfile.bestStreak, nextStreak),
                    lastLoginDate = today
                )
            )
        }

        if (dao.getAchievementsOnce().isEmpty()) {
            dao.upsertAchievements(defaultAchievements())
        }
        if (dao.getShopItemsOnce().isEmpty()) {
            dao.upsertShopItems(defaultShopItems())
        }
    }

    suspend fun completeWelcome(nickname: String, avatarId: String) {
        ensureInitialized()
        val current = dao.getProfileOnce() ?: PlayerProfileEntity()
        val cleanName = nickname.trim().take(20).ifEmpty { "Brain Challenger" }
        dao.upsertProfile(
            current.copy(
                nickname = cleanName,
                avatarId = avatarId,
                welcomeCompleted = true
            )
        )
    }

    suspend fun updateProfile(nickname: String, avatarId: String) {
        val current = dao.getProfileOnce() ?: PlayerProfileEntity()
        val cleanName = nickname.trim().take(20).ifEmpty { current.nickname }
        dao.upsertProfile(current.copy(nickname = cleanName, avatarId = avatarId))
    }

    fun isLevelUnlocked(mode: GameMode, levelNumber: Int, completedStorageIds: Set<Int>): Boolean {
        if (levelNumber !in 1..LevelEngine.LEVELS_PER_MODE) return false
        // Entry level of each difficulty tier (1, 21, 51, 91, 131) is always unlocked so players can explore every tier
        if (DifficultyTier.entries.any { it.levelRange.first == levelNumber }) return true
        // Every subsequent level unlocks strictly when the exact previous level in the same mode is completed
        return LevelEngine.storageId(mode, levelNumber - 1) in completedStorageIds
    }

    fun nextPlayNowTarget(profile: PlayerProfileEntity, completedStorageIds: Set<Int>): Pair<GameMode, Int> {
        val preferredMode = GameMode.fromKey(profile.lastPlayedMode)
        val preferredLevel = profile.lastPlayedLevel.coerceIn(1, LevelEngine.LEVELS_PER_MODE)
        val preferredStorageId = LevelEngine.storageId(preferredMode, preferredLevel)
        if (preferredStorageId !in completedStorageIds && isLevelUnlocked(preferredMode, preferredLevel, completedStorageIds)) {
            return preferredMode to preferredLevel
        }
        for (levelNum in 1..LevelEngine.LEVELS_PER_MODE) {
            val sid = LevelEngine.storageId(preferredMode, levelNum)
            if (sid !in completedStorageIds && isLevelUnlocked(preferredMode, levelNum, completedStorageIds)) {
                return preferredMode to levelNum
            }
        }
        for (mode in GameMode.entries) {
            for (levelNum in 1..LevelEngine.LEVELS_PER_MODE) {
                val sid = LevelEngine.storageId(mode, levelNum)
                if (sid !in completedStorageIds && isLevelUnlocked(mode, levelNum, completedStorageIds)) {
                    return mode to levelNum
                }
            }
        }
        return preferredMode to 1
    }

    suspend fun claimDailyLoginReward(): Pair<Boolean, Int> {
        ensureInitialized()
        val today = todayDateKey()
        val profile = dao.getProfileOnce() ?: return Pair(false, 0)
        if (profile.lastDailyRewardDate == today) return Pair(false, 0)

        val bonus = 25 + ((profile.currentStreak.coerceAtMost(7) - 1) * 10)
        dao.upsertProfile(
            profile.copy(
                brainCoins = profile.brainCoins + bonus,
                lastDailyRewardDate = today
            )
        )
        evaluateAchievements()
        return Pair(true, bonus)
    }

    suspend fun spendHint(coinCostFallback: Int = 20): Pair<Boolean, String> {
        val profile = dao.getProfileOnce() ?: return Pair(false, "Profile not ready")
        return when {
            profile.hintsOwned > 0 -> {
                dao.upsertProfile(profile.copy(hintsOwned = profile.hintsOwned - 1))
                Pair(true, "Used 1 Hint (${profile.hintsOwned - 1} left)")
            }
            profile.brainCoins >= coinCostFallback -> {
                dao.upsertProfile(profile.copy(brainCoins = profile.brainCoins - coinCostFallback))
                Pair(true, "Unlocked hint for $coinCostFallback Brain Coins")
            }
            else -> Pair(false, "Not enough hints or Brain Coins! Watch a rewarded ad or complete levels.")
        }
    }

    suspend fun grantRewardedAdBonus(rewardType: String): String {
        val profile = dao.getProfileOnce() ?: return "Reward unavailable"
        return when (rewardType) {
            "HINT" -> {
                dao.upsertProfile(profile.copy(hintsOwned = profile.hintsOwned + 2))
                "+2 Hints added!"
            }
            "COINS" -> {
                dao.upsertProfile(profile.copy(brainCoins = profile.brainCoins + 50))
                "+50 Brain Coins earned!"
            }
            "CONTINUE" -> {
                dao.upsertProfile(profile.copy(hintsOwned = profile.hintsOwned + 1))
                "Challenge extended +1 Hint!"
            }
            else -> {
                dao.upsertProfile(profile.copy(brainCoins = profile.brainCoins + 35))
                "+35 Brain Coins earned!"
            }
        }
    }

    suspend fun recordIncorrectAnswer() {
        val profile = dao.getProfileOnce() ?: return
        dao.upsertProfile(profile.copy(consecutiveCorrectAnswers = 0))
    }

    /**
     * Records a completed level with duplicate-reward protection, streak multipliers,
     * local leaderboard logging, interstitial cadence tracking (every 3 completed levels),
     * and automatic achievement evaluation.
     */
    suspend fun recordLevelCompletion(
        mode: GameMode,
        levelNumber: Int,
        elapsedSeconds: Int,
        mistakes: Int,
        usedHint: Boolean,
        isDailyChallenge: Boolean = false
    ): LevelResultSummary {
        ensureInitialized()
        val safeLevelNumber = levelNumber.coerceIn(1, LevelEngine.LEVELS_PER_MODE)
        val storageId = LevelEngine.storageId(mode, safeLevelNumber)
        val difficulty = LevelEngine.difficultyForLevel(safeLevelNumber)
        val profile = dao.getProfileOnce() ?: PlayerProfileEntity()
        val existing = dao.getLevelProgress(storageId)

        val timeAllowance = difficulty.timeAllowanceSeconds
        val speedBonus = ((timeAllowance - elapsedSeconds).coerceAtLeast(0)) * 5
        val streakBonus = (profile.consecutiveCorrectAnswers.coerceAtMost(10)) * 15
        val accuracyPenalty = mistakes * 20 + (if (usedHint) 15 else 0)
        val rawScore = (difficulty.basePoints + speedBonus + streakBonus - accuracyPenalty)
            .coerceAtLeast(difficulty.basePoints / 2)

        val stars = when {
            mistakes == 0 && elapsedSeconds <= timeAllowance -> 3
            mistakes <= 1 -> 2
            else -> 1
        }

        val today = todayDateKey()
        val isFirstCompletion = existing == null || !existing.completed
        val alreadyClaimedLevelCoins = existing?.rewardClaimed == true

        // Prevent duplicate coin farming on replayed levels (only first completion or daily challenge awards full coins)
        val coinsEarned = when {
            isDailyChallenge -> {
                val dailyExisting = dao.getDailyRecord(today)
                if (dailyExisting == null || !dailyExisting.completed) 75 else 0
            }
            !alreadyClaimedLevelCoins -> difficulty.coinReward + (stars * 5)
            else -> 0
        }

        val newBestScore = maxOf(existing?.bestScore ?: 0, rawScore)
        val newBestTime = if (existing == null || existing.bestTimeSeconds == 0) {
            elapsedSeconds
        } else {
            minOf(existing.bestTimeSeconds, elapsedSeconds)
        }

        if (!isDailyChallenge) {
            dao.upsertLevelProgress(
                LevelProgressEntity(
                    levelId = storageId,
                    levelNumber = safeLevelNumber,
                    modeName = mode.name,
                    difficultyName = difficulty.name,
                    completed = true,
                    bestScore = newBestScore,
                    bestTimeSeconds = newBestTime,
                    stars = maxOf(existing?.stars ?: 0, stars),
                    attempts = (existing?.attempts ?: 0) + 1,
                    rewardClaimed = true,
                    lastPlayedMillis = System.currentTimeMillis()
                )
            )
        } else {
            val dailyExisting = dao.getDailyRecord(today)
            if (dailyExisting == null || !dailyExisting.completed) {
                dao.upsertDailyRecord(
                    DailyChallengeRecordEntity(
                        dateKey = today,
                        completed = true,
                        score = rawScore,
                        coinsEarned = coinsEarned,
                        modeName = mode.name,
                        timeSeconds = elapsedSeconds,
                        completedAtMillis = System.currentTimeMillis()
                    )
                )
            }
        }

        val nextLevelNumber = if (!isDailyChallenge) LevelEngine.nextLevelNumber(safeLevelNumber) else null

        // Update player profile + interstitial counter (every 3 successfully completed levels)
        // Replay MUST NOT advance or overwrite the player's saved progression level.
        val newLevelsSinceAd = profile.levelsCompletedSinceAd + 1
        val shouldShowInterstitial = newLevelsSinceAd >= 3
        val pointsAdded = if (isFirstCompletion || isDailyChallenge) rawScore.toLong()
        else (rawScore - (existing?.bestScore ?: 0)).coerceAtLeast(0).toLong()

        val updatedLastPlayedMode = if (!isDailyChallenge && isFirstCompletion) mode.name else profile.lastPlayedMode
        val updatedLastPlayedLevel = if (!isDailyChallenge && isFirstCompletion) {
            nextLevelNumber ?: safeLevelNumber
        } else {
            profile.lastPlayedLevel
        }

        val updatedProfile = profile.copy(
            brainCoins = profile.brainCoins + coinsEarned,
            totalPoints = profile.totalPoints + pointsAdded,
            consecutiveCorrectAnswers = profile.consecutiveCorrectAnswers + 1,
            levelsCompletedSinceAd = if (shouldShowInterstitial) 0 else newLevelsSinceAd,
            lastDailyChallengeDate = if (isDailyChallenge) today else profile.lastDailyChallengeDate,
            lastPlayedMode = updatedLastPlayedMode,
            lastPlayedLevel = updatedLastPlayedLevel
        )
        dao.upsertProfile(updatedProfile)

        // Log local device leaderboard entry with exact sequential level number
        val allProgress = dao.getAllLevelProgressOnce()
        val playerLevel = (allProgress.count { it.completed } / 3) + 1
        dao.insertScoreRecord(
            ScoreRecordEntity(
                playerNickname = updatedProfile.nickname,
                avatarId = updatedProfile.avatarId,
                modeName = if (isDailyChallenge) "DAILY" else mode.name,
                levelId = safeLevelNumber,
                score = rawScore,
                playerLevel = playerLevel,
                timestampMillis = System.currentTimeMillis(),
                weekKey = currentWeekKey(),
                monthKey = currentMonthKey()
            )
        )

        val unlockedNames = evaluateAchievements()

        return LevelResultSummary(
            levelId = safeLevelNumber,
            mode = mode,
            difficulty = difficulty,
            scoreEarned = rawScore,
            bestScore = newBestScore,
            coinsEarned = coinsEarned,
            stars = stars,
            elapsedSeconds = elapsedSeconds,
            isFirstCompletion = isFirstCompletion,
            isDailyChallenge = isDailyChallenge,
            unlockedNextLevelId = nextLevelNumber,
            newlyUnlockedAchievements = unlockedNames,
            shouldShowInterstitial = shouldShowInterstitial
        )
    }

    suspend fun evaluateAchievements(): List<String> {
        val profile = dao.getProfileOnce() ?: return emptyList()
        val progress = dao.getAllLevelProgressOnce().filter { it.completed }
        val totalCompleted = progress.size
        val byMode = GameMode.entries.associateWith { mode -> progress.count { it.modeName == mode.name } }
        val achievements = dao.getAchievementsOnce()
        if (achievements.isEmpty()) return emptyList()

        val newlyUnlocked = mutableListOf<String>()
        var bonusCoins = 0

        for (ach in achievements) {
            if (ach.unlocked) continue
            val earned = when (ach.id) {
                "ach_first_victory" -> totalCompleted >= 1
                "ach_10_levels" -> totalCompleted >= 10
                "ach_50_levels" -> totalCompleted >= 50
                "ach_100_levels" -> totalCompleted >= 100
                "ach_logic_champ" -> (byMode[GameMode.LOGIC] ?: 0) >= 10
                "ach_math_expert" -> (byMode[GameMode.MATH] ?: 0) >= 10
                "ach_memory_master" -> (byMode[GameMode.MEMORY] ?: 0) >= 10
                "ach_speed_master" -> (byMode[GameMode.SPEED] ?: 0) >= 10
                "ach_pattern_genius" -> (byMode[GameMode.PATTERN] ?: 0) >= 10
                "ach_7_day_streak" -> profile.bestStreak >= 7
                "ach_brain_champion" -> GameMode.entries.all { (byMode[it] ?: 0) >= 5 } && totalCompleted >= 40
                else -> false
            }
            if (earned) {
                dao.upsertAchievement(
                    ach.copy(
                        unlocked = true,
                        unlockedAtMillis = System.currentTimeMillis(),
                        rewardClaimed = true
                    )
                )
                newlyUnlocked.add(ach.title)
                bonusCoins += ach.coinReward
            }
        }

        if (bonusCoins > 0) {
            val latest = dao.getProfileOnce() ?: profile
            dao.upsertProfile(latest.copy(brainCoins = latest.brainCoins + bonusCoins))
        }
        return newlyUnlocked
    }

    suspend fun purchaseOrEquipShopItem(itemId: String): Pair<Boolean, String> {
        val item = dao.getShopItem(itemId) ?: return Pair(false, "Item not found")
        val profile = dao.getProfileOnce() ?: return Pair(false, "Profile not ready")

        // Consumable Hint Packs can always be purchased with Brain Coins
        if (item.category == "HINT_PACK") {
            if (profile.brainCoins < item.priceCoins) {
                return Pair(false, "Need ${item.priceCoins - profile.brainCoins} more Brain Coins")
            }
            dao.upsertProfile(
                profile.copy(
                    brainCoins = profile.brainCoins - item.priceCoins,
                    hintsOwned = profile.hintsOwned + item.quantityGranted
                )
            )
            return Pair(true, "Purchased ${item.name}! (+${item.quantityGranted} Hints)")
        }

        // Owned cosmetic item -> equip immediately
        if (item.owned) {
            equipCosmetic(item, profile)
            return Pair(true, "Equipped ${item.name}!")
        }

        // Buy cosmetic item
        if (profile.brainCoins < item.priceCoins) {
            return Pair(false, "Need ${item.priceCoins - profile.brainCoins} more Brain Coins")
        }
        val updatedProfile = profile.copy(brainCoins = profile.brainCoins - item.priceCoins)
        dao.upsertProfile(updatedProfile)
        val boughtItem = item.copy(owned = true)
        dao.upsertShopItem(boughtItem)
        equipCosmetic(boughtItem, updatedProfile)
        return Pair(true, "Unlocked & equipped ${item.name}!")
    }

    private suspend fun equipCosmetic(item: ShopItemEntity, profile: PlayerProfileEntity) {
        val allSameCategory = dao.getShopItemsOnce().filter { it.category == item.category }
        allSameCategory.forEach { other ->
            dao.upsertShopItem(other.copy(equipped = other.id == item.id))
        }
        val updated = when (item.category) {
            "AVATAR" -> profile.copy(avatarId = item.previewKey)
            "THEME" -> profile.copy(activeThemeId = item.previewKey)
            "EFFECT" -> profile.copy(activeEffectId = item.previewKey)
            "COSMETIC" -> profile.copy(activeBadgeId = item.previewKey)
            else -> profile
        }
        dao.upsertProfile(updated)
    }

    suspend fun resetAllProgress() {
        dao.clearAllLevelProgress()
        dao.clearAllAchievements()
        dao.clearAllShopItems()
        dao.clearDailyHistory()
        dao.clearAllScoreRecords()
        dao.upsertProfile(
            PlayerProfileEntity(
                id = 1,
                nickname = "Brain Challenger",
                avatarId = "avatar_bolt",
                brainCoins = 150,
                totalPoints = 0L,
                hintsOwned = 5,
                currentStreak = 1,
                bestStreak = 1,
                lastLoginDate = todayDateKey(),
                welcomeCompleted = true
            )
        )
        dao.upsertAchievements(defaultAchievements())
        dao.upsertShopItems(defaultShopItems())
    }

    companion object {
        fun todayDateKey(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

        fun yesterdayDateKey(): String {
            val cal = Calendar.getInstance()
            cal.add(Calendar.DAY_OF_YEAR, -1)
            return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
        }

        fun currentWeekKey(): String {
            val cal = Calendar.getInstance()
            return "${cal.get(Calendar.YEAR)}-W${cal.get(Calendar.WEEK_OF_YEAR)}"
        }

        fun currentMonthKey(): String = SimpleDateFormat("yyyy-MM", Locale.US).format(Date())

        fun defaultAchievements(): List<AchievementEntity> = listOf(
            AchievementEntity("ach_first_victory", "First Victory", "Complete your very first puzzle level.", "trophy", 30),
            AchievementEntity("ach_10_levels", "10 Levels Completed", "Complete 10 unique puzzle levels.", "star", 50),
            AchievementEntity("ach_50_levels", "50 Levels Completed", "Complete 50 unique puzzle levels.", "bolt", 120),
            AchievementEntity("ach_100_levels", "100 Levels Completed", "Complete 100 unique puzzle levels.", "crown", 250),
            AchievementEntity("ach_logic_champ", "Logic Champion", "Solve 10 Logic Puzzle levels.", "logic", 80),
            AchievementEntity("ach_math_expert", "Mathematics Expert", "Solve 10 Mathematics Challenge levels.", "math", 80),
            AchievementEntity("ach_memory_master", "Memory Master", "Solve 10 Memory Master levels.", "memory", 80),
            AchievementEntity("ach_speed_master", "Speed Master", "Solve 10 Speed Test sprints.", "speed", 80),
            AchievementEntity("ach_pattern_genius", "Pattern Genius", "Solve 10 Pattern Master levels.", "pattern", 80),
            AchievementEntity("ach_7_day_streak", "7-Day Streak", "Train your brain 7 consecutive days.", "flame", 150),
            AchievementEntity("ach_brain_champion", "Brain Battle Champion", "Complete 40+ levels with at least 5 in every mode.", "diamond", 350)
        )

        fun defaultShopItems(): List<ShopItemEntity> = listOf(
            // Hint Packs
            ShopItemEntity("hint_pack_3", "HINT_PACK", "3-Hint Pack", "Quick boost for tricky brain teasers.", 50, owned = false, equipped = false, previewKey = "hint_3", quantityGranted = 3),
            ShopItemEntity("hint_pack_10", "HINT_PACK", "10-Hint Vault", "Best value bundle for Expert & Master tiers.", 140, owned = false, equipped = false, previewKey = "hint_10", quantityGranted = 10),
            ShopItemEntity("hint_pack_25", "HINT_PACK", "25-Hint Master Box", "Stock up for 1,200-level marathons.", 300, owned = false, equipped = false, previewKey = "hint_25", quantityGranted = 25),
            // Avatars
            ShopItemEntity("avatar_bolt", "AVATAR", "Volt Spark", "Default neon lightning emblem.", 0, owned = true, equipped = true, previewKey = "avatar_bolt"),
            ShopItemEntity("avatar_owl", "AVATAR", "Cyber Owl", "Wise nocturnal puzzle strategist.", 80, owned = false, equipped = false, previewKey = "avatar_owl"),
            ShopItemEntity("avatar_rocket", "AVATAR", "Astro Mind", "High-velocity cosmic thinker.", 120, owned = false, equipped = false, previewKey = "avatar_rocket"),
            ShopItemEntity("avatar_crown", "AVATAR", "Royal Ace", "Golden crown for puzzle champions.", 200, owned = false, equipped = false, previewKey = "avatar_crown"),
            ShopItemEntity("avatar_prism", "AVATAR", "Prism Genius", "Radiant geometric crystal avatar.", 260, owned = false, equipped = false, previewKey = "avatar_prism"),
            // Background Themes
            ShopItemEntity("theme_cosmic", "THEME", "Cosmic Pulse", "Deep indigo with electric cyan & coral.", 0, owned = true, equipped = true, previewKey = "theme_cosmic"),
            ShopItemEntity("theme_solar", "THEME", "Solar Flare", "Vibrant sunset magenta & warm amber.", 120, owned = false, equipped = false, previewKey = "theme_solar"),
            ShopItemEntity("theme_emerald", "THEME", "Emerald Lab", "Mint teal precision laboratory theme.", 150, owned = false, equipped = false, previewKey = "theme_emerald"),
            ShopItemEntity("theme_royal", "THEME", "Royal Arena", "Violet & gold championship arena.", 220, owned = false, equipped = false, previewKey = "theme_royal"),
            // Visual Effects
            ShopItemEntity("effect_spark", "EFFECT", "Neural Sparks", "Classic electric cyan pulse bursts.", 0, owned = true, equipped = true, previewKey = "effect_spark"),
            ShopItemEntity("effect_confetti", "EFFECT", "Prism Confetti", "Colorful multi-shape victory shower.", 110, owned = false, equipped = false, previewKey = "effect_confetti"),
            ShopItemEntity("effect_aurora", "EFFECT", "Aurora Rings", "Luminous expanding victory rings.", 180, owned = false, equipped = false, previewKey = "effect_aurora"),
            // Special Cosmetics (Profile Title Badges)
            ShopItemEntity("badge_rookie", "COSMETIC", "Thinker Crest", "Starter profile banner crest.", 0, owned = true, equipped = true, previewKey = "badge_rookie"),
            ShopItemEntity("badge_diamond", "COSMETIC", "Diamond Halo", "Gleaming diamond profile ring.", 160, owned = false, equipped = false, previewKey = "badge_diamond"),
            ShopItemEntity("badge_legend", "COSMETIC", "Grandmaster Aura", "Golden champion title & aura.", 280, owned = false, equipped = false, previewKey = "badge_legend")
        )
    }
}
