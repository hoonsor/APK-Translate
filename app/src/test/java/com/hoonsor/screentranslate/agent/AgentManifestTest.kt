package com.hoonsor.screentranslate.agent

import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import java.io.File

/**
 * docs/agent-manifest.json 的「已實作部分」必須與 describe 完全一致（版本號除外）；語音總控 docs/AGENT_PROTOCOL.md 第 6 節。
 * manifest 裡標 "status": "planned" 的動作是規劃中、還沒實作，不在 describe 裡（保留在 manifest 是為了相容檢查與說明書）。
 * 不一致時會把目前的 describe 寫到 app/build/agent-manifest.actual.json。
 */
class AgentManifestTest {
    private val file = listOf(File("../docs/agent-manifest.json"), File("docs/agent-manifest.json")).first { it.exists() }
    private val manifest get() = JSONObject(file.readText(Charsets.UTF_8))

    private fun implemented(m: JSONObject): JSONObject {
        val all = m.getJSONArray("actions")
        val kept = JSONArray()
        for (i in 0 until all.length()) {
            val a = all.getJSONObject(i)
            if (a.optString("status") != "planned") kept.put(a)
        }
        return m.put("actions", kept).apply { remove("version"); remove("status") }
    }

    @Test fun manifestMatchesDescribe() {
        val actual = AgentCatalog.describe("x").apply { remove("version") }
        if (!implemented(manifest).similar(actual)) {
            val out = File("build/agent-manifest.actual.json")
            out.parentFile?.mkdirs()
            out.writeText(AgentCatalog.describe("x").toString(2) + "\n", Charsets.UTF_8)
            fail("docs/agent-manifest.json（未標 planned 的動作）與 AgentCatalog 不一致，目前的 describe 已寫到 ${out.absolutePath}")
        }
    }

    @Test fun plannedActionsDoNotClashWithImplemented() {
        val all = manifest.getJSONArray("actions")
        val names = (0 until all.length()).map { all.getJSONObject(it).getString("name") }
        assertEquals("動作名稱不能重複", names.size, names.toSet().size)
    }

    @Test fun actionNamesAreTheContract() {
        assertEquals(listOf("overlay_list", "overlay_set"), AgentCatalog.actions.map { it.getString("name") })
        val risk = AgentCatalog.actions.associate { it.getString("name") to it.getString("risk") }
        assertEquals("read", risk["overlay_list"])
        assertEquals("reversible", risk["overlay_set"])
    }

    @Test fun overlayActionsAreExternal() {
        for (a in AgentCatalog.actions) assertTrue("${a.getString("name")} 要標 external", a.getBoolean("external"))
    }

    @Test fun overlaySetParams() {
        val p = AgentCatalog.actions.first { it.getString("name") == "overlay_set" }.getJSONObject("params")
        assertEquals(listOf("id"), p.getJSONArray("required").let { r -> (0 until r.length()).map { r.getString(it) } })
        val enum = p.getJSONObject("properties").getJSONObject("id").getJSONArray("enum")
        assertEquals(AgentCatalog.overlays.keys.toList(), (0 until enum.length()).map { enum.getString(it) })
        assertEquals("boolean", p.getJSONObject("properties").getJSONObject("on").getString("type"))
        val list = AgentCatalog.actions.first { it.getString("name") == "overlay_list" }.getJSONObject("params")
        assertFalse(list.has("required"))
    }

    @Test fun everyActionHasExamplesAndTitle() {
        for (a in AgentCatalog.actions) {
            val name = a.getString("name")
            assertTrue("$name 名稱只用 a-z0-9_", Regex("^[a-z0-9_]+$").matches(name))
            assertTrue("$name 至少要 2 句範例", a.getJSONArray("examples").length() >= 2)
            val title = a.getString("title")
            assertTrue("$name 的 title 要 4～8 個字：$title", title.length in 4..8)
            assertEquals("object", a.getJSONObject("params").getString("type"))
        }
        for ((id, title) in AgentCatalog.overlays) {
            assertTrue("浮動視窗代號只用 a-z0-9_：$id", Regex("^[a-z0-9_]+$").matches(id))
            assertTrue("浮動視窗名稱 4～8 字：$title", title.length in 4..8)
        }
    }
}
