package com.example.proiectcalculmobil.worker

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.proiectcalculmobil.TodoApplication
import com.example.proiectcalculmobil.data.model.isDeadlineApproaching
import com.example.proiectcalculmobil.data.model.isOverdue
import com.example.proiectcalculmobil.notification.NotificationHelper

/**
 * WorkManager worker for checking task deadlines and showing notifications
 * Runs periodically in the background
 */
class DeadlineCheckWorker(
    context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    companion object {
        private const val TAG = "DeadlineCheckWorker"
    }

    override suspend fun doWork(): Result {
        Log.d(TAG, "Checking deadlines...")

        val application = applicationContext as TodoApplication
        val taskRepository = application.taskRepository

        return try {
            val tasksWithDeadlines = taskRepository.getTasksWithUpcomingDeadlines()

            for (task in tasksWithDeadlines) {
                when {
                    task.isOverdue() -> {
                        Log.d(TAG, "Task ${task.id} is overdue: ${task.title}")
                        NotificationHelper.showOverdueNotification(applicationContext, task)
                    }
                    task.isDeadlineApproaching() -> {
                        Log.d(TAG, "Task ${task.id} deadline approaching: ${task.title}")
                        NotificationHelper.showDeadlineNotification(applicationContext, task)
                    }
                }
            }

            Log.d(TAG, "Deadline check completed")
            Result.success()
        } catch (e: Exception) {
            Log.e(TAG, "Deadline check failed: ${e.message}")
            Result.retry()
        }
    }
}
