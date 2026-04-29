package com.example.lectorvozpdf.utils

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.text.PDFTextStripper

object PdfUtils {

    fun getFileName(context: Context, uri: Uri): String {
        var name = "Archivo desconocido"

        val cursor = context.contentResolver.query(uri, null, null, null, null)
        cursor?.use {
            val index = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (index != -1 && it.moveToFirst()) {
                name = it.getString(index)
            }
        }

        return name
    }

    fun extractTextByPages(context: Context, uri: Uri): List<String> {
        PDFBoxResourceLoader.init(context)

        val inputStream = context.contentResolver.openInputStream(uri)
        val document = PDDocument.load(inputStream)

        val pages = mutableListOf<String>()
        val stripper = PDFTextStripper()

        for (page in 1..document.numberOfPages) {
            stripper.startPage = page
            stripper.endPage = page
            pages.add(stripper.getText(document))
        }

        document.close()
        return pages
    }
}