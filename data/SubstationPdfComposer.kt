package com.example.pw24.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

data class SubstationNodeMetric(
    val nodeName: String,
    val powerMw: Double,
    val voltageKv: Double,
    val status: String
)

/**
 * Генератор PDF-звітів про стан підстанції на базі android.graphics.pdf.PdfDocument.
 * Формує таблиці, стилізовані заголовки, графіки навантаження та багатосторінкові звіти.
 */
class SubstationPdfComposer(private val context: Context) {

    private val reportsDir = File(context.filesDir, "pdf_reports").apply { mkdirs() }

    suspend fun generateBasicPdf(metrics: List<SubstationNodeMetric>): Result<File> =
        withContext(Dispatchers.IO) {
            runCatching {
                val doc = PdfDocument()
                val page = doc.startPage(PdfDocument.PageInfo.Builder(595, 842, 1).create())
                val c = page.canvas

                val titlePaint = Paint().apply { textSize = 20f; typeface = Typeface.DEFAULT_BOLD; color = Color.BLACK }
                val textPaint = Paint().apply { textSize = 13f; color = Color.DKGRAY }
                val linePaint = Paint().apply { color = Color.GRAY; strokeWidth = 1.5f }

                c.drawText("Звіт стану підстанції АУ-17 (Базовий)", 40f, 55f, titlePaint)
                c.drawText("Пояснення: перелік актуальних показників потужності та напруги.", 40f, 82f, textPaint)

                var y = 125f
                c.drawLine(40f, y - 18f, 555f, y - 18f, linePaint)
                c.drawText("Вузол", 45f, y, titlePaint.apply { textSize = 13f })
                c.drawText("МВт", 280f, y, titlePaint)
                c.drawText("кВ", 360f, y, titlePaint)
                c.drawText("Статус", 435f, y, titlePaint)
                y += 12f
                c.drawLine(40f, y, 555f, y, linePaint)
                y += 22f

                metrics.forEach { m ->
                    c.drawText(m.nodeName, 45f, y, textPaint)
                    c.drawText(String.format("%.1f", m.powerMw), 280f, y, textPaint)
                    c.drawText(String.format("%.1f", m.voltageKv), 360f, y, textPaint)
                    c.drawText(m.status, 435f, y, textPaint)
                    y += 24f
                }

                doc.finishPage(page)
                val outFile = File(reportsDir, "report_basic.pdf")
                FileOutputStream(outFile).use { doc.writeTo(it) }
                doc.close()
                outFile
            }
        }

    suspend fun generateStyledWithChartPdf(metrics: List<SubstationNodeMetric>): Result<File> =
        withContext(Dispatchers.IO) {
            runCatching {
                val doc = PdfDocument()
                val page = doc.startPage(PdfDocument.PageInfo.Builder(595, 842, 1).create())
                val c = page.canvas

                drawBanner(c, "Аналітичний звіт підстанції АУ-17", "Стилізована таблиця + діаграма")
                val endY = drawStyledTable(c, metrics, startY = 120f)
                drawBarChartInPdf(c, metrics, topY = endY + 35f)

                doc.finishPage(page)
                val outFile = File(reportsDir, "report_styled_chart.pdf")
                FileOutputStream(outFile).use { doc.writeTo(it) }
                doc.close()
                outFile
            }
        }

