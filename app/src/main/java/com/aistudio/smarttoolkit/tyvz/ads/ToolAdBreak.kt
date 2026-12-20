package com.aistudio.smarttoolkit.tyvz.ads

import com.aistudio.smarttoolkit.tyvz.config.RemoteSettings
import android.app.Activity
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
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
    var lastOfferAt by rememberSaveable { mutableStateOf<Long?>(null) }
    var offerPending by remember { mutableStateOf(false) }
    var showProDialog by rememberSaveable { mutableStateOf(false) }
    var continueWithAd by remember { mutableStateOf(false) }
    var manualAd by remember { mutableStateOf(false) }
    val consumeOffer: () -> Unit = {
        offerPending = false
        AdManager.previewOffer = false
    }
    val billingEligible by billingManager.adsEligible.collectAsState()
    val eligible = RemoteSettings.state.collectAsState().value.fullScreenAds && billingEligible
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
                if ((manualAd && AdManager.available) || AdManager.canOffer(host)) {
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
    // Only a completed task can request a break. Never queue
    // an ad to appear later over a dashboard the user is already interacting with.
    return exit@{
        if (host == null || !host.hasWindowFocus() || !canPrompt ||
            offerPending || continueWithAd || AdManager.busy || AdManager.previewOffer) return@exit
        if (!AdManager.canOffer(host)) {
            AdManager.preload(host)
            return@exit
        }
        val now = android.os.SystemClock.elapsedRealtime()
        if (lastOfferAt?.let { now - it in 0L until 60_000L } == true) return@exit
        val visits = prefs.getInt("completed_breaks", 0) + 1
        prefs.edit().putInt("completed_breaks", visits % 4).apply()
        if (visits >= 4) {
            lastOfferAt = now
            offerPending = true
        } else {
            AdManager.presentInterstitial(host)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProOfferPopup(onDismiss: () -> Unit, onBuy: () -> Unit, onContinue: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val height = LocalConfiguration.current.screenHeightDp.dp
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(
        dismissOnBackPress = true, dismissOnClickOutside = false, usePlatformDefaultWidth = false
    )) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
            Box(Modifier.matchParentSize().clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null, onClickLabel = "Dismiss offer", onClick = onDismiss
            ))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = colors.background,
                contentColor = colors.onBackground,
                shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)
            ) {
                Column(
                    Modifier.fillMaxWidth().heightIn(min = height * 0.5f, max = height * 0.9f)
                        .verticalScroll(rememberScrollState()).padding(horizontal = 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    val dismiss by rememberUpdatedState(onDismiss)
                    Box(Modifier.fillMaxWidth().height(36.dp).pointerInput(Unit) {
                        var distance = 0f
                        detectVerticalDragGestures(
                            onDragStart = { distance = 0f },
                            onDragEnd = { if (distance > 24.dp.toPx()) dismiss() }
                        ) { change, dy -> change.consume(); distance += dy }
                    }, contentAlignment = Alignment.Center) {
                        Box(Modifier.size(40.dp, 4.dp).background(colors.onSurface.copy(alpha = 0.2f), CircleShape))
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically) {
                        ProBadge()
                        TextButton(onClick = onDismiss, modifier = Modifier.testTag("offer_close")) {
                            Text("Close")
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Text("Work faster. Enjoy zero ads.", Modifier.fillMaxWidth(),
                        fontSize = 22.sp, lineHeight = 27.sp, fontWeight = FontWeight.ExtraBold)
                    Spacer(Modifier.height(5.dp))
                    Text("Choose PRO for larger batches and ad-free tools. Watching an ad won’t unlock PRO.", Modifier.fillMaxWidth(),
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
                        Text("Watch an ad", textAlign = TextAlign.Center,
                            fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                    }
                    Spacer(Modifier.height(6.dp))
                }
            }
        }
    }
}
