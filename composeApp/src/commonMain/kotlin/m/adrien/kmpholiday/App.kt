package m.adrien.kmpholiday

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import kotlinx.serialization.Serializable
import m.adrien.kmpholiday.view.holidayBag.HolidayBagReminderScreen
import m.adrien.kmpholiday.view.holidays.HolidaysScreen
import m.adrien.kmpholiday.view.holidays.HolidaysViewModel
import m.adrien.kmpholiday.view.settings.SettingsScreen
import m.adrien.kmpholiday.view.shared.theme.AppTheme
import org.koin.compose.viewmodel.koinViewModel

@Composable
@Preview
fun App() {
    AppTheme {
        val navController = rememberNavController()

        NavHost(
            navController = navController,
            startDestination = Holidays
        ) {
            composable<Holidays> {
                val viewModel: HolidaysViewModel = koinViewModel()
                // launchSingleTop: a double tap must not open the same screen twice.
                HolidaysScreen(
                    onNavigateToHoliday = { id -> navController.navigate(Holiday(id)) { launchSingleTop = true } },
                    onNavigateToSettings = { navController.navigate(Settings) { launchSingleTop = true } },
                    viewModel = viewModel
                )
            }
            // navigateUp, not popBackStack: a double back tap must never pop the start screen (blank screen).
            composable<Holiday> {
                HolidayBagReminderScreen(
                    onNavigateBack = { navController.navigateUp() }
                )
            }
            composable<Settings> {
                SettingsScreen(
                    onNavigateBack = { navController.navigateUp() }
                )
            }
        }
    }
}

@Serializable
object Holidays

@Serializable
data class Holiday(val holidayId: String)

@Serializable
object Settings
