package edu.campus

import edu.campus.tools.mergeDemoState
import java.time.LocalDateTime
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertFailsWith

class LeedsDemoImportTest {
    private val existing = """{"users":[{"id":"old","username":"old","name":"原账号","passwordHash":"hash","role":"STUDENT"}],"clubs":[]}"""
    private val sample = """{"generatedAt":"2026-12-01T12:00","state":{"users":[{"id":"leeds-demo-2026-user","username":"student1","name":"学生1","passwordHash":"hash","role":"STUDENT"}],"clubs":[]}}"""

    @Test fun `merge keeps existing data and blocks repeated imports`() {
        val result = mergeDemoState(existing, sample, LocalDateTime.parse("2026-12-02T12:00"))
        assertContains(result, "原账号")
        assertContains(result, "student1")
        assertFailsWith<IllegalArgumentException> { mergeDemoState(result, sample, LocalDateTime.parse("2026-12-02T12:00")) }
    }

    @Test fun `refuses existing login names regardless of case`() {
        val collision = existing.replace("\"username\":\"old\"", "\"username\":\"STUDENT1\"")
        assertFailsWith<IllegalArgumentException> { mergeDemoState(collision, sample, LocalDateTime.parse("2026-12-02T12:00")) }
    }
}
