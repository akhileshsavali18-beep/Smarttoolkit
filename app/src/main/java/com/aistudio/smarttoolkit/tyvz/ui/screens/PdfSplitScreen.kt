package com.aistudio.smarttoolkit.tyvz.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.documentfile.provider.DocumentFile
import com.aistudio.smarttoolkit.tyvz.ui.components.ToolHeaderActions
import com.aistudio.smarttoolkit.tyvz.utils.PdfEditUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PdfSplitScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val onToolFinished = com.aistudio.smarttoolkit.tyvz.ads.LocalToolFinished.current
    val scope = rememberCoroutineScope()
    var input by remember { mutableStateOf<Uri?>(null) }
    var count by remember { mutableStateOf(0) }
    var interval by remember { mutableStateOf("1") }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            input = null
            interval = "1"
            count = 0
            busy = true
            message = ""
            scope.launch {
                try {
                    count = withContext(Dispatchers.IO) { PdfEditUtils.pageCount(context, uri) }
                    input = uri
                } catch (e: Exception) { message = "Cannot open PDF. Check file access or password." }
                finally { busy = false }
            }
        }
    }
    val folderPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { folder ->
        val source = input
        val size = interval.toIntOrNull()
        if (folder != null && source != null && size != null && size in 1..count) {
            val pages = count
            busy = true
            message = ""
            scope.launch {
                var completed = 0
                try {
                    val savedFolder = withContext(Dispatchers.IO) {
                        val directory = requireNotNull(DocumentFile.fromTreeUri(context, folder))
                        val batch = requireNotNull(directory.createDirectory("APS_Split_" + java.util.UUID.randomUUID().toString().take(8)))
                        val folderName = batch.name ?: "the selected folder"
                        for (start in 1..pages step size) {
                            val end = minOf(start.toLong() + size - 1, pages.toLong()).toInt()
                            val file = requireNotNull(batch.createFile("application/pdf", "Pages_${start}_${end}.pdf"))
                            try { PdfEditUtils.extract(context, source, (start..end).toList(), file.uri) }
                            catch (e: Exception) { file.delete(); throw e }
                            completed++
                            withContext(Dispatchers.Main) { message = "Saved $completed of ${(pages - 1) / size + 1}" }
                        }
                        folderName
                    }
                    message = "Saved $completed PDF files in $savedFolder."
                    onToolFinished()
                } catch (e: Exception) { message = "Split stopped. $completed completed files were saved." }
                finally { busy = false }
            }
        }
    }
    val size = interval.toIntOrNull()
    val valid = size != null && size in 1..count
    Scaffold(topBar = {
        CenterAlignedTopAppBar(title = { com.aistudio.smarttoolkit.tyvz.ui.components.ToolHeaderTitle("PDF Splitter") }, navigationIcon = {
            IconButton(modifier = Modifier.size(48.dp), onClick = onBack, enabled = !busy) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
        }, actions = {
            ToolHeaderActions()
            IconButton(modifier = Modifier.size(48.dp), onClick = { input = null; count = 0; interval = "1"; message = "" }, enabled = !busy) { Icon(Icons.Default.Refresh, "Reset") }
        })
    }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding).imePadding().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)) {
            PdfSelectionCard("Select PDF", "Split a PDF into smaller documents by page count.", Icons.Default.ContentCut, if (input == null) "Select PDF" else "Change PDF", !busy) { picker.launch(arrayOf("application/pdf")) }
            if (input != null) {
            input?.let { PdfInputName(it) }
                Text("Total pages: $count")
                OutlinedTextField(value = interval, onValueChange = { message = ""; if (it.length <= 9 && it.all(Char::isDigit)) interval = it },
                    label = { Text("Pages per PDF") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    isError = !valid, supportingText = { if (!valid) Text("Enter a number from 1 to $count.") },
                singleLine = true, enabled = !busy, modifier = Modifier.fillMaxWidth())
                if (valid && size != null) Text("Output: ${(count - 1) / size + 1} PDF files")
                Button(onClick = { folderPicker.launch(null) }, enabled = !busy && valid, modifier = Modifier.fillMaxWidth()) { Text("Split & Save PDFs") }
            }
            if (busy) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            if (message.isNotBlank()) Text(message, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}
