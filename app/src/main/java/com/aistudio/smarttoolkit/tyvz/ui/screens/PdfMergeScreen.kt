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
import androidx.compose.material.icons.filled.MergeType
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.aistudio.smarttoolkit.tyvz.ui.components.ToolHeaderActions
import com.aistudio.smarttoolkit.tyvz.utils.PdfEditUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PdfMergeScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var inputs by remember { mutableStateOf<List<Uri>>(emptyList()) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
        if (uris.isNotEmpty()) {
            val combined = (inputs + uris).distinct()
            if (combined.size <= 20) { inputs = combined; message = "" }
            else message = "Select no more than 20 PDFs."
        }
    }
    val saver = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/pdf")) { output ->
        if (output != null && inputs.size >= 2) {
            val selected = inputs.toList()
            busy = true
            message = ""
            scope.launch {
                try {
                    withContext(Dispatchers.IO) { PdfEditUtils.merge(context, selected, output) }
                    message = "Merged PDF saved successfully."
                } catch (e: Exception) {
                    message = "Could not merge PDFs. Check file access, passwords and storage."
                } finally { busy = false }
            }
        }
    }
    Scaffold(topBar = {
        TopAppBar(title = { Text("PDF Merger", fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) }, navigationIcon = {
            IconButton(onClick = onBack, enabled = !busy) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
        }, actions = {
            ToolHeaderActions()
            IconButton(onClick = { inputs = emptyList(); message = "" }, enabled = !busy) { Icon(Icons.Default.Refresh, "Reset") }
        })
    }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            PdfSelectionCard("Select PDFs", "Combine 2–20 PDF files in the order shown.", Icons.Default.MergeType, "Select PDFs", !busy) { picker.launch(arrayOf("application/pdf")) }
            inputs.forEachIndexed { index, uri ->
                val name = remember(uri) {
                    runCatching {
                        context.contentResolver.query(uri, arrayOf(android.provider.OpenableColumns.DISPLAY_NAME), null, null, null)?.use {
                            if (it.moveToFirst()) it.getString(0) else null
                        }
                    }.getOrNull() ?: "PDF ${index + 1}"
                }
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp)) {
                        Text("${index + 1}. $name")
                        Row {
                            TextButton(enabled = !busy && index > 0, onClick = {
                                inputs = inputs.toMutableList().apply { add(index - 1, removeAt(index)) }
                            }) { Text("Up") }
                            TextButton(enabled = !busy && index < inputs.lastIndex, onClick = {
                                inputs = inputs.toMutableList().apply { add(index + 1, removeAt(index)) }
                            }) { Text("Down") }
                            TextButton(enabled = !busy, onClick = { inputs = inputs.filterNot { it == uri } }) { Text("Remove") }
                        }
                    }
                }
            }
            Button(onClick = { saver.launch("APS_Merged.pdf") }, enabled = !busy && inputs.size >= 2, modifier = Modifier.fillMaxWidth()) { Text("Merge & Save PDF") }
            if (busy) CircularProgressIndicator()
            if (message.isNotBlank()) Text(message)
        }
    }
}
