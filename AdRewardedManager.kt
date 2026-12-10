package com.example.ads

import android.app.Activity
import android.content.Context
import android.util.Log
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.OnUserEarnedRewardListener
import com.google.android.gms.ads.rewarded.RewardItem
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import com.startapp.sdk.adsbase.Ad
import com.startapp.sdk.adsbase.StartAppAd
import com.startapp.sdk.adsbase.adlisteners.AdDisplayListener
import com.startapp.sdk.adsbase.adlisteners.AdEventListener
import com.startapp.sdk.adsbase.adlisteners.VideoListener

private const val TAG = "AdRewardedManager"

/**
 * Manages Rewarded Video Ads with dual-network fallback:
 * Priority 1: Start.io Rewarded Video.
 * Priority 2: Google AdMob Rewarded Video.
 *
 * Ensures rewards are guaranteed upon completed video viewing.
 */
object AdRewardedManager {

    private var startAppRewarded: StartAppAd? = null
    private var isStartAppLoaded = false
    private var isStartAppLoading = false

    private var adMobRewarded: RewardedAd? = null
    private var isAdMobLoading = false

    /**
     * Preload rewarded video ads in the background.
     */
    fun preload(context: Context) {
        preloadStartIo(context)
        preloadAdMob(context)
    }

    private fun preloadStartIo(context: Context) {
        if (isStartAppLoaded || isStartAppLoading) return
        isStartAppLoading = true

        try {
            val ad = StartAppAd(context.applicationContext)
            ad.loadAd(StartAppAd.AdMode.REWARDED_VIDEO, object : AdEventListener {
                override fun onReceiveAd(receivedAd: Ad) {
                    isStartAppLoaded = true
                    isStartAppLoading = false
                    startAppRewarded = ad
                    Log.i(TAG, "Start.io Rewarded Video preloaded successfully.")
                }

                override fun onFailedToReceiveAd(receivedAd: Ad?) {
                    isStartAppLoaded = false
                    isStartAppLoading = false
                    startAppRewarded = null
                    Log.w(TAG, "Start.io Rewarded Video preload failed: ${receivedAd?.errorMessage}")
                }
            })
        } catch (e: Exception) {
            isStartAppLoading = false
            Log.e(TAG, "Exception preloading Start.io Rewarded Video: ${e.message}", e)
        }
    }

    private fun preloadAdMob(context: Context) {
        if (adMobRewarded != null || isAdMobLoading) return
        isAdMobLoading = true

        try {
            val adRequest = AdRequest.Builder().build()
            RewardedAd.load(
                context.applicationContext,
                AdMobConstants.REWARDED_AD_UNIT_ID,
                adRequest,
                object : RewardedAdLoadCallback() {
                    override fun onAdLoaded(ad: RewardedAd) {
                        adMobRewarded = ad
                        isAdMobLoading = false
                        Log.i(TAG, "Google AdMob Rewarded Video preloaded successfully.")
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        adMobRewarded = null
                        isAdMobLoading = false
                        Log.w(
                            TAG,
                            "Google AdMob Rewarded Video preload failed: code=${error.code}, message=${error.message}"
                        )
                    }
                }
            )
        } catch (e: Exception) {
            isAdMobLoading = false
            Log.e(TAG, "Exception preloading AdMob Rewarded Video: ${e.message}", e)
        }
    }

    /**
     * Shows a Rewarded Video ad:
     * Attempts Start.io first. If unavailable, falls back to Google AdMob.
     * When completed, [onRewardEarned] is executed with the reward type and amount.
     */
    fun showRewarded(
        activity: Activity,
        onRewardEarned: (rewardType: String, amount: Int) -> Unit,
        onAdClosed: () -> Unit = {},
        onAdUnavailable: () -> Unit = {}
    ) {
        // Priority 1: Start.io Rewarded Video
        val startAd = startAppRewarded
        if (isStartAppLoaded && startAd != null) {
            Log.i(TAG, "Displaying Start.io Rewarded Video...")
            isStartAppLoaded = false
            startAppRewarded = null

            var hasEarnedReward = false

            startAd.setVideoListener(object : VideoListener {
                override fun onVideoCompleted() {
                    Log.i(TAG, "Start.io Rewarded Video completed! Granting user reward.")
                    hasEarnedReward = true
                    onRewardEarned("PREMIUM_ACCESS", 1)
                }
            })

            try {
                val showed = startAd.showAd(object : AdDisplayListener {
                    override fun adHidden(ad: Ad?) {
                        Log.d(TAG, "Start.io Rewarded Video dismissed.")
                        onAdClosed()
                        preload(activity)
                    }

                    override fun adDisplayed(ad: Ad?) {
                        Log.d(TAG, "Start.io Rewarded Video displayed.")
                    }

                    override fun adClicked(ad: Ad?) {
                        Log.d(TAG, "Start.io Rewarded Video clicked.")
                    }

                    override fun adNotDisplayed(ad: Ad?) {
                        Log.w(TAG, "Start.io Rewarded Video failed to show. Falling back to AdMob...")
                        showAdMobRewardedFallback(activity, onRewardEarned, onAdClosed, onAdUnavailable)
                    }
                })

                if (!showed) {
                    Log.w(TAG, "Start.io showAd returned false. Trying AdMob fallback...")
                    showAdMobRewardedFallback(activity, onRewardEarned, onAdClosed, onAdUnavailable)
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error displaying Start.io Rewarded Video: ${e.message}", e)
                showAdMobRewardedFallback(activity, onRewardEarned, onAdClosed, onAdUnavailable)
            }
            return
        }

        // Priority 2: Google AdMob Rewarded Video Fallback
        showAdMobRewardedFallback(activity, onRewardEarned, onAdClosed, onAdUnavailable)
    }

    private fun showAdMobRewardedFallback(
        activity: Activity,
        onRewardEarned: (rewardType: String, amount: Int) -> Unit,
        onAdClosed: () -> Unit,
        onAdUnavailable: () -> Unit
    ) {
        val adMobAd = adMobRewarded
        if (adMobAd != null) {
            Log.i(TAG, "Displaying Google AdMob Rewarded Video fallback...")
            adMobRewarded = null

            adMobAd.fullScreenContentCallback = object : FullScreenContentCallback() {
                override fun onAdDismissedFullScreenContent() {
                    Log.d(TAG, "Google AdMob Rewarded Video dismissed.")
                    onAdClosed()
                    preload(activity)
                }

                override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                    Log.w(TAG, "Google AdMob Rewarded Video failed to show: ${adError.message}")
                    onAdClosed()
                    preload(activity)
                }

                override fun onAdShowedFullScreenContent() {
                    Log.d(TAG, "Google AdMob Rewarded Video showed.")
                }
            }

            try {
                adMobAd.show(activity, object : OnUserEarnedRewardListener {
                    override fun onUserEarnedReward(rewardItem: RewardItem) {
                        Log.i(TAG, "Google AdMob Rewarded Video completed! Reward: ${rewardItem.type} x${rewardItem.amount}")
                        onRewardEarned(rewardItem.type ?: "PREMIUM_ACCESS", rewardItem.amount)
                    }
                })
            } catch (e: Exception) {
                Log.e(TAG, "Exception showing AdMob Rewarded Video: ${e.message}", e)
                onAdClosed()
                preload(activity)
            }
        } else {
            Log.w(TAG, "Neither Start.io nor AdMob Rewarded Video is ready right now.")
            onAdUnavailable()
            preload(activity)
        }
    }
}
