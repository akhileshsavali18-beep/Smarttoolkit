package com.aistudio.smarttoolkit.tyvz.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.aistudio.smarttoolkit.tyvz.BuildConfig
import com.aistudio.smarttoolkit.tyvz.billing.BillingManager
import com.aistudio.smarttoolkit.tyvz.billing.RazorpayPaymentApi
import com.aistudio.smarttoolkit.tyvz.ui.theme.toolAccents

private val Gold = Color(0xFFFFD364)
private val Navy = Color(0xFF0D2048)
private val Ocean = Brush.linearGradient(listOf(Color(0xFF1A499D), Navy))

@Composable
internal fun ProBadge() {
    Row(Modifier.background(Ocean, CircleShape).padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Default.WorkspacePremium, null, Modifier.size(18.dp), tint = Gold)
        Spacer(Modifier.width(6.dp))
        Text("APS Tools ", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        Text("PRO", color = Gold, fontSize = 13.sp, fontWeight = FontWeight.Black)
    }
}

@Composable
internal fun ProAction(label: String, onClick: () -> Unit, tag: String) {
    val shape = RoundedCornerShape(16.dp)
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp).background(Ocean, shape).testTag(tag),
        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent, contentColor = Color.White),
        shape = shape, border = BorderStroke(1.dp, Color(0xFF4474BA)),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Icon(Icons.Default.Star, null, Modifier.size(20.dp), tint = Gold)
        Spacer(Modifier.width(8.dp))
        Text(label, textAlign = TextAlign.Center, fontSize = 16.sp, lineHeight = 21.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
internal fun ProBenefits(compact: Boolean) {
    val colors = MaterialTheme.colorScheme
    val accents = colors.toolAccents
    val benefits = listOf(
        Triple(Icons.Default.Block, accents.blue, "No banner ads"),
        Triple(Icons.Default.Layers, accents.purple, "No full-screen ads"),
        Triple(Icons.Default.CheckCircle, accents.teal, "No upgrade prompts between tools")
    )
    Column(Modifier.fillMaxWidth().background(colors.primary.copy(alpha = 0.06f), RoundedCornerShape(18.dp))
        .padding(if (compact) 12.dp else 16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
        benefits.forEach { (icon, tint, title) ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(if (compact) 26.dp else 32.dp)
                    .background(tint.copy(alpha = 0.11f), CircleShape), contentAlignment = Alignment.Center) {
                    Icon(icon, null, Modifier.size(17.dp), tint = tint)
                }
                Spacer(Modifier.width(11.dp))
                Text(title, color = colors.onBackground, fontSize = 14.sp, lineHeight = 18.sp,
                    fontWeight = FontWeight.Medium)
            }
        }
    }
}

