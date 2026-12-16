package com.kharismastudio.campusconnect.wear
import android.content.Context
import android.content.SharedPreferences
sealed interface JadwalWear {
    // Belum pernah menerima data dari ponsel.
    data object BelumAda : JadwalWear
    // Data sudah diterima, tetapi tidak ada jadwal berikutnya.
    data object TidakAdaBerikutnya : JadwalWear
    data class Ada(val nama: String, val jam: String) : JadwalWear
}
object WearJadwalStore {
    const val PATH_JADWAL = "/jadwal_terdekat"
    private const val NAMA_PREFS = "campusconnect_wear"
    private const val KEY_ADA = "ada"
    private const val KEY_NAMA = "nama"
    private const val KEY_JAM = "jam"
    fun prefs(context: Context): SharedPreferences =
        context.getSharedPreferences(NAMA_PREFS, Context.MODE_PRIVATE)
    fun simpan(context: Context, ada: Boolean, nama: String, jam: String) {
        prefs(context).edit()
            .putBoolean(KEY_ADA, ada)
            .putString(KEY_NAMA, nama)
            .putString(KEY_JAM, jam)
            .apply()
    }
    fun baca(context: Context): JadwalWear {
        val prefs = prefs(context)
        if (!prefs.contains(KEY_ADA)) return JadwalWear.BelumAda
        val nama = prefs.getString(KEY_NAMA, "").orEmpty()
        val jam = prefs.getString(KEY_JAM, "").orEmpty()
        val ada = prefs.getBoolean(KEY_ADA, false)
        return if (ada && nama.isNotBlank() && jam.isNotBlank()) {
            JadwalWear.Ada(nama, jam)
        } else {
            JadwalWear.TidakAdaBerikutnya
        }
    }
}