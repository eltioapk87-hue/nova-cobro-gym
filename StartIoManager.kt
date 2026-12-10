package com.example.ads

import android.content.Context
import android.util.Log
import com.startapp.sdk.adsbase.StartAppSDK

object StartIoManager {
    private const val TAG = "StartIoManager"
    private var isInitialized = false

    fun initialize(context: Context) {
        if (isInitialized) return
        try {
            val appContext = context.applicationContext
            // Initialize Start.io SDK with App ID, disable return ads, and set production mode
            StartAppSDK.init(appContext, StartIoConstants.APP_ID, false)
            StartAppSDK.enableReturnAds(false)
            StartAppSDK.setTestAdsEnabled(StartIoConstants.TEST_MODE)
            isInitialized = true
            Log.i(TAG, "Start.io SDK initialized successfully with App ID: ${StartIoConstants.APP_ID} (testMode=${StartIoConstants.TEST_MODE})")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to initialize Start.io SDK: ${e.message}", e)
        }
    }

    fun isSdkInitialized(): Boolean = isInitialized
}
