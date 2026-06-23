package com.tachibanayu24.brainprotector.statistics

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.WeekFields
import java.util.Locale

private val Context.statisticsDataStore: DataStore<Preferences> by preferencesDataStore(name = "statistics")

/**
 * ブロック統計データの保存・取得を管理
 */
class StatisticsRepository(private val context: Context) {

    companion object {
        private const val KEY_PREFIX = "stats"
        private val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
    }

    /**
     * ブロックを記録
     */
    suspend fun recordBlock(blockerType: BlockerType) {
        val today = LocalDate.now()
        val key = createKey(today, blockerType)
        context.statisticsDataStore.edit { preferences ->
            val current = preferences[intPreferencesKey(key)] ?: 0
            preferences[intPreferencesKey(key)] = current + 1
        }
    }

    /**
     * 日別の統計を取得（過去7日間）
     */
    fun getDailyStats(): Flow<List<DailyStats>> {
        return context.statisticsDataStore.data.map { preferences ->
            val today = LocalDate.now()
            (0..6).reversed().map { daysAgo ->
                val date = today.minusDays(daysAgo.toLong())
                val youtubeKey = createKey(date, BlockerType.YOUTUBE_SHORTS)
                val twitterKey = createKey(date, BlockerType.TWITTER_RECOMMEND)
                val instagramKey = createKey(date, BlockerType.INSTAGRAM_REELS)

                DailyStats(
                    date = date,
                    youtubeCount = preferences[intPreferencesKey(youtubeKey)] ?: 0,
                    twitterCount = preferences[intPreferencesKey(twitterKey)] ?: 0,
                    instagramCount = preferences[intPreferencesKey(instagramKey)] ?: 0
                )
            }
        }
    }

    /**
     * 週別の統計を取得（過去4週間）
     */
    fun getWeeklyStats(): Flow<List<WeeklyStats>> {
        return context.statisticsDataStore.data.map { preferences ->
            val today = LocalDate.now()
            val weekFields = WeekFields.of(Locale.getDefault())

            (0..3).reversed().map { weeksAgo ->
                val weekStart = today.minusWeeks(weeksAgo.toLong())
                    .with(weekFields.dayOfWeek(), 1)

                var youtubeTotal = 0
                var twitterTotal = 0
                var instagramTotal = 0

                for (dayOffset in 0..6) {
                    val date = weekStart.plusDays(dayOffset.toLong())
                    val youtubeKey = createKey(date, BlockerType.YOUTUBE_SHORTS)
                    val twitterKey = createKey(date, BlockerType.TWITTER_RECOMMEND)
                    val instagramKey = createKey(date, BlockerType.INSTAGRAM_REELS)

                    youtubeTotal += preferences[intPreferencesKey(youtubeKey)] ?: 0
                    twitterTotal += preferences[intPreferencesKey(twitterKey)] ?: 0
                    instagramTotal += preferences[intPreferencesKey(instagramKey)] ?: 0
                }

                WeeklyStats(
                    weekStart = weekStart,
                    weekNumber = weekStart.get(weekFields.weekOfWeekBasedYear()),
                    youtubeCount = youtubeTotal,
                    twitterCount = twitterTotal,
                    instagramCount = instagramTotal
                )
            }
        }
    }

    /**
     * 今週と先週の合計を取得（トレンド計算用）
     */
    suspend fun getWeeklyTotals(): Pair<Int, Int> {
        val preferences = context.statisticsDataStore.data.first()
        val today = LocalDate.now()
        val weekFields = WeekFields.of(Locale.getDefault())

        var thisWeekTotal = 0
        var lastWeekTotal = 0

        val thisWeekStart = today.with(weekFields.dayOfWeek(), 1)
        val lastWeekStart = thisWeekStart.minusWeeks(1)

        for (dayOffset in 0..6) {
            // 今週
            val thisWeekDate = thisWeekStart.plusDays(dayOffset.toLong())
            if (!thisWeekDate.isAfter(today)) {
                val youtubeKey = createKey(thisWeekDate, BlockerType.YOUTUBE_SHORTS)
                val twitterKey = createKey(thisWeekDate, BlockerType.TWITTER_RECOMMEND)
                val instagramKey = createKey(thisWeekDate, BlockerType.INSTAGRAM_REELS)
                thisWeekTotal += preferences[intPreferencesKey(youtubeKey)] ?: 0
                thisWeekTotal += preferences[intPreferencesKey(twitterKey)] ?: 0
                thisWeekTotal += preferences[intPreferencesKey(instagramKey)] ?: 0
            }

            // 先週
            val lastWeekDate = lastWeekStart.plusDays(dayOffset.toLong())
            val youtubeKey = createKey(lastWeekDate, BlockerType.YOUTUBE_SHORTS)
            val twitterKey = createKey(lastWeekDate, BlockerType.TWITTER_RECOMMEND)
            val instagramKey = createKey(lastWeekDate, BlockerType.INSTAGRAM_REELS)
            lastWeekTotal += preferences[intPreferencesKey(youtubeKey)] ?: 0
            lastWeekTotal += preferences[intPreferencesKey(twitterKey)] ?: 0
            lastWeekTotal += preferences[intPreferencesKey(instagramKey)] ?: 0
        }

        return Pair(thisWeekTotal, lastWeekTotal)
    }

    /**
     * 総ブロック数を取得
     */
    fun getTotalBlockCount(): Flow<Int> {
        return context.statisticsDataStore.data.map { preferences ->
            preferences.asMap().values
                .filterIsInstance<Int>()
                .sum()
        }
    }

    private fun createKey(date: LocalDate, blockerType: BlockerType): String {
        return "${KEY_PREFIX}_${date.format(dateFormatter)}_${blockerType.name}"
    }
}

/**
 * ブロッカーの種類
 */
enum class BlockerType {
    YOUTUBE_SHORTS,
    TWITTER_RECOMMEND,
    INSTAGRAM_REELS
}

/**
 * 日別統計データ
 */
data class DailyStats(
    val date: LocalDate,
    val youtubeCount: Int,
    val twitterCount: Int,
    val instagramCount: Int
) {
    val total: Int get() = youtubeCount + twitterCount + instagramCount
}

/**
 * 週別統計データ
 */
data class WeeklyStats(
    val weekStart: LocalDate,
    val weekNumber: Int,
    val youtubeCount: Int,
    val twitterCount: Int,
    val instagramCount: Int
) {
    val total: Int get() = youtubeCount + twitterCount + instagramCount
}
