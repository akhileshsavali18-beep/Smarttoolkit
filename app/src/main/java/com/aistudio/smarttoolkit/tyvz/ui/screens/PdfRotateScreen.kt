package com.aistudio.smarttoolkit.tyvz.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RotateRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.aistudio.smarttoolkit.tyvz.ui.components.ToolHeaderActions
import com.aistudio.smarttoolkit.tyvz.utils.PdfEditUtils
import kotlinx.coroutines.*

private fun parseRotatePages(value: String, count: Int): List<Int>? {
    if (count <= 0 || value.isBlank()) return null
    val result = linkedSetOf<Int>()
    for (part in value.split(",")) {
        val bounds = part.trim().split("-")
        if (bounds.size !in 1..2) return null
        val first = bounds.first().trim().toIntOrNull() ?: return null
        val last = bounds.last().trim().toIntOrNull() ?: return null
        if (first !in 1..count || last !in first..count) return null
        for (number in first..last) result.add(number)
    }
    return result.toList()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PdfRotateScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var input by remember { mutableStateOf<Uri?>(null) }
    var count by remember { mutableStateOf(0) }
    var selection by remember { mutableStateOf("") }
    var degrees by remember { mutableStateOf(90) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    val pages = remember(selection, count) { parseRotatePages(selection, count) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            input = null; count = 0; selection = ""; busy = true; message = ""
            scope.launch {
                try {
                    count = withContext(Dispatchers.IO) { PdfEditUtils.pageCount(context, uri) }
                    input = uri
                } catch (e: CancellationException) { throw e }
                catch (e: Exception) { message = "Cannot open PDF. Check file access or password." }
                finally { busy = false }
            }
        }
    }
    val saver = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/pdf")) { output ->
        val source = input
        val chosen = pages
        val angle = degrees
        if (output != null && source != null && !chosen.isNullOrEmpty()) {
            busy = true; message = ""
            scope.launch {
                try {
                    withContext(Dispatchers.IO) { PdfEditUtils.rotate(context, source, output, chosen, angle) }
                    message = "Rotated ${chosen.size} pages and saved PDF."
                } catch (e: CancellationException) { throw e }
                catch (e: Exception) { message = "Rotation failed. Check file access and storage." }
                finally { busy = false }
            }
        }
    }
    Scaffold(topBar = {
        TopAppBar(title = { Text("PDF Rotate", fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) }, navigationIcon = {
            IconButton(onClick = onBack, enabled = !busy) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
        }, actions = {
            ToolHeaderActions()
            IconButton(onClick = { input = null; count = 0; selection = ""; degrees = 90; message = "" }, enabled = !busy) { Icon(Icons.Default.Refresh, "Reset") }
        })
    }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            PdfSelectionCard("Select PDF", "Rotate selected PDF pages clockwise without rasterizing text.", Icons.Default.RotateRight, "Select PDF", !busy) { picker.launch(arrayOf("application/pdf")) }
            if (input != null) {
                Text("Total pages: $count")
                OutlinedTextField(value = selection, onValueChange = { if (it.length <= 2000) selection = it },
                    label = { Text("Pages or ranges") }, placeholder = { Text("1, 3, 5-8") },
                    supportingText = { Text("Use commas and hyphens. Selected pages are rotated; document order is unchanged.") },
                    isError = selection.isNotBlank() && pages == null, enabled = !busy, modifier = Modifier.fillMaxWidth())
                TextButton(onClick = { selection = "1-$count" }, enabled = !busy) { Text("Select all pages") }
                if (pages != null) Text("Selected pages: ${pages.size}")
                Text("Clockwise rotation")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(90, 180, 270).forEach { angle ->
                        FilterChip(selected = degrees == angle, onClick = { degrees = angle }, label = { Text("$angle°") }, enabled = !busy)
                    }
                }
                Button(onClick = { saver.launch("APS_Rotated.pdf") }, enabled = !busy && !pages.isNullOrEmpty(), modifier = Modifier.fillMaxWidth()) { Text("Rotate & Save PDF") }
            }
            if (busy) CircularProgressIndicator()
            if (message.isNotBlank()) Text(message)
        }
    }
}
