package com.tachibanayu24.brainprotector.blocker

import android.graphics.Rect
import android.view.accessibility.AccessibilityNodeInfo

/**
 * X（Twitter）おすすめタブブロッカー
 * おすすめタブがアクティブな場合、フォロー中タブに切り替える
 */
class TwitterRecommendBlocker : ContentBlocker {
    override val targetPackage = "com.twitter.android"
    override val displayName = "X おすすめタブ"
    override val settingsKey = "twitter_recommend_enabled"

    companion object {
        private const val COOLDOWN_MS = 1500L
    }

    private var lastBlockTime = 0L
    private var followingTabNode: AccessibilityNodeInfo? = null

    override fun shouldBlock(rootNode: AccessibilityNodeInfo): Boolean {
        if (System.currentTimeMillis() - lastBlockTime < COOLDOWN_MS) {
            return false
        }

        followingTabNode = null
        var forYouSelected: Boolean? = null
        var followingSelected: Boolean? = null

        scanTabBar(rootNode) { contentDesc, node ->
            when (contentDesc) {
                "おすすめ" -> if (forYouSelected == null) forYouSelected = node.isSelected
                "フォロー中" -> if (followingSelected == null) {
                    followingSelected = node.isSelected
                    followingTabNode = node
                }
            }
        }

        return forYouSelected == true && followingSelected == false && followingTabNode != null
    }

    override fun performBlockAction(rootNode: AccessibilityNodeInfo): BlockAction {
        lastBlockTime = System.currentTimeMillis()
        return followingTabNode?.let { BlockAction.ClickNode(it) } ?: BlockAction.GoBack
    }

    /**
     * タブバーのタブを走査する。
     * contentDescription を持つ View の親が selected / clickable を持つタブ本体になっているため、
     * 親をタブとしてコールバックに渡す。
     */
    private fun scanTabBar(node: AccessibilityNodeInfo, callback: (String, AccessibilityNodeInfo) -> Unit) {
        val contentDesc = node.contentDescription?.toString() ?: ""

        if (contentDesc == "おすすめ" || contentDesc == "フォロー中") {
            val bounds = Rect()
            node.getBoundsInScreen(bounds)
            // タブバーの位置（Y座標200-500）のみ対象
            if (bounds.top in 200..500) {
                node.parent?.let { callback(contentDesc, it) }
            }
        }

        for (i in 0 until node.childCount) {
            node.getChild(i)?.let { scanTabBar(it, callback) }
        }
    }
}
