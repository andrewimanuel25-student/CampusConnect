package com.kharismastudio.campusconnect.presentation // sesuaikan dengan package proyekmu

import android.annotation.SuppressLint
import android.app.Application
import android.location.Location
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.kharismastudio.campusconnect.data.AttendanceRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val CAMPUS_LATITUDE = -5.1477
private const val CAMPUS_LONGITUDE = 119.4327
private const val MAX_ATTENDANCE_DISTANCE = 200f
private const val PREFIX_KODE_SESI = "KLS-"

sealed interface HasilPresensi {
    data object Belum : HasilPresensi
    data object Memproses : HasilPresensi
    data class Berhasil(val pesan: String) : HasilPresensi
    data class Ditolak(val alasan: String) : HasilPresensi
}

@HiltViewModel
class AttendanceViewModel @Inject constructor(
    application: Application,
    private val repository: AttendanceRepository
) : AndroidViewModel(application) {

    private val fusedLocationClient =
        LocationServices.getFusedLocationProviderClient(application)

    private val _kodeSesi = MutableStateFlow<String?>(null)
    val kodeSesi = _kodeSesi.asStateFlow()

    private val _pesanError = MutableStateFlow<String?>(null)
    val pesanError = _pesanError.asStateFlow()

    private val _hasil = MutableStateFlow<HasilPresensi>(HasilPresensi.Belum)
    val hasil = _hasil.asStateFlow()

    // Menggantikan onQrTerdeteksi() pada Langkah 2d.
    fun onQrTerdeteksi(kode: String) {
        if (_kodeSesi.value != null) return
        if (kode.isBlank() || !kode.startsWith(PREFIX_KODE_SESI)) {
            _hasil.value = HasilPresensi.Ditolak("Kode sesi tidak valid.")
            return
        }
        _kodeSesi.value = kode
    }

    // Dipanggil oleh tombol Batal dan tombol Mulai Memindai.
    fun resetPemindaian() {
        _kodeSesi.value = null
        _pesanError.value = null
        _hasil.value = HasilPresensi.Belum
    }

    // Dipanggil ketika izin lokasi tidak memenuhi syarat.
    fun tolak(alasan: String) {
        _hasil.value = HasilPresensi.Ditolak(alasan)
    }

    @SuppressLint("MissingPermission")
    fun prosesPresensi() {
        val kode = _kodeSesi.value ?: return
        _hasil.value = HasilPresensi.Memproses

        fusedLocationClient.getCurrentLocation(
            Priority.PRIORITY_HIGH_ACCURACY,
            null
        ).addOnSuccessListener { location ->
            if (location == null) {
                _hasil.value = HasilPresensi.Ditolak(
                    "Lokasi belum tersedia. Aktifkan GPS dan coba kembali."
                )
                return@addOnSuccessListener
            }

            val hasilJarak = FloatArray(1)
            Location.distanceBetween(
                location.latitude,
                location.longitude,
                CAMPUS_LATITUDE,
                CAMPUS_LONGITUDE,
                hasilJarak
            )
            val jarak = hasilJarak[0]

            if (jarak > MAX_ATTENDANCE_DISTANCE) {
                _hasil.value = HasilPresensi.Ditolak(
                    "Anda berada ${jarak.toInt()} meter dari kampus."
                )
                return@addOnSuccessListener
            }

            viewModelScope.launch {
                try {
                    repository.simpanPresensi(
                        kode,
                        location.latitude,
                        location.longitude,
                        jarak
                    )
                    _hasil.value = HasilPresensi.Berhasil(
                        "Jarak ${jarak.toInt()} meter dari kampus."
                    )
                } catch (e: Exception) {
                    _hasil.value = HasilPresensi.Ditolak(
                        "Gagal menyimpan presensi: ${e.message}"
                    )
                }
            }
        }.addOnFailureListener { error ->
            _hasil.value = HasilPresensi.Ditolak(
                "Gagal memperoleh lokasi: ${error.message}"
            )
        }
    }
}
