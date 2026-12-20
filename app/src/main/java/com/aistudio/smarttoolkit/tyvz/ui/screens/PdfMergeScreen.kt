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

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PdfMergeScreen(onBack: () -> Unit) {
    val visit = LocalVisit.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var inputs by remember { mutableStateOf<List<Uri>>(emptyList()) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    var savedOutput by remember { mutableStateOf<Uri?>(null) }
    val access = rememberBatch(BatchTool.Documents)
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
        if (uris.isNotEmpty()) {
            val combined = (inputs + uris).distinct()
            if (combined.size <= 20 && !access.allow(combined.size)) return@rememberLauncherForActivityResult
            if (combined.size <= 20) { inputs = combined; savedOutput = null; message = "" }
            else message = "Select no more than 20 PDFs."
        }
    }
    val saver = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/pdf")) { output ->
        if (output != null && inputs.size >= 2 && access.allow(inputs.size)) {
            val selected = inputs.toList()
            busy = true
            savedOutput = null; message = ""
            scope.launch {
                try {
                    withContext(Dispatchers.IO) { PdfEditUtils.merge(context, selected, output) }
                    savedOutput = output
                    visit.saved()
                    message = "Merged PDF saved successfully."
                } catch (e: Exception) {
                    message = "Could not merge PDFs. Check file access, passwords and storage."
                } finally { busy = false }
            }
        }
    }
    Scaffold(topBar = {
        CenterAlignedTopAppBar(title = { com.aistudio.smarttoolkit.tyvz.ui.components.ToolHeaderTitle("PDF Merger") }, navigationIcon = {
            IconButton(modifier = Modifier.size(48.dp), onClick = onBack, enabled = !busy) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
        }, actions = {
            ToolHeaderActions()
            IconButton(modifier = Modifier.size(48.dp), onClick = { inputs = emptyList(); savedOutput = null; message = "" }, enabled = !busy) { Icon(Icons.Default.Refresh, "Reset") }
        })
    }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding).imePadding().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)) {
            BatchOffer(access, busy)
            PdfSelectionCard("Select PDFs", "Combine PDFs in the order shown.", Icons.Default.MergeType, if (inputs.isEmpty()) "Select PDFs" else "Add PDFs", !busy && inputs.size < 20) { picker.launch(arrayOf("application/pdf")) }
            if (inputs.size == 1) Text("Add at least one more PDF.")
            inputs.forEachIndexed { index, uri ->
                Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                    Column(Modifier.padding(12.dp)) {
                        PdfInputName(uri, "${index + 1}. ")
                        FlowRow(Modifier.fillMaxWidth()) {
                            TextButton(enabled = !busy && index > 0, onClick = {
                                savedOutput = null; message = ""
                                inputs = inputs.toMutableList().apply { add(index - 1, removeAt(index)) }
                            }) { Text("Up") }
                            TextButton(enabled = !busy && index < inputs.lastIndex, onClick = {
                                savedOutput = null; message = ""
                                inputs = inputs.toMutableList().apply { add(index + 1, removeAt(index)) }
                            }) { Text("Down") }
                            TextButton(enabled = !busy, onClick = { savedOutput = null; message = ""; inputs = inputs.filterNot { it == uri } }) { Text("Remove") }
                        }
                    }
                }
            }
            Button(onClick = { if (access.allow(inputs.size)) saver.launch("APS_Merged.pdf") }, enabled = !busy && inputs.size >= 2, modifier = Modifier.fillMaxWidth()) { Text("Merge & Save PDF") }
            if (busy) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            if (message.isNotBlank()) Text(message, color = MaterialTheme.colorScheme.onSurface)
            if (!busy) savedOutput?.let { ShareSavedPdf(it) }
        }
    }
}
