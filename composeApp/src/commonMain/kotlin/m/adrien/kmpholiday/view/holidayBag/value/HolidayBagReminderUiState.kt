package m.adrien.kmpholiday.view.holidayBag.value

import m.adrien.kmpholiday.view.shared.NavigationEvent
import m.adrien.kmpholiday.view.shared.theme.HolidayPalette

sealed class HolidayBagNavigationEvent: NavigationEvent() {
    data object NavigateBack : HolidayBagNavigationEvent()
}

// Separate state for navigation events
data class NavigationState(
    val events: List<HolidayBagNavigationEvent> = emptyList()
)

sealed class HolidayBagReminderUiState {
    data object Loading : HolidayBagReminderUiState()

    data class Value(
        val name: String,
        val durationDay: Int,
        val items: List<ItemInBagUiState>,
        val isEditingOn: Boolean = false,
        val isComplete: Boolean = false,
        val palette: HolidayPalette = HolidayPalette.Other,
        // False on desktop, which has no system back: a covered header would hide the only back button.
        val canListCoverHeader: Boolean = false,
    ) : HolidayBagReminderUiState() {
        // Wide layout columns, in the order of [items]. Empty in edit mode (no checked state there).
        val unpackedItems: List<ItemInBagUiState.CheckMode> =
            items.filterIsInstance<ItemInBagUiState.CheckMode>().filterNot { it.checked }
        val packedItems: List<ItemInBagUiState.CheckMode> =
            items.filterIsInstance<ItemInBagUiState.CheckMode>().filter { it.checked }
    }

    data class Error(val message: String) : HolidayBagReminderUiState()
}