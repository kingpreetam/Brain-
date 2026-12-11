package com.example.ads

import android.app.Activity
import android.content.Context
import android.util.Log
import com.example.BuildConfig
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback

/**
 * Dedicated Interstitial Ad Manager.
 * Rules enforced:
 * - Preloads ads cleanly.
 * - Shown ONLY after every 3 completed levels and ONLY after the Results screen.
 * - Never shown during active gameplay or immediately after app launch.
 * - Prevents duplicate / overlapping displays.
 * - Continues gameplay normally if offline or failed to load.
 */
class InterstitialAdManager(
    private val appContext: Context,
    private val consentManager: AdConsentManager
) {
    private var interstitialAd: InterstitialAd? = null
    private var isLoading = false
    private var isShowing = false

    fun preload() {
        if (isLoading || interstitialAd != null) return
        if (!consentManager.canRequestAds.value || !consentManager.isNetworkAvailable()) return

        isLoading = true
        val adRequest = AdRequest.Builder().build()
        try {
            InterstitialAd.load(
                appContext,
                BuildConfig.ADMOB_INTERSTITIAL_ID,
                adRequest,
                object : InterstitialAdLoadCallback() {
                    override fun onAdLoaded(ad: InterstitialAd) {
                        isLoading = false
                        interstitialAd = ad
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        isLoading = false
                        interstitialAd = null
                        Log.d(TAG, "Interstitial failed to load (continuing normally): ${error.message}")
                    }
                }
            )
        } catch (e: Exception) {
            isLoading = false
            interstitialAd = null
        }
    }

    fun showIfReadyAfterResults(activity: Activity?, onFinished: () -> Unit) {
        val ad = interstitialAd
        if (activity == null || ad == null || isShowing) {
            preload()
            onFinished()
            return
        }
        isShowing = true
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                interstitialAd = null
                isShowing = false
                preload()
                onFinished()
            }

            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                interstitialAd = null
                isShowing = false
                preload()
                onFinished()
            }
        }
        try {
            ad.show(activity)
        } catch (e: Exception) {
            interstitialAd = null
            isShowing = false
            onFinished()
        }
    }

    fun release() {
        interstitialAd?.fullScreenContentCallback = null
        interstitialAd = null
        isLoading = false
        isShowing = false
    }

    companion object {
        private const val TAG = "InterstitialAdManager"
    }
}
