package com.aistudio.smarttoolkit.tyvz.ui.screens

import android.net.Uri
import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Image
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
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ensureActive

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PdfToImageScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var input by remember { mutableStateOf<Uri?>(null) }
    var count by remember { mutableStateOf(0) }
    var allPages by remember { mutableStateOf(true) }
    var page by remember { mutableStateOf("1") }
    var png by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            input = null; count = 0; busy = true; message = ""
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
    val folderPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { folder ->
        val source = input
        val selected = page.toIntOrNull()
        if (folder != null && source != null && count > 0 && (allPages || (selected != null && selected in 1..count))) {
            val pages = if (allPages) 1..count else requireNotNull(selected).let { it..it }
            val format = if (png) Bitmap.CompressFormat.PNG else Bitmap.CompressFormat.JPEG
            val mime = if (png) "image/png" else "image/jpeg"
            val extension = if (png) "png" else "jpg"
            busy = true; message = ""
            scope.launch {
                var completed = 0
                try {
                    withContext(Dispatchers.IO) {
                        val directory = requireNotNull(DocumentFile.fromTreeUri(context, folder))
                        val batch = requireNotNull(directory.createDirectory("APS_PDF_Images_" + java.util.UUID.randomUUID().toString().take(8)))
                        for (number in pages) {
                            kotlinx.coroutines.currentCoroutineContext().ensureActive()
                            val bitmap = PdfEditUtils.renderPage(context, source, number)
                            try {
                                val file = requireNotNull(batch.createFile(mime, "Page_$number.$extension"))
                                try {
                                    requireNotNull(context.contentResolver.openOutputStream(file.uri, "wt")).use {
                                        check(bitmap.compress(format, 92, it))
                                    }
                                } catch (e: Exception) { file.delete(); throw e }
                                completed++
                            } finally { bitmap.recycle() }
                        }
                    }
                    message = "Saved $completed images in a new APS_PDF_Images folder."
                } catch (e: CancellationException) { throw e }
                catch (e: Exception) { message = "Conversion stopped. $completed completed images were saved." }
                finally { busy = false }
            }
        }
    }
    val selected = page.toIntOrNull()
    val valid = count > 0 && (allPages || (selected != null && selected in 1..count))
    Scaffold(topBar = {
        TopAppBar(title = { Text("PDF to Image", fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) }, navigationIcon = {
            IconButton(onClick = onBack, enabled = !busy) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
        }, actions = {
            ToolHeaderActions()
            IconButton(onClick = { input = null; count = 0; page = "1"; allPages = true; png = false; message = "" }, enabled = !busy) { Icon(Icons.Default.Refresh, "Reset") }
        })
    }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            PdfSelectionCard("Select PDF", "Convert PDF pages to JPG or PNG images offline.", Icons.Default.Image, "Select PDF", !busy) { picker.launch(arrayOf("application/pdf")) }
            if (input != null) {
                Text("Total pages: $count")
                Row { FilterChip(selected = allPages, onClick = { allPages = true }, label = { Text("All pages") }, enabled = !busy)
                    Spacer(Modifier.width(8.dp))
                    FilterChip(selected = !allPages, onClick = { allPages = false }, label = { Text("Single page") }, enabled = !busy) }
                if (!allPages) OutlinedTextField(value = page, onValueChange = { if (it.length <= 9 && it.all(Char::isDigit)) page = it },
                    label = { Text("Page number") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true, enabled = !busy, modifier = Modifier.fillMaxWidth())
                Row { FilterChip(selected = !png, onClick = { png = false }, label = { Text("JPG") }, enabled = !busy)
                    Spacer(Modifier.width(8.dp))
                    FilterChip(selected = png, onClick = { png = true }, label = { Text("PNG") }, enabled = !busy) }
                if (valid) Text("Output: ${if (allPages) count else 1} image(s)")
                Button(onClick = { folderPicker.launch(null) }, enabled = !busy && valid, modifier = Modifier.fillMaxWidth()) { Text("Convert & Save Images") }
            }
            if (busy) CircularProgressIndicator()
            if (message.isNotBlank()) Text(message)
        }
    }
}
