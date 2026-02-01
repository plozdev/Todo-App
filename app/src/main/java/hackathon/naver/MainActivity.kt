package hackathon.naver

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.*
import androidx.compose.ui.Modifier
import hackathon.naver.navigation.TabView
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import hackathon.naver.data.TaskDatabase
import hackathon.naver.navigation.TabBarItem
import hackathon.naver.repository.LanguagePreference
import hackathon.naver.ui.screens.AnalyticsScreen
import hackathon.naver.ui.screens.CalendarScreen
import hackathon.naver.ui.screens.MainScreen
import hackathon.naver.ui.screens.SettingsScreen
import hackathon.naver.ui.theme.TemplateandroidTheme
import hackathon.naver.viewmodel.TaskViewModel
import hackathon.naver.viewmodel.TaskViewModelFactory
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat

@OptIn(ExperimentalMaterial3Api::class)
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // Initialize database and repository
        val database = TaskDatabase.getDatabase(this)
        val viewModel: TaskViewModel by viewModels {
            TaskViewModelFactory(database.taskDao())
        }
        // Apply saved language (per-app language)
        LanguagePreference(this).getLanguage()?.let { code ->
            val locales = LocaleListCompat.forLanguageTags(code)
            AppCompatDelegate.setApplicationLocales(locales)
        }

        setContent {
            TemplateandroidTheme {
                val tabItem = listOf(
                    TabBarItem("Home", Icons.Filled.Home, Icons.Outlined.Home),
                    TabBarItem("Calendar", Icons.Filled.DateRange, Icons.Outlined.DateRange),
                    TabBarItem("Analytics", Icons.Filled.Search, Icons.Outlined.Search),
                    TabBarItem("Settings", Icons.Filled.Settings, Icons.Outlined.Settings)
                )
                val navController = rememberNavController()
                Scaffold (
                    bottomBar = { TabView(tabItems = tabItem, navController = navController) },
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = "Home",
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable("Home") { MainScreen(taskViewModel = viewModel) }
                        composable("Calendar") { CalendarScreen(taskViewModel = viewModel) }
                        composable("Analytics") { AnalyticsScreen(taskViewModel = viewModel) }
                        composable("Settings") { SettingsScreen() }
                    }
                }
            }
        }
    }
}
