package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ads.AdMobManager
import com.example.ads.StartIoManager
import com.example.ui.CobranzasHomeScreen
import com.example.ui.CobranzasViewModel
import com.example.ui.theme.NovaCobroTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    // Initialize Google Mobile Ads SDK (AdMob)
    AdMobManager.initialize(this)

    // Initialize Start.io Ads SDK (App ID: 208137837)
    StartIoManager.initialize(this)

    // Preload Interstitial and Rewarded Ads with dual fallback
    com.example.ads.AdInterstitialManager.preload(this)
    com.example.ads.AdRewardedManager.preload(this)

    setContent {
      val viewModel: CobranzasViewModel = viewModel()
      val uiState by viewModel.uiState.collectAsState()

      NovaCobroTheme(darkTheme = uiState.isDarkMode) {
        CobranzasHomeScreen(viewModel = viewModel)
      }
    }
  }
}


