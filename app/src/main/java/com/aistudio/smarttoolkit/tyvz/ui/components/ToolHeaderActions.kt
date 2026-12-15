package com.aistudio.smarttoolkit.tyvz.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.aistudio.smarttoolkit.tyvz.MainActivity
import com.aistudio.smarttoolkit.tyvz.billing.BillingManager
import com.aistudio.smarttoolkit.tyvz.model.AppScreen
import com.aistudio.smarttoolkit.tyvz.model.AppPreferencesManager

val LocalToolScreen = staticCompositionLocalOf { AppScreen.DASHBOARD }

@Composable
fun ToolHeaderActions(inactiveTint: Color = MaterialTheme.colorScheme.onSurface) {
    val screen = LocalToolScreen.current
    val context = LocalContext.current
    val prefs = remember(context) { AppPreferencesManager.getInstance(context) }
    val favourites by prefs.favoriteTools.collectAsState()
    var showPro by remember { mutableStateOf(false) }
    Button(onClick = { showPro = true }, modifier = Modifier.widthIn(min = 48.dp), contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFD66B), contentColor = Color(0xFF422800))) {
        Text("PRO", fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, maxLines = 1, softWrap = false, style = MaterialTheme.typography.labelMedium)
    }
    if (screen != AppScreen.DASHBOARD && screen != AppScreen.SPLASH) {
        val selected = screen.name in favourites
        IconButton(onClick = { prefs.toggleFavorite(screen.name) }, modifier = Modifier.size(48.dp)) {
            Icon(if (selected) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                modifier = Modifier.size(22.dp),
                contentDescription = if (selected) "Remove favourite" else "Add favourite",
                tint = if (selected) Color(0xFFE53955) else inactiveTint)
        }
    }
    if (showPro) {
        val activity = context as? MainActivity
        val billingManager = remember(context) { BillingManager.getInstance(context) }
        ProUpgradeDialog(
            billingManager = billingManager,
            onStartIntroPayment = { activity?.startIntroPayment() },
            onStartSubscriptionPayment = { plan -> activity?.startSubscriptionPayment(plan) },
            onDismissRequest = { showPro = false }
        )
    }
}

@Composable
fun ToolHeaderTitle(title: String) {
    // Keep the two lines within the small app bar when font scaling is enabled.
    val largeText = androidx.compose.ui.platform.LocalDensity.current.fontScale > 1.25f
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        maxLines = if (largeText) 1 else 2,
        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ToolResetHeader(
    title: String,
    busy: Boolean,
    onBack: () -> Unit,
    onReset: () -> Unit,
    backLabel: String,
    resetLabel: String
) {
    CenterAlignedTopAppBar(
        title = { ToolHeaderTitle(title) },
        navigationIcon = {
            IconButton(onClick = onBack, enabled = !busy, modifier = Modifier.size(48.dp)) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = backLabel)
            }
        },
        actions = {
            ToolHeaderActions()
            IconButton(onClick = onReset, enabled = !busy, modifier = Modifier.size(48.dp)) {
                Icon(Icons.Default.Refresh, contentDescription = resetLabel)
            }
        }
    )
}
