package com.tachibanayu24.brainprotector.blocker

import android.view.accessibility.AccessibilityNodeInfo

/**
 * Instagram リール ブロッカー
 * リールタブ（フルスクリーンのリール再生画面）を開いている場合に戻る。
 *
 * Instagram内部ではリールは「clips」というコードネームで扱われる。
 * 注意点として、ホームフィードにもインラインのリールが埋め込まれており、
 * 再生画面と同じ clips_viewer_* 系の viewId がホーム画面にも常時存在する。
 * そのため viewId の有無だけでは再生画面とフィードを区別できない。
 *
 * 代わりに、ナビゲーションバーのリールタブ (clips_tab) が選択状態
 * (isSelected=true) かどうかで「リールタブを開いている」ことを判定する。
 * ホームフィード上のインラインリールでは clips_tab は非選択のままなので
 * 誤爆しない（X おすすめタブブロッカーと同じ「選択タブ」方式）。
 *
 * 注意: Instagramはアプリ更新で viewId が変わる可能性がある。
 * 効かなくなった場合は Layout Inspector 等で clips_tab を確認して調整すること。
 */
class InstagramReelsBlocker : ContentBlocker {
    override val targetPackage = "com.instagram.android"
    override val displayName = "Instagram リール"
    override val settingsKey = "instagram_reels_enabled"

    // ナビゲーションバーのリールタブの viewId（末尾セグメント）
    private val reelsTabId = "clips_tab"

    override fun shouldBlock(rootNode: AccessibilityNodeInfo): Boolean {
        return isReelsTabSelected(rootNode)
    }

    override fun performBlockAction(rootNode: AccessibilityNodeInfo): BlockAction {
        return BlockAction.GoBack
    }

    /**
     * リールタブが選択状態（リールを開いている）かどうかを判定。
     * ホームフィード上のインラインリールでは clips_tab は非選択のため誤爆しない。
     */
    private fun isReelsTabSelected(node: AccessibilityNodeInfo): Boolean {
        val viewId = node.viewIdResourceName
        if (viewId != null &&
            viewId.substringAfterLast('/') == reelsTabId &&
            node.isSelected
        ) {
            return true
        }

        for (i in 0 until node.childCount) {
            node.getChild(i)?.let { child ->
                val result = isReelsTabSelected(child)
                child.recycle()
                if (result) {
                    return true
                }
            }
        }

        return false
    }
}