@Composable
private fun ProPlanOption(annual: Boolean, selected: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val stacked = LocalDensity.current.fontScale > 1.25f || LocalConfiguration.current.screenWidthDp < 340
    val price = if (annual) "₹799 / year" else "₹99 / month"
    Surface(
        modifier = Modifier.fillMaxWidth().testTag(if (annual) "plan_yearly" else "plan_monthly"),
        shape = RoundedCornerShape(18.dp),
        color = if (selected) colors.primary.copy(alpha = 0.07f) else colors.background,
        border = BorderStroke(if (selected) 2.dp else 1.dp,
            if (selected) colors.primary else colors.onSurface.copy(alpha = 0.17f))
    ) {
        Row(Modifier.fillMaxWidth().selectable(selected, role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 15.dp), verticalAlignment = Alignment.CenterVertically) {
            RadioButton(selected = selected, onClick = null)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(if (annual) "Annual" else "Monthly", fontWeight = FontWeight.Bold, color = colors.onBackground)
                if (stacked) Text(price, color = colors.onBackground, fontWeight = FontWeight.Bold)
                Text(if (annual) "₹66.58 per month" else "One month of PRO",
                    fontSize = 12.sp, lineHeight = 17.sp, color = colors.onSurfaceVariant)
                if (annual) {
                    Spacer(Modifier.height(5.dp))
                    Text("SAVE ₹389 / YEAR", color = Navy, fontWeight = FontWeight.Bold,
                        fontSize = 10.sp, lineHeight = 14.sp,
                        modifier = Modifier.background(Gold, RoundedCornerShape(6.dp))
                            .padding(horizontal = 6.dp, vertical = 3.dp))
                }
            }
            if (!stacked) Text(price, color = colors.onBackground, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun ProUpgradeDialog(
    billingManager: BillingManager,
    onStartIntroPayment: () -> Unit,
    onStartSubscriptionPayment: (String) -> Unit,
    onDismissRequest: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val premium by billingManager.isPremium.collectAsState()
    val billingMessage by billingManager.billingStatusMessage.collectAsState()
    val preview = BuildConfig.PAYMENT_API_BASE_URL.isBlank()
    var status by remember { mutableStateOf<RazorpayPaymentApi.SubscriptionStatus?>(null) }
    var checked by remember { mutableStateOf(false) }
    var attempt by remember { mutableIntStateOf(0) }
    var annual by rememberSaveable { mutableStateOf(true) }
    var review by rememberSaveable { mutableStateOf(false) }
    var restoreInfo by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(attempt, premium) {
        if (!preview && !premium) {
            checked = false
            status = runCatching { RazorpayPaymentApi.getSubscriptionStatus() }.getOrNull()
            checked = true
        }
    }
    val intro = status?.let { !it.hasSubscription && !it.introExpired } == true
    val active = premium
    val existing = status?.let { it.hasSubscription && !it.introExpired } == true
    val price = if (annual) "₹799 / year" else "₹99 / month"
    val plan = if (annual) "Annual" else "Monthly"
    val shortScreen = LocalConfiguration.current.screenHeightDp < 540 || LocalDensity.current.fontScale > 1.45f
    val footer: @Composable () -> Unit = {
        Column(Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally) {
            when {
                active -> ProAction("Back to tools", onDismissRequest, "pro_done")
                preview -> {
                    if (review) {
                        Text(if (annual) "Annual PRO · ₹799 for 12 months" else "Monthly PRO · ₹99 for one month",
                            fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                        Text("Plan preview only. Checkout is not enabled and you won’t be charged.",
                            color = colors.onSurfaceVariant, fontSize = 13.sp, lineHeight = 18.sp,
                            textAlign = TextAlign.Center, modifier = Modifier.padding(vertical = 8.dp))
                        ProAction("Back to plans", { review = false }, "pro_back_to_plans")
                    } else {
                        ProAction("Review $plan PRO · $price", { review = true }, "buy_pro_button")
                        Text("Preview only · Purchases are unavailable", fontSize = 12.sp,
                            color = colors.onSurfaceVariant, textAlign = TextAlign.Center,
                            modifier = Modifier.padding(top = 6.dp))
                    }
                }
                !checked -> Text("Checking your subscription…")
                status == null -> {
                    Text("Could not verify your plan.", color = colors.error)
                    TextButton(onClick = { attempt++ }) { Text("Try again") }
                }
                existing -> Text("Your current plan is on file. Check your account for access.", textAlign = TextAlign.Center)
                intro -> {
                    ProAction("Start 30 days for ₹9", onStartIntroPayment, "buy_pro_button")
                    Text("One introductory payment. No automatic renewal.", fontSize = 12.sp,
                        textAlign = TextAlign.Center, color = colors.onSurfaceVariant)
                }
                else -> ProAction("Get $plan PRO · $price", {
                    onStartSubscriptionPayment(if (annual) "yearly" else "monthly")
                }, "buy_pro_button")
            }
        }
    }

    Dialog(onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
        Surface(Modifier.fillMaxSize(), color = colors.background, contentColor = colors.onBackground) {
            Column(Modifier.fillMaxSize().safeDrawingPadding(), horizontalAlignment = Alignment.CenterHorizontally) {
                Row(Modifier.widthIn(max = 540.dp).fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onDismissRequest, modifier = Modifier.testTag("close_pro_dialog")) {
                        Box(Modifier.size(38.dp).background(colors.onSurface.copy(alpha = 0.07f), CircleShape),
                            contentAlignment = Alignment.Center) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", Modifier.size(22.dp))
                        }
                    }
                    Spacer(Modifier.weight(1f))
                    TextButton(onClick = { restoreInfo = !restoreInfo }) { Text("Restore Purchase") }
                }
                    if (restoreInfo) {
                        Text("Purchase restoration will be available when Google Play Billing is enabled.",
                            textAlign = TextAlign.Center, color = colors.onSurfaceVariant,
                            modifier = Modifier.widthIn(max = 540.dp).padding(horizontal = 18.dp, vertical = 6.dp))
                    }
                Column(Modifier.weight(1f).widthIn(max = 540.dp).fillMaxWidth()
                    .verticalScroll(rememberScrollState()).padding(horizontal = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(Modifier.size(100.dp).background(Brush.radialGradient(
                        listOf(Gold.copy(alpha = 0.42f), Color.Transparent))), contentAlignment = Alignment.Center) {
                        Box(Modifier.size(74.dp).background(Ocean, RoundedCornerShape(23.dp)),
                            contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.WorkspacePremium, null, Modifier.size(44.dp), tint = Gold)
                        }
                    }
                    Text("APS Tools PRO", fontSize = 28.sp, lineHeight = 34.sp, fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center)
                    Text(if (active) "Your PRO plan is active" else "All your tools, without ad breaks.",
                        modifier = Modifier.padding(top = 5.dp, bottom = 18.dp), color = colors.onSurfaceVariant,
                        textAlign = TextAlign.Center, fontSize = 15.sp)
                    ProBenefits(compact = false)
                    if (!active) {
                        Text(if (intro) "Plans after your first 30 days" else "Choose your plan",
                            modifier = Modifier.fillMaxWidth().padding(top = 20.dp, bottom = 10.dp),
                            fontSize = 17.sp, fontWeight = FontWeight.Bold)
                        Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            ProPlanOption(false, !annual) { annual = false; review = false }
                            ProPlanOption(true, annual) { annual = true; review = false }
                        }
                        Text("Annual savings compared with 12 monthly payments.",
                            color = colors.onSurfaceVariant, fontSize = 12.sp, lineHeight = 17.sp,
                            textAlign = TextAlign.Center, modifier = Modifier.padding(vertical = 12.dp))
                    }
                    if (!preview && !billingMessage.isNullOrBlank()) {
                        Text(billingMessage.orEmpty(), color = colors.error, textAlign = TextAlign.Center)
                    }
                    if (shortScreen) footer()
                }
                if (!shortScreen) {
                    HorizontalDivider(color = colors.onSurface.copy(alpha = 0.1f))
                    Box(Modifier.widthIn(max = 540.dp).fillMaxWidth().padding(horizontal = 18.dp)) { footer() }
                }
            }
        }
    }
}
