package m.adrien.kmpholiday.view.holidayBag

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import m.adrien.kmpholiday.domain.HolidayBagReminder
import m.adrien.kmpholiday.domain.HolidayBagReminderId
import m.adrien.kmpholiday.domain.ItemInBag
import m.adrien.kmpholiday.domain.ItemInBagId
import m.adrien.kmpholiday.domain.Settings
import m.adrien.kmpholiday.domain.repository.HolidayBagReminderRepository
import m.adrien.kmpholiday.domain.repository.SettingsRepository
import kotlin.time.Duration.Companion.milliseconds

class FakeHolidayBagReminderRepository(initial: HolidayBagReminder) : HolidayBagReminderRepository {
    val state = MutableStateFlow(initial)

    // Order in which check writes were applied, as (itemId, checked).
    val appliedChecks = mutableListOf<Pair<ItemInBagId, Boolean>>()
    val deletedItems = mutableListOf<ItemInBagId>()

    // Lets a test make some writes slower than others to expose ordering races.
    var checkDelayMs: (checked: Boolean) -> Long = { 0L }

    override fun get(id: HolidayBagReminderId): Flow<HolidayBagReminder> = state

    override suspend fun checkItemInBag(
        holidayId: HolidayBagReminderId,
        itemId: ItemInBagId,
        checked: Boolean
    ): Boolean {
        delay(checkDelayMs(checked).milliseconds)
        appliedChecks += itemId to checked
        updateItem(itemId) { it.copy(checked = checked) }
        return true
    }

    override suspend fun setHolidayDuration(holidayId: HolidayBagReminderId, duration: Int): Boolean {
        state.update { it.copy(duration = duration) }
        return true
    }

    override suspend fun edit(
        holidayId: HolidayBagReminderId,
        itemId: ItemInBagId,
        newItem: ItemInBag
    ): Boolean {
        updateItem(itemId) { newItem }
        return true
    }

    override suspend fun deleteItem(holidayId: HolidayBagReminderId, itemId: ItemInBagId): Boolean {
        deletedItems += itemId
        state.update { holiday -> holiday.copy(items = holiday.items.filterNot { it.id == itemId }) }
        return true
    }

    override suspend fun resetWithNewDuration(id: HolidayBagReminderId, duration: Int): Boolean {
        state.update { holiday ->
            holiday.copy(duration = duration, items = holiday.items.map { it.copy(checked = false) })
        }
        return true
    }

    private fun updateItem(itemId: ItemInBagId, transform: (ItemInBag) -> ItemInBag) {
        state.update { holiday ->
            holiday.copy(items = holiday.items.map { if (it.id == itemId) transform(it) else it })
        }
    }
}

class FakeSettingsRepository : SettingsRepository {
    private val state = MutableStateFlow(Settings(keepScreenOn = false))

    override fun get(): Flow<Settings> = state

    override suspend fun setKeepScreenOn(value: Boolean): Boolean {
        state.value = Settings(keepScreenOn = value)
        return true
    }
}
