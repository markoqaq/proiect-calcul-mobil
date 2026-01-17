package com.example.proiectcalculmobil.data.repository

import com.example.proiectcalculmobil.data.local.TaskLocalDataSource
import com.example.proiectcalculmobil.data.model.Priority
import com.example.proiectcalculmobil.data.model.Task
import com.example.proiectcalculmobil.data.remote.RetrofitClient
import com.example.proiectcalculmobil.data.remote.TodoRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

/**
 * Repository for managing Task data from both local storage and remote API
 */
class TaskRepository(private val localDataSource: TaskLocalDataSource) {

    private val apiService = RetrofitClient.todoApiService

    // ==================== LOCAL OPERATIONS ====================

    fun getAllTasks(): Flow<List<Task>> = localDataSource.getAllTasks()

    fun getPendingTasks(): Flow<List<Task>> = localDataSource.getPendingTasks()

    fun getCompletedTasks(): Flow<List<Task>> = localDataSource.getCompletedTasks()

    fun getPendingTasksCount(): Flow<Int> = localDataSource.getPendingTasksCount()

    fun getCompletedTasksCount(): Flow<Int> = localDataSource.getCompletedTasksCount()

    suspend fun getTaskById(taskId: Long): Task? = localDataSource.getTaskById(taskId)

    suspend fun insertTask(task: Task): Long {
        val newTask = task.copy(
            updatedAt = System.currentTimeMillis(),
            syncedWithServer = false
        )
        return localDataSource.insertTask(newTask)
    }

    suspend fun updateTask(task: Task) {
        val updatedTask = task.copy(
            updatedAt = System.currentTimeMillis(),
            syncedWithServer = false
        )
        localDataSource.updateTask(updatedTask)
    }

    suspend fun deleteTask(task: Task) {
        localDataSource.deleteTask(task)
    }

    suspend fun deleteTaskById(taskId: Long) {
        localDataSource.deleteTaskById(taskId)
    }

    suspend fun toggleTaskCompletion(task: Task) {
        val updatedTask = task.copy(
            completed = !task.completed,
            updatedAt = System.currentTimeMillis(),
            syncedWithServer = false
        )
        localDataSource.updateTask(updatedTask)
    }

    suspend fun getTasksWithUpcomingDeadlines(): List<Task> {
        return localDataSource.getTasksWithUpcomingDeadlines(System.currentTimeMillis())
    }

    // ==================== REMOTE OPERATIONS ====================

    /**
     * Sync tasks from the remote API to local storage
     */
    suspend fun syncFromRemote(): Result<Int> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getAllTodos(limit = 50)
            if (response.isSuccessful) {
                val todosResponse = response.body()
                val tasks = todosResponse?.todos?.map { dto ->
                    // Check if task already exists locally by serverId
                    val existingTask = localDataSource.getTaskByServerId(dto.id)
                    Task(
                        id = existingTask?.id ?: 0,
                        title = dto.todo,
                        description = "",
                        completed = dto.completed,
                        deadline = existingTask?.deadline, // Preserve local deadline
                        userId = dto.userId,
                        priority = existingTask?.priority ?: Priority.MEDIUM,
                        createdAt = existingTask?.createdAt ?: System.currentTimeMillis(),
                        updatedAt = System.currentTimeMillis(),
                        syncedWithServer = true,
                        serverId = dto.id
                    )
                } ?: emptyList()

                localDataSource.insertTasks(tasks)
                Result.success(tasks.size)
            } else {
                Result.failure(Exception("API error: ${response.code()} ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Sync a single task to the remote API
     */
    suspend fun syncTaskToRemote(task: Task): Result<Task> = withContext(Dispatchers.IO) {
        try {
            val request = TodoRequest(
                todo = task.title,
                completed = task.completed,
                userId = task.userId
            )

            val response = if (task.serverId != null) {
                apiService.updateTodo(task.serverId, request)
            } else {
                apiService.addTodo(request)
            }

            if (response.isSuccessful) {
                val dto = response.body()!!
                val syncedTask = task.copy(
                    serverId = dto.id,
                    syncedWithServer = true,
                    updatedAt = System.currentTimeMillis()
                )
                localDataSource.updateTask(syncedTask)
                Result.success(syncedTask)
            } else {
                Result.failure(Exception("API error: ${response.code()} ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Sync all unsynced tasks to remote
     */
    suspend fun syncUnsyncedTasks(): Result<Int> = withContext(Dispatchers.IO) {
        try {
            val unsyncedTasks = localDataSource.getUnsyncedTasks()
            var syncedCount = 0

            for (task in unsyncedTasks) {
                val result = syncTaskToRemote(task)
                if (result.isSuccess) {
                    syncedCount++
                }
            }

            Result.success(syncedCount)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Delete task from remote API
     */
    suspend fun deleteTaskFromRemote(task: Task): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            if (task.serverId != null) {
                val response = apiService.deleteTodo(task.serverId)
                if (response.isSuccessful) {
                    Result.success(Unit)
                } else {
                    Result.failure(Exception("API error: ${response.code()} ${response.message()}"))
                }
            } else {
                Result.success(Unit) // Task was never synced, nothing to delete remotely
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
