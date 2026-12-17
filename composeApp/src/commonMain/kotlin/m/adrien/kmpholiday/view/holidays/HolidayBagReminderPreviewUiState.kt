package m.adrien.kmpholiday.view.holidays

import m.adrien.kmpholiday.view.shared.theme.HolidayPalette

data class HolidayBagReminderPreviewUiState(
    val name: String,
    val id: String,
    val palette: HolidayPalette = HolidayPalette.Other,
)
