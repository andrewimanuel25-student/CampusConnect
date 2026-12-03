package com.kharismastudio.campusconnect.presentation

import android.bluetooth.BluetoothManager
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NearbyDevicesScreen(
    viewModel: NearbyDevicesViewModel = hiltViewModel(),
    onBack: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val devices by viewModel.devices.collectAsState()
    val isScanning by viewModel.isScanning.collectAsState()
    val error by viewModel.error.collectAsState()

    val bluetoothAdapter = remember {
        context.getSystemService(BluetoothManager::class.java)?.adapter
    }
    var pesanStatus by remember { mutableStateOf<String?>(null) }
    var sudahMemindai by remember { mutableStateOf(false) }
    var scanJob by remember { mutableStateOf<Job?>(null) }

    fun mulaiPemindaian() {
        val adapter = bluetoothAdapter
        val scanner = adapter?.bluetoothLeScanner
        when {
            adapter == null || !context.packageManager
                .hasSystemFeature(PackageManager.FEATURE_BLUETOOTH_LE) ->
                pesanStatus = "Perangkat ini tidak mendukung Bluetooth LE."
            !adapter.isEnabled ->
                pesanStatus = "Bluetooth belum aktif. Aktifkan Bluetooth lalu coba lagi."
            scanner == null ->
                pesanStatus = "Pemindai Bluetooth LE tidak tersedia."
            else -> {
                pesanStatus = null
                sudahMemindai = true
                viewModel.mulaiPemindaian(scanner)
                scanJob?.cancel()
                scanJob = scope.launch {
                    delay(10_000)
                    viewModel.hentikanPemindaian(scanner)
                }
            }
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { hasil ->
        if (hasil.values.all { it }) {
            mulaiPemindaian()
        } else {
            pesanStatus = "Izin Bluetooth diperlukan untuk memindai perangkat di sekitar."
        }
    }

    fun onTombolPemindaian() {
        val izin = bluetoothPermissions()
        if (izin.all { hasPermission(context, it) }) {
            mulaiPemindaian()
        } else {
            permissionLauncher.launch(izin)
        }
    }

    // Hentikan pemindaian ketika mahasiswa meninggalkan halaman.
    DisposableEffect(Unit) {
        onDispose {
            scanJob?.cancel()
            bluetoothAdapter?.bluetoothLeScanner?.let {
                viewModel.hentikanPemindaian(it)
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Perangkat di Sekitar") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali"
                        )
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            // Tombol [Mulai Pemindaian]
            Button(
                onClick = { onTombolPemindaian() },
                enabled = !isScanning
            ) {
                Text(if (isScanning) "Memindai..." else "Mulai Pemindaian")
            }

            if (isScanning) {
                Spacer(modifier = Modifier.height(12.dp))
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth()
                )
            }

            val pesan = pesanStatus ?: error
            if (pesan != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = pesan,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (sudahMemindai && !isScanning &&
                pesan == null && devices.isEmpty()
            ) {
                Text(
                    "Tidak ada perangkat BLE yang terdeteksi. " +
                            "Pastikan terdapat perangkat Bluetooth LE aktif di sekitar Anda."
                )
            }

            // Daftar perangkat, diurutkan berdasarkan RSSI
            LazyColumn(modifier = Modifier.weight(1f)) {
                items(items = devices, key = { it.address }) { device ->
                    DeviceCard(device)
                }
            }

            if (sudahMemindai && !isScanning && pesan == null) {
                Text(
                    text = "Pemindaian selesai",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
private fun DeviceCard(device: NearbyDevice) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = device.name,
                style = MaterialTheme.typography.titleMedium
            )
            Text(text = "RSSI: ${device.rssi}")
        }
    }
}
