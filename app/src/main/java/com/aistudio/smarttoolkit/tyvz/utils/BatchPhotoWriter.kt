package com.aistudio.smarttoolkit.tyvz.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import android.media.ExifInterface
import android.net.Uri
import androidx.documentfile.provider.DocumentFile
import kotlin.math.roundToInt

// Called from IO, once per input. Do not retain bitmaps between items.
internal object BatchPhotoWriter {
    fun write(context: Context, input: Uri, name: String, quality: Int,
              bounds: Pair<Int, Int>?, keepRatio: Boolean, folder: DocumentFile?) {
        val orientation = runCatching {
            context.contentResolver.openInputStream(input)?.use {
                ExifInterface(it).getAttributeInt(ExifInterface.TAG_ORIENTATION, 1)
            }
        }.getOrNull() ?: 1
        val source = requireNotNull(ImageUtils.loadBitmapFromUri(context, input, 2048))
        val bytes = try {
            val swap = orientation in 5..8
            val w = if (swap) source.height else source.width
            val h = if (swap) source.width else source.height
            val target = bounds ?: (w to h)
            require(target.first in 1..2048 && target.second in 1..2048)
            val factor = minOf(target.first.toDouble() / w, target.second.toDouble() / h)
            val width = if (keepRatio) (w * factor).roundToInt().coerceAtLeast(1) else target.first
            val height = if (keepRatio) (h * factor).roundToInt().coerceAtLeast(1) else target.second
            val output = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            try {
                val canvas = Canvas(output)
                canvas.drawColor(Color.WHITE)
                val transform = Matrix()
                when (orientation) {
                    2 -> transform.setScale(-1f, 1f)
                    3 -> transform.setRotate(180f)
                    4 -> transform.setScale(1f, -1f)
                    5 -> { transform.setRotate(90f); transform.postScale(-1f, 1f) }
                    6 -> transform.setRotate(90f)
                    7 -> { transform.setRotate(90f); transform.postScale(1f, -1f) }
                    8 -> transform.setRotate(-90f)
                }
                transform.preTranslate(-source.width / 2f, -source.height / 2f)
                transform.postScale(width.toFloat() / w, height.toFloat() / h)
                transform.postTranslate(width / 2f, height / 2f)
                canvas.drawBitmap(source, transform, Paint(Paint.FILTER_BITMAP_FLAG))
                ImageUtils.compressBitmap(output, quality).also { check(it.isNotEmpty()) }
            } finally { output.recycle() }
        } finally { source.recycle() }
        if (folder == null) {
            checkNotNull(ImageUtils.saveImageToGallery(context, bytes, name, "image/jpeg", false))
        } else {
            val file = checkNotNull(folder.createFile("image/jpeg", name))
            try {
                checkNotNull(context.contentResolver.openOutputStream(file.uri, "wt")).use { it.write(bytes) }
            } catch (error: Exception) {
                runCatching { file.delete() }
                throw error
            }
        }
    }
}
