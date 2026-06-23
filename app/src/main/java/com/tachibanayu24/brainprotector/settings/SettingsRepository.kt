package com.tachibanayu24.brainprotector.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

/**
 * 設定の永続化を管理
 */
class SettingsRepository(private val context: Context) {

    companion object {
        private val YOUTUBE_SHORTS_ENABLED = booleanPreferencesKey("youtube_shorts_enabled")
        private val TWITTER_RECOMMEND_ENABLED = booleanPreferencesKey("twitter_recommend_enabled")
        private val INSTAGRAM_REELS_ENABLED = booleanPreferencesKey("instagram_reels_enabled")
    }

    /**
     * YouTube Shortsブロッカーの有効状態を監視
     */
    val youTubeShortsEnabled: Flow<Boolean> = context.dataStore.data
        .map { preferences ->
            preferences[YOUTUBE_SHORTS_ENABLED] ?: true
        }

    /**
     * X おすすめタブブロッカーの有効状態を監視
     */
    val twitterRecommendEnabled: Flow<Boolean> = context.dataStore.data
        .map { preferences ->
            preferences[TWITTER_RECOMMEND_ENABLED] ?: true
        }

    /**
     * Instagram リールブロッカーの有効状態を監視
     */
    val instagramReelsEnabled: Flow<Boolean> = context.dataStore.data
        .map { preferences ->
            preferences[INSTAGRAM_REELS_ENABLED] ?: true
        }

    /**
     * YouTube Shortsブロッカーの有効状態を設定
     */
    suspend fun setYouTubeShortsEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[YOUTUBE_SHORTS_ENABLED] = enabled
        }
    }

    /**
     * X おすすめタブブロッカーの有効状態を設定
     */
    suspend fun setTwitterRecommendEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[TWITTER_RECOMMEND_ENABLED] = enabled
        }
    }

    /**
     * Instagram リールブロッカーの有効状態を設定
     */
    suspend fun setInstagramReelsEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[INSTAGRAM_REELS_ENABLED] = enabled
        }
    }

    /**
     * ブロッカーが有効かどうかを同期的に取得
     * AccessibilityServiceから呼ばれる想定
     */
    fun isBlockerEnabled(settingsKey: String): Boolean {
        return runBlocking {
            context.dataStore.data.first()[booleanPreferencesKey(settingsKey)] ?: true
        }
    }
}
