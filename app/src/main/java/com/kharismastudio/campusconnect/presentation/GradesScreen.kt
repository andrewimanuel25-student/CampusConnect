package com.kharismastudio.campusconnect.presentation

import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity

data class GradeItem(
    val kode: String,
    val mataKuliah: String,
    val sks: Int,
    val nilai: String,
    val bobot: Double
)

private val daftarNilaiDummy = listOf(
    GradeItem("IF401", "Pemrograman Mobile 2", 3, "A", 4.00),
    GradeItem("IF402", "Arsitektur Perangkat Lunak", 3, "A-", 3.75),
    GradeItem("IF403", "Komputasi Awan", 3, "B+", 3.50),
    GradeItem("IF404", "Keamanan Sistem Informasi", 3, "A", 4.00),
    GradeItem("IF405", "Rekayasa Perangkat Lunak Lanjut", 3, "B+", 3.50)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GradesScreen(
    onBack: () -> Unit = {}
) {
    val context = LocalContext.current
    var terautentikasi by remember { mutableStateOf(false) }
    var pesanError by remember { mutableStateOf<String?>(null) }

    val authenticatorFlags = BiometricManager.Authenticators.BIOMETRIC_STRONG or
            BiometricManager.Authenticators.DEVICE_CREDENTIAL

    fun tampilkanPromptBiometrik() {
        val activity = context as? FragmentActivity
        if (activity == null) {
            pesanError = "Gagal membuka dialog biometrik: Activity bukan FragmentActivity."
            return
        }

        val biometricManager = BiometricManager.from(context)
        when (biometricManager.canAuthenticate(authenticatorFlags)) {
            BiometricManager.BIOMETRIC_SUCCESS -> {
                pesanError = null
                val executor = ContextCompat.getMainExecutor(context)

                val callback = object : BiometricPrompt.AuthenticationCallback() {
                    override fun onAuthenticationSucceeded(
                        result: BiometricPrompt.AuthenticationResult
                    ) {
                        super.onAuthenticationSucceeded(result)
                        terautentikasi = true
                        pesanError = null
                    }

                    override fun onAuthenticationError(
                        errorCode: Int,
                        errString: CharSequence
                    ) {
                        super.onAuthenticationError(errorCode, errString)
                        if (errorCode != BiometricPrompt.ERROR_USER_CANCELED &&
                            errorCode != BiometricPrompt.ERROR_NEGATIVE_BUTTON
                        ) {
                            pesanError = "Autentikasi gagal: $errString"
                        }
                    }

                    override fun onAuthenticationFailed() {
                        super.onAuthenticationFailed()
                        pesanError = "Sidik jari atau wajah tidak dikenali. Silakan coba lagi."
                    }
                }

                val promptInfo = BiometricPrompt.PromptInfo.Builder()
                    .setTitle("Verifikasi Identitas")
                    .setSubtitle("Autentikasi biometrik untuk membuka Transkrip Nilai")
                    .setAllowedAuthenticators(authenticatorFlags)
                    .build()

                BiometricPrompt(activity, executor, callback).authenticate(promptInfo)
            }

            BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE ->
                pesanError = "Perangkat tidak memiliki sensor biometrik."

            BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE ->
                pesanError = "Sensor biometrik sedang tidak tersedia."

            BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED ->
                pesanError = "Belum ada biometrik atau kunci layar (PIN/Pola) yang terdaftar di perangkat ini."

            else ->
                pesanError = "Autentikasi biometrik tidak didukung pada perangkat ini."
        }
    }

    // Otomatis memunculkan prompt biometrik saat layar pertama kali dibuka
    LaunchedEffect(Unit) {
        if (!terautentikasi) {
            tampilkanPromptBiometrik()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Transkrip & Nilai") },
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
        if (!terautentikasi) {
            // Tampilan terkunci sebelum biometrik lolos
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = null,
                    modifier = Modifier.size(64.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Halaman Nilai Dilindungi",
                    style = MaterialTheme.typography.titleLarge,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Gunakan sidik jari, pengenalan wajah, atau PIN perangkat untuk melihat transkrip nilai Anda.",
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center
                )

                pesanError?.let { pesan ->
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = pesan,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))
                Button(onClick = { tampilkanPromptBiometrik() }) {
                    Icon(
                        imageVector = Icons.Default.Fingerprint,
                        contentDescription = null
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Buka Kunci Sekarang")
                }
            }
        } else {
            // Tampilan daftar nilai setelah autentikasi berhasil
            val totalSks = daftarNilaiDummy.sumOf { it.sks }
            val totalMutu = daftarNilaiDummy.sumOf { it.sks * it.bobot }
            val ipk = if (totalSks > 0) totalMutu / totalSks else 0.0

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp)
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Indeks Prestasi Kumulatif",
                                style = MaterialTheme.typography.labelLarge
                            )
                            Text(
                                text = "Total $totalSks SKS",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        Text(
                            text = String.format("%.2f", ipk),
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(daftarNilaiDummy) { item ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${item.kode} — ${item.mataKuliah}",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        text = "${item.sks} SKS",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                                Text(
                                    text = item.nilai,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}