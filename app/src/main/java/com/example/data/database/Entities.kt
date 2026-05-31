package com.example.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "message_history")
data class MessageHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val originalText: String,
    val recipient: String,
    val language: String,
    val detectedMood: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isFavorite: Boolean = false,
    
    // Tone responses
    val lovingResponse: String = "",
    val respectfulResponse: String = "",
    val professionalResponse: String = "",
    val funnyResponse: String = "",
    val emotionalResponse: String = "",
    val friendlyResponse: String = "",
    val motivationalResponse: String = "",
    val directResponse: String = "",
    
    // Communication scores (0-100)
    val romanceScore: Int = 0,
    val humorScore: Int = 0,
    val politenessScore: Int = 0,
    val confidenceScore: Int = 0,
    val professionalScore: Int = 0
)

@Entity(tableName = "favorite_voices")
data class FavoriteVoiceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val text: String,
    val voiceType: String,
    val pitch: Float,
    val speed: Float,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "user_settings")
data class UserSettingsEntity(
    @PrimaryKey val id: String = "current_user",
    val username: String = "MymchT User",
    val email: String = "user@mymcht.com",
    val isPremium: Boolean = false,
    val dailyGenerationsCount: Int = 0,
    val streakCount: Int = 1,
    val lastActiveTimestamp: Long = System.currentTimeMillis()
)
