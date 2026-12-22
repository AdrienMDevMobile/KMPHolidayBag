package m.adrien.kmpholiday.view.holidayBag.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kmpholiday.composeapp.generated.resources.Res
import kmpholiday.composeapp.generated.resources.item_not_packed_state
import kmpholiday.composeapp.generated.resources.item_packed_state
import kmpholiday.composeapp.generated.resources.item_toggled_announcement
import kmpholiday.composeapp.generated.resources.items_list_empty
import m.adrien.kmpholiday.util.rememberAccessibilityAnnouncer
import m.adrien.kmpholiday.util.rememberIsScreenReaderEnabled
import m.adrien.kmpholiday.view.holidayBag.value.ItemInBagUiState
import org.jetbrains.compose.resources.stringResource

// LazyColumn key for a row. Deliberately includes the checked state for CheckMode items, not just
// the id: LazyListState tracks "the item that was first visible moved to a new index" by key, and
// auto-scrolls to keep that key at the top of the viewport across a data change. Since checking an
// item resorts it to the bottom of the list, an id-only key makes Compose "follow" a toggled item
// that used to be near the top all the way down to its new position — that's what was causing the
// list to jump to the bottom on check. Folding `checked` into the key means the toggled row's key
// changes at the exact toggle frame, so Compose sees a removed key + an inserted key instead of
// "the same key moved", and never auto-follows it.
// EditMode keys are id-only, so toggling edit mode replaces every row; the resulting full-list
// cross-fade is expected.
private fun itemKey(item: ItemInBagUiState): String = when (item) {
    is ItemInBagUiState.CheckMode -> "${item.id}_${item.checked}"
    is ItemInBagUiState.EditMode -> item.id
}

private const val VANISH_SLIDE_FACTOR = 1.5f

// Focus to move to `targetId` once `toggledId` has vanished (its pending entry is gone).
private data class PendingFocus(val toggledId: String, val targetId: String)

