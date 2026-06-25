package com.example.dreamerdiary.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backspace
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class PinMode { UNLOCK, SETUP }

@Composable
fun PinScreen(
    mode: PinMode,
    existingPin: String? = null,
    onSuccess: (pin: String) -> Unit,
    onCancel: (() -> Unit)? = null
) {
    var input by remember { mutableStateOf("") }
    var confirmInput by remember { mutableStateOf("") }
    var confirmStep by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }

    val title = when {
        mode == PinMode.UNLOCK -> "Ingresá tu PIN"
        confirmStep -> "Confirmá el PIN"
        else -> "Creá un PIN"
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Diario de Sueños", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(8.dp))
        Text(title, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
        Spacer(Modifier.height(24.dp))

        // dots
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            repeat(4) { i ->
                val filled = i < input.length
                Box(
                    Modifier
                        .size(16.dp)
                        .background(
                            if (filled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            CircleShape
                        )
                )
            }
        }

        if (error.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            Text(error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
        }

        Spacer(Modifier.height(32.dp))

        // numpad
        val keys = listOf("1","2","3","4","5","6","7","8","9","","0","⌫")
        keys.chunked(3).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                row.forEach { key ->
                    if (key.isEmpty()) {
                        Spacer(Modifier.size(80.dp))
                    } else {
                        FilledTonalButton(
                            onClick = {
                                error = ""
                                if (key == "⌫") {
                                    if (input.isNotEmpty()) input = input.dropLast(1)
                                } else if (input.length < 4) {
                                    input += key
                                    if (input.length == 4) {
                                        when (mode) {
                                            PinMode.UNLOCK -> {
                                                if (input == existingPin) onSuccess(input)
                                                else { error = "PIN incorrecto"; input = "" }
                                            }
                                            PinMode.SETUP -> {
                                                if (!confirmStep) {
                                                    confirmInput = input
                                                    input = ""
                                                    confirmStep = true
                                                } else {
                                                    if (input == confirmInput) onSuccess(input)
                                                    else { error = "Los PIN no coinciden"; input = ""; confirmStep = false; confirmInput = "" }
                                                }
                                            }
                                        }
                                    }
                                }
                            },
                            modifier = Modifier.size(80.dp),
                            shape = CircleShape,
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        ) {
                            if (key == "⌫") Icon(Icons.Default.Backspace, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            else Text(key, fontSize = 22.sp, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
        }

        if (onCancel != null) {
            Spacer(Modifier.height(8.dp))
            TextButton(onClick = onCancel) { Text("Cancelar") }
        }
    }
}
