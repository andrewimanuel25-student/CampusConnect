//package com.kharisma.campusconnect.presentation
//import androidx.compose.foundation.clickable
//import androidx.compose.foundation.layout.Arrangement
//import androidx.compose.foundation.layout.Column
//import androidx.compose.foundation.layout.Spacer
//import androidx.compose.foundation.layout.fillMaxWidth
//import androidx.compose.foundation.layout.height
//import androidx.compose.foundation.layout.padding
//import androidx.compose.foundation.lazy.LazyColumn
//import androidx.compose.foundation.lazy.items
//import androidx.compose.material3.Card
//import androidx.compose.material3.ExperimentalMaterial3Api
//import androidx.compose.material3.MaterialTheme
//
//import androidx.compose.material3.Scaffold
//import androidx.compose.material3.Text
//import androidx.compose.material3.TopAppBar
//import androidx.compose.runtime.Composable
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.unit.dp
//import com.google.firebase.auth.FirebaseAuth
//data class MenuFitur(
//    val judul: String,
//    val deskripsi: String,
//    val rute: String
//)
//// Setiap langkah fitur (3 sampai 7) menambahkan satu entri pada daftar ini.
//private val daftarMenu = listOf<MenuFitur>(
//// MENU-FITUR: tambahkan entri baru di bawah baris ini.
//)
//@OptIn(ExperimentalMaterial3Api::class)
//@Composable
//fun HomeScreen(onNavigate: (String) -> Unit) {
//    val email = FirebaseAuth.getInstance().currentUser?.email
//    Scaffold(
//        topBar = {
//            TopAppBar(title = { Text("CampusConnect") })
//        }
//    ) { padding ->
//        Column(
//            modifier = Modifier
//                .padding(padding)
//                .padding(16.dp)
//        ) {
//            Text(
//                text = if (email != null) {
//                    "Masuk sebagai: $email"
//                } else {
//                    "Belum login. Presensi memerlukan login Firebase."
//                },
//                style = MaterialTheme.typography.bodyMedium
//            )
//            Spacer(modifier = Modifier.height(16.dp))
//            if (daftarMenu.isEmpty()) {
//                Text("Belum ada fitur. Fitur ditambahkan pada Langkah 3-7.")
//            }
//            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
//                items(items = daftarMenu, key = { it.rute }) { menu ->
//                    Card(
//                        modifier = Modifier
//                            .fillMaxWidth()
//
//                            .clickable { onNavigate(menu.rute) }
//
//                    ) {
//                        Column(modifier = Modifier.padding(16.dp)) {
//                            Text(
//                                text = menu.judul,
//
//                                style = MaterialTheme.typography.titleMedium
//
//                            )
//                            Text(
//
//                                text = menu.deskripsi,
//
//                                style = MaterialTheme.typography.bodyMedium
//
//                            )
//                        }
//                    }
//                }
//            }
//        }
//
//    }
//}

package com.kharismastudio.campusconnect.presentation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme

import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.google.firebase.auth.FirebaseAuth
data class MenuFitur(
    val judul: String,
    val deskripsi: String,
    val rute: String
)
// Setiap langkah fitur (3 sampai 7) menambahkan satu entri pada daftar ini.
private val daftarMenu = listOf<MenuFitur>(
// MENU-FITUR: tambahkan entri baru di bawah baris ini.
    MenuFitur(
        judul = "Jadwal Kuliah",
        deskripsi = "Jadwal terdekat dan sinkronisasi ke jam tangan",
        rute = AppRoutes.JADWAL
    ),
    MenuFitur(
        judul = "Status Ruang Kelas",
        deskripsi = "Pantau ketersediaan ruang secara real-time (MQTT)",
        rute = AppRoutes.ROOM_STATUS
    ),
)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(onNavigate: (String) -> Unit) {
    val email = FirebaseAuth.getInstance().currentUser?.email
    Scaffold(
        topBar = {
            TopAppBar(title = { Text("CampusConnect") })
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
        ) {
            Text(
                text = if (email != null) {
                    "Masuk sebagai: $email"
                } else {
                    "Belum login. Presensi memerlukan login Firebase."
                },
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(modifier = Modifier.height(16.dp))
            if (daftarMenu.isEmpty()) {
                Text("Belum ada fitur. Fitur ditambahkan pada Langkah 3-7.")
            }
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(items = daftarMenu, key = { it.rute }) { menu ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()

                            .clickable { onNavigate(menu.rute) }

                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = menu.judul,

                                style = MaterialTheme.typography.titleMedium

                            )
                            Text(

                                text = menu.deskripsi,

                                style = MaterialTheme.typography.bodyMedium

                            )
                        }
                    }
                }
            }
        }

    }
}