package com.aistudio.smarttoolkit.tyvz.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aistudio.smarttoolkit.tyvz.billing.BillingManager
import com.aistudio.smarttoolkit.tyvz.ui.components.ProUpgradeDialog

internal enum class BatchTool(val free: Int, val benefit: String) {
    Compression(1, "Compress up to 50 photos"),
    Resize(1, "Resize up to 50 photos"),
    ImagePdf(5, "More than 5 images per PDF"),
    Documents(3, "Merge up to 20 PDFs"),
    Images(3, "Merge up to 8 images")
}

internal class BatchAccess(val tool: BatchTool, val billing: BillingManager) {
    var showPlans by mutableStateOf(false)
    fun allow(count: Int): Boolean {
        if (count <= tool.free || billing.isPremium.value) return true
        showPlans = true
        return false
    }
}

@Composable
internal fun rememberBatch(tool: BatchTool): BatchAccess {
    val billing = BillingManager.getInstance(LocalContext.current.applicationContext)
    val access = remember(billing, tool) { BatchAccess(tool, billing) }
    if (access.showPlans) ProUpgradeDialog(billingManager = billing, onDismissRequest = { access.showPlans = false })
    return access
}

@Composable
internal fun BatchOffer(access: BatchAccess, busy: Boolean) {
    val active by access.billing.isPremium.collectAsState()
    if (active) return
    val colors = MaterialTheme.colorScheme
    Surface(shape = RoundedCornerShape(18.dp), color = colors.primary.copy(alpha = 0.09f)) {
        Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Column(Modifier.weight(1f)) {
                Text(if (access.tool.free == 1) "Single photo free" else "Free • Up to ${access.tool.free} per batch", style = MaterialTheme.typography.bodySmall,
                    color = colors.primary, fontWeight = FontWeight.Bold)
                Text(access.tool.benefit, style = MaterialTheme.typography.titleSmall)
            }
            Button(onClick = { access.showPlans = true }, enabled = !busy,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFD66A), contentColor = Color(0xFF302100)),
                contentPadding = PaddingValues(horizontal = 12.dp)) {
                Text("Unlock PRO", fontWeight = FontWeight.Bold)
            }
        }
    }
}
