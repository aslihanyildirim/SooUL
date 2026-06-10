package com.example.sooul.utils

import android.content.Context
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import com.example.sooul.data.model.Appointment
import com.example.sooul.data.model.MoodEntry
import java.io.File
import java.time.LocalDate

class MonthlyReportPdfGenerator(private val context: Context) {
    fun generateMonthlyReport(
        userName: String,
        moodEntries: List<MoodEntry>,
        appointments: List<Appointment>,
        insights: List<MoodInsight>
    ): File {
        val document = PdfDocument()
        val page = document.startPage(PdfDocument.PageInfo.Builder(595, 842, 1).create())
        val paint = Paint().apply { textSize = 18f }
        val small = Paint().apply { textSize = 13f }
        val scores = moodEntries.map { it.score }
        val avg = if (scores.isEmpty()) 0.0 else scores.average()
        var y = 48f
        page.canvas.drawText("SOOUL Aylık Rapor", 40f, y, paint)
        y += 34f
        listOf(
            "Kullanıcı: $userName",
            "Rapor tarihi: ${LocalDate.now()}",
            "Aylık ortalama mood: ${"%.1f".format(avg)}",
            "En yüksek mood: ${scores.maxOrNull() ?: "-"}",
            "En düşük mood: ${scores.minOrNull() ?: "-"}",
            "Toplam mood kaydı: ${moodEntries.size}",
            "Toplam randevu: ${appointments.size}",
            "Mood yorumu: ${insights.firstOrNull()?.message ?: "-"}"
        ).forEach {
            page.canvas.drawText(it, 40f, y, small)
            y += 24f
        }
        document.finishPage(page)
        val file = File(context.getExternalFilesDir(null), "sooul_monthly_report.pdf")
        file.outputStream().use(document::writeTo)
        document.close()
        return file
    }
}

