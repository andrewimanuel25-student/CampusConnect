package com.kharismastudio.campusconnect.di

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.kharismastudio.campusconnect.domain.GetCoursesUseCase
import com.kharisma.campusconnect.shared.CourseRepository
import com.kharisma.campusconnect.shared.CourseRepositoryImpl
import com.kharismastudio.campusconnect.data.NotificationSocketManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides
    @Singleton
    fun provideNotificationSocketManager(): NotificationSocketManager {
        return NotificationSocketManager()
    }

    // Memberi tahu Hilt cara menyediakan CourseRepository (Modul 4)
    @Provides
    fun provideCourseRepository(): CourseRepository = CourseRepositoryImpl()

    // Memberi tahu Hilt cara menyediakan GetCoursesUseCase dengan menyuntikkan repo di atas (Modul 4)
    @Provides
    fun provideGetCoursesUseCase(repo: CourseRepository): GetCoursesUseCase =
        GetCoursesUseCase(repo)

    // Tambahan Modul 9 untuk menyuntikkan Firebase ke AttendanceRepository
    @Provides
    @Singleton
    fun provideFirebaseAuth(): FirebaseAuth = FirebaseAuth.getInstance()

    @Provides
    @Singleton
    fun provideFirebaseFirestore(): FirebaseFirestore = FirebaseFirestore.getInstance()
}
