package com.indra.catatin.ui.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.indra.catatin.ui.screens.*
import com.indra.catatin.ui.viewmodel.CatatinViewModel

private data class Tab(val screen: Screen, val label: String, val icon: ImageVector)
private val tabs = listOf(
    Tab(Screen.Home, "Beranda", Icons.Rounded.Home),
    Tab(Screen.Riwayat, "Riwayat", Icons.Rounded.History),
    Tab(Screen.KelolaKategori, "Kategori", Icons.Rounded.Category),
    Tab(Screen.Pengaturan, "Pengaturan", Icons.Rounded.Settings)
)

@Composable
fun CatatinApp(model: CatatinViewModel) {
    val state by model.uiState.collectAsStateWithLifecycle()
    if (state.isLoading) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        return
    }
    val nav = rememberNavController()
    val initialRoute = rememberSaveable { if (state.sudahOnboarding) Screen.Home.route else Screen.Onboarding.route }
    val entry by nav.currentBackStackEntryAsState()
    val route = entry?.destination?.route
    val showTabs = tabs.any { it.screen.route == route }
    LaunchedEffect(state.sudahOnboarding, route) {
        if (state.sudahOnboarding && route == Screen.Onboarding.route) {
            nav.navigate(Screen.Home.route) { popUpTo(Screen.Onboarding.route) { inclusive = true }; launchSingleTop = true }
        }
    }
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (showTabs) NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                tabs.forEach { tab ->
                    NavigationBarItem(
                        selected = route == tab.screen.route,
                        onClick = {
                            if (route != tab.screen.route) nav.navigate(tab.screen.route) {
                                popUpTo(Screen.Home.route) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(tab.icon, contentDescription = tab.label) },
                        label = { Text(tab.label) }
                    )
                }
            }
        },
        floatingActionButton = {
            if (route == Screen.Home.route) FloatingActionButton(
                onClick = { nav.navigate(Screen.TambahEditTransaksi.createRoute()) },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) { Icon(Icons.Rounded.Add, contentDescription = "Tambah transaksi") }
        }
    ) { padding ->
        NavHost(navController = nav, startDestination = initialRoute, modifier = Modifier.padding(padding).fillMaxSize()) {
            composable(Screen.Onboarding.route) { OnboardingScreen(model) }
            composable(Screen.Home.route) {
                DashboardScreen(state, { nav.navigate(Screen.TambahEditTransaksi.createRoute()) },
                    { nav.navigate(Screen.DetailTransaksi.createRoute(it)) },
                    { nav.navigate(Screen.Riwayat.route) { launchSingleTop = true } })
            }
            composable(Screen.Riwayat.route) {
                RiwayatScreen(state) { nav.navigate(Screen.DetailTransaksi.createRoute(it)) }
            }
            composable(Screen.KelolaKategori.route) { KategoriScreen(state, model) { id -> nav.navigate(Screen.DetailTransaksi.createRoute(id)) } }
            composable(Screen.Pengaturan.route) { PengaturanScreen(state, model) }
            composable(Screen.TambahEditTransaksi.route, arguments = listOf(navArgument("transaksiId") {
                type = NavType.LongType; defaultValue = -1L
            })) { backStack ->
                val id = backStack.arguments?.getLong("transaksiId")?.takeIf { it > 0L }
                TransaksiFormScreen(id, state, model, onBack = { nav.popBackStack() }, onSaved = { nav.popBackStack() })
            }
            composable(Screen.DetailTransaksi.route, arguments = listOf(navArgument("transaksiId") { type = NavType.LongType })) { backStack ->
                val id = backStack.arguments?.getLong("transaksiId") ?: -1L
                DetailTransaksiScreen(id, state, model, { nav.popBackStack() }, { nav.navigate(Screen.TambahEditTransaksi.createRoute(id)) })
            }
        }
    }
}
