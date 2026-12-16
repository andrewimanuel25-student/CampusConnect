package com.kharismastudio.campusconnect.presentation
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.common.api.ApiException
import com.kharismastudio.campusconnect.data.JadwalRepository
import com.kharismastudio.campusconnect.data.WearSyncManager
import com.kharismastudio.campusconnect.domain.jamMulai
import com.kharismastudio.campusconnect.domain.pilihJadwalTerdekat
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDateTime
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
sealed interface StatusSinkron {
    data object Belum : StatusSinkron
    data object Mengirim : StatusSinkron
    data class Terkirim(val ringkasan: String) : StatusSinkron
    data class Gagal(val pesan: String) : StatusSinkron
}
@HiltViewModel
class WearSyncViewModel @Inject constructor(
    private val jadwalRepository: JadwalRepository,
    private val wearSyncManager: WearSyncManager
) : ViewModel() {
    private val _status =
        MutableStateFlow<StatusSinkron>(StatusSinkron.Belum)

    val status = _status.asStateFlow()
    private var kirimJob: Job? = null
    fun kirimSekarang() {
        kirimJob?.cancel()
        _status.value = StatusSinkron.Mengirim
        kirimJob = viewModelScope.launch {
            _status.value = try {
                val sekarang = LocalDateTime.now()
                val jadwal = pilihJadwalTerdekat(
                    jadwalRepository.ambilJadwal(sekarang),

                    sekarang

                )
                if (jadwal != null) {
                    wearSyncManager.kirimJadwalTerdekat(
                        jadwal.namaMataKuliah,
                        jadwal.jamMulai
                    )

                    StatusSinkron.Terkirim(

                        "${jadwal.namaMataKuliah} pukul ${jadwal.jamMulai}"
                    )
                } else {
                    wearSyncManager.kirimTidakAdaJadwal()

                    StatusSinkron.Terkirim("Tidak ada jadwal berikutnya")

                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: ApiException) {
                StatusSinkron.Gagal(
                    "Layanan Wearable tidak tersedia pada perangkat ini " +
                            "(kode ${e.statusCode})."
                )
            } catch (e: Exception) {
                StatusSinkron.Gagal("Gagal mengirim: ${e.message}")
            }
        }
    }
}