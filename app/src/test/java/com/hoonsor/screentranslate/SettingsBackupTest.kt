package com.hoonsor.screentranslate

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SettingsBackupTest {

    private val sample: Map<String, Any?> = linkedMapOf(
        "mode" to "COMIC",
        "GROQ_key" to "gsk_secretsecretsecret",
        "MINIMAX_key" to "sk-another-secret",
        "bubble_alpha" to 0.85f,
        "bubble_size" to 46,
        "auto_after_swipe" to true,
        "GROQ_extra" to """{"reasoning_effort":"low"}""",
        "big" to 1234567890123L,
        "tags" to setOf("b", "a"),
    )

    @Test fun encode_excludesApiKeys() {
        val text = SettingsBackup.encode(sample)
        assertFalse(text.contains("_key"))
        assertFalse(text.contains("secret"))
    }

    @Test fun encode_isReproducibleRegardlessOfMapOrder() {
        val reversed = LinkedHashMap<String, Any?>().apply { sample.entries.reversed().forEach { put(it.key, it.value) } }
        assertEquals(SettingsBackup.encode(sample), SettingsBackup.encode(reversed))
    }

    @Test fun roundTrip_keepsTypesAndValues() {
        val back = SettingsBackup.decode(SettingsBackup.encode(sample))
        assertEquals("COMIC", back["mode"])
        assertEquals(0.85f, back["bubble_alpha"])
        assertEquals(46, back["bubble_size"])
        assertEquals(true, back["auto_after_swipe"])
        assertEquals("""{"reasoning_effort":"low"}""", back["GROQ_extra"])
        assertEquals(1234567890123L, back["big"])
        assertEquals(setOf("a", "b"), back["tags"])
        assertFalse(back.keys.any { it.endsWith("_key") })
        assertEquals(7, back.size)
    }

    @Test fun decode_ignoresKeysSmuggledIntoBackup() {
        val text = """{"app":"ScreenTranslate","format":1,"settings":{"GROQ_key":{"type":"string","value":"x"},"mode":{"type":"string","value":"FAST"}}}"""
        val back = SettingsBackup.decode(text)
        assertEquals(mapOf("mode" to "FAST"), back)
    }

    @Test fun decode_rejectsOtherApps() {
        val r = runCatching { SettingsBackup.decode("""{"app":"VoiceHub","settings":{}}""") }
        assertTrue(r.isFailure)
    }
}
