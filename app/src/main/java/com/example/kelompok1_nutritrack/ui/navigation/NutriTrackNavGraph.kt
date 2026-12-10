package com.example.kelompok1_nutritrack.ui.navigation

import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.kelompok1_nutritrack.ui.screens.*
import com.example.kelompok1_nutritrack.ui.viewmodel.AuthViewModel
import com.example.kelompok1_nutritrack.ui.viewmodel.NutriTrackViewModel

@Composable
fun NutriTrackNavGraph(
    authViewModel: AuthViewModel,
    nutriTrackViewModel: NutriTrackViewModel,
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    val currentUser by authViewModel.currentUser.collectAsState()

    LaunchedEffect(currentUser) {
        val uid = currentUser?.uid ?: "guest"
        nutriTrackViewModel.setUserId(uid)
    }

    val startDestination = "dashboard"

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        // Layar 1: Login (Auth Gate Pertama saat Belum Login)
        composable("login") {
            LoginScreen(
                authViewModel = authViewModel,
                onLoginSuccess = {
                    navController.navigate("dashboard") {
                        popUpTo("login") { inclusive = true }
                    }
                }
            )
        }

        // Layar 2: Dashboard (Beranda)
        composable("dashboard") {
            DashboardScreen(
                authViewModel = authViewModel,
                nutriTrackViewModel = nutriTrackViewModel,
                onNavigateToForm = { navController.navigate("form") },
                onNavigateToList = { navController.navigate("list") },
                onNavigateToLogin = {
                    navController.navigate("login") {
                        popUpTo("dashboard") { inclusive = true }
                    }
                }
            )
        }

        // Layar 3: Riwayat Makan (List)
        composable("list") {
            ConsumptionListScreen(
                nutriTrackViewModel = nutriTrackViewModel,
                onNavigateToDetail = { recordId -> navController.navigate("detail/$recordId") },
                onNavigateToForm = { recordId ->
                    if (recordId != null) {
                        navController.navigate("form?recordId=$recordId")
                    } else {
                        navController.navigate("form")
                    }
                },
                onNavigateToDashboard = { navController.navigate("dashboard") }
            )
        }

        // Layar 4: Form Catat / Ubah Makanan (Form)
        composable(
            route = "form?recordId={recordId}",
            arguments = listOf(
                navArgument("recordId") {
                    type = NavType.LongType
                    defaultValue = -1L
                }
            )
        ) { backStackEntry ->
            val recordId = backStackEntry.arguments?.getLong("recordId")?.takeIf { it > 0 }
            ConsumptionFormScreen(
                recordId = recordId,
                nutriTrackViewModel = nutriTrackViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // Layar 5: Detail Konsumsi (Detail)
        composable(
            route = "detail/{recordId}",
            arguments = listOf(
                navArgument("recordId") {
                    type = NavType.LongType
                }
            )
        ) { backStackEntry ->
            val recordId = backStackEntry.arguments?.getLong("recordId") ?: -1L
            ConsumptionDetailScreen(
                recordId = recordId,
                nutriTrackViewModel = nutriTrackViewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToEdit = { id -> navController.navigate("form?recordId=$id") }
            )
        }
    }
}
