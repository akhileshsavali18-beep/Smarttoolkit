package com.aistudio.smarttoolkit.tyvz.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aistudio.smarttoolkit.tyvz.model.AppPreferencesManager
import com.aistudio.smarttoolkit.tyvz.model.AppScreen
import com.aistudio.smarttoolkit.tyvz.ui.components.ToolHeaderActions

private val scanSources = setOf(AppScreen.QR_CODE_TOOL.name, AppScreen.QR_IMAGE_SCANNER.name, AppScreen.BARCODE_SCANNER.name)

@Composable
internal fun SaveScanResult(value: String, source: AppScreen) {
    val context = LocalContext.current
    val prefs = remember(context) { AppPreferencesManager.getInstance(context) }
    val enabled by prefs.historyEnabled.collectAsState()
    var confirm by remember(value) { mutableStateOf(false) }
    var saved by remember(value) { mutableStateOf(false) }
    if (enabled && value.isNotBlank()) {
        OutlinedButton(onClick = { confirm = true }, enabled = !saved, modifier = Modifier.fillMaxWidth()) { Text(if (saved) "Saved to history" else "Save to Scan History") }
    }
    if (enabled && confirm) AlertDialog(onDismissRequest = { confirm = false }, title = { Text("Save scan locally?") }, text = { Text("The full scan content may contain passwords or personal information. Save only if you want to keep it on this device.") }, confirmButton = { TextButton(onClick = { prefs.recordResult(source.name, value); saved = true; confirm = false }) { Text("Save") } }, dismissButton = { TextButton(onClick = { confirm = false }) { Text("Cancel") } })
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScanHistoryScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val prefs = remember(context) { AppPreferencesManager.getInstance(context) }
    val history by prefs.history.collectAsState()
    val historyEnabled by prefs.historyEnabled.collectAsState()
    var query by remember { mutableStateOf("") }
    var clear by remember { mutableStateOf(false) }
    val scans = history.filter { it.screen in scanSources && it.result.isNotBlank() }
    val matches = scans.filter { it.result.contains(query.trim(), ignoreCase = true) }
    Scaffold(topBar = {
        CenterAlignedTopAppBar(title = { com.aistudio.smarttoolkit.tyvz.ui.components.ToolHeaderTitle("Scan History") }, navigationIcon = { IconButton(modifier = Modifier.size(48.dp), onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") } }, actions = { ToolHeaderActions(); IconButton(modifier = Modifier.size(48.dp), onClick = { clear = true }, enabled = scans.isNotEmpty()) { Icon(Icons.Default.Delete, "Clear scans") } })
    }) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding).imePadding(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item { OutlinedTextField(value = query, onValueChange = { query = it }, label = { Text("Search scans") }, modifier = Modifier.fillMaxWidth(), singleLine = true) }
            if (scans.isEmpty()) item { Text(if (historyEnabled) "No saved scans. Choose Save to Scan History after scanning." else "Scan history is turned off.") }
            else if (matches.isEmpty()) item { Text("No matching scans.") }
            items(matches, key = { it.id }) { entry ->
                Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(if (entry.screen == AppScreen.BARCODE_SCANNER.name) "Barcode" else "QR Code", fontWeight = FontWeight.Bold)
                        Text(android.text.format.DateFormat.format("dd MMM yyyy, HH:mm", entry.time).toString(), style = MaterialTheme.typography.bodySmall)
                        androidx.compose.foundation.text.selection.SelectionContainer { Text(entry.result) }
                        Row { TextButton(onClick = { com.aistudio.smarttoolkit.tyvz.ui.components.copyToClipboard(context, "Scan result", entry.result) }) { Text("Copy") }; TextButton(onClick = { prefs.deleteHistory(entry.id) }) { Text("Delete") } }
                    }
                }
            }
        }
    }
    if (clear) AlertDialog(onDismissRequest = { clear = false }, title = { Text("Clear all saved scans?") }, text = { Text("All saved scans will be deleted, including scans outside this search. Other history will be kept.") }, confirmButton = { TextButton(onClick = { scans.forEach { prefs.deleteHistory(it.id) }; clear = false }) { Text("Clear") } }, dismissButton = { TextButton(onClick = { clear = false }) { Text("Cancel") } })
}
