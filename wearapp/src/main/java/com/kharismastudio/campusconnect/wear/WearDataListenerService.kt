package com.kharismastudio.campusconnect.wear
import android.util.Log
import com.google.android.gms.wearable.DataEvent
import com.google.android.gms.wearable.DataEventBuffer
import com.google.android.gms.wearable.DataMapItem

import com.google.android.gms.wearable.WearableListenerService
class WearDataListenerService : WearableListenerService() {
    override fun onDataChanged(dataEvents: DataEventBuffer) {
        dataEvents.forEach { event ->
            if (
                event.type == DataEvent.TYPE_CHANGED &&
                event.dataItem.uri.path == WearJadwalStore.PATH_JADWAL
            ) {
                val dataMap = DataMapItem
                    .fromDataItem(event.dataItem)

                    .dataMap

                val ada = dataMap.getBoolean("ada", false)
                val nama = dataMap.getString("nama") ?: ""
                val jam = dataMap.getString("jam") ?: ""
                WearJadwalStore.simpan(this, ada, nama, jam)
                Log.d("WearData", "Jadwal diterima: ada=$ada $nama $jam")
            }
        }
    }
}