@Composable
fun ItemsInBagList(
    items: List<ItemInBagUiState>,
    isEditingOn: Boolean,
    onItemCheckedChange: (String, Boolean) -> Unit = { _, _ -> },
    onItemQuantityChange: (String, Int) -> Unit = { _, _ -> },
    onItemDurationIndependantChange: (String, Boolean) -> Unit = { _, _ -> },
    onItemDelete: (String) -> Unit = {},
    onFixedQtyInfoClick: () -> Unit = {},
    modifier: Modifier = Modifier,
    emptyText: String? = null, // null: "No items yet"
) {
    // Checking/unchecking an item resorts the list (see HolidayConverterExt.toUiState), which would
    // otherwise move the tapped row to its new position instantly. Instead we defer the actual commit
    // until a slide-down-and-fade animation finishes playing at the row's current position, so the
    // tapped item visibly vanishes before the reorder happens.
    //
    // Each item gets its own PendingCheck so concurrent vanishes don't interfere. An entry is kept
    // after the commit (row stays fully faded out) until `items` actually reflects the new state;
    // clearing it earlier would briefly redraw the row at its old position before the reorder.
    val pending = remember { mutableStateMapOf<String, PendingCheck>() }
    val scope = rememberCoroutineScope()
    val latestItems by rememberUpdatedState(items)
    val latestOnItemCheckedChange by rememberUpdatedState(onItemCheckedChange)

    // When a toggled row vanishes, its focused node disappears and screen readers / keyboard focus
    // jump back to the top of the screen. Instead, focus moves to the neighbouring row, but only
    // for screen reader users or when the checkbox had keyboard focus, so plain taps change nothing.
    val isScreenReaderEnabled = rememberIsScreenReaderEnabled()
    var focusedCheckboxId by remember { mutableStateOf<String?>(null) }
    var pendingFocus by remember { mutableStateOf<PendingFocus?>(null) }
    val announce = rememberAccessibilityAnnouncer()
    val packedLabel = stringResource(Res.string.item_packed_state)
    val notPackedLabel = stringResource(Res.string.item_not_packed_state)

    LaunchedEffect(items) {
        val settled = pending.filter { (id, check) ->
            val current = items.firstOrNull { it.id == id }
            current == null ||
                    (current is ItemInBagUiState.CheckMode && current.checked == check.target)
        }.keys
        settled.forEach { pending.remove(it) }
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            if (items.isEmpty()) {
                Text(
                    text = emptyText ?: stringResource(Res.string.items_list_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                    modifier = Modifier.padding(16.dp)
                )
            } else {
                ItemsInBagListHeader(
                    isEditingOn = isEditingOn,
                    onFixedQtyInfoClick = onFixedQtyInfoClick
                )
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(items, key = { itemKey(it) }) { item ->
                        val pendingCheck = pending[item.id]
                        val focusRequester = remember { FocusRequester() }
                        val packedAnnouncement = stringResource(Res.string.item_toggled_announcement, item.name, packedLabel)
                        val notPackedAnnouncement = stringResource(Res.string.item_toggled_announcement, item.name, notPackedLabel)
                        val focus = pendingFocus
                        if (focus?.targetId == item.id && pending[focus.toggledId] == null && pendingCheck == null) {
                            LaunchedEffect(focus) {
                                focusRequester.requestFocus()
                                pendingFocus = null
                            }
                        }
                        ItemInBag(
                            item = item,
                            checkedOverride = pendingCheck?.target,
                            focusRequester = focusRequester,
                            onCheckboxFocusChanged = { focused ->
                                if (focused) focusedCheckboxId = item.id
                                else if (focusedCheckboxId == item.id) focusedCheckboxId = null
                            },
                            onCheckedChange = { checked ->
                                if (pending[item.id] != null) {
                                    // Re-toggle mid-animation cancels the vanish: keep focus where it is.
                                    if (pendingFocus?.toggledId == item.id) pendingFocus = null
                                } else {
                                    if (isScreenReaderEnabled() || focusedCheckboxId == item.id) {
                                        focusTargetAfterToggle(
                                            ids = latestItems.map { it.id },
                                            toggledId = item.id,
                                            skip = pending.keys,
                                        )?.let { pendingFocus = PendingFocus(item.id, it) }
                                    }
                                    announce(if (checked) packedAnnouncement else notPackedAnnouncement)
                                }
                                // Trigger the vanish animation instead of committing immediately;
                                // onCheckToggled commits the real change once it finishes.
                                onCheckToggled(
                                    pending = pending,
                                    scope = scope,
                                    id = item.id,
                                    checked = checked,
                                    latestItems = { latestItems },
                                    onCommit = { id, c -> latestOnItemCheckedChange(id, c) }
                                )
                            },
                            onQuantityChange = { quantity ->
                                onItemQuantityChange(
                                    item.id,
                                    quantity
                                )
                            },
                            onDurationIndependantChange = { durationIndependant ->
                                onItemDurationIndependantChange(item.id, durationIndependant)
                            },
                            onDelete = { onItemDelete(item.id) },
                            modifier = Modifier
                                .animateItem()
                                .graphicsLayer {
                                    if (pendingCheck != null) {
                                        val progress = pendingCheck.progress.value
                                        translationY = progress * size.height * VANISH_SLIDE_FACTOR
                                        alpha = 1f - progress
                                    }
                                }
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ItemsInBagListPreview() {
    MaterialTheme {
        ItemsInBagList(
            isEditingOn = false,
            items = listOf(
                ItemInBagUiState.CheckMode(
                    id = "swimsuit",
                    name = "Swimsuit",
                    checked = true,
                    quantity = 2
                ),
                ItemInBagUiState.CheckMode(
                    id = "sunglasses",
                    name = "Sunglasses",
                    checked = false,
                    quantity = 1
                ),
                ItemInBagUiState.CheckMode(
                    id = "beach_towel",
                    name = "Beach Towel",
                    checked = true,
                    quantity = 3
                )
            )
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ItemsInBagListEditingPreview() {
    MaterialTheme {
        ItemsInBagList(
            isEditingOn = true,
            items = listOf(
                ItemInBagUiState.EditMode(
                    id = "swimsuit",
                    name = "Swimsuit",
                    quantity = 2,
                    isDurationIndependant = true
                ),
                ItemInBagUiState.EditMode(
                    id = "sunglasses",
                    name = "Sunglasses",
                    quantity = 1,
                    isDurationIndependant = true
                ),
                ItemInBagUiState.EditMode(
                    id = "beach_towel",
                    name = "Beach Towel",
                    quantity = 1,
                    isDurationIndependant = false
                )
            )
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ItemsInBagListEmptyPreview() {
    MaterialTheme {
        ItemsInBagList(
            isEditingOn = false,
            items = emptyList()
        )
    }
}
