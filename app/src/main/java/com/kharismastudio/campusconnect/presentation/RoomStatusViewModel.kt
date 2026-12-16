package com.kharismastudio.campusconnect.presentation
import androidx.lifecycle.ViewModel
import com.kharismastudio.campusconnect.data.RoomStatusRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
@HiltViewModel
class RoomStatusViewModel @Inject constructor(
    private val repository: RoomStatusRepository
) : ViewModel() {
    val statusRuang = repository.statusRuang
    val statusKoneksi = repository.statusKoneksi
    val topic = RoomStatusRepository.TOPIC
    fun connect() {
        repository.connect()
    }
    fun disconnect() {
        repository.disconnect()
    }
    override fun onCleared() {
        repository.disconnect()
        super.onCleared()
    }
}