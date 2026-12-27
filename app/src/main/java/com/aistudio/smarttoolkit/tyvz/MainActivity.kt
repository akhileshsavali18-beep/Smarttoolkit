package com.aistudio.smarttoolkit.tyvz

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.aistudio.smarttoolkit.tyvz.ads.AdManager
import com.aistudio.smarttoolkit.tyvz.ads.ConsentManager
import com.aistudio.smarttoolkit.tyvz.billing.BillingManager
import com.aistudio.smarttoolkit.tyvz.ui.ApsToolsApp
import com.aistudio.smarttoolkit.tyvz.ui.theme.ApsToolsTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    enableEdgeToEdge()
    super.onCreate(savedInstanceState)

    if (BuildConfig.DEBUG) com.aistudio.smarttoolkit.tyvz.config.RemoteSettings.refresh(applicationContext)
    setContent {
      ApsToolsTheme {
        ApsToolsApp()
      }
    }

    // Refresh privacy/consent information before initializing AdMob.
    ConsentManager.requestConsent(this) {
      runOnUiThread {
        if (ConsentManager.canRequestAdsNow()) {
          AdManager.initialize(applicationContext)
        }
      }
    }

  }

  override fun onStart() {
    super.onStart()
    if (BuildConfig.DEBUG) com.aistudio.smarttoolkit.tyvz.analytics.PreviewReports.onForeground(applicationContext)
  }

  override fun onStop() {
    if (BuildConfig.DEBUG && !isChangingConfigurations) {
      com.aistudio.smarttoolkit.tyvz.analytics.PreviewReports.onBackground()
    }
    super.onStop()
  }

  override fun onResume() {
    super.onResume()
    BillingManager.getInstance(applicationContext).refreshSubscriptionEntitlement()
  }
}
