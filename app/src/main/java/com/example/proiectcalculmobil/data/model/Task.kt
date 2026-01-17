package com.example.proiectcalculmobil.data.model

/**
 * Task data class representing a ToDo item
 * Used for local JSON storage and UI display
 */
data class Task(
    val id: Long = 0,
    val title: String,
    val description: String = "",
    val completed: Boolean = false,
    val deadline: Long? = null, // Timestamp in milliseconds
    val userId: Int = 1,
    val priority: Priority = Priority.MEDIUM,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val syncedWithServer: Boolean = false,
    val serverId: Int? = null // ID from the remote API
)

enum class Priority {
    LOW,
    MEDIUM,
    HIGH
}

/**
 * Extension function to check if a task is overdue
 */
fun Task.isOverdue(): Boolean {
    val deadline = this.deadline ?: return false
    return !completed && deadline < System.currentTimeMillis()
}

/**
 * Extension function to check if deadline is approaching (within 24 hours)
 */
fun Task.isDeadlineApproaching(): Boolean {
    val deadline = this.deadline ?: return false
    val now = System.currentTimeMillis()
    val twentyFourHours = 24 * 60 * 60 * 1000L
    return !completed && deadline > now && deadline - now <= twentyFourHours
}
