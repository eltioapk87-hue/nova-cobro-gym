package com.example.ads

import android.app.Activity
import android.content.Context
import android.util.Log
import android.view.View
import com.startapp.sdk.ads.banner.Banner
import com.startapp.sdk.ads.banner.BannerListener
import com.startapp.sdk.ads.banner.Mrec
import com.startapp.sdk.adsbase.Ad
import com.startapp.sdk.adsbase.StartAppAd
import com.startapp.sdk.adsbase.adlisteners.AdEventListener
import com.startapp.sdk.adsbase.adlisteners.VideoListener

object StartIoAdHelper {
    private const val TAG = "StartIoAdHelper"

    // Create a Start.io standard banner
    fun createBanner(
        context: Context,
        onLoaded: () -> Unit,
        onFailed: () -> Unit,
        onClick: () -> Unit = {}
    ): Banner {
        val banner = Banner(context)
        banner.setBannerListener(object : BannerListener {
            override fun onReceiveAd(view: View?) {
                Log.d(TAG, "Start.io Banner loaded")
                onLoaded()
            }

            override fun onFailedToReceiveAd(view: View?) {
                Log.w(TAG, "Start.io Banner failed to load")
                onFailed()
            }

            override fun onImpression(view: View?) {
                Log.d(TAG, "Start.io Banner impression")
            }

            override fun onClick(view: View?) {
                Log.d(TAG, "Start.io Banner clicked")
                onClick()
            }
        })
        return banner
    }

    // Create a Start.io MREC (300x250) banner
    fun createMrec(
        context: Context,
        onLoaded: () -> Unit,
        onFailed: () -> Unit,
        onClick: () -> Unit = {}
    ): Mrec {
        val mrec = Mrec(context)
        mrec.setBannerListener(object : BannerListener {
            override fun onReceiveAd(view: View?) {
                Log.d(TAG, "Start.io Mrec loaded")
                onLoaded()
            }

            override fun onFailedToReceiveAd(view: View?) {
                Log.w(TAG, "Start.io Mrec failed to load")
                onFailed()
            }

            override fun onImpression(view: View?) {
                Log.d(TAG, "Start.io Mrec impression")
            }

            override fun onClick(view: View?) {
                Log.d(TAG, "Start.io Mrec clicked")
                onClick()
            }
        })
        return mrec
    }

    // Load an Interstitial ad
    fun loadInterstitial(
        context: Context,
        onLoaded: (StartAppAd) -> Unit,
        onFailed: () -> Unit
    ) {
        val startAppAd = StartAppAd(context)
        startAppAd.loadAd(StartAppAd.AdMode.AUTOMATIC, object : AdEventListener {
            override fun onReceiveAd(ad: Ad) {
                Log.d(TAG, "Start.io Interstitial loaded successfully")
                onLoaded(startAppAd)
            }

            override fun onFailedToReceiveAd(ad: Ad?) {
                Log.w(TAG, "Start.io Interstitial failed to load: ${ad?.errorMessage}")
                onFailed()
            }
        })
    }

    // Load a Rewarded Video ad
    fun loadRewarded(
        context: Context,
        onLoaded: (StartAppAd) -> Unit,
        onFailed: () -> Unit
    ) {
        val startAppAd = StartAppAd(context)
        startAppAd.loadAd(StartAppAd.AdMode.REWARDED_VIDEO, object : AdEventListener {
            override fun onReceiveAd(ad: Ad) {
                Log.d(TAG, "Start.io Rewarded Video loaded successfully")
                onLoaded(startAppAd)
            }

            override fun onFailedToReceiveAd(ad: Ad?) {
                Log.w(TAG, "Start.io Rewarded Video failed to load: ${ad?.errorMessage}")
                onFailed()
            }
        })
    }

    // Show Rewarded Video with listener
    fun showRewarded(
        startAppAd: StartAppAd,
        onVideoCompleted: () -> Unit,
        onAdClosed: () -> Unit = {}
    ): Boolean {
        startAppAd.setVideoListener(object : VideoListener {
            override fun onVideoCompleted() {
                Log.d(TAG, "Start.io Rewarded Video completed! Granting reward.")
                onVideoCompleted()
            }
        })
        return startAppAd.showAd()
    }
}
