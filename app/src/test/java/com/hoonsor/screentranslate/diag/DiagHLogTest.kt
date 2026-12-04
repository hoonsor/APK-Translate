package com.hoonsor.screentranslate.diag

import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DiagHLogTest {

    @Test fun translate_okWithFailedCall_hasNoScreenText() {
        val d = JSONObject().put("source", "tap").put("mode", "FAST").put("outcome", "ok").put("total_ms", 1500)
            .put("items", 4).put("fallback_used", true)
            .put("texts", JSONArray().put(JSONObject().put("src", "SECRET ORIGINAL").put("zh", "秘密譯文")))
            .put("calls", JSONArray()
                .put(JSONObject().put("provider", "Groq").put("model", "m1").put("ok", false).put("http", 429).put("error", "rate limit").put("total_ms", 300)
                    .put("reply", "模型回覆全文"))
                .put(JSONObject().put("provider", "MiniMax").put("model", "m2").put("ok", true).put("total_ms", 1100)))
        val l = DiagHLog.summarize("translate", d)!!
        assertEquals('I', l.level)
        assertEquals("Translate", l.tag)
        assertTrue(l.msg, l.msg.contains("ok 1500 ms"))
        assertTrue(l.msg, l.msg.contains("4 段"))
        assertTrue(l.msg, l.msg.contains("Groq/m1 ✗ HTTP 429 rate limit 300 ms"))
        assertTrue(l.msg, l.msg.contains("MiniMax/m2 ok 1100 ms"))
        assertFalse(l.msg.contains("SECRET"))
        assertFalse(l.msg.contains("秘密"))
        assertFalse(l.msg.contains("模型回覆"))
    }

    @Test fun translate_errorLevels() {
        val err = JSONObject().put("outcome", "error").put("error", "逾時").put("total_ms", 60000)
        assertEquals('E', DiagHLog.summarize("translate", err)!!.level)
        val cap = JSONObject().put("outcome", "capture_failed").put("error", "這個畫面禁止截圖")
        assertEquals('W', DiagHLog.summarize("translate", cap)!!.level)
    }

    @Test fun llmFailure_isWarning() {
        val d = JSONObject().put("purpose", "test").put("provider", "Gemini").put("ok", false).put("error", "HTTP 401").put("total_ms", 200)
        val l = DiagHLog.summarize("llm", d)!!
        assertEquals('W', l.level)
        assertTrue(l.msg, l.msg.startsWith("test：Gemini ✗"))
    }

    @Test fun unknownType_isSkipped() {
        assertNull(DiagHLog.summarize("other", JSONObject()))
    }
}
