package com.kharismastudio.campusconnect.domain

import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

data class JadwalKuliah(
    val namaMataKuliah: String,
    val waktuMulai: LocalDateTime
)

private val FormatJam = DateTimeFormatter.ofPattern("HH:mm")

val JadwalKuliah.jamMulai: String get() = waktuMulai.format(FormatJam)

fun pilihJadwalTerdekat(
    daftarJadwal: List<JadwalKuliah>,
    sekarang: LocalDateTime
): JadwalKuliah? {
    return daftarJadwal
        .filter { it.waktuMulai.isAfter(sekarang) }
        .minByOrNull { it.waktuMulai }
}