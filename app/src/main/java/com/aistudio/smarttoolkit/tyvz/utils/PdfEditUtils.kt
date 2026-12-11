package com.aistudio.smarttoolkit.tyvz.utils

import android.content.Context
import android.net.Uri
import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader
import com.tom_roush.pdfbox.pdmodel.PDDocument

object PdfEditUtils {
    fun merge(context: Context, inputs: List<Uri>, output: Uri) {
        require(inputs.size in 2..20)
        require(output !in inputs)
        PDFBoxResourceLoader.init(context.applicationContext)
        PDDocument().use { result ->
            inputs.forEach { uri ->
                requireNotNull(context.contentResolver.openInputStream(uri)).use { stream ->
                    PDDocument.load(stream).use { source ->
                        for (page in source.pages) result.importPage(page)
                    }
                }
            }
            requireNotNull(context.contentResolver.openOutputStream(output, "wt")).use { result.save(it) }
        }
    }

    fun extract(context: Context, input: Uri, pages: List<Int>, output: Uri) {
        require(input != output)
        require(pages.isNotEmpty())
        PDFBoxResourceLoader.init(context.applicationContext)
        requireNotNull(context.contentResolver.openInputStream(input)).use { stream ->
            PDDocument.load(stream).use { source ->
                require(pages.all { it in 1..source.numberOfPages })
                PDDocument().use { result ->
                    pages.forEach { result.importPage(source.getPage(it - 1)) }
                    requireNotNull(context.contentResolver.openOutputStream(output, "wt")).use { result.save(it) }
                }
            }
        }
    }

    fun pageCount(context: Context, input: Uri): Int {
        val fd = requireNotNull(context.contentResolver.openFileDescriptor(input, "r"))
        val renderer = try { PdfRenderer(fd) } catch (e: Exception) { fd.close(); throw e }
        return renderer.use { it.pageCount }
    }

    fun renderPage(context: Context, input: Uri, pageNumber: Int): Bitmap {
        val fd = requireNotNull(context.contentResolver.openFileDescriptor(input, "r"))
        val renderer = try { PdfRenderer(fd) } catch (e: Exception) { fd.close(); throw e }
        return renderer.use {
            require(pageNumber in 1..it.pageCount)
            it.openPage(pageNumber - 1).use { page ->
                val scale = minOf(2f, 2048f / maxOf(page.width, page.height))
                val bitmap = Bitmap.createBitmap((page.width * scale).toInt().coerceAtLeast(1), (page.height * scale).toInt().coerceAtLeast(1), Bitmap.Config.ARGB_8888)
                bitmap.eraseColor(android.graphics.Color.WHITE)
                page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                bitmap
            }
        }
    }
}
