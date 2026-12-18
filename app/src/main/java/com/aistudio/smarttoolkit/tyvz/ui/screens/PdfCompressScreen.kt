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
import androidx.compose.material.icons.filled.Compress
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.aistudio.smarttoolkit.tyvz.ui.components.ToolHeaderActions
import com.aistudio.smarttoolkit.tyvz.utils.PdfEditUtils
import kotlinx.coroutines.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PdfCompressScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val onToolFinished = com.aistudio.smarttoolkit.tyvz.ads.LocalToolFinished.current
    val scope = rememberCoroutineScope()
    var input by remember { mutableStateOf<Uri?>(null) }
    var level by remember { mutableStateOf(1) }
    var busy by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf<Pair<Long, Long>?>(null) }
    var message by remember { mutableStateOf("") }
    var savedOutput by remember { mutableStateOf<Uri?>(null) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) {
        if (it != null) { input = it; result = null; savedOutput = null; message = "" }
    }
    val saver = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/pdf")) { output ->
        val source = input
        if (output != null && source != null) {
            val quality = listOf(0.85f, 0.65f, 0.40f)[level]
            val side = listOf(2400, 1600, 1000)[level]
            busy = true; result = null; savedOutput = null; message = ""
            scope.launch {
                try {
                    result = withContext(Dispatchers.IO) { PdfEditUtils.compress(context, source, output, quality, side) }
                    savedOutput = output
                    message = if (result?.first == result?.second) "No smaller version found. Original-quality copy saved." else "Compressed PDF saved."
                    onToolFinished()
                } catch (e: CancellationException) { throw e }
                catch (e: Exception) { message = "Compression failed. Check PDF access, password and available storage." }
                finally { busy = false }
            }
        }
    }
    Scaffold(topBar = {
        CenterAlignedTopAppBar(title = { com.aistudio.smarttoolkit.tyvz.ui.components.ToolHeaderTitle("PDF Compressor") }, navigationIcon = {
            IconButton(modifier = Modifier.size(48.dp), onClick = onBack, enabled = !busy) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
        }, actions = {
            ToolHeaderActions()
            IconButton(modifier = Modifier.size(48.dp), onClick = { input = null; level = 1; result = null; savedOutput = null; message = "" }, enabled = !busy) { Icon(Icons.Default.Refresh, "Reset") }
        })
    }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding).imePadding().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            PdfSelectionCard("Select PDF", "Reduce PDF size by optimizing embedded images. Text is not rasterized.", Icons.Default.Compress, if (input == null) "Select PDF" else "Change PDF", !busy) { picker.launch(arrayOf("application/pdf")) }
            if (input != null) {
            input?.let { PdfInputName(it) }
                    Text("Compression level")
                listOf("Low — higher image quality", "Medium — balanced", "High — smaller images").forEachIndexed { index, label ->
                    Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                        RadioButton(selected = level == index, onClick = { level = index; result = null; savedOutput = null; message = "" }, enabled = !busy)
                        Text(label)
                    }
                }
                Button(onClick = { saver.launch("APS_Compressed.pdf") }, enabled = !busy, modifier = Modifier.fillMaxWidth()) { Text("Compress & Save PDF") }
            }
            if (busy) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            result?.let { (before, after) ->
                Text("Original: " + android.text.format.Formatter.formatFileSize(context, before))
                Text("Saved: " + android.text.format.Formatter.formatFileSize(context, after))
                Text("Reduction: " + (if (before > 0) ((before - after).toDouble() / before * 100).toInt() else 0) + "%")
            }
            if (message.isNotBlank()) Text(message, color = MaterialTheme.colorScheme.onSurface)
            if (!busy) savedOutput?.let { ShareSavedPdf(it) }
        }
    }
}