    suspend fun generateMultiPageReport(
        reportTitle: String,
        engineerName: String,
        notes: String,
        metrics: List<SubstationNodeMetric>
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val doc = PdfDocument()

            // --- Сторінка 1: Титульний блок, вступ та таблиця показників ---
            val page1 = doc.startPage(PdfDocument.PageInfo.Builder(595, 842, 1).create())
            val c1 = page1.canvas
            drawBanner(c1, reportTitle.ifBlank { "Звіт підстанції АУ-17" }, "Інженер: ${engineerName.ifBlank { "Оператор" }}")
            val bodyPaint = Paint().apply { textSize = 13f; color = Color.DKGRAY }
            c1.drawText("Сумарне навантаження: ${String.format("%.1f", metrics.sumOf { it.powerMw })} МВт", 40f, 120f, bodyPaint)
            c1.drawText("Кількість вузлів у звіті: ${metrics.size}", 40f, 140f, bodyPaint)
            drawStyledTable(c1, metrics, startY = 170f)
            c1.drawText("Сторінка 1 з 2", 480f, 810f, bodyPaint)
            doc.finishPage(page1)

            // --- Сторінка 2: Діаграма навантаження та інженерні висновки ---
            val page2 = doc.startPage(PdfDocument.PageInfo.Builder(595, 842, 2).create())
            val c2 = page2.canvas
            drawBanner(c2, "Графічна аналітика та висновки", "Розділ 2 • Показники мережі")
            drawBarChartInPdf(c2, metrics, topY = 125f)

            val headPaint = Paint().apply { textSize = 15f; typeface = Typeface.DEFAULT_BOLD; color = Color.rgb(21, 101, 192) }
            c2.drawText("Коментар інженера:", 40f, 390f, headPaint)
            c2.drawText(notes.ifBlank { "Робота обладнання в межах допустимих норм." }, 40f, 418f, bodyPaint)
            c2.drawText("Сторінка 2 з 2", 480f, 810f, bodyPaint)
            doc.finishPage(page2)

            val outFile = File(reportsDir, "report_multipage_${System.currentTimeMillis()}.pdf")
            FileOutputStream(outFile).use { doc.writeTo(it) }
            doc.close()
            outFile
        }
    }

    private fun drawBanner(c: Canvas, title: String, subtitle: String) {
        c.drawRect(0f, 0f, 595f, 88f, Paint().apply { color = Color.rgb(21, 101, 192) })
        c.drawText(title, 40f, 42f, Paint().apply { color = Color.WHITE; textSize = 19f; typeface = Typeface.DEFAULT_BOLD })
        c.drawText(subtitle, 40f, 68f, Paint().apply { color = Color.rgb(220, 235, 255); textSize = 13f })
    }

    private fun drawStyledTable(c: Canvas, metrics: List<SubstationNodeMetric>, startY: Float): Float {
        val headerBg = Paint().apply { color = Color.rgb(227, 242, 253) }
        val headerText = Paint().apply { textSize = 12.5f; typeface = Typeface.DEFAULT_BOLD; color = Color.rgb(13, 71, 161) }
        val rowText = Paint().apply { textSize = 12f; color = Color.BLACK }
        val alertText = Paint().apply { textSize = 12f; color = Color.rgb(198, 40, 40); typeface = Typeface.DEFAULT_BOLD }
        val border = Paint().apply { color = Color.LTGRAY; style = Paint.Style.STROKE; strokeWidth = 1f }

        var y = startY
        c.drawRect(40f, y, 555f, y + 26f, headerBg)
        c.drawRect(40f, y, 555f, y + 26f, border)
        c.drawText("Енергооб'єкт", 48f, y + 18f, headerText)
        c.drawText("Потужність", 265f, y + 18f, headerText)
        c.drawText("Напруга", 365f, y + 18f, headerText)
        c.drawText("Стан", 450f, y + 18f, headerText)
        y += 26f

        metrics.forEach { m ->
            c.drawRect(40f, y, 555f, y + 24f, border)
            c.drawText(m.nodeName, 48f, y + 16f, rowText)
            c.drawText("${String.format("%.1f", m.powerMw)} МВт", 265f, y + 16f, rowText)
            c.drawText("${String.format("%.1f", m.voltageKv)} кВ", 365f, y + 16f, rowText)
            val isWarn = m.powerMw > 30.0
            c.drawText(m.status, 450f, y + 16f, if (isWarn) alertText else rowText)
            y += 24f
        }
        return y
    }

    private fun drawBarChartInPdf(c: Canvas, metrics: List<SubstationNodeMetric>, topY: Float) {
        if (metrics.isEmpty()) return
        val chartH = 180f
        val chartLeft = 50f
        val chartW = 495f
        val maxVal = (metrics.maxOf { it.powerMw } * 1.15).coerceAtLeast(10.0).toFloat()

        c.drawText("Діаграма навантаження по вузлах (МВт):", 40f, topY, Paint().apply { textSize = 14f; typeface = Typeface.DEFAULT_BOLD })
        val baseLineY = topY + 25f + chartH
        c.drawLine(chartLeft, baseLineY, chartLeft + chartW, baseLineY, Paint().apply { color = Color.DKGRAY; strokeWidth = 2f })

        val slotW = chartW / metrics.size
        val barW = slotW * 0.55f
        val labelPaint = Paint().apply { textSize = 10f; color = Color.DKGRAY }

        metrics.forEachIndexed { idx, m ->
            val barH = (m.powerMw.toFloat() / maxVal) * chartH
            val left = chartLeft + idx * slotW + (slotW - barW) / 2f
            val barPaint = Paint().apply {
                color = if (m.powerMw > 30.0) Color.rgb(216, 67, 21) else Color.rgb(0, 137, 123)
            }
            c.drawRect(left, baseLineY - barH, left + barW, baseLineY, barPaint)
            c.drawText("${String.format("%.1f", m.powerMw)}", left, baseLineY - barH - 5f, labelPaint)
            c.drawText(m.nodeName.take(11), left, baseLineY + 14f, labelPaint)
        }
    }

    suspend fun renderPdfPages(file: File): List<Bitmap> = withContext(Dispatchers.IO) {
        val bitmaps = mutableListOf<Bitmap>()
        runCatching {
            ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
                PdfRenderer(pfd).use { renderer ->
                    for (i in 0 until renderer.pageCount) {
                        renderer.openPage(i).use { page ->
                            val bmp = Bitmap.createBitmap(page.width, page.height, Bitmap.Config.ARGB_8888)
                            Canvas(bmp).drawColor(Color.WHITE)
                            page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                            bitmaps.add(bmp)
                        }
                    }
                }
            }
        }
        bitmaps
    }
}