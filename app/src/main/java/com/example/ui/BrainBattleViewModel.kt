package com.example.ui

import android.app.Activity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ads.InterstitialAdManager
import com.example.ads.RewardedAdManager
import com.example.audio.SoundHapticManager
import com.example.data.local.AchievementEntity
import com.example.data.local.AppSettings
import com.example.data.local.DailyChallengeRecordEntity
import com.example.data.local.LevelProgressEntity
import com.example.data.local.PlayerProfileEntity
import com.example.data.local.ScoreRecordEntity
import com.example.data.local.SettingsRepository
import com.example.data.local.ShopItemEntity
import com.example.data.repository.GameRepository
import com.example.data.repository.PlayerStats
import com.example.domain.model.GameMode
import com.example.domain.model.LevelResultSummary
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class BrainBattleViewModel(
    private val repository: GameRepository,
    private val settingsRepository: SettingsRepository,
    val soundHaptic: SoundHapticManager,
    val interstitialAdManager: InterstitialAdManager,
    val rewardedAdManager: RewardedAdManager
) : ViewModel() {

    val profile: StateFlow<PlayerProfileEntity> = repository.profileFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PlayerProfileEntity())

    val allProgress: StateFlow<List<LevelProgressEntity>> = repository.allProgressFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val progressMap: StateFlow<Map<Int, LevelProgressEntity>> = allProgress
        .map { list -> list.associateBy { it.levelId } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    val completedIds: StateFlow<Set<Int>> = allProgress
        .map { list -> list.filter { it.completed }.map { it.levelId }.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val stats: StateFlow<PlayerStats> = repository.statsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PlayerStats())

    val achievements: StateFlow<List<AchievementEntity>> = repository.achievementsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val shopItems: StateFlow<List<ShopItemEntity>> = repository.shopItemsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val dailyHistory: StateFlow<List<DailyChallengeRecordEntity>> = repository.dailyHistoryFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val globalLocalScores: StateFlow<List<ScoreRecordEntity>> = repository.globalLocalScoresFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val weeklyLocalScores: StateFlow<List<ScoreRecordEntity>> = repository.weeklyLocalScoresFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val monthlyLocalScores: StateFlow<List<ScoreRecordEntity>> = repository.monthlyLocalScoresFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val settings: StateFlow<AppSettings> = settingsRepository.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppSettings())

    private val _lastResult = MutableStateFlow<LevelResultSummary?>(null)
    val lastResult: StateFlow<LevelResultSummary?> = _lastResult.asStateFlow()

    private val _achievementBanner = MutableStateFlow<String?>(null)
    val achievementBanner: StateFlow<String?> = _achievementBanner.asStateFlow()

    private val _toastMessage = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val toastMessage = _toastMessage.asSharedFlow()

    init {
        viewModelScope.launch {
            repository.ensureInitialized()
        }
        viewModelScope.launch {
            settingsRepository.settingsFlow.collect { s ->
                soundHaptic.soundEnabled = s.soundEnabled
                soundHaptic.musicEnabled = s.musicEnabled
                soundHaptic.vibrationEnabled = s.vibrationEnabled
            }
        }
    }

    fun isLevelUnlocked(mode: GameMode, levelNumber: Int): Boolean =
        repository.isLevelUnlocked(mode, levelNumber, completedIds.value)

    fun nextPlayNowTarget(): Pair<GameMode, Int> =
        repository.nextPlayNowTarget(profile.value, completedIds.value)

    fun isDailyRewardClaimable(): Boolean =
        profile.value.lastDailyRewardDate != GameRepository.todayDateKey()

    fun isDailyChallengeCompletedToday(): Boolean =
        profile.value.lastDailyChallengeDate == GameRepository.todayDateKey()

    fun completeWelcome(nickname: String, avatarId: String) {
        viewModelScope.launch {
            repository.completeWelcome(nickname, avatarId)
            soundHaptic.playCorrect()
        }
    }

    fun updateProfile(nickname: String, avatarId: String) {
        viewModelScope.launch {
            repository.updateProfile(nickname, avatarId)
            soundHaptic.playCorrect()
            _toastMessage.tryEmit("Profile saved!")
        }
    }

    fun claimDailyReward() {
        viewModelScope.launch {
            val (claimed, coins) = repository.claimDailyLoginReward()
            if (claimed) {
                soundHaptic.playVictory()
                _toastMessage.tryEmit("Daily Reward claimed: +$coins Brain Coins!")
            } else {
                _toastMessage.tryEmit("Daily Reward already claimed today!")
            }
        }
    }

    fun spendHint(onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            val (ok, msg) = repository.spendHint()
            if (ok) soundHaptic.playHint() else soundHaptic.playWrong()
            onResult(ok, msg)
        }
    }

    fun watchRewardedAd(activity: Activity?, rewardType: String, onRewardGranted: () -> Unit = {}) {
        rewardedAdManager.showRewardedAd(
            activity = activity,
            onUserEarnedReward = {
                viewModelScope.launch {
                    val msg = repository.grantRewardedAdBonus(rewardType)
                    soundHaptic.playVictory()
                    _toastMessage.tryEmit(msg)
                    onRewardGranted()
                }
            },
            onUnavailableOrFailed = { message ->
                _toastMessage.tryEmit(message)
            }
        )
    }

    fun onIncorrectAttempt() {
        soundHaptic.playWrong()
        viewModelScope.launch {
            repository.recordIncorrectAnswer()
        }
    }

    fun completeLevel(
        mode: GameMode,
        levelNumber: Int,
        elapsedSeconds: Int,
        mistakes: Int,
        usedHint: Boolean,
        isDailyChallenge: Boolean,
        onSummaryReady: (LevelResultSummary) -> Unit
    ) {
        viewModelScope.launch {
            val summary = repository.recordLevelCompletion(
                mode = mode,
                levelNumber = levelNumber,
                elapsedSeconds = elapsedSeconds,
                mistakes = mistakes,
                usedHint = usedHint,
                isDailyChallenge = isDailyChallenge
            )
            _lastResult.value = summary
            soundHaptic.playVictory()
            if (summary.newlyUnlockedAchievements.isNotEmpty()) {
                _achievementBanner.value = "Achievement Unlocked: ${summary.newlyUnlockedAchievements.first()}"
            }
            onSummaryReady(summary)
        }
    }

    fun clearAchievementBanner() {
        _achievementBanner.value = null
    }

    fun triggerPostResultsNavigation(activity: Activity?, shouldShowInterstitial: Boolean, onProceed: () -> Unit) {
        if (shouldShowInterstitial) {
            interstitialAdManager.showIfReadyAfterResults(activity, onFinished = onProceed)
        } else {
            onProceed()
        }
    }

    fun purchaseOrEquip(itemId: String) {
        viewModelScope.launch {
            val (ok, msg) = repository.purchaseOrEquipShopItem(itemId)
            if (ok) soundHaptic.playCorrect() else soundHaptic.playWrong()
            _toastMessage.tryEmit(msg)
        }
    }

    fun setSoundEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setSoundEnabled(enabled) }
    }

    fun setMusicEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setMusicEnabled(enabled) }
    }

    fun setVibrationEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setVibrationEnabled(enabled) }
    }

    fun setDarkModeEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setDarkModeEnabled(enabled) }
    }

    fun setLanguageCode(code: String) {
        viewModelScope.launch {
            settingsRepository.setLanguageCode(code)
            _toastMessage.tryEmit("Language updated")
        }
    }

    fun resetProgress() {
        viewModelScope.launch {
            repository.resetAllProgress()
            _lastResult.value = null
            soundHaptic.playTap()
            _toastMessage.tryEmit("Game progress reset cleanly.")
        }
    }

    class Factory(
        private val repository: GameRepository,
        private val settingsRepository: SettingsRepository,
        private val soundHaptic: SoundHapticManager,
        private val interstitialAdManager: InterstitialAdManager,
        private val rewardedAdManager: RewardedAdManager
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return BrainBattleViewModel(
                repository,
                settingsRepository,
                soundHaptic,
                interstitialAdManager,
                rewardedAdManager
            ) as T
        }
    }
}
