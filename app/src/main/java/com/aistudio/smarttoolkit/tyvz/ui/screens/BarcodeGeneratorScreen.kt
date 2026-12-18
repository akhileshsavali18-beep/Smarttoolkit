package com.aistudio.smarttoolkit.tyvz.ui.screens

import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aistudio.smarttoolkit.tyvz.ui.components.ToolHeaderActions
import com.google.zxing.BarcodeFormat
import com.google.zxing.MultiFormatWriter
import kotlinx.coroutines.*

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun BarcodeGeneratorScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val onToolFinished = com.aistudio.smarttoolkit.tyvz.ads.LocalToolFinished.current
    val scope = rememberCoroutineScope()
    val formats = listOf(BarcodeFormat.CODE_128, BarcodeFormat.CODE_39, BarcodeFormat.EAN_13, BarcodeFormat.EAN_8, BarcodeFormat.UPC_A)
    var format by remember { mutableStateOf(formats.first()) }
    var value by remember { mutableStateOf("") }
    var bitmap by remember { mutableStateOf<Bitmap?>(null) }
    var error by remember { mutableStateOf("") }
    var savedPng by remember { mutableStateOf<android.net.Uri?>(null) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    val save = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("image/png")) { uri: Uri? ->
        val image = bitmap
        if (uri != null && image != null) {
            busy = true
            scope.launch {
                try {
                    withContext(Dispatchers.IO) {
                        requireNotNull(context.contentResolver.openOutputStream(uri, "wt")).use { check(image.compress(Bitmap.CompressFormat.PNG, 100, it)) }
                    }
                    savedPng = uri
                    message = "Barcode saved."
                    onToolFinished()
                } catch (e: CancellationException) { throw e }
                catch (e: Exception) { message = "Unable to save barcode." }
                finally { busy = false }
            }
        }
    }
    LaunchedEffect(value, format) {
        bitmap = null; savedPng = null; error = ""; message = ""
        if (value.isNotBlank()) {
            delay(250)
            try {
                bitmap = withContext(Dispatchers.Default) {
                    val matrix = MultiFormatWriter().encode(value, format, 1200, 360)
                    val pixels = IntArray(matrix.width * matrix.height) { i ->
                        if (matrix.get(i % matrix.width, i / matrix.width)) android.graphics.Color.BLACK else android.graphics.Color.WHITE
                    }
                    Bitmap.createBitmap(pixels, matrix.width, matrix.height, Bitmap.Config.ARGB_8888)
                }
            } catch (e: CancellationException) { throw e }
            catch (e: Exception) { error = "Invalid content or check digit for this barcode format." }
        }
    }
    Scaffold(topBar = {
        CenterAlignedTopAppBar(title = { com.aistudio.smarttoolkit.tyvz.ui.components.ToolHeaderTitle("Barcode Generator") },
            navigationIcon = { IconButton(modifier = Modifier.size(48.dp), onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") } },
            actions = { ToolHeaderActions(); IconButton(modifier = Modifier.size(48.dp), onClick = { value = ""; format = formats.first(); bitmap = null; savedPng = null; message = ""; error = "" }, enabled = !busy) { Icon(Icons.Default.Refresh, "Reset") } })
    }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding).imePadding().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)) {
                Column(Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Icon(Icons.Default.QrCodeScanner, null, Modifier.size(48.dp), tint = MaterialTheme.colorScheme.primary)
                    Text("Create Barcode", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("Generate standard barcodes offline.")
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        formats.forEach { f ->
                            FilterChip(selected = format == f, onClick = {
                                if (format != f) {
                                    bitmap = null
                                    savedPng = null
                                    format = f
                                }
                            }, label = { Text(f.name.replace('_', '-')) }, enabled = !busy)
                        }
                    }
                    val numeric = format == BarcodeFormat.EAN_13 || format == BarcodeFormat.EAN_8 || format == BarcodeFormat.UPC_A
                    OutlinedTextField(value = value, onValueChange = { if (it != value && it.length <= 80) { bitmap = null; savedPng = null; value = it } }, label = { Text("Barcode content") },
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = if (numeric) androidx.compose.ui.text.input.KeyboardType.Number else androidx.compose.ui.text.input.KeyboardType.Text),
                        isError = error.isNotEmpty(), singleLine = true, enabled = !busy, modifier = Modifier.fillMaxWidth())
                    Text(when(format) { BarcodeFormat.EAN_13 -> "12 or 13 digits"; BarcodeFormat.EAN_8 -> "7 or 8 digits"; BarcodeFormat.UPC_A -> "11 or 12 digits"; else -> "Enter supported letters or numbers" }, style = MaterialTheme.typography.bodySmall)
                    if (error.isNotEmpty()) Text(error, color = MaterialTheme.colorScheme.error)
                }
            }
            bitmap?.let { image ->
                Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)) {
                    Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Image(image.asImageBitmap(), "Generated barcode", Modifier.fillMaxWidth().background(Color.White).padding(8.dp))
                        androidx.compose.foundation.text.selection.SelectionContainer { Text(value) }
                        Button(onClick = { save.launch("APS_Barcode.png") }, enabled = !busy, modifier = Modifier.fillMaxWidth()) { Text("Save PNG") }
                        savedPng?.let { ShareSavedCode(it, !busy) }
                    }
                }
            }
            if (busy) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            if (message.isNotEmpty()) Text(message)
        }
    }
}
