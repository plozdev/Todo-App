package hackathon.plozdev.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import hackathon.plozdev.viewmodel.TaskViewModel

@Composable
fun AnalyticsScreen(
	taskViewModel: TaskViewModel? = null,
) {
	val tasks by (taskViewModel?.getAllTasks()?.collectAsState(initial = emptyList())
		?: androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(emptyList()) })

	val byCategory = tasks.groupBy { it.category.ifBlank { "Other" } }
	val total = byCategory.values.sumOf { it.size }
	val colors = rememberCategoryColors(byCategory.keys.size)

	Column(
		modifier = Modifier
			.fillMaxSize()
			.padding(16.dp),
		verticalArrangement = Arrangement.spacedBy(16.dp)
	) {
		Text("Category Analysis", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)

		ElevatedCard(modifier = Modifier.fillMaxWidth()) {
			Column(Modifier.padding(16.dp)) {
				Text("Pie Chart", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
				Spacer(Modifier.height(12.dp))
				PieChart(
					data = byCategory.mapValues { it.value.size.toFloat() },
					colors = colors,
					modifier = Modifier.height(220.dp).fillMaxWidth()
				)
				Spacer(Modifier.height(12.dp))
				Legend(byCategory.keys.toList(), colors)
			}
		}

		ElevatedCard(modifier = Modifier.fillMaxWidth()) {
			Column(Modifier.padding(16.dp)) {
				Text("Bar Chart", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
				Spacer(Modifier.height(12.dp))
				BarChart(
					labels = byCategory.keys.toList(),
					values = byCategory.values.map { it.size.toFloat() },
					colors = colors,
					modifier = Modifier.height(220.dp).fillMaxWidth()
				)
			}
		}
		if (total == 0) {
			Text(
				"No data yet. Add a task to see the chart.",
				color = MaterialTheme.colorScheme.onSurfaceVariant
			)
		}
	}
}

@Composable
private fun PieChart(data: Map<String, Float>, colors: List<Color>, modifier: Modifier = Modifier) {
	if (data.isEmpty()) {
		Box(modifier.fillMaxWidth().height(160.dp), contentAlignment = Alignment.Center) {
			Text("No data")
		}
		return
	}
	val total = data.values.sum()
	Canvas(modifier = modifier) {
		var startAngle = -90f
		val size = Size(size.minDimension, size.minDimension)
		val topLeft = Offset((this.size.width - size.width) / 2, (this.size.height - size.height) / 2)
		data.entries.forEachIndexed { index, entry ->
			val sweep = if (total == 0f) 0f else entry.value / total * 360f
			drawArc(
				color = colors[index % colors.size],
				startAngle = startAngle,
				sweepAngle = sweep,
				useCenter = true,
				topLeft = topLeft,
				size = size
			)
			startAngle += sweep
		}
		// Donut stroke
		drawArc(
			color = Color.White.copy(alpha = 0.6f),
			startAngle = 0f,
			sweepAngle = 360f,
			useCenter = false,
			topLeft = topLeft,
			size = size,
			style = Stroke(width = 16f)
		)
	}
}

@Composable
private fun BarChart(labels: List<String>, values: List<Float>, colors: List<Color>, modifier: Modifier = Modifier) {
	if (values.isEmpty()) {
		Box(modifier.fillMaxWidth().height(160.dp), contentAlignment = Alignment.Center) {
			Text("No data")
		}
		return
	}
	Canvas(modifier = modifier.padding(horizontal = 8.dp)) {
		val barWidth = this.size.width / (values.size * 2f)
		val maxVal = values.maxOrNull() ?: 1f
		values.forEachIndexed { index, v ->
			val left = index * 2f * barWidth + barWidth * 0.5f
			val top = this.size.height * (1f - (if (maxVal == 0f) 0f else v / maxVal))
			val height = this.size.height - top
			drawRect(
				color = colors[index % colors.size],
				topLeft = Offset(left, top),
				size = Size(barWidth, height)
			)
		}
	}
}

@Composable
private fun Legend(labels: List<String>, colors: List<Color>) {
	Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
		labels.forEachIndexed { index, label ->
			Row(verticalAlignment = Alignment.CenterVertically) {
				androidx.compose.foundation.layout.Box(
					modifier = Modifier.size(12.dp).background(colors[index % colors.size])
				)
				Spacer(Modifier.width(8.dp))
				Text(label)
			}
		}
	}
}

@Composable
private fun rememberCategoryColors(count: Int): List<Color> {
	val base = listOf(
		Color(0xFF5B8DEF), Color(0xFF34C759), Color(0xFFFF9F0A),
		Color(0xFFFF453A), Color(0xFFAC8EFA), Color(0xFF64D2FF),
		Color(0xFFFFD60A), Color(0xFFBF5AF2)
	)
	return List(count) { base[it % base.size] }
}
