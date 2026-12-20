package com.aistudio.smarttoolkit.tyvz.ui.screens

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.aistudio.smarttoolkit.tyvz.model.AppScreen
import com.aistudio.smarttoolkit.tyvz.ui.components.copyToClipboard
import com.aistudio.smarttoolkit.tyvz.utils.ImageUtils
import com.google.zxing.*
import com.google.zxing.common.HybridBinarizer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal suspend fun decodeScanPhoto(context: Context, uri: Uri, formats: List<BarcodeFormat>): String =
    withContext(Dispatchers.IO) {
        val bitmap = requireNotNull(ImageUtils.loadBitmapFromUri(context, uri))
        val source = try {
            val pixels = IntArray(bitmap.width * bitmap.height)
            bitmap.getPixels(pixels, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)
            RGBLuminanceSource(bitmap.width, bitmap.height, pixels)
        } finally {
            bitmap.recycle()
        }
        val result = MultiFormatReader().decode(BinaryBitmap(HybridBinarizer(source)), mapOf(
            DecodeHintType.POSSIBLE_FORMATS to formats,
            DecodeHintType.TRY_HARDER to true
        ))
        require(result.text.isNotBlank())
        result.text
    }

@Composable
internal fun ScanResultActions(value: String, source: AppScreen) {
    val finish = com.aistudio.smarttoolkit.tyvz.ads.LocalToolFinished.current
    androidx.compose.runtime.LaunchedEffect(value) { if (value.isNotBlank()) finish() }
    val context = LocalContext.current
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SelectionContainer { Text(value, color = MaterialTheme.colorScheme.onSurface) }
        Button(
            onClick = { copyToClipboard(context, "Scan result", value) },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Copy result") }
        OutlinedButton(
            onClick = { ImageUtils.shareText(context, value, "Share scan result") },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Share result") }
        val link = Uri.parse(value.trim()).normalizeScheme()
        if (source != AppScreen.BARCODE_SCANNER &&
            (link.scheme == "http" || link.scheme == "https") && !link.host.isNullOrBlank()) {
            OutlinedButton(onClick = {
                try {
                    context.startActivity(Intent(Intent.ACTION_VIEW, link))
                } catch (_: android.content.ActivityNotFoundException) {
                    Toast.makeText(context, "No browser available.", Toast.LENGTH_SHORT).show()
                } catch (_: SecurityException) {
                    Toast.makeText(context, "Cannot open this link.", Toast.LENGTH_SHORT).show()
                }
            }, modifier = Modifier.fillMaxWidth()) { Text("Open link") }
        }
        SaveScanResult(value, source)
    }
}

@Composable
internal fun ShareSavedCode(uri: Uri, enabled: Boolean) {
    val context = LocalContext.current
    OutlinedButton(enabled = enabled, modifier = Modifier.fillMaxWidth(), onClick = {
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            clipData = ClipData.newRawUri("PNG", uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        try {
            context.startActivity(Intent.createChooser(send, "Share saved PNG"))
        } catch (_: android.content.ActivityNotFoundException) {
            Toast.makeText(context, "No sharing app available.", Toast.LENGTH_SHORT).show()
        } catch (_: SecurityException) {
            Toast.makeText(context, "Share the saved PNG from Files.", Toast.LENGTH_SHORT).show()
        }
    }) { Text("Share saved PNG") }
}
