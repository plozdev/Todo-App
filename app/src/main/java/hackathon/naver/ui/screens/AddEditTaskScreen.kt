package hackathon.naver.ui.screens
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import hackathon.naver.data.Task
import hackathon.naver.viewmodel.TaskViewModel
import java.text.SimpleDateFormat
import java.util.*

@Preview
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditTaskScreen(
    taskViewModel: TaskViewModel? = null,
    taskId: Int? = null,
    onNavigateBack: () -> Unit = {},
    // Preview parameters
    previewTask: Task? = null
) {
    // Sử dụng từ ViewModel
    val currentTask = previewTask ?: taskViewModel?.currentTask?.collectAsState()?.value

    val context = LocalContext.current
    // Load task khi màn hình được tạo (chỉ khi không phải preview)
    if (previewTask == null) {
        LaunchedEffect(taskId) {
            taskViewModel?.loadTask(taskId)
        }
    }

    // Các State cho UI
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var enableSaving by remember { mutableStateOf(false) }
    var showAlert by remember { mutableStateOf(false) }
    var title by remember { mutableStateOf(currentTask?.title ?: "") }
    var description by remember { mutableStateOf(currentTask?.description ?: "") }
    var isImportant by remember { mutableStateOf(currentTask?.isImportant ?: false) }
    // Update local states when currentTask changes
    LaunchedEffect(currentTask) {
        currentTask?.let { task ->
            title = task.title
            description = task.description ?: ""
            isImportant = task.isImportant
        }
    }

    val dateFormat = SimpleDateFormat("EEEE, dd MMMM yyyy", Locale.getDefault())
    val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {

        Spacer(modifier = Modifier.height(16.dp))

        // Checkbox và Tiêu đề
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {

            Spacer(modifier = Modifier.width(8.dp))

            Column(modifier = Modifier.weight(1f)) {
                // TextField cho Tiêu đề
                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        taskViewModel?.updateTaskTitle(it)
                        enableSaving = true
                    },
                    label = { Text("Tiêu đề") },
                    modifier = Modifier.fillMaxWidth(),
                    textStyle = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
                )

                Spacer(modifier = Modifier.height(8.dp))

                // TextField cho Mô tả
                OutlinedTextField(
                    value = description,
                    onValueChange = {
                        description = it
                        taskViewModel?.updateTaskDescription(it)
                        enableSaving = true
                    },
                    label = { Text("Mô tả") },
                    modifier = Modifier.fillMaxWidth(),
                    textStyle = MaterialTheme.typography.bodyMedium,
                    minLines = 3,
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Các nút hành động
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Nút ngày
            ActionButton(
                icon = Icons.Default.DateRange,
                text = "Date",
                subtitle = currentTask?.deadline?.let { dateFormat.format(it) } ?: "None",
                modifier = Modifier.weight(1f),
                onClick = {
                    showDatePicker = true
                    enableSaving = true
                }
            )

            //Nút chọn giờ
            ActionButton(
                icon = Icons.Default.Schedule,
                text = "Time",
                subtitle = currentTask?.deadline?.time?.let { timeFormat.format(it) } ?: "None",
                modifier = Modifier.weight(1f),
                onClick = {
                    showTimePicker = true
                    enableSaving = true
                }
            )

            // Nút ưu tiên
            ActionButton(
                icon = Icons.Default.ThumbUp,
                text = "Priority",
                subtitle = if (currentTask?.isImportant == true) "High" else "Normal",
                modifier = Modifier.weight(1f),
                onClick = {
                    taskViewModel?.updateTaskPriority(
                        !(currentTask?.isImportant ?: false)
                    )
                    enableSaving = true
                },
                isSelected = currentTask?.isImportant ?: false
            )
        }//End row


        Spacer(modifier = Modifier.height(16.dp))

        // Ô chọn danh mục (category)
        val categories = listOf("Inbox", "Work", "Personal", "Study", "Shopping")
        var categoryExpanded by remember { mutableStateOf(false) }
        val selectedCategory = currentTask?.category ?: categories.first()
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(text = "Category", style = MaterialTheme.typography.labelLarge)
            OutlinedButton(onClick = { categoryExpanded = true }, modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(selectedCategory)
                    Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                }
            }
            DropdownMenu(expanded = categoryExpanded, onDismissRequest = { categoryExpanded = false }) {
                categories.forEach { cat ->
                    DropdownMenuItem(
                        text = { Text(cat) },
                        onClick = {
                            taskViewModel?.updateTaskCategory(cat)
                            enableSaving = true
                            categoryExpanded = false
                        }
                    )
                }
            }
        }

        // Nút lưu và xóa (đặt riêng để không phá layout hàng action)
        Spacer(Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = {
                    taskViewModel?.saveTask()
                    Toast.makeText(context, "Task saved", Toast.LENGTH_SHORT).show()
                    enableSaving = false
                    onNavigateBack()
                },
                modifier = Modifier.weight(1f),
                enabled = !currentTask?.title.isNullOrBlank() && enableSaving // Vô hiệu hóa nút nếu tiêu đề trống
            ) {
                Text(if (taskId == null) "Add" else "Save")
            }

            if (taskId != null && currentTask != null) {
                IconButton(onClick = {
                    // Show delete confirmation dialog
                    showAlert = true
                }) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Xóa công việc",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }//end row

        // Delete confirmation dialog
        if (showAlert && taskId != null && currentTask != null) {
            DeleteTaskAlert(
                onDismissRequest = { showAlert = false },
                onConfirmation = {
                    // Close the sheet first to avoid UI collecting null row
                    onNavigateBack()
                    taskViewModel?.deleteTask(currentTask)
                    Toast.makeText(context, "Task deleted", Toast.LENGTH_SHORT).show()
                    showAlert = false
                },
                dialogTitle = "Delete task?",
                dialogText = "This action cannot be undone.",
                icon = Icons.Default.Delete
            )
        }

        // Date Picker Dialog
        if (showDatePicker) {
            val datePickerState = rememberDatePickerState()
            val confirmEnabled = remember { derivedStateOf { datePickerState.selectedDateMillis != null } }

            DatePickerDialog(
                onDismissRequest = { showDatePicker = false },
                confirmButton = {
                    TextButton(
                        onClick = {
                            showDatePicker = false
                            if (datePickerState.selectedDateMillis != null) {
                                taskViewModel?.updateTaskDeadline(Date(datePickerState.selectedDateMillis!!))
                            }

                        },
                        enabled = confirmEnabled.value
                    ) { Text(text = "Save") }
                }) { DatePicker(state = datePickerState) }
        }//end show date picker

        if (showTimePicker) {
            // Initialize time from current deadline if available, else now
            val baseDate = currentTask?.deadline ?: Date()
            val baseCal = remember(baseDate) { Calendar.getInstance().apply { time = baseDate } }
            val timePickerState = rememberTimePickerState(
                initialHour = baseCal.get(Calendar.HOUR_OF_DAY),
                initialMinute = baseCal.get(Calendar.MINUTE),
                is24Hour = true,
            )

            TimePickerDialog(
                onDismiss = { showTimePicker = false },
                onConfirm = {
                    showTimePicker = false
                    // Merge picked time into the existing date (or today if no date yet)
                    val cal = Calendar.getInstance().apply { time = currentTask?.deadline ?: Date() }
                    cal.set(Calendar.HOUR_OF_DAY, timePickerState.hour)
                    cal.set(Calendar.MINUTE, timePickerState.minute)
                    cal.set(Calendar.SECOND, 0)
                    cal.set(Calendar.MILLISECOND, 0)
                    taskViewModel?.updateTaskDeadline(cal.time)
                }
            ) {
                TimePicker(state = timePickerState)
            }
        }//end show time picker
    }
}

