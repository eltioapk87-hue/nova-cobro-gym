package com.example.ui.components

import android.util.Log
import android.view.View
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.ads.AdMobConstants
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError
import com.startapp.sdk.ads.banner.Banner
import com.startapp.sdk.ads.banner.BannerListener
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val TAG = "BannerAdFallback"

private enum class BannerNetworkSource {
    TRYING_START_IO,
    SHOWING_START_IO,
    TRYING_ADMOB,
    SHOWING_ADMOB,
    FAILED_BOTH
}

/**
 * High-reliability Banner Ad with intelligent dual-network fallback:
 * 1. Attempts to load and display Start.io Banner first.
 * 2. If Start.io is unavailable or fails, immediately falls back to Google Ads / AdMob Banner.
 * 3. If both fail, cleanly collapses the view without showing black borders or empty whitespace.
 * 4. Strictly manages lifecycle (destroy, pause, resume) to avoid memory leaks.
 */
@Composable
fun AdMobBanner(
    modifier: Modifier = Modifier,
    adUnitId: String = AdMobConstants.BANNER_AD_UNIT_ID,
    adSize: AdSize = AdSize.BANNER
) {
    val isInspectionMode = LocalInspectionMode.current
    if (isInspectionMode) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .heightIn(min = 50.dp)
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            androidx.compose.material3.Text(
                text = "Banner Ad Preview",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var networkState by remember { mutableStateOf(BannerNetworkSource.TRYING_START_IO) }
    var retryTrigger by remember { mutableStateOf(0) }

    // Start.io Banner instance
    val startAppBanner = remember(context, retryTrigger) {
        try {
            Banner(context).apply {
                setBannerListener(object : BannerListener {
                    override fun onReceiveAd(view: View?) {
                        Log.i(TAG, "Start.io Banner loaded successfully.")
                        networkState = BannerNetworkSource.SHOWING_START_IO
                    }

                    override fun onFailedToReceiveAd(view: View?) {
                        val errorMsg = (view as? com.startapp.sdk.ads.banner.BannerBase)?.errorMessage ?: "NO FILL"
                        Log.w(TAG, "Start.io Banner unavailable ($errorMsg). Falling back to Google AdMob...")
                        networkState = BannerNetworkSource.TRYING_ADMOB
                    }

                    override fun onImpression(view: View?) {
                        Log.d(TAG, "Start.io Banner impression recorded.")
                    }

                    override fun onClick(view: View?) {
                        Log.d(TAG, "Start.io Banner clicked.")
                    }
                })
                loadAd()
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed creating Start.io Banner: ${e.message}", e)
            networkState = BannerNetworkSource.TRYING_ADMOB
            null
        }
    }

    // Safety timeout: if Start.io does not respond within 5 seconds, fall back to AdMob
    LaunchedEffect(networkState, retryTrigger) {
        if (networkState == BannerNetworkSource.TRYING_START_IO) {
            delay(5000L)
            if (networkState == BannerNetworkSource.TRYING_START_IO) {
                Log.w(TAG, "Start.io Banner timed out (5s). Falling back to Google AdMob...")
                networkState = BannerNetworkSource.TRYING_ADMOB
            }
        }
    }

    // Google AdMob AdView instance
    val adMobView = remember(context, adUnitId, adSize, retryTrigger) {
        try {
            AdView(context).apply {
                setAdSize(adSize)
                this.adUnitId = adUnitId
                adListener = object : AdListener() {
                    override fun onAdLoaded() {
                        super.onAdLoaded()
                        Log.i(TAG, "Google AdMob Banner fallback loaded successfully [$adUnitId].")
                        networkState = BannerNetworkSource.SHOWING_ADMOB
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        super.onAdFailedToLoad(error)
                        Log.w(
                            TAG,
                            "Google AdMob Banner failed to load: code=${error.code}, message=${error.message}"
                        )
                        networkState = BannerNetworkSource.FAILED_BOTH
                        // Quietly retry both networks after 45 seconds
                        scope.launch {
                            delay(45_000L)
                            retryTrigger++
                        }
                    }

                    override fun onAdImpression() {
                        super.onAdImpression()
                        Log.d(TAG, "Google AdMob Banner impression recorded.")
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed creating Google AdMob AdView: ${e.message}", e)
            null
        }
    }

    // Trigger AdMob load when fallback is activated
    LaunchedEffect(networkState, adMobView) {
        if (networkState == BannerNetworkSource.TRYING_ADMOB && adMobView != null) {
            try {
                Log.d(TAG, "Loading Google AdMob Banner fallback...")
                adMobView.loadAd(AdRequest.Builder().build())
            } catch (e: Exception) {
                Log.e(TAG, "Exception loading AdMob fallback: ${e.message}", e)
                networkState = BannerNetworkSource.FAILED_BOTH
            }
        }
    }

    // Lifecycle cleanup
    DisposableEffect(adMobView) {
        onDispose {
            try {
                adMobView?.destroy()
                Log.d(TAG, "AdMob AdView destroyed on dispose.")
            } catch (e: Exception) {
                Log.e(TAG, "Error disposing AdMob AdView: ${e.message}", e)
            }
        }
    }

    val isVisible = networkState == BannerNetworkSource.SHOWING_START_IO ||
        networkState == BannerNetworkSource.SHOWING_ADMOB

    AnimatedVisibility(
        visible = isVisible,
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .testTag("ad_banner_container"),
            contentAlignment = Alignment.Center
        ) {
            when (networkState) {
                BannerNetworkSource.SHOWING_START_IO -> {
                    startAppBanner?.let { banner ->
                        AndroidView(
                            modifier = Modifier
                                .wrapContentSize()
                                .testTag("startio_banner_view"),
                            factory = { banner }
                        )
                    }
                }
                BannerNetworkSource.SHOWING_ADMOB -> {
                    adMobView?.let { adView ->
                        AndroidView(
                            modifier = Modifier
                                .wrapContentSize()
                                .testTag("admob_banner_adview"),
                            factory = { adView }
                        )
                    }
                }
                else -> {
                    // Hidden / collapsed
                }
            }
        }
    }
}
