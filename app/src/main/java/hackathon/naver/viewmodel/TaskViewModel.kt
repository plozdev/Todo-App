package hackathon.naver.viewmodel

import android.widget.Toast
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import hackathon.naver.data.Task
import hackathon.naver.data.TaskDao
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import java.util.Date
import java.util.concurrent.TimeUnit
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.ExistingWorkPolicy
import androidx.work.WorkRequest
import androidx.work.Data
import hackathon.naver.notifications.TaskReminderWorker

class TaskViewModel (private val taskDao: TaskDao) : ViewModel() {

    fun updateTask(task: Task) {
        viewModelScope.launch {
            taskDao.updateTask(task)
        }
    }

    fun deleteTask(task: Task) {
        viewModelScope.launch {
            taskDao.deleteTask(task)
        }
    }

    fun markTaskAsCompleted(task: Task, completed: Boolean) {
        task.isCompleted = completed
        updateTask(task)
    }

    fun markTaskAsImportant(task: Task, important: Boolean) {
        task.isImportant = important
        updateTask(task)
    }

    fun getTaskById(taskId: Int) = taskDao.getTaskById(taskId)

    fun getCompletedTasks() = taskDao.getCompletedTasks()

    fun getUncompletedTasks() = taskDao.getUncompletedTasks()

    fun getAllTasks(): Flow<List<Task>> {
        return taskDao.getAllTasks()
    }

    fun getTasksByDate(date: Date): Flow<List<Task>> {
        return taskDao.getTasksByDate(date)
    }

    fun getTaskCountByCategory(category: String): Flow<List<Task>> {
        return taskDao.getTaskCountByCategory(category)
    }

    //is loading
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading


    // ... (allTasks, insertTask, updateTask, deleteTask)

    private val _currentTask = MutableStateFlow<Task?>(null)
    val currentTask: StateFlow<Task?> = _currentTask.asStateFlow()

    fun loadTask(taskId: Int?) {
        viewModelScope.launch {
            if (taskId != null && taskId != 0) {
                // Sử dụng Flow và thu thập dữ liệu
                taskDao.getTaskById(taskId).collect { task ->
                    // When the row has been deleted or not found, emit null to avoid crashes
                    _currentTask.value = task
                }
            } else {
                _currentTask.value = Task(title = "", description = "", category = "Inbox", isImportant = false, isCompleted = false, deadline = null)
            }
        }
    }

    fun updateTaskTitle(title: String) {
        _currentTask.update { it?.copy(title = title) }
    }

    fun updateTaskDescription(description: String) {
        _currentTask.update { it?.copy(description = description) }
    }

    fun updateTaskPriority(isImportant: Boolean) {
        _currentTask.update { it?.copy(isImportant = isImportant) }
    }

    fun updateTaskDeadline(deadline: Date?) {
        _currentTask.update { it?.copy(deadline = deadline) }
    }

    fun updateTaskCategory(category: String) {
        _currentTask.update { it?.copy(category = category) }
    }

    fun saveTask() {
        viewModelScope.launch {
            val task = _currentTask.value ?: return@launch
            if (task.id == 0) {
                val newId = taskDao.insertTask(task).toInt()
                // Update current task with generated ID so scheduling uses a stable id
                _currentTask.value = task.copy(id = newId)
            } else {
                taskDao.updateTask(task)
            }
            val savedTask = _currentTask.value ?: task

            // Schedule reminders if deadline is set
            savedTask.deadline?.let { deadline ->
                scheduleReminders(deadline, savedTask)
            }

            _currentTask.value = null // Reset state sau khi lưu
        }
    }

    private fun scheduleReminders(deadline: Date, task: Task) {
        val now = System.currentTimeMillis()
        val deltas = listOf(2L to TimeUnit.HOURS, 1L to TimeUnit.HOURS, 30L to TimeUnit.MINUTES, 15L to TimeUnit.MINUTES)
        val wm = WorkManager.getInstance()
        deltas.forEach { (amount, unit) ->
            val triggerAt = deadline.time - unit.toMillis(amount)
            val delayMs = triggerAt - now
            if (delayMs > 0) {
                val data = TaskReminderWorker.data(
                    taskId = task.id,
                    title = "Sắp đến hạn: ${task.title}",
                    message = "Còn ${amount} ${if (unit == TimeUnit.HOURS) "giờ" else "phút"} để hoàn thành"
                )
                val request = OneTimeWorkRequestBuilder<TaskReminderWorker>()
                    .setInputData(data)
                    .setInitialDelay(delayMs, TimeUnit.MILLISECONDS)
                    .build()
                wm.enqueue(request)
            }
        }
    }
}