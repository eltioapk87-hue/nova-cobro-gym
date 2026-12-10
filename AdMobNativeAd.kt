package com.example.ui.components

import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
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
import com.example.R
import com.example.ads.AdMobConstants
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdLoader
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdOptions
import com.google.android.gms.ads.nativead.NativeAdView
import com.startapp.sdk.ads.banner.BannerListener
import com.startapp.sdk.ads.banner.Mrec
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val TAG = "MrecNativeFallback"

private enum class SquareAdNetworkSource {
    TRYING_START_IO_MREC,
    SHOWING_START_IO_MREC,
    TRYING_ADMOB_NATIVE,
    SHOWING_ADMOB_NATIVE,
    FAILED_BOTH
}

/**
 * Square / MREC (approx 300x250) & Native Ad unit with intelligent dual-network fallback:
 * 1. Attempts to load Start.io MREC (300x250 medium rectangle).
 * 2. If Start.io MREC is unavailable or fails, immediately falls back to Google Ads / AdMob Native Ad.
 * 3. If both fail, cleanly collapses the view (0 height) without showing blank or black space.
 * 4. Strictly handles lifecycle and memory cleanup.
 */
@Composable
fun AdMobNativeAd(
    modifier: Modifier = Modifier,
    adUnitId: String = AdMobConstants.NATIVE_AD_UNIT_ID
) {
    val isInspectionMode = LocalInspectionMode.current
    if (isInspectionMode) {
        return
    }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var networkState by remember { mutableStateOf(SquareAdNetworkSource.TRYING_START_IO_MREC) }
    var nativeAd by remember { mutableStateOf<NativeAd?>(null) }
    var retryTrigger by remember { mutableStateOf(0) }

    // Start.io MREC (300x250) instance
    val startAppMrec = remember(context, retryTrigger) {
        try {
            Mrec(context).apply {
                setBannerListener(object : BannerListener {
                    override fun onReceiveAd(view: View?) {
                        Log.i(TAG, "Start.io MREC (300x250) loaded successfully.")
                        networkState = SquareAdNetworkSource.SHOWING_START_IO_MREC
                    }

                    override fun onFailedToReceiveAd(view: View?) {
                        val errorMsg = (view as? com.startapp.sdk.ads.banner.BannerBase)?.errorMessage ?: "NO FILL"
                        Log.w(TAG, "Start.io MREC unavailable ($errorMsg). Falling back to Google AdMob Native...")
                        networkState = SquareAdNetworkSource.TRYING_ADMOB_NATIVE
                    }

                    override fun onImpression(view: View?) {
                        Log.d(TAG, "Start.io MREC impression recorded.")
                    }

                    override fun onClick(view: View?) {
                        Log.d(TAG, "Start.io MREC clicked.")
                    }
                })
                loadAd(300, 250)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed creating Start.io MREC: ${e.message}", e)
            networkState = SquareAdNetworkSource.TRYING_ADMOB_NATIVE
            null
        }
    }

    // Safety timeout: if Start.io MREC does not respond within 5 seconds, fall back to AdMob Native
    LaunchedEffect(networkState, retryTrigger) {
        if (networkState == SquareAdNetworkSource.TRYING_START_IO_MREC) {
            delay(5000L)
            if (networkState == SquareAdNetworkSource.TRYING_START_IO_MREC) {
                Log.w(TAG, "Start.io MREC timed out (5s). Falling back to Google AdMob Native...")
                networkState = SquareAdNetworkSource.TRYING_ADMOB_NATIVE
            }
        }
    }

    // Load Google AdMob Native Ad when fallback is triggered
    LaunchedEffect(networkState, retryTrigger) {
        if (networkState == SquareAdNetworkSource.TRYING_ADMOB_NATIVE) {
            try {
                Log.d(TAG, "Requesting Google AdMob Native Ad with unit ID: $adUnitId")
                val adLoader = AdLoader.Builder(context, adUnitId)
                    .forNativeAd { ad: NativeAd ->
                        nativeAd?.destroy()
                        nativeAd = ad
                        networkState = SquareAdNetworkSource.SHOWING_ADMOB_NATIVE
                        Log.i(TAG, "Google AdMob Native Ad loaded successfully: ${ad.headline}")
                    }
                    .withAdListener(object : AdListener() {
                        override fun onAdFailedToLoad(error: LoadAdError) {
                            Log.w(
                                TAG,
                                "Google AdMob Native Ad failed: code=${error.code}, message=${error.message}"
                            )
                            networkState = SquareAdNetworkSource.FAILED_BOTH
                            // Schedule retry after 60s
                            scope.launch {
                                delay(60_000L)
                                retryTrigger++
                            }
                        }

                        override fun onAdImpression() {
                            Log.d(TAG, "Google AdMob Native Ad impression recorded")
                        }
                    })
                    .withNativeAdOptions(
                        NativeAdOptions.Builder()
                            .setAdChoicesPlacement(NativeAdOptions.ADCHOICES_TOP_RIGHT)
                            .build()
                    )
                    .build()

                adLoader.loadAd(AdRequest.Builder().build())
            } catch (e: Exception) {
                Log.e(TAG, "Exception while loading Google AdMob Native Ad: ${e.message}", e)
                networkState = SquareAdNetworkSource.FAILED_BOTH
            }
        }
    }

    // Lifecycle cleanup
    DisposableEffect(Unit) {
        onDispose {
            try {
                nativeAd?.destroy()
                nativeAd = null
                Log.d(TAG, "Native Ad destroyed on dispose.")
            } catch (e: Exception) {
                Log.e(TAG, "Error disposing Native Ad: ${e.message}", e)
            }
        }
    }

    val isVisible = networkState == SquareAdNetworkSource.SHOWING_START_IO_MREC ||
        (networkState == SquareAdNetworkSource.SHOWING_ADMOB_NATIVE && nativeAd != null)

    AnimatedVisibility(
        visible = isVisible,
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .testTag("square_mrec_ad_container"),
            contentAlignment = Alignment.Center
        ) {
            when (networkState) {
                SquareAdNetworkSource.SHOWING_START_IO_MREC -> {
                    startAppMrec?.let { mrecView ->
                        Box(
                            modifier = Modifier
                                .wrapContentSize()
                                .padding(vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            AndroidView(
                                modifier = Modifier
                                    .size(width = 300.dp, height = 250.dp)
                                    .testTag("startio_mrec_adview"),
                                factory = { mrecView }
                            )
                        }
                    }
                }
                SquareAdNetworkSource.SHOWING_ADMOB_NATIVE -> {
                    AndroidView(
                        modifier = Modifier
                            .fillMaxWidth()
                            .wrapContentHeight()
                            .testTag("admob_native_ad_view"),
                        factory = { ctx ->
                            val inflater = LayoutInflater.from(ctx)
                            val nativeAdView = inflater.inflate(
                                R.layout.admob_native_ad_layout,
                                null,
                                false
                            ) as NativeAdView

                            nativeAdView
                        },
                        update = { view ->
                            val ad = nativeAd ?: return@AndroidView

                            val headlineView = view.findViewById<TextView>(R.id.ad_headline)
                            val bodyView = view.findViewById<TextView>(R.id.ad_body)
                            val callToActionView = view.findViewById<Button>(R.id.ad_call_to_action)
                            val iconView = view.findViewById<ImageView>(R.id.ad_app_icon)
                            val advertiserView = view.findViewById<TextView>(R.id.ad_advertiser)

                            view.headlineView = headlineView
                            view.bodyView = bodyView
                            view.callToActionView = callToActionView
                            view.iconView = iconView
                            view.advertiserView = advertiserView

                            headlineView.text = ad.headline

                            if (ad.body.isNullOrBlank()) {
                                bodyView.visibility = View.GONE
                            } else {
                                bodyView.visibility = View.VISIBLE
                                bodyView.text = ad.body
                            }

                            if (ad.callToAction.isNullOrBlank()) {
                                callToActionView.visibility = View.GONE
                            } else {
                                callToActionView.visibility = View.VISIBLE
                                callToActionView.text = ad.callToAction
                            }

                            val icon = ad.icon
                            if (icon == null || icon.drawable == null) {
                                iconView.visibility = View.GONE
                            } else {
                                iconView.visibility = View.VISIBLE
                                iconView.setImageDrawable(icon.drawable)
                            }

                            val advertiser = ad.advertiser ?: ad.store
                            if (advertiser.isNullOrBlank()) {
                                advertiserView.visibility = View.GONE
                            } else {
                                advertiserView.visibility = View.VISIBLE
                                advertiserView.text = advertiser
                            }

                            view.setNativeAd(ad)
                        }
                    )
                }
                else -> {
                    // Empty / collapsed cleanly
                }
            }
        }
    }
}
