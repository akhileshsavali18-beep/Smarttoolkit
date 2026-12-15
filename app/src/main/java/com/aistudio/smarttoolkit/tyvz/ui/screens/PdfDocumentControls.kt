package com.aistudio.smarttoolkit.tyvz.ui.screens

import android.content.ClipData
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import android.widget.Toast
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
internal fun PdfInputName(uri: Uri, prefix: String = "") {
    val context = LocalContext.current
    key(uri) {
        val name by produceState("Selected PDF", uri) {
            val displayName = withContext(Dispatchers.IO) {
                runCatching {
                    context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use {
                        if (it.moveToFirst()) it.getString(0) else null
                    }
                }.getOrNull()
            }
            if (!displayName.isNullOrBlank()) value = displayName
        }
        Text(prefix + name, style = MaterialTheme.typography.titleSmall,
            maxLines = 3, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
internal fun ShareSavedPdf(output: Uri) {
    val context = LocalContext.current
    OutlinedButton(
        modifier = Modifier.fillMaxWidth(),
        onClick = {
            val send = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, output)
                clipData = ClipData.newRawUri("PDF", output)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            try {
                context.startActivity(Intent.createChooser(send, "Share saved PDF"))
            } catch (_: android.content.ActivityNotFoundException) {
                Toast.makeText(context, "No app available to share PDFs.", Toast.LENGTH_SHORT).show()
            } catch (_: SecurityException) {
                Toast.makeText(context, "Open the saved PDF in Files to share it.", Toast.LENGTH_LONG).show()
            }
        }
    ) { Text("Share saved PDF") }
}
