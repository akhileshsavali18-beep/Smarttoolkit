package com.aistudio.smarttoolkit.tyvz.ui.screens

import android.text.format.DateFormat
import android.text.format.DateUtils
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aistudio.smarttoolkit.tyvz.model.AppPreferencesManager
import com.aistudio.smarttoolkit.tyvz.model.AppScreen
import com.aistudio.smarttoolkit.tyvz.model.ToolHistoryEntry
import com.aistudio.smarttoolkit.tyvz.ui.components.copyToClipboard
import java.util.Date

@Composable
internal fun ActivitySearch(query: String, hint: String, change: (String) -> Unit) {
    OutlinedTextField(value = query, onValueChange = change, singleLine = true,
        modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(28.dp),
        placeholder = { Text(hint, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        leadingIcon = { Icon(Icons.Default.Search, null, tint = MaterialTheme.colorScheme.primary) },
        trailingIcon = {
            if (query.isNotEmpty()) IconButton(onClick = { change("") }) {
                Icon(Icons.Default.Clear, "Clear search")
            }
        })
}

@Composable
private fun ActivityTile(onClick: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    val colors = MaterialTheme.colorScheme
    Card(onClick = onClick, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth(),
        border = BorderStroke(1.dp, colors.primary.copy(alpha = .7f)),
        colors = CardDefaults.cardColors(containerColor = colors.surface)) {
        Column(Modifier.fillMaxWidth().padding(start = 12.dp, top = 10.dp, end = 6.dp, bottom = 10.dp)) {
            content()
        }
    }
}

@Composable
private fun ToolStamp(tool: ToolDefinition, time: Long?, action: @Composable () -> Unit) {
    val context = LocalContext.current
    val colors = MaterialTheme.colorScheme
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(38.dp).background(tool.backgroundColor, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center) {
            Icon(tool.icon, null, Modifier.size(23.dp), tint = tool.accentColor)
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(tool.title, fontWeight = FontWeight.Bold, fontSize = 15.sp, lineHeight = 19.sp, color = colors.onSurface)
            if (time != null && time > 0L) {
                val date = Date(time)
                val day = if (DateUtils.isToday(time)) "Today" else DateFormat.getMediumDateFormat(context).format(date)
                Text(day + "  ·  " + DateFormat.getTimeFormat(context).format(date),
                    color = colors.onSurfaceVariant, fontSize = 11.sp, lineHeight = 16.sp)
            }
        }
        action()
    }
}

@Composable
internal fun RecentToolsPage(tools: List<ToolDefinition>, times: Map<String, Long>,
    favourites: Set<String>, toggle: (String) -> Unit, open: (AppScreen) -> Unit,
    onBack: () -> Unit, onClear: () -> Unit) {
    var query by rememberSaveable { mutableStateOf("") }
    var confirm by remember { mutableStateOf(false) }
    val state = rememberSaveable(query, saver = LazyListState.Saver) { LazyListState() }
    val matches = tools.filter { it.title.contains(query.trim(), true) || it.description.contains(query.trim(), true) }
    val colors = MaterialTheme.colorScheme
    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack, modifier = Modifier.background(colors.primary.copy(alpha = .09f), CircleShape)) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back to Home", tint = colors.primary)
            }
            Column(Modifier.weight(1f).padding(horizontal = 10.dp)) {
                Text("Recently Used", fontSize = 20.sp, lineHeight = 24.sp, fontWeight = FontWeight.Bold)
                Text(if (tools.size == 1) "1 tool" else "${tools.size} tools", style = MaterialTheme.typography.labelMedium,
                    color = colors.onSurfaceVariant)
            }
            IconButton(onClick = { confirm = true }, enabled = tools.isNotEmpty()) {
                Icon(Icons.Default.DeleteSweep, "Clear recently used")
            }
        }
        ActivitySearch(query, "Search recent tools") { query = it }
        LazyColumn(Modifier.weight(1f), state = state, verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(vertical = 14.dp)) {
            if (matches.isEmpty()) item {
                Text(if (query.isBlank()) "Tools you open will appear here." else "No matching tools.",
                    color = colors.onSurfaceVariant)
            }
            // Keep the current scroll position when a reopened tool moves to the front.
            items(matches) { tool ->
                ActivityTile({ open(tool.screen) }) {
                    ToolStamp(tool, times[tool.screen.name]) {
                        ToolFavouriteButton(tool, tool.screen.name in favourites) { toggle(tool.screen.name) }
                    }
                    Text(tool.description, Modifier.padding(start = 48.dp, end = 8.dp, top = 3.dp),
                        color = colors.onSurfaceVariant, fontSize = 12.sp, lineHeight = 16.sp,
                        maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
    if (confirm) ConfirmAction("Clear recently used?", "Your saved results and favourites will stay.", { confirm = false }, accept = onClear)
}

// Prefer the answer over the report heading and input values. Never modify stored or copied text.
private fun resultPreview(entry: ToolHistoryEntry): String {
    val prefix = when (entry.screen) {
        "AGE_CALCULATOR" -> "Age:"
        "LOAN_EMI_CALCULATOR" -> "Monthly EMI:"
        "DISCOUNT_CALCULATOR" -> "Final Payable Price:"
        "SPLIT_BILL" -> "Amount Per Person:"
        "GST_CALCULATOR" -> "Total Amount:"
        "PROFIT_LOSS_CALCULATOR" -> "Result:"
        "FUEL_COST_PLANNER" -> "Total Cost:"
        "CGPA_PERCENTAGE_CALCULATOR" -> "Percentage:"
        else -> null
    }
    if (prefix != null) entry.result.lineSequence().map { it.trim() }
        .firstOrNull { it.startsWith(prefix, ignoreCase = true) }?.let { return it }
    return entry.result.trim().lineSequence().map { it.trim() }.filter { it.isNotEmpty() }.take(2).joinToString("  ·  ")
}

@Composable
internal fun ToolHistoryTab(tools: List<ToolDefinition>, preferences: AppPreferencesManager, onOpen: (AppScreen) -> Unit) {
    val context = LocalContext.current
    val colors = MaterialTheme.colorScheme
    val history by preferences.history.collectAsState()
    val enabled by preferences.historyEnabled.collectAsState()
    var query by rememberSaveable { mutableStateOf("") }
    var pendingId by remember { mutableStateOf<String?>(null) }
    var expandedId by rememberSaveable(query) { mutableStateOf<String?>(null) }
    pendingId?.let { id ->
        ConfirmAction("Delete this result?", "Only this saved result will be removed from your device. This cannot be undone.",
            { pendingId = null }) { preferences.deleteHistory(id) }
    }
    val entries = history.filter { it.result.isNotBlank() }.mapNotNull { entry ->
        tools.firstOrNull { it.screen.name == entry.screen }?.let { entry to it }
    }.filter { it.second.title.contains(query.trim(), true) || it.first.result.contains(query.trim(), true) }
    val listState = rememberAnchoredListState(listOf("history_header") + entries.map { it.first.id }, query)
    LazyColumn(state = listState, modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item(key = "history_header") {
            Row(Modifier.fillMaxWidth().padding(bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f).padding(end = 8.dp)) {
                    Text("Save tool results", fontWeight = FontWeight.Bold)
                    Text("Show save buttons for results and scans.", fontSize = 12.sp,
                        lineHeight = 16.sp, color = colors.onSurfaceVariant)
                }
                Switch(checked = enabled, onCheckedChange = { preferences.setHistoryEnabled(it) })
            }
            ActivitySearch(query, "Search history") { query = it }
        }
        if (entries.isEmpty()) item {
            Text(if (query.isBlank()) "No saved results yet." else "No matching results.", color = colors.onSurfaceVariant)
        }
        items(entries, key = { it.first.id }) { (entry, tool) ->
            val expanded = expandedId == entry.id
            val toggle = { expandedId = if (expanded) null else entry.id }
            ActivityTile(toggle) {
                ToolStamp(tool, entry.time) {
                    IconButton(onClick = { pendingId = entry.id }) {
                        Icon(Icons.Outlined.DeleteOutline, "Delete saved result", tint = colors.onSurfaceVariant,
                            modifier = Modifier.size(21.dp))
                    }
                }
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { copyToClipboard(context, "Result", entry.result) }, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Default.ContentCopy, "Copy full result", tint = colors.primary, modifier = Modifier.size(18.dp))
                    }
                    if (!expanded) {
                        Text(remember(entry.result) { resultPreview(entry) }, Modifier.weight(1f), fontSize = 13.sp,
                            lineHeight = 17.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    } else {
                        TextButton(onClick = { onOpen(tool.screen) }, modifier = Modifier.weight(1f)) { Text("Open tool") }
                    }
                    IconButton(onClick = toggle) {
                        Icon(if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            if (expanded) "Collapse result" else "Show full result", tint = colors.primary)
                    }
                }
                if (expanded) {
                    HorizontalDivider(color = colors.outlineVariant)
                    SelectionContainer {
                        Text(entry.result, Modifier.padding(top = 10.dp, end = 8.dp), fontSize = 13.sp,
                            lineHeight = 18.sp, color = colors.onSurface)
                    }
                }
            }
        }
    }
}
