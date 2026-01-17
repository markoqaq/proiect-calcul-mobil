package com.example.proiectcalculmobil.worker

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.proiectcalculmobil.TodoApplication

/**
 * WorkManager worker for syncing tasks with the remote API
 * Runs periodically in the background
 */
class SyncWorker(
    context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    companion object {
        private const val TAG = "SyncWorker"
    }

    override suspend fun doWork(): Result {
        Log.d(TAG, "Starting sync work...")

        val application = applicationContext as TodoApplication
        val taskRepository = application.taskRepository
        val authRepository = application.authRepository

        // Check if user is logged in before syncing
        if (!authRepository.isUserLoggedIn()) {
            Log.d(TAG, "User not logged in, skipping sync")
            return Result.success()
        }

        return try {
            // First, sync unsynced local tasks to remote
            val uploadResult = taskRepository.syncUnsyncedTasks()
            uploadResult.onSuccess { count ->
                Log.d(TAG, "Uploaded $count tasks to remote")
            }.onFailure { error ->
                Log.e(TAG, "Failed to upload tasks: ${error.message}")
            }

            // Then, fetch tasks from remote
            val downloadResult = taskRepository.syncFromRemote()
            downloadResult.onSuccess { count ->
                Log.d(TAG, "Downloaded $count tasks from remote")
            }.onFailure { error ->
                Log.e(TAG, "Failed to download tasks: ${error.message}")
            }

            if (downloadResult.isSuccess || uploadResult.isSuccess) {
                Log.d(TAG, "Sync completed successfully")
                Result.success()
            } else {
                Log.w(TAG, "Sync completed with errors, will retry")
                Result.retry()
            }
        } catch (e: Exception) {
            Log.e(TAG, "Sync failed with exception: ${e.message}")
            Result.retry()
        }
    }
}
