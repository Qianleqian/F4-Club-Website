package edu.campus

import edu.campus.service.ActivityTranslation
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ActivityTranslationTest {
    @Test fun `chunks long text and caches successful translations`() {
        val inputs = mutableListOf<String>()
        val service = ActivityTranslation { input -> inputs.add(input); "translated" }
        val text = "测".repeat(150) + "。\n第二段。"
        assertEquals("translated translated\ntranslated", service.translate(text))
        assertTrue(inputs.all { it.toByteArray(Charsets.UTF_8).size <= 500 && !it.contains('\n') })
        val count = inputs.size
        assertEquals("translated translated\ntranslated", service.translate(text))
        assertEquals(count, inputs.size)
        assertEquals("English only", service.translate("English only"))
    }

    @Test fun `translation failure returns no partial text and can retry`() {
        var calls = 0
        val service = ActivityTranslation { calls++; if (calls == 1) null else "Working" }
        assertNull(service.translate("中文内容"))
        assertEquals("Working", service.translate("中文内容"))
    }
}
