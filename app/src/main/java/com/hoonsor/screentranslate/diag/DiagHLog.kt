package com.hoonsor.screentranslate.diag

import org.json.JSONArray
import org.json.JSONObject

/**
 * 診斷事件（diag/）→ 問題排查紀錄（HLog）的一行摘要。
 *
 * 只寫結果、耗時、引擎與錯誤，不寫原文、譯文、模型回覆（就算「紀錄包含畫面原文與譯文」開著也不寫）；
 * 完整事件仍在 diag JSONL，匯出時由 [com.hoonsor.screentranslate.App] 用 HLog.addSection 附上。
 * 純 Kotlin＋org.json，可在 JVM 單元測試。
 */
object DiagHLog {

    /** level：'I'／'W'／'E'；回傳 null 表示這類事件不寫 HLog */
    data class Line(val level: Char, val tag: String, val msg: String)

    fun summarize(type: String, data: JSONObject): Line? = when (type) {
        "translate" -> translate(data)
        "llm" -> llm(data)
        "probe" -> Line('I', "Probe", "檢測所有引擎完成：${calls(data.optJSONArray("calls"))}".trimEnd('：'))
        "error" -> Line('E', "Diag", "${data.optString("where")}：${data.optString("error")}")
        else -> null
    }

    private fun translate(d: JSONObject): Line {
        val outcome = d.optString("outcome", "?")
        val level = when (outcome) {
            "ok", "empty", "cancelled" -> 'I'
            "capture_failed" -> 'W'
            else -> 'E'
        }
        val parts = ArrayList<String>()
        parts += "翻譯（${d.optString("source", "?")}，${d.optString("mode", "?")}）$outcome ${d.optLong("total_ms")} ms"
        if (d.has("items")) parts += "${d.optInt("items")} 段"
        if (d.optBoolean("cache_hit")) parts += "快取"
        if (d.optBoolean("fallback_used")) parts += "改用備援"
        if (d.optBoolean("comic_timed_out")) parts += "視覺模型逾時"
        if (d.optBoolean("capture_retry")) parts += "截圖重試"
        d.optString("error").takeIf { it.isNotBlank() }?.let { parts += "錯誤：${it.take(200)}" }
        val c = calls(d.optJSONArray("calls"))
        if (c.isNotEmpty()) parts += "呼叫：$c"
        return Line(level, "Translate", parts.joinToString("，"))
    }

    private fun llm(d: JSONObject): Line {
        val ok = d.optBoolean("ok")
        return Line(if (ok) 'I' else 'W', "Engine", "${d.optString("purpose", "?")}：${call(d)}")
    }

    /** 例：「Groq ✗ HTTP 429 rate limit 812 ms、MiniMax ok 7800 ms」 */
    fun calls(arr: JSONArray?): String {
        if (arr == null) return ""
        return (0 until arr.length()).mapNotNull { arr.optJSONObject(it) }.joinToString("、") { call(it) }
    }

    private fun call(c: JSONObject): String = buildString {
        append(c.optString("provider", "?"))
        c.optString("model").takeIf { it.isNotBlank() }?.let { append("/").append(it) }
        if (c.optBoolean("ok")) {
            append(" ok")
        } else {
            append(" ✗")
            c.optInt("http", 0).takeIf { it > 0 }?.let { append(" HTTP ").append(it) }
            c.optString("error").takeIf { it.isNotBlank() }?.let { append(" ").append(it.take(160)) }
        }
        append(" ").append(c.optLong("total_ms")).append(" ms")
    }
}
