package com.tachibanayu24.brainprotector.blocker

import android.view.accessibility.AccessibilityNodeInfo

/**
 * コンテンツブロッカーの抽象インターフェース
 * 各プラットフォーム（YouTube, X等）のブロッカーはこれを実装する
 */
interface ContentBlocker {
    /** 対象パッケージ名 */
    val targetPackage: String

    /** ブロッカーの表示名 */
    val displayName: String

    /** 設定キー */
    val settingsKey: String

    /**
     * ブロック対象かどうかを判定
     * @param rootNode 現在の画面のルートノード
     * @return ブロック対象の場合true
     */
    fun shouldBlock(rootNode: AccessibilityNodeInfo): Boolean

    /**
     * ブロックアクションを実行
     * @param rootNode 現在の画面のルートノード
     * @return 実行したアクションの種類
     */
    fun performBlockAction(rootNode: AccessibilityNodeInfo): BlockAction
}

/**
 * ブロック時に実行するアクション
 */
sealed class BlockAction {
    /** 戻るボタンを押す */
    object GoBack : BlockAction()

    /** 特定のノードをクリックする */
    data class ClickNode(val node: AccessibilityNodeInfo) : BlockAction()

    /** 何もしない */
    object None : BlockAction()
}
