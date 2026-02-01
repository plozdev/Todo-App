package hackathon.plozdev.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import hackathon.plozdev.data.Task
import hackathon.plozdev.viewmodel.TaskViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun CalendarScreen(
	taskViewModel: TaskViewModel? = null,
) {
	val tasks by (taskViewModel?.getAllTasks()?.collectAsState(initial = emptyList())
		?: remember { mutableStateOf(emptyList()) })

	var viewMode by remember { mutableStateOf(CalendarViewMode.Month) }
	val now = remember { Calendar.getInstance() }
	var currentMonth by remember { mutableStateOf(now.clone() as Calendar) }
	var currentWeek by remember { mutableStateOf(now.clone() as Calendar) }
	var selectedDate by remember { mutableStateOf<Date?>(null) }

	val dateFormat = remember { SimpleDateFormat("EEE, dd MMM yyyy", Locale.getDefault()) }

	Column(
		modifier = Modifier
			.fillMaxSize()
			.padding(16.dp)
			.verticalScroll(rememberScrollState())
	) {
		// Header with view toggle and month navigation
		Column(
			modifier = Modifier.fillMaxWidth(),
			horizontalAlignment = Alignment.CenterHorizontally
		) {
			SegmentedButtons(viewMode) { viewMode = it }

			Row(verticalAlignment = Alignment.CenterVertically) {
				if (viewMode == CalendarViewMode.Month) {
					IconButton(onClick = {
						// assign a NEW instance to trigger recomposition
						currentMonth = (currentMonth.clone() as Calendar).apply { add(Calendar.MONTH, -1) }
					}) { Icon(Icons.Default.ChevronLeft, contentDescription = "Prev month") }

					Text(
						text = SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(currentMonth.time),
						style = MaterialTheme.typography.titleMedium,
						fontWeight = FontWeight.Bold
					)

					IconButton(onClick = {
						currentMonth = (currentMonth.clone() as Calendar).apply { add(Calendar.MONTH, 1) }
					}) { Icon(Icons.Default.ChevronRight, contentDescription = "Next month") }
				} else {
					// Week header with range label
					IconButton(onClick = {
						currentWeek = (currentWeek.clone() as Calendar).apply { add(Calendar.WEEK_OF_YEAR, -1) }
					}) { Icon(Icons.Default.ChevronLeft, contentDescription = "Prev week") }

					val weekStart = (currentWeek.clone() as Calendar).apply {
						firstDayOfWeek = Calendar.MONDAY
						set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
					}
					val weekEnd = (weekStart.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, 6) }
					val weekLabel = buildString {
						append(SimpleDateFormat("dd MMM", Locale.getDefault()).format(weekStart.time))
						append(" - ")
						append(SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(weekEnd.time))
					}
					Text(weekLabel, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

					IconButton(onClick = {
						currentWeek = (currentWeek.clone() as Calendar).apply { add(Calendar.WEEK_OF_YEAR, 1) }
					}) { Icon(Icons.Default.ChevronRight, contentDescription = "Next week") }
				}
			}
		}

		Spacer(Modifier.height(12.dp))

		when (viewMode) {
			CalendarViewMode.Month -> MonthCalendar(
				month = currentMonth,
				tasks = tasks,
				onDayClick = { selectedDate = it }
			)
			CalendarViewMode.Week -> WeekCalendar(
				reference = currentWeek,
				tasks = tasks,
				onDayClick = { selectedDate = it }
			)
		}

		Spacer(Modifier.height(16.dp))

		val dayTasks = remember(selectedDate, tasks) {
			if (selectedDate == null) emptyList() else tasks.filter { sameDay(it.deadline, selectedDate) }
		}

		if (selectedDate != null) {
			Text(
				text = "Tasks • ${dateFormat.format(selectedDate!!)}",
				style = MaterialTheme.typography.titleMedium,
				fontWeight = FontWeight.SemiBold
			)
			Spacer(Modifier.height(8.dp))
		}

		TasksList(dayTasks)
	}
}

@Composable
private fun SegmentedButtons(current: CalendarViewMode, onChange: (CalendarViewMode) -> Unit) {
	SingleChoiceSegmentedButtonRow {
		SegmentedButton(
			selected = current == CalendarViewMode.Month,
			onClick = { onChange(CalendarViewMode.Month) },
			shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2)
		) { Text("Month") }
		SegmentedButton(
			selected = current == CalendarViewMode.Week,
			onClick = { onChange(CalendarViewMode.Week) },
			shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2)
		) { Text("Week") }
	}
}

private enum class CalendarViewMode { Month, Week }

