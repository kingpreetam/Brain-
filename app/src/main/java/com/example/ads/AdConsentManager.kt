package com.example.ads

import android.app.Activity
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.util.Log
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.RequestConfiguration
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.UserMessagingPlatform
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Manages teen-safe AdMob SDK initialization and Google UMP consent.
 * Completely non-blocking when offline so core gameplay always works seamlessly.
 */
class AdConsentManager(private val appContext: Context) {

    private val initialized = AtomicBoolean(false)
    private val _canRequestAds = MutableStateFlow(false)
    val canRequestAds: StateFlow<Boolean> = _canRequestAds.asStateFlow()

    fun isNetworkAvailable(): Boolean {
        return try {
            val cm = appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            val network = cm?.activeNetwork ?: return false
            val caps = cm.getNetworkCapabilities(network) ?: return false
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        } catch (e: Exception) {
            false
        }
    }

    fun requestConsentAndInitialize(activity: Activity, onReady: () -> Unit = {}) {
        // Apply teen-appropriate content rating (Google Play Families / Teen audience compliance)
        try {
            val config = RequestConfiguration.Builder()
                .setMaxAdContentRating(RequestConfiguration.MAX_AD_CONTENT_RATING_T)
                .build()
            MobileAds.setRequestConfiguration(config)
        } catch (e: Exception) {
            Log.w(TAG, "Unable to set RequestConfiguration: ${e.message}")
        }

        if (!isNetworkAvailable()) {
            // Offline mode: do not block gameplay
            onReady()
            return
        }

        try {
            val params = ConsentRequestParameters.Builder()
                .setTagForUnderAgeOfConsent(false)
                .build()
            val consentInfo = UserMessagingPlatform.getConsentInformation(activity)
            consentInfo.requestConsentInfoUpdate(
                activity,
                params,
                {
                    UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity) { formError ->
                        if (formError != null) {
                            Log.w(TAG, "Consent form warning: ${formError.message}")
                        }
                        if (consentInfo.canRequestAds()) {
                            initializeMobileAdsSdk(onReady)
                        } else {
                            onReady()
                        }
                    }
                },
                { requestError ->
                    Log.w(TAG, "Consent info offline/unavailable: ${requestError.message}")
                    if (consentInfo.canRequestAds()) {
                        initializeMobileAdsSdk(onReady)
                    } else {
                        onReady()
                    }
                }
            )
            if (consentInfo.canRequestAds()) {
                initializeMobileAdsSdk(onReady)
            }
        } catch (e: Exception) {
            Log.w(TAG, "Consent initialization skipped: ${e.message}")
            onReady()
        }
    }

    private fun initializeMobileAdsSdk(onReady: () -> Unit) {
        if (initialized.getAndSet(true)) {
            _canRequestAds.value = true
            onReady()
            return
        }
        try {
            MobileAds.initialize(appContext) {
                _canRequestAds.value = true
                onReady()
            }
        } catch (e: Exception) {
            Log.w(TAG, "MobileAds init error: ${e.message}")
            onReady()
        }
    }

    companion object {
        private const val TAG = "AdConsentManager"
    }
}
