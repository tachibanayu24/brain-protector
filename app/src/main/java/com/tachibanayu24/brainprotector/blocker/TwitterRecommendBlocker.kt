package com.tachibanayu24.brainprotector.blocker

import android.view.accessibility.AccessibilityNodeInfo

/**
 * X（Twitter）おすすめタブブロッカー
 * おすすめタブを検出して「フォロー中」タブに切り替える
 */
class TwitterRecommendBlocker : ContentBlocker {
    override val targetPackage = "com.twitter.android"
    override val displayName = "X おすすめタブ"
    override val settingsKey = "twitter_recommend_enabled"

    // おすすめタブを示すテキストパターン
    private val forYouPatterns = listOf(
        "おすすめ",
        "For you",
        "For You"
    )

    // フォロー中タブを示すテキストパターン
    private val followingPatterns = listOf(
        "フォロー中",
        "Following"
    )

    private var followingTabNode: AccessibilityNodeInfo? = null

    override fun shouldBlock(rootNode: AccessibilityNodeInfo): Boolean {
        followingTabNode = null
        return isForYouTabActive(rootNode)
    }

    override fun performBlockAction(rootNode: AccessibilityNodeInfo): BlockAction {
        // フォロー中タブが見つかっていればそれをクリック
        followingTabNode?.let { node ->
            return BlockAction.ClickNode(node)
        }

        // 見つからなければフォロー中タブを探す
        findFollowingTab(rootNode)?.let { node ->
            return BlockAction.ClickNode(node)
        }

        // どうしても見つからなければ戻る
        return BlockAction.GoBack
    }

    /**
     * 「おすすめ」タブがアクティブかどうかを判定
     * 同時に「フォロー中」タブも探しておく
     */
    private fun isForYouTabActive(node: AccessibilityNodeInfo): Boolean {
        // タブバーを探す
        val isTabElement = node.className?.contains("Tab") == true ||
                node.viewIdResourceName?.contains("tab") == true

        if (isTabElement) {
            val text = node.text?.toString() ?: node.contentDescription?.toString() ?: ""

            // おすすめタブで選択状態かチェック
            forYouPatterns.forEach { pattern ->
                if (text.contains(pattern, ignoreCase = true)) {
                    if (node.isSelected || node.isChecked || isActiveTab(node)) {
                        return true
                    }
                }
            }

            // フォロー中タブを記録
            followingPatterns.forEach { pattern ->
                if (text.contains(pattern, ignoreCase = true)) {
                    followingTabNode = node
                }
            }
        }

        // 子ノードを再帰的にチェック
        for (i in 0 until node.childCount) {
            node.getChild(i)?.let { child ->
                if (isForYouTabActive(child)) {
                    return true
                }
            }
        }

        return false
    }

    /**
     * タブがアクティブ状態かどうかをチェック
     */
    private fun isActiveTab(node: AccessibilityNodeInfo): Boolean {
        // 選択状態のチェック
        if (node.isSelected || node.isChecked) {
            return true
        }

        // contentDescriptionに「選択中」などが含まれるかチェック
        node.contentDescription?.toString()?.let { desc ->
            if (desc.contains("selected", ignoreCase = true) ||
                desc.contains("選択", ignoreCase = true) ||
                desc.contains("active", ignoreCase = true)
            ) {
                return true
            }
        }

        return false
    }

    /**
     * フォロー中タブを探す
     */
    private fun findFollowingTab(node: AccessibilityNodeInfo): AccessibilityNodeInfo? {
        val text = node.text?.toString() ?: node.contentDescription?.toString() ?: ""

        followingPatterns.forEach { pattern ->
            if (text.contains(pattern, ignoreCase = true)) {
                if (node.isClickable) {
                    return node
                }
            }
        }

        for (i in 0 until node.childCount) {
            node.getChild(i)?.let { child ->
                findFollowingTab(child)?.let { found ->
                    return found
                }
            }
        }

        return null
    }
}
