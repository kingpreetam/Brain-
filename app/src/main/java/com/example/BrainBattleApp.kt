package com.example

import android.app.Application
import com.example.ads.AdConsentManager
import com.example.ads.InterstitialAdManager
import com.example.ads.RewardedAdManager
import com.example.audio.SoundHapticManager
import com.example.data.local.BrainBattleDatabase
import com.example.data.local.SettingsRepository
import com.example.data.repository.GameRepository

class BrainBattleApp : Application() {

    lateinit var database: BrainBattleDatabase
        private set
    lateinit var gameRepository: GameRepository
        private set
    lateinit var settingsRepository: SettingsRepository
        private set
    lateinit var soundHapticManager: SoundHapticManager
        private set
    lateinit var adConsentManager: AdConsentManager
        private set
    lateinit var interstitialAdManager: InterstitialAdManager
        private set
    lateinit var rewardedAdManager: RewardedAdManager
        private set

    override fun onCreate() {
        super.onCreate()
        database = BrainBattleDatabase.getInstance(this)
        gameRepository = GameRepository(database.dao())
        settingsRepository = SettingsRepository(this)
        soundHapticManager = SoundHapticManager(this)
        adConsentManager = AdConsentManager(this)
        interstitialAdManager = InterstitialAdManager(this, adConsentManager)
        rewardedAdManager = RewardedAdManager(this, adConsentManager)
    }
}
