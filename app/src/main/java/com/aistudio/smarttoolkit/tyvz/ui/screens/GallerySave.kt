package com.aistudio.smarttoolkit.tyvz.ui.screens

import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import com.aistudio.smarttoolkit.tyvz.utils.ImageEditUtils
import com.aistudio.smarttoolkit.tyvz.utils.ImageUtils
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
internal fun rememberGallerySave(
    preview: Bitmap?, format: String, quality: Int, busy: Boolean,
    setBusy: (Boolean) -> Unit, setMessage: (String) -> Unit,
    onUri: (Uri) -> Unit = {}
): () -> Unit {
    val visit = LocalVisit.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val mime = when (format) {
        "JPG" -> "image/jpeg"
        "WEBP" -> "image/webp"
        else -> "image/png"
    }
    fun write(destination: Uri?) {
        val image = preview ?: return
        if (busy) return
        setBusy(true)
        setMessage("Saving…")
        scope.launch {
            val savedUri = try {
                withContext(Dispatchers.IO) {
                    val bytes = ImageEditUtils.encode(image, format, quality)
                    if (destination == null) {
                        val name = "APS_${System.currentTimeMillis()}.${format.lowercase()}"
                        ImageUtils.saveImageToGallery(context, bytes, name, mime, showToast = false)
                    } else {
                        checkNotNull(context.contentResolver.openOutputStream(destination, "wt")).use { it.write(bytes) }
                        destination
                    }
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: OutOfMemoryError) {
                null
            } catch (_: Exception) {
                null
            } finally {
                setBusy(false)
            }
            if (savedUri != null) {
                onUri(savedUri)
                val saved = if (destination == null) "Saved to Gallery · Pictures/APSTools" else "Image saved"
                setMessage(saved)
                visit.saved()
                android.widget.Toast.makeText(context, saved, android.widget.Toast.LENGTH_SHORT).show()
            } else {
                setMessage("Could not save the image. Check available storage and try again.")
            }
        }
    }

    // Keep the document chooser only on older Android versions without scoped storage.
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
        val picker = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument(mime)) {
            if (it != null) write(it)
        }
        return { picker.launch("APS_${System.currentTimeMillis()}.${format.lowercase()}") }
    }
    return { write(null) }
}
