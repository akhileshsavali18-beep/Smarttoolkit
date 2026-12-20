package com.aistudio.smarttoolkit.tyvz.ui.screens

import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.documentfile.provider.DocumentFile
import com.aistudio.smarttoolkit.tyvz.utils.BatchPhotoWriter
import kotlinx.coroutines.*
import java.util.UUID

@Composable
internal fun PhotoBatch(resize: Boolean, busy: Boolean) {
    val access = rememberBatch(if (resize) BatchTool.Resize else BatchTool.Compression)
    val active by access.billing.isPremium.collectAsState()
    var show by rememberSaveable { mutableStateOf(false) }
    if (!active) {
        BatchOffer(access, busy)
        LaunchedEffect(Unit) { show = false }
        return
    }
    FilledTonalButton(onClick = { show = true }, enabled = !busy,
        shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)) {
        Text(access.tool.benefit + "  •  PRO", fontWeight = FontWeight.Bold)
    }
    if (show) BatchDialog(access, resize) { show = false }
}

@Composable
private fun BatchDialog(access: BatchAccess, resize: Boolean, close: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var inputs by rememberSaveable { mutableStateOf(arrayListOf<Uri>()) }
    var width by rememberSaveable { mutableStateOf("1080") }
    var height by rememberSaveable { mutableStateOf("1080") }
    var keepRatio by rememberSaveable { mutableStateOf(true) }
    var quality by rememberSaveable { mutableFloatStateOf(if (resize) 95f else 60f) }
    var status by rememberSaveable { mutableStateOf("") }
    var running by remember { mutableStateOf(false) }
    var stopping by remember { mutableStateOf(false) }
    var completed by remember { mutableIntStateOf(0) }
    var total by remember { mutableIntStateOf(0) }
    val gallery = Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q
    val w = width.toIntOrNull() ?: 0
    val h = height.toIntOrNull() ?: 0
    val valid = !resize || (w in 1..2048 && h in 1..2048)
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickMultipleVisualMedia(50)) { list ->
        val selected = list.distinct()
        if (selected.isNotEmpty()) {
            if (selected.size !in 2..50) {
                status = "Choose 2 to 50 photos. Your previous selection is unchanged."
            } else if (access.allow(selected.size)) {
                inputs = ArrayList(selected)
                status = ""
            }
        }
    }

    fun export(destination: Uri?) {
        if (running || !valid || inputs.size !in 1..50 || !access.billing.isPremium.value) return
        val items = inputs.toList()
        val bounds = if (resize) w to h else null
        val fit = keepRatio
        val jpeg = quality.toInt()
        val prefix = "APS_" + UUID.randomUUID().toString().take(10)
        running = true
        stopping = false
        completed = 0
        total = items.size
        status = ""
        scope.launch {
            var saved = 0
            try {
                val folder = destination?.let {
                    withContext(Dispatchers.IO) { checkNotNull(DocumentFile.fromTreeUri(context, it)) }
                }
                for ((i, uri) in items.withIndex()) {
                    ensureActive()
                    if (stopping || !access.billing.isPremium.value) break
                    try {
                        withContext(Dispatchers.IO) {
                            val name = "${prefix}_${(i + 1).toString().padStart(2, '0')}.jpg"
                            BatchPhotoWriter.write(context, uri, name, jpeg, bounds, fit, folder)
                        }
                        saved++
                        inputs = ArrayList(inputs.filterNot { it == uri })
                    } catch (cancelled: CancellationException) {
                        throw cancelled
                    } catch (_: OutOfMemoryError) {
                        stopping = true
                    } catch (_: Exception) {
                        // Leave this item in the retry selection.
                    }
                    completed++
                }
                val place = if (gallery) "Gallery • Pictures/APSTools" else "your chosen folder"
                status = "Saved $saved of $total to $place." +
                    if (inputs.isEmpty()) "" else " ${inputs.size} not saved. Retry only those photos."
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                status = "Could not open this folder. Choose another folder."
            } finally {
                running = false
            }
        }
    }
    val folderPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) {
        if (it != null) export(it)
    }

    Dialog(onDismissRequest = { if (!running) close() },
        properties = DialogProperties(usePlatformDefaultWidth = false, dismissOnClickOutside = false)) {
        Surface(Modifier.fillMaxWidth().padding(16.dp).heightIn(max = 670.dp),
            shape = RoundedCornerShape(26.dp), color = MaterialTheme.colorScheme.surface) {
            Column(Modifier.verticalScroll(rememberScrollState()).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("APS TOOLS PRO", color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                Text(if (resize) "Batch resize" else "Batch compression",
                    style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text("Save new JPG copies. Originals stay unchanged. Transparent areas turn white.",
                    style = MaterialTheme.typography.bodyMedium)
                OutlinedButton(enabled = !running, modifier = Modifier.fillMaxWidth(), onClick = {
                    picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }) {
                    Text(if (inputs.isEmpty()) "Choose 2–50 photos" else "${inputs.size} selected • Change")
                }
                if (resize) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(value = width, onValueChange = { width = it.filter(Char::isDigit).take(4) },
                            label = { Text("Width (px)") }, singleLine = true, enabled = !running,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f))
                        OutlinedTextField(value = height, onValueChange = { height = it.filter(Char::isDigit).take(4) },
                            label = { Text("Height (px)") }, singleLine = true, enabled = !running,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f))
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Keep aspect ratio", Modifier.weight(1f))
                        Switch(checked = keepRatio, onCheckedChange = { keepRatio = it }, enabled = !running)
                    }
                    Text(when {
                        !valid -> "Enter 1–2048 pixels for each side."
                        keepRatio -> "Each photo fits inside $w × $h px without cropping."
                        else -> "All photos will be stretched to $w × $h px."
                    }, style = MaterialTheme.typography.bodySmall)
                } else Text("Longer side limited to 2048 px.", style = MaterialTheme.typography.bodySmall)
                Text("JPG quality • ${quality.toInt()}%", fontWeight = FontWeight.SemiBold)
                Slider(value = quality, onValueChange = { quality = it }, valueRange = 10f..95f, enabled = !running)
                if (running) {
                    LinearProgressIndicator(progress = { completed.toFloat() / total.coerceAtLeast(1) },
                        modifier = Modifier.fillMaxWidth())
                    Text("Processed $completed of $total")
                    TextButton(onClick = { stopping = true }, enabled = !stopping) {
                        Text(if (stopping) "Stopping…" else "Stop after this photo")
                    }
                } else {
                    if (status.isNotBlank()) Text(status, color = MaterialTheme.colorScheme.primary)
                    Button(enabled = valid && inputs.isNotEmpty(), modifier = Modifier.fillMaxWidth(),
                        onClick = { if (gallery) export(null) else folderPicker.launch(null) }) {
                        Text(if (gallery) "Save to Gallery" else "Choose output folder")
                    }
                    TextButton(onClick = close, modifier = Modifier.fillMaxWidth()) { Text("Close") }
                }
            }
        }
    }
}
