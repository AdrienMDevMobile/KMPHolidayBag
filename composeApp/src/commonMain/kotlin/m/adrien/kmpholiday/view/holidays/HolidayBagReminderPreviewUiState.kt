package m.adrien.kmpholiday.view.holidays

import androidx.compose.ui.graphics.Color

data class HolidayBagReminderPreviewUiState(
    val name: String,
    val id: String,
    val palette: HolidayPalette = HolidayPalette.Other,
)

/** Look of a trip card: emoji plus the two colours of its gradient border. */
data class HolidayPalette(val emoji: String, val light: Color, val main: Color) {
    companion object {
        val Beach = HolidayPalette("🏖", Color(0xFFFFF1D6), Color(0xFF2EC4B6))
        val Ski = HolidayPalette("⛷", Color(0xFFEAF4FF), Color(0xFF5DA9E9))
        val Dance = HolidayPalette("💃", Color(0xFFFFE3F1), Color(0xFFE0479E))
        val Other = HolidayPalette("🧳", Color(0xFFFFE8C2), Color(0xFFE8A33D))
    }
}
