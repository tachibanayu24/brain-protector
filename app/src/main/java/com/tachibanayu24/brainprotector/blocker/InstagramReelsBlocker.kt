package com.tachibanayu24.brainprotector.blocker

import android.view.accessibility.AccessibilityNodeInfo

/**
 * Instagram リール ブロッカー
 * リール再生画面を検出して戻る
 *
 * Instagram内部ではリールは「clips」というコードネームで扱われるため、
 * リールビューア特有のviewId（clips_viewer系）を検出する。
 *
 * 注意: Instagramはアプリ更新でviewIdが変わる可能性があるため、
 * 効かなくなった場合はLayout Inspectorで実機のviewIdを確認して
 * clipsPlayerIndicators を調整すること。
 */
class InstagramReelsBlocker : ContentBlocker {
    override val targetPackage = "com.instagram.android"
    override val displayName = "Instagram リール"
    override val settingsKey = "instagram_reels_enabled"

    // リール再生画面特有のviewId（これらが存在したらリール再生中）
    private val clipsPlayerIndicators = listOf(
        "clips_viewer_view_pager",
        "clips_viewer_recycler_view",
        "clips_viewer_layout",
        "clips_viewer_container",
        "clips_swipe_refresh_container",
        "reel_viewer_media_container"
    )

    override fun shouldBlock(rootNode: AccessibilityNodeInfo): Boolean {
        return isReelsPlayerScreen(rootNode)
    }

    override fun performBlockAction(rootNode: AccessibilityNodeInfo): BlockAction {
        return BlockAction.GoBack
    }

    /**
     * リール再生画面かどうかを判定
     * viewIdベースで厳密に検出
     */
    private fun isReelsPlayerScreen(node: AccessibilityNodeInfo): Boolean {
        // viewIdでリールビューア画面を検出
        node.viewIdResourceName?.let { viewId ->
            clipsPlayerIndicators.forEach { indicator ->
                if (viewId.contains(indicator, ignoreCase = true)) {
                    return true
                }
            }
        }

        // 子ノードを再帰的にチェック
        for (i in 0 until node.childCount) {
            node.getChild(i)?.let { child ->
                val result = isReelsPlayerScreen(child)
                child.recycle()
                if (result) {
                    return true
                }
            }
        }

        return false
    }
}
