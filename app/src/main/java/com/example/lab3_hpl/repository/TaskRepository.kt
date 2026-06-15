package com.example.lab3_hpl.repository

import android.content.Context
import com.example.lab3_hpl.model.Priority
import com.example.lab3_hpl.model.Role
import com.example.lab3_hpl.model.Task
import com.example.lab3_hpl.model.User

class TaskRepository private constructor(context: Context) {

    private val tasks = mutableListOf<Task>()
    var currentUser: User? = null
        private set

    companion object {
        @Volatile
        private var instance: TaskRepository? = null

        fun getInstance(context: Context): TaskRepository {
            return instance ?: synchronized(this) {
                instance ?: TaskRepository(context).also { instance = it }
            }
        }
    }

    fun isAdmin(): Boolean = currentUser?.role == Role.ADMIN

    fun login(email: String, pass: String): User? {
        if (email == "admin@example.com" && pass == "admin123") {
            currentUser = User("admin_id", email, "Admin", Role.ADMIN)
            return currentUser
        }
        if (email == "user@example.com" && pass == "user123") {
            currentUser = User("user_id", email, "User", Role.USER)
            return currentUser
        }
        return null
    }

    fun logout() {
        currentUser = null
    }

    fun getAllTasks(): List<Task> {
        return if (isAdmin()) tasks.toList()
        else tasks.filter { it.assignedUserId == currentUser?.id }
    }

    fun getTaskById(id: String): Task? = tasks.find { it.id == id }

    fun addTask(task: Task) {
        tasks.add(task.copy(assignedUserId = currentUser?.id))
    }

    fun updateTask(task: Task) {
        val index = tasks.indexOfFirst { it.id == task.id }
        if (index != -1) tasks[index] = task
    }

    fun deleteTask(id: String) {
        tasks.removeIf { it.id == id }
    }

    fun toggleComplete(id: String) {
        val index = tasks.indexOfFirst { it.id == id }
        if (index != -1) {
            tasks[index] = tasks[index].copy(isCompleted = !tasks[index].isCompleted)
        }
    }

    fun getCompletedCount() = getAllTasks().count { it.isCompleted }
    fun getPendingCount() = getAllTasks().count { !it.isCompleted }
    fun getHighPriorityCount() = getAllTasks().count { it.priority == Priority.HIGH }
    fun getOverdueCount() = getAllTasks().count { 
        !it.isCompleted && it.deadline != null && it.deadline < System.currentTimeMillis() 
    }
    fun getCompletionRate(): Int {
        val total = getAllTasks().size
        if (total == 0) return 0
        return (getCompletedCount() * 100) / total
    }
}
