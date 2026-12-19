package com.aistudio.smarttoolkit.tyvz.ui.components

import android.content.Context
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aistudio.smarttoolkit.tyvz.BuildConfig
import com.aistudio.smarttoolkit.tyvz.billing.*

internal enum class ProNotice(val title: String, val body: String, val action: String) {
    FIRST("Welcome to APS TOOLS PRO!", "Your membership is active. All ads are off.", "Start exploring"),
    BACK("Welcome back to PRO!", "Your ad-free experience is back.", "Continue"),
    RENEWED("PRO membership renewed", "Your ad-free experience continues.", "Continue"),
    SOON("PRO expires in 3 days", "Renew to keep using your tools without ads.", "Renew PRO"),
    LAST("PRO expires within 24 hours", "Renew to keep using your tools without ads.", "Renew PRO"),
    EXPIRED("Your PRO membership has expired", "Renew to enjoy APS Tools without ads again.", "Renew PRO")
}

@Composable
private fun NoticeDialog(notice: ProNotice, member: Membership, close: () -> Unit, action: () -> Unit) {
    val celebrate = notice == ProNotice.FIRST || notice == ProNotice.BACK
    val progress = remember(notice) { Animatable(0f) }
    val haptic = LocalHapticFeedback.current
    if (celebrate) LaunchedEffect(notice) {
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        progress.animateTo(1f, tween(1400))
    }
    AlertDialog(onDismissRequest = close, icon = { ProBadge() }, title = { Text(notice.title) },
        text = {
            Column {
                if (celebrate) Canvas(Modifier.fillMaxWidth().height(34.dp)) {
                    val t = progress.value
                    repeat(32) { i ->
                        val x = ((i * 37) % 101) / 100f
                        val y = (t * t * 1.4f - (i % 7) * .07f)
                        if (y in 0f..1f) drawCircle(if (i % 3 == 0) Color(0xFF438AFD) else Color(0xFFFFBB27),
                            (1 + i % 3).dp.toPx(), Offset(x * size.width, y * size.height))
                    }
                }
                Text(notice.body)
                if (member.active) {
                    member.term?.let { Text("$it membership", fontWeight = FontWeight.Bold) }
                    member.date?.let { Text(if (member.renews == true) "Renews on $it" else "Valid until $it") }
                }
            }
        },
        confirmButton = { TextButton(onClick = action) { Text(notice.action) } },
        dismissButton = {
            if (!celebrate) TextButton(onClick = close) {
                Text(if (notice == ProNotice.EXPIRED) "Continue Free" else "Later")
            }
        })
}

@Composable
internal fun MembershipReminders(member: Membership, open: () -> Unit) {
    val context = LocalContext.current
    val now = rememberProClock()
    val until = member.until ?: return
    val days = member.daysLeft(now)
    val notice = when {
        member.state == MemberState.EXPIRED -> ProNotice.EXPIRED
        days == 1 -> ProNotice.LAST
        days == 3 -> ProNotice.SOON
        else -> return
    }
    val prefs = remember(context) { context.getSharedPreferences("aps_pro_notices", Context.MODE_PRIVATE) }
    var visible by remember(until, notice) { mutableStateOf(prefs.getLong(notice.name, 0L) != until) }
    if (!visible) return
    val close = {
        prefs.edit().putLong(notice.name, until).apply()
        visible = false
    }
    if (notice == ProNotice.SOON) {
        LaunchedEffect(until) {
            android.widget.Toast.makeText(context, notice.title, android.widget.Toast.LENGTH_LONG).show()
            close()
        }
    } else NoticeDialog(notice, member, close) { close(); open() }
}

// Local display samples only. Never mutate the account, entitlement or advertising state.
@Composable
internal fun MembershipPreview() {
    if (!BuildConfig.DEBUG) return
    var showing by rememberSaveable { mutableStateOf(false) }
    var selection by rememberSaveable { mutableIntStateOf(0) }
    var notice by remember { mutableStateOf<ProNotice?>(null) }
    OutlinedButton(onClick = { showing = true }, modifier = Modifier.fillMaxWidth()) {
        Text("Preview PRO membership states")
    }
    if (!showing) return
    val samples = remember {
        fun date(days: Int) = System.currentTimeMillis() + days * 86400000L
        val yearly = Membership(MemberState.ACTIVE, "yearly", date(365), true, "Google Play", ProPrices.YEARLY)
        listOf(
            "Yearly" to yearly,
            "Monthly" to yearly.copy(plan = "monthly", until = date(30), price = ProPrices.MONTHLY),
            "7 days" to yearly.copy(renews = false, until = date(7)),
            "3 days" to yearly.copy(renews = false, until = date(3)),
            "Last day" to yearly.copy(renews = false, until = date(1)),
            "Expired" to Membership(MemberState.EXPIRED, "yearly", date(-1), false),
            "Pending" to Membership(MemberState.PENDING),
            "Grace" to yearly.copy(state = MemberState.GRACE, until = date(2)),
            "On hold" to Membership(MemberState.HOLD, provider = "Google Play")
        )
    }
    val sample = samples[selection].second
    val context = LocalContext.current
    val previewOnly = { android.widget.Toast.makeText(context, "Preview only • No changes made", android.widget.Toast.LENGTH_SHORT).show() }
    AlertDialog(onDismissRequest = { showing = false }, title = { Text("PRO preview • Sample data") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween) {
                    TextButton(onClick = { selection = (selection + samples.lastIndex) % samples.size }) { Text("Prev") }
                    Text(samples[selection].first, fontWeight = FontWeight.Bold)
                    TextButton(onClick = { selection = (selection + 1) % samples.size }) { Text("Next") }
                }
                ProBanner(sample, previewOnly)
                MembershipDetails(sample, previewOnly)
                val options = when (selection) {
                    0, 1 -> listOf(ProNotice.FIRST, ProNotice.BACK, ProNotice.RENEWED)
                    3 -> listOf(ProNotice.SOON)
                    4 -> listOf(ProNotice.LAST)
                    5 -> listOf(ProNotice.EXPIRED)
                    else -> emptyList()
                }
                options.forEach { item ->
                    TextButton(onClick = {
                        if (item == ProNotice.RENEWED || item == ProNotice.SOON)
                            android.widget.Toast.makeText(context, "Preview • " + item.title, android.widget.Toast.LENGTH_SHORT).show()
                        else notice = item
                    }) { Text(item.title) }
                }
            }
        }, confirmButton = { TextButton(onClick = { showing = false }) { Text("Close preview") } })
    notice?.let { NoticeDialog(it, sample, { notice = null }) { notice = null } }
}

@Composable
internal fun PlayFeedback(manager: BillingManager) {
    val context = LocalContext.current
    val status by manager.billingStatusMessage.collectAsState()
    val event by manager.celebration.collectAsState()
    val member by manager.membership.collectAsState()
    LaunchedEffect(status) {
        status?.let {
            android.widget.Toast.makeText(context, it, android.widget.Toast.LENGTH_LONG).show()
            manager.clearStatusMessage()
        }
    }
    if (event != null && member.active) {
        val close = { manager.celebration.value = null }
        NoticeDialog(if (event == "first") ProNotice.FIRST else ProNotice.BACK, member, close, close)
    }
}
