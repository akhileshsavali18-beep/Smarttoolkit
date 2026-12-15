package com.aistudio.smarttoolkit.tyvz.ui.screens

import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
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
fun AdvancedImageScreen(title: String, onBack: () -> Unit) {
    val context = LocalContext.current
    val preferences = remember(context) { com.aistudio.smarttoolkit.tyvz.model.AppPreferencesManager.getInstance(context) }
    val language by preferences.language.collectAsState()
    val kannada = language == com.aistudio.smarttoolkit.tyvz.model.AppLanguage.KANNADA
    fun tr(en: String, kn: String) = if (kannada) kn else en
    val scope = rememberCoroutineScope()
    var sources by remember { mutableStateOf<List<Bitmap>>(emptyList()) }
    var preview by remember { mutableStateOf<Bitmap?>(null) }
    var metadata by remember { mutableStateOf<Map<String,String>>(emptyMap()) }
    var watermark by remember { mutableStateOf("") }
    var horizontal by remember { mutableStateOf(true) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    val merger = title == "Image Merger"
    val viewer = title == "Image Metadata Viewer"
    val watermarkTool = title == "Image Watermark"
    fun reset() {
        sources = emptyList()
        preview = null
        metadata = emptyMap()
        watermark = ""
        horizontal = true
        message = ""
    }
    fun load(uris: List<Uri>) {
        if (uris.isEmpty()) return
        if (merger && uris.size !in 2..8) { message = tr("Select 2 to 8 images.", "2 ರಿಂದ 8 ಚಿತ್ರಗಳನ್ನು ಆಯ್ಕೆಮಾಡಿ."); return }
        busy = true
        scope.launch {
            try {
                val info = if (viewer) withContext(Dispatchers.IO) {
                    ImageEditUtils.metadata(context, uris.first())
                } else emptyMap()
                val images = if (viewer) emptyList() else withContext(Dispatchers.IO) {
                    uris.map { requireNotNull(ImageUtils.loadBitmapFromUri(context, it, if (merger) 1024 else 2048)) { "Unable to open image" } }
                }
                sources = images
                metadata = info
                preview = if (merger || watermarkTool) null else images.firstOrNull()
                message = ""
            } catch (e: Exception) { message = e.message ?: "Unable to open image" }
            finally { busy = false }
        }
    }
    val single = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri -> uri?.let { load(listOf(it)) } }
    val multiple = rememberLauncherForActivityResult(ActivityResultContracts.GetMultipleContents()) { load(it) }
    val save = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("image/png")) { uri ->
        val image = preview
        if (uri != null && image != null) {
            busy = true
            scope.launch {
                try {
                    withContext(Dispatchers.IO) {
                        val bytes = ImageEditUtils.removeMetadata(image)
                        requireNotNull(context.contentResolver.openOutputStream(uri)).use { it.write(bytes) }
                    }
                    message = tr("Image saved", "ಚಿತ್ರ ಉಳಿಸಲಾಗಿದೆ")
                } catch (e: Exception) { message = e.message ?: "Save failed" }
                finally { busy = false }
            }
        }
    }
    Scaffold(topBar = { com.aistudio.smarttoolkit.tyvz.ui.components.ToolResetHeader(backLabel = tr("Back", "ಹಿಂದೆ"), resetLabel = tr("Reset", "ಮರುಹೊಂದಿಸಿ"), title = when (title) {
        "Image Cropper" -> tr("Image Cropper", "ಚಿತ್ರ ಕತ್ತರಿಸುವಿಕೆ")
        "Image Converter" -> tr("Image Converter", "ಚಿತ್ರ ಸ್ವರೂಪ ಪರಿವರ್ತನೆ")
        "Image Rotate" -> tr("Image Rotate", "ಚಿತ್ರ ತಿರುಗಿಸಿ")
        "Image Flip" -> tr("Image Flip", "ಚಿತ್ರ ಪ್ರತಿಬಿಂಬ")
        "Image Watermark" -> tr("Image Watermark", "ಚಿತ್ರ ವಾಟರ್‌ಮಾರ್ಕ್")
        "Image Metadata Viewer" -> tr("Image Metadata Viewer", "ಚಿತ್ರದ ಮಾಹಿತಿ")
        "Image Metadata Remover" -> tr("Image Metadata Remover", "ಚಿತ್ರದ ಮಾಹಿತಿ ತೆಗೆದುಹಾಕಿ")
        "Image Merger" -> tr("Image Merger", "ಚಿತ್ರಗಳನ್ನು ಜೋಡಿಸಿ")
        else -> title
    }, busy = busy, onBack = onBack, onReset = { reset() }) }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding).imePadding().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)) {
            ImageToolPicker(title, sources.isNotEmpty() || metadata.isNotEmpty(), busy, kannada) { if (merger) multiple.launch("image/*") else single.launch("image/*") }
            if (sources.isNotEmpty() || metadata.isNotEmpty()) ImageToolCard {
            metadata.forEach { (key, value) ->
                    Text(key, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    androidx.compose.foundation.text.selection.SelectionContainer { Text(value) }
                }
            if (merger) {
                Text(tr("${sources.size} images selected", "${sources.size} ಚಿತ್ರಗಳನ್ನು ಆಯ್ಕೆ ಮಾಡಲಾಗಿದೆ"))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        sources.forEachIndexed { index, image ->
                            Image(image.asImageBitmap(), "Image ${index + 1}", Modifier.size(64.dp), contentScale = ContentScale.Fit)
                        }
                    }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    FilterChip(selected = horizontal, onClick = { horizontal = true; preview = null; message = "" }, label = { Text(tr("Horizontal", "ಅಡ್ಡಲಾಗಿ")) }, enabled = !busy)
                    FilterChip(selected = !horizontal, onClick = { horizontal = false; preview = null; message = "" }, label = { Text(tr("Vertical", "ಲಂಬವಾಗಿ")) }, enabled = !busy)
                }
            }
            if (watermarkTool) {
                OutlinedTextField(watermark, { watermark = it; preview = null; message = "" }, modifier = Modifier.fillMaxWidth(), label = { Text(tr("Watermark text", "ವಾಟರ್‌ಮಾರ್ಕ್ ಪಠ್ಯ")) }, enabled = !busy, singleLine = true)
            }
            if (merger || watermarkTool) {
                Button(modifier = Modifier.fillMaxWidth(), enabled = !busy && if (merger) sources.size >= 2 else sources.isNotEmpty() && watermark.isNotBlank(), onClick = {
                    busy = true
                    val images = sources
                    val direction = horizontal
                    val mark = watermark
                    scope.launch {
                        try {
                            preview = withContext(Dispatchers.Default) {
                                if (merger) ImageEditUtils.merge(images, direction) else ImageEditUtils.watermark(images.first(), mark)
                            }
                            message = ""
                        } catch (e: Exception) { message = e.message ?: "Processing failed" }
                        finally { busy = false }
                    }
                }) { Text(if (merger) tr("Merge images", "ಚಿತ್ರಗಳನ್ನು ಜೋಡಿಸಿ") else tr("Apply watermark", "ವಾಟರ್‌ಮಾರ್ಕ್ ಸೇರಿಸಿ")) }
            }
            (preview ?: sources.firstOrNull()?.takeIf { watermarkTool })?.let {
                Image(it.asImageBitmap(), "Image preview", Modifier.fillMaxWidth().height(240.dp), contentScale = ContentScale.Fit)
                Text("${it.width} × ${it.height} px")
                if (title == "Image Metadata Remover") Text(tr("Save a new PNG without copying original metadata.", "ಮೂಲ ಚಿತ್ರದ ಮಾಹಿತಿಯಿಲ್ಲದೆ ಹೊಸ PNG ಉಳಿಸಿ."))
                Button(modifier = Modifier.fillMaxWidth(), enabled = !busy && preview != null, onClick = { save.launch("APS_${System.currentTimeMillis()}.png") }) { Text(tr("Save PNG", "PNG ಉಳಿಸಿ")) }
                OutlinedButton(modifier = Modifier.fillMaxWidth(), enabled = !busy && preview != null, onClick = {
                    val image = preview ?: return@OutlinedButton
                    val selectedFormat = "PNG"
                    val selectedQuality = 100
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
                }) { Text(tr("Share image", "ಚಿತ್ರ ಹಂಚಿಕೊಳ್ಳಿ")) }
            }
            OutlinedButton(enabled = !busy, onClick = { reset() }) { Text(tr("Reset", "ಮರುಹೊಂದಿಸಿ")) }
            }
            if (busy) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            if (message.isNotBlank()) Text(message)
        }
    }
}
