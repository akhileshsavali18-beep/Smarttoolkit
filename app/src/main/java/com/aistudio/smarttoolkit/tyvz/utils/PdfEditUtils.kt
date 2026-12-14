package com.aistudio.smarttoolkit.tyvz.utils

import android.content.Context
import android.net.Uri
import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader
import com.tom_roush.pdfbox.pdmodel.PDDocument

object PdfEditUtils {
    fun unlock(context: Context, input: Uri, output: Uri, password: String) {
        require(input != output)
        PDFBoxResourceLoader.init(context.applicationContext)
        requireNotNull(context.contentResolver.openInputStream(input)).use { stream ->
            PDDocument.load(stream, password).use { doc ->
                require(doc.isEncrypted)
                require(doc.currentAccessPermission.isOwnerPermission || doc.currentAccessPermission.canExtractContent())
                doc.isAllSecurityToBeRemoved = true
                requireNotNull(context.contentResolver.openOutputStream(output, "wt")).use { doc.save(it) }
            }
        }
    }

    fun protect(context: Context, input: Uri, output: Uri, password: String) {
        require(input != output && password.length in 8..64 && password.all { it.code in 33..126 })
        PDFBoxResourceLoader.init(context.applicationContext)
        requireNotNull(context.contentResolver.openInputStream(input)).use { stream ->
            PDDocument.load(stream).use { doc ->
                require(!doc.isEncrypted)
                val owner = java.util.UUID.randomUUID().toString() + java.util.UUID.randomUUID().toString()
                val policy = com.tom_roush.pdfbox.pdmodel.encryption.StandardProtectionPolicy(
                    owner, password, com.tom_roush.pdfbox.pdmodel.encryption.AccessPermission())
                policy.encryptionKeyLength = 256
                doc.protect(policy)
                requireNotNull(context.contentResolver.openOutputStream(output, "wt")).use { doc.save(it) }
            }
        }
    }

    fun watermark(context: Context, input: Uri, output: Uri, label: String, fontSize: Float, opacity: Float, angle: Float, color: Int) {
        require(input != output && label.isNotBlank() && label.length <= 100)
        require(fontSize in 12f..100f && opacity in 0.1f..1f)
        PDFBoxResourceLoader.init(context.applicationContext)
        requireNotNull(context.contentResolver.openInputStream(input)).use { stream ->
            PDDocument.load(stream).use { doc ->
                require(!doc.isEncrypted)
                val font = com.tom_roush.pdfbox.pdmodel.font.PDType1Font.HELVETICA_BOLD
                val textWidth = font.getStringWidth(label) / 1000f
                val state = com.tom_roush.pdfbox.pdmodel.graphics.state.PDExtendedGraphicsState()
                state.nonStrokingAlphaConstant = opacity
                for (page in doc.pages) {
                    val box = page.cropBox
                    val size = minOf(fontSize, minOf(box.width, box.height) * 0.85f / textWidth.coerceAtLeast(1f))
                    val radians = Math.toRadians(angle.toDouble())
                    com.tom_roush.pdfbox.pdmodel.PDPageContentStream(doc, page,
                        com.tom_roush.pdfbox.pdmodel.PDPageContentStream.AppendMode.APPEND, true, true).use { cs ->
                        cs.saveGraphicsState()
                        cs.setGraphicsStateParameters(state)
                        cs.setNonStrokingColor(android.graphics.Color.red(color), android.graphics.Color.green(color), android.graphics.Color.blue(color))
                        cs.beginText()
                        cs.setFont(font, size)
                        val x = box.lowerLeftX + box.width / 2 - (Math.cos(radians) * textWidth * size / 2).toFloat()
                        val y = box.lowerLeftY + box.height / 2 - (Math.sin(radians) * textWidth * size / 2).toFloat()
                        cs.setTextMatrix(com.tom_roush.pdfbox.util.Matrix.getRotateInstance(radians, x, y))
                        cs.showText(label)
                        cs.endText()
                        cs.restoreGraphicsState()
                    }
                }
                requireNotNull(context.contentResolver.openOutputStream(output, "wt")).use { doc.save(it) }
            }
        }
    }

