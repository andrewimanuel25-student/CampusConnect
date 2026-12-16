package com.kharismastudio.campusconnect.data

import com.kharismastudio.campusconnect.domain.JadwalKuliah
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

@Singleton
class JadwalRepository @Inject constructor() {
    // Mode uji: seluruh jadwal dibuat sudah lewat.
    private val _simulasiSemuaLewat = MutableStateFlow(false)
    val simulasiSemuaLewat = _simulasiSemuaLewat.asStateFlow()

    fun setSimulasiSemuaLewat(aktif: Boolean) {
        _simulasiSemuaLewat.value = aktif
    }

    fun ambilJadwal(
        sekarang: LocalDateTime = LocalDateTime.now()
    ): List<JadwalKuliah> {
        val dasar = sekarang.truncatedTo(ChronoUnit.MINUTES)

        if (_simulasiSemuaLewat.value) {
            return listOf(
                JadwalKuliah("Pemrograman Mobile 2", dasar.minusHours(5)),
                JadwalKuliah("Basis Data Lanjut", dasar.minusDays(1)) )
        }

        return listOf(
            // Sudah lewat: tidak boleh dipilih.
            JadwalKuliah("Basis Data Lanjut", dasar.minusHours(2)),
            // Belum mulai dan paling dekat: harus terpilih.
            JadwalKuliah("Pemrograman Mobile 2", dasar.plusHours(3)),
            JadwalKuliah(
                "Kecerdasan Buatan",
                dasar.plusDays(1).withHour(8).withMinute(0)
            ),
            JadwalKuliah(
                "Jaringan Komputer",
                dasar.plusDays(2).withHour(10).withMinute(0)
            )
        )
    }
}