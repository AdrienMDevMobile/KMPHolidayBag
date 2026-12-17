package m.adrien.kmpholiday.view.holidays

import androidx.compose.ui.graphics.Color
import m.adrien.kmpholiday.view.shared.scene.OnWood

data class HolidayBagReminderPreviewUiState(
    val name: String,
    val id: String,
    val palette: HolidayPalette = HolidayPalette.Other,
)

private val DarkOnScene = Color(0xFF1F1F1F)

/**
 * Look of a trip: emoji, the two colours of its card border / list panel, and the text colour drawn
 * directly on its background scene.
 */
data class HolidayPalette(val emoji: String, val light: Color, val main: Color, val onScene: Color) {
    companion object {
        val Beach = HolidayPalette("🏖", Color(0xFFFFF1D6), Color(0xFF2EC4B6), DarkOnScene)
        val Ski = HolidayPalette("⛷", Color(0xFFEAF4FF), Color(0xFF5DA9E9), DarkOnScene)
        val Dance = HolidayPalette("💃", Color(0xFFFFE3F1), Color(0xFFE0479E), OnWood)
        val Other = HolidayPalette("🧳", Color(0xFFFFE8C2), Color(0xFFE8A33D), OnWood)
    }
}