    fun reorder(context: Context, input: Uri, output: Uri, order: List<Int>) {
        require(input != output)
        PDFBoxResourceLoader.init(context.applicationContext)
        requireNotNull(context.contentResolver.openInputStream(input)).use { stream ->
            PDDocument.load(stream).use { doc ->
                require(!doc.isEncrypted)
                val original = doc.pages.toList()
                require(order.size == original.size && order.toSet() == (1..original.size).toSet())
                val tree = doc.pages
                // Materialize inherited page attributes before moving pages.
                original.forEach { page ->
                    page.mediaBox = page.mediaBox
                    page.cropBox = page.cropBox
                    page.rotation = page.rotation
                    page.resources?.let { page.resources = it }
                }
                original.forEach { tree.remove(it) }
                order.forEach { tree.add(original[it - 1]) }
                requireNotNull(context.contentResolver.openOutputStream(output, "wt")).use { doc.save(it) }
            }
        }
    }

    fun rotate(context: Context, input: Uri, output: Uri, pages: List<Int>, degrees: Int) {
        require(input != output && degrees in listOf(90, 180, 270))
        PDFBoxResourceLoader.init(context.applicationContext)
        requireNotNull(context.contentResolver.openInputStream(input)).use { stream ->
            PDDocument.load(stream).use { doc ->
                require(!doc.isEncrypted && pages.isNotEmpty() && pages.all { it in 1..doc.numberOfPages })
                pages.distinct().forEach { number ->
                    val page = doc.getPage(number - 1)
                    page.rotation = ((page.rotation + degrees) % 360 + 360) % 360
                }
                requireNotNull(context.contentResolver.openOutputStream(output, "wt")).use { doc.save(it) }
            }
        }
    }

    fun compress(context: Context, input: Uri, output: Uri, quality: Float, maxSide: Int): Pair<Long, Long> {
        require(input != output)
        PDFBoxResourceLoader.init(context.applicationContext)
        val original = java.io.File.createTempFile("pdf_source_", ".pdf", context.cacheDir)
        val candidate = java.io.File.createTempFile("pdf_compressed_", ".pdf", context.cacheDir)
        try {
            requireNotNull(context.contentResolver.openInputStream(input)).use { stream ->
                original.outputStream().use { stream.copyTo(it) }
            }
            PDDocument.load(original, com.tom_roush.pdfbox.io.MemoryUsageSetting.setupTempFileOnly()).use { doc ->
                require(!doc.isEncrypted)
                val visited = java.util.Collections.newSetFromMap(java.util.IdentityHashMap<com.tom_roush.pdfbox.cos.COSDictionary, Boolean>())
                fun optimize(resources: com.tom_roush.pdfbox.pdmodel.PDResources?) {
                    if (resources == null || !visited.add(resources.cosObject)) return
                    for (name in resources.xObjectNames.toList()) {
                        val obj = resources.getXObject(name)
                        if (obj is com.tom_roush.pdfbox.pdmodel.graphics.form.PDFormXObject) {
                            optimize(obj.resources)
                        } else if (obj is com.tom_roush.pdfbox.pdmodel.graphics.image.PDImageXObject) {
                            if (obj.isStencil || obj.cosObject.containsKey(com.tom_roush.pdfbox.cos.COSName.SMASK) ||
                                obj.cosObject.containsKey(com.tom_roush.pdfbox.cos.COSName.MASK) ||
                                obj.width.toLong() * obj.height > 12000000L) continue
                            val bitmap = obj.image ?: continue
                            try {
                                if (bitmap.hasAlpha()) continue
                                val scale = minOf(1f, maxSide.toFloat() / maxOf(bitmap.width, bitmap.height))
                                val resized = if (scale < 1f) Bitmap.createScaledBitmap(bitmap,
                                    (bitmap.width * scale).toInt().coerceAtLeast(1),
                                    (bitmap.height * scale).toInt().coerceAtLeast(1), true) else bitmap
                                try {
                                    val replacement = com.tom_roush.pdfbox.pdmodel.graphics.image.JPEGFactory.createFromImage(doc, resized, quality)
                                    if (replacement.cosObject.getInt(com.tom_roush.pdfbox.cos.COSName.LENGTH) <
                                        obj.cosObject.getInt(com.tom_roush.pdfbox.cos.COSName.LENGTH)) resources.put(name, replacement)
                                } finally { if (resized !== bitmap) resized.recycle() }
                            } finally { bitmap.recycle() }
                        }
                    }
                }
                for (page in doc.pages) optimize(page.resources)
                doc.save(candidate)
            }
            val chosen = if (candidate.length() in 1 until original.length()) candidate else original
            requireNotNull(context.contentResolver.openOutputStream(output, "wt")).use { out ->
                chosen.inputStream().use { it.copyTo(out) }
            }
            return original.length() to chosen.length()
        } finally { original.delete(); candidate.delete() }
    }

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
