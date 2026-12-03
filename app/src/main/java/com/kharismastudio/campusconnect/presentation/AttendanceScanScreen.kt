package com.kharismastudio.campusconnect.presentation // sesuaikan dengan package proyekmu

import android.Manifest
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.common.InputImage
import java.util.concurrent.Executors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AttendanceScanScreen(
    viewModel: AttendanceViewModel = hiltViewModel(),
    onBack: () -> Unit = {}
) {
    val context = LocalContext.current
    val kodeSesi by viewModel.kodeSesi.collectAsState()
    val pesanError by viewModel.pesanError.collectAsState()
    val hasil by viewModel.hasil.collectAsState()

    var cameraGranted by remember {
        mutableStateOf(
            hasPermission(context, Manifest.permission.CAMERA)
        )
    }
    var sedangMemindai by remember { mutableStateOf(false) }

    val cameraPermissionLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { granted ->
            cameraGranted = granted
        }

    val locationPermissionLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { permissions ->
            val fine =
                permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true
            val coarse =
                permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
            when {
                fine -> viewModel.prosesPresensi()
                coarse -> viewModel.tolak(
                    "Izin lokasi presisi diperlukan. Lokasi perkiraan " +
                            "tidak dapat digunakan untuk presensi."
                )
                else -> viewModel.tolak(
                    "Izin lokasi ditolak. Presensi tidak dapat dilanjutkan."
                )
            }
        }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Presensi — Scan QR Sesi") },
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
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Kotak "Preview Kamera"
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                when {
                    !cameraGranted -> Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Izin kamera diperlukan untuk memindai QR.",
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = {
                                cameraPermissionLauncher.launch(
                                    Manifest.permission.CAMERA
                                )
                            }
                        ) { Text("Izinkan Kamera") }
                    }

                    sedangMemindai &&
                            kodeSesi == null &&
                            hasil is HasilPresensi.Belum -> CameraPreview(
                        onQrDetected = viewModel::onQrTerdeteksi,
                        modifier = Modifier.fillMaxSize()
                    )

                    else -> Text("Preview Kamera")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Teks petunjuk
            Text(
                text = "Arahkan kamera ke QR code yang ditampilkan dosen",
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center
            )

            pesanError?.let { pesan ->
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = pesan,
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Indikator proses dan kartu hasil presensi
            when (val h = hasil) {
                is HasilPresensi.Memproses -> {
                    CircularProgressIndicator()
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Memvalidasi lokasi dan menyimpan presensi...")
                }
                is HasilPresensi.Berhasil ->
                    HasilPresensiCard(berhasil = true, pesan = h.pesan)
                is HasilPresensi.Ditolak ->
                    HasilPresensiCard(berhasil = false, pesan = h.alasan)
                HasilPresensi.Belum -> Unit
            }

            Spacer(modifier = Modifier.weight(1f))

            // Tombol [Mulai Memindai]
            Button(
                onClick = {
                    viewModel.resetPemindaian()
                    sedangMemindai = true
                },
                enabled = cameraGranted &&
                        hasil !is HasilPresensi.Memproses
            ) {
                Text("Mulai Memindai")
            }
        }
    }

    // Dialog konfirmasi setelah QR berhasil dipindai
    kodeSesi?.let { kode ->
        if (hasil is HasilPresensi.Belum) {
            KonfirmasiQrDialog(
                kodeSesi = kode,
                onLanjut = {
                    if (hasPermission(
                            context,
                            Manifest.permission.ACCESS_FINE_LOCATION
                        )
                    ) {
                        viewModel.prosesPresensi()
                    } else {
                        locationPermissionLauncher.launch(
                            arrayOf(
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            )
                        )
                    }
                },
                onBatal = { viewModel.resetPemindaian() }
            )
        }
    }
}

@Composable
fun CameraPreview(
    onQrDetected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val cameraExecutor = remember {
        Executors.newSingleThreadExecutor()
    }
    val scanner = remember {
        BarcodeScanning.getClient()
    }
    var qrProcessing by remember {
        mutableStateOf(false)
    }

    AndroidView(
        factory = { ctx ->
            val previewView = PreviewView(ctx)
            val cameraProviderFuture =
                ProcessCameraProvider.getInstance(ctx)

            cameraProviderFuture.addListener({
                val cameraProvider =
                    cameraProviderFuture.get()
                val preview = Preview.Builder()
                    .build()
                    .also {
                        it.surfaceProvider =
                            previewView.surfaceProvider
                    }

                val imageAnalysis =
                    ImageAnalysis.Builder()
                        .setBackpressureStrategy(
                            ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST
                        )
                        .build()

                imageAnalysis.setAnalyzer(cameraExecutor) { imageProxy ->
                    if (qrProcessing) {
                        imageProxy.close()
                        return@setAnalyzer
                    }

                    val mediaImage = imageProxy.image
                    if (mediaImage == null) {
                        imageProxy.close()
                        return@setAnalyzer
                    }

                    val inputImage =
                        InputImage.fromMediaImage(
                            mediaImage,
                            imageProxy.imageInfo.rotationDegrees
                        )

                    scanner.process(inputImage).addOnSuccessListener { barcodes ->
                        val kodeSesi = barcodes
                            .firstOrNull {
                                it.rawValue != null
                            }
                            ?.rawValue
                        if (kodeSesi != null && !qrProcessing) {
                            qrProcessing = true
                            onQrDetected(kodeSesi)
                        }
                    }
                        .addOnCompleteListener {
                            imageProxy.close()
                        }
                }
                try {
                    cameraProvider.unbindAll()
                    cameraProvider.bindToLifecycle(
                        lifecycleOwner,
                        CameraSelector.DEFAULT_BACK_CAMERA,
                        preview,
                        imageAnalysis
                    )
                } catch (e: Exception) {
                    Log.e(
                        "CampusConnectCamera",
                        "Gagal mengaktifkan kamera",
                        e
                    )
                }
            }, ContextCompat.getMainExecutor(ctx))
            previewView
        },
        modifier = modifier
    )
    DisposableEffect(Unit) {
        onDispose {
            scanner.close()
            cameraExecutor.shutdown()
        }
    }
}
@Composable
fun KonfirmasiQrDialog(
    kodeSesi: String,
    onLanjut: () -> Unit,
    onBatal: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onBatal,
        title = { Text("QR Berhasil Dipindai") },
        text = {
            Column {
                Text("Kode sesi: $kodeSesi")
                Spacer(modifier = Modifier.height(12.dp))
                Text("Lanjutkan validasi lokasi?")
            }
        },
        dismissButton = {
            TextButton(onClick = onBatal) { Text("Batal") }
        },
        confirmButton = {
            TextButton(onClick = onLanjut) { Text("Lanjut") }
        }
    )
}
@Composable
fun HasilPresensiCard(
    berhasil: Boolean,
    pesan: String,
    modifier: Modifier = Modifier
) {
    val warnaLatar = if (berhasil) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.errorContainer
    }
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = warnaLatar)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (berhasil) {
                    Icons.Default.CheckCircle
                } else {
                    Icons.Default.Warning
                },
                contentDescription = null
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = if (berhasil) {
                        "Presensi Berhasil"
                    } else {
                        "Presensi Ditolak"
                    },
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = pesan,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}
