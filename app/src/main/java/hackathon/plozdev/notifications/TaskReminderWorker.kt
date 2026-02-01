package hackathon.plozdev.notifications

import android.content.Context
import androidx.work.Worker
import androidx.work.WorkerParameters
import androidx.work.Data

class TaskReminderWorker(appContext: Context, workerParams: WorkerParameters) : Worker(appContext, workerParams) {
	override fun doWork(): Result {
		val taskId = inputData.getInt(KEY_TASK_ID, 0)
		val title = inputData.getString(KEY_TITLE) ?: "Task Reminder"
		val message = inputData.getString(KEY_MESSAGE) ?: "Đừng quên hoàn thành task của bạn"
		TaskNotificationManager.showReminder(applicationContext, taskId, title, message)
		return Result.success()
	}

	companion object {
		const val KEY_TASK_ID = "task_id"
		const val KEY_TITLE = "title"
		const val KEY_MESSAGE = "message"

		fun data(taskId: Int, title: String, message: String): Data =
			Data.Builder()
				.putInt(KEY_TASK_ID, taskId)
				.putString(KEY_TITLE, title)
				.putString(KEY_MESSAGE, message)
				.build()
	}
}