package hackathon.plozdev.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import hackathon.plozdev.repository.LanguagePreference
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen() {
	val context = LocalContext.current
	// initialize based on current permission (true if pre-Tiramisu or granted)
	var notificationsEnabled by remember {
		mutableStateOf(
			if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) true else
			ContextCompat.checkSelfPermission(
				context,
				Manifest.permission.POST_NOTIFICATIONS
			) == android.content.pm.PackageManager.PERMISSION_GRANTED
		)
	}
	val languagePref = remember { LanguagePreference(context) }
	var language by remember { mutableStateOf(
		when (languagePref.getLanguage()) {
			"vi" -> "Vietnamese"
			"en" -> "English"
			else -> "English"
		}
	) }

	val notificationPermissionLauncher = rememberLauncherForActivityResult(
		contract = ActivityResultContracts.RequestPermission(),
		onResult = { granted ->
			// reflect in UI
			notificationsEnabled = granted || Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU
		}
	)

	Column(
		modifier = Modifier
			.fillMaxSize()
			.padding(16.dp),
		verticalArrangement = Arrangement.spacedBy(16.dp)
	) {
		// Profile header
		ElevatedCard(modifier = Modifier.fillMaxWidth()) {
			Row(
				modifier = Modifier.padding(16.dp),
				verticalAlignment = Alignment.CenterVertically
			) {
				// Placeholder avatar
				Surface(
					modifier = Modifier.size(64.dp).clip(CircleShape),
					color = MaterialTheme.colorScheme.primaryContainer,
					shape = CircleShape
				) {}
				Spacer(Modifier.width(12.dp))
				Column(Modifier.weight(1f)) {
					Text("Guest", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
					Text("user@example.com", color = MaterialTheme.colorScheme.onSurfaceVariant)
				}
//				TextButton(onClick = { /* navigate to profile */ }) { Text("Chỉnh sửa") }
			}
		}

		ElevatedCard(modifier = Modifier.fillMaxWidth()) {
			Column(Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
				ListItem(
					headlineContent = { Text("Notifications") },
					supportingContent = { Text("Turn notifications on/off") },
					trailingContent = {
						Switch(
							checked = notificationsEnabled,
							onCheckedChange = { enabled ->
								if (enabled) {
									if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
										// if already granted, just set true; else request
										val granted = ContextCompat.checkSelfPermission(
											context,
											Manifest.permission.POST_NOTIFICATIONS
										) == android.content.pm.PackageManager.PERMISSION_GRANTED
										if (granted) {
											notificationsEnabled = true
										} else {
											notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
										}
									} else {
										notificationsEnabled = true
									}
								} else {
									notificationsEnabled = false
								}
							}
						)
					})


				Divider()
				var expanded by remember { mutableStateOf(false) }
				ListItem(
					headlineContent = { Text("Language") },
					supportingContent = { Text(language) },
					trailingContent = {
						Box {
							TextButton(onClick = { expanded = true }) {
								Text(language)
							}
							DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
								listOf("English" to "en", "Vietnamese" to "vi").forEach { (label, tag) ->
									DropdownMenuItem(text = { Text(label) }, onClick = {
										language = label
										expanded = false
										// Save and apply per-app language immediately
										languagePref.saveLanguage(tag)
										val locales = LocaleListCompat.forLanguageTags(tag)
										AppCompatDelegate.setApplicationLocales(locales)
									})
								}
							}
						}
					}
				)

			}

		ElevatedCard(modifier = Modifier.fillMaxWidth()) {
			ListItem(
				headlineContent = { Text("Log out", color = MaterialTheme.colorScheme.error) },
				leadingContent = {
					Icon(Icons.Default.ExitToApp, contentDescription = null, tint = MaterialTheme.colorScheme.error)
				},
				modifier = Modifier.padding(horizontal = 8.dp),
				supportingContent = { Text("Thoát khỏi tài khoản hiện tại") }
			)
		}
	}
	}
}

