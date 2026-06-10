package com.example.sooul.utils

import android.content.Context
import com.example.sooul.data.model.Appointment
import com.example.sooul.data.model.MoodEntry
import java.io.File

class ExportManager(private val context: Context) {
    fun exportMoodToCsv(entries: List<MoodEntry>): File {
        val rows = entries.joinToString("\n") { "${it.id},${it.score},\"${it.note}\",${it.date}" }
        return writeFile("sooul_mood.csv", "id,moodScore,note,createdAt\n$rows")
    }

    fun exportAppointmentsToCsv(appointments: List<Appointment>): File {
        val rows = appointments.joinToString("\n") { "${it.localId},${it.therapistId},${it.date},${if (it.isSynced) "SYNCED" else "PENDING"},\"${it.format}\"" }
        return writeFile("sooul_appointments.csv", "id,therapistId,appointmentDate,status,note\n$rows")
    }

    fun exportJournalToCsv(rows: List<Map<String, String>>): File {
        val csvRows = rows.joinToString("\n") { "\"${it["id"]}\",\"${it["title"]}\",\"${it["content"]}\",\"${it["createdAt"]}\"" }
        return writeFile("sooul_journal.csv", "id,title,content,createdAt\n$csvRows")
    }

    private fun writeFile(name: String, content: String): File {
        val file = File(context.getExternalFilesDir(null), name)
        file.writeText(content)
        return file
    }
}

