package com.example.dreamerdiary.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.dreamerdiary.data.Dream

private val SENTIMENTS = listOf("Positivo", "Neutro", "Negativo", "Pesadilla")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DreamFormScreen(
    viewModel: DreamViewModel,
    dreamId: Long?,
    onBack: () -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var lucidity by remember { mutableFloatStateOf(0f) }
    var sentiment by remember { mutableStateOf("Neutro") }
    var keywordsText by remember { mutableStateOf("") }
    var existing by remember { mutableStateOf<Dream?>(null) }

    LaunchedEffect(dreamId) {
        if (dreamId != null && dreamId != 0L) {
            viewModel.getById(dreamId)?.let {
                existing = it
                title = it.title
                description = it.description
                lucidity = it.lucidityPercent.toFloat()
                sentiment = it.sentiment
                keywordsText = it.keywords.joinToString(", ")
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (existing == null) "Nuevo sueño" else "Editar sueño") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, null)
                    }
                }
            )
        }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Título") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Descripción") },
                modifier = Modifier.fillMaxWidth().heightIn(min = 120.dp),
                maxLines = Int.MAX_VALUE
            )

            // Lucidez
            Text("Lucidez: ${lucidity.toInt()}%", style = MaterialTheme.typography.bodyMedium)
            Slider(
                value = lucidity,
                onValueChange = { lucidity = it },
                valueRange = 0f..100f,
                steps = 9,
                modifier = Modifier.fillMaxWidth()
            )

            // Sentimiento
            Text("Sentimiento", style = MaterialTheme.typography.bodyMedium)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SENTIMENTS.forEach { s ->
                    FilterChip(
                        selected = sentiment == s,
                        onClick = { sentiment = s },
                        label = { Text(s, style = MaterialTheme.typography.labelSmall) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Keywords
            OutlinedTextField(
                value = keywordsText,
                onValueChange = { keywordsText = it },
                label = { Text("Keywords (separadas por coma)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                supportingText = { Text("ej: vuelo, agua, oscuridad") }
            )

            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        val keywords = keywordsText.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                        val dream = existing?.copy(
                            title = title.trim(),
                            description = description.trim(),
                            lucidityPercent = lucidity.toInt(),
                            sentiment = sentiment,
                            keywords = keywords
                        ) ?: Dream(
                            title = title.trim(),
                            description = description.trim(),
                            lucidityPercent = lucidity.toInt(),
                            sentiment = sentiment,
                            keywords = keywords
                        )
                        viewModel.save(dream)
                        onBack()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Guardar")
            }
        }
    }
}
