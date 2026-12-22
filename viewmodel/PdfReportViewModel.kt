package com.example.pw24.viewmodel

import android.app.Application
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.pw24.data.SubstationNodeMetric
import com.example.pw24.data.SubstationPdfComposer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PdfReportViewModel(application: Application) : AndroidViewModel(application) {
    private val composer = SubstationPdfComposer(application)

    private val _metrics = MutableStateFlow(
        listOf(
            SubstationNodeMetric("Трансформатор Т1", 34.5, 110.4, "Навантаження"),
            SubstationNodeMetric("Фідер-1 Північ", 12.8, 10.2, "Норма"),
            SubstationNodeMetric("Фідер-2 Завод", 24.1, 10.1, "Норма"),
            SubstationNodeMetric("АВР Резерв", 4.6, 10.3, "Чергування")
        )
    )
    val metrics: StateFlow<List<SubstationNodeMetric>> = _metrics.asStateFlow()

    private val _renderedPages = MutableStateFlow<List<Bitmap>>(emptyList())
    val renderedPages: StateFlow<List<Bitmap>> = _renderedPages.asStateFlow()

    private val _isGenerating = MutableStateFlow(false)
    val isGenerating: StateFlow<Boolean> = _isGenerating.asStateFlow()

    private val _statusMessage = MutableStateFlow("Оберіть режим формування PDF-звіту")
    val statusMessage: StateFlow<String> = _statusMessage.asStateFlow()

    fun addCustomMetric(name: String, powerText: String, voltageText: String) {
        val mw = powerText.toDoubleOrNull()
        val kv = voltageText.toDoubleOrNull()
        if (name.isBlank() || mw == null || kv == null || mw < 0 || kv <= 0) {
            _statusMessage.value = "Введіть коректну назву, МВт та кВ"
            return
        }
        val status = if (mw > 30.0) "Перевантаження" else "Норма"
        _metrics.value = _metrics.value + SubstationNodeMetric(name.trim(), mw, kv, status)
        _statusMessage.value = "Додано рядок до звіту"
    }

    fun buildBasicPdf() {
        runPdfTask { composer.generateBasicPdf(_metrics.value) }
    }

    fun buildStyledChartPdf() {
        runPdfTask { composer.generateStyledWithChartPdf(_metrics.value) }
    }

    fun buildMultiPagePdf(title: String, engineer: String, notes: String) {
        runPdfTask { composer.generateMultiPageReport(title, engineer, notes, _metrics.value) }
    }

    private fun runPdfTask(block: suspend () -> Result<java.io.File>) {
        viewModelScope.launch {
            _isGenerating.value = true
            block()
                .onSuccess { file ->
                    val pages = composer.renderPdfPages(file)
                    _renderedPages.value = pages
                    _statusMessage.value = "PDF збережено: ${file.name} (${pages.size} стор., ${file.length() / 1024} КБ)"
                }
                .onFailure { _statusMessage.value = "Помилка PDF: ${it.message}" }
            _isGenerating.value = false
        }
    }
}