package com.kharismastudio.campusconnect.presentation
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.kharismastudio.campusconnect.domain.JadwalKuliah
import com.kharismastudio.campusconnect.domain.jamMulai
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
private val FormatTanggalJam =
    DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")
@Composable
fun KartuJadwalTerdekat(
    jadwal: JadwalKuliah?,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Kelas Berikutnya",
                style = MaterialTheme.typography.titleMedium
            )
            if (jadwal == null) {
                Text("Tidak ada jadwal berikutnya")
            } else {
                Text(
                    text = jadwal.namaMataKuliah,

                    style = MaterialTheme.typography.titleLarge

                )
                Text("Mulai pukul ${jadwal.jamMulai} WITA")
            }
        }
    }
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JadwalScreen(
    viewModel: JadwalViewModel = hiltViewModel(),
    onBack: () -> Unit = {}
) {
    val state by viewModel.state.collectAsState()
    val simulasi by viewModel.simulasiSemuaLewat.collectAsState()
    val sekarang = remember(state) { LocalDateTime.now() }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Jadwal Kuliah") },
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
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { KartuJadwalTerdekat(state.terdekat) }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),

                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically

                ) {
                    Text(
                        text = "Mode uji: semua jadwal sudah lewat",

                        modifier = Modifier.weight(1f)

                    )
                    Switch(

                        checked = simulasi,

                        onCheckedChange = viewModel::setSimulasi

                    )
                }
            }
// SINKRONISASI-WEAR: Langkah 3 menambahkan item di bawah ini.
            item {
                SinkronisasiWearCard(pemicu = simulasi)
            }

            item {
                Text(
                    text = "Daftar Jadwal",

                    style = MaterialTheme.typography.titleMedium

                )
            }
            items(
                items = state.daftar,
                key = { "${it.namaMataKuliah}-${it.waktuMulai}" }
            ) { jadwal ->
                val lewat = jadwal.waktuMulai.isBefore(sekarang)
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = jadwal.namaMataKuliah,

                            style = MaterialTheme.typography.titleMedium

                        )
                        Text(

                            text = jadwal.waktuMulai
                                .format(FormatTanggalJam) +
                                    if (lewat) " - sudah lewat" else ""

                        )
                    }
                }
            }
        }
    }
}