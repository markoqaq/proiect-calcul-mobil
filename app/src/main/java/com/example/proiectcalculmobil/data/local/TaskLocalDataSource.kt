package com.example.proiectcalculmobil.data.local

import android.content.Context
import com.example.proiectcalculmobil.data.model.Task
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Local data source for tasks using JSON file storage
 * Replaces Room database to avoid KSP/KAPT compatibility issues with AGP 9.0
 */
class TaskLocalDataSource(private val context: Context) {

    private val gson = Gson()
    private val fileName = "tasks.json"

    private val _tasksFlow = MutableStateFlow<List<Task>>(emptyList())

    init {
        // Load tasks from file on initialization
        val tasks = loadTasksFromFile()
        _tasksFlow.value = tasks
    }

    private fun getFile(): File = File(context.filesDir, fileName)

    private fun loadTasksFromFile(): List<Task> {
        return try {
            val file = getFile()
            if (file.exists()) {
                val json = file.readText()
                val type = object : TypeToken<List<Task>>() {}.type
                gson.fromJson(json, type) ?: emptyList()
            } else {
                emptyList()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    private suspend fun saveTasksToFile(tasks: List<Task>) = withContext(Dispatchers.IO) {
        try {
            val json = gson.toJson(tasks)
            getFile().writeText(json)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun getAllTasks(): Flow<List<Task>> = _tasksFlow.asStateFlow()

    fun getPendingTasks(): Flow<List<Task>> = _tasksFlow.map { tasks ->
        tasks.filter { !it.completed }.sortedBy { it.deadline ?: Long.MAX_VALUE }
    }

    fun getCompletedTasks(): Flow<List<Task>> = _tasksFlow.map { tasks ->
        tasks.filter { it.completed }.sortedByDescending { it.updatedAt }
    }

    fun getPendingTasksCount(): Flow<Int> = _tasksFlow.map { tasks ->
        tasks.count { !it.completed }
    }

    fun getCompletedTasksCount(): Flow<Int> = _tasksFlow.map { tasks ->
        tasks.count { it.completed }
    }

    suspend fun getTaskById(taskId: Long): Task? {
        return _tasksFlow.value.find { it.id == taskId }
    }

    suspend fun getTaskByServerId(serverId: Int): Task? {
        return _tasksFlow.value.find { it.serverId == serverId }
    }

    suspend fun insertTask(task: Task): Long {
        val newId = if (task.id == 0L) {
            (_tasksFlow.value.maxOfOrNull { it.id } ?: 0L) + 1
        } else {
            task.id
        }

        val newTask = task.copy(id = newId)
        val updatedList = _tasksFlow.value.filter { it.id != newId } + newTask
        _tasksFlow.value = updatedList.sortedBy { it.deadline ?: Long.MAX_VALUE }
        saveTasksToFile(_tasksFlow.value)
        return newId
    }

    suspend fun insertTasks(tasks: List<Task>) {
        val currentTasks = _tasksFlow.value.toMutableList()
        var maxId = currentTasks.maxOfOrNull { it.id } ?: 0L

        for (task in tasks) {
            val existingIndex = currentTasks.indexOfFirst {
                (task.id != 0L && it.id == task.id) ||
                (task.serverId != null && it.serverId == task.serverId)
            }

            if (existingIndex >= 0) {
                // Update existing task
                currentTasks[existingIndex] = task.copy(id = currentTasks[existingIndex].id)
            } else {
                // Add new task
                maxId++
                currentTasks.add(task.copy(id = maxId))
            }
        }

        _tasksFlow.value = currentTasks.sortedBy { it.deadline ?: Long.MAX_VALUE }
        saveTasksToFile(_tasksFlow.value)
    }

    suspend fun updateTask(task: Task) {
        val updatedList = _tasksFlow.value.map {
            if (it.id == task.id) task else it
        }
        _tasksFlow.value = updatedList
        saveTasksToFile(_tasksFlow.value)
    }

    suspend fun deleteTask(task: Task) {
        val updatedList = _tasksFlow.value.filter { it.id != task.id }
        _tasksFlow.value = updatedList
        saveTasksToFile(_tasksFlow.value)
    }

    suspend fun deleteTaskById(taskId: Long) {
        val updatedList = _tasksFlow.value.filter { it.id != taskId }
        _tasksFlow.value = updatedList
        saveTasksToFile(_tasksFlow.value)
    }

    suspend fun deleteAllTasks() {
        _tasksFlow.value = emptyList()
        saveTasksToFile(emptyList())
    }

    suspend fun getUnsyncedTasks(): List<Task> {
        return _tasksFlow.value.filter { !it.syncedWithServer }
    }

    suspend fun markTaskAsSynced(taskId: Long) {
        val updatedList = _tasksFlow.value.map {
            if (it.id == taskId) it.copy(syncedWithServer = true) else it
        }
        _tasksFlow.value = updatedList
        saveTasksToFile(_tasksFlow.value)
    }

    suspend fun getTasksWithUpcomingDeadlines(currentTime: Long): List<Task> {
        return _tasksFlow.value.filter { task ->
            task.deadline != null && task.deadline > currentTime && !task.completed
        }.sortedBy { it.deadline }
    }
}
