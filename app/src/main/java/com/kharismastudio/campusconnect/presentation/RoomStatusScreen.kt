package com.kharismastudio.campusconnect.presentation
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.kharismastudio.campusconnect.data.KoneksiMqtt
private val WarnaKosong = Color(0xFF2E7D32)
private val WarnaTerisi = Color(0xFFC62828)
private val WarnaMenghubungkan = Color(0xFFF9A825)
@Composable
fun RoomStatusContent(
    topic: String,

    koneksi: KoneksiMqtt,
    statusRuang: Map<String, String>,
    onCobaLagi: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        KoneksiIndicator(koneksi)
        if (koneksi == KoneksiMqtt.GAGAL) {
            Spacer(modifier = Modifier.height(8.dp))
            Button(onClick = onCobaLagi) {
                Text("Coba Hubungkan Lagi")
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Topic: $topic",
            style = MaterialTheme.typography.bodySmall
        )
        Spacer(modifier = Modifier.height(12.dp))
        if (statusRuang.isEmpty()) {
            Text("Belum ada data status ruang.")
        }
        LazyColumn {
            items(
                items = statusRuang.toList(),
                key = { it.first }
            ) { (ruang, status) ->
                RuangCard(ruang = ruang, kosong = status == "kosong")
            }
        }
    }
}
@Composable
private fun KoneksiIndicator(koneksi: KoneksiMqtt) {
    val warna = when (koneksi) {
        KoneksiMqtt.TERHUBUNG -> WarnaKosong
        KoneksiMqtt.MENGHUBUNGKAN -> WarnaMenghubungkan
        else -> WarnaTerisi
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(warna)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text("Koneksi MQTT: ${koneksi.label}")
    }
    if (koneksi == KoneksiMqtt.TERPUTUS || koneksi == KoneksiMqtt.GAGAL) {
        Text(
            text = "Data mungkin belum diperbarui.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error
        )
    }
}
@Composable
private fun RuangCard(ruang: String, kosong: Boolean) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = ruang,
                style = MaterialTheme.typography.titleMedium
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(

                            if (kosong) WarnaKosong else WarnaTerisi
                        )
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (kosong) "Kosong" else "Terisi")
            }
        }
    }
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoomStatusScreen(
    viewModel: RoomStatusViewModel = hiltViewModel(),
    onBack: () -> Unit = {}
) {
    val statusRuang by viewModel.statusRuang.collectAsState()
    val koneksi by viewModel.statusKoneksi.collectAsState()
// Hubungkan satu kali ketika layar tampil, putuskan ketika ditinggalkan.
    DisposableEffect(Unit) {
        viewModel.connect()
        onDispose { viewModel.disconnect() }
    }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Status Ruang Kelas") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector =
                                Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali"
                        )
                    }
                }
            )
        }
    ) { padding ->
        RoomStatusContent(
            topic = viewModel.topic,
            koneksi = koneksi,
            statusRuang = statusRuang,
            onCobaLagi = viewModel::connect,
            modifier = Modifier.padding(padding)

        )
    }
}