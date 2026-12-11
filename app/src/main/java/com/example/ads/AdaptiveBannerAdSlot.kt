package com.example.ads

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.viewinterop.AndroidView
import com.example.BuildConfig
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError

/**
 * Adaptive Banner Ad slot used ONLY at the bottom of Home, Level Selection, and Results screens.
 * Never shown during active gameplay, never overlaps buttons, collapses cleanly when offline.
 */
@Composable
fun AdaptiveBannerAdSlot(
    consentManager: AdConsentManager,
    modifier: Modifier = Modifier
) {
    val canRequest by consentManager.canRequestAds.collectAsState()
    if (!canRequest || !consentManager.isNetworkAvailable()) return

    val context = LocalContext.current
    val density = LocalDensity.current
    var adLoaded by remember { mutableStateOf(false) }

    val adView = remember(context) {
        val metrics = context.resources.displayMetrics
        val adWidthDp = (metrics.widthPixels / density.density).toInt().coerceAtLeast(320)
        val adaptiveSize = AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(context, adWidthDp)
        AdView(context).apply {
            adUnitId = BuildConfig.ADMOB_BANNER_ID
            setAdSize(adaptiveSize)
            adListener = object : AdListener() {
                override fun onAdLoaded() {
                    adLoaded = true
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    adLoaded = false
                }
            }
            try {
                loadAd(AdRequest.Builder().build())
            } catch (_: Exception) {
                adLoaded = false
            }
        }
    }

    DisposableEffect(adView) {
        onDispose {
            try {
                adView.destroy()
            } catch (_: Exception) {
            }
        }
    }

    if (adLoaded) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .wrapContentHeight(),
            contentAlignment = Alignment.Center
        ) {
            AndroidView(
                factory = { adView },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
