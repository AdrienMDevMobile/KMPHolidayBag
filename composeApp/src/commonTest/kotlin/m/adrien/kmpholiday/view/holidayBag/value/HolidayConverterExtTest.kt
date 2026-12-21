package m.adrien.kmpholiday.view.holidayBag.value

import m.adrien.kmpholiday.domain.HolidayBagReminder
import m.adrien.kmpholiday.domain.ItemInBag
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class HolidayConverterExtTest {

    private val holiday = HolidayBagReminder(
        id = "beach",
        name = "Beach",
        duration = 3,
        items = listOf(
            item("hat", checked = true),
            item("swimsuit", checked = false),
            item("towel", checked = true),
            item("socks", checked = false),
        )
    )

    @Test
    fun toPack_and_packed_split_checked_items_and_keep_the_original_order() {
        val value = assertIs<HolidayBagReminderUiState.Value>(holiday.toUiState(isEditingOn = false))

        assertEquals(listOf("swimsuit", "socks"), value.unpackedItems.map { it.id })
        assertEquals(listOf("hat", "towel"), value.packedItems.map { it.id })
    }

    @Test
    fun toPack_and_packed_are_empty_in_edit_mode() {
        val value = assertIs<HolidayBagReminderUiState.Value>(holiday.toUiState(isEditingOn = true))

        assertTrue(value.unpackedItems.isEmpty())
        assertTrue(value.packedItems.isEmpty())
    }

    @Test
    fun canListCoverHeader_is_passed_to_the_state() {
        listOf(true, false).forEach { canCover ->
            val value = assertIs<HolidayBagReminderUiState.Value>(
                holiday.toUiState(isEditingOn = false, canListCoverHeader = canCover)
            )
            assertEquals(canCover, value.canListCoverHeader)
        }
    }

    private fun item(id: String, checked: Boolean) =
        ItemInBag(name = id, id = id, checked = checked, quantity = 1, isDurationIndependant = true)
}
