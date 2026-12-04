package com.chemomate.app.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.tasks.await

object PdfTextExtractor {

    suspend fun extractText(context: Context, uri: Uri): String {
        val parcelFd = context.contentResolver.openFileDescriptor(uri, "r")
            ?: throw Exception("Cannot open PDF file")

        val renderer = PdfRenderer(parcelFd)
        val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
        val allText = StringBuilder()

        val pageCount = renderer.pageCount.coerceAtMost(10)
        for (i in 0 until pageCount) {
            val page = renderer.openPage(i)
            val bitmap = Bitmap.createBitmap(page.width * 2, page.height * 2, Bitmap.Config.ARGB_8888)
            page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
            page.close()

            val image = InputImage.fromBitmap(bitmap, 0)
            val result = recognizer.process(image).await()
            if (result.text.isNotBlank()) {
                allText.appendLine(result.text)
                allText.appendLine()
            }
            bitmap.recycle()
        }

        renderer.close()
        parcelFd.close()
        return allText.toString().trim()
    }
}
