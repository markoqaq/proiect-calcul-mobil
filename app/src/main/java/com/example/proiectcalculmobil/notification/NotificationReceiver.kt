package com.example.proiectcalculmobil.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.proiectcalculmobil.TodoApplication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * BroadcastReceiver for handling scheduled notifications
 */
class NotificationReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val taskId = intent.getLongExtra("task_id", -1)
        val taskTitle = intent.getStringExtra("task_title") ?: "Task"
        val notificationType = intent.getStringExtra("notification_type") ?: "deadline"

        if (taskId != -1L) {
            val application = context.applicationContext as TodoApplication

            CoroutineScope(Dispatchers.IO).launch {
                val task = application.taskRepository.getTaskById(taskId)
                task?.let {
                    if (!it.completed) {
                        when (notificationType) {
                            "deadline" -> NotificationHelper.showDeadlineNotification(context, it)
                            "overdue" -> NotificationHelper.showOverdueNotification(context, it)
                        }
                    }
                }
            }
        }
    }
}
