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

@OptIn(ExperimentalMaterial3Api::class)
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
    fun load(uris: List<Uri>) {
        if (uris.isEmpty()) return
        if (uris.size > 8) { message = "Select at most 8 images"; return }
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
                preview = if (merger) null else images.firstOrNull()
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
                    message = "Image saved"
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
    }, busy = busy, onBack = onBack, onReset = { sources = emptyList(); preview = null; metadata = emptyMap(); watermark = ""; message = "" }) }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)) {
            ImageToolPicker(title, sources.isNotEmpty() || metadata.isNotEmpty(), busy, kannada) { if (merger) multiple.launch("image/*") else single.launch("image/*") }
            if (sources.isNotEmpty() || metadata.isNotEmpty()) ImageToolCard {
            metadata.forEach { (key, value) -> Text("$key: $value") }
            if (merger) {
                Text("${sources.size} images selected")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = horizontal, onClick = { horizontal = true; preview = null }, label = { Text(tr("Horizontal", "ಅಡ್ಡಲಾಗಿ")) }, enabled = !busy)
                    FilterChip(selected = !horizontal, onClick = { horizontal = false; preview = null }, label = { Text(tr("Vertical", "ಲಂಬವಾಗಿ")) }, enabled = !busy)
                }
            }
            if (title == "Image Watermark") {
                OutlinedTextField(watermark, { watermark = it; preview = sources.firstOrNull() }, label = { Text(tr("Watermark text", "ವಾಟರ್‌ಮಾರ್ಕ್ ಪಠ್ಯ")) }, enabled = !busy, singleLine = true)
            }
            if (merger || title == "Image Watermark") {
                Button(enabled = !busy && if (merger) sources.size >= 2 else sources.isNotEmpty() && watermark.isNotBlank(), onClick = {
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
                }) { Text(if (merger) "Merge images" else "Apply watermark") }
            }
            preview?.let {
                Image(it.asImageBitmap(), "Image preview", Modifier.fillMaxWidth().height(240.dp), contentScale = ContentScale.Fit)
                Text("${it.width} × ${it.height} px")
                if (title == "Image Metadata Remover") Text("Save a new PNG without copying original metadata.")
                Button(enabled = !busy, onClick = { save.launch("APS_${System.currentTimeMillis()}.png") }) { Text(tr("Save PNG", "PNG ಉಳಿಸಿ")) }
                OutlinedButton(enabled = !busy, onClick = {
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
            OutlinedButton(enabled = !busy, onClick = { sources = emptyList(); preview = null; metadata = emptyMap(); watermark = ""; message = "" }) { Text(tr("Reset", "ಮರುಹೊಂದಿಸಿ")) }
            }
            if (busy) CircularProgressIndicator()
            if (message.isNotBlank()) Text(message)
        }
    }
}
