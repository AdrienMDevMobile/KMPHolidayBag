package m.adrien.kmpholiday.data

import m.adrien.kmpholiday.domain.HolidayCategory

data class HolidayReminderFrameworkData(
    val name: String,
    val id: String,
    val duration: Int = 0, // Default duration
    val items: List<ItemInBagData>,
    val category: HolidayCategory = HolidayCategory.Other,
)
