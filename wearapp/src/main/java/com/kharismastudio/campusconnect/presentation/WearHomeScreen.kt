package com.kharismastudio.campusconnect.presentation
import android.content.SharedPreferences
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue

import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.Scaffold
import androidx.wear.compose.material.Text
import androidx.wear.compose.material.TimeText
import com.kharismastudio.campusconnect.wear.JadwalWear
import com.kharismastudio.campusconnect.wear.WearJadwalStore
@Composable
fun WearHomeContent(jadwal: JadwalWear) {
    MaterialTheme {
        Scaffold(timeText = { TimeText() }) {
            ScalingLazyColumn(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                item {
                    Text(
                        text = "Kelas Berikut",

                        style = MaterialTheme.typography.title3,
                        color = MaterialTheme.colors.primary

                    )
                }
                when (jadwal) {
                    JadwalWear.BelumAda -> item {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Belum ada jadwal",
                            textAlign = TextAlign.Center

                        )
                    }
                    JadwalWear.TidakAdaBerikutnya -> item {
                        Spacer(modifier = Modifier.height(8.dp))

                        Text(

                            text = "Tidak ada jadwal berikutnya",
                            textAlign = TextAlign.Center

                        )
                    }
                    is JadwalWear.Ada -> {
                        item {
                            Spacer(modifier = Modifier.height(8.dp))

                            Text(

                                text = jadwal.nama,

                                style = MaterialTheme.typography.title2,

                                textAlign = TextAlign.Center

                            )
                        }
                        item {

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(

                                text = "${jadwal.jam} WITA",

                                style = MaterialTheme.typography.display3

                            )
                        }
                    }
                }
            }
        }

    }
}
@Composable
fun WearHomeScreen() {
    val context = LocalContext.current
    var jadwal by remember {
        mutableStateOf<JadwalWear>(WearJadwalStore.baca(context))
    }
    DisposableEffect(context) {
        val prefs = WearJadwalStore.prefs(context)
        val listener =
            SharedPreferences.OnSharedPreferenceChangeListener { _, _ ->
                jadwal = WearJadwalStore.baca(context)
            }
        prefs.registerOnSharedPreferenceChangeListener(listener)
// Baca ulang ketika layar mulai tampil.
        jadwal = WearJadwalStore.baca(context)
        onDispose {
            prefs.unregisterOnSharedPreferenceChangeListener(listener)
        }
    }
    WearHomeContent(jadwal)
}