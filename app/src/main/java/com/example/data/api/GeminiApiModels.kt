package com.example.data.api

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class GeminiRequest(
    @Json(name = "contents") val contents: List<Content>,
    @Json(name = "generationConfig") val generationConfig: GenerationConfig? = null,
    @Json(name = "systemInstruction") val systemInstruction: Content? = null
)

@JsonClass(generateAdapter = true)
data class Content(
    @Json(name = "parts") val parts: List<Part>
)

@JsonClass(generateAdapter = true)
data class Part(
    @Json(name = "text") val text: String
)

@JsonClass(generateAdapter = true)
data class GenerationConfig(
    @Json(name = "responseMimeType") val responseMimeType: String? = null,
    @Json(name = "temperature") val temperature: Float? = null
)

@JsonClass(generateAdapter = true)
data class GeminiResponse(
    @Json(name = "candidates") val candidates: List<Candidate>?
)

@JsonClass(generateAdapter = true)
data class Candidate(
    @Json(name = "content") val content: ContentResponse?
)

@JsonClass(generateAdapter = true)
data class ContentResponse(
    @Json(name = "parts") val parts: List<PartResponse>?
)

@JsonClass(generateAdapter = true)
data class PartResponse(
    @Json(name = "text") val text: String?
)

@JsonClass(generateAdapter = true)
data class MessageAnalysisResponse(
    @Json(name = "detectedMood") val detectedMood: String = "Neutral",
    @Json(name = "emojis") val emojis: String = "💬",
    @Json(name = "romanceScore") val romanceScore: Int = 50,
    @Json(name = "humorScore") val humorScore: Int = 50,
    @Json(name = "politenessScore") val politenessScore: Int = 50,
    @Json(name = "confidenceScore") val confidenceScore: Int = 50,
    @Json(name = "professionalScore") val professionalScore: Int = 50,
    @Json(name = "loving") val loving: String = "",
    @Json(name = "respectful") val respectful: String = "",
    @Json(name = "professional") val professional: String = "",
    @Json(name = "funny") val funny: String = "",
    @Json(name = "emotional") val emotional: String = "",
    @Json(name = "friendly") val friendly: String = "",
    @Json(name = "motivational") val motivational: String = "",
    @Json(name = "direct") val direct: String = ""
)

@JsonClass(generateAdapter = true)
data class DailyContentResponse(
    @Json(name = "title") val title: String,
    @Json(name = "content") val content: String,
    @Json(name = "category") val category: String,
    @Json(name = "suggestedEmojis") val suggestedEmojis: String
)
