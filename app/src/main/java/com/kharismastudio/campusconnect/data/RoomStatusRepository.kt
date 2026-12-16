package com.kharismastudio.campusconnect.data
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import org.eclipse.paho.client.mqttv3.IMqttActionListener
import org.eclipse.paho.client.mqttv3.IMqttDeliveryToken
import org.eclipse.paho.client.mqttv3.IMqttToken
import org.eclipse.paho.client.mqttv3.MqttAsyncClient
import org.eclipse.paho.client.mqttv3.MqttCallbackExtended
import org.eclipse.paho.client.mqttv3.MqttConnectOptions
import org.eclipse.paho.client.mqttv3.MqttException
import org.eclipse.paho.client.mqttv3.MqttMessage
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence
import org.json.JSONObject
enum class KoneksiMqtt(val label: String) {
    TERPUTUS("Terputus"),
    MENGHUBUNGKAN("Menghubungkan"),
    TERHUBUNG("Terhubung"),
    GAGAL("Gagal")
}
@Singleton
class RoomStatusRepository @Inject constructor() {
    private val _statusRuang =
        MutableStateFlow<Map<String, String>>(emptyMap())
    val statusRuang = _statusRuang.asStateFlow()
    private val _statusKoneksi = MutableStateFlow(KoneksiMqtt.TERPUTUS)
    val statusKoneksi = _statusKoneksi.asStateFlow()
    private var mqttClient: MqttAsyncClient? = null
    fun connect() {
// Sudah terhubung atau sedang menghubungkan.
        if (mqttClient != null) return
        _statusKoneksi.value = KoneksiMqtt.MENGHUBUNGKAN
        try {
            val client = MqttAsyncClient(
                BROKER_URL,
                "campusconnect-${UUID.randomUUID()}",
                MemoryPersistence()

            )
            mqttClient = client
// Callback dipasang sebelum koneksi dibuat.
            client.setCallback(object : MqttCallbackExtended {
                override fun connectComplete(
                    reconnect: Boolean,
                    serverURI: String

                ) {
                    _statusKoneksi.value = KoneksiMqtt.TERHUBUNG
// Subscribe ulang juga diperlukan setelah reconnect.
                    try {

                        client.subscribe(TOPIC, QOS)
                    } catch (e: MqttException) {
                        _statusKoneksi.value = KoneksiMqtt.GAGAL
                    }
                }
                override fun messageArrived(
                    topic: String,
                    message: MqttMessage
                ) {
                    terimaPesan(String(message.payload, Charsets.UTF_8))
                }
                override fun connectionLost(cause: Throwable?) {
                    _statusKoneksi.value = KoneksiMqtt.TERPUTUS
                }
                override fun deliveryComplete(token: IMqttDeliveryToken?) {
// Tidak digunakan: aplikasi hanya subscriber.
                }
            })
            val options = MqttConnectOptions().apply {
                isCleanSession = true
                isAutomaticReconnect = true
                connectionTimeout = 10
                keepAliveInterval = 30
            }
            client.connect(options, null, object : IMqttActionListener {
                override fun onSuccess(asyncActionToken: IMqttToken?) {
// Status dan subscribe ditangani di connectComplete.
                }
                override fun onFailure(
                    asyncActionToken: IMqttToken?,
                    exception: Throwable?

                ) {
                    _statusKoneksi.value = KoneksiMqtt.GAGAL

                    lepaskan(client)

                }
            })
        } catch (e: Exception) {
            mqttClient = null
            _statusKoneksi.value = KoneksiMqtt.GAGAL
        }
    }
    fun disconnect() {
        val client = mqttClient ?: return
        mqttClient = null
        _statusKoneksi.value = KoneksiMqtt.TERPUTUS
        try {
            client.setCallback(null)
            client.disconnect(null, object : IMqttActionListener {
                override fun onSuccess(asyncActionToken: IMqttToken?) {

                    tutup(client)
                }
                override fun onFailure(
                    asyncActionToken: IMqttToken?,
                    exception: Throwable?

                ) {
                    tutup(client)
                }
            })
        } catch (e: Exception) {
            tutup(client)
        }
    }
    // Hanya pesan JSON dengan ruang tidak kosong dan status valid
// yang mengubah state. Selain itu diabaikan.
    private fun terimaPesan(payload: String) {
        try {
            val json = JSONObject(payload)
            if (json.isNull("ruang") || json.isNull("status")) return
            val ruang = json.getString("ruang").trim()
            val status = json.getString("status")
            if (ruang.isBlank() || ruang.length > 50) return
            if (status !in STATUS_VALID) return
            _statusRuang.update { it + (ruang to status) }
        } catch (e: Exception) {
// Payload bukan JSON yang valid: tidak mengubah state.
        }
    }
    private fun lepaskan(client: MqttAsyncClient) {
        if (mqttClient === client) mqttClient = null
        tutup(client)
    }
    private fun tutup(client: MqttAsyncClient) {
        try {
            client.close()
        } catch (e: Exception) {
// Client mungkin sudah tertutup.
        }
    }
    companion object {
        private const val BROKER_URL = "tcp://broker.hivemq.com:1883"
        // GANTI dengan NIM atau nama unik Anda (huruf kecil, tanpa spasi).
        private const val ID_PRAKTIKUM = "nim-anda"
        const val TOPIC = "campusconnect/kharisma/$ID_PRAKTIKUM/ruang-status"
        private const val QOS = 0
        private val STATUS_VALID = setOf("kosong", "terisi")
    }
}