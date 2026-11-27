package com.composemediafeed.core.ai

import com.composemediafeed.core.ai.model.AiAnalysisResult
import com.composemediafeed.core.ai.model.ContentMetricsDomain

interface AiMetricsAnalyzer {
    suspend fun analyzeMetrics(metrics: ContentMetricsDomain): Result<AiAnalysisResult>
}
