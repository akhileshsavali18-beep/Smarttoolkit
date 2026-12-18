package com.aistudio.smarttoolkit.tyvz

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.razorpay.Checkout
import com.razorpay.PaymentData
import com.razorpay.PaymentResultWithDataListener
import org.json.JSONObject
import android.widget.Toast
import com.aistudio.smarttoolkit.tyvz.billing.RazorpayPaymentApi
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.lifecycleScope
import com.aistudio.smarttoolkit.tyvz.ads.AdManager
import com.aistudio.smarttoolkit.tyvz.ads.ConsentManager
import com.aistudio.smarttoolkit.tyvz.billing.BillingManager
import com.aistudio.smarttoolkit.tyvz.model.AppPreferencesManager
import com.aistudio.smarttoolkit.tyvz.model.ThemeMode
import com.aistudio.smarttoolkit.tyvz.ui.ApsToolsApp
import com.aistudio.smarttoolkit.tyvz.ui.screens.MainDashboardScreen
import com.aistudio.smarttoolkit.tyvz.ui.theme.ApsToolsTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity(), PaymentResultWithDataListener {
  private var pendingSubscriptionCheckout = false

  fun startSubscriptionPayment(plan: String) {
    if (plan != "monthly" && plan != "yearly") return
    lifecycleScope.launch {
      try {
        val subscription = RazorpayPaymentApi.createSubscription(plan)
        Checkout.preload(applicationContext)
        val checkout = Checkout()
        checkout.setKeyID(subscription.keyId)
        val options = JSONObject().apply {
          put("name", "APS TOOLS")
          put("description", if (plan == "monthly") "APS TOOLS PRO - Monthly" else "APS TOOLS PRO - Yearly")
          put("subscription_id", subscription.subscriptionId)
          put("theme", JSONObject().put("color", "#2563EB"))
          put("prefill", JSONObject())
        }
        pendingSubscriptionCheckout = true
        checkout.open(this@MainActivity, options)
      } catch (error: Throwable) {
        pendingSubscriptionCheckout = false
        Toast.makeText(this@MainActivity, error.message ?: "Could not start the subscription.", Toast.LENGTH_LONG).show()
      }
    }
  }

  fun startIntroPayment() {
    lifecycleScope.launch {
      try {
        val order = RazorpayPaymentApi.createIntroOrder()
        Checkout.preload(applicationContext)
        val checkout = Checkout()
        checkout.setKeyID(order.keyId)
        val options = JSONObject().apply {
          put("name", "APS TOOLS")
          put("description", "APS TOOLS PRO - 30 days")
          put("order_id", order.orderId)
          put("currency", order.currency)
          put("amount", order.amount)
          put("theme", JSONObject().put("color", "#2563EB"))
          put("prefill", JSONObject())
        }
        checkout.open(this@MainActivity, options)
      } catch (error: Throwable) {
        Toast.makeText(this@MainActivity, error.message ?: "Could not start the payment.", Toast.LENGTH_LONG).show()
      }
    }
  }

  override fun onPaymentSuccess(paymentId: String?, paymentData: PaymentData?) {
    if (pendingSubscriptionCheckout) {
      pendingSubscriptionCheckout = false
      BillingManager.getInstance(applicationContext).startServerEntitlementSync()
      Toast.makeText(this, "Payment received. Your PRO status will update after server verification.", Toast.LENGTH_LONG).show()
      return
    }
    lifecycleScope.launch {
      try {
        val orderId = paymentData?.orderId.orEmpty()
        val signature = paymentData?.signature.orEmpty()
        val verified = RazorpayPaymentApi.verifyIntroPayment(orderId, paymentId.orEmpty(), signature)
        if (!verified) throw IllegalStateException("The server did not verify the payment.")
        BillingManager.getInstance(applicationContext).startServerEntitlementSync()
        Toast.makeText(this@MainActivity, "Payment verified. Updating your PRO status.", Toast.LENGTH_LONG).show()
      } catch (error: Throwable) {
        Toast.makeText(this@MainActivity, error.message ?: "Payment verification failed.", Toast.LENGTH_LONG).show()
      }
    }
  }

  override fun onPaymentError(code: Int, description: String?, paymentData: PaymentData?) {
    pendingSubscriptionCheckout = false
    Toast.makeText(this, description ?: "Payment cancelled or failed.", Toast.LENGTH_LONG).show()
  }

  override fun onCreate(savedInstanceState: Bundle?) {
    enableEdgeToEdge()
    super.onCreate(savedInstanceState)

    setContent {
      ApsToolsTheme {
        ApsToolsApp()
      }
    }

    // Refresh privacy/consent information before initializing Unity LevelPlay.
    ConsentManager.requestConsent(this) {
      runOnUiThread {
        if (ConsentManager.canRequestAdsNow()) {
          AdManager.initialize(applicationContext)
        }
      }
    }

    // PRO access is read from the server-owned Firebase entitlement document.
    BillingManager.getInstance(applicationContext).startServerEntitlementSync()

    lifecycleScope.launch(Dispatchers.IO) {
      initBillingClient()
    }
  }

  override fun onResume() {
    super.onResume()
    // Re-query Google Play whenever the app returns to the foreground so that
    // subscription expiry/cancellation is reflected promptly.
    try {
      BillingManager.getInstance(applicationContext).refreshSubscriptionEntitlement()
    } catch (e: Throwable) {
      // Non-blocking billing refresh.
    }
  }

  private fun initBillingClient() {
    try {
      BillingManager.getInstance(applicationContext).startConnection()
    } catch (e: Throwable) {
      // Background non-blocking initialization
    }
  }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
  Text(text = "Hello $name!", modifier = modifier)
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
  ApsToolsTheme { MainDashboardScreen() }
}