@Composable
private fun MonthCalendar(
	month: Calendar,
	tasks: List<Task>,
	onDayClick: (Date) -> Unit,
) {
	val cal = remember(month.timeInMillis) {
		(month.clone() as Calendar).apply {
			set(Calendar.DAY_OF_MONTH, 1)
		}
	}
	val startDayOfWeek = (cal.get(Calendar.DAY_OF_WEEK) + 5) % 7 // make Monday=0
	val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
	val totalCells = ((startDayOfWeek + daysInMonth + 6) / 7) * 7

	Column(Modifier.fillMaxWidth()) {
		// Weekday headers
		Row(Modifier.fillMaxWidth()) {
			listOf("T2","T3","T4","T5","T6","T7","CN").forEach { d ->
				Text(
					text = d,
					modifier = Modifier.weight(1f),
					textAlign = TextAlign.Center,
					style = MaterialTheme.typography.labelMedium,
					color = MaterialTheme.colorScheme.onSurfaceVariant
				)
			}
		}
		Spacer(Modifier.height(8.dp))

		var day = 1
		for (row in 0 until totalCells / 7) {
			Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
				for (col in 0 until 7) {
					val cellIndex = row * 7 + col
					if (cellIndex < startDayOfWeek || day > daysInMonth) {
						Box(
							modifier = Modifier
								.weight(1f)
								.aspectRatio(1f)
						) {}
					} else {
						val date = (month.clone() as Calendar).apply {
							set(Calendar.DAY_OF_MONTH, day)
						}.time
						val hasDeadline = tasks.any { sameDay(it.deadline, date) }
						DayCell(day, hasDeadline, modifier = Modifier.weight(1f)) { onDayClick(date) }
						day++
					}
				}
			}
			Spacer(Modifier.height(8.dp))
		}
	}
}

@Composable
private fun WeekCalendar(
	reference: Calendar,
	tasks: List<Task>,
	onDayClick: (Date) -> Unit,
) {
	val weekStart = remember(reference.timeInMillis) {
		(reference.clone() as Calendar).apply {
			firstDayOfWeek = Calendar.MONDAY
			set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
		}
	}
	Column(Modifier.fillMaxWidth()) {
		Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
			for (i in 0 until 7) {
				val date = (weekStart.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, i) }.time
				val dayOfMonth = (weekStart.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, i) }
					.get(Calendar.DAY_OF_MONTH)
				val hasDeadline = tasks.any { sameDay(it.deadline, date) }
				DayCell(dayOfMonth, hasDeadline, modifier = Modifier.weight(1f)) { onDayClick(date) }
			}
		}
		Spacer(Modifier.height(12.dp))

		// List tasks grouped by day
		for (i in 0 until 7) {
			val dayDate = (weekStart.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, i) }.time
			val dayTasks = tasks.filter { sameDay(it.deadline, dayDate) }
			if (dayTasks.isNotEmpty()) {
				Text(
					text = SimpleDateFormat("EEE, dd MMM", Locale.getDefault()).format(dayDate),
					style = MaterialTheme.typography.titleSmall,
					fontWeight = FontWeight.SemiBold
				)
				Spacer(Modifier.height(4.dp))
				TasksList(dayTasks)
				Spacer(Modifier.height(8.dp))
			}
		}
	}
}

@Composable
private fun DayCell(day: Int, hasDeadline: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
	val shape = RoundedCornerShape(10.dp)
	Column(
		modifier = modifier
			.aspectRatio(1f)
			.border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape)
			.background(MaterialTheme.colorScheme.surface, shape)
			.clickable(onClick = onClick)
			.padding(6.dp),
		horizontalAlignment = Alignment.CenterHorizontally
	) {
		Text(
			text = day.toString(),
			style = MaterialTheme.typography.bodyMedium,
			fontWeight = FontWeight.Medium
		)
		Spacer(Modifier.weight(1f))
		if (hasDeadline) {
			Box(
				modifier = Modifier
					.size(8.dp)
					.background(MaterialTheme.colorScheme.primary, RoundedCornerShape(50))
			)
		} else {
			Spacer(Modifier.height(8.dp))
		}
	}
}

@Composable
private fun TasksList(tasks: List<Task>) {
	if (tasks.isEmpty()) {
		Text(
			text = "No task here",
			style = MaterialTheme.typography.bodyMedium,
			color = MaterialTheme.colorScheme.onSurfaceVariant
		)
		return
	}
	Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
		tasks.forEach { task ->
			ElevatedCard(modifier = Modifier.fillMaxWidth()) {
				Column(Modifier.padding(12.dp)) {
					Text(task.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
					task.description?.takeIf { it.isNotBlank() }?.let {
						Spacer(Modifier.height(2.dp))
						Text(
							it,
							style = MaterialTheme.typography.bodySmall,
							color = MaterialTheme.colorScheme.onSurfaceVariant,
							maxLines = 2
						)
					}
					Spacer(Modifier.height(4.dp))
					AssistChip(
						onClick = {},
						label = { Text(task.category) },
						leadingIcon = {},
						colors = AssistChipDefaults.assistChipColors(
							labelColor = MaterialTheme.colorScheme.onSurfaceVariant
						)
					)
				}
			}
		}
	}
}

private fun sameDay(d1: Date?, d2: Date?): Boolean {
	if (d1 == null || d2 == null) return false
	val c1 = Calendar.getInstance().apply { time = d1 }
	val c2 = Calendar.getInstance().apply { time = d2 }
	return c1.get(Calendar.YEAR) == c2.get(Calendar.YEAR) &&
			c1.get(Calendar.DAY_OF_YEAR) == c2.get(Calendar.DAY_OF_YEAR)
}
