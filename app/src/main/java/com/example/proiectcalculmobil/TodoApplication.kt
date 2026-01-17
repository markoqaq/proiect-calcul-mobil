package com.example.proiectcalculmobil

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.work.*
import com.example.proiectcalculmobil.data.local.TaskLocalDataSource
import com.example.proiectcalculmobil.data.repository.AuthRepository
import com.example.proiectcalculmobil.data.repository.TaskRepository
import com.example.proiectcalculmobil.worker.DeadlineCheckWorker
import com.example.proiectcalculmobil.worker.SyncWorker
import java.util.concurrent.TimeUnit

/**
 * Application class for the ToDo app
 * Initializes local storage, repositories, and scheduled workers
 */
class TodoApplication : Application() {

    // Lazy initialization of local data source and repositories
    val taskLocalDataSource by lazy { TaskLocalDataSource(this) }
    val taskRepository by lazy { TaskRepository(taskLocalDataSource) }
    val authRepository by lazy { AuthRepository(this) }

    override fun onCreate() {
        super.onCreate()

        // Create notification channel
        createNotificationChannel()

        // Schedule background workers
        scheduleBackgroundWorkers()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                NOTIFICATION_CHANNEL_ID,
                "Task Reminders",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifications for task deadlines and reminders"
                enableVibration(true)
                enableLights(true)
            }

            val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun scheduleBackgroundWorkers() {
        val workManager = WorkManager.getInstance(this)

        // Schedule periodic sync worker (every 1 hour)
        val syncWorkRequest = PeriodicWorkRequestBuilder<SyncWorker>(
            1, TimeUnit.HOURS
        ).setConstraints(
            Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()
        ).build()

        workManager.enqueueUniquePeriodicWork(
            "sync_worker",
            ExistingPeriodicWorkPolicy.KEEP,
            syncWorkRequest
        )

        // Schedule deadline check worker (every 15 minutes)
        val deadlineWorkRequest = PeriodicWorkRequestBuilder<DeadlineCheckWorker>(
            15, TimeUnit.MINUTES
        ).build()

        workManager.enqueueUniquePeriodicWork(
            "deadline_check_worker",
            ExistingPeriodicWorkPolicy.KEEP,
            deadlineWorkRequest
        )
    }

    companion object {
        const val NOTIFICATION_CHANNEL_ID = "todo_reminders"
    }
}
