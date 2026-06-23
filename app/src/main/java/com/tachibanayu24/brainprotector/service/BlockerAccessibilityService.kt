package com.tachibanayu24.brainprotector.service

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import com.tachibanayu24.brainprotector.blocker.BlockAction
import com.tachibanayu24.brainprotector.blocker.BlockerRegistry
import com.tachibanayu24.brainprotector.notification.WarningNotificationManager
import com.tachibanayu24.brainprotector.settings.SettingsRepository
import com.tachibanayu24.brainprotector.statistics.BlockerType
import com.tachibanayu24.brainprotector.statistics.StatisticsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * メインのアクセシビリティサービス
 * UI変更イベントを監視し、ブロック対象を検出してアクションを実行
 */
class BlockerAccessibilityService : AccessibilityService() {

    companion object {
        private const val TAG = "BlockerService"

        // サービスのインスタンスを保持（設定画面からの状態確認用）
        var instance: BlockerAccessibilityService? = null
            private set

        fun isRunning(): Boolean = instance != null
    }

    private lateinit var notificationManager: WarningNotificationManager
    private lateinit var settingsRepository: SettingsRepository
    private lateinit var statisticsRepository: StatisticsRepository

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private var lastBlockTime = 0L
    private val blockCooldown = 1000L // 1秒間は連続ブロックしない

    override fun onCreate() {
        super.onCreate()
        notificationManager = WarningNotificationManager(this)
        settingsRepository = SettingsRepository(this)
        statisticsRepository = StatisticsRepository(this)
        Log.d(TAG, "Service created")
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this

        // サービス設定を更新
        serviceInfo = serviceInfo.apply {
            eventTypes = AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED or
                    AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED
            feedbackType = AccessibilityServiceInfo.FEEDBACK_GENERIC
            flags = AccessibilityServiceInfo.FLAG_REPORT_VIEW_IDS or
                    AccessibilityServiceInfo.FLAG_INCLUDE_NOT_IMPORTANT_VIEWS
            notificationTimeout = 100
        }

        Log.d(TAG, "Service connected")
    }

    override fun onDestroy() {
        super.onDestroy()
        instance = null
        serviceScope.cancel()
        Log.d(TAG, "Service destroyed")
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        event ?: return

        val packageName = event.packageName?.toString() ?: return

        // 対象パッケージかチェック
        if (packageName !in BlockerRegistry.getTargetPackages()) {
            return
        }

        // クールダウン中はスキップ
        val currentTime = System.currentTimeMillis()
        if (currentTime - lastBlockTime < blockCooldown) {
            return
        }

        // ルートノードを取得
        val rootNode = rootInActiveWindow ?: return

        try {
            // パッケージに対応するブロッカーを取得
            val blockers = BlockerRegistry.getBlockersForPackage(packageName)

            for (blocker in blockers) {
                // ブロッカーが有効かチェック
                if (!settingsRepository.isBlockerEnabled(blocker.settingsKey)) {
                    continue
                }

                // ブロック対象かチェック
                if (blocker.shouldBlock(rootNode)) {
                    Log.d(TAG, "Blocking ${blocker.displayName}")

                    // ブロックアクションを実行
                    when (val action = blocker.performBlockAction(rootNode)) {
                        is BlockAction.GoBack -> {
                            performGlobalAction(GLOBAL_ACTION_BACK)
                        }
                        is BlockAction.ClickNode -> {
                            action.node.performAction(android.view.accessibility.AccessibilityNodeInfo.ACTION_CLICK)
                        }
                        is BlockAction.None -> {
                            // 何もしない
                        }
                    }

                    // 警告通知を表示
                    notificationManager.showWarning(blocker.displayName)

                    // 統計を記録
                    val blockerType = when (blocker.settingsKey) {
                        "youtube_shorts_enabled" -> BlockerType.YOUTUBE_SHORTS
                        "twitter_recommend_enabled" -> BlockerType.TWITTER_RECOMMEND
                        "instagram_reels_enabled" -> BlockerType.INSTAGRAM_REELS
                        else -> null
                    }
                    blockerType?.let { type ->
                        serviceScope.launch {
                            statisticsRepository.recordBlock(type)
                        }
                    }

                    lastBlockTime = currentTime
                    break // 1回のイベントで1つのブロックのみ
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error processing event", e)
        } finally {
            rootNode.recycle()
        }
    }

    override fun onInterrupt() {
        Log.d(TAG, "Service interrupted")
    }
}
