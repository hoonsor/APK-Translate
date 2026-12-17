package com.hoonsor.screentranslate.agent

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.concurrent.TimeoutException

class OverlayActionsTest {

    /** 假的小圓點：service＝無障礙服務有沒有開；showFails＝要求顯示時失敗（例如 addView 丟例外） */
    private class FakeBubble(var service: Boolean, var shown: Boolean, val showFails: Boolean = false, val slow: Boolean = false) : BubbleSwitch {
        var setCalls = 0
        override fun serviceOn() = service
        override fun isOn(): Boolean {
            if (slow) throw TimeoutException()
            return service && shown
        }
        override fun set(on: Boolean): Boolean? {
            setCalls++
            if (!service) return null
            shown = if (on && showFails) false else on
            return shown
        }
    }

    private fun params(id: Any?, on: Any? = null) = JSONObject().apply {
        if (id != null) put("id", id)
        if (on != null) put("on", on)
    }

    private fun code(r: JSONObject) = r.getJSONObject("error").getString("code")

    @Test fun listShowsStateAndReady() {
        val r = OverlayActions(FakeBubble(service = true, shown = true)).list()
        assertTrue(r.getBoolean("ok"))
        val o = r.getJSONObject("data").getJSONArray("overlays").getJSONObject(0)
        assertEquals("bubble", o.getString("id"))
        assertEquals("翻譯小圓點", o.getString("title"))
        assertTrue(o.getBoolean("on"))
        assertTrue(o.getBoolean("ready"))
        assertFalse(o.has("reason"))
        assertEquals("翻譯小圓點開著", r.getString("summary"))
    }

    @Test fun listWhenServiceOffGivesReason() {
        val r = OverlayActions(FakeBubble(service = false, shown = false)).list()
        val o = r.getJSONObject("data").getJSONArray("overlays").getJSONObject(0)
        assertFalse(o.getBoolean("on"))
        assertFalse(o.getBoolean("ready"))
        assertTrue(o.getString("reason").contains("無障礙"))
    }

    @Test fun unknownIdIsNotFound() {
        val r = OverlayActions(FakeBubble(service = true, shown = false)).set(params("grid", true))
        assertFalse(r.getBoolean("ok"))
        assertEquals("NOT_FOUND", code(r))
    }

    @Test fun missingOrWrongParamsAreInvalid() {
        val a = OverlayActions(FakeBubble(service = true, shown = false))
        assertEquals("INVALID_PARAMS", code(a.set(params(null, true))))
        assertEquals("INVALID_PARAMS", code(a.set(params(1, true))))
        assertEquals("INVALID_PARAMS", code(a.set(params("bubble", "yes"))))
    }

    @Test fun turnOnReturnsRealStateAndUndo() {
        val b = FakeBubble(service = true, shown = false)
        val r = OverlayActions(b).set(params("bubble", true))
        assertTrue(r.getBoolean("ok"))
        assertEquals("bubble", r.getJSONObject("data").getString("id"))
        assertTrue(r.getJSONObject("data").getBoolean("on"))
        val undo = r.getJSONObject("undo")
        assertEquals("overlay_set", undo.getString("action"))
        assertFalse(undo.getJSONObject("params").getBoolean("on"))
        assertEquals("bubble", undo.getJSONObject("params").getString("id"))
        assertTrue(b.shown)
    }

    @Test fun toggleWithoutOn() {
        val b = FakeBubble(service = true, shown = true)
        val r = OverlayActions(b).set(params("bubble"))
        assertTrue(r.getBoolean("ok"))
        assertFalse(r.getJSONObject("data").getBoolean("on"))
        assertTrue(r.getJSONObject("undo").getJSONObject("params").getBoolean("on"))
        assertFalse(b.shown)
    }

    @Test fun alreadyInStateSucceedsWithoutCalling() {
        val b = FakeBubble(service = true, shown = true)
        val r = OverlayActions(b).set(params("bubble", true))
        assertTrue(r.getBoolean("ok"))
        assertTrue(r.getJSONObject("data").getBoolean("on"))
        assertTrue(r.isNull("undo"))
        assertEquals(0, b.setCalls)
    }

    @Test fun serviceOffTurnOnIsPermission() {
        val b = FakeBubble(service = false, shown = false)
        assertEquals("PERMISSION", code(OverlayActions(b).set(params("bubble", true))))
        assertEquals("PERMISSION", code(OverlayActions(b).set(params("bubble"))))
        assertEquals(0, b.setCalls)
    }

    @Test fun serviceOffTurnOffIsAlreadyOff() {
        val r = OverlayActions(FakeBubble(service = false, shown = false)).set(params("bubble", false))
        assertTrue(r.getBoolean("ok"))
        assertFalse(r.getJSONObject("data").getBoolean("on"))
    }

    @Test fun showFailureIsInternalWithRealState() {
        val r = OverlayActions(FakeBubble(service = true, shown = false, showFails = true)).set(params("bubble", true))
        assertEquals("INTERNAL", code(r))
        assertFalse(r.getJSONObject("error").getJSONObject("data").getBoolean("on"))
    }

    @Test fun dryRunDoesNotChange() {
        val b = FakeBubble(service = true, shown = false)
        val r = OverlayActions(b).set(params("bubble", true), dryRun = true)
        assertTrue(r.getBoolean("ok"))
        assertEquals(0, b.setCalls)
        assertFalse(b.shown)
    }

    @Test fun mainThreadTimeoutIsInternal() {
        val a = OverlayActions(FakeBubble(service = true, shown = false, slow = true))
        assertEquals("INTERNAL", code(a.list()))
        assertEquals("INTERNAL", code(a.set(params("bubble", true))))
    }
}
