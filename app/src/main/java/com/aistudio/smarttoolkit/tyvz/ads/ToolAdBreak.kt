package com.aistudio.smarttoolkit.tyvz.ads

import android.app.Activity
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.material.icons.filled.PlayArrow
import com.aistudio.smarttoolkit.tyvz.ui.components.ProBadge
import com.aistudio.smarttoolkit.tyvz.ui.components.ProBenefits
import com.aistudio.smarttoolkit.tyvz.ui.components.ProAction
import androidx.compose.material.icons.Icons
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aistudio.smarttoolkit.tyvz.billing.BillingManager
import com.aistudio.smarttoolkit.tyvz.ui.components.ProUpgradeDialog

@Composable
internal fun rememberToolBreak(billingManager: BillingManager): () -> Unit {
    val context = LocalContext.current
    val host = context as? Activity
    val isPremium by billingManager.isPremium.collectAsState()
    val prefs = remember(context) {
        context.getSharedPreferences("aps_ad_rotation", Context.MODE_PRIVATE)
    }
    var offerPending by rememberSaveable { mutableStateOf(false) }
    var showProDialog by rememberSaveable { mutableStateOf(false) }
    var continueWithAd by remember { mutableStateOf(false) }
    var manualAd by remember { mutableStateOf(false) }
    val consumeOffer: () -> Unit = {
        offerPending = false
        AdManager.previewOffer = false
    }
    val eligible by billingManager.adsEligible.collectAsState()
    val canPrompt = eligible && !isPremium && !showProDialog

    LaunchedEffect(isPremium, eligible) {
        if (isPremium || !eligible) {
            consumeOffer()
            continueWithAd = false
            manualAd = false
        }
    }
    if ((offerPending || AdManager.previewOffer) && canPrompt) {
        ProOfferPopup(
            onDismiss = consumeOffer,
            onBuy = { consumeOffer(); showProDialog = true },
            onContinue = {
                manualAd = AdManager.previewOffer
                consumeOffer()
                continueWithAd = true
            }
        )
    }

    // Wait for the choice dialog to release window focus.
    LaunchedEffect(continueWithAd, canPrompt) {
        if (!continueWithAd) return@LaunchedEffect
        if (host != null && canPrompt) {
            kotlinx.coroutines.withTimeoutOrNull(500L) {
                while (!host.hasWindowFocus()) kotlinx.coroutines.delay(16L)
                if (manualAd && AdManager.available || AdManager.canOffer(host)) {
                    AdManager.presentInterstitial(host)
                } else {
                    AdManager.preload(host)
                }
            }
        }
        continueWithAd = false
        manualAd = false
    }

    if (showProDialog) {
        ProUpgradeDialog(
            billingManager = billingManager,
            onDismissRequest = { showProDialog = false }
        )
    }
    // Evaluate synchronously at the tool-to-dashboard boundary. Never queue
    // an ad to appear later over a dashboard the user is already interacting with.
    return exit@{
        if (host == null || !host.hasWindowFocus() || !canPrompt ||
            offerPending || continueWithAd || AdManager.busy || AdManager.previewOffer) return@exit
        if (!AdManager.canOffer(host)) {
            AdManager.preload(host)
            return@exit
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProOfferPopup(onDismiss: () -> Unit, onBuy: () -> Unit, onContinue: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val height = LocalConfiguration.current.screenHeightDp.dp
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = colors.background,
        contentColor = colors.onBackground,
        shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
        dragHandle = null
    ) {
        Column(
            Modifier.fillMaxWidth().heightIn(min = height * 0.5f, max = height * 0.9f)
                .verticalScroll(rememberScrollState()).padding(horizontal = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(14.dp))
            Box(Modifier.size(40.dp, 4.dp).background(colors.onSurface.copy(alpha = 0.2f), CircleShape))
            Spacer(Modifier.height(18.dp))
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterStart) { ProBadge() }
            Spacer(Modifier.height(14.dp))
            Text("Work faster. Enjoy zero ads.", Modifier.fillMaxWidth(),
                fontSize = 22.sp, lineHeight = 27.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(Modifier.height(5.dp))
            Text("Upgrade your everyday tools experience.", Modifier.fillMaxWidth(),
                fontSize = 14.sp, lineHeight = 19.sp, color = colors.onSurfaceVariant)
            Spacer(Modifier.height(16.dp))
            ProBenefits(compact = true)
            Spacer(Modifier.height(18.dp))
            val prices by BillingManager.getInstance(LocalContext.current).plans.collectAsState()
            if (prices.visible) Text("${prices.equivalent} • ${prices.yearly} billed yearly", fontWeight = FontWeight.Bold,
                color = colors.onSurface, fontSize = 14.sp)
            Spacer(Modifier.height(12.dp))
            ProAction(if (prices.saving > 0) "Explore PRO • Save ${prices.saving}%" else "Explore PRO", onBuy, "offer_buy_pro")
            TextButton(onClick = onContinue,
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("offer_continue_ads")) {
                Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(6.dp))
                Text("Continue with Ads", textAlign = TextAlign.Center,
                    fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
            }
            Spacer(Modifier.height(6.dp))
        }
    }
}
