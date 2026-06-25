package com.example.dreamerdiary.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dreamerdiary.data.Dream
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DreamListScreen(
    viewModel: DreamViewModel,
    onAdd: () -> Unit,
    onDream: (Long) -> Unit,
    onOpenDrawer: () -> Unit
) {
    val dreams by viewModel.dreams.collectAsState()
    val streak = remember(dreams) { viewModel.computeStreak(dreams) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Diario de Sueños") },
                navigationIcon = {
                    IconButton(onClick = onOpenDrawer) {
                        Icon(Icons.Default.Menu, contentDescription = "Menú")
                    }
                },
                actions = {
                    if (streak.current > 0) {
                        Text(
                            "🔥 ${streak.current}",
                            modifier = Modifier.padding(end = 16.dp),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAdd) {
                Icon(Icons.Default.Add, contentDescription = "Nuevo sueño")
            }
        }
    ) { padding ->
        if (dreams.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text(
                    "No hay sueños registrados.\nToca + para agregar uno.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(Modifier.fillMaxSize().padding(padding)) {
                items(dreams, key = { it.id }) { dream ->
                    DreamItem(dream, onClick = { onDream(dream.id) })
                    HorizontalDivider()
                }
            }
        }
    }
}

@Composable
private fun DreamItem(dream: Dream, onClick: () -> Unit) {
    val dateFmt = SimpleDateFormat("dd MMM", Locale.getDefault())
    val yearFmt = SimpleDateFormat("yyyy", Locale.getDefault())
    val date = Date(dream.date)
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.Top
    ) {
        // date column replacing emoji
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(end = 14.dp, top = 2.dp).width(36.dp)
        ) {
            Text(
                dateFmt.format(date),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center,
                lineHeight = 14.sp
            )
            Text(
                yearFmt.format(date),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.outline,
                textAlign = TextAlign.Center,
                fontSize = 10.sp
            )
        }
        Column(Modifier.weight(1f)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(dream.title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                if (dream.lucidityPercent > 0) {
                    Text("${dream.lucidityPercent}%", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                }
            }
            if (dream.description.isNotEmpty()) {
                Text(dream.description, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Text(dream.sentiment, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
        }
    }
}
