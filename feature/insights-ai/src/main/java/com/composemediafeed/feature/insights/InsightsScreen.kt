package com.composemediafeed.feature.insights

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.composemediafeed.core.ai.AiMetricsAnalyzerFactory
import com.composemediafeed.core.ai.model.AiAnalysisResult
import com.composemediafeed.core.ai.model.ContentMetricsDomain
import com.composemediafeed.core.ui.components.ErrorStateView
import com.composemediafeed.core.ui.components.ShimmerBox

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InsightsScreen(
    modifier: Modifier = Modifier
) {
    val analyzer = remember { AiMetricsAnalyzerFactory.create() }
    var resultsState by remember { mutableStateOf<List<AiAnalysisResult>?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        val sampleMetrics = listOf(
            ContentMetricsDomain("1", "Jetpack Compose Multiplatform 2025", 1420, 89, 230, 180),
            ContentMetricsDomain("2", "Modelos IA On-Device con LiteRT", 2890, 164, 510, 240),
            ContentMetricsDomain("3", "Arquitectura de Software Adaptativa", 980, 42, 110, 120)
        )

        val results = mutableListOf<AiAnalysisResult>()
        for (item in sampleMetrics) {
            analyzer.analyzeMetrics(item).onSuccess {
                results.add(it)
            }.onFailure {
                errorMessage = it.localizedMessage
            }
        }
        resultsState = results
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "AI Insights & Analytics", style = MaterialTheme.typography.titleLarge) }
            )
        },
        modifier = modifier
    ) { innerPadding ->
        when {
            errorMessage != null -> {
                ErrorStateView(
                    message = errorMessage ?: "Error en análisis",
                    onRetry = { errorMessage = null; resultsState = null },
                    modifier = Modifier.padding(innerPadding)
                )
            }
            resultsState == null -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    repeat(3) {
                        ShimmerBox(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                        )
                    }
                }
            }
            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(resultsState.orEmpty()) { result ->
                        InsightCard(result = result)
                    }
                }
            }
        }
    }
}

@Composable
private fun InsightCard(
    result: AiAnalysisResult,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.padding(end = 8.dp)
                    )
                    Text(
                        text = "Score: ${result.engagementScore}/100",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Text(
                    text = result.engagementCategory.name,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { result.engagementScore / 100f },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = result.summaryText,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                result.keyTopics.forEach { topic ->
                    AssistChip(
                        onClick = {},
                        label = { Text(text = "#$topic", style = MaterialTheme.typography.labelMedium) }
                    )
                }
            }
        }
    }
}
