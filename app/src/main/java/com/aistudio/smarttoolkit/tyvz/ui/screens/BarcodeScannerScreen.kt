package com.aistudio.smarttoolkit.tyvz.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aistudio.smarttoolkit.tyvz.ui.components.ToolHeaderActions
import com.aistudio.smarttoolkit.tyvz.utils.ImageUtils
import com.google.zxing.*
import com.google.zxing.common.HybridBinarizer
import kotlinx.coroutines.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BarcodeScannerScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    val formats = remember { listOf(BarcodeFormat.CODE_128, BarcodeFormat.CODE_39, BarcodeFormat.EAN_13, BarcodeFormat.EAN_8, BarcodeFormat.UPC_A) }
    var result by remember { mutableStateOf<String?>(null) }
    var camera by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            camera = false; busy = true; result = null; error = ""
            scope.launch {
                try {
                    result = withContext(Dispatchers.IO) {
                        val bmp = requireNotNull(ImageUtils.loadBitmapFromUri(context, uri))
                        val pixels = IntArray(bmp.width * bmp.height)
                        bmp.getPixels(pixels, 0, bmp.width, 0, 0, bmp.width, bmp.height)
                        val source = RGBLuminanceSource(bmp.width, bmp.height, pixels)
                        MultiFormatReader().decode(BinaryBitmap(HybridBinarizer(source)), mapOf(DecodeHintType.POSSIBLE_FORMATS to formats, DecodeHintType.TRY_HARDER to true)).text
                    }
                } catch (e: CancellationException) { throw e }
                catch (e: Exception) { error = "No supported barcode found. Try a clearer photo." }
                finally { busy = false }
            }
        }
    }
    Scaffold(topBar = {
        CenterAlignedTopAppBar(title = { com.aistudio.smarttoolkit.tyvz.ui.components.ToolHeaderTitle("Barcode Scanner") },
            navigationIcon = { IconButton(modifier = Modifier.size(48.dp), onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") } },
            actions = { ToolHeaderActions(); IconButton(modifier = Modifier.size(48.dp), onClick = { camera = false; result = null; error = "" }, enabled = !busy) { Icon(Icons.Default.Refresh, "Reset") } })
    }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Scan Barcode", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("Scan using your camera or a saved image.")
                    Button(onClick = { camera = !camera; error = ""; result = null }, enabled = !busy, modifier = Modifier.fillMaxWidth()) { Text(if (camera) "Stop Camera" else "Start Camera") }
                    if (camera) CameraQrScanner(onDetected = { result = it; camera = false }, modifier = Modifier.fillMaxWidth().aspectRatio(1f), formats = formats)
                    OutlinedButton(onClick = { camera = false; picker.launch("image/*") }, enabled = !busy, modifier = Modifier.fillMaxWidth()) { Text("Choose Barcode Photo") }
                }
            }
            result?.let { value ->
                Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Barcode Detected", fontWeight = FontWeight.Bold)
                        Text(value)
                        SaveScanResult(value, com.aistudio.smarttoolkit.tyvz.model.AppScreen.BARCODE_SCANNER)
                        Button(onClick = { clipboard.setText(AnnotatedString(value)) }, modifier = Modifier.fillMaxWidth()) { Text("Copy Result") }
                    }
                }
            }
            if (busy) CircularProgressIndicator()
            if (error.isNotEmpty()) Text(error, color = MaterialTheme.colorScheme.error)
        }
    }
}
