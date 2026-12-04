package com.hoonsor.screentranslate

import tw.hoonsor.log.HLog
import android.content.Context
import org.json.JSONObject
import tw.hoonsor.backup.AutoBackup
import java.io.InputStream
import java.io.OutputStream

/**
 * 設定備份（每日自動備份與「從備份檔還原」共用同一個格式）。
 *
 * 內容：SharedPreferences `settings` 的全部項目，**API key（`*_key`）不備份**，還原時也不動 API key。
 * 格式（JSON，UTF-8）：
 * ```
 * {"app":"ScreenTranslate","format":1,"settings":{"mode":{"type":"string","value":"FAST"}, ...}}
 * ```
 * 依 key 排序、不寫匯出時間：內容沒變時輸出的位元組完全相同（AutoBackup 用 SHA-256 判斷要不要另存）。
 */
object SettingsBackup {
    const val PREFS = "settings"
    const val FORMAT = 1

    /** API key 不備份、不還原 */
    fun isSecret(key: String): Boolean = key.endsWith("_key")

    /** 純函式：設定 → JSON 文字（可重現，JVM 可測） */
    fun encode(all: Map<String, *>): String = buildString {
        append("{\"app\":\"ScreenTranslate\",\"format\":").append(FORMAT).append(",\"settings\":{")
        val entries = all.filterKeys { !isSecret(it) }.entries
            .filter { it.value != null && typeOf(it.value) != null }
            .sortedBy { it.key }
        entries.forEachIndexed { i, (k, v) ->
            if (i > 0) append(',')
            append(JSONObject.quote(k)).append(":{\"type\":\"").append(typeOf(v)).append("\",\"value\":")
            when (v) {
                is String -> append(JSONObject.quote(v))
                is Boolean, is Int, is Long -> append(v.toString())
                is Float -> append(JSONObject.quote(v.toString())) // 字串存，避免浮點數格式差異
                is Set<*> -> append(org.json.JSONArray(v.map { it.toString() }.sorted()).toString())
            }
            append('}')
        }
        append("}}\n")
    }

    private fun typeOf(v: Any?): String? = when (v) {
        is String -> "string"
        is Boolean -> "boolean"
        is Int -> "int"
        is Long -> "long"
        is Float -> "float"
        is Set<*> -> "set"
        else -> null
    }

    /** 純函式：JSON 文字 → 設定（略過 API key 與看不懂的項目）；格式不對時丟例外 */
    fun decode(text: String): Map<String, Any> {
        val root = JSONObject(text)
        require(root.optString("app") == "ScreenTranslate") { "這不是螢幕翻譯的備份檔" }
        val s = root.optJSONObject("settings") ?: throw IllegalArgumentException("備份檔缺少 settings")
        val out = LinkedHashMap<String, Any>()
        s.keys().forEach { k ->
            if (isSecret(k)) return@forEach
            val e = s.optJSONObject(k) ?: return@forEach
            val v: Any? = when (e.optString("type")) {
                "string" -> e.optString("value")
                "boolean" -> e.optBoolean("value")
                "int" -> e.optInt("value")
                "long" -> e.optLong("value")
                "float" -> e.optString("value").toFloatOrNull()
                "set" -> e.optJSONArray("value")?.let { a -> (0 until a.length()).map { a.optString(it) }.toSet() }
                else -> null
            }
            if (v != null) out[k] = v
        }
        return out
    }

    fun export(context: Context, out: OutputStream) {
        val sp = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        out.write(encode(sp.all).toByteArray(Charsets.UTF_8))
    }

    /** 用備份檔取代目前設定（API key 保留）；回傳還原的項目數 */
    fun import(context: Context, input: InputStream): Int {
        val map = decode(input.readBytes().toString(Charsets.UTF_8))
        val sp = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val ed = sp.edit()
        sp.all.keys.filterNot { isSecret(it) }.forEach { ed.remove(it) }
        map.forEach { (k, v) ->
            @Suppress("UNCHECKED_CAST")
            when (v) {
                is String -> ed.putString(k, v)
                is Boolean -> ed.putBoolean(k, v)
                is Int -> ed.putInt(k, v)
                is Long -> ed.putLong(k, v)
                is Float -> ed.putFloat(k, v)
                is Set<*> -> ed.putStringSet(k, v as Set<String>)
            }
        }
        ed.commit()
        HLog.i("Backup", "從備份檔還原 ${map.size} 項設定")
        return map.size
    }
}

/** 每日自動備份的來源（AndroidManifest meta-data `tw.hoonsor.backup.SOURCE` 指向這裡） */
class ScreenTranslateBackupSource : AutoBackup.Source {
    override fun appName(): String = "ScreenTranslate"
    override fun extension(): String = "json"
    override fun mimeType(): String = "application/json"
    override fun write(context: Context, out: OutputStream) = SettingsBackup.export(context, out)
}
