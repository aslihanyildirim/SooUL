package com.example.sooul.utils

import com.example.sooul.data.model.MoodEntry
import java.time.LocalDate

data class MoodInsight(
    val title: String,
    val message: String,
    val type: String,
    val createdAt: String = LocalDate.now().toString()
)

class MoodInsightEngine {
    fun analyze(entries: List<MoodEntry>): MoodInsight {
        if (entries.isEmpty()) {
            return MoodInsight("Veri bekleniyor", "Mood kaydı ekledikçe trend analizi burada görünür.", "empty")
        }
        val today = LocalDate.now()
        val last7 = entries.filter { LocalDate.parse(it.date) >= today.minusDays(6) }
        val previous7 = entries.filter {
            val date = LocalDate.parse(it.date)
            date >= today.minusDays(13) && date < today.minusDays(6)
        }
        val currentAvg = last7.map { it.score }.averageOrZero()
        val previousAvg = previous7.map { it.score }.averageOrZero()
        return when {
            last7.size >= 5 -> MoodInsight("Düzenli takip", "Son 7 günde düzenli kayıt oluşturmuşsun.", "consistency")
            previous7.isNotEmpty() && currentAvg > previousAvg + 0.5 -> MoodInsight("Yükselen trend", "Bu hafta ruh halin geçen haftaya göre daha olumlu görünüyor.", "positive")
            previous7.isNotEmpty() && currentAvg < previousAvg - 0.5 -> MoodInsight("Nazik mola", "Son günlerde mood skorunda düşüş var, dinlenmeye zaman ayırabilirsin.", "warning")
            else -> MoodInsight("Dengeli seyir", "Mood kayıtların dengeli ilerliyor.", "neutral")
        }
    }

    private fun List<Int>.averageOrZero(): Double = if (isEmpty()) 0.0 else average()
}