//Action buttons in AddEditTaskScreen
@Composable
fun ActionButton(
    icon: ImageVector,
    text: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    isSelected: Boolean = false,
    onClick: () -> Unit
) {
    OutlinedCard(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.outlinedCardColors(
            containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer
            else MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
            )
            if (text.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Medium
                )
            }
            if (subtitle.isNotBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}


@Composable
fun TimePickerDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    content: @Composable () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        dismissButton = {
            TextButton(onClick = { onDismiss() }) {
                Text("Dismiss")
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm() }) {
                Text("OK")
            }
        },
        text = { content() }
    )
}

@Composable
fun DeleteTaskAlert(
    onDismissRequest: () -> Unit,
    onConfirmation: () -> Unit,
    dialogTitle: String,
    dialogText: String,
    icon: ImageVector,
) {
    AlertDialog(
        icon = {
            Icon(icon, contentDescription = "Example Icon")
        },
        title = {
            Text(text = dialogTitle)
        },
        text = {
            Text(text = dialogText)
        },
        onDismissRequest = {
            onDismissRequest()
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onConfirmation()
                }
            ) {
                Text("Confirm")
            }
        },
        dismissButton = {
            TextButton(
                onClick = {
                    onDismissRequest()
                }
            ) {
                Text("Dismiss")
            }
        }
    )
}