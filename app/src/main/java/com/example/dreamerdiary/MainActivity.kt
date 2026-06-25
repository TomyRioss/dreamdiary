package com.example.dreamerdiary

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.dreamerdiary.data.AppPrefs
import com.example.dreamerdiary.data.PinStorage
import com.example.dreamerdiary.data.SubscriptionManager
import com.example.dreamerdiary.ui.*
import com.example.dreamerdiary.ui.theme.DreamerDiaryTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private lateinit var subscriptionManager: SubscriptionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val pinStorage = PinStorage(this)
        val appPrefs = AppPrefs(this)
        subscriptionManager = SubscriptionManager(this).also { it.connect() }

        setContent {
            DreamerDiaryTheme {
                var pinConfigured by remember { mutableStateOf(pinStorage.hasPin()) }
                var isUnlocked by remember { mutableStateOf(false) }

                when {
                    !pinConfigured -> PinScreen(
                        mode = PinMode.SETUP,
                        onSuccess = { pin ->
                            pinStorage.setPin(pin)
                            pinConfigured = true
                            isUnlocked = true
                        }
                    )
                    !isUnlocked -> PinScreen(
                        mode = PinMode.UNLOCK,
                        existingPin = pinStorage.getPin(),
                        onSuccess = { isUnlocked = true }
                    )
                    else -> MainApp(pinStorage, appPrefs, subscriptionManager)
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        subscriptionManager.disconnect()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MainApp(
    pinStorage: PinStorage,
    appPrefs: AppPrefs,
    subscriptionManager: SubscriptionManager
) {
    val navController = rememberNavController()
    val viewModel: DreamViewModel = viewModel()
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    val dreams by viewModel.dreams.collectAsState()
    val isSubscribed by subscriptionManager.isSubscribed.collectAsState()

    // paywall: block after 3 dreams OR 3 days unless subscribed
    val needsPaywall = !isSubscribed &&
        (dreams.size >= 1 || appPrefs.daysSinceFirstLaunch() >= 1)

    if (needsPaywall) {
        PaywallScreen(subscriptionManager)
        return
    }

    val drawerItems = listOf(
        Triple("list", Icons.Default.Home, "Inicio"),
        Triple("patterns", Icons.Default.BarChart, "Patrones"),
        Triple("settings", Icons.Default.Settings, "Configuración"),
        Triple("donations", Icons.Default.Favorite, "Donaciones"),
    )

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Spacer(Modifier.height(24.dp))
                Text(
                    "Dreamer Diary",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                Spacer(Modifier.height(16.dp))
                HorizontalDivider()
                Spacer(Modifier.height(8.dp))
                drawerItems.forEach { (route, icon, label) ->
                    NavigationDrawerItem(
                        icon = { Icon(icon, null) },
                        label = { Text(label) },
                        selected = false,
                        onClick = {
                            scope.launch { drawerState.close() }
                            navController.navigate(route) {
                                popUpTo("list") { inclusive = route == "list" }
                                launchSingleTop = true
                            }
                        },
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )
                }
            }
        }
    ) {
        NavHost(navController = navController, startDestination = "list") {
            composable("list") {
                DreamListScreen(
                    viewModel = viewModel,
                    onAdd = { navController.navigate("form/0") },
                    onDream = { id -> navController.navigate("detail/$id") },
                    onOpenDrawer = { scope.launch { drawerState.open() } }
                )
            }
            composable("detail/{id}") { back ->
                val id = back.arguments?.getString("id")?.toLongOrNull() ?: return@composable
                DreamDetailScreen(
                    viewModel = viewModel,
                    dreamId = id,
                    onBack = { navController.popBackStack() },
                    onEdit = { navController.navigate("form/$it") }
                )
            }
            composable("form/{id}") { back ->
                val id = back.arguments?.getString("id")?.toLongOrNull()
                DreamFormScreen(
                    viewModel = viewModel,
                    dreamId = id,
                    onBack = { navController.popBackStack() }
                )
            }
            composable("patterns") {
                PatternsScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
            }
            composable("settings") {
                SettingsScreen(pinStorage = pinStorage, onBack = { navController.popBackStack() })
            }
            composable("donations") {
                DonationsScreen(onBack = { navController.popBackStack() })
            }
        }
    }
}
