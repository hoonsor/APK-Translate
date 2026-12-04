package com.hoonsor.screentranslate

import android.app.Application
import android.content.Context
import com.hoonsor.screentranslate.diag.DiagExport
import com.hoonsor.screentranslate.diag.DiagLog
import tw.hoonsor.backup.AutoBackup
import tw.hoonsor.log.HLog

/**
 * APP 啟動：
 * 1. 問題排查紀錄（android-logkit）最先初始化，後面出錯才記得到
 * 2. 診斷紀錄（diag/）附進同一個匯出檔：設定頁只有一個匯出入口
 * 3. 每日自動備份設定（android-auto-backup）
 */
class App : Application() {
    override fun onCreate() {
        super.onCreate()
        HLog.init(this, if (packageName.endsWith(".lab")) "ScreenTranslate-LAB" else "ScreenTranslate")
        AutoBackup.logger = AutoBackup.Logger { msg -> HLog.i("Backup", msg) }
        DiagLog.init(this)
        HLog.addSection(object : HLog.Section {
            override fun title() = "螢幕翻譯診斷紀錄（翻譯統計、引擎呼叫、原始事件）"
            override fun content(context: Context): String = DiagExport.buildReport(context)
        })
        runCatching { AutoBackup.ensureScheduled(this) }
            .onFailure { HLog.e("Backup", "排程每日備份失敗", it) }
    }
}
