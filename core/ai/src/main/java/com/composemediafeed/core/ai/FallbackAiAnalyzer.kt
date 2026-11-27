package com.composemediafeed.core.ai

import com.composemediafeed.core.ai.model.AiAnalysisResult
import com.composemediafeed.core.ai.model.ContentMetricsDomain
import com.composemediafeed.core.ai.model.EngagementCategory
import com.composemediafeed.core.ai.model.Sentiment
import kotlinx.coroutines.delay

class FallbackAiAnalyzer : AiMetricsAnalyzer {

    override suspend fun analyzeMetrics(metrics: ContentMetricsDomain): Result<AiAnalysisResult> {
        return runCatching {
            // Latencia sintética para simular cálculo o inferencia local
            delay(350)

            val totalInteractions = metrics.likesCount + (metrics.commentsCount * 2) + (metrics.sharesCount * 3)
            val score = (totalInteractions / 100).coerceIn(10, 99)

            val category = when {
                score >= 70 -> EngagementCategory.HIGH
                score >= 40 -> EngagementCategory.MEDIUM
                else -> EngagementCategory.LOW
            }

            val sentiment = when {
                metrics.likesCount > metrics.commentsCount * 5 -> Sentiment.POSITIVE
                metrics.commentsCount > metrics.likesCount -> Sentiment.NEGATIVE
                else -> Sentiment.NEUTRAL
            }

            val topics = extractTopics(metrics.title)

            AiAnalysisResult(
                contentId = metrics.contentId,
                engagementScore = score,
                sentiment = sentiment,
                engagementCategory = category,
                summaryText = "Análisis heurístico determinista para '${metrics.title}'. Alto impacto estimado en la audiencia.",
                keyTopics = topics
            )
        }
    }

    private fun extractTopics(title: String): List<String> {
        val keywords = listOf("Compose", "Kotlin", "Android", "IA", "LiteRT", "Gemini", "Multiplatform", "Architecture", "Flow")
        val found = keywords.filter { title.contains(it, ignoreCase = true) }
        return found.ifEmpty { listOf("Mobile", "Tech", "Engineering") }
    }
}
