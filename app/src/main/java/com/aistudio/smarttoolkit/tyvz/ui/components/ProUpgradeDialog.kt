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
import com.aistudio.smarttoolkit.tyvz.billing.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material.icons.filled.*
import androidx.compose.foundation.clickable
import androidx.compose.foundation.Canvas
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import com.aistudio.smarttoolkit.tyvz.ui.theme.toolAccents

private val Gold = Color(0xFFFFD364)
private val Navy = Color(0xFF0D2048)
private val Ocean = Brush.linearGradient(listOf(Color(0xFF174EBA), Color(0xFF10377C), Navy))

@Composable
internal fun ProBadge() {
    Row(Modifier.background(Ocean, CircleShape).padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Default.WorkspacePremium, null, Modifier.size(18.dp), tint = Gold)
        Spacer(Modifier.width(6.dp))
        Text("APS TOOLS ", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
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
    val benefits = if (compact) listOf(
        Triple(Icons.Default.Block, accents.blue, "100% ad-free experience"),
        Triple(Icons.Default.Bolt, accents.purple, "Compress or resize up to 50 photos"),
        Triple(Icons.Default.Layers, accents.teal, "All 51 tools without ads"),
        Triple(Icons.Default.WorkspacePremium, Gold, "No upgrade prompts between tools")
    ) else listOf(
        Triple(Icons.Default.Block, accents.blue, "Remove all ads"),
        Triple(Icons.Default.Bolt, accents.purple, "Image to PDF • More than 5 images"),
        Triple(Icons.Default.Photo, accents.teal, "Image Merger • Up to 8 images"),
        Triple(Icons.Default.PictureAsPdf, accents.purple, "PDF Merger • Up to 20 files"),
        Triple(Icons.Default.Layers, accents.blue, "Compress or resize up to 50 photos"),
        Triple(Icons.Default.CheckCircle, accents.teal, "No separate login required")
    )
    val columns = if (compact || LocalConfiguration.current.screenWidthDp < 360 ||
        LocalDensity.current.fontScale > 1.15f) 1 else 2
    Column(Modifier.fillMaxWidth().background(colors.primary.copy(alpha = 0.065f), RoundedCornerShape(18.dp))
        .padding(12.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
        benefits.chunked(columns).forEach { group ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                group.forEach { (icon, tint, title) ->
                    Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(28.dp).background(tint.copy(alpha = 0.12f), CircleShape),
                            contentAlignment = Alignment.Center) {
                            Icon(icon, null, Modifier.size(17.dp), tint = tint)
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(title, color = colors.onSurface, fontSize = 13.sp, lineHeight = 17.sp,
                            fontWeight = FontWeight.Medium)
                    }
                }
            }
        }
    }
}

@Composable
private fun ProPlanOption(prices: PlayPrices, annual: Boolean, selected: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val stacked = LocalDensity.current.fontScale > 1.25f || LocalConfiguration.current.screenWidthDp < 340
    val price = prices.label(annual)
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
                Text(if (annual) "Yearly" else "Monthly", fontWeight = FontWeight.Bold, color = colors.onBackground)
                if (stacked) Text(price, color = colors.onBackground, fontWeight = FontWeight.Bold)
                Text(if (annual && prices.visible) "${prices.equivalent} billed yearly" else if (annual) "Billed yearly" else "Billed monthly",
                    fontSize = 12.sp, lineHeight = 17.sp, color = colors.onSurfaceVariant)
                if (annual && prices.saving > 0) {
                    Spacer(Modifier.height(5.dp))
                    Text("BEST VALUE  •  SAVE ${prices.saving}%", color = Navy, fontWeight = FontWeight.Bold,
                        fontSize = 10.sp, lineHeight = 14.sp,
                        modifier = Modifier.background(Gold, RoundedCornerShape(6.dp))
                            .padding(horizontal = 6.dp, vertical = 3.dp))
                }
            }
            if (!stacked) Text(price, color = colors.onBackground, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
    }
}

internal fun openProUrl(context: android.content.Context, url: String) {
    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
        .onFailure { Toast.makeText(context, "Could not open this link.", Toast.LENGTH_SHORT).show() }
}

