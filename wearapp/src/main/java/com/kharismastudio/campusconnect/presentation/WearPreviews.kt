package com.kharismastudio.campusconnect.presentation
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.kharismastudio.campusconnect.wear.JadwalWear

@Preview(device = "id:wearos_small_round", showSystemUi = true)
@Composable
private fun WearAdaJadwalPreview() {
    WearHomeContent(JadwalWear.Ada("Pemrograman Mobile 2", "08:00"))
}
@Preview(device = "id:wearos_small_round", showSystemUi = true)
@Composable
private fun WearBelumAdaPreview() {
    WearHomeContent(JadwalWear.BelumAda)
}
@Preview(device = "id:wearos_small_round", showSystemUi = true)
@Composable
private fun WearTidakAdaBerikutnyaPreview() {
    WearHomeContent(JadwalWear.TidakAdaBerikutnya)
}