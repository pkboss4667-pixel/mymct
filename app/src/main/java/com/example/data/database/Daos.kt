package com.example.data.database

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface MessageHistoryDao {
    @Query("SELECT * FROM message_history ORDER BY timestamp DESC")
    fun getAllHistory(): Flow<List<MessageHistoryEntity>>

    @Query("SELECT * FROM message_history WHERE isFavorite = 1 ORDER BY timestamp DESC")
    fun getFavorites(): Flow<List<MessageHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistory(entity: MessageHistoryEntity): Long

    @Query("UPDATE message_history SET isFavorite = :isFav WHERE id = :id")
    suspend fun updateFavorite(id: Long, isFav: Boolean)

    @Query("DELETE FROM message_history WHERE id = :id")
    suspend fun deleteHistory(id: Long)

    @Query("DELETE FROM message_history")
    suspend fun clearHistory()
}

@Dao
interface FavoriteVoiceDao {
    @Query("SELECT * FROM favorite_voices ORDER BY timestamp DESC")
    fun getAllFavoriteVoices(): Flow<List<FavoriteVoiceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVoice(voice: FavoriteVoiceEntity)

    @Query("DELETE FROM favorite_voices WHERE id = :id")
    suspend fun deleteVoice(id: Long)
}

@Dao
interface UserSettingsDao {
    @Query("SELECT * FROM user_settings WHERE id = 'current_user'")
    fun getSettingsFlow(): Flow<UserSettingsEntity?>

    @Query("SELECT * FROM user_settings WHERE id = 'current_user'")
    suspend fun getSettingsDirect(): UserSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveSettings(settings: UserSettingsEntity)
}
