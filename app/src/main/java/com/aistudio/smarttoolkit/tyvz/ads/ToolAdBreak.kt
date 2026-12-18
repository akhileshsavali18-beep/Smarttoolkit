package com.aistudio.smarttoolkit.tyvz.ads

import android.app.Activity
import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aistudio.smarttoolkit.tyvz.billing.BillingManager
import com.aistudio.smarttoolkit.tyvz.model.AppScreen
import com.aistudio.smarttoolkit.tyvz.ui.components.ProUpgradeDialog
import kotlinx.coroutines.delay
import kotlinx.coroutines.withTimeoutOrNull

internal val LocalToolFinished = staticCompositionLocalOf<() -> Unit> { {} }

// Exports signal completion explicitly. A cancelled export is not an ad break.
// The combined QR scanner/generator can also finish a scan without saving.
private val exportOnly = setOf(
    AppScreen.PHOTO_COMPRESSOR,
    AppScreen.IMAGE_RESIZER,
    AppScreen.IMAGE_CROPPER,
    AppScreen.IMAGE_CONVERTER,
    AppScreen.IMAGE_ROTATE,
    AppScreen.IMAGE_FLIP,
    AppScreen.IMAGE_WATERMARK,
    AppScreen.IMAGE_METADATA_REMOVER,
    AppScreen.IMAGE_MERGER,
    AppScreen.PDF_UNLOCK,
    AppScreen.PDF_PROTECT,
    AppScreen.PDF_WATERMARK,
    AppScreen.PDF_REORDER,
    AppScreen.PDF_ROTATE,
    AppScreen.PDF_EXTRACTOR,
    AppScreen.PDF_COMPRESSOR,
    AppScreen.PDF_TO_IMAGE,
    AppScreen.PDF_SPLITTER,
    AppScreen.PDF_MERGER,
    AppScreen.IMAGE_TO_PDF,
    AppScreen.CONTACT_QR_GENERATOR,
    AppScreen.WIFI_QR_GENERATOR,
    AppScreen.BARCODE_GENERATOR,
)

internal fun showOnReturn(tool: AppScreen) = tool !in exportOnly

@Composable
internal fun rememberToolBreak(billingManager: BillingManager, screen: AppScreen): (AppScreen) -> Unit {
    val context = LocalContext.current
    val host = context as? Activity
    val isPremium by billingManager.isPremium.collectAsState()
    val prefs = remember(context) {
        context.getSharedPreferences("aps_ad_rotation", Context.MODE_PRIVATE)
    }
    var requested by remember { mutableStateOf<AppScreen?>(null) }
    var offerPending by rememberSaveable { mutableStateOf(false) }
    var showProDialog by rememberSaveable { mutableStateOf(false) }
    var continueWithAd by remember { mutableStateOf(false) }
    val consumeOffer: () -> Unit = { offerPending = false }
    val canPrompt = !isPremium && !showProDialog

    // Wait briefly for the document picker to release focus. A stale request
    // must not follow the user to a different tool or wait for a download.
    LaunchedEffect(requested, screen, isPremium) {
        if (requested == null) return@LaunchedEffect
        if (requested == screen && host != null && canPrompt && !offerPending) {
            withTimeoutOrNull(500L) {
                while (!host.hasWindowFocus()) delay(16L)
                if (!AdManager.canOffer(host)) {
                    AdManager.preload(host)
                    return@withTimeoutOrNull
                }
                val shown = prefs.getInt("direct", 0)
                if (shown >= 3) {
                    prefs.edit().putInt("direct", 0).apply()
                    offerPending = true
                } else {
                    AdManager.presentInterstitial(host) {
                        prefs.edit().putInt("direct", shown + 1).apply()
                    }
                }
            }
        }
        requested = null
    }
    LaunchedEffect(isPremium) {
        if (isPremium) {
            offerPending = false
            continueWithAd = false
        }
    }
    if (offerPending && canPrompt) {
        AlertDialog(
            onDismissRequest = consumeOffer,
            properties = androidx.compose.ui.window.DialogProperties(dismissOnClickOutside = false),
            icon = { Icon(Icons.Default.WorkspacePremium, contentDescription = null) },
            title = { Text("APS TOOLS PRO", fontWeight = FontWeight.Bold) },
            text = { Text("Remove ads with PRO, or continue for free with a short test ad.") },
            confirmButton = {
                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { consumeOffer(); showProDialog = true },
                        modifier = Modifier.fillMaxWidth().testTag("offer_buy_pro"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFFFD66B), contentColor = Color(0xFF422800)
                        )
                    ) { Text("Buy PRO", fontWeight = FontWeight.Bold) }
                    androidx.compose.material3.OutlinedButton(
                        onClick = { consumeOffer(); continueWithAd = true },
                        modifier = Modifier.fillMaxWidth().testTag("offer_continue_ads")
                    ) { Text("Continue with Ads") }
                }
            }
        )
    }

    // Wait for the choice dialog to release window focus.
    LaunchedEffect(continueWithAd, canPrompt) {
        if (!continueWithAd) return@LaunchedEffect
        if (host != null && canPrompt) {
            kotlinx.coroutines.withTimeoutOrNull(500L) {
                while (!host.hasWindowFocus()) kotlinx.coroutines.delay(16L)
                if (AdManager.canOffer(host)) AdManager.presentInterstitial(host)
            }
        }
        continueWithAd = false
    }

    if (showProDialog) {
        ProUpgradeDialog(
            billingManager = billingManager,
            onStartIntroPayment = { (context as? android.app.Activity)?.let { activity ->
                (activity as? com.aistudio.smarttoolkit.tyvz.MainActivity)?.startIntroPayment()
            } },
            onStartSubscriptionPayment = { plan -> (context as? com.aistudio.smarttoolkit.tyvz.MainActivity)?.startSubscriptionPayment(plan) },
            onDismissRequest = { showProDialog = false }
        )
    }
    return remember { { destination: AppScreen ->
        if (!offerPending && !showProDialog && !continueWithAd && !AdManager.busy) {
            requested = destination
        }
        Unit
    } }
}
