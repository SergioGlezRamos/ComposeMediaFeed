package com.composemediafeed.core.ai

object AiMetricsAnalyzerFactory {
    fun create(primaryAnalyzer: AiMetricsAnalyzer? = null): AiMetricsAnalyzer {
        return primaryAnalyzer ?: FallbackAiAnalyzer()
    }
}
