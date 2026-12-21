package m.adrien.kmpholiday.view.holidayBag.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kmpholiday.composeapp.generated.resources.Res
import kmpholiday.composeapp.generated.resources.packed_column_empty
import kmpholiday.composeapp.generated.resources.packed_column_title
import kmpholiday.composeapp.generated.resources.to_pack_column_empty
import kmpholiday.composeapp.generated.resources.to_pack_column_title
import m.adrien.kmpholiday.view.holidayBag.value.HolidayBagReminderUiState
import m.adrien.kmpholiday.view.holidayBag.value.ItemInBagUiState
import org.jetbrains.compose.resources.stringResource

/**
 * Wide layout of the bag: "To pack" and "In the bag" side by side, checking an item moves it across.
 * Edit mode (no checked state) and a trip without items fall back to a single centered list.
 *
 * [itemsList] renders one ItemsInBagList with the screen's callbacks, for the given items and empty text
 * (null: the default one).
 */
@Composable
fun PackingColumns(
    uiState: HolidayBagReminderUiState.Value,
    titleColor: Color,
    itemsList: @Composable (items: List<ItemInBagUiState>, emptyText: String?, modifier: Modifier) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (uiState.isEditingOn || uiState.items.isEmpty()) {
        Box(modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
            itemsList(uiState.items, null, Modifier.widthIn(max = 720.dp))
        }
        return
    }
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(24.dp)) {
        PackingColumn(
            title = stringResource(Res.string.to_pack_column_title, uiState.unpackedItems.size),
            titleColor = titleColor,
            modifier = Modifier.weight(1f),
        ) { itemsList(uiState.unpackedItems, stringResource(Res.string.to_pack_column_empty), Modifier) }
        PackingColumn(
            title = stringResource(Res.string.packed_column_title, uiState.packedItems.size),
            titleColor = titleColor,
            modifier = Modifier.weight(1f),
        ) { itemsList(uiState.packedItems, stringResource(Res.string.packed_column_empty), Modifier) }
    }
}

@Composable
private fun PackingColumn(
    title: String,
    titleColor: Color,
    modifier: Modifier = Modifier,
    list: @Composable () -> Unit,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title, style = MaterialTheme.typography.titleMedium, color = titleColor)
        list()
    }
}
