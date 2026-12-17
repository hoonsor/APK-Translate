package com.hoonsor.screentranslate.agent

import org.json.JSONArray
import org.json.JSONObject
import tw.hoonsor.agent.HoonsorAgent

/**
 * 螢幕翻譯 Agent API 的動作清單（describe 的內容）。不依賴 Android，JVM 測試會和 docs/agent-manifest.json 比對
 * （manifest 裡標 "status": "planned" 的是還沒實作的規劃動作，不在 describe 裡）。
 * 改動作前先讀語音總控 docs/AGENT_PROTOCOL.md 第 5 節相容規則：只能新增動作與選填參數，不能改名或刪除。
 */
object AgentCatalog {
    const val PACKAGE = "com.hoonsor.screentranslate"
    const val APP = "螢幕翻譯"
    const val DESCRIPTION = "點一下浮動小圓點，把手機畫面上的外文（英文漫畫、網頁）翻成繁體中文並蓋在原文位置。"

    /** 動作名稱：呼叫端（桌面儀表板等）會記住，只能新增，不能改名 */
    const val OVERLAY_LIST = "overlay_list"
    const val OVERLAY_SET = "overlay_set"

    /** 浮動視窗代號（只用 a-z0-9_）。新增浮動視窗時加在後面，overlay_set 的 enum 會跟著變 */
    const val OVERLAY_BUBBLE = "bubble"

    /** 代號 → 顯示名稱（4–8 字） */
    val overlays: Map<String, String> = linkedMapOf(OVERLAY_BUBBLE to "翻譯小圓點")

    private fun noParams() = JSONObject().put("type", "object").put("properties", JSONObject())

    /**
     * 約定「浮動視窗開關」（2026-12-18）：external＝給桌面儀表板等其他 App 呼叫，
     * 語音總控不給 AI 看、使用說明書不收錄。共用 SDK 沒有這個參數，所以在產生的 JSONObject 上自己加。
     */
    private fun JSONObject.external(): JSONObject = put("external", true)

    val actions: List<JSONObject> = listOf(
        HoonsorAgent.action(
            OVERLAY_LIST, "列出浮動視窗",
            "列出螢幕翻譯的浮動視窗（目前只有翻譯小圓點）、現在開或關、能不能開；不能開時說明要先開哪個權限。只查詢，不會改變任何東西。",
            "read", noParams(),
            listOf("翻譯小圓點有開嗎", "螢幕翻譯的浮動視窗現在怎樣"),
        ).external(),
        HoonsorAgent.action(
            OVERLAY_SET, "開關浮動視窗",
            "打開或關閉螢幕翻譯的浮動視窗（等同快速設定面板的開關）；不給 on 就切換。需要螢幕翻譯的無障礙服務已開啟。",
            "reversible",
            JSONObject().put("type", "object").put(
                "properties",
                JSONObject()
                    .put(
                        "id",
                        JSONObject().put("type", "string").put("enum", JSONArray(overlays.keys.toList()))
                            .put("description", "浮動視窗代號：bubble＝翻譯小圓點"),
                    )
                    .put("on", JSONObject().put("type", "boolean").put("description", "true＝打開、false＝關閉；不給＝切換")),
            ).put("required", JSONArray().put("id")),
            listOf("打開翻譯小圓點", "把翻譯小圓點關掉", "切換翻譯小圓點"),
        ).external(),
    )

    fun describe(version: String): JSONObject = HoonsorAgent.describe(APP, PACKAGE, version, DESCRIPTION, actions)
}
