package com.kharismastudio.campusconnect.presentation
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
@Composable
fun AppNavHost(
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = AppRoutes.HOME
    ) {
        composable(AppRoutes.HOME) {
            HomeScreen(
                onNavigate = { rute -> navController.navigate(rute) }
            )
        }
        // RUTE-FITUR: tambahkan rute baru di bawah baris ini.
        composable(AppRoutes.JADWAL) {
            JadwalScreen(onBack = { navController.popBackStack() })
        }

        composable(AppRoutes.ROOM_STATUS) {
            RoomStatusScreen(onBack = { navController.popBackStack() })
        }
    }
}