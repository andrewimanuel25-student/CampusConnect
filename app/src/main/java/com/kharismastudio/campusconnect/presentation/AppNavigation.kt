package com.kharismastudio.campusconnect.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "home"
    ) {
        composable("home") {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "CampusConnect",
                    style = MaterialTheme.typography.headlineMedium
                )

                // Menu Modul 5 & 6
                Button(
                    onClick = { navController.navigate("announcement") },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Pengumuman Kampus")
                }
                Button(
                    onClick = { navController.navigate("info_mitra") },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Info Mitra")
                }
                Button(
                    onClick = { navController.navigate("notification") },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Notifikasi Live")
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                // Menu Modul 9: Sensor & Device API
                Button(
                    onClick = { navController.navigate("attendance_scan") },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Presensi QR & Lokasi")
                }
                Button(
                    onClick = { navController.navigate("nearby_devices") },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Perangkat di Sekitar (BLE)")
                }
                Button(
                    onClick = { navController.navigate("grades") },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Transkrip Nilai (Biometrik)")
                }
            }
        }

        // Rute Modul 5 & 6
        composable("announcement") {
            AnnouncementScreen()
        }

        composable("info_mitra") {
            InfoMitraScreen()
        }

        composable("notification") {
            NotificationScreen()
        }

        // Rute Modul 9
        composable("attendance_scan") {
            AttendanceScanScreen(
                onBack = { navController.popBackStack() }
            )
        }

        composable("nearby_devices") {
            NearbyDevicesScreen(
                onBack = { navController.popBackStack() }
            )
        }

        composable("grades") {
            GradesScreen(
                onBack = { navController.popBackStack() }
            )
        }
    }
}
