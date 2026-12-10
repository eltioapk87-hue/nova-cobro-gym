package com.example.ads

import android.app.Activity
import android.app.Application
import android.content.Context
import android.os.Bundle
import android.util.Log
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.appopen.AppOpenAd
import java.util.Date

/**
 * Handles loading and displaying Google Mobile Ads App Open Ads.
 * Follows Google's recommended architecture for lifecycle-aware App Open Ads.
 */
class AdMobAppOpenManager(
    private val application: Application,
    private val adUnitId: String = AdMobConstants.APP_OPEN_AD_UNIT_ID
) : Application.ActivityLifecycleCallbacks, DefaultLifecycleObserver {

    private var appOpenAd: AppOpenAd? = null
    private var isLoadingAd = false
    private var isShowingAd = false
    private var loadTime: Long = 0
    private var currentActivity: Activity? = null
    private var lastAdDismissedTime: Long = 0

    init {
        application.registerActivityLifecycleCallbacks(this)
        ProcessLifecycleOwner.get().lifecycle.addObserver(this)
    }

    /**
     * Request an App Open Ad if not currently loading and ad is not available.
     */
    fun loadAd(context: Context) {
        if (isLoadingAd || isAdAvailable()) {
            return
        }

        isLoadingAd = true
        Log.d(TAG, "Requesting App Open Ad with ID: $adUnitId")

        val request = AdRequest.Builder().build()
        AppOpenAd.load(
            context,
            adUnitId,
            request,
            object : AppOpenAd.AppOpenAdLoadCallback() {
                override fun onAdLoaded(ad: AppOpenAd) {
                    appOpenAd = ad
                    isLoadingAd = false
                    loadTime = Date().time
                    Log.i(TAG, "App Open Ad loaded successfully.")

                    // If this is the cold start and we have an active activity, show it
                    currentActivity?.let { activity ->
                        if (!isShowingAd && !activity.isFinishing && !activity.isDestroyed) {
                            showAdIfAvailable(activity)
                        }
                    }
                }

                override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                    isLoadingAd = false
                    appOpenAd = null
                    Log.w(
                        TAG,
                        "App Open Ad failed to load: code=${loadAdError.code}, message=${loadAdError.message}"
                    )
                }
            }
        )
    }

    /**
     * Check if ad was loaded less than 4 hours ago.
     */
    private fun wasLoadTimeLessThanNHoursAgo(numHours: Long): Boolean {
        val dateDifference: Long = Date().time - loadTime
        val numMilliSecondsPerHour: Long = 3600000
        return dateDifference < numMilliSecondsPerHour * numHours
    }

    /**
     * Check if ad exists and can be shown.
     */
    fun isAdAvailable(): Boolean {
        return appOpenAd != null && wasLoadTimeLessThanNHoursAgo(4)
    }

    /**
     * Show the ad if available and condition permits.
     */
    fun showAdIfAvailable(activity: Activity, onShowComplete: () -> Unit = {}) {
        // Do not show if another ad is currently showing
        if (isShowingAd) {
            Log.d(TAG, "App Open Ad is already showing.")
            onShowComplete()
            return
        }

        // Throttle to prevent spamming ads on quick foregrounding (at least 30 seconds between ads)
        val timeSinceLastDismiss = System.currentTimeMillis() - lastAdDismissedTime
        if (lastAdDismissedTime > 0 && timeSinceLastDismiss < 30_000L) {
            Log.d(TAG, "App Open Ad throttled: only ${timeSinceLastDismiss / 1000}s since last ad.")
            onShowComplete()
            return
        }

        // If ad is not available, try to load one for the next opportunity
        if (!isAdAvailable()) {
            Log.d(TAG, "App Open Ad is not available to show.")
            onShowComplete()
            loadAd(activity)
            return
        }

        if (activity.isFinishing || activity.isDestroyed) {
            onShowComplete()
            return
        }

        appOpenAd?.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                Log.d(TAG, "App Open Ad dismissed.")
                appOpenAd = null
                isShowingAd = false
                lastAdDismissedTime = System.currentTimeMillis()
                onShowComplete()
                // Preload the next ad
                loadAd(activity)
            }

            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                Log.w(
                    TAG,
                    "App Open Ad failed to show: code=${adError.code}, message=${adError.message}"
                )
                appOpenAd = null
                isShowingAd = false
                onShowComplete()
                // Preload the next ad
                loadAd(activity)
            }

            override fun onAdShowedFullScreenContent() {
                Log.d(TAG, "App Open Ad is displaying fullscreen.")
                isShowingAd = true
            }
        }

        isShowingAd = true
        appOpenAd?.show(activity)
    }

    // DefaultLifecycleObserver: Called when app enters foreground
    override fun onStart(owner: LifecycleOwner) {
        super.onStart(owner)
        Log.d(TAG, "App entered foreground, checking App Open Ad...")
        currentActivity?.let { activity ->
            showAdIfAvailable(activity)
        }
    }

    // Activity Lifecycle Callbacks
    override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {}

    override fun onActivityStarted(activity: Activity) {
        currentActivity = activity
    }

    override fun onActivityResumed(activity: Activity) {
        currentActivity = activity
    }

    override fun onActivityPaused(activity: Activity) {}

    override fun onActivityStopped(activity: Activity) {}

    override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) {}

    override fun onActivityDestroyed(activity: Activity) {
        if (currentActivity === activity) {
            currentActivity = null
        }
    }

    companion object {
        private const val TAG = "AdMobAppOpenManager"
        @Volatile
        private var instance: AdMobAppOpenManager? = null

        fun getInstance(application: Application): AdMobAppOpenManager {
            return instance ?: synchronized(this) {
                instance ?: AdMobAppOpenManager(application).also { instance = it }
            }
        }
    }
}
