package com.example.dreamerdiary.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.dreamerdiary.data.PinStorage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    pinStorage: PinStorage,
    onBack: () -> Unit
) {
    var showPinSetup by remember { mutableStateOf(false) }
    var hasPin by remember { mutableStateOf(pinStorage.hasPin()) }

    if (showPinSetup) {
        PinScreen(
            mode = PinMode.SETUP,
            onSuccess = { pin ->
                pinStorage.setPin(pin)
                hasPin = true
                showPinSetup = false
            },
            onCancel = { showPinSetup = false }
        )
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Configuración") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Seguridad", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)

            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        if (hasPin) "PIN activado" else "Sin PIN",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        if (hasPin) "La app pide PIN al abrirse." else "La app abre sin contraseña.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { showPinSetup = true }, modifier = Modifier.weight(1f)) {
                            Text(if (hasPin) "Cambiar PIN" else "Activar PIN")
                        }
                        if (hasPin) {
                            OutlinedButton(
                                onClick = { pinStorage.clearPin(); hasPin = false },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Desactivar")
                            }
                        }
                    }
                }
            }
        }
    }
}
