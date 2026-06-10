package com.example.sooul

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class ReportReadinessTest {

    @Test
    fun rlsCheckSqlCoversApplicationTables() {
        val sql = readWorkspaceFile("docs/supabase_rls_check.sql")

        listOf(
            "profiles",
            "therapists",
            "therapist_availability",
            "appointments",
            "mood_entries",
            "support_categories",
            "support_tips",
            "daily_stories",
            "user_login_events"
        ).forEach { table ->
            assertTrue("RLS check should include $table", sql.contains(table))
        }

        assertTrue(sql.contains("rowsecurity"))
        assertTrue(sql.contains("pg_policies"))
    }

    @Test
    fun reportSecurityChecklistDoesNotExposeApiKeyValue() {
        val reportNote = readWorkspaceFile("docs/report_security_checklist.md")

        assertTrue(reportNote.contains("maskeli"))
        assertFalse(reportNote.contains("sb_publishable_"))
        assertFalse(reportNote.contains("eyJ"))
    }

    @Test
    fun authScreenUsesCorrectBrandName() {
        val html = readWorkspaceFile("app/src/main/assets/web/index.html")

        assertTrue(html.contains("SOOUL"))
        assertFalse(html.contains(">SOUL<"))
    }

    private fun readWorkspaceFile(path: String): String {
        val root = generateSequence(File(System.getProperty("user.dir") ?: ".")) { it.parentFile }
            .first { File(it, path).exists() }
        return File(root, path).readText()
    }
}
