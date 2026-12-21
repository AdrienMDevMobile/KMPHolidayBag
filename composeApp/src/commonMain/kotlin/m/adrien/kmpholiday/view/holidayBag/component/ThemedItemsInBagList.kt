package m.adrien.kmpholiday.view.holidayBag.component

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import m.adrien.kmpholiday.view.holidayBag.value.ItemInBagUiState
import m.adrien.kmpholiday.view.shared.theme.HolidayThemeColors

/**
 * [ItemsInBagList] colored with the trip's theme.
 * M3 Card's default container is surfaceContainerHighest (its content color is then onSurface);
 * checkboxes and steppers use primary / onPrimary.
 */
@Composable
fun ThemedItemsInBagList(
    items: List<ItemInBagUiState>,
    colors: HolidayThemeColors,
    isEditingOn: Boolean,
    onItemCheckedChange: (String, Boolean) -> Unit,
    onItemQuantityChange: (String, Int) -> Unit,
    onItemDurationIndependantChange: (String, Boolean) -> Unit,
    onItemDelete: (String) -> Unit,
    onFixedQtyInfoClick: () -> Unit,
    modifier: Modifier = Modifier,
    emptyText: String? = null,
) {
    MaterialTheme(
        colorScheme = MaterialTheme.colorScheme.copy(
            surfaceContainerHighest = colors.panel,
            onSurface = colors.onPanel,
            primary = colors.accent,
            onPrimary = colors.onAccent,
        )
    ) {
        ItemsInBagList(
            modifier = modifier,
            items = items,
            isEditingOn = isEditingOn,
            onItemCheckedChange = onItemCheckedChange,
            onItemQuantityChange = onItemQuantityChange,
            onItemDurationIndependantChange = onItemDurationIndependantChange,
            onItemDelete = onItemDelete,
            onFixedQtyInfoClick = onFixedQtyInfoClick,
            emptyText = emptyText,
        )
    }
}
