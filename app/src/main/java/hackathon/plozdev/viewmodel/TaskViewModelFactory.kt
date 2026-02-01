package hackathon.plozdev.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import hackathon.plozdev.data.TaskDao

class TaskViewModelFactory(private val taskDao: TaskDao) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        // Kiểm tra nếu modelClass là TaskViewModel
        if (modelClass.isAssignableFrom(TaskViewModel::class.java)) {
            // Nếu đúng, tạo một instance mới của TaskViewModel
            // và truyền TaskDao vào constructor
            @Suppress("UNCHECKED_CAST")
            return TaskViewModel(taskDao) as T
        }
        // Nếu không phải là TaskViewModel, ném ra ngoại lệ
        throw IllegalArgumentException("Unknown ViewModel class")
    }

}