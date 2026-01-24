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

    // YouTube ShortsのUI要素を識別するためのパターン
    private val shortsIndicators = listOf(
        "shorts_video_player",
        "reel_player_page",
        "shorts_container",
        "reel_recycler",
        "shorts_player"
    )

    // Shortsタブやボタンに関連するテキスト
    private val shortsTextPatterns = listOf(
        "Shorts",
        "ショート"
    )

    override fun shouldBlock(rootNode: AccessibilityNodeInfo): Boolean {
        return isShortsPlayerActive(rootNode)
    }

    override fun performBlockAction(rootNode: AccessibilityNodeInfo): BlockAction {
        return BlockAction.GoBack
    }

    /**
     * Shorts動画プレーヤーがアクティブかどうかを判定
     */
    private fun isShortsPlayerActive(node: AccessibilityNodeInfo): Boolean {
        // viewIdでShortsプレーヤーを検出
        node.viewIdResourceName?.let { viewId ->
            shortsIndicators.forEach { indicator ->
                if (viewId.contains(indicator, ignoreCase = true)) {
                    return true
                }
            }
        }

        // 縦スワイプ可能なビデオプレーヤー + Shorts関連のUIがあるかチェック
        if (hasVerticalScrollableVideoPlayer(node) && hasShortsUIElements(node)) {
            return true
        }

        // 子ノードを再帰的にチェック
        for (i in 0 until node.childCount) {
            node.getChild(i)?.let { child ->
                if (isShortsPlayerActive(child)) {
                    child.recycle()
                    return true
                }
                child.recycle()
            }
        }

        return false
    }

    /**
     * 縦スワイプ可能なビデオプレーヤーがあるかチェック
     */
    private fun hasVerticalScrollableVideoPlayer(node: AccessibilityNodeInfo): Boolean {
        if (node.isScrollable && node.className?.contains("RecyclerView") == true) {
            return true
        }

        for (i in 0 until node.childCount) {
            node.getChild(i)?.let { child ->
                if (hasVerticalScrollableVideoPlayer(child)) {
                    child.recycle()
                    return true
                }
                child.recycle()
            }
        }
        return false
    }

    /**
     * Shorts関連のUI要素があるかチェック
     */
    private fun hasShortsUIElements(node: AccessibilityNodeInfo): Boolean {
        node.text?.toString()?.let { text ->
            shortsTextPatterns.forEach { pattern ->
                if (text.contains(pattern, ignoreCase = true)) {
                    return true
                }
            }
        }

        node.contentDescription?.toString()?.let { desc ->
            shortsTextPatterns.forEach { pattern ->
                if (desc.contains(pattern, ignoreCase = true)) {
                    return true
                }
            }
        }

        for (i in 0 until node.childCount) {
            node.getChild(i)?.let { child ->
                if (hasShortsUIElements(child)) {
                    child.recycle()
                    return true
                }
                child.recycle()
            }
        }
        return false
    }
}