internal const val PLAY_MANAGE = "https://play.google.com/store/account/subscriptions?sku=aps_tools_pro&package=com.a28technologies.apstools"

@Composable
internal fun ProBanner(member: Membership, onOpen: () -> Unit) {
    val prices by BillingManager.getInstance(LocalContext.current).plans.collectAsState()
    val free = member.state == MemberState.FREE
    val active = member.active
    val now = rememberProClock()
    val days = member.daysLeft(now)
    val action = when {
        member.state == MemberState.GRACE || member.state == MemberState.HOLD -> "Fix payment"
        member.state == MemberState.PENDING -> "Check status"
        member.state == MemberState.EXPIRED || (days != null && days <= 7) -> "Renew PRO"
        active -> "Manage membership"
        else -> "Explore PRO"
    }
    Box(Modifier.fillMaxWidth().background(Ocean, RoundedCornerShape(22.dp))
        .clickable(onClick = onOpen).testTag("pro_banner")) {
        Canvas(Modifier.matchParentSize()) {
            val center = androidx.compose.ui.geometry.Offset(size.width * .93f, size.height * .15f)
            for (r in listOf(42f, 62f, 84f)) drawCircle(Color.White.copy(alpha = .06f),
                r.dp.toPx(), center, style = androidx.compose.ui.graphics.drawscope.Stroke(1.dp.toPx()))
        }
        Column(Modifier.fillMaxWidth().padding(horizontal = 17.dp, vertical = if (free) 16.dp else 12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.WorkspacePremium, null, Modifier.size(23.dp), tint = Gold)
                Spacer(Modifier.width(6.dp))
                Text("APS TOOLS PRO", color = Gold, fontSize = 13.sp, fontWeight = FontWeight.Black,
                    modifier = Modifier.weight(1f))
                if ((free && prices.saving > 0) || active) Text(if (free) "SAVE ${prices.saving}%" else "ACTIVE",
                    fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Navy,
                    modifier = Modifier.background(if (free) Gold else Color(0xFF80F1C3), CircleShape)
                        .padding(horizontal = 9.dp, vertical = 3.dp))
            }
            Spacer(Modifier.height(if (free) 10.dp else 5.dp))
            Text(member.headline(now), color = Color.White, fontWeight = FontWeight.ExtraBold,
                fontSize = if (free) 21.sp else 16.sp, lineHeight = 25.sp)
            if (free) {
                Text("Enjoy all your tools without interruptions.", color = Color(0xFFD7E6FF),
                    fontSize = 13.sp, lineHeight = 18.sp)
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(if (prices.visible) "From ${prices.equivalent}" else "Explore plans", color = Color.White, fontWeight = FontWeight.Bold,
                            fontSize = 14.sp, lineHeight = 18.sp)
                        if (prices.visible) Text("${prices.yearly} billed yearly", color = Color(0xFFD7E6FF), fontSize = 12.sp)
                    }
                    Text("$action →", fontWeight = FontWeight.Bold, color = Navy, fontSize = 13.sp,
                        modifier = Modifier.background(Gold, CircleShape).padding(horizontal = 12.dp, vertical = 10.dp))
                }
            } else {
                val detail = listOfNotNull(member.term, member.date?.let {
                    when {
                        member.state == MemberState.EXPIRED -> "Expired $it"
                        member.renews == true && member.state == MemberState.ACTIVE -> "Renews on $it"
                        active -> "Valid until $it"
                        else -> null
                    }
                }).joinToString(" • ")
                if (detail.isNotEmpty()) Text(detail, color = Color(0xFFD7E6FF), fontSize = 13.sp)
                Text("$action →", fontSize = 13.sp, color = Gold, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
internal fun rememberProClock(): Long {
    val now by produceState(System.currentTimeMillis()) {
        while (true) {
            kotlinx.coroutines.delay(60_000)
            value = System.currentTimeMillis()
        }
    }
    return now
}

@Composable
private fun ChangePlayPlan(member: Membership) {
    val context = LocalContext.current
    val billing = remember(context) { BillingManager.getInstance(context) }
    val prices by billing.plans.collectAsState()
    var reviewing by remember(member) { mutableStateOf(false) }
    val yearly = member.plan == BillingManager.BASE_PLAN_MONTHLY
    val target = if (yearly) "Yearly" else "Monthly"
    val ready = PlayVerifier.configured && prices.loaded
    TextButton(onClick = {
        reviewing = true
        if (!prices.loaded) billing.refreshSubscriptionEntitlement()
    }, modifier = Modifier.testTag("change_play_plan")) { Text("Change Plan") }
    if (reviewing) {
        AlertDialog(
            onDismissRequest = { reviewing = false },
            title = { Text("Switch to $target PRO?") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Current plan • ${member.term}")
                    if (ready) {
                        Text("$target • ${prices.label(yearly)}", fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary)
                        Text("Your PRO benefits stay the same. The new price applies at your next billing date. Review the dates and auto-renewal terms in Google Play before confirming.")
                    } else Text("Plan prices are unavailable. Refresh your plans in Google Play.")
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (ready) {
                        reviewing = false
                        (context as? android.app.Activity)?.let { billing.buy(it, yearly, prices, member) }
                    } else billing.refreshSubscriptionEntitlement()
                }) { Text(if (ready) "Review in Google Play" else "Refresh plans") }
            },
            dismissButton = { TextButton(onClick = { reviewing = false }) { Text("Cancel") } }
        )
    }
}

