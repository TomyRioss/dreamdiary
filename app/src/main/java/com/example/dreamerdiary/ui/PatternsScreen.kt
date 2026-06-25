package com.example.dreamerdiary.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.example.dreamerdiary.data.Dream

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PatternsScreen(
    viewModel: DreamViewModel,
    onBack: () -> Unit
) {
    val dreams by viewModel.dreams.collectAsState()
    val streak = remember(dreams) { viewModel.computeStreak(dreams) }
    val keywords = remember(dreams) { viewModel.topKeywords(dreams) }
    val sentiments = remember(dreams) { viewModel.sentimentDistribution(dreams) }
    val avgLucidity = remember(dreams) { viewModel.averageLucidity(dreams) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Patrones") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, null)
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { StreakCard(streak) }
            item { LucidityCard(avgLucidity, dreams) }
            item { SentimentCard(sentiments, dreams.size) }
            if (keywords.isNotEmpty()) item { KeywordsCard(keywords) }
        }
    }
}

@Composable
private fun StreakCard(streak: StreakData) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Rachas", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                StatItem("🔥 Actual", "${streak.current} días")
                StatItem("🏆 Máxima", "${streak.max} días")
                StatItem("📅 Total", "${streak.totalDays} días")
            }
        }
    }
}

@Composable
private fun LucidityCard(avg: Int, dreams: List<Dream>) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Lucidez", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            Text("Promedio: $avg%", style = MaterialTheme.typography.bodyMedium)
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(5.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Box(
                    Modifier
                        .fillMaxWidth(avg / 100f)
                        .fillMaxHeight()
                        .background(MaterialTheme.colorScheme.primary)
                )
            }
            val lucidDreams = dreams.count { it.lucidityPercent > 0 }
            Text(
                "$lucidDreams de ${dreams.size} sueños con algún nivel de lucidez",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SentimentCard(sentiments: Map<String, Int>, total: Int) {
    val order = listOf("Positivo", "Neutro", "Negativo", "Pesadilla")
    val colors = mapOf(
        "Positivo" to MaterialTheme.colorScheme.primary,
        "Neutro" to MaterialTheme.colorScheme.secondary,
        "Negativo" to MaterialTheme.colorScheme.error,
        "Pesadilla" to MaterialTheme.colorScheme.errorContainer,
    )
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Sentimientos", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            order.forEach { s ->
                val count = sentiments[s] ?: 0
                if (count == 0 && total == 0) return@forEach
                val fraction = if (total > 0) count / total.toFloat() else 0f
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(s, style = MaterialTheme.typography.bodySmall, modifier = Modifier.width(80.dp))
                    Box(
                        Modifier
                            .weight(1f)
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Box(
                            Modifier
                                .fillMaxWidth(fraction)
                                .fillMaxHeight()
                                .background(colors[s] ?: MaterialTheme.colorScheme.primary)
                        )
                    }
                    Text("$count", style = MaterialTheme.typography.bodySmall, modifier = Modifier.width(24.dp))
                }
            }
        }
    }
}

@Composable
private fun KeywordsCard(keywords: List<Pair<String, Int>>) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Keywords frecuentes", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            keywords.forEachIndexed { i, (word, count) ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("${i + 1}. $word", style = MaterialTheme.typography.bodyMedium)
                    Text("×$count", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun StatItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.titleMedium)
    }
}
