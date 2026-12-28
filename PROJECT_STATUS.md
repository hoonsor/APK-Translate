# PROJECT_STATUS — 螢幕翻譯 ScreenTranslate

- **目前版本**：v0.3.1（正式 Release，2026/11/10 倬實測同意後發布）
- **狀態**：倬已安裝試用（2026/11/09 回報）：翻譯一次約 8～15 秒，太慢。v0.3.0 加入診斷紀錄，等倬匯出紀錄後分析
- **目標機型**：OPPO Reno 14F（ColorOS）
- **開發中**：v0.7.0（2026/12/19 合併進 main，合併前快照 tag `pre-merge-v0.7.0`，正式版 tag 未打）：android-auto-backup 1.2.0，桌面儀表板一鍵備份。v0.6.0（Agent API `overlay_list`／`overlay_set`，開關翻譯小圓點）已在 main
- **最後更新**：2026/12/19（桌面儀表板一鍵備份）
- **下載**：正式版 [Releases](https://github.com/hoonsor/APK-Translate/releases)（`ScreenTranslate-vX.Y.Z.apk`）；測試版 `https://github.com/hoonsor/APK-Translate/releases/download/latest/ScreenTranslate-latest.apk`

## 發布與手機端更新
- 發新版：改 `app/build.gradle.kts` 的 `versionCode`／`versionName` → 在「版本歷程」表格加 `| vX.Y.Z | … |` 列（會成為 Release 更新說明）→ 推送 main 與同名 `vX.Y.Z` tag。CI 會檢查 tag 與 versionName 一致、跑單元測試、編譯並發布 `ScreenTranslate-vX.Y.Z.apk`。
- 推送 main 會自動更新 `latest` 預先發行版（測試用，App 內更新與 Obtainium 不會追它）。
- 手機端：App 內更新（每天第一次開啟自動檢查、設定頁「App 更新」手動檢查）或 Obtainium（來源 `https://github.com/hoonsor/APK-Translate`，不要勾 prereleases）。詳細步驟見 README「手機端更新」。
- 簽章：共用金鑰 `hoonsor-release.jks`，Secrets 已寫入。憑證 SHA-256 `514ec00eea070dd3e67b4f6a0c722c9c779497bb0797e7a3446fcca4e4548825`。
- 裝過 v0.1.0 的手機：記下 API key → 解除安裝 → 安裝 v0.2.0 → 重設（只需一次）。
- **接手必讀**：`AGENTS.md`（架構、決策、踩坑、規則）

## 任務

### v0.1.0
- [x] 專案骨架、固定簽章、GitHub Actions 自動編譯與 latest 發佈
- [x] AccessibilityService 截圖（免每次確認）
- [x] 浮動小圓點：拖曳、貼邊、忙碌動畫、長按切換模式
- [x] 快速設定面板開關（Android 13+ 可一鍵加入）
- [x] ML Kit OCR（英／日／韓），對話框碎片合併、閱讀順序排序
- [x] OpenAI 相容翻譯（Groq / MiniMax / Gemini / 自訂），主要＋備援
- [x] 整頁上下文翻譯提示詞、JSON 容錯解析、快取
- [x] 原位蓋字疊加層：點框看原文、按住看全部原文、點空白關閉
- [x] 漫畫模式：截圖＋OCR 混合送視覺模型
- [x] 滑動翻頁轉發，翻頁後自動翻譯
- [x] 設定頁：權限引導、ColorOS 提示、引擎設定、測試翻譯、模型列表
- [x] GitHub Actions 首次編譯通過（APK 約 86 MB）
- [ ] Reno 14F 實機測試：截圖、蓋字座標、ColorOS 背景存活
- [ ] 確認 MiniMax 月訂方案 key 可呼叫 chat completions 與圖片輸入

### v0.2.0（建置標準化，部分）
- [x] 共用簽章 hoonsor-release.jks（GitHub Secrets）、移除 repo 內簽章（2026/10/18）
- [x] GitHub Actions：tag 發正式 Release、main 發 latest、單元測試、tag 與 versionName 檢查（2026/10/18）
- [x] App 內更新（檢查、下載、PackageInstaller 安裝）、Gradle Wrapper（2026/10/18）
- [ ] LAB 版（`.lab`）、`libs.versions.toml`、`versionCode` 由版號推導

### v0.3.0（診斷紀錄）
- [x] 每次翻譯記錄分段耗時、引擎呼叫（網路分段、伺服器處理、tokens、限流標頭）、錯誤（2026/11/09）
- [x] 檢測所有引擎：模型列表、3 次文字翻譯、圖片輸入（2026/11/09）
- [x] 匯出：分享、存檔、複製摘要；清除紀錄；結果標籤顯示分段耗時（2026/11/09）
- [x] 單元測試：報告統計、百分位數、遮蔽 key、RunTrace（2026/11/09）
- [x] 倬實機匯出紀錄（2026/11/09）：慢在漫畫模式的 MiniMax（9.7 秒沒譯文、60 秒逾時），Groq 約 1 秒

### v0.3.1（漫畫模式先快後準）
- [x] 漫畫模式「先快後準」：快速模式與視覺模型同時送，快速譯文先顯示，視覺模型在時限內回來再換（2026/11/09）
- [x] 視覺模型等待上限（預設 15 秒，5～60 可調），逾時真的中斷連線（OkHttp 改 enqueue＋取消）（2026/11/09）
- [x] 關閉／翻頁時取消精修；漫畫模式結果快取（2026/11/09）
- [x] 連線預熱：小圓點出現、切換模式、點擊時先建連線（30 秒內有活動就不送）（2026/11/09）
- [x] 漫畫模式解析失敗時記結構摘要（comic_parse）；報告新增「看到第一個譯文」與漫畫模式成功／逾時統計（2026/11/09）
- [x] 倬實機驗證：「速度快多了」（2026/11/10），推正式 tag `v0.3.1`

### v0.4.0（自動備份與問題排查紀錄，hoonsor-kit）
- [x] 每日自動備份設定（android-auto-backup 1.1.0）：`Documents/HoonsorBackup/ScreenTranslate/`，API key 不備份，輸出可重現（2026/12/05）
- [x] 自選備份資料夾／改回預設、立即備份、從備份檔還原（2026/12/05）
- [x] 問題排查紀錄（android-logkit 1.0.0）：App 類別、HLogProvider、記錄點；診斷紀錄併入同一個匯出檔，移除舊的 FileProvider 匯出（2026/12/05）
- [x] 單元測試：SettingsBackupTest 5 項、DiagHLogTest 4 項、HLogTest（2026/12/05）
- [ ] 模擬器驗證（主線統一做）
- [ ] 實機驗證（見「待實機驗證」v0.4.0 段）

### v0.5.0（傳給 Claude，Log 自動上傳）
- [x] android-logkit 1.0.0 → 1.1.0；問題排查紀錄卡片加主要按鈕「傳給 Claude」、上傳狀態與資料夾、「自動傳給 Claude」開關（2026/12/06）
- [x] 沒有語音動作：APP 還沒實作 Agent API（只有規劃版 manifest），不加 `log_upload`；v0.6 實作 Agent API 時一併加
- [ ] 模擬器驗證（主線統一做）
- [ ] 實機驗證（見「待實機驗證」v0.5.0 段）

### v0.6.0（Agent API：浮動視窗開關，給 Hoonsor Launcher 儀表板）
- [x] 接上 Hoonsor Agent API：共用 SDK `tw/hoonsor/agent/HoonsorAgent.kt`（APK-VoiceHub 原檔）、`agent/AgentProvider`、Manifest 宣告 signature 權限與 provider（2026/12/18）
- [x] `overlay_list`（read）、`overlay_set`（reversible），id `bubble`＝翻譯小圓點，`external: true`；開關走快速設定磚同一個 `setBubbleEnabled`，主執行緒執行、最多等 2 秒（2026/12/18）
- [x] `docs/agent-manifest.json`：新動作放最前面；規劃中的動作保留並標 `status: planned`；移除最上層 `status`（2026/12/18）
- [x] `tools/agent_compat_check.py`（APK-VoiceHub 原檔）＋CI 相容檢查步驟（checkout 改 fetch-depth 0）（2026/12/18）
- [x] 單元測試：AgentManifestTest 6 項（manifest 已實作部分＝describe）、OverlayActionsTest 12 項（未知 id、權限、已是該狀態、切換、undo、逾時）（2026/12/18）
- [ ] 實機驗證：從 Hoonsor Launcher 儀表板開關小圓點（見「待實機驗證」v0.6.0 段）

### 待規劃
- [ ] 依實測調整對話框合併參數與字級
- [ ] 譯文歷史紀錄（可複製）
- [ ] 選取區域翻譯（只翻部分畫面）

### 文件
- [x] AGENTS.md、CLAUDE.md、docs/（FEATURES、DESIGN、AGENT_API、agent-manifest.json）、README 使用說明（2026/10/13）

## 待實機驗證（Reno 14F）

v0.6.0（2026/12/18）：兩個 App 都要是共用簽章的 release 版（CI 的 latest 或正式 Release）；本機 debug 版簽章不同，拿不到 `tw.hoonsor.permission.AGENT`
- [ ] 螢幕翻譯無障礙服務開著：Launcher 儀表板顯示「翻譯小圓點」開／關與快速設定磚一致；按一下 → 小圓點出現或消失，快速設定磚的狀態跟著變
- [ ] 關掉螢幕翻譯的無障礙服務：儀表板顯示不能開（ready=false）與原因；按打開 → 顯示「無障礙服務還沒開」
- [ ] 小圓點翻譯中、翻譯結果顯示中按關閉：小圓點與翻譯結果一起收掉，不閃退（問題排查紀錄有 `Agent execute overlay_set → OK`）

v0.5.0（2026/12/06）：
- [ ] 設定頁 › 問題排查紀錄 → 按「傳給 Claude」→ 顯示「已存成 ScreenTranslate-log-….txt」，備份資料夾（預設 `Documents/HoonsorBackup/ScreenTranslate/`）出現該檔，Dropsync 同步到 Dropbox 後電腦看得到
- [ ] 卡片上「上次上傳…／上傳到…」兩行更新；關掉「自動傳給 Claude」後隔天不再自動出現新檔

v0.4.0（2026/12/05）：
- [ ] 設定頁「每日自動備份」→「選擇備份資料夾」→ 選一個資料夾（例如 Dropbox 同步資料夾）→ 卡片顯示新位置 →「立即備份」→ 該資料夾出現 `ScreenTranslate-*.json`（模擬器選資料夾會讓 System UI ANR，所以只能實機驗）
- [ ] 「改回預設資料夾」後再「立即備份」→ `Documents/HoonsorBackup/ScreenTranslate/` 出現新檔
- [ ] 「從備份檔還原」：改一個設定 → 還原 → 設定回到備份內容、API key 仍在
- [ ] 「問題排查紀錄」→「存成檔案」選位置 → 檔案可開，內含 App Log 與「螢幕翻譯診斷紀錄」段落、沒有 API key
- [ ] 「分享 Log」→ 分享到 LINE、雲端硬碟，對方收得到 `ScreenTranslate-log-*.txt`
- [ ] 隔天確認自動備份有跑（卡片狀態列顯示上次備份時間）

v0.1.0：

v0.1.0 全部項目都還沒實機確認：

- [ ] 安裝：允許受限設定 → 開啟無障礙服務
- [ ] 快速設定面板：一鍵加入、開關小圓點、狀態正確
- [ ] 小圓點：拖曳、貼邊、記住位置、大小與透明度設定即時生效
- [ ] 截圖：小圓點不會被截進去；`FLAG_SECURE` 畫面有正確提示
- [ ] OCR：英文漫畫手寫體的辨識率、對話框碎片是否正確合併
- [ ] 翻譯框位置是否對齊原文（含瀏海／狀態列、全螢幕漫畫 App）
- [ ] 翻譯速度（Groq 快速模式目標約 2～3 秒）與譯文品質
- [ ] 點框看原文、按住看全部原文、點空白關閉
- [ ] 滑動翻頁轉發是否被漫畫 App 正確接收；自動翻譯下一頁的等待時間（預設 900 ms）是否合適
- [ ] 長按切換漫畫模式；MiniMax M3 圖片輸入是否可用
- [ ] MiniMax 月訂方案的 key 能否呼叫 `/chat/completions`
- [ ] 主要引擎失敗時自動改用備援
- [ ] ColorOS：鎖屏、閒置數小時、清除多工後，服務與小圓點是否存活

## 已知問題

1. ~~簽章檔與密碼在 repo 裡~~：v0.2.0 已改用共用簽章、檔案移出 repo。舊的 `screentranslate.jks` 仍在 git 歷史中（repo 公開），已不再使用。
2. **API key 未加密**：存在一般 SharedPreferences（App 私有、`allowBackup=false`），未用 Keystore AES-GCM。
3. 尚未實作標準必備項目：Hoonsor Agent API v1 的語音動作（v0.6.0 只接上框架與 overlay_list／overlay_set）、備份四件套、健康檢查頁、LAB 版、JVM 單元測試。
4. AI 預設值與倬的標準不同：標準是主力 MiniMax M3（`reasoning_split: true`）、備援 Groq、temperature 0.2；目前是主力 Groq（0.3）、MiniMax 備援（1.0）。原因見 AGENTS.md D6、D7；是否對齊原因待倬確認。
5. APK 約 86 MB（內建英、日、韓 OCR 模型）。
6. 依賴版本未集中到 `libs.versions.toml`；`versionCode` 未由版號推導（Gradle Wrapper 已於 v0.2.0 加入）。
7. GitHub Actions 警告：部分 action 使用已棄用的 Node.js 20；`ubuntu-latest` 自 2026/10/19 起改為 Ubuntu 26，可能影響編譯，之後第一次編譯要留意。
8. 日文直排的碎片合併以橫排邏輯為主，直排漫畫效果未知。
9. 漫畫模式沒有要求 `response_format`，依賴容錯 JSON 解析；視覺模型若回傳非 JSON 會退回快速模式。
10. Groq 預設模型 `openai/gpt-oss-120b` 的翻譯品質未實測。

## 下一步（路線）

依序進行，每版一個主題：

| 版本 | 主題 | 內容 | 為什麼排這個順序 |
|---|---|---|---|
| v0.1.x | 實機修正 | 倬裝機測試，依「待實機驗證」回報逐項修正 | 先確認核心流程可用 |
| v0.2.0 | 建置標準化 | ✅ 共用簽章、移除 repo 內簽章、Gradle Wrapper、App 內更新（2026/10/18）；剩 LAB 版（`.lab`）、`libs.versions.toml`、`versionCode` 由版號推導 | 換簽章必須解除安裝一次，越早換，要重設的資料越少 |
| v0.3.0 | 診斷紀錄 | ✅ 分段計時、引擎呼叫紀錄、檢測所有引擎、匯出（2026/11/09） | 倬實測翻譯 8～15 秒，要先有數據才知道慢在哪 |
| v0.3.1 | 漫畫模式先快後準 | ✅ 快速譯文先顯示、視覺模型時限、連線預熱、解析失敗診斷（2026/11/09） | 實測慢的全是漫畫模式的 MiniMax |
| v0.3.x | 加速（續） | 依新紀錄決定：MiniMax 為何沒譯文（改提示詞或換視覺模型，換預設模型先問倬）、Groq `reasoning_effort` 再調低、429 立即換備援、串流顯示 | 先看數據再改 |
| v0.4.0 | 自動備份與問題排查紀錄 | 🟡 每日自動備份＋自選資料夾＋還原、HLog 與診斷紀錄合併匯出（2026/12/05，待驗證） | 倬要求全部 APP 統一有每日備份與可匯出的 Log |
| v0.5.0 | 安全與穩定 | API key 改 Keystore AES-GCM；健康檢查頁（無障礙、受限設定、電池最佳化、ColorOS 自啟動／關聯啟動、立即測試）；AI 預設值是否對齊標準（先問倬） | 實機發現 ColorOS 問題時，有健康檢查頁才好引導 |
| v0.6.0 | Agent API：浮動視窗開關 | 🟡 `overlay_list`／`overlay_set` 給 Hoonsor Launcher 儀表板（2026/12/18，待實機驗證）；原 v0.6.0、v0.7.0 往後順延一版 | Launcher 儀表板第一批要放翻譯小圓點 |
| v0.7.0 | 桌面儀表板一鍵備份 | 🟡 android-auto-backup 1.2.0 的 `BackupTriggerProvider`（2026/12/19，待實機驗證）；原 v0.7.0、v0.8.0 往後順延一版 | Launcher 儀表板要一鍵叫倬所有自己的 App 備份 |
| v0.8.0 | 備份（續） | 手動分享備份檔、匯入合併、匯入前自動備份可復原（v0.4.0 已有每日自動備份與取代式還原；API key 決定不備份） | Agent API 的 `backup_*` 動作依賴它 |
| v0.9.0 | Agent API v1（其餘動作） | `describe`／`execute`／`health`、API 測試台；動作依 `docs/AGENT_API.md` | 讓未來的「AI 大腦 APP」能用語音呼叫 |
| 之後 | 功能 | 譯文歷史（可複製）、選取區域翻譯、APK 瘦身（OCR 語言可選）、純邏輯 JVM 測試（OCR 合併、JSON 解析） | 依倬實際使用需求排序 |

## 版本歷程
- **v0.1.0**（2026/10/09）：第一版。

| 版本 | 日期 | commit | 變更 | 為什麼 |
|---|---|---|---|---|
| v0.8.1 | 2026-12-28 | — | 共用模組 android-auto-backup 1.4.0：上一份備份檔不見時會重存（不再假成功）、備份資料夾被刪會重建、超過 7 天的舊備份自動刪但至少留最新 3 份 | 倬 2026-12-28 清空統一備份資料夾後按桌面一鍵備份，顯示 15 個完成但資料夾只有 5 個 App 有檔案：舊模組只比內容雜湊、不檢查上一份還在不在 |
| v0.8.0 | 2026-12-24 | kit/backup-1.3.0 | 共用模組升級：android-auto-backup 1.3.0、android-logkit 1.2.0（kit-add -Force，原檔未改）。桌面「App 備份位置」可以一次把這個 App 的備份改到統一資料夾；App 沒在跑時被叫起來備份不再失敗；「傳給 Claude」的 Log 跟著寫進同一個子資料夾 | 倬要從桌面統一管理各 App 的備份位置（108 號 v0.24.0） |
| v0.7.0 | 2026/12/19 | feat/v0.7.0-backup-trigger | android-auto-backup 1.1.0→1.2.0：新增 `tw.hoonsor.backup.BackupTriggerProvider`，Manifest 登記 `${applicationId}.hoonsorbackup`（signature 權限 tw.hoonsor.permission.AGENT），同簽章 App 用 `ContentResolver.call` 的 `run`／`status` 叫它立即備份、回報狀態；versionCode 8 | Hoonsor Launcher（108 號）儀表板要一鍵叫倬所有自己的 App 備份 |
| v0.6.0 | 2026/12/18 | feat/overlay-api | 接上 Hoonsor Agent API（共用 SDK、AgentProvider、signature 權限）；新增 `overlay_list`、`overlay_set`（external，id `bubble`＝翻譯小圓點），走快速設定磚同一套開關；CI 加 Agent API 相容檢查 | Hoonsor Launcher 要做「儀表板」一鍵開關各 App 的浮動視窗並顯示開或關，第一批放螢幕翻譯的小圓點 |
| v0.5.0 | 2026/12/06 | feat/log-upload | android-logkit 1.0.0 → 1.1.0；問題排查紀錄加「傳給 Claude」按鈕、上傳狀態與資料夾、「自動傳給 Claude」開關（沒有語音動作，APP 尚未實作 Agent API） | 倬要省掉「匯出 → 傳電腦 → 貼給 Claude」，Log 直接進備份資料夾由 Dropsync 同步 |
| v0.4.0 | 2026/12/05 | feat/logkit-backup | 每日自動備份設定（不含 API key）、自選備份資料夾、立即備份、從備份檔還原；問題排查紀錄：App Log（無障礙服務與小圓點啟停、翻譯結果、引擎失敗、更新、當機與結束原因）＋診斷紀錄合併成一個匯出檔 | 倬要求每個 APP 都有每日自動備份（資料夾可自選）與一鍵匯出給 AI 排查的 Log |
| v0.3.1 | 2026/11/09 | （本次） | 漫畫模式先快後準：快速譯文先顯示、視覺模型 15 秒時限（可調）、關閉即取消、結果快取；連線預熱；解析失敗診斷 | 診斷紀錄顯示漫畫模式等 MiniMax 9.7～60 秒且沒拿到譯文，Groq 只要約 1 秒 |
| v0.3.0 | 2026/11/09 | `7c2ae34` | 新增診斷紀錄：每次翻譯的分段耗時、引擎呼叫、錯誤、tokens；「檢測所有引擎」；分享／存檔／複製摘要；結果標籤顯示分段耗時 | 倬實測一次翻譯要 8～15 秒，要一次匯出完整資訊給 AI 判斷慢在哪 |
| v0.2.0 | 2026/10/18 | （本次） | 改用共用簽章 hoonsor-release.jks，簽章檔與密碼移出 repo；GitHub Actions 推 tag 發布正式 Release | 倬的共用簽章標準；repo 公開不能放簽章；手機要能不接線更新 |
| v0.2.0 | 2026/10/18 | （本次） | 設定頁新增「App 更新」：每天自動檢查 GitHub 新版，確認後下載並交給系統安裝 | 手機不接線就能更新，設定與 API key 保留 |
| v0.1.0 | 2026/10/09 12:45 | `b3652a4` | 第一版：小圓點、快速設定開關、無障礙截圖、ML Kit OCR、Groq／MiniMax／Gemini 翻譯與備援、原位蓋字、漫畫模式、滑動翻頁自動翻譯 | 倬要用點一下的方式翻譯手機畫面（看英文漫畫），取代需要長按指示條的 Gemini |
| v0.1.0 | 2026/10/09 12:52 | `bf02f57` | README 改用新 repo 名稱 | 倬把 repo 從 APK-Photo 改名為 APK-Translate（APK-Photo 保留給相簿 App） |
| v0.1.0 | 2026/10/09 13:02 | `b636c61` | CI 增加 `ci-test` 分支觸發 | 先在測試分支確認能編譯，再推 main |
| v0.1.0 | 2026/10/09 13:03 | `b8cb189` | 移除 `setup-android`、改 checkout／setup-java v5、失敗時寫 annotation | 首次編譯在 setup-android 步驟失敗；Claude 無法下載 log，需要 annotation 才看得到錯誤 |
| v0.1.0 | 2026/10/09 13:10 | `68c83d2` | 標記首次編譯通過 | 進度紀錄 |
| v0.1.0 | 2026/10/13 | （本次） | 補齊交接文件與使用說明（不改程式） | 讓其他 AI 不看對話紀錄也能接手，並為 AI 大腦 APP 規劃語音動作 |

## 交接紀錄

### 2026/12/28／電腦 A（v0.8.1 備份模組 1.4.0）
- 完成：共用模組 android-auto-backup 1.4.0：上一份備份檔不見時會重存（不再假成功）、備份資料夾被刪會重建、超過 7 天的舊備份自動刪但至少留最新 3 份。
- 原因：倬 2026-12-28 清空統一備份資料夾後按桌面一鍵備份，顯示 15 個完成但資料夾只有 5 個 App 有檔案：舊模組只比內容雜湊、不檢查上一份還在不在。
- 決定：清除規則是倬選的「超過 7 天就刪，至少留最新 3 份」（上限仍是 7 份）；不全刪是因為很少改資料的 App 會一份都不剩。
- 驗證：模擬器（桌面 debug 版）重現舊版假成功，1.4.0 在「資料夾清空／子資料夾被刪／選的資料夾整個被刪」都會重存，過期清除只動自己的檔；單元測試與編譯由 CI 跑。未驗證：OPPO 實機。
- 下一步：倬更新後在桌面按一次一鍵備份，確認每個 App 的子資料夾都有檔案。

### 2026-12-24／電腦 A（v0.8.0 共用模組升級，由 108 號桌面對話處理）
- 完成：共用模組升級：android-auto-backup 1.3.0、android-logkit 1.2.0（kit-add -Force，原檔未改）。桌面「App 備份位置」可以一次把這個 App 的備份改到統一資料夾；App 沒在跑時被叫起來備份不再失敗；「傳給 Claude」的 Log 跟著寫進同一個子資料夾
- 決定＋原因：次版本號＋1，沿用上次升模組的做法
- 驗證：本機單元測試 64 項全過、正式版編譯通過（版號調整前跑的，版號改後由 CI 再跑）；桌面叫它換位置的流程用待辦在模擬器驗過，這個 App 本身沒個別實測
- 未完成／下一步：實機確認：桌面設定 › App 備份位置，選統一資料夾、勾選這個 App、按「改到統一資料夾」，這一列變成 ✓
- 環境：用工作樹從 origin/main 開 kit/backup-1.3.0 分支合併，沒動到其他分支；合併前標籤 pre-merge-v0.8.0

### 2026-12-19 — 電腦 A（家裡）
- **完成**：v0.7.0（versionCode 8）。用 `kit-add.ps1 android-auto-backup -Update` 升到 1.2.0（只新增 `BackupTriggerProvider.java`；`AutoBackup.java`、`BackupJobService.java` 與 1.1.0 相同，沒有略過的檔）；Manifest 加 provider `${applicationId}.hoonsorbackup`（exported、permission `tw.hoonsor.permission.AGENT`、action `tw.hoonsor.backup.TRIGGER`）；AGENT 權限 v0.6.0 已宣告，沒另外加；README「自動備份」段落與「最新更新」補一句；AGENTS.md 模組版本改 1.2.0；版本規劃表插入 v0.7.0，原 v0.7.0、v0.8.0 順延成 v0.8.0、v0.9.0
- **決定＋原因**：照模組 README 的寫法、不改模組檔（唯一來源在 44 號共用模組庫）；Agent API 動作沒變，`docs/agent-manifest.json` 不動
- **放棄**：無
- **驗證**：本機 `:app:testDebugUnitTest`（64 項全過）、`:app:assembleRelease`、`:app:assembleDebug` 過；合併後的 manifest 有 `com.hoonsor.screentranslate.hoonsorbackup`
- **未驗**：實機（Hoonsor Launcher 儀表板呼叫 run／status、備份資料夾多一份 `ScreenTranslate-….json`）；要等儀表板接上後在手機按「一鍵備份」確認
- **下一步**：實機驗證後再決定是否打正式版 tag `v0.7.0`；其餘照版本規劃表
- **環境**：無新增環境變數或套件

### 2026-12-18 — 電腦 A（家裡）
- **完成**：v0.6.0（branch `feat/overlay-api`，從 `origin/main` 9b9dd01 切出；**尚未 commit**，由主線檢查後 commit）。給 Hoonsor Launcher 儀表板用的 Agent API「浮動視窗開關」約定（2026-12-18，api 仍是 1）：
  - `app/src/main/java/tw/hoonsor/agent/HoonsorAgent.kt`：APK-VoiceHub 原檔整份複製（SDK 1，沒改）
  - `agent/AgentCatalog.kt`（describe 內容，純 Kotlin）、`agent/OverlayActions.kt`（overlay_list／overlay_set 邏輯＋`BubbleSwitch` 介面，JVM 可測）、`agent/AgentProvider.kt`（用無障礙服務實作 BubbleSwitch，post 到主執行緒最多等 2 秒；HLog 記動作名＋結果碼）
  - Manifest：`tw.hoonsor.permission.AGENT`（signature）＋ provider `${applicationId}.agent`
  - `docs/agent-manifest.json`、`docs/AGENT_API.md`、`tools/agent_compat_check.py`、CI 相容檢查步驟；版本 0.6.0（versionCode 7）
  - 本機 `./gradlew :app:testDebugUnitTest :app:assembleDebug` 通過（新增 18 項測試）；`agent_compat_check.py --git-baseline` 對 v0.5.0 相容
- **決定＋原因**：
  - manifest 的規劃動作**保留**並標 `status: planned`，已實作的不標；測試只比對沒標 planned 的部分。原因：v0.5.0 tag 的 manifest 已有這些規劃動作，刪掉會被相容檢查當成刪除動作而擋下，也會讓語音總控說明書收錄檢查對不上
  - 移除最上層 `"status": "planned"`：App 已經有 describe 了；沒有程式讀這個欄位（查過 APK-VoiceHub）
  - 「開著」用 `isBubbleShown`（小圓點真的在畫面上），不是 `prefs.bubbleEnabled`：跟快速設定磚一致；服務沒開時一律算關著
  - 已經是要求的狀態直接成功、`undo` 為 null（沒改東西，不該給「相反」的復原，否則復原會把使用者原本的狀態改掉）
  - 服務沒開時要求「關閉」回成功（本來就關著）；要求「打開」或切換回 `PERMISSION`
  - 打開後小圓點沒出現（addView 失敗）回 `INTERNAL`，`error.data.on` 帶真實狀態
  - 沒做 `log_upload`：這次範圍只有浮動視窗約定；HLog 1.1.0 的 `upload()` 已在，之後要加只要在 AgentCatalog 加一個動作
  - 版號 v0.6.0：原路線的 v0.6.0（備份續）、v0.7.0（Agent API v1 其餘動作）往後順延一版
- **放棄＋原因**：把開關邏輯寫在 Provider 裡直接呼叫服務（不好測，改成 `BubbleSwitch` 介面＋假實作測試）；在 SDK 加 `external` 參數（共用 SDK 不能在 APP 裡改，改在產生的 JSONObject 上 `.put("external", true)`）
- **未完成**：實機驗證（見「待實機驗證」v0.6.0）；語音總控的 `manual_coverage_check.py` 若還沒支援 `external`，會把這兩個動作列為「說明書未收錄」（另一個代理正在改 APK-VoiceHub 協定與工具，需主線確認）；commit、push、合併、tag 由主線做
- **下一步**：主線 review diff → commit → 推 main 讓 CI 出 latest → Launcher 儀表板接上後實機驗證 → 推 `v0.6.0` tag（先問倬）
- **環境注意**：無新增環境變數；CI checkout 改 `fetch-depth: 0`（相容檢查要讀 tag）

### 2026-12-06 — 電腦 A（家裡）
- **完成**：v0.5.0（branch `feat/log-upload`，worktree `D:\dev\wt\APK-Translate-logkit`，從本機 `origin/main`（e1644da）切出，未 push）：HLog.java／HLogTest.kt 換成 android-logkit 1.1.0（專案沒有客製）；`MainActivity.kt` 的 `DiagCard` 加「傳給 Claude」主要按鈕（進行中顯示「整理中…」並停用）、上傳狀態與資料夾兩行、「自動傳給 Claude」開關，「分享 Log」改次要樣式；README、AGENTS 同步
- **決定＋原因**：不做語音動作 `log_upload`：`AndroidManifest` 沒有 AgentProvider，`docs/agent-manifest.json` 是 `"status": "planned"` 規劃版；等實作 Agent API 時再加
- **放棄＋原因**：無
- **未完成**：模擬器驗證（主線做）；實機驗證（見「待實機驗證」v0.5.0）；push、合併、tag 由主線做。注意：這個 worktree 做事時 `git fetch` 失敗（Could not resolve host: github.com），分支是從本機既有的 `origin/main` 切的，主線合併前請先 fetch 確認沒有新 commit
- **下一步**：主線模擬器驗證 → 合併 main → 推 `v0.5.0` tag（CI 檢查 tag 與 versionName 一致，versionCode 6）
- **環境注意**：無新增環境變數；本機建置同上一筆

### 2026-12-05 — 電腦 A（家裡）
- **完成**：v0.4.0（branch `feat/logkit-backup`，worktree `D:\dev\wt\APK-Translate-logkit`）：安裝 hoonsor-kit android-auto-backup 1.1.0、android-logkit 1.0.0；新增 `App.kt`（Application）、`SettingsBackup.kt`、`diag/DiagHLog.kt`；設定頁新增「每日自動備份」卡片，「診斷紀錄」卡片改成「問題排查紀錄」；記錄點加在無障礙服務、快速設定、更新、備份。`testDebugUnitTest` 與 `assembleDebug` 通過。
- **決定＋原因**：
  - 既有 `diag/` 不拆：它的統計報告（百分位、引擎呼叫分析）是專門為翻譯速度做的，HLog 沒有。做法是兩邊接起來：① `DiagLog.record` 每筆都寫一行 HLog 摘要（不含原文譯文，診斷關著也寫）；② `App.kt` 用 `HLog.addSection` 把 `DiagExport.buildReport` 附進 HLog 匯出檔。設定頁只留 HLog 的「分享 Log」「存成檔案」一個入口，「複製摘要」與「檢測所有引擎」保留。
  - 移除舊的 FileProvider（`.diagfiles`）與 `DiagExport.shareIntent/saveTo/fileName`：已沒有呼叫端，留著就是兩套匯出；`res/xml/diag_paths.xml` 移到 `_trash/res-xml/`。
  - 備份只含設定、**API key 不備份**（模組規則：金鑰不寫進備份）；還原時也不動 API key。格式用自訂 JSON（每項帶型別），依 key 排序、不寫時間，內容沒變就不另存。
  - 還原是「取代」（清掉非 key 設定再寫入），之後 `recreate()` 讓畫面重讀設定，並呼叫 `refreshBubbleStyle()`。
  - 加 `RECEIVE_BOOT_COMPLETED`，開機後保留每日排程。
  - Kotlin 檔內用完整名稱 `tw.hoonsor.log.HLog.i(...)` 在 `com.hoonsor.screentranslate` 套件內編譯失敗（Unresolved reference 'tw'，原因未查明；同一次建置 App.kt 用 import 的沒問題），一律改用 import。
- **放棄＋原因**：讓 DiagLog 改寫到 HLog 檔（只留一套檔案）：診斷 JSONL 要給 `DiagReport` 做統計，HLog 是純文字行，硬塞會失去統計功能。把備份做成 zip：只有一個設定檔，JSON 就夠，也方便人看。
- **未完成**：模擬器驗證（主線做）；實機驗證（見「待實機驗證」v0.4.0）；尚未 push、合併、打 tag（主線做）。
- **下一步**：主線模擬器驗證 → 合併 main → 推 `v0.4.0` tag（CI 檢查 tag 與 versionName 一致，versionCode 5）。
- **環境注意**：無新增環境變數。本機建置 `JAVA_HOME=C:/Users/hoonsor/.jdks/jbr-21.0.11`，`./gradlew :app:testDebugUnitTest :app:assembleDebug`。

### 2026/10/09 — Claude 雲端工作階段（非 A／B 電腦）
- **完成**：v0.1.0 全部程式、GitHub Actions、README、PROJECT_STATUS；首次 CI 編譯成功並發佈 `latest`。
- **決定＋原因**：見 AGENTS.md 第 5 節 D1～D17。
- **放棄＋原因**：Grok（倬更正為 Groq，且 xAI API 無免費額度）、MediaProjection（Android 14 每次確認）、前景服務＋Overlay 權限（ColorOS 易被清除）、逐句翻譯（失去上下文）、Android Studio 編譯（倬選 GitHub Actions）、`setup-android` action（runner 上失敗）。
- **未完成**：實機測試、MiniMax key 相容性確認。
- **下一步**：倬安裝後依「待實機驗證」回報。
- **環境注意**：雲端容器連不到 Google Maven，不能本機編譯；Claude 讀不到 Actions log，要看 annotation；GraphQL 不可用，改用 REST。

### 2026/10/13 — Claude 雲端工作階段（補文件模式）
- **完成**：新增 AGENTS.md、CLAUDE.md、docs/FEATURES.md、docs/DESIGN.md、docs/AGENT_API.md、docs/agent-manifest.json；ANTIGRAVITY.md 併入 AGENTS.md；補 README 使用說明與本檔。
- **決定＋原因**：不改程式，只補文件（倬要求）；程式與標準的落差排成 v0.2.0～v0.5.0 路線（倬選擇）；FEATURES／DESIGN 一併建立（倬選擇）。
- **放棄＋原因**：無。
- **未完成**：所有功能的「倬確認」欄位待倬確認；APP-REGISTRY.md 那一列由倬自行更新（Claude 無法存取該 Project）。
- **下一步**：倬安裝實機測試 → v0.1.x 修正 → v0.2.0 建置標準化。
- **環境注意**：同上。

### 2026/10/18 — 電腦 A（家裡）
- **完成**：v0.2.0 免接線更新：共用簽章（環境變數）、`keystore/` 移到本機 `_trash/` 並加入 .gitignore、Gradle Wrapper 8.11.1、App 內更新（移植自鬧鐘 APP）、CI 改為 tag 發正式 Release＋單元測試；本機分支由 `ci-test` 切到 `main`（倬同意）。
- **決定＋原因**：CI 不再觸發 `ci-test` 分支（本機可以編譯，不需要先在測試分支試）；更新說明取自版本歷程表該版本的所有列。
- **放棄＋原因**：重寫 git 歷史刪掉舊簽章（舊簽章不再使用，重寫歷史風險高）。
- **未完成**：推 v0.2.0 tag、實機安裝。
- **下一步**：倬安裝 v0.2.0 實機測試（裝過 v0.1.0 要先解除安裝）。
- **環境注意**：本機建置用 `C:/Users/hoonsor/.jdks/jbr-21.0.11`；`local.properties` 的 `sdk.dir` 要用正斜線。

### 2026/10/25 — 電腦未確認（DESKTOP-5DM4EDT）
- **完成**：核對 v0.2.0 Release APK 憑證 SHA-256 `514ec00e…e4548825`，與共用金鑰一致；`build.yml` 移植 APK-Photo 的簽章保護：沒有 Secrets 時推 tag 直接失敗，其他編譯改用臨時金鑰（取代原本退回 debug 簽章）；AGENTS.md、README 同步說明。
- **決定＋原因**：tag 沒有 Secrets 就擋下，避免發出無法覆蓋安裝的正式版（倬要求，比照 APK-Photo）。
- **放棄＋原因**：無。
- **未完成**：實機安裝 v0.2.0（同上一筆）。
- **下一步**：倬安裝 v0.2.0 實機測試。
- **環境注意**：同上。

### 2026/11/09 — 電腦 A（家裡）
- **完成**：v0.3.0 診斷紀錄（`diag/` 套件）：RunTrace 分段計時、LlmClient 以 OkHttp EventListener 記 DNS／連線／TLS／上傳／伺服器處理、usage 與限流標頭；設定頁「診斷紀錄」卡片（開關、包含原文開關、檢測所有引擎、分享、存檔、複製摘要、清除）；結果標籤顯示分段耗時；6 個新單元測試；本機 `testDebugUnitTest`＋`assembleRelease` 通過。
- **決定＋原因**：先做紀錄、不先改加速邏輯（倬要先匯出數據再判斷）；預設記錄開啟、原文預設不記（畫面可能有個資）；紀錄存 App 私有目錄、1 MB 輪替；版號用 v0.3.0，原 v0.3.0～v0.5.0 路線往後順延一版。
- **放棄＋原因**：用 logcat 匯出（需要 adb 或 READ_LOGS 權限，倬不接線）；記錄每次請求的完整內容（太大，且含畫面文字）。
- **未完成**：實機驗證；推 `v0.3.0` 正式 tag（要先問倬）。
- **下一步**：倬安裝 latest 測試版 → 使用 10 次以上＋檢測所有引擎 → 分享紀錄給 Claude → 依數據做 v0.3.x 加速。
- **環境注意**：新增權限 `ACCESS_NETWORK_STATE`（一般權限，不用使用者授權）、FileProvider authority `com.hoonsor.screentranslate.diagfiles`。

### 2026/11/09 晚 — 電腦 A（家裡）
- **完成**：分析倬的診斷紀錄：2 次漫畫模式翻譯 11.2 秒、61.7 秒，全耗在 MiniMax-M3.1-Flash（伺服器處理 8.7 秒、427 推理 tokens，回 72 字但解析不出譯文；第二次 60 秒逾時）；Groq qwen3.8-27b 4 次全成功、約 0.7～1.8 秒；VPN 下新連線多約 1 秒。依此做 v0.3.1：`Translator.comicFastFirst`（快速與視覺同時送、`onEarly` 先顯示、`keepsEarly` 表示保留快速譯文）、`comicWithLimit`（`withTimeout`）、`LlmClient` 改 `enqueue`＋`invokeOnCancellation` 讓逾時真的斷線、`LlmClient.prewarm`、服務端 `awaitingUpgrade`（使用者關閉就取消精修）、`comic_parse` 診斷、報告新統計；設定頁漫畫模式多「先顯示快速譯文」開關與「視覺模型等待上限」滑桿；新增 1 個單元測試，本機 `testDebugUnitTest`＋`assembleRelease` 通過。
- **決定＋原因**：預設開啟先快後準、時限 15 秒（MiniMax 成功那次 9.7 秒，15 秒留餘裕又不會卡 60 秒）；預熱打不帶 key 的 `GET /models`（只為建連線，不送內容）；精修中小圓點持續轉圈，不另做 UI；不改預設模型與 `reasoning_effort`（要先問倬）。
- **放棄＋原因**：只縮短 readTimeout（還是要等，且沒有先顯示）；漫畫模式改送縮小圖片（瓶頸是伺服器推理 8.7 秒，不是上傳 0.12 秒）。
- **未完成**：倬實機驗證；MiniMax 為何沒譯文（第二份紀錄雖已開啟「包含原文」，但之後沒有新翻譯，需要再翻一頁漫畫）；推 `v0.3.0`／`v0.3.1` 正式 tag（要先問倬）。
- **下一步**：倬裝 latest → 漫畫模式翻 3～5 頁英文漫畫 → 匯出紀錄 → 看 `comic_parse` 與 `reply` 決定改提示詞或換視覺模型。
- **環境注意**：新設定鍵 `comic_fast_first`、`comic_timeout_sec`（SharedPreferences，無需遷移）。

### 2026/11/10 — 電腦 A（家裡）
- **完成**：倬實測 v0.3.1「速度快多了」，同意後推 `v0.3.1` 正式 tag。
- **未完成**：MiniMax 漫畫模式為何沒譯文仍待新紀錄（需開「包含原文」後翻幾頁再匯出）；`v0.3.0` 未單獨打 tag（已被 v0.3.1 取代，不補）。
- **下一步**：倬有空時匯出漫畫模式紀錄 → 依 `comic_parse` 決定改提示詞或換視覺模型（換預設模型先問倬）。
