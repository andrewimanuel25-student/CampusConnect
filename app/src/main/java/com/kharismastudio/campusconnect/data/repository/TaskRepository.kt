package com.kharismastudio.campusconnect.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

data class Task(
    val id: String = "",
    val title: String = "",
    val course: String = "",
    val deadline: String = "",
    val isDone: Boolean = false,
    val userId: String = ""
)

@Singleton
class TaskRepository @Inject constructor() {
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private val tasksCollection = db.collection("tasks")

    fun getTasksRealtime(): Flow<List<Task>> = callbackFlow {
        val uid = auth.currentUser?.uid
        if (uid == null) {
            trySend(emptyList())
            close()
            return@callbackFlow
        }

        val subscription = tasksCollection
            .whereEqualTo("userId", uid)
            .orderBy("deadline", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val tasks = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(Task::class.java)?.copy(id = doc.id)
                } ?: emptyList()
                trySend(tasks)
            }

        awaitClose { subscription.remove() }
    }

    suspend fun addTask(title: String, course: String, deadline: String) {
        val uid = auth.currentUser?.uid ?: return
        val newTask = hashMapOf(
            "title" to title,
            "course" to course,
            "deadline" to deadline,
            "isDone" to false,
            "userId" to uid
        )
        tasksCollection.add(newTask).await()
    }

    suspend fun toggleTaskDone(taskId: String, currentStatus: Boolean) {
        tasksCollection.document(taskId)
            .update("isDone", !currentStatus)
            .await()
    }

    suspend fun deleteTask(taskId: String) {
        tasksCollection.document(taskId).delete().await()
    }
}
