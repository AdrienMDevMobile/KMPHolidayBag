package m.adrien.kmpholiday.view.holidays

import m.adrien.kmpholiday.domain.HolidayBagReminderPreview
import m.adrien.kmpholiday.domain.HolidayCategory

fun HolidayBagReminderPreview.toUi(): HolidayBagReminderPreviewUiState {
    return HolidayBagReminderPreviewUiState(
        name = this.name,
        id = this.id,
        palette = category.toPalette(),
    )
}

fun HolidayCategory.toPalette(): HolidayPalette = when (this) {
    HolidayCategory.Beach -> HolidayPalette.Beach
    HolidayCategory.Ski -> HolidayPalette.Ski
    HolidayCategory.Dance -> HolidayPalette.Dance
    HolidayCategory.Other -> HolidayPalette.Other
}