@Composable
internal fun MembershipDetails(member: Membership, manage: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    if (member.provider == REVIEW_PROVIDER) {
        Text("Reviewer PRO access • No purchase", color = colors.primary,
            modifier = Modifier.padding(vertical = 10.dp), fontWeight = FontWeight.SemiBold)
        return
    }
    val fields = listOfNotNull(
        "Status" to when (member.state) {
            MemberState.GRACE -> "Payment due • PRO active"
            MemberState.HOLD -> "On hold"
            else -> member.state.name.lowercase().replaceFirstChar { it.uppercase() }
        },
        member.term?.let { "Current plan" to it },
        member.price?.let { "Plan price" to it },
        member.date?.let { (if (member.renews == true && member.state == MemberState.ACTIVE) "Next renewal"
            else if (member.state == MemberState.EXPIRED) "Expired on" else "Valid until") to it },
        member.renews?.let { "Auto-renewal" to if (it) "ON" else "OFF" },
        member.provider?.let { "Payment via" to if (it == "google_play") "Google Play" else it }
    )
    Column(Modifier.fillMaxWidth().padding(vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        fields.forEach { (key, value) ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(key, color = colors.onSurfaceVariant, fontSize = 14.sp, modifier = Modifier.weight(1f))
                Text(value, fontWeight = FontWeight.Bold, fontSize = 14.sp, textAlign = TextAlign.End,
                    modifier = Modifier.weight(1.25f))
            }
        }
        if (member.state == MemberState.GRACE || member.state == MemberState.HOLD)
            Text("Update your payment method in Google Play.", color = colors.error)
        if (member.state == MemberState.PENDING) Text("Access starts after Google Play confirms payment.")
        if (member.provider == "Google Play" || member.provider == "google_play") {
            ProAction(if (member.renews == false) "Renew PRO" else "Manage Subscription", manage, "pro_manage")
            if (member.provider == "Google Play" && member.state == MemberState.ACTIVE &&
                member.renews == true && member.plan in listOf("monthly", "yearly")) {
                ChangePlayPlan(member)
            }
        }
    }
}

