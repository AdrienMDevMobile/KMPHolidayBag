package m.adrien.kmpholiday.view.holidays

import m.adrien.kmpholiday.domain.HolidayBagReminderPreview
import m.adrien.kmpholiday.view.shared.theme.toPalette

fun HolidayBagReminderPreview.toUi(): HolidayBagReminderPreviewUiState {
    return HolidayBagReminderPreviewUiState(
        name = this.name,
        id = this.id,
        palette = category.toPalette(),
    )
}
