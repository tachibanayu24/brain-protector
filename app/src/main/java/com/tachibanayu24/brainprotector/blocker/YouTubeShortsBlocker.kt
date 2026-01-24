package com.tachibanayu24.brainprotector.blocker

import android.view.accessibility.AccessibilityNodeInfo

/**
 * YouTube Shorts ブロッカー
 * ショート動画の再生画面を検出して戻る
 */
class YouTubeShortsBlocker : ContentBlocker {
    override val targetPackage = "com.google.android.youtube"
    override val displayName = "YouTube Shorts"
    override val settingsKey = "youtube_shorts_enabled"

    // ショート動画再生画面特有のviewId（これらが存在したらショート再生中）
    private val shortsPlayerIndicators = listOf(
        "reel_player_page_container",
        "reel_recycler",
        "shorts_player_container",
        "reel_progress_bar",
        "reel_player"
    )

    override fun shouldBlock(rootNode: AccessibilityNodeInfo): Boolean {
        return isShortsPlayerScreen(rootNode)
    }

    override fun performBlockAction(rootNode: AccessibilityNodeInfo): BlockAction {
        return BlockAction.GoBack
    }

    /**
     * ショート動画再生画面かどうかを判定
     * viewIdベースで厳密に検出
     */
    private fun isShortsPlayerScreen(node: AccessibilityNodeInfo): Boolean {
        // viewIdでショートプレーヤー画面を検出
        node.viewIdResourceName?.let { viewId ->
            shortsPlayerIndicators.forEach { indicator ->
                if (viewId.contains(indicator, ignoreCase = true)) {
                    return true
                }
            }
        }

        // 子ノードを再帰的にチェック
        for (i in 0 until node.childCount) {
            node.getChild(i)?.let { child ->
                val result = isShortsPlayerScreen(child)
                child.recycle()
                if (result) {
                    return true
                }
            }
        }

        return false
    }
}
