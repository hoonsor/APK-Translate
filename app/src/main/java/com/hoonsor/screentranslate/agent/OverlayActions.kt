package com.hoonsor.screentranslate.agent

import org.json.JSONArray
import org.json.JSONObject
import tw.hoonsor.agent.HoonsorAgent
import java.util.concurrent.TimeoutException

/**
 * 小圓點開關的抽象：AgentProvider 用無障礙服務實作（在主執行緒做），JVM 測試用假的實作。
 * 每個方法都可能丟 [TimeoutException]（主執行緒 2 秒內沒處理完）。
 */
interface BubbleSwitch {
    /** 無障礙服務是否在執行（沒開就不能顯示小圓點） */
    fun serviceOn(): Boolean

    /** 小圓點現在是否顯示在畫面上；服務沒開時是 false */
    fun isOn(): Boolean

    /** 開或關小圓點（走快速設定磚同一個 setBubbleEnabled），回傳執行後的真實狀態；服務不在時回 null */
    fun set(on: Boolean): Boolean?
}

/**
 * overlay_list／overlay_set 的邏輯（純 Kotlin，JVM 可測）。
 * summary 與 error.message 可能被唸出來或顯示在桌面儀表板上，寫一句台灣口語。
 */
class OverlayActions(private val bubble: BubbleSwitch) {

    companion object {
        /** ready=false 時的原因；側載 App 的無障礙權限是受限設定（AGENTS.md 坑 10） */
        const val REASON_SERVICE_OFF =
            "螢幕翻譯的無障礙服務還沒開：到手機的無障礙設定開啟「螢幕翻譯（截圖與浮動按鈕）」；" +
                "側載的 App 要先在應用程式資訊右上角選單「允許受限設定」。"
        private const val TIMEOUT_MESSAGE = "螢幕翻譯忙不過來，2 秒內沒處理完，再試一次。"
    }

    fun list(): JSONObject {
        val ready: Boolean
        val on: Boolean
        try {
            ready = bubble.serviceOn()
            on = ready && bubble.isOn()
        } catch (e: TimeoutException) {
            return HoonsorAgent.fail(HoonsorAgent.INTERNAL, TIMEOUT_MESSAGE)
        }
        val title = AgentCatalog.overlays.getValue(AgentCatalog.OVERLAY_BUBBLE)
        val item = JSONObject().put("id", AgentCatalog.OVERLAY_BUBBLE).put("title", title).put("on", on).put("ready", ready)
        if (!ready) item.put("reason", REASON_SERVICE_OFF)
        val summary = when {
            on -> "${title}開著"
            ready -> "${title}關著"
            else -> "${title}關著，無障礙服務還沒開"
        }
        return HoonsorAgent.ok(summary, JSONObject().put("overlays", JSONArray().put(item)))
    }

    fun set(params: JSONObject, dryRun: Boolean = false): JSONObject {
        val id = params.opt("id") as? String
            ?: return HoonsorAgent.fail(HoonsorAgent.INVALID_PARAMS, "要指定浮動視窗代號 id，例如 bubble（翻譯小圓點）。")
        val title = AgentCatalog.overlays[id]
            ?: return HoonsorAgent.fail(
                HoonsorAgent.NOT_FOUND,
                "螢幕翻譯沒有叫 $id 的浮動視窗，可以用的是：${AgentCatalog.overlays.keys.joinToString("、")}。",
            )
        val wanted: Boolean? = when (val raw = params.opt("on")) {
            null, JSONObject.NULL -> null
            is Boolean -> raw
            else -> return HoonsorAgent.fail(HoonsorAgent.INVALID_PARAMS, "on 要是 true（打開）或 false（關閉），不給就是切換。")
        }
        return try {
            val serviceOn = bubble.serviceOn()
            val before = serviceOn && bubble.isOn()
            val target = wanted ?: !before
            if (target == before) {
                // 已經是要求的狀態：直接成功，不動任何東西，所以沒有 undo
                return HoonsorAgent.ok("${title}本來就${if (before) "開著" else "關著"}", result(id, before))
            }
            if (!serviceOn) return HoonsorAgent.fail(HoonsorAgent.PERMISSION_DENIED, REASON_SERVICE_OFF)
            if (dryRun) return HoonsorAgent.ok("會把${title}${if (target) "打開" else "關掉"}（試跑，沒有真的動）", result(id, before))
            val after = bubble.set(target)
                ?: return HoonsorAgent.fail(HoonsorAgent.PERMISSION_DENIED, REASON_SERVICE_OFF)
            if (after != target) {
                HoonsorAgent.fail(
                    HoonsorAgent.INTERNAL,
                    "${title}沒有${if (target) "打開" else "關掉"}，請打開螢幕翻譯看設定頁的問題排查紀錄。",
                    result(id, after),
                )
            } else {
                HoonsorAgent.ok(
                    "${title}已${if (after) "打開" else "關閉"}",
                    result(id, after),
                    undoAction = AgentCatalog.OVERLAY_SET,
                    undoParams = JSONObject().put("id", id).put("on", !after),
                )
            }
        } catch (e: TimeoutException) {
            HoonsorAgent.fail(HoonsorAgent.INTERNAL, TIMEOUT_MESSAGE)
        }
    }

    private fun result(id: String, on: Boolean) = JSONObject().put("id", id).put("on", on)
}
