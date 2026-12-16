package com.kharismastudio.campusconnect.presentation
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.kharismastudio.campusconnect.data.KoneksiMqtt
import com.kharismastudio.campusconnect.domain.JadwalKuliah
import java.time.LocalDateTime
@Preview(showBackground = true)
@Composable
private fun JadwalAdaPreview() {
    MaterialTheme {
        KartuJadwalTerdekat(
            JadwalKuliah(
                "Pemrograman Mobile 2",
                LocalDateTime.now().plusHours(3)
            )
        )
    }
}
@Preview(showBackground = true)
@Composable
private fun JadwalKosongPreview() {
    MaterialTheme { KartuJadwalTerdekat(null) }
}
@Preview(showBackground = true)
@Composable
private fun SinkronTerkirimPreview() {
    MaterialTheme {
        SinkronisasiWearContent(
            status = StatusSinkron.Terkirim("Pemrograman Mobile 2 pukul 08:00"),
            onKirimUlang = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SinkronGagalPreview() {
    MaterialTheme {
        SinkronisasiWearContent(
            status = StatusSinkron.Gagal("Layanan Wearable tidak tersedia."),
            onKirimUlang = {}
        )
    }
}
@Preview(showBackground = true)
@Composable
private fun StatusRuangTerhubungPreview() {
    MaterialTheme {
        RoomStatusContent(
            topic = "campusconnect/kharisma/nim-anda/ruang-status",
            koneksi = KoneksiMqtt.TERHUBUNG,
            statusRuang = mapOf("Lab 3" to "kosong", "Ruang 101" to "terisi"),
            onCobaLagi = {}
        )
    }
}
@Preview(showBackground = true)
@Composable
private fun StatusRuangTerputusPreview() {
    MaterialTheme {
        RoomStatusContent(
            topic = "campusconnect/kharisma/nim-anda/ruang-status",
            koneksi = KoneksiMqtt.TERPUTUS,
            statusRuang = emptyMap(),
            onCobaLagi = {}
        )
    }
}