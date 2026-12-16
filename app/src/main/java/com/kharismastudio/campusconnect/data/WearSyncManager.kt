package com.kharismastudio.campusconnect.data
import android.content.Context
import android.util.Log
import com.google.android.gms.wearable.PutDataMapRequest
import com.google.android.gms.wearable.Wearable
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.tasks.await
@Singleton
class WearSyncManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    suspend fun kirimJadwalTerdekat(
        namaMataKuliah: String,
        jamMulai: String
    ) {
        kirim(ada = true, nama = namaMataKuliah, jam = jamMulai)
    }
    suspend fun kirimTidakAdaJadwal() {
        kirim(ada = false, nama = "", jam = "")
    }

    private suspend fun kirim(ada: Boolean, nama: String, jam: String) {
        val request = PutDataMapRequest
            .create(PATH_JADWAL)
            .apply {
                dataMap.putBoolean("ada", ada)
                dataMap.putString("nama", nama)
                dataMap.putString("jam", jam)
                // Memastikan DataItem dianggap berubah pada setiap kirim.
                dataMap.putLong("dikirim_pada", System.currentTimeMillis())
            }
            .asPutDataRequest()
            .setUrgent()
        Wearable.getDataClient(context)
            .putDataItem(request)
            .await()
        Log.d("WearSync", "Dikirim: ada=$ada nama=$nama jam=$jam")
    }
    companion object {
        const val PATH_JADWAL = "/jadwal_terdekat"
    }
}