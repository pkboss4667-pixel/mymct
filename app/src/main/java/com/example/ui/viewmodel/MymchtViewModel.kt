package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.database.AppDatabase
import com.example.data.database.FavoriteVoiceEntity
import com.example.data.database.MessageHistoryEntity
import com.example.data.database.UserSettingsEntity
import com.example.data.repository.MessageRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class MymchtViewModel(application: Application) : AndroidViewModel(application) {
    
    private val database = AppDatabase.getDatabase(application)
    private val repository = MessageRepository(
        database.messageHistoryDao(),
        database.favoriteVoiceDao(),
        database.userSettingsDao()
    )

    // UI Input States
    private val _inputText = MutableStateFlow("")
    val inputText: StateFlow<String> = _inputText.asStateFlow()

    private val _selectedRecipient = MutableStateFlow("Girlfriend")
    val selectedRecipient: StateFlow<String> = _selectedRecipient.asStateFlow()

    private val _selectedLanguage = MutableStateFlow("Hinglish")
    val selectedLanguage: StateFlow<String> = _selectedLanguage.asStateFlow()

    private val _detectedMood = MutableStateFlow("Neutral")
    val detectedMood: StateFlow<String> = _detectedMood.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _currentResult = MutableStateFlow<MessageHistoryEntity?>(null)
    val currentResult: StateFlow<MessageHistoryEntity?> = _currentResult.asStateFlow()

    // Active screen tone tracking
    private val _selectedToneName = MutableStateFlow("Loving")
    val selectedToneName: StateFlow<String> = _selectedToneName.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    // Database derived reactive Flows
    val allHistory: StateFlow<List<MessageHistoryEntity>> = repository.allHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allFavorites: StateFlow<List<MessageHistoryEntity>> = repository.allFavorites
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favoriteVoices: StateFlow<List<FavoriteVoiceEntity>> = repository.favoriteVoices
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userSettings: StateFlow<UserSettingsEntity?> = repository.userSettings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Emotion list helper
    val moodBadgeEmojis = mapOf(
        "Happy" to "😊",
        "Sad" to "😔",
        "Angry" to "😡",
        "Romantic" to "❤️",
        "Respectful" to "🙏",
        "Frustrated" to "😤",
        "Motivational" to "💪",
        "Funny" to "😂",
        "Neutral" to "💬"
    )

    init {
        // Initialize user settings in DB
        viewModelScope.launch {
            repository.getOrInitializeSettings()
        }
    }

    fun setInputText(text: String) {
        _inputText.value = text
        _detectedMood.value = analyzeMoodInRealTime(text)
    }

    fun setRecipient(recipient: String) {
        _selectedRecipient.value = recipient
    }

    fun setLanguage(language: String) {
        _selectedLanguage.value = language
    }

    fun setSelectedToneName(tone: String) {
        _selectedToneName.value = tone
    }

    fun clearError() {
        _errorMessage.value = null
    }

    // Real-Time Local Keyword Emotion Detection Analyzer
    private fun analyzeMoodInRealTime(text: String): String {
        val lower = text.lowercase().trim()
        if (lower.isEmpty()) return "Neutral"
        
        return when {
            lower.contains("hate") || lower.contains("angry") || lower.contains("gussa") || lower.contains("bewafa") || lower.contains("fight") -> "Angry"
            lower.contains("missing you") || lower.contains("love") || lower.contains("pyar") || lower.contains("ishq") || lower.contains("janu") || lower.contains("sona") -> "Romantic"
            lower.contains("sorry") || lower.contains("cry") || lower.contains("miss") || lower.contains("sad") || lower.contains("udaas") || lower.contains("dard") -> "Sad"
            lower.contains("please") || lower.contains("respect") || lower.contains("thanks") || lower.contains("sir") || lower.contains("madam") || lower.contains("dhanyawad") || lower.contains("shukriya") -> "Respectful"
            lower.contains("win") || lower.contains("focus") || lower.contains("success") || lower.contains("target") || lower.contains("goal") || lower.contains("hustle") || lower.contains("motivation") -> "Motivational"
            lower.contains("joke") || lower.contains("funny") || lower.contains("haha") || lower.contains("lol") || lower.contains("comedy") -> "Funny"
            lower.contains("annoyed") || lower.contains("irritate") || lower.contains("frustrated") || lower.contains("pareshan") -> "Frustrated"
            lower.contains("party") || lower.contains("yay") || lower.contains("happy") || lower.contains("birthday") || lower.contains("mubarak") || lower.contains("khush") -> "Happy"
            else -> "Neutral"
        }
    }

    // Action Methods
    fun composeMessage(onSuccess: () -> Unit) {
        val text = _inputText.value.trim()
        val recipient = _selectedRecipient.value
        val language = _selectedLanguage.value

        if (text.isEmpty()) {
            _errorMessage.value = "Please write a message first!"
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            
            try {
                // Check daily usage quota for free plan
                val current = repository.getOrInitializeSettings()
                if (!current.isPremium && current.dailyGenerationsCount >= 20) {
                    _errorMessage.value = "Daily free generation limit (20) reached. Upgrade to Premium for infinite drafts!"
                    _isLoading.value = false
                    return@launch
                }

                val result = repository.analyzeAndComposeMessage(text, recipient, language)
                _currentResult.value = result
                
                // Select first tone as default displayed
                _selectedToneName.value = "Loving"
                
                onSuccess()
            } catch (e: Exception) {
                _errorMessage.value = "Error compiling message: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun generateDailyThemeContent(category: String, language: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                val current = repository.getOrInitializeSettings()
                if (!current.isPremium && current.dailyGenerationsCount >= 20) {
                    _errorMessage.value = "Daily free generation limit (20) reached. Upgrade to Premium to generate Daily Content!"
                    _isLoading.value = false
                    return@launch
                }

                val result = repository.generateDailyContent(category, language)
                _currentResult.value = result
                _selectedToneName.value = "Loving"
                onSuccess()
            } catch (e: Exception) {
                _errorMessage.value = "Error generating daily content: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun toggleFavorite(historyId: Long) {
        viewModelScope.launch {
            val historyItem = allHistory.value.find { it.id == historyId }
            if (historyItem != null) {
                repository.updateFavoriteStatus(historyId, !historyItem.isFavorite)
                // If it is our current displayed result, sync the state as well
                if (_currentResult.value?.id == historyId) {
                    _currentResult.value = _currentResult.value?.copy(isFavorite = !historyItem.isFavorite)
                }
            }
        }
    }

    fun saveTtsVoiceChoice(text: String, voiceStyle: String) {
        viewModelScope.launch {
            repository.saveFavoriteVoice(text, voiceStyle, 1.0f, 1.0f)
        }
    }

    fun deleteHistoryItem(id: Long) {
        viewModelScope.launch {
            repository.deleteHistory(id)
        }
    }

    fun deleteVoiceClip(id: Long) {
        viewModelScope.launch {
            repository.deleteVoice(id)
        }
    }

    fun activatePremiumSubscription() {
        viewModelScope.launch {
            val current = repository.getOrInitializeSettings()
            repository.saveUserSettings(current.copy(isPremium = true))
        }
    }

    fun updateProfile(username: String, email: String) {
        viewModelScope.launch {
            val current = repository.getOrInitializeSettings()
            repository.saveUserSettings(current.copy(username = username, email = email))
        }
    }

    fun resetDailyCount() {
        viewModelScope.launch {
            val current = repository.getOrInitializeSettings()
            repository.saveUserSettings(current.copy(dailyGenerationsCount = 0))
        }
    }
}
