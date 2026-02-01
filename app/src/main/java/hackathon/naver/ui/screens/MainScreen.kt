package hackathon.naver.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import hackathon.naver.ui.TaskItem
import hackathon.naver.viewmodel.TaskViewModel
import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.border
import androidx.core.content.ContextCompat
import androidx.core.content.PermissionChecker

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    taskViewModel: TaskViewModel? = null,
) {

    // For preview, use mock data when viewModel is null
    val allTasks by taskViewModel?.getAllTasks()?.collectAsState(initial = emptyList()) ?: remember { mutableStateOf(emptyList()) }
    var showSearchTitle by remember { mutableStateOf(false) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    val isLoading = taskViewModel?.isLoading?.collectAsState()?.value ?: false
    val context = LocalContext.current
    // State để quản lý việc hiển thị bottom sheet
    val sheetState = rememberModalBottomSheetState()
    var showBottomSheet by remember { mutableStateOf(false) }
    // Track which task is being edited (null = add new)
    var editingTaskId by remember { mutableStateOf<Int?>(null) }
    var pendingOpenAdd by remember { mutableStateOf(false) }
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { granted ->
            if (granted && pendingOpenAdd) {
                editingTaskId = null
                taskViewModel?.loadTask(null)
                showBottomSheet = true
            }
            pendingOpenAdd = false
        }
    )

    Scaffold(
        topBar = {
            if (showSearchTitle) {
                TopAppBar(
                    title = {
                        TextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Searching...") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                            trailingIcon = {
                                IconButton(onClick = {
                                    searchQuery = ""
                                    showSearchTitle = false
                                }) { Icon(Icons.Default.Close, contentDescription = "Đóng tìm kiếm") }
                            }
                        )
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
                )
            } else {
                TopAppBar(
                    title = { Text("Inbox", fontWeight = FontWeight.Bold) },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    actions = {
                        IconButton(onClick = { showSearchTitle = true }) {
                            Icon(Icons.Default.Search, contentDescription = "Search")
                        }
                    }
                )
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    // Ask notification permission before proceeding
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        val granted = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.POST_NOTIFICATIONS
                        ) == android.content.pm.PackageManager.PERMISSION_GRANTED
                        if (!granted) {
                            pendingOpenAdd = true
                            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            return@FloatingActionButton
                        }
                    }
                    editingTaskId = null
                    taskViewModel?.loadTask(null)
                    showBottomSheet = true
                },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Thêm task")
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            val filteredTasks = remember(searchQuery, allTasks) {
                val q = searchQuery.trim()
                if (q.isEmpty()) allTasks
                else allTasks.filter { t ->
                    t.title.contains(q, ignoreCase = true) || (t.description?.contains(q, ignoreCase = true) == true)
                }
            }

            when {
                isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
                allTasks.isEmpty() && searchQuery.isBlank() -> {
                    InboxEmptyState(onAddTaskClick = {
                        editingTaskId = null
                        taskViewModel?.loadTask(null)
                        showBottomSheet = true
                    })
                }
                else -> {
                    // Filtered & sorted list
                    val sortedTasks = filteredTasks.sortedBy { it.deadline }
                    if (sortedTasks.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("No result for \"$searchQuery\"")
                        }
                    } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {

                        items(sortedTasks, key = { it.id }) { task ->

                                TaskItem(
                                    task = task,
                                    onTaskClick = {
                                        editingTaskId = task.id
                                        taskViewModel?.loadTask(task.id)
                                        // open bottom sheet for editing
                                        showBottomSheet = true
                                    },
                                    onTaskImportant = { taskViewModel?.markTaskAsImportant(task, !task.isImportant) },
                                    onTaskCompleted = { taskViewModel?.markTaskAsCompleted(task, !task.isCompleted) }

                                )
                        }
                    }
                    }
                }
            }
        }
    }


    if (showBottomSheet) {
        ModalBottomSheet(
            onDismissRequest = {
                showBottomSheet = false
                editingTaskId = null
            },
            sheetState = sheetState
        ) {
            AddEditTaskScreen(
                taskViewModel = taskViewModel,
                taskId = editingTaskId,
                onNavigateBack = {
                    showBottomSheet = false
                    editingTaskId = null
                }
            )
        }
    }//end show bottom sheet
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InboxEmptyState(onAddTaskClick : () -> Unit = {}) {
    // State để quản lý việc hiển thị bottom sheet
    val sheetState = rememberModalBottomSheetState()
    var showBottomSheet by remember { mutableStateOf(false) }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Simple illustration
            Text(
                "🍃",
                fontSize = 64.sp,
                modifier = Modifier.padding(bottom = 24.dp)
            )
            
            Text(
                text = "Your peace of mind is priceless",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            
            Text(
                text = "Well done! All your tasks are organized in the right place.",
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 32.dp)
            )
            
            Button(
                onClick = onAddTaskClick,
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Add task")
            }
        }
    }
}


