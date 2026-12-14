package com.aistudio.smarttoolkit.tyvz.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.aistudio.smarttoolkit.tyvz.model.AppScreen
import com.aistudio.smarttoolkit.tyvz.model.AppPreferencesManager

val LocalToolScreen = staticCompositionLocalOf { AppScreen.DASHBOARD }

@Composable
fun ToolHeaderActions() {
    val screen = LocalToolScreen.current
    val context = LocalContext.current
    val prefs = remember(context) { AppPreferencesManager.getInstance(context) }
    val favourites by prefs.favoriteTools.collectAsState()
    var showPro by remember { mutableStateOf(false) }
    Button(onClick = { showPro = true }, contentPadding = PaddingValues(horizontal = 8.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFD66B), contentColor = Color(0xFF422800))) {
        Text("PRO", fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
    }
    if (screen != AppScreen.DASHBOARD && screen != AppScreen.SPLASH) {
        val selected = screen.name in favourites
        IconButton(onClick = { prefs.toggleFavorite(screen.name) }, modifier = Modifier.size(40.dp)) {
            Icon(if (selected) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                contentDescription = if (selected) "Remove favourite" else "Add favourite",
                tint = if (selected) Color(0xFFE53955) else MaterialTheme.colorScheme.onSurface)
        }
    }
    if (showPro) {
        AlertDialog(onDismissRequest = { showPro = false }, title = { Text("APS TOOLS PRO") },
            text = { Text("Ad-free experience and PRO tools. Subscriptions will be available after Google Play Billing setup.") },
            confirmButton = { TextButton(onClick = { showPro = false }) { Text("OK") } })
    }
}
