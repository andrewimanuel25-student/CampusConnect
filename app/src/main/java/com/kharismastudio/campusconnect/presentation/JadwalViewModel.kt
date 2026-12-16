package com.kharismastudio.campusconnect.presentation
import androidx.lifecycle.ViewModel
import com.kharismastudio.campusconnect.data.JadwalRepository
import com.kharismastudio.campusconnect.domain.JadwalKuliah
import com.kharismastudio.campusconnect.domain.pilihJadwalTerdekat
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDateTime
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
data class JadwalUiState(
    val daftar: List<JadwalKuliah> = emptyList(),
    val terdekat: JadwalKuliah? = null
)
@HiltViewModel
class JadwalViewModel @Inject constructor(
    private val repository: JadwalRepository
) : ViewModel() {
    private val _state = MutableStateFlow(JadwalUiState())
    val state = _state.asStateFlow()
    val simulasiSemuaLewat = repository.simulasiSemuaLewat
    init {
        muatJadwal()
    }
    private fun muatJadwal() {
        val sekarang = LocalDateTime.now()
        val daftar = repository.ambilJadwal(sekarang)
            .sortedBy { it.waktuMulai }
        _state.value = JadwalUiState(
            daftar = daftar,
            terdekat = pilihJadwalTerdekat(daftar, sekarang)
        )
    }
    fun setSimulasi(aktif: Boolean) {
        repository.setSimulasiSemuaLewat(aktif)
        muatJadwal()
    }
}