package com.kharismastudio.campusconnect.data

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import javax.inject.Inject
import kotlinx.coroutines.tasks.await

class AttendanceRepository @Inject constructor(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) {
    suspend fun simpanPresensi(
        kodeSesi: String,
        latitude: Double,
        longitude: Double,
        jarakMeter: Float
    ) {
        val user = auth.currentUser
            ?: throw IllegalStateException(
                "Pengguna belum login"
            )

        val data = hashMapOf(
            "mahasiswaId" to user.uid,
            "kodeSesi" to kodeSesi,
            "latitude" to latitude,
            "longitude" to longitude,
            "jarakMeter" to jarakMeter,
            "timestamp" to System.currentTimeMillis(),
            "status" to "HADIR" )

        firestore.collection("attendance")
            .add(data)
            .await()
    }
}