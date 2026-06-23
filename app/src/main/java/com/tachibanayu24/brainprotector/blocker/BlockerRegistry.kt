package com.tachibanayu24.brainprotector.blocker

/**
 * 登録されているブロッカーを管理するレジストリ
 * 新しいブロッカーを追加する場合はここに登録する
 */
object BlockerRegistry {
    private val blockers: List<ContentBlocker> = listOf(
        YouTubeShortsBlocker(),
        TwitterRecommendBlocker(),
        InstagramReelsBlocker()
    )

    /**
     * すべてのブロッカーを取得
     */
    fun getAllBlockers(): List<ContentBlocker> = blockers

    /**
     * パッケージ名に対応するブロッカーを取得
     */
    fun getBlockersForPackage(packageName: String): List<ContentBlocker> {
        return blockers.filter { it.targetPackage == packageName }
    }

    /**
     * 監視対象のパッケージ名一覧を取得
     */
    fun getTargetPackages(): Set<String> {
        return blockers.map { it.targetPackage }.toSet()
    }
}
