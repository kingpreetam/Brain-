package com.example.ui.navigation

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ads.AdConsentManager
import com.example.ads.AdaptiveBannerAdSlot
import com.example.domain.model.DifficultyTier
import com.example.domain.model.GameMode
import com.example.domain.model.GamePuzzle
import com.example.engine.LevelEngine
import com.example.ui.BrainBattleViewModel
import com.example.ui.components.AchievementUnlockBanner
import com.example.ui.components.GameGradientBackground
import com.example.ui.gameplay.LogicPuzzleGameplayScreen
import com.example.ui.gameplay.MathGameplayScreen
import com.example.ui.gameplay.MemoryGameplayScreen
import com.example.ui.gameplay.ObservationGameplayScreen
import com.example.ui.gameplay.OddOneOutGameplayScreen
import com.example.ui.gameplay.PatternMasterGameplayScreen
import com.example.ui.gameplay.SpeedTestGameplayScreen
import com.example.ui.gameplay.WordPuzzleGameplayScreen
import com.example.ui.screens.AchievementsScreen
import com.example.ui.screens.DailyChallengeScreen
import com.example.ui.screens.DifficultySelectionScreen
import com.example.ui.screens.ExitConfirmationScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LeaderboardScreen
import com.example.ui.screens.LevelCompletedScreen
import com.example.ui.screens.LevelSelectionScreen
import com.example.ui.screens.ModeSelectionScreen
import com.example.ui.screens.PrivacyPolicyScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.ShopScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.WelcomeScreen
import kotlinx.coroutines.delay

object BrainBattleRoutes {
    const val SPLASH = "splash"
    const val WELCOME = "welcome"
    const val HOME = "home"
    const val MODES = "modes"
    const val DIFFICULTY = "difficulty/{modeKey}"
    const val LEVELS = "levels/{modeKey}/{difficultyName}"
    const val PLAY = "play/{modeKey}/{levelNumber}/{isDaily}"
    const val LEVEL_COMPLETED = "level_completed"
    const val DAILY = "daily"
    const val LEADERBOARD = "leaderboard"
    const val ACHIEVEMENTS = "achievements"
    const val SHOP = "shop"
    const val PROFILE = "profile"
    const val SETTINGS = "settings"
    const val PRIVACY = "privacy"
    const val EXIT = "exit"

    fun difficulty(mode: GameMode) = "difficulty/${mode.routeKey}"
    fun levels(mode: GameMode, difficulty: DifficultyTier) = "levels/${mode.routeKey}/${difficulty.name}"
    fun play(mode: GameMode, levelNumber: Int, isDaily: Boolean = false) =
        "play/${mode.routeKey}/$levelNumber/$isDaily"
}

private data class BottomTab(
    val route: String,
    val label: String,
    val icon: ImageVector
)

private val mainBottomTabs = listOf(
    BottomTab(BrainBattleRoutes.HOME, "Home", Icons.Filled.Home),
    BottomTab(BrainBattleRoutes.MODES, "Modes", Icons.Filled.SportsEsports),
    BottomTab(BrainBattleRoutes.DAILY, "Daily", Icons.Filled.CalendarMonth),
    BottomTab(BrainBattleRoutes.LEADERBOARD, "Ranks", Icons.Filled.Leaderboard),
    BottomTab(BrainBattleRoutes.SHOP, "Shop", Icons.Filled.ShoppingBag)
)

