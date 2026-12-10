package com.example.ads

import android.app.Activity
import android.content.Context
import android.util.Log
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.startapp.sdk.adsbase.Ad
import com.startapp.sdk.adsbase.StartAppAd
import com.startapp.sdk.adsbase.adlisteners.AdDisplayListener
import com.startapp.sdk.adsbase.adlisteners.AdEventListener

private const val TAG = "AdInterstitialManager"

/**
 * Manages Interstitial Ads with dual-network fallback:
 * Priority 1: Start.io Interstitial.
 * Priority 2: Google AdMob Interstitial.
 *
 * Adheres to frequency capping (at least 45 seconds between impressions)
 * so as not to disrupt user flow or violate advertising policies.
 */
object AdInterstitialManager {

    private var startAppAd: StartAppAd? = null
    private var isStartAppLoaded = false
    private var isStartAppLoading = false

    private var adMobInterstitial: InterstitialAd? = null
    private var isAdMobLoading = false

    private var lastAdShowTime: Long = 0
    private const val MIN_COOLDOWN_MS: Long = 45_000L // 45 seconds between interstitials

    /**
     * Preload interstitials on app launch or activity readiness.
     */
    fun preload(context: Context) {
        preloadStartIo(context)
        preloadAdMob(context)
    }

    private fun preloadStartIo(context: Context) {
        if (isStartAppLoaded || isStartAppLoading) return
        isStartAppLoading = true

        try {
            StartIoManager.initialize(context)
            val ad = StartAppAd(context)
            ad.loadAd(StartAppAd.AdMode.AUTOMATIC, object : AdEventListener {
                override fun onReceiveAd(receivedAd: Ad) {
                    isStartAppLoaded = true
                    isStartAppLoading = false
                    startAppAd = ad
                    Log.i(TAG, "Start.io production Interstitial preloaded successfully.")
                }

                override fun onFailedToReceiveAd(receivedAd: Ad?) {
                    isStartAppLoaded = false
                    isStartAppLoading = false
                    startAppAd = null
                    Log.w(TAG, "Start.io Interstitial request response: ${receivedAd?.errorMessage ?: "No Fill"}")
                }
            })
        } catch (e: Exception) {
            isStartAppLoading = false
            Log.e(TAG, "Exception preloading Start.io Interstitial: ${e.message}", e)
        }
    }

    private fun preloadAdMob(context: Context) {
        val adUnitId = AdMobConstants.INTERSTITIAL_AD_UNIT_ID
        if (adUnitId.isBlank() || adUnitId == AdMobConstants.TEST_INTERSTITIAL_AD_UNIT_ID) {
            // Respect production policy: do not request or show Google demo/test ads in production
            Log.d(TAG, "AdMob production Interstitial Unit ID not configured. Using Start.io for full-screen ads.")
            return
        }
        if (adMobInterstitial != null || isAdMobLoading) return
        isAdMobLoading = true

        try {
            val adRequest = AdRequest.Builder().build()
            InterstitialAd.load(
                context.applicationContext,
                adUnitId,
                adRequest,
                object : InterstitialAdLoadCallback() {
                    override fun onAdLoaded(interstitial: InterstitialAd) {
                        adMobInterstitial = interstitial
                        isAdMobLoading = false
                        Log.i(TAG, "Google AdMob production Interstitial preloaded successfully.")
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        adMobInterstitial = null
                        isAdMobLoading = false
                        Log.w(
                            TAG,
                            "Google AdMob Interstitial load failed: code=${error.code}, message=${error.message}"
                        )
                    }
                }
            )
        } catch (e: Exception) {
            isAdMobLoading = false
            Log.e(TAG, "Exception preloading AdMob Interstitial: ${e.message}", e)
        }
    }

    /**
     * Attempts to show an interstitial using Start.io first, then AdMob fallback.
     * Always invokes onFinished so the user is never stuck.
     */
    fun showInterstitial(
        activity: Activity,
        forceShow: Boolean = false,
        onFinished: () -> Unit
    ) {
        val now = System.currentTimeMillis()
        if (!forceShow && (now - lastAdShowTime < MIN_COOLDOWN_MS)) {
            Log.d(TAG, "Interstitial throttled by cooldown. Proceeding without ad.")
            onFinished()
            return
        }

        // Priority 1: Start.io
        val startAd = startAppAd
        if (isStartAppLoaded && startAd != null) {
            Log.i(TAG, "Displaying Start.io Interstitial...")
            isStartAppLoaded = false
            startAppAd = null
            lastAdShowTime = now

            var callbackInvoked = false
            fun safeFinish() {
                if (!callbackInvoked) {
                    callbackInvoked = true
                    onFinished()
                    preload(activity)
                }
            }

            try {
                val showed = startAd.showAd(object : AdDisplayListener {
                    override fun adHidden(ad: Ad?) {
                        Log.d(TAG, "Start.io Interstitial closed by user.")
                        safeFinish()
                    }

                    override fun adDisplayed(ad: Ad?) {
                        Log.d(TAG, "Start.io Interstitial displayed.")
                    }

                    override fun adClicked(ad: Ad?) {
                        Log.d(TAG, "Start.io Interstitial clicked.")
                    }

                    override fun adNotDisplayed(ad: Ad?) {
                        Log.w(TAG, "Start.io Interstitial failed to render.")
                        safeFinish()
                    }
                })

                if (!showed) {
                    Log.w(TAG, "Start.io showAd returned false. Trying AdMob fallback...")
                    showAdMobFallback(activity, onFinished)
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error displaying Start.io Interstitial: ${e.message}", e)
                showAdMobFallback(activity, onFinished)
            }
            return
        }

        // Priority 2: Google AdMob Fallback
        showAdMobFallback(activity, onFinished)
    }

    private fun showAdMobFallback(activity: Activity, onFinished: () -> Unit) {
        val adMobAd = adMobInterstitial
        if (adMobAd != null) {
            Log.i(TAG, "Displaying Google AdMob Interstitial fallback...")
            adMobInterstitial = null
            lastAdShowTime = System.currentTimeMillis()

            var callbackInvoked = false
            fun safeFinish() {
                if (!callbackInvoked) {
                    callbackInvoked = true
                    onFinished()
                    preload(activity)
                }
            }

            adMobAd.fullScreenContentCallback = object : FullScreenContentCallback() {
                override fun onAdDismissedFullScreenContent() {
                    Log.d(TAG, "Google AdMob Interstitial dismissed by user.")
                    safeFinish()
                }

                override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                    Log.w(TAG, "Google AdMob Interstitial failed to show: ${adError.message}")
                    safeFinish()
                }

                override fun onAdShowedFullScreenContent() {
                    Log.d(TAG, "Google AdMob Interstitial showed full screen.")
                }
            }

            try {
                adMobAd.show(activity)
            } catch (e: Exception) {
                Log.e(TAG, "Exception showing AdMob Interstitial: ${e.message}", e)
                safeFinish()
            }
        } else {
            Log.d(TAG, "Neither Start.io nor AdMob Interstitial is ready. Continuing cleanly.")
            onFinished()
            preload(activity)
        }
    }
}
