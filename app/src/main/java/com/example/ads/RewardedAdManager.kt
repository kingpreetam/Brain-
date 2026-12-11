package com.example.ads

import android.app.Activity
import android.content.Context
import android.util.Log
import com.example.BuildConfig
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Dedicated Rewarded Ad Manager.
 * Rules enforced:
 * - Strictly voluntary (player taps to watch for extra Hints, Brain Coins, or Challenge Continuation).
 * - Grants rewards ONLY inside the official Google AdMob OnUserEarnedRewardListener callback.
 * - Handles offline/load failure gracefully without blocking gameplay.
 */
class RewardedAdManager(
    private val appContext: Context,
    private val consentManager: AdConsentManager
) {
    private var rewardedAd: RewardedAd? = null
    private var isLoading = false
    private var isShowing = false

    private val _isAdReady = MutableStateFlow(false)
    val isAdReady: StateFlow<Boolean> = _isAdReady.asStateFlow()

    fun preload() {
        if (isLoading || rewardedAd != null) return
        if (!consentManager.canRequestAds.value || !consentManager.isNetworkAvailable()) {
            _isAdReady.value = false
            return
        }

        isLoading = true
        val adRequest = AdRequest.Builder().build()
        try {
            RewardedAd.load(
                appContext,
                BuildConfig.ADMOB_REWARDED_ID,
                adRequest,
                object : RewardedAdLoadCallback() {
                    override fun onAdLoaded(ad: RewardedAd) {
                        isLoading = false
                        rewardedAd = ad
                        _isAdReady.value = true
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        isLoading = false
                        rewardedAd = null
                        _isAdReady.value = false
                        Log.d(TAG, "Rewarded ad unavailable: ${error.message}")
                    }
                }
            )
        } catch (e: Exception) {
            isLoading = false
            rewardedAd = null
            _isAdReady.value = false
        }
    }

    fun showRewardedAd(
        activity: Activity?,
        onUserEarnedReward: () -> Unit,
        onUnavailableOrFailed: (String) -> Unit
    ) {
        if (activity == null) {
            onUnavailableOrFailed("Ad unavailable right now.")
            return
        }
        if (isShowing) return

        val ad = rewardedAd
        if (ad == null) {
            preload()
            val msg = if (!consentManager.isNetworkAvailable()) {
                "Rewarded ads need an internet connection. Offline gameplay still works!"
            } else {
                "Loading rewarded video—please try again in a moment."
            }
            onUnavailableOrFailed(msg)
            return
        }

        isShowing = true
        var rewardEarned = false
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                rewardedAd = null
                _isAdReady.value = false
                isShowing = false
                preload()
                if (!rewardEarned) {
                    onUnavailableOrFailed("Watch the full video to claim your bonus reward.")
                }
            }

            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                rewardedAd = null
                _isAdReady.value = false
                isShowing = false
                preload()
                onUnavailableOrFailed("Could not display ad right now. Try again shortly.")
            }
        }

        try {
            // ONLY grant reward inside the official Google AdMob OnUserEarnedRewardListener callback
            ad.show(activity) {
                rewardEarned = true
                onUserEarnedReward()
            }
        } catch (e: Exception) {
            rewardedAd = null
            _isAdReady.value = false
            isShowing = false
            onUnavailableOrFailed("Could not start rewarded ad right now.")
        }
    }

    fun release() {
        rewardedAd?.fullScreenContentCallback = null
        rewardedAd = null
        _isAdReady.value = false
        isLoading = false
        isShowing = false
    }

    companion object {
        private const val TAG = "RewardedAdManager"
    }
}
