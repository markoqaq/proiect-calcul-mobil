package com.example.proiectcalculmobil.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.proiectcalculmobil.TodoApplication
import com.example.proiectcalculmobil.data.model.Priority
import com.example.proiectcalculmobil.data.model.Task
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Filter options for task list
 */
enum class TaskFilter {
    ALL, PENDING, COMPLETED
}

/**
 * UI State for Task list screen
 */
data class TaskListUiState(
    val isLoading: Boolean = false,
    val isSyncing: Boolean = false,
    val error: String? = null,
    val syncMessage: String? = null,
    val currentFilter: TaskFilter = TaskFilter.ALL,
    val selectedTask: Task? = null
)

/**
 * ViewModel for Task management
 */
class TaskViewModel(application: Application) : AndroidViewModel(application) {

    private val taskRepository = (application as TodoApplication).taskRepository

    private val _uiState = MutableStateFlow(TaskListUiState())
    val uiState: StateFlow<TaskListUiState> = _uiState.asStateFlow()

    // Task list flows
    val allTasks = taskRepository.getAllTasks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val pendingTasks = taskRepository.getPendingTasks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val completedTasks = taskRepository.getCompletedTasks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val pendingCount = taskRepository.getPendingTasksCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val completedCount = taskRepository.getCompletedTasksCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    /**
     * Set the current filter
     */
    fun setFilter(filter: TaskFilter) {
        _uiState.value = _uiState.value.copy(currentFilter = filter)
    }

    /**
     * Add a new task
     */
    fun addTask(
        title: String,
        description: String = "",
        deadline: Long? = null,
        priority: Priority = Priority.MEDIUM
    ) {
        viewModelScope.launch {
            val task = Task(
                title = title,
                description = description,
                deadline = deadline,
                priority = priority
            )
            taskRepository.insertTask(task)
        }
    }

    /**
     * Update an existing task
     */
    fun updateTask(task: Task) {
        viewModelScope.launch {
            taskRepository.updateTask(task)
        }
    }

    /**
     * Delete a task
     */
    fun deleteTask(task: Task) {
        viewModelScope.launch {
            // Try to delete from remote first
            taskRepository.deleteTaskFromRemote(task)
            // Then delete locally
            taskRepository.deleteTask(task)
        }
    }

    /**
     * Toggle task completion status
     */
    fun toggleTaskCompletion(task: Task) {
        viewModelScope.launch {
            taskRepository.toggleTaskCompletion(task)
        }
    }

    /**
     * Sync tasks with remote API
     */
    fun syncTasks() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSyncing = true, syncMessage = null)

            // First upload local changes
            val uploadResult = taskRepository.syncUnsyncedTasks()

            // Then download from remote
            val downloadResult = taskRepository.syncFromRemote()

            val message = when {
                downloadResult.isSuccess && uploadResult.isSuccess -> {
                    val downloaded = downloadResult.getOrDefault(0)
                    val uploaded = uploadResult.getOrDefault(0)
                    "Synced: $uploaded uploaded, $downloaded downloaded"
                }
                downloadResult.isSuccess -> "Downloaded ${downloadResult.getOrDefault(0)} tasks"
                uploadResult.isSuccess -> "Uploaded ${uploadResult.getOrDefault(0)} tasks"
                else -> "Sync failed: ${downloadResult.exceptionOrNull()?.message}"
            }

            _uiState.value = _uiState.value.copy(
                isSyncing = false,
                syncMessage = message
            )
        }
    }

    /**
     * Select a task for editing
     */
    fun selectTask(task: Task?) {
        _uiState.value = _uiState.value.copy(selectedTask = task)
    }

    /**
     * Get a task by ID
     */
    suspend fun getTaskById(taskId: Long): Task? {
        return taskRepository.getTaskById(taskId)
    }

    /**
     * Clear error message
     */
    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    /**
     * Clear sync message
     */
    fun clearSyncMessage() {
        _uiState.value = _uiState.value.copy(syncMessage = null)
    }
}
