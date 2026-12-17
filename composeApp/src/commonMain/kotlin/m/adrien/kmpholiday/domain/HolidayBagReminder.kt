package m.adrien.kmpholiday.domain

data class HolidayBagReminder(
    val id: HolidayBagReminderId,
    val name: String,
    val duration: Int,
    val items: List<ItemInBag>,
    val category: HolidayCategory = HolidayCategory.Other,
)

data class HolidayBagReminderPreview(
    val id: HolidayBagReminderId,
    val name: String,
    val category: HolidayCategory = HolidayCategory.Other,
)

typealias HolidayBagReminderId = String
