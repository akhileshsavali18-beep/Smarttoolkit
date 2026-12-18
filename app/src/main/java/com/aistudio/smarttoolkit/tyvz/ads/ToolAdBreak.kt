package com.aistudio.smarttoolkit.tyvz.ads

import android.app.Activity
import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.ui.Alignment
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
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
        ProOfferPopup(
            onDismiss = consumeOffer,
            onBuy = { consumeOffer(); showProDialog = true },
            onContinue = { consumeOffer(); continueWithAd = true }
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

@Composable
private fun ProOfferPopup(onDismiss: () -> Unit, onBuy: () -> Unit, onContinue: () -> Unit) {
    val gold = Color(0xFFFFD675)
    val ink = Color(0xFF101931)
    val buttonShape = RoundedCornerShape(16.dp)
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(dismissOnClickOutside = false, usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)
                .widthIn(max = 384.dp).fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            color = ink,
            contentColor = Color.White,
            border = BorderStroke(1.dp, Brush.linearGradient(
                listOf(gold, Color(0xFF536182), Color(0xFFAA8038))
            )),
            shadowElevation = 12.dp
        ) {
            Column(
                modifier = Modifier.background(Brush.verticalGradient(
                    listOf(Color(0xFF193B74), Color(0xFF101F40), ink)
                )).verticalScroll(rememberScrollState()).padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                ProMedallion(gold)
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("APS TOOLS", color = Color.White, fontSize = 13.sp,
                        letterSpacing = 1.6.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.width(7.dp))
                    Text("PRO", color = ink, fontSize = 11.sp, lineHeight = 15.sp,
                        fontWeight = FontWeight.Black, letterSpacing = 0.7.sp,
                        modifier = Modifier.background(gold, RoundedCornerShape(6.dp))
                            .padding(horizontal = 7.dp, vertical = 2.dp))
                }
                Spacer(Modifier.height(12.dp))
                Text("Go ad-free", fontSize = 28.sp, lineHeight = 34.sp, color = Color.White,
                    fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                Spacer(Modifier.height(6.dp))
                Text("Remove banners and full-screen ads across all your tools.",
                    color = Color(0xFFCDD9F0), fontSize = 14.sp, lineHeight = 21.sp,
                    textAlign = TextAlign.Center, modifier = Modifier.padding(horizontal = 4.dp))
                Spacer(Modifier.height(22.dp))
                Button(
                    onClick = onBuy,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
                        .background(Brush.horizontalGradient(listOf(Color(0xFFFFE398),
                            Color(0xFFFFB732))), buttonShape).testTag("offer_buy_pro"),
                    shape = buttonShape,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent, contentColor = ink),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp)
                ) {
                    Text("Buy PRO", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.width(10.dp))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, null, Modifier.size(19.dp))
                }
                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = onContinue,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp).testTag("offer_continue_ads"),
                    shape = buttonShape,
                    border = BorderStroke(1.dp, Color(0xFF708CB8)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = Color(0xFF192D50), contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp)
                ) {
                    Icon(Icons.Default.PlayArrow, null, Modifier.size(20.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Continue with Ads", fontSize = 15.sp, fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center)
                }
            }
        }
    }
}

@Composable
private fun ProMedallion(gold: Color) {
    Box(Modifier.fillMaxWidth().height(94.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.matchParentSize()) {
            drawCircle(Brush.radialGradient(listOf(gold.copy(alpha = 0.26f), Color.Transparent),
                center = center, radius = 64.dp.toPx()), radius = 64.dp.toPx())
            fun glint(dx: Float, dy: Float, radius: Float) {
                val x = center.x + dx.dp.toPx()
                val y = center.y + dy.dp.toPx()
                val r = radius.dp.toPx()
                drawPath(Path().apply {
                    moveTo(x, y - r)
                    lineTo(x + r * 0.22f, y - r * 0.22f)
                    lineTo(x + r * 0.78f, y)
                    lineTo(x + r * 0.22f, y + r * 0.22f)
                    lineTo(x, y + r)
                    lineTo(x - r * 0.22f, y + r * 0.22f)
                    lineTo(x - r * 0.78f, y)
                    lineTo(x - r * 0.22f, y - r * 0.22f)
                    close()
                }, gold)
            }
            glint(-59f, -11f, 7f)
            glint(57f, 12f, 5f)
            glint(47f, -24f, 4f)
            drawCircle(gold, 1.6.dp.toPx(), center + Offset((-49).dp.toPx(), 19.dp.toPx()))
        }
        Box(Modifier.size(78.dp).background(gold.copy(alpha = 0.15f), CircleShape),
            contentAlignment = Alignment.Center) {
            Box(Modifier.size(66.dp).background(Brush.linearGradient(listOf(
                Color(0xFFFFF1B7), gold, Color(0xFFFFA721)
            )), CircleShape), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.WorkspacePremium, null, tint = Color(0xFF172746),
                    modifier = Modifier.size(40.dp))
            }
        }
    }
}
