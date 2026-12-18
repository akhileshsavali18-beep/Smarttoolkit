package com.aistudio.smarttoolkit.tyvz.ui.screens

import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.aistudio.smarttoolkit.tyvz.utils.ImageEditUtils
import com.aistudio.smarttoolkit.tyvz.utils.ImageUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ImageEditorScreen(title: String, onBack: () -> Unit) {
    val context = LocalContext.current
    val onToolFinished = com.aistudio.smarttoolkit.tyvz.ads.LocalToolFinished.current
    val scope = rememberCoroutineScope()
    var original by remember { mutableStateOf<Bitmap?>(null) }
    var preview by remember { mutableStateOf<Bitmap?>(null) }
    var format by remember { mutableStateOf("PNG") }
    var quality by remember { mutableStateOf(90f) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    var x by remember { mutableStateOf("0") }
    var y by remember { mutableStateOf("0") }
    var width by remember { mutableStateOf("") }
    var height by remember { mutableStateOf("") }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            busy = true
            scope.launch {
                try {
                    val bmp = withContext(Dispatchers.IO) { ImageUtils.loadBitmapFromUri(context, uri) }
                    requireNotNull(bmp) { "Unable to open image" }
                    original = bmp
                    preview = bmp
                    x = "0"; y = "0"; width = bmp.width.toString(); height = bmp.height.toString()
                    message = ""
                } catch (e: Exception) { message = e.message ?: "Unable to open image" }
                finally { busy = false }
            }
        }
    }
    fun edit(operation: (Bitmap) -> Bitmap) {
        val source = preview ?: return
        busy = true
        scope.launch {
            try {
                val result = withContext(Dispatchers.Default) { operation(source) }
                preview = result
                x = "0"
                y = "0"
                width = result.width.toString()
                height = result.height.toString()
                message = ""
            } catch (e: Exception) { message = e.message ?: "Invalid image settings" }
            finally { busy = false }
        }
    }
    val mime = when (format) { "JPG" -> "image/jpeg"; "WEBP" -> "image/webp"; else -> "image/png" }
    val save = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument(mime)) { uri ->
        val source = preview
        if (uri != null && source != null) {
            busy = true
            scope.launch {
                try {
                    val selectedFormat = format
                    val selectedQuality = quality.toInt()
                    withContext(Dispatchers.IO) {
                        val bytes = ImageEditUtils.encode(source, selectedFormat, selectedQuality)
                        requireNotNull(context.contentResolver.openOutputStream(uri)).use { it.write(bytes) }
                    }
                    message = "Image saved"
                    onToolFinished()
                } catch (e: Exception) { message = e.message ?: "Save failed" }
                finally { busy = false }
            }
        }
    }
    Scaffold(topBar = { com.aistudio.smarttoolkit.tyvz.ui.components.ToolResetHeader(backLabel = "Back", resetLabel = "Reset", title = title, busy = busy, onBack = onBack, onReset = { original = null; preview = null; format = "PNG"; quality = 90f; x = "0"; y = "0"; width = ""; height = ""; message = "" }) }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding).imePadding().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)) {
            ImageToolPicker(title, preview != null, busy) { picker.launch("image/*") }
            preview?.let { bitmap ->
                val leftPx = x.toIntOrNull() ?: -1
                val topPx = y.toIntOrNull() ?: -1
                val widthPx = width.toIntOrNull() ?: -1
                val heightPx = height.toIntOrNull() ?: -1
                val validCrop = leftPx in 0 until bitmap.width && topPx in 0 until bitmap.height &&
                    widthPx in 1..(bitmap.width - leftPx) && heightPx in 1..(bitmap.height - topPx)
                val needsCrop = title == "Image Cropper" &&
                    (leftPx != 0 || topPx != 0 || widthPx != bitmap.width || heightPx != bitmap.height)
                ImageToolCard {
                if (title == "Image Cropper") {
                    val cropColor = MaterialTheme.colorScheme.primary
                    Box(Modifier.fillMaxWidth().height(300.dp)) {
                        Image(bitmap.asImageBitmap(), "Image preview", Modifier.matchParentSize(), contentScale = ContentScale.Fit)
                        Canvas(Modifier.matchParentSize().pointerInput(bitmap, busy) {
                            if (!busy) {
                                var start = Offset.Zero
                                var end = Offset.Zero
                                val scale = minOf(size.width.toFloat() / bitmap.width, size.height.toFloat() / bitmap.height)
                                val left = (size.width - bitmap.width * scale) / 2f
                                val top = (size.height - bitmap.height * scale) / 2f
                                fun updateSelection() {
                                    val x1 = ((minOf(start.x, end.x) - left) / scale).toInt().coerceIn(0, bitmap.width - 1)
                                    val y1 = ((minOf(start.y, end.y) - top) / scale).toInt().coerceIn(0, bitmap.height - 1)
                                    val x2 = ((maxOf(start.x, end.x) - left) / scale).toInt().coerceIn(x1 + 1, bitmap.width)
                                    val y2 = ((maxOf(start.y, end.y) - top) / scale).toInt().coerceIn(y1 + 1, bitmap.height)
                                    x = x1.toString(); y = y1.toString()
                                    width = (x2 - x1).toString(); height = (y2 - y1).toString()
                                }
                                detectDragGestures(onDragStart = { start = it; end = it; message = "" }) { change, _ ->
                                    change.consume()
                                    end = change.position
                                    updateSelection()
                                }
                            }
                        }) {
                            val scale = minOf(size.width / bitmap.width, size.height / bitmap.height)
                            val left = (size.width - bitmap.width * scale) / 2f
                            val top = (size.height - bitmap.height * scale) / 2f
                            val a = (x.toIntOrNull() ?: 0).coerceIn(0, bitmap.width - 1)
                            val b = (y.toIntOrNull() ?: 0).coerceIn(0, bitmap.height - 1)
                            val w = (width.toIntOrNull() ?: bitmap.width).coerceIn(1, bitmap.width - a)
                            val h = (height.toIntOrNull() ?: bitmap.height).coerceIn(1, bitmap.height - b)
                            drawRect(cropColor, Offset(left + a * scale, top + b * scale), Size(w * scale, h * scale), style = Stroke(3.dp.toPx()))
                        }
                    }
                    Text("Drag across the image to select the crop area")
                } else {
                    Image(bitmap.asImageBitmap(), "Image preview", Modifier.fillMaxWidth().height(240.dp), contentScale = ContentScale.Fit)
                }
                Text("${bitmap.width} × ${bitmap.height} px")
                when (title) {
                    "Image Rotate" -> FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        listOf(90, 180, 270).forEach { angle ->
                            OutlinedButton(enabled = !busy, onClick = { edit { ImageEditUtils.rotate(it, angle) } }) { Text("$angle°") }
                        }
                    }
                    "Image Flip" -> {
                        OutlinedButton(enabled = !busy, onClick = { edit { ImageEditUtils.flip(it, true) } }) { Text("Horizontal") }
                        OutlinedButton(enabled = !busy, onClick = { edit { ImageEditUtils.flip(it, false) } }) { Text("Vertical") }
                    }
                    "Image Cropper" -> {
                        Text("Crop aspect ratio")
                        listOf(listOf("1:1" to 1f, "4:3" to 4f/3f), listOf("16:9" to 16f/9f, "9:16" to 9f/16f)).forEach { ratios ->
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                ratios.forEach { (label, ratio) ->
                                    OutlinedButton(enabled = !busy, onClick = {
                                        val w = minOf(bitmap.width, (bitmap.height * ratio).toInt()).coerceAtLeast(1)
                                        val h = minOf(bitmap.height, (w / ratio).toInt()).coerceAtLeast(1)
                                        x = ((bitmap.width - w) / 2).toString()
                                        y = ((bitmap.height - h) / 2).toString()
                                        width = w.toString(); height = h.toString(); message = ""
                                    }) { Text(label) }
                                }
                            }
                        }
                        OutlinedTextField(x, { x = it; message = "" }, modifier = Modifier.fillMaxWidth(),
                            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number), label = { Text("Left (px)") }, singleLine = true, enabled = !busy)
                        OutlinedTextField(y, { y = it; message = "" }, modifier = Modifier.fillMaxWidth(),
                            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number), label = { Text("Top (px)") }, singleLine = true, enabled = !busy)
                        OutlinedTextField(width, { width = it; message = "" }, modifier = Modifier.fillMaxWidth(),
                            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number), label = { Text("Width (px)") }, singleLine = true, enabled = !busy)
                        OutlinedTextField(height, { height = it; message = "" }, modifier = Modifier.fillMaxWidth(),
                            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number), label = { Text("Height (px)") }, singleLine = true, enabled = !busy)
                        if (!validCrop) {
                            Text("Choose an area inside the image.", color = MaterialTheme.colorScheme.error)
                        } else if (needsCrop) {
                            Text("Apply the crop before saving or sharing.")
                        }
                        Button(modifier = Modifier.fillMaxWidth(), enabled = !busy && validCrop && needsCrop,
                            onClick = { edit { ImageEditUtils.crop(it, leftPx, topPx, widthPx, heightPx) } }
                        ) { Text("Apply crop") }
                    }
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf("JPG", "PNG", "WEBP").forEach { f ->
                        FilterChip(selected = format == f, onClick = { format = f; message = "" }, label = { Text(f) }, enabled = !busy)
                    }
                }
                if (format != "PNG") {
                    Text("Quality" + " · ${quality.toInt()}%")
                    Slider(value = quality, onValueChange = { quality = it; message = "" }, valueRange = 1f..100f, enabled = !busy)
                }
                Button(modifier = Modifier.fillMaxWidth(), enabled = !busy && !needsCrop, onClick = { save.launch("APS_${System.currentTimeMillis()}.${format.lowercase()}") }) { Text("Save image") }
                OutlinedButton(modifier = Modifier.fillMaxWidth(), enabled = !busy && !needsCrop, onClick = {
                    val image = preview ?: return@OutlinedButton
                    val selectedFormat = format
                    val selectedQuality = quality.toInt()
                    busy = true
                    scope.launch {
                        try {
                            val file = withContext(Dispatchers.IO) {
                                val bytes = ImageEditUtils.encode(image, selectedFormat, selectedQuality)
                                ImageUtils.saveBytesToCacheFile(context, bytes, "APS_${System.currentTimeMillis()}.${selectedFormat.lowercase()}")
                            }
                            val type = when (selectedFormat) { "JPG" -> "image/jpeg"; "WEBP" -> "image/webp"; else -> "image/png" }
                            ImageUtils.shareFile(context, file, type)
                        } catch (e: Exception) { message = e.message ?: "Share failed" }
                        finally { busy = false }
                    }
                }) { Text("Share image") }
                OutlinedButton(enabled = !busy, onClick = {
                    preview = original
                    x = "0"; y = "0"; width = original?.width.toString(); height = original?.height.toString()
                    message = ""
                }) { Text("Restore original") }
            }
            }
            if (busy) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            if (message.isNotBlank()) Text(message)
        }
    }
}
