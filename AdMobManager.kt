package com.example.ads

import android.app.Application
import android.content.Context
import android.util.Log
import com.google.android.gms.ads.MobileAds
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

object AdMobManager {
    private const val TAG = "AdMobManager"
    private var isInitialized = false

    fun initialize(context: Context) {
        if (isInitialized) return

        val appContext = context.applicationContext
        try {
            // Set App-Muted and Volume defaults if needed
            MobileAds.setAppVolume(1.0f)
            MobileAds.setAppMuted(false)
        } catch (e: Exception) {
            Log.d(TAG, "Optional audio config skipped: ${e.message}")
        }

        CoroutineScope(Dispatchers.IO).launch {
            try {
                // Initialize Google Mobile Ads SDK
                MobileAds.initialize(appContext) { initializationStatus ->
                    isInitialized = true
                    val statusMap = initializationStatus.adapterStatusMap
                    for ((adapterClass, status) in statusMap) {
                        Log.d(
                            TAG,
                            "Adapter: $adapterClass, State: ${status.initializationState}, Description: ${status.description}"
                        )
                    }
                    Log.i(TAG, "Google Mobile Ads SDK initialized successfully.")

                    // Preload App Open Ad
                    if (appContext is Application) {
                        CoroutineScope(Dispatchers.Main).launch {
                            val appOpenManager = AdMobAppOpenManager.getInstance(appContext)
                            appOpenManager.loadAd(appContext)
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Failed to initialize AdMob SDK: ${e.message}", e)
            }
        }
    }
}

