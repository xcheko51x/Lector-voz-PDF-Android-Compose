package com.example.lectorvozpdf.viewmodel

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel

class PdfViewModel: ViewModel() {
    val pages = mutableStateOf<List<String>>(emptyList())
    val currentPage = mutableStateOf(0)
    val isPaused = mutableStateOf(false)

    fun setPages(list: List<String>) {
        pages.value = list
        currentPage.value = 0
    }

    fun nextPage() {
        if (currentPage.value < pages.value.lastIndex) {
            currentPage.value++
        }
    }

    fun goToStart() {
        currentPage.value = 0
    }

    fun togglePause() {
        isPaused.value = !isPaused.value
    }

    fun getCurrentText(): String {
        return pages.value.getOrElse(currentPage.value) { "" }
    }
}