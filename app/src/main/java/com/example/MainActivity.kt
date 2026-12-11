package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.BrainBattleViewModel
import com.example.ui.navigation.BrainBattleAppShell
import com.example.ui.theme.BrainBattleTheme

class MainActivity : ComponentActivity() {

    private val app: BrainBattleApp
        get() = application as BrainBattleApp

    private val viewModel: BrainBattleViewModel by viewModels {
        BrainBattleViewModel.Factory(
            repository = app.gameRepository,
            settingsRepository = app.settingsRepository,
            soundHaptic = app.soundHapticManager,
            interstitialAdManager = app.interstitialAdManager,
            rewardedAdManager = app.rewardedAdManager
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Non-blocking consent + AdMob SDK init & preloading (safe offline)
        app.adConsentManager.requestConsentAndInitialize(this) {
            app.interstitialAdManager.preload()
            app.rewardedAdManager.preload()
        }

        setContent {
            val settings by viewModel.settings.collectAsStateWithLifecycle()
            val profile by viewModel.profile.collectAsStateWithLifecycle()

            BrainBattleTheme(
                darkTheme = settings.darkModeEnabled,
                activeThemeId = profile.activeThemeId,
                activeEffectId = profile.activeEffectId
            ) {
                BrainBattleAppShell(
                    viewModel = viewModel,
                    consentManager = app.adConsentManager
                )
            }
        }
    }

    override fun onDestroy() {
        if (isFinishing) {
            app.interstitialAdManager.release()
            app.rewardedAdManager.release()
        }
        super.onDestroy()
    }
}
