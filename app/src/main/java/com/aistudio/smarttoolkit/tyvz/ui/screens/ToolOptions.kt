package com.aistudio.smarttoolkit.tyvz.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.aistudio.smarttoolkit.tyvz.ads.LocalToolFinished
import com.aistudio.smarttoolkit.tyvz.model.AppPreferencesManager
import com.aistudio.smarttoolkit.tyvz.ui.components.LocalToolScreen

@Composable
private fun ToolDialog(title: String, dismiss: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    val colors = MaterialTheme.colorScheme
    Dialog(onDismissRequest = dismiss) {
        Surface(shape = RoundedCornerShape(26.dp), color = colors.surface,
            border = BorderStroke(1.dp, colors.primary.copy(alpha = .32f))) {
            Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState())
                .background(Brush.verticalGradient(listOf(colors.primary.copy(alpha = .11f), colors.surface)))
                .padding(22.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text("APS TOOLS", style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold, color = colors.primary)
                Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                content()
            }
        }
    }
}

@Composable
internal fun ConfirmAction(title: String, detail: String, dismiss: () -> Unit,
    destructive: Boolean = true, accept: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val accent = if (destructive) colors.error else colors.primary
    ToolDialog(title, dismiss) {
        Surface(shape = RoundedCornerShape(16.dp), color = accent.copy(alpha = .09f)) {
            Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Icon(if (destructive) Icons.Default.Delete else Icons.Default.History, null, tint = accent)
                Text(detail, style = MaterialTheme.typography.bodyMedium, color = colors.onSurface)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(onClick = dismiss, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) { Text("No") }
            Button(onClick = { dismiss(); accept() }, modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = accent,
                    contentColor = if (destructive) colors.onError else colors.onPrimary)) { Text("Yes") }
        }
    }
}

@Composable
internal fun ChooseOption(title: String, options: List<String>, selected: String,
    dismiss: () -> Unit, select: (String) -> Unit) {
    val colors = MaterialTheme.colorScheme
    ToolDialog(title, dismiss) {
        options.forEach { option ->
            val active = option == selected
            Surface(onClick = { select(option); dismiss() }, shape = RoundedCornerShape(16.dp),
                color = if (active) colors.primary.copy(alpha = .12f) else colors.surface,
                border = BorderStroke(1.dp, if (active) colors.primary else colors.outlineVariant)) {
                Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (option == "Light" || option == "Dark") {
                        Icon(if (option == "Light") Icons.Default.Brightness7 else Icons.Default.Brightness4,
                            null, tint = colors.primary)
                        Spacer(Modifier.width(12.dp))
                    }
                    Text(option, Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
                    RadioButton(selected = active, onClick = null)
                }
            }
        }
    }
}

@Composable
internal fun ToolOption(label: String, value: String, choices: List<String>, select: (String) -> Unit) {
    var open by remember { mutableStateOf(false) }
    if (open) ChooseOption(label, choices, value, { open = false }, select)
    OutlinedButton(onClick = { open = true }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
        Text(label, Modifier.weight(1f))
        Text(value, fontWeight = FontWeight.Bold)
        Icon(Icons.Default.ArrowDropDown, null)
    }
}

internal val currencySymbols = linkedMapOf("INR" to "₹", "USD" to "$", "EUR" to "€",
    "GBP" to "£", "AED" to "AED ", "JPY" to "¥", "CAD" to "CA$", "AUD" to "A$")

@Composable
internal fun rememberToolOption(name: String, initial: String): MutableState<String> {
    val context = LocalContext.current
    val key = LocalToolScreen.current.name + "." + name
    val prefs = remember(context) { context.getSharedPreferences("tool_options", 0) }
    val state = remember(key) { mutableStateOf(prefs.getString(key, initial) ?: initial) }
    LaunchedEffect(key, state.value) { prefs.edit().putString(key, state.value).apply() }
    return state
}

// A keyboard Done action counts only when this screen has a valid result.
internal class ResultState { var ready = false }
internal val LocalResultState = staticCompositionLocalOf<ResultState?> { null }

// Calculators update on each keystroke. Only a deliberate completion is an ad break.
@Composable
internal fun ResultActions(summary: String) {
    if (summary.isBlank()) return
    val context = LocalContext.current
    val prefs = remember(context) { AppPreferencesManager.getInstance(context) }
    val enabled by prefs.historyEnabled.collectAsState()
    val screen = LocalToolScreen.current
    val finish = LocalToolFinished.current
    val result = LocalResultState.current
    DisposableEffect(result) {
        result?.ready = true
        onDispose { result?.ready = false }
    }
    val focus = androidx.compose.ui.platform.LocalFocusManager.current
    var saved by remember(summary) { mutableStateOf(false) }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        if (enabled) OutlinedButton(enabled = !saved, modifier = Modifier.weight(2f), onClick = {
            prefs.recordResult(screen.name, summary)
            saved = true
            focus.clearFocus()
            finish()
        }) { Text(if (saved) "Saved to history" else "Save to history") }
        Button(onClick = { focus.clearFocus(); finish()
            android.widget.Toast.makeText(context, "Result ready", android.widget.Toast.LENGTH_SHORT).show()
        }, modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp)) { Text("Done") }
    }
}
