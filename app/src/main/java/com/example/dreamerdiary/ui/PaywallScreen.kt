package com.example.dreamerdiary.ui

import android.app.Activity
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.dreamerdiary.data.SubscriptionManager

@Composable
fun PaywallScreen(subscriptionManager: SubscriptionManager) {
    val activity = LocalContext.current as Activity

    Column(
        Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("🌙", style = MaterialTheme.typography.displayLarge)
        Spacer(Modifier.height(16.dp))
        Text(
            "Dreamer Diary Premium",
            style = MaterialTheme.typography.headlineSmall,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "Alcanzaste el límite gratuito.\nSuscribite para seguir registrando tus sueños.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(32.dp))

        FeatureRow(Icons.Default.AutoAwesome, "Sueños ilimitados")
        FeatureRow(Icons.Default.BarChart, "Patrones y estadísticas")
        FeatureRow(Icons.Default.Lock, "PIN de seguridad")
        FeatureRow(Icons.Default.Star, "Rachas y seguimiento")

        Spacer(Modifier.height(32.dp))

        Button(
            onClick = { subscriptionManager.subscribe(activity) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Suscribirse — $2.99/mes")
        }
        Spacer(Modifier.height(8.dp))
        TextButton(
            onClick = { subscriptionManager.connect() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Restaurar compra")
        }
        Spacer(Modifier.height(16.dp))
        Text(
            "Cancelá cuando quieras desde Google Play.",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.outline,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun FeatureRow(icon: ImageVector, text: String) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Start
    ) {
        Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(12.dp))
        Text(text, style = MaterialTheme.typography.bodyMedium)
    }
}
