package com.example.data.repository

import android.util.Log
import com.example.BuildConfig
import com.example.data.api.*
import com.example.data.database.*
import com.squareup.moshi.Moshi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.withContext

class MessageRepository(
    private val messageDao: MessageHistoryDao,
    private val voiceDao: FavoriteVoiceDao,
    private val settingsDao: UserSettingsDao,
    private val moshi: Moshi = GeminiApiClient.moshi
) {
    val allHistory: Flow<List<MessageHistoryEntity>> = messageDao.getAllHistory()
    val allFavorites: Flow<List<MessageHistoryEntity>> = messageDao.getFavorites()
    val favoriteVoices: Flow<List<FavoriteVoiceEntity>> = voiceDao.getAllFavoriteVoices()
    val userSettings: Flow<UserSettingsEntity?> = settingsDao.getSettingsFlow()

    suspend fun getOrInitializeSettings(): UserSettingsEntity = withContext(Dispatchers.IO) {
        val existing = settingsDao.getSettingsDirect()
        if (existing == null) {
            val default = UserSettingsEntity()
            settingsDao.saveSettings(default)
            default
        } else {
            existing
        }
    }

    suspend fun saveUserSettings(settings: UserSettingsEntity) = withContext(Dispatchers.IO) {
        settingsDao.saveSettings(settings)
    }

    suspend fun updateFavoriteStatus(id: Long, isFavorite: Boolean) = withContext(Dispatchers.IO) {
        messageDao.updateFavorite(id, isFavorite)
    }

    suspend fun deleteHistory(id: Long) = withContext(Dispatchers.IO) {
        messageDao.deleteHistory(id)
    }

    suspend fun deleteVoice(id: Long) = withContext(Dispatchers.IO) {
        voiceDao.deleteVoice(id)
    }

    suspend fun saveFavoriteVoice(text: String, voiceType: String, pitch: Float, speed: Float) = withContext(Dispatchers.IO) {
        val voice = FavoriteVoiceEntity(
            text = text,
            voiceType = voiceType,
            pitch = pitch,
            speed = speed
        )
        voiceDao.insertVoice(voice)
    }

    suspend fun analyzeAndComposeMessage(
        inputText: String,
        recipient: String,
        language: String
    ): MessageHistoryEntity = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        
        // Log key presence safely
        Log.d("MymchT", "Gemini API Key loaded: ${apiKey.isNotEmpty() && apiKey != "MY_GEMINI_API_KEY"}")

        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY" || apiKey == "null") {
            Log.w("MymchT", "API key missing, using smart on-device generation engine")
            val fallback = performLocalSimulation(inputText, recipient, language)
            val insertedId = messageDao.insertHistory(fallback)
            return@withContext fallback.copy(id = insertedId)
        }

        val prompt = """
            User message to analyze: "$inputText"
            Recipient relationship: $recipient
            Output Language requested: $language (Note: Hinglish is Hindi language written in Latin/English characters, e.g., "Kya kar rahe ho?").
            
            Based on these credentials, generate appropriate message responses matching the 8 distinct tones.
            Respond strictly in json using the structure:
            {
               "detectedMood": "<Happy|Sad|Angry|Romantic|Respectful|Frustrated|Motivational|Funny>",
               "emojis": "<string containing 2 to 4 recommended emojis>",
               "romanceScore": <0-100 value>,
               "humorScore": <0-100 value>,
               "politenessScore": <0-100 value>,
               "confidenceScore": <0-100 value>,
               "professionalScore": <0-100 value>,
               "loving": "<highly affectionate warmth tailored to recipient in requested language>",
               "respectful": "<deeply polite, courteous version suitable for elder/teacher/boss>",
               "professional": "<clear, formal, business communication version>",
               "funny": "<humorous, playful, bantering, or meme-style version in requested language>",
               "emotional": "<heartfelt, expressive, soulful emotional version>",
               "friendly": "<warm, casual, everyday friendly version>",
               "motivational": "<empowering, high-energy, encouraging version>",
               "direct": "<straightforward, concise, crisp version>"
            }
        """.trimIndent()

        val systemInstruction = """
            You are MymchT, the premium Indian-centric AI communication architect and startup assistant.
            You help people express their intentions perfectly on messaging platforms (WhatsApp, SMS, Telegram, Instagram, Slack, Email).
            Ensure Hinglish is written naturally in Latin characters (e.g. "Mujhe aapse kaam tha", "Pls reply karo na"). 
            Ensure responses are contextually custom-tailored for the specific recipient relationship specified ($recipient).
            For example, Loving responses to a Boss should remain appreciative/respectful but warm, whereas loving replies to a Wife/Girlfriend should be romantic/tender!
            Only reply in valid JSON. No Markdown block wraps (` ```json `), just the raw JSON text.
        """.trimIndent()

        val request = GeminiRequest(
            contents = listOf(Content(parts = listOf(Part(text = prompt)))),
            generationConfig = GenerationConfig(responseMimeType = "application/json", temperature = 0.7f),
            systemInstruction = Content(parts = listOf(Part(text = systemInstruction)))
        )

        try {
            val response = GeminiApiClient.service.generateContent(apiKey, request)
            val jsonText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            if (!jsonText.isNullOrEmpty()) {
                // Clean the text from markdown code blocks in case Gemini ignored system instruction
                val cleanJsonText = jsonText
                    .replace("```json", "")
                    .replace("```", "")
                    .trim()

                val adapter = moshi.adapter(MessageAnalysisResponse::class.java)
                val analysis = adapter.fromJson(cleanJsonText)
                if (analysis != null) {
                    val entity = MessageHistoryEntity(
                        originalText = inputText,
                        recipient = recipient,
                        language = language,
                        detectedMood = analysis.detectedMood,
                        lovingResponse = analysis.loving,
                        respectfulResponse = analysis.respectful,
                        professionalResponse = analysis.professional,
                        funnyResponse = analysis.funny,
                        emotionalResponse = analysis.emotional,
                        friendlyResponse = analysis.friendly,
                        motivationalResponse = analysis.motivational,
                        directResponse = analysis.direct,
                        romanceScore = analysis.romanceScore,
                        humorScore = analysis.humorScore,
                        politenessScore = analysis.politenessScore,
                        confidenceScore = analysis.confidenceScore,
                        professionalScore = analysis.professionalScore
                    )
                    
                    // Increment usage and decrement daily limit if on local free plan
                    updateGenerationCounters()

                    val insertedId = messageDao.insertHistory(entity)
                    return@withContext entity.copy(id = insertedId)
                }
            }
            throw Exception("Failed to decode JSON from model response")
        } catch (e: Exception) {
            Log.e("MymchT", "Gemini REST API Call encountered error", e)
            val fallback = performLocalSimulation(inputText, recipient, language)
            updateGenerationCounters()
            val insertedId = messageDao.insertHistory(fallback)
            return@withContext fallback.copy(id = insertedId)
        }
    }

    suspend fun generateDailyContent(category: String, language: String): MessageHistoryEntity = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        val generatedPrompt = "Generate custom dynamic messages for category: $category in language: $language. Respond with a sample message and distinct tone examples."
        
        // This is a specialized generator that feeds the compost results with beautiful themed wishes.
        // Rather than simple static cards, let's call Gemini or fall back to high-fidelity tailored presets.
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY" || apiKey == "null") {
            return@withContext performDailyContentSimulation(category, language)
        }

        val prompt = """
            Task: Create a masterpiece daily text status content
            Category requested: $category
            Language: $language
            
            Respond with JSON schema matching:
            {
               "detectedMood": "<Happy|Sad|Angry|Romantic|Respectful|Frustrated|Motivational|Funny>",
               "emojis": "<string of relevant theme emojis>",
               "romanceScore": <0-100>,
               "humorScore": <0-100>,
               "politenessScore": <0-100>,
               "confidenceScore": <0-100>,
               "professionalScore": <0-100>,
               "loving": "<Response version 1: Heartfelt Caring version>",
               "respectful": "<Response version 2: Respectful/Polite version>",
               "professional": "<Response version 3: Slick Professional/Refined version>",
               "funny": "<Response version 4: Humorous/Sassy version>",
               "emotional": "<Response version 5: Soul-stirring emotional version>",
               "friendly": "<Response version 6: Warm Friendly everyday casual>",
               "motivational": "<Response version 7: Empowering quotes/High power energy version>",
               "direct": "<Response version 8: Clean, direct modern version>"
            }
        """.trimIndent()

        val request = GeminiRequest(
            contents = listOf(Content(parts = listOf(Part(text = prompt)))),
            generationConfig = GenerationConfig(responseMimeType = "application/json", temperature = 0.85f),
            systemInstruction = Content(parts = listOf(Part(text = "You are a curated daily status content generator.")))
        )

        try {
            val response = GeminiApiClient.service.generateContent(apiKey, request)
            val jsonText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            if (!jsonText.isNullOrEmpty()) {
                val clean = jsonText.replace("```json", "").replace("```", "").trim()
                val analysis = moshi.adapter(MessageAnalysisResponse::class.java).fromJson(clean)
                if (analysis != null) {
                    val entity = MessageHistoryEntity(
                        originalText = "$category in $language",
                        recipient = "Daily Status",
                        language = language,
                        detectedMood = analysis.detectedMood,
                        lovingResponse = analysis.loving,
                        respectfulResponse = analysis.respectful,
                        professionalResponse = analysis.professional,
                        funnyResponse = analysis.funny,
                        emotionalResponse = analysis.emotional,
                        friendlyResponse = analysis.friendly,
                        motivationalResponse = analysis.motivational,
                        directResponse = analysis.direct,
                        romanceScore = analysis.romanceScore,
                        humorScore = analysis.humorScore,
                        politenessScore = analysis.politenessScore,
                        confidenceScore = analysis.confidenceScore,
                        professionalScore = analysis.professionalScore
                    )
                    updateGenerationCounters()
                    val id = messageDao.insertHistory(entity)
                    return@withContext entity.copy(id = id)
                }
            }
            throw Exception("Null parsed JSON")
        } catch (e: Exception) {
            Log.e("MymchT", "Gemini Daily Content API error", e)
            val fallback = performDailyContentSimulation(category, language)
            updateGenerationCounters()
            val id = messageDao.insertHistory(fallback)
            return@withContext fallback.copy(id = id)
        }
    }

    private suspend fun updateGenerationCounters() {
        val settings = getOrInitializeSettings()
        val updated = settings.copy(
            dailyGenerationsCount = settings.dailyGenerationsCount + 1,
            lastActiveTimestamp = System.currentTimeMillis()
        )
        settingsDao.saveSettings(updated)
    }

    // High fidelity on-device simulation generator matching multiple recipient-recipient languages
    private fun performLocalSimulation(inputText: String, recipient: String, language: String): MessageHistoryEntity {
        val cleaned = inputText.trim().lowercase()
        val isHinglish = language.equals("hinglish", ignoreCase = true)
        val isHindi = language.equals("hindi", ignoreCase = true)

        var mood = "Happy"
        var emojis = "😊✨🌟"
        var romance = 45
        var humor = 30
        var politeness = 60
        var confidence = 75
        var professional = 20

        // Context engine detection
        if (cleaned.contains("why") || cleaned.contains("reply") || cleaned.contains("reply kyu nahi")) {
            mood = "Sad"
            emojis = "😔💔🥺"
            romance = 30
            humor = 15
            politeness = 40
            confidence = 50
        } else if (cleaned.contains("love") || cleaned.contains("pyar") || cleaned.contains("miss")) {
            mood = "Romantic"
            emojis = "❤️🥰👩‍❤️‍👨"
            romance = 98
            humor = 40
            politeness = 80
            confidence = 90
        } else if (cleaned.contains("work") || cleaned.contains("office") || cleaned.contains("meeting") || cleaned.contains("sir")) {
            mood = "Respectful"
            emojis = "💼🙏📊"
            romance = 5
            humor = 10
            politeness = 95
            confidence = 85
            professional = 95
        } else if (cleaned.contains("angry") || cleaned.contains("hate") || cleaned.contains("gussa")) {
            mood = "Angry"
            emojis = "😡🔥😤"
            romance = 10
            humor = 10
            politeness = 20
            confidence = 80
        }

        // Response drafting based on language and destination context
        val textTranslate = if (inputText.length > 2) inputText else "How are you? / Kya haal hai?"

        val list = when {
            isHinglish -> {
                listOf(
                    "Hey sweetie ❤️, aapka message nahi aaya toh dil bechain ho gaya. Sab theek hai na? Please reply quickly!",
                    "Aapki busy life samajhta hu 🙏. Jab bhi free ho, please ek baar connect kijiye. Hope you are doing great.",
                    "Hello $recipient. I understand you might be occupied. Please revert when you find a moment to review this message.",
                    "Oye, Reply dene ke kitne paise loge? 😂 Ek ticket khareedni padegi kya aapke calendar ke liye? Replay fast!",
                    "Khabar hi nahi li aapne... 😢 Mann bahut udaas hai. Agar koi sach me yaad kare toh reply de deta hai.",
                    "Hey yaar! Aaj kal bade busy ho gaye ho. Kab mil rahe hain? Free hote hi ek text daal dena!",
                    "Koi baat nahi, busy ho toh focus karo! 💪 Work hard, succeed big! Jab free ho tabhi baat karenge.",
                    "Yaar reply kar do please."
                )
            }
            isHindi -> {
                listOf(
                    "शुभ कामनाएं प्रिय ❤️, आपके संदेश का बेसब्री से इंतज़ार है। कृपया जल्द ही उत्तर दें!",
                    "आदरणीय $recipient, आपकी व्यस्तता को समझता हूँ 🙏। समय मिलने पर कृपया सूचित करें।",
                    "महोदय/महोदया, आपके समय की उपलब्धता पर कृपया इस विषय में विचार विमर्श के लिए संपर्क करें। सादर।",
                    "अरे भाई! संदेश का उत्तर देने के लिए क्या कोई विशेष मुहूर्त निकलवाना पड़ेगा? 😂 कृपया शीघ्र उत्तर दें।",
                    "आपकी खामोशी बहुत कष्ट देती है... 😢 मन अत्यंत व्याकुल है। यदि समय हो तो अवश्य बात करें।",
                    "नमस्ते मित्र! आशा है सब कुशल मंगल होगा। व्यस्तता समाप्त होने पर बात करते हैं।",
                    "अपने लक्ष्य पर ध्यान केंद्रित रखें! 💪 आपकी मेहनत अवश्य रंग लाएगी। सफलता की शुभकामनाएँ।",
                    "कृपया शीघ्र उत्तर दें।"
                )
            }
            else -> { // English
                listOf(
                    "Hey sweetie ❤️, I noticed your silence and got a bit anxious. Hope everything is perfect with you. Miss you lots, talk to me soon!",
                    "Dear $recipient, I fully respect your hectic schedule 🙏. Whenever you are relaxed and free, please drop me a line. Take care!",
                    "Dear $recipient, I hope this message finds you well. I understand you have important commitments. Please let me know your availability.",
                    "Hey! I think I should start charging a late fee for your replies! 😂 Let's keep the streak alive. Buzz me soon!",
                    "It hurts a little when you just leave me on read... 😢 I'm here waiting, hoping to hear your voice soon.",
                    "Hey there! It's been a while since we caught up. Hit me up as soon as you find a moment of free time!",
                    "Stay focused, stay incredible! 💪 I know you are crushing your goals today. Respond whenever your schedule clears up.",
                    "Hey, please let me know when you're free to reply."
                )
            }
        }
        val lovingText = list[0]
        val respectfulText = list[1]
        val professionalText = list[2]
        val funnyText = list[3]
        val emotionalText = list[4]
        val friendlyText = list[5]
        val motivationalText = list[6]
        val directText = list[7]

        return MessageHistoryEntity(
            originalText = inputText,
            recipient = recipient,
            language = language,
            detectedMood = mood,
            lovingResponse = lovingText,
            respectfulResponse = respectfulText,
            professionalResponse = professionalText,
            funnyResponse = funnyText,
            emotionalResponse = emotionalText,
            friendlyResponse = friendlyText,
            motivationalResponse = motivationalText,
            directResponse = directText,
            romanceScore = romance,
            humorScore = humor,
            politenessScore = politeness,
            confidenceScore = confidence,
            professionalScore = professional
        )
    }

    private fun performDailyContentSimulation(category: String, language: String): MessageHistoryEntity {
        val isHinglish = language.equals("hinglish", ignoreCase = true)
        val isHindi = language.equals("hindi", ignoreCase = true)

        val list = when (category) {
            "Good Morning Messages" -> {
                if (isHinglish) {
                    listOf("Morning Vibes", "Ek nayi subah, ek nayi umeed ke saath! 🌞 Hope aapka din bahut mast aur productive ho. Good Morning!", "Happy", 20, 10, 80, 90, 30)
                } else if (isHindi) {
                    listOf("सुप्रभात", "एक सुंदर सुबह आपके जीवन में नई ऊर्जा और प्रसन्नता लेकर आए! 🌞 आपका दिन मंगलमय हो। शुभ प्रभात!", "Happy", 10, 5, 95, 90, 20)
                } else {
                    listOf("Morning Light", "Rise and shine! 🌞 May your day be filled with positive updates, dynamic progress, and warm moments. Have an incredible morning!", "Happy", 15, 10, 85, 95, 40)
                }
            }
            "Anniversary Wishes" -> {
                if (isHinglish) {
                    listOf("Jodi Kamaal Ki!", "Aap dono ki jodi humesha salamat rahe ❤️! Anniversary ki dher saari mubarakbaad. Stay happy forever!", "Romantic", 95, 20, 90, 90, 10)
                } else if (isHindi) {
                    listOf("वर्षगाँठ मुबारक", "आप दोनों की अद्भुत संगति सदैव बनी रहे ❤️। विवाह वर्षगाँठ की हार्दिक शुभकामनाएँ! ईश्वर कृपा बरसाए रखें।", "Romantic", 98, 10, 98, 90, 5)
                } else {
                    listOf("Love's Journey", "Happy Anniversary to the most dynamic couple! ❤️ May your love, trust, and understanding grow deeper with each passing year.", "Romantic", 96, 15, 95, 95, 10)
                }
            }
            "Birthday Wishes" -> {
                if (isHinglish) {
                    listOf("Happy Bday!", "Aapko Janamdin ki bohot bohot badhaiyan! 🎉 Bhagwan aapko duniyan ki saari khushi de. Party kab chal rahi hai? 😂", "Happy", 15, 60, 85, 90, 10)
                } else if (isHindi) {
                    listOf("जन्मदिन की शुभकामनाएं", "जन्मदिन की अनंत हार्दिक बधाई एवं अनंत अशेष शुभकामनाएँ! 🎉 आप सदैव स्वस्थ रहें, उन्नति की राह पर निरंतर अग्रसर रहें।", "Happy", 5, 5, 99, 90, 20)
                } else {
                    listOf("Celebrate You", "Happy Birthday! 🎉 Wishing you a year ahead full of brilliant milestones, abundant laughter, and spectacular peace. Enjoy your special day to the fullest!", "Happy", 10, 30, 90, 95, 20)
                }
            }
            "Apology Messages" -> {
                if (isHinglish) {
                    listOf("I'm Sorry", "Mujhse galti ho gayi, please gussa chhodo yaar 😔. Mera ye matlab nahi tha. Kal milte hain aur discuss karte hain.", "Sad", 60, 5, 90, 60, 20)
                } else if (isHindi) {
                    listOf("क्षमा याचना", "यदि अनजाने में मेरी किसी बात से आपको कष्ट पहुँचा हो, तो मैं अत्यंत ह्रदय से क्षमा प्रार्थी हूँ 😔। आशा है आप क्षमा करेंगे।", "Sad", 40, 0, 99, 50, 30)
                } else {
                    listOf("Heartfelt Apology", "I deeply apologize for my mistake and regret how my words choice sounded 😔. I value our connection immensely and hope we can reconcile.", "Sad", 50, 10, 98, 70, 40)
                }
            }
            "Motivational Quotes" -> {
                if (isHinglish) {
                    listOf("Keep Pushing", "Hard work kabhi bekaar nahi jata! 💪 Kal ki haar se seekho aur aaj fir khade ho jao. Success aapka wait kar rahi hai!", "Motivational", 10, 5, 60, 98, 80)
                } else if (isHindi) {
                    listOf("प्रेरणा", "कठिन परिश्रम कभी असफल नहीं होता! 💪 अपनी असफलताओं को सफलता की सीढ़ी बनाइए। निरंतर कर्मवीर बने रहें, सफलता चरण चूमेगी।", "Motivational", 5, 0, 80, 99, 60)
                } else {
                    listOf("Unstoppable Energy", "Believe in your vision, rise above doubts, and crush the constraints! 💪 Your persistence is your greatest asset. Keep pushing forward!", "Motivational", 10, 10, 75, 99, 85)
                }
            }
            else -> { // Default Love Messages or status wishes
                if (isHinglish) {
                    listOf("Special One", "Aap mere liye bahut special ho. Har moment jo aapse baat karke beetta hai, wo sabse best hai ❤️.", "Romantic", 95, 20, 80, 90, 5)
                } else if (isHindi) {
                    listOf("विशेष स्नेह", "आप मेरे जीवन का वह अनमोल हिस्सा हैं जिसके बिना जीवन अधूरा सा प्रतीत होता है ❤️। सदैव मुस्कुराते रहें।", "Romantic", 98, 5, 95, 90, 5)
                } else {
                    listOf("Thinking of You", "You are the anchor that keeps me secure and calm. Every thought of you brings a smile to my soul ❤️. Have a wonderful day!", "Romantic", 96, 20, 90, 95, 10)
                }
            }
        }

        val titleMsg = list[0] as String
        val contentMsg = list[1] as String
        val mood = list[2] as String
        val romance = list[3] as Int
        val humor = list[4] as Int
        val politeness = list[5] as Int
        val confidence = list[6] as Int
        val professional = list[7] as Int

        return MessageHistoryEntity(
            originalText = category,
            recipient = "Daily Engine",
            language = language,
            detectedMood = mood.toString(),
            lovingResponse = contentMsg.toString() + " (Romantic Version ❤️)",
            respectfulResponse = contentMsg.toString() + " (Polite & Highly Respectful Version 🙏)",
            professionalResponse = "Sub: $titleMsg\n\nI hope you are having an productive day. $contentMsg (Business Standard)",
            funnyResponse = contentMsg.toString() + " 😂 (Fun play version! Click to copy!)",
            emotionalResponse = contentMsg.toString() + " 🥺 (Deep soul touching emotional text)",
            friendlyResponse = contentMsg.toString() + " 😊 (Warm & casual style)",
            motivationalResponse = contentMsg.toString() + " 💪 (High energy spark quote)",
            directResponse = contentMsg.toString() + " 🎯",
            romanceScore = romance as Int,
            humorScore = humor as Int,
            politenessScore = politeness as Int,
            confidenceScore = confidence as Int,
            professionalScore = professional as Int
        )
    }
}
