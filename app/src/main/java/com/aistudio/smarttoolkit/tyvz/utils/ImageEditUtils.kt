package com.aistudio.smarttoolkit.tyvz.utils

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.os.Build
import java.io.ByteArrayOutputStream

object ImageEditUtils {
    fun crop(source: Bitmap, x: Int, y: Int, width: Int, height: Int): Bitmap {
        require(x >= 0 && y >= 0 && width > 0 && height > 0)
        require(x < source.width && y < source.height)
        require(width <= source.width - x && height <= source.height - y)
        return Bitmap.createBitmap(source, x, y, width, height)
    }

    fun rotate(source: Bitmap, degrees: Int): Bitmap {
        require(degrees % 90 == 0)
        val matrix = Matrix().apply { postRotate(degrees.toFloat()) }
        return Bitmap.createBitmap(source, 0, 0, source.width, source.height, matrix, true)
    }

    fun flip(source: Bitmap, horizontal: Boolean): Bitmap {
        val matrix = Matrix().apply {
            setScale(if (horizontal) -1f else 1f, if (horizontal) 1f else -1f)
        }
        return Bitmap.createBitmap(source, 0, 0, source.width, source.height, matrix, true)
    }

    @Suppress("DEPRECATION")
    fun encode(source: Bitmap, format: String, quality: Int): ByteArray {
        val normalized = format.uppercase(java.util.Locale.ROOT)
        val codec = when (normalized) {
            "JPG", "JPEG" -> Bitmap.CompressFormat.JPEG
            "PNG" -> Bitmap.CompressFormat.PNG
            "WEBP" -> if (Build.VERSION.SDK_INT >= 30)
                Bitmap.CompressFormat.WEBP_LOSSY else Bitmap.CompressFormat.WEBP
            else -> error("Unsupported image format")
        }
        val bitmap = if (codec == Bitmap.CompressFormat.JPEG && source.hasAlpha()) {
            Bitmap.createBitmap(source.width, source.height, Bitmap.Config.ARGB_8888).also {
                Canvas(it).apply { drawColor(Color.WHITE); drawBitmap(source, 0f, 0f, null) }
            }
        } else source
        try {
            return ByteArrayOutputStream().use {
                check(bitmap.compress(codec, quality.coerceIn(1, 100), it))
                it.toByteArray()
            }
        } finally {
            if (bitmap !== source) bitmap.recycle()
        }
    }

    fun watermark(source: Bitmap, text: String): Bitmap {
        require(text.isNotBlank())
        val output = source.copy(Bitmap.Config.ARGB_8888, true)
        val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = (source.width / 18f).coerceAtLeast(1f)
            setShadowLayer(3f, 1f, 1f, Color.BLACK)
        }
        val available = source.width * 0.9f
        val measured = paint.measureText(text)
        if (measured > available) paint.textSize *= available / measured
        Canvas(output).drawText(text, source.width * 0.05f, source.height * 0.95f, paint)
        return output
    }

    fun merge(sources: List<Bitmap>, horizontal: Boolean): Bitmap {
        require(sources.size in 2..8)
        val width = if (horizontal) sources.sumOf { it.width.toLong() } else sources.maxOf { it.width }.toLong()
        val height = if (horizontal) sources.maxOf { it.height }.toLong() else sources.sumOf { it.height.toLong() }
        require(width <= 16384 && height <= 16384 && width * height <= 12000000L) {
            "Combined image is too large. Select smaller images."
        }
        val output = Bitmap.createBitmap(width.toInt(), height.toInt(), Bitmap.Config.ARGB_8888)
        val canvas = Canvas(output)
        var offset = 0f
        for (bitmap in sources) {
            canvas.drawBitmap(bitmap, if (horizontal) offset else 0f, if (horizontal) 0f else offset, null)
            offset += if (horizontal) bitmap.width else bitmap.height
        }
        return output
    }

    fun metadata(context: android.content.Context, uri: android.net.Uri): Map<String, String> {
        val result = linkedMapOf<String, String>()
        val options = android.graphics.BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use {
            android.graphics.BitmapFactory.decodeStream(it, null, options)
        }
        result["Width"] = options.outWidth.toString()
        result["Height"] = options.outHeight.toString()
        result["Format"] = options.outMimeType ?: "Unknown"
        result["File size (bytes)"] = ImageUtils.getUriFileSize(context, uri).toString()
        if (Build.VERSION.SDK_INT >= 24) {
            runCatching {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    val exif = android.media.ExifInterface(stream)
                    listOf("Make", "Model", "DateTime", "Orientation", "GPSLatitude", "GPSLongitude").forEach { tag ->
                        exif.getAttribute(tag)?.let { result[tag] = it }
                    }
                }
            }
        }
        return result
    }

    // Re-encode decoded pixels without copying source EXIF or other source metadata.
    fun removeMetadata(source: Bitmap): ByteArray = encode(source, "PNG", 100)
}