@Composable
fun BrainBattleAppShell(
    viewModel: BrainBattleViewModel,
    consentManager: AdConsentManager
) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val activity = context as? Activity

    val profile by viewModel.profile.collectAsStateWithLifecycle()
    val progressMap by viewModel.progressMap.collectAsStateWithLifecycle()
    val completedIds by viewModel.completedIds.collectAsStateWithLifecycle()
    val stats by viewModel.stats.collectAsStateWithLifecycle()
    val achievements by viewModel.achievements.collectAsStateWithLifecycle()
    val shopItems by viewModel.shopItems.collectAsStateWithLifecycle()
    val dailyHistory by viewModel.dailyHistory.collectAsStateWithLifecycle()
    val globalScores by viewModel.globalLocalScores.collectAsStateWithLifecycle()
    val weeklyScores by viewModel.weeklyLocalScores.collectAsStateWithLifecycle()
    val monthlyScores by viewModel.monthlyLocalScores.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val lastResult by viewModel.lastResult.collectAsStateWithLifecycle()
    val achievementBanner by viewModel.achievementBanner.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.toastMessage.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    LaunchedEffect(achievementBanner) {
        if (achievementBanner != null) {
            delay(3500)
            viewModel.clearAchievementBanner()
        }
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val showBottomBar = currentRoute in mainBottomTabs.map { it.route }

    Scaffold(
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (showBottomBar) {
                Column {
                    // Banner Ad strictly at the bottom of Home screen only (above system nav bar, never covering buttons)
                    if (currentRoute == BrainBattleRoutes.HOME) {
                        AdaptiveBannerAdSlot(consentManager = consentManager)
                    }
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                        modifier = Modifier.navigationBarsPadding()
                    ) {
                        mainBottomTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    if (!selected) {
                                        viewModel.soundHaptic.playTap()
                                        navController.navigate(tab.route) {
                                            popUpTo(BrainBattleRoutes.HOME) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                },
                                icon = { Icon(tab.icon, contentDescription = tab.label) },
                                label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                                modifier = Modifier.testTag("bottom_tab_${tab.route}")
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        GameGradientBackground {
            Box(modifier = Modifier.fillMaxSize()) {
                NavHost(
                    navController = navController,
                    startDestination = BrainBattleRoutes.SPLASH,
                    modifier = Modifier.fillMaxSize()
                ) {
                    // 1. Splash Screen
                    composable(BrainBattleRoutes.SPLASH) {
                        SplashScreen(
                            welcomeCompleted = profile.welcomeCompleted,
                            onFinished = { completedWelcome ->
                                val target = if (completedWelcome) BrainBattleRoutes.HOME else BrainBattleRoutes.WELCOME
                                navController.navigate(target) {
                                    popUpTo(BrainBattleRoutes.SPLASH) { inclusive = true }
                                }
                            }
                        )
                    }

                    // 2. Welcome Screen
                    composable(BrainBattleRoutes.WELCOME) {
                        WelcomeScreen(
                            initialNickname = profile.nickname,
                            onStartPlaying = { nick, avatar ->
                                viewModel.completeWelcome(nick, avatar)
                                navController.navigate(BrainBattleRoutes.HOME) {
                                    popUpTo(BrainBattleRoutes.WELCOME) { inclusive = true }
                                }
                            }
                        )
                    }

                    // 3. Home Screen
                    composable(BrainBattleRoutes.HOME) {
                        BackHandler {
                            navController.navigate(BrainBattleRoutes.EXIT)
                        }
                        val nextPlayTarget = viewModel.nextPlayNowTarget()
                        HomeScreen(
                            profile = profile,
                            stats = stats,
                            dailyRewardAvailable = viewModel.isDailyRewardClaimable(),
                            dailyChallengeCompleted = viewModel.isDailyChallengeCompletedToday(),
                            nextLevelId = nextPlayTarget.second,
                            onPlayNow = {
                                viewModel.soundHaptic.playTap()
                                val (targetMode, targetLevel) = viewModel.nextPlayNowTarget()
                                navController.navigate(BrainBattleRoutes.play(targetMode, targetLevel, false))
                            },
                            onClaimDailyReward = { viewModel.claimDailyReward() },
                            onOpenMode = { mode ->
                                viewModel.soundHaptic.playTap()
                                navController.navigate(BrainBattleRoutes.difficulty(mode))
                            },
                            onOpenAllModes = {
                                viewModel.soundHaptic.playTap()
                                navController.navigate(BrainBattleRoutes.MODES)
                            },
                            onOpenDailyChallenge = {
                                viewModel.soundHaptic.playTap()
                                navController.navigate(BrainBattleRoutes.DAILY)
                            },
                            onOpenLeaderboard = {
                                viewModel.soundHaptic.playTap()
                                navController.navigate(BrainBattleRoutes.LEADERBOARD)
                            },
                            onOpenAchievements = {
                                viewModel.soundHaptic.playTap()
                                navController.navigate(BrainBattleRoutes.ACHIEVEMENTS)
                            },
                            onOpenShop = {
                                viewModel.soundHaptic.playTap()
                                navController.navigate(BrainBattleRoutes.SHOP)
                            },
                            onOpenProfile = {
                                viewModel.soundHaptic.playTap()
                                navController.navigate(BrainBattleRoutes.PROFILE)
                            },
                            onOpenSettings = {
                                viewModel.soundHaptic.playTap()
                                navController.navigate(BrainBattleRoutes.SETTINGS)
                            },
                            modifier = Modifier.padding(innerPadding)
                        )
                    }

                    // 4. Game Mode Selection
                    composable(BrainBattleRoutes.MODES) {
                        ModeSelectionScreen(
                            stats = stats,
                            onSelectMode = { mode ->
                                viewModel.soundHaptic.playTap()
                                navController.navigate(BrainBattleRoutes.difficulty(mode))
                            },
                            modifier = Modifier.padding(innerPadding)
                        )
                    }

                    // 5. Difficulty Selection
                    composable(
                        route = BrainBattleRoutes.DIFFICULTY,
                        arguments = listOf(navArgument("modeKey") { type = NavType.StringType })
                    ) { entry ->
                        val mode = GameMode.fromKey(entry.arguments?.getString("modeKey").orEmpty())
                        DifficultySelectionScreen(
                            mode = mode,
                            completedIds = completedIds,
                            onSelectDifficulty = { tier ->
                                viewModel.soundHaptic.playTap()
                                navController.navigate(BrainBattleRoutes.levels(mode, tier))
                            },
                            onBack = { navController.popBackStack() },
                            modifier = Modifier.padding(innerPadding)
                        )
                    }

                    // 6. Level Selection
                    composable(
                        route = BrainBattleRoutes.LEVELS,
                        arguments = listOf(
                            navArgument("modeKey") { type = NavType.StringType },
                            navArgument("difficultyName") { type = NavType.StringType }
                        )
                    ) { entry ->
                        val mode = GameMode.fromKey(entry.arguments?.getString("modeKey").orEmpty())
                        val difficulty = DifficultyTier.fromName(entry.arguments?.getString("difficultyName").orEmpty())
                        LevelSelectionScreen(
                            mode = mode,
                            difficulty = difficulty,
                            progressMap = progressMap,
                            isUnlocked = { levelNumber -> viewModel.isLevelUnlocked(mode, levelNumber) },
                            consentManager = consentManager,
                            onSelectLevel = { levelNumber ->
                                viewModel.soundHaptic.playTap()
                                navController.navigate(BrainBattleRoutes.play(mode, levelNumber, false))
                            },
                            onLockedClick = {
                                viewModel.soundHaptic.playWrong()
                            },
                            onBack = { navController.popBackStack() },
                            modifier = Modifier.padding(innerPadding)
                        )
                    }

                    // 7–14. All Eight Interactive Gameplay Screens (NO Ads during active gameplay!)
                    composable(
                        route = BrainBattleRoutes.PLAY,
                        arguments = listOf(
                            navArgument("modeKey") { type = NavType.StringType },
                            navArgument("levelNumber") { type = NavType.IntType },
                            navArgument("isDaily") { type = NavType.BoolType }
                        )
                    ) { entry ->
                        val mode = GameMode.fromKey(entry.arguments?.getString("modeKey").orEmpty())
                        val levelNumber = (entry.arguments?.getInt("levelNumber") ?: 1)
                            .coerceIn(1, LevelEngine.LEVELS_PER_MODE)
                        val isDaily = entry.arguments?.getBoolean("isDaily") ?: false
                        val puzzle = remember(mode, levelNumber) { LevelEngine.getPuzzle(mode, levelNumber) }

                        val onFinish: (Int, Int, Boolean) -> Unit = { elapsed, mistakes, usedHint ->
                            viewModel.completeLevel(
                                mode = mode,
                                levelNumber = levelNumber,
                                elapsedSeconds = elapsed,
                                mistakes = mistakes,
                                usedHint = usedHint,
                                isDailyChallenge = isDaily
                            ) {
                                navController.navigate(BrainBattleRoutes.LEVEL_COMPLETED) {
                                    popUpTo(BrainBattleRoutes.PLAY) { inclusive = true }
                                }
                            }
                        }

                        when (puzzle) {
                            is GamePuzzle.Logic -> LogicPuzzleGameplayScreen(
                                puzzle = puzzle,
                                isDailyChallenge = isDaily,
                                hintsOwned = profile.hintsOwned,
                                brainCoins = profile.brainCoins,
                                onSpendHint = viewModel::spendHint,
                                onWatchRewardedForHints = { act -> viewModel.watchRewardedAd(act, "HINT") },
                                onWrongAttempt = viewModel::onIncorrectAttempt,
                                onCompleted = onFinish,
                                onExit = { navController.popBackStack() }
                            )
                            is GamePuzzle.Math -> MathGameplayScreen(
                                puzzle = puzzle,
                                isDailyChallenge = isDaily,
                                hintsOwned = profile.hintsOwned,
                                brainCoins = profile.brainCoins,
                                onSpendHint = viewModel::spendHint,
                                onWatchRewardedForHints = { act -> viewModel.watchRewardedAd(act, "HINT") },
                                onWrongAttempt = viewModel::onIncorrectAttempt,
                                onCompleted = onFinish,
                                onExit = { navController.popBackStack() }
                            )
                            is GamePuzzle.Memory -> MemoryGameplayScreen(
                                puzzle = puzzle,
                                isDailyChallenge = isDaily,
                                hintsOwned = profile.hintsOwned,
                                brainCoins = profile.brainCoins,
                                onSpendHint = viewModel::spendHint,
                                onWatchRewardedForHints = { act -> viewModel.watchRewardedAd(act, "HINT") },
                                onWrongAttempt = viewModel::onIncorrectAttempt,
                                onCompleted = onFinish,
                                onExit = { navController.popBackStack() }
                            )
                            is GamePuzzle.Observation -> ObservationGameplayScreen(
                                puzzle = puzzle,
                                isDailyChallenge = isDaily,
                                hintsOwned = profile.hintsOwned,
                                brainCoins = profile.brainCoins,
                                onSpendHint = viewModel::spendHint,
                                onWatchRewardedForHints = { act -> viewModel.watchRewardedAd(act, "HINT") },
                                onWrongAttempt = viewModel::onIncorrectAttempt,
                                onCompleted = onFinish,
                                onExit = { navController.popBackStack() }
                            )
                            is GamePuzzle.Speed -> SpeedTestGameplayScreen(
                                puzzle = puzzle,
                                isDailyChallenge = isDaily,
                                hintsOwned = profile.hintsOwned,
                                brainCoins = profile.brainCoins,
                                onSpendHint = viewModel::spendHint,
                                onWatchRewardedForHints = { act -> viewModel.watchRewardedAd(act, "HINT") },
                                onWatchRewardedForContinue = { act, onResume ->
                                    viewModel.watchRewardedAd(act, "CONTINUE", onRewardGranted = onResume)
                                },
                                onWrongAttempt = viewModel::onIncorrectAttempt,
                                onCompleted = onFinish,
                                onExit = { navController.popBackStack() }
                            )
                            is GamePuzzle.OddOneOut -> OddOneOutGameplayScreen(
                                puzzle = puzzle,
                                isDailyChallenge = isDaily,
                                hintsOwned = profile.hintsOwned,
                                brainCoins = profile.brainCoins,
                                onSpendHint = viewModel::spendHint,
                                onWatchRewardedForHints = { act -> viewModel.watchRewardedAd(act, "HINT") },
                                onWrongAttempt = viewModel::onIncorrectAttempt,
                                onCompleted = onFinish,
                                onExit = { navController.popBackStack() }
                            )
                            is GamePuzzle.Word -> WordPuzzleGameplayScreen(
                                puzzle = puzzle,
                                isDailyChallenge = isDaily,
                                hintsOwned = profile.hintsOwned,
                                brainCoins = profile.brainCoins,
                                onSpendHint = viewModel::spendHint,
                                onWatchRewardedForHints = { act -> viewModel.watchRewardedAd(act, "HINT") },
                                onWrongAttempt = viewModel::onIncorrectAttempt,
                                onCompleted = onFinish,
                                onExit = { navController.popBackStack() }
                            )
                            is GamePuzzle.Pattern -> PatternMasterGameplayScreen(
                                puzzle = puzzle,
                                isDailyChallenge = isDaily,
                                hintsOwned = profile.hintsOwned,
                                brainCoins = profile.brainCoins,
                                onSpendHint = viewModel::spendHint,
                                onWatchRewardedForHints = { act -> viewModel.watchRewardedAd(act, "HINT") },
                                onWrongAttempt = viewModel::onIncorrectAttempt,
                                onCompleted = onFinish,
                                onExit = { navController.popBackStack() }
                            )
                        }
                    }

                    // 15. Level Completed Screen (Interstitial shown strictly AFTER results on every 3rd clear)
                    composable(BrainBattleRoutes.LEVEL_COMPLETED) {
                        val summary = lastResult
                        if (summary != null) {
                            LevelCompletedScreen(
                                summary = summary,
                                consentManager = consentManager,
                                onWatchBonusCoinsAd = { act -> viewModel.watchRewardedAd(act, "COINS") },
                                onNextLevel = { act, nextMode, nextLevelNumber ->
                                    viewModel.triggerPostResultsNavigation(act, summary.shouldShowInterstitial) {
                                        navController.navigate(BrainBattleRoutes.play(nextMode, nextLevelNumber, false)) {
                                            popUpTo(BrainBattleRoutes.LEVEL_COMPLETED) { inclusive = true }
                                        }
                                    }
                                },
                                onReplayLevel = { act, replayMode, replayLevelNumber ->
                                    viewModel.triggerPostResultsNavigation(act, summary.shouldShowInterstitial) {
                                        navController.navigate(
                                            BrainBattleRoutes.play(replayMode, replayLevelNumber, summary.isDailyChallenge)
                                        ) {
                                            popUpTo(BrainBattleRoutes.LEVEL_COMPLETED) { inclusive = true }
                                        }
                                    }
                                },
                                onGoHome = { act ->
                                    viewModel.triggerPostResultsNavigation(act, summary.shouldShowInterstitial) {
                                        navController.navigate(BrainBattleRoutes.HOME) {
                                            popUpTo(BrainBattleRoutes.HOME) { inclusive = true }
                                        }
                                    }
                                }
                            )
                        }
                    }

                    // 16. Daily Challenge Screen
                    composable(BrainBattleRoutes.DAILY) {
                        DailyChallengeScreen(
                            profile = profile,
                            history = dailyHistory,
                            dailyRewardAvailable = viewModel.isDailyRewardClaimable(),
                            todayCompleted = viewModel.isDailyChallengeCompletedToday(),
                            onClaimDailyLogin = viewModel::claimDailyReward,
                            onPlayTodayChallenge = { mode, levelNumber ->
                                viewModel.soundHaptic.playTap()
                                navController.navigate(BrainBattleRoutes.play(mode, levelNumber, true))
                            },
                            modifier = Modifier.padding(innerPadding)
                        )
                    }

                    // 17. Leaderboard Screen
                    composable(BrainBattleRoutes.LEADERBOARD) {
                        LeaderboardScreen(
                            globalScores = globalScores,
                            weeklyScores = weeklyScores,
                            monthlyScores = monthlyScores,
                            modifier = Modifier.padding(innerPadding)
                        )
                    }

                    // 18. Achievements Screen
                    composable(BrainBattleRoutes.ACHIEVEMENTS) {
                        AchievementsScreen(
                            achievements = achievements,
                            onBack = { navController.popBackStack() },
                            modifier = Modifier.padding(innerPadding)
                        )
                    }

                    // 19. Shop Screen
                    composable(BrainBattleRoutes.SHOP) {
                        ShopScreen(
                            profile = profile,
                            items = shopItems,
                            onPurchaseOrEquip = viewModel::purchaseOrEquip,
                            onWatchAdForCoins = { act -> viewModel.watchRewardedAd(act, "COINS") },
                            modifier = Modifier.padding(innerPadding)
                        )
                    }

                    // 20. Player Profile Screen
                    composable(BrainBattleRoutes.PROFILE) {
                        ProfileScreen(
                            profile = profile,
                            stats = stats,
                            ownedAvatars = shopItems.filter { it.category == "AVATAR" && it.owned },
                            unlockedAchievementsCount = achievements.count { it.unlocked },
                            totalAchievementsCount = achievements.size,
                            onSaveProfile = viewModel::updateProfile,
                            onOpenAchievements = { navController.navigate(BrainBattleRoutes.ACHIEVEMENTS) },
                            onBack = { navController.popBackStack() },
                            modifier = Modifier.padding(innerPadding)
                        )
                    }

                    // 21. Settings Screen
                    composable(BrainBattleRoutes.SETTINGS) {
                        SettingsScreen(
                            settings = settings,
                            onToggleSound = viewModel::setSoundEnabled,
                            onToggleMusic = viewModel::setMusicEnabled,
                            onToggleVibration = viewModel::setVibrationEnabled,
                            onToggleDarkMode = viewModel::setDarkModeEnabled,
                            onSelectLanguage = viewModel::setLanguageCode,
                            onOpenPrivacyPolicy = { navController.navigate(BrainBattleRoutes.PRIVACY) },
                            onResetProgress = viewModel::resetProgress,
                            onBack = { navController.popBackStack() },
                            modifier = Modifier.padding(innerPadding)
                        )
                    }

                    // 22. Privacy Policy Screen
                    composable(BrainBattleRoutes.PRIVACY) {
                        PrivacyPolicyScreen(
                            onBack = { navController.popBackStack() },
                            modifier = Modifier.padding(innerPadding)
                        )
                    }

                    // 23. Exit Confirmation Screen
                    composable(BrainBattleRoutes.EXIT) {
                        ExitConfirmationScreen(
                            onStay = { navController.popBackStack() },
                            onExitApp = { activity?.finish() }
                        )
                    }
                }

                // Floating Achievement Unlock Celebration Toast
                AnimatedVisibility(
                    visible = achievementBanner != null,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = innerPadding.calculateTopPadding())
                ) {
                    achievementBanner?.let { banner ->
                        AchievementUnlockBanner(
                            message = banner,
                            onDismiss = viewModel::clearAchievementBanner
                        )
                    }
                }
            }
        }
    }
}
