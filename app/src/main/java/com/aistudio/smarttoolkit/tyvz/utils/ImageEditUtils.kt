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
}
