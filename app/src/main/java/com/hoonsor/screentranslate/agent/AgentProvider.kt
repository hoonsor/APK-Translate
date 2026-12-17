package com.hoonsor.screentranslate.agent

import android.os.Handler
import android.os.Looper
import com.hoonsor.screentranslate.BuildConfig
import com.hoonsor.screentranslate.TranslatorAccessibilityService
import org.json.JSONArray
import org.json.JSONObject
import tw.hoonsor.agent.AgentRequest
import tw.hoonsor.agent.HoonsorAgent
import tw.hoonsor.agent.HoonsorAgentProvider
import tw.hoonsor.log.HLog
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.TimeoutException
import java.util.concurrent.atomic.AtomicReference

/**
 * 螢幕翻譯的 Agent API。協定見語音總控 docs/AGENT_PROTOCOL.md，動作說明見 docs/AGENT_API.md。
 *
 * 目前只有「浮動視窗開關」約定（overlay_list、overlay_set，external），給 Hoonsor Launcher 的儀表板呼叫。
 * - 呼叫來自別的 App（Binder 執行緒）：碰小圓點（WindowManager addView／removeView）一律丟到主執行緒做，最多等 2 秒
 * - 開關走 TranslatorAccessibilityService.setBubbleEnabled，跟快速設定磚同一套邏輯與狀態（prefs.bubbleEnabled、Tile 會一起更新）
 * - ContentProvider 比 Application 先建立：這裡不依賴 App 的全域物件，服務用 TranslatorAccessibilityService.instance 取
 */
class AgentProvider : HoonsorAgentProvider() {
    private val main by lazy { Handler(Looper.getMainLooper()) }

    override fun describe(): JSONObject = AgentCatalog.describe(BuildConfig.VERSION_NAME)
        .put("package", context?.packageName ?: AgentCatalog.PACKAGE)

    override fun health(): JSONObject {
        val issues = JSONArray()
        if (TranslatorAccessibilityService.instance == null) issues.put("螢幕翻譯的無障礙服務還沒開，小圓點出不來")
        return JSONObject().put("ok", issues.length() == 0).put("issues", issues)
    }

    override fun execute(request: AgentRequest): JSONObject {
        val actions = OverlayActions(ServiceBubbleSwitch())
        val result = try {
            when (request.action) {
                AgentCatalog.OVERLAY_LIST -> actions.list()
                AgentCatalog.OVERLAY_SET -> actions.set(request.params, request.dryRun)
                else -> HoonsorAgent.fail(HoonsorAgent.NOT_FOUND, "螢幕翻譯沒有這個動作：${request.action}")
            }
        } catch (e: Exception) {
            runCatching { HLog.e("Agent", "execute ${request.action} 丟出例外", e) }
            throw e
        }
        // 問題排查紀錄：動作名＋結果碼；不記參數與回覆內容
        val code = if (result.optBoolean("ok")) "OK" else result.optJSONObject("error")?.optString("code") ?: "?"
        runCatching { HLog.i("Agent", "execute ${request.action}${if (request.dryRun) "（dryRun）" else ""} → $code") }
        return result
    }

    /** 用無障礙服務實作的小圓點開關；每次都重新取 instance（服務可能隨時被關） */
    private inner class ServiceBubbleSwitch : BubbleSwitch {
        override fun serviceOn(): Boolean = TranslatorAccessibilityService.instance != null

        override fun isOn(): Boolean = onMain { TranslatorAccessibilityService.instance?.isBubbleShown == true }

        override fun set(on: Boolean): Boolean? = onMain {
            val svc = TranslatorAccessibilityService.instance ?: return@onMain null
            svc.setBubbleEnabled(on)
            svc.isBubbleShown
        }
    }

    /** 在主執行緒執行並等結果，最多 2 秒；逾時丟 TimeoutException（OverlayActions 轉成 INTERNAL） */
    private fun <T> onMain(block: () -> T): T {
        if (Looper.myLooper() == Looper.getMainLooper()) return block()
        val latch = CountDownLatch(1)
        val value = AtomicReference<Any?>()
        val error = AtomicReference<Throwable?>()
        main.post {
            try {
                value.set(block())
            } catch (t: Throwable) {
                error.set(t)
            } finally {
                latch.countDown()
            }
        }
        if (!latch.await(MAIN_WAIT_MS, TimeUnit.MILLISECONDS)) throw TimeoutException("主執行緒 $MAIN_WAIT_MS ms 內沒處理完")
        error.get()?.let { throw it }
        @Suppress("UNCHECKED_CAST")
        return value.get() as T
    }

    private companion object {
        const val MAIN_WAIT_MS = 2_000L
    }
}
