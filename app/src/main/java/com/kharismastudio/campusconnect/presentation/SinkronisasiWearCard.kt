package com.kharismastudio.campusconnect.presentation
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
@Composable
fun SinkronisasiWearContent(
    status: StatusSinkron,
    onKirimUlang: () -> Unit,
    modifier: Modifier = Modifier
) {
    val keterangan = when (status) {
        StatusSinkron.Belum -> "Belum ada pengiriman."
        StatusSinkron.Mengirim -> "Mengirim ke smartwatch..."

        is StatusSinkron.Terkirim -> "Terkirim: ${status.ringkasan}"
        is StatusSinkron.Gagal -> status.pesan
    }
    Card(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Sinkronisasi Smartwatch",
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = keterangan,
                color = if (status is StatusSinkron.Gagal) {
                    MaterialTheme.colorScheme.error
                } else {
                    MaterialTheme.colorScheme.onSurface
                }
            )
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = onKirimUlang,
                enabled = status !is StatusSinkron.Mengirim
            ) {
                Text("Kirim Ulang")
            }
        }
    }
}
@Composable
fun SinkronisasiWearCard(
    pemicu: Any?,
    modifier: Modifier = Modifier,
    viewModel: WearSyncViewModel = hiltViewModel()
) {
    val status by viewModel.status.collectAsState()
// Kirim otomatis ketika layar dibuka dan ketika pemicu berubah.
    LaunchedEffect(pemicu) { viewModel.kirimSekarang() }
    SinkronisasiWearContent(
        status = status,
        onKirimUlang = viewModel::kirimSekarang,
        modifier = modifier
    )
}