package com.kharismastudio.campusconnect.presentation

import android.annotation.SuppressLint
import android.bluetooth.le.BluetoothLeScanner
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanResult
import android.bluetooth.le.ScanSettings
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

data class NearbyDevice(
    val name: String,
    val address: String,
    val rssi: Int
)

@HiltViewModel
class NearbyDevicesViewModel @Inject constructor() : ViewModel() {

    private val _devices = MutableStateFlow<List<NearbyDevice>>(emptyList())
    val devices = _devices.asStateFlow()

    private val _isScanning = MutableStateFlow(false)
    val isScanning = _isScanning.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()

    private var activeScanner: BluetoothLeScanner? = null

    private val scanCallback = object : ScanCallback() {
        @SuppressLint("MissingPermission")
        override fun onScanResult(callbackType: Int, result: ScanResult) {
            val deviceName = result.device.name ?: "Perangkat Tanpa Nama"
            val deviceAddress = result.device.address
            val rssi = result.rssi

            val currentList = _devices.value.toMutableList()
            val existingIndex = currentList.indexOfFirst { it.address == deviceAddress }

            val updatedDevice = NearbyDevice(
                name = deviceName,
                address = deviceAddress,
                rssi = rssi
            )

            if (existingIndex >= 0) {
                currentList[existingIndex] = updatedDevice
            } else {
                currentList.add(updatedDevice)
            }

            // Urutkan perangkat dari sinyal terkuat (RSSI mendekati 0) ke terlemah
            _devices.value = currentList.sortedByDescending { it.rssi }
        }

        override fun onScanFailed(errorCode: Int) {
            _isScanning.value = false
            _error.value = "Pemindaian BLE gagal (kode error: $errorCode)."
        }
    }

    @SuppressLint("MissingPermission")
    fun mulaiPemindaian(scanner: BluetoothLeScanner) {
        if (_isScanning.value) return

        _devices.value = emptyList()
        _error.value = null
        _isScanning.value = true
        activeScanner = scanner

        val settings = ScanSettings.Builder()
            .setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY)
            .build()

        scanner.startScan(null, settings, scanCallback)
    }

    @SuppressLint("MissingPermission")
    fun hentikanPemindaian(scanner: BluetoothLeScanner) {
        if (!_isScanning.value) return

        try {
            scanner.stopScan(scanCallback)
        } catch (_: Exception) {
            // Mengabaikan error jika Bluetooth dimatikan saat pemindaian berlangsung
        } finally {
            _isScanning.value = false
            activeScanner = null
        }
    }

    override fun onCleared() {
        super.onCleared()
        activeScanner?.let { hentikanPemindaian(it) }
    }
}
