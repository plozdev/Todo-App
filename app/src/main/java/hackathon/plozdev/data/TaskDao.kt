package hackathon.plozdev.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import java.util.Date

@Dao
interface TaskDao {
    @Insert
    suspend fun insertTask(task: Task): Long

    @Update
    suspend fun updateTask(task: Task)

    @Delete
    suspend fun deleteTask(task: Task)

    @Query("SELECT * FROM tasks ORDER BY deadline DESC")
     fun getAllTasks(): Flow<List<Task>>

    @Query("SELECT * FROM tasks WHERE id = :id LIMIT 1")
     fun getTaskById(id: Int): Flow<Task?>

    @Query("SELECT * FROM tasks WHERE is_completed = 1 ORDER BY deadline DESC")
    fun getCompletedTasks(): Flow<List<Task>>

    @Query("SELECT * FROM tasks WHERE is_completed = 0 ORDER BY deadline DESC")
    fun getUncompletedTasks(): Flow<List<Task>>

    @Query("SELECT * FROM tasks WHERE deadline = :date")
    fun getTasksByDate(date: Date): Flow<List<Task>>

    @Query("SELECT * FROM tasks WHERE category =  :category")
    fun getTaskCountByCategory(category: String): Flow<List<Task>>

}