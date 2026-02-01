package hackathon.plozdev.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    var title: String,
    var description: String?,
    var deadline: Date?,
    var category: String,
    @ColumnInfo("is_important") var isImportant: Boolean,
    @ColumnInfo("is_completed") var isCompleted: Boolean,
    val created: Long = System.currentTimeMillis()
)
