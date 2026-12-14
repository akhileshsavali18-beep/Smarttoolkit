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
import androidx.compose.material.icons.filled.BrandingWatermark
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
fun PdfWatermarkScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var input by remember { mutableStateOf<Uri?>(null) }
    var label by remember { mutableStateOf("CONFIDENTIAL") }
    var size by remember { mutableStateOf(48f) }
    var opacity by remember { mutableStateOf(0.3f) }
    var angle by remember { mutableStateOf(45f) }
    var colorIndex by remember { mutableStateOf(0) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    val colors = listOf(android.graphics.Color.GRAY, android.graphics.Color.RED, android.graphics.Color.BLUE, android.graphics.Color.BLACK)
    val valid = label.isNotBlank() && label.all { it.code in 32..126 }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) {
        if (it != null) { input = it; message = "" }
    }
    val saver = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/pdf")) { output ->
        val source = input
        if (output != null && source != null && valid) {
            val words = label.trim()
            val fontSize = size
            val alpha = opacity
            val rotation = angle
            val color = colors[colorIndex]
            busy = true; message = ""
            scope.launch {
                try {
                    withContext(Dispatchers.IO) { PdfEditUtils.watermark(context, source, output, words, fontSize, alpha, rotation, color) }
                    message = "Watermarked PDF saved."
                } catch (e: CancellationException) { throw e }
                catch (e: Exception) { message = "Could not add watermark. Check PDF access, password and storage." }
                finally { busy = false }
            }
        }
    }
    Scaffold(topBar = {
        TopAppBar(title = { Text("PDF Watermark", fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) }, navigationIcon = {
            IconButton(onClick = onBack, enabled = !busy) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
        }, actions = {
            ToolHeaderActions()
            IconButton(onClick = { input = null; label = "CONFIDENTIAL"; size = 48f; opacity = 0.3f; angle = 45f; colorIndex = 0; message = "" }, enabled = !busy) { Icon(Icons.Default.Refresh, "Reset") }
        })
    }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            PdfSelectionCard("Select PDF", "Add a centered text watermark to every PDF page offline.", Icons.Default.BrandingWatermark, "Select PDF", !busy) { picker.launch(arrayOf("application/pdf")) }
            if (input != null) {
                Text("PDF selected")
                OutlinedTextField(value = label, onValueChange = { if (it.length <= 100) label = it }, label = { Text("Watermark text") },
                    supportingText = { Text("English letters, numbers and standard punctuation only.") }, isError = !valid, enabled = !busy, singleLine = true, modifier = Modifier.fillMaxWidth())
                Text("Font size: ${size.toInt()}")
                Slider(value = size, onValueChange = { size = it }, valueRange = 12f..100f, enabled = !busy)
                Text("Opacity: ${(opacity * 100).toInt()}%")
                Slider(value = opacity, onValueChange = { opacity = it }, valueRange = 0.1f..1f, enabled = !busy)
                Text("Direction")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(0f, 45f, -45f, 90f).forEach { a ->
                        FilterChip(selected = angle == a, onClick = { angle = a }, label = { Text("${a.toInt()}°") }, enabled = !busy)
                    }
                }
                Text("Color")
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf("Gray", "Red", "Blue", "Black").forEachIndexed { index, name ->
                        FilterChip(selected = colorIndex == index, onClick = { colorIndex = index }, label = { Text(name) }, enabled = !busy)
                    }
                }
                Button(onClick = { saver.launch("APS_Watermarked.pdf") }, enabled = !busy && valid, modifier = Modifier.fillMaxWidth()) { Text("Add Watermark & Save") }
            }
            if (busy) CircularProgressIndicator()
            if (message.isNotBlank()) Text(message)
        }
    }
}