@Composable
fun ProUpgradeDialog(billingManager: BillingManager, onDismissRequest: () -> Unit) {
    val member by billingManager.membership.collectAsState()
    val context = LocalContext.current
    val colors = MaterialTheme.colorScheme
    var annual by rememberSaveable { mutableStateOf(true) }
    val prices by billingManager.plans.collectAsState()
    val checkout = PlayVerifier.configured && prices.loaded
    val available = member.state == MemberState.FREE || member.state == MemberState.EXPIRED
    val plan = if (annual) "Yearly" else "Monthly"
    val price = prices.label(annual)
    val short = LocalConfiguration.current.screenHeightDp < 590 || LocalDensity.current.fontScale > 1.25f
    val footer: @Composable () -> Unit = {
        Column(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally) {
            if (available) {
                ProAction(if (checkout) "Get $plan PRO • $price" else if (PlayVerifier.configured) "Refresh plans" else "Back to tools", {
                    if (!PlayVerifier.configured) onDismissRequest()
                    else if (!prices.loaded) billingManager.refreshSubscriptionEntitlement()
                    else (context as? android.app.Activity)?.let { billingManager.buy(it, annual, prices) }
                }, "buy_pro_button")
                Text("Auto-renews until cancelled. Cancel anytime in Google Play.",
                    fontSize = 12.sp, lineHeight = 16.sp, textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 6.dp), color = colors.onSurfaceVariant)
                Text(if (checkout) "Secure checkout via Google Play" else "Google Play checkout unavailable", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            } else ProAction("Back to tools", onDismissRequest, "pro_done")
            Row {
                TextButton(onClick = { openProUrl(context, "https://apstools.akhisave.online/terms.html") }) {
                    Text("Terms of Service", fontSize = 12.sp)
                }
                TextButton(onClick = { openProUrl(context, "https://apstools.akhisave.online/privacy-policy.html") }) {
                    Text("Privacy Policy", fontSize = 12.sp)
                }
            }
        }
    }
    Dialog(onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
        Surface(Modifier.fillMaxSize(), color = colors.background, contentColor = colors.onBackground) {
            Column(Modifier.fillMaxSize().safeDrawingPadding(), horizontalAlignment = Alignment.CenterHorizontally) {
                Row(Modifier.widthIn(max = 540.dp).fillMaxWidth().padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onDismissRequest, modifier = Modifier.testTag("close_pro_dialog")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                    Spacer(Modifier.weight(1f))
                    TextButton(onClick = { billingManager.restore() }) { Text("Restore Purchase") }
                }
                Column(Modifier.weight(1f).widthIn(max = 540.dp).fillMaxWidth()
                    .verticalScroll(rememberScrollState()).padding(horizontal = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(Modifier.size(90.dp).background(Brush.radialGradient(
                        listOf(Gold.copy(alpha = .52f), Color.Transparent))), contentAlignment = Alignment.Center) {
                        Box(Modifier.size(64.dp).background(Ocean, RoundedCornerShape(21.dp)),
                            contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.WorkspacePremium, null, Modifier.size(40.dp), tint = Gold)
                        }
                    }
                    Text(if (available) "Unlock APS TOOLS PRO" else "Your membership",
                        fontSize = 24.sp, lineHeight = 30.sp, fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center)
                    Text(if (available) "More productivity. Zero interruptions." else member.headline(rememberProClock()),
                        modifier = Modifier.padding(top = 4.dp, bottom = 14.dp), color = colors.onSurfaceVariant,
                        textAlign = TextAlign.Center, fontSize = 14.sp)
                    if (available) {
                        ProBenefits(compact = false)
                        Text("Choose your plan", modifier = Modifier.fillMaxWidth().padding(top = 16.dp, bottom = 9.dp),
                            fontSize = 17.sp, fontWeight = FontWeight.Bold)
                        Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            ProPlanOption(prices, false, !annual) { annual = false }
                            ProPlanOption(prices, true, annual) { annual = true }
                        }
                        if (prices.saving > 0) Text("Save ${prices.saving}% compared with 12 monthly payments.",
                            color = colors.onSurfaceVariant, fontSize = 12.sp, lineHeight = 17.sp,
                            textAlign = TextAlign.Center, modifier = Modifier.padding(vertical = 10.dp))
                    } else MembershipDetails(member) { openProUrl(context, PLAY_MANAGE) }
                    if (short) footer()
                }
                if (!short) {
                    HorizontalDivider()
                    Box(Modifier.widthIn(max = 540.dp)) { footer() }
                }
            }
        }
    }
}
