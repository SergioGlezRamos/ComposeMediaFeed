package com.composemediafeed.core.ai.model

data class ContentMetricsDomain(
    val contentId: String,
    val title: String,
    val likesCount: Int,
    val commentsCount: Int,
    val sharesCount: Int,
    val readTimeSeconds: Int
)

enum class Sentiment {
    POSITIVE,
    NEUTRAL,
    NEGATIVE
}

enum class EngagementCategory {
    HIGH,
    MEDIUM,
    LOW
}

data class AiAnalysisResult(
    val contentId: String,
    val engagementScore: Int, // 0..100
    val sentiment: Sentiment,
    val engagementCategory: EngagementCategory,
    val summaryText: String,
    val keyTopics: List<String>
)
