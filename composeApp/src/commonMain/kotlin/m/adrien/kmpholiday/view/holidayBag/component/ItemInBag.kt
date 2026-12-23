package m.adrien.kmpholiday.view.holidayBag.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.unit.dp
import kmpholiday.composeapp.generated.resources.Res
import kmpholiday.composeapp.generated.resources.check_item_content_description
import kmpholiday.composeapp.generated.resources.decrease_quantity_content_description
import kmpholiday.composeapp.generated.resources.delete_item_content_description
import kmpholiday.composeapp.generated.resources.fixed_qty_off_state
import kmpholiday.composeapp.generated.resources.fixed_qty_on_state
import kmpholiday.composeapp.generated.resources.increase_quantity_content_description
import kmpholiday.composeapp.generated.resources.item_not_packed_state
import kmpholiday.composeapp.generated.resources.item_packed_state
import kmpholiday.composeapp.generated.resources.quantity_state
import m.adrien.kmpholiday.view.holidayBag.value.ItemInBagUiState

// Shared with ItemsInBagListHeader so the column titles line up with each row's controls.
internal val QUANTITY_STEPPER_COLUMN_WIDTH = 76.dp
internal val QUANTITY_STEPPER_NUMBER_WIDTH = 20.dp
internal val FIXED_QTY_COLUMN_WIDTH = 64.dp
internal val DELETE_COLUMN_WIDTH = 32.dp
internal val QUANTITY_COLUMN_WIDTH = 64.dp
internal val CHECKBOX_COLUMN_WIDTH = 48.dp
private val STEPPER_ICON_SIZE = 20.dp
private const val CHECKED_ROW_ALPHA = 0.5f
private val FOCUS_BORDER_SHAPE = RoundedCornerShape(4.dp)

@Composable
fun ItemInBag(
    item: ItemInBagUiState,
    onCheckedChange: (Boolean) -> Unit = {},
    // Receives a step (+1 / -1), not a total: the shown quantity may be stale after fast taps.
    onQuantityChange: (Int) -> Unit = {},
    onDurationIndependantChange: (Boolean) -> Unit = {},
    onDelete: () -> Unit = {},
    modifier: Modifier = Modifier,
    // Lets the parent show the checkbox as already toggled while a vanish animation is still
    // playing, ahead of the real state commit that happens once it finishes.
    checkedOverride: Boolean? = null,
    // Check mode: lets the list move focus to this row's name + quantity group after a toggle.
    focusRequester: FocusRequester = remember { FocusRequester() },
    onCheckboxFocusChanged: (Boolean) -> Unit = {},
) {
    // Dims checked rows. Not animated: the row's LazyColumn key includes `checked`, so a toggle
    // creates a new row anyway; using checkedOverride applies the dimming as soon as the user taps.
    val isChecked = checkedOverride ?: (item as? ItemInBagUiState.CheckMode)?.checked ?: false
    val rowAlpha = if (isChecked) CHECKED_ROW_ALPHA else 1f
    val groupInteractionSource = remember { MutableInteractionSource() }
    val isGroupFocused by groupInteractionSource.collectIsFocusedAsState()

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .alpha(rowAlpha)
            // Check mode: TalkBack reads the name and quantity as one node. The checkbox stays
            // separately focusable since toggleable controls merge their own semantics.
            // The group is focusable so focus can land on it once the previous row vanishes.
            .then(
                if (item is ItemInBagUiState.CheckMode) {
                    Modifier
                        .semantics(mergeDescendants = true) {}
                        .then(if (isGroupFocused) Modifier.border(2.dp, MaterialTheme.colorScheme.primary, FOCUS_BORDER_SHAPE) else Modifier)
                        .focusRequester(focusRequester)
                        .focusable(interactionSource = groupInteractionSource)
                } else {
                    Modifier
                }
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = item.name,
            style = MaterialTheme.typography.bodyLarge,
            // Name as contentDescription so the merged row reads "Name, Quantity: 5" in order.
            modifier = Modifier
                .weight(1f)
        )

        when (item) {
            is ItemInBagUiState.EditMode -> {
                ItemInBagEditOptions(
                    item,
                    onQuantityChange,
                    onDurationIndependantChange,
                    onDelete,
                    modifier = Modifier.weight(1f)
                )
            }

            is ItemInBagUiState.CheckMode -> {
                ItemInBagCheckOptions(
                    item,
                    onCheckedChange,
                    checkedOverride = checkedOverride,
                    onCheckboxFocusChanged = onCheckboxFocusChanged,
                )
            }
        }
    }
}

@Composable
private fun ItemInBagEditOptions(
    item: ItemInBagUiState.EditMode,
    onQuantityChange: (Int) -> Unit = {},
    onDurationIndependantChange: (Boolean) -> Unit = {},
    onDelete: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    // Announced by TalkBack on the focused stepper button when the quantity changes.
    val quantityState = stringResource(Res.string.quantity_state, item.quantity)
    val fixedQtyState = stringResource(
        if (item.isDurationIndependant) Res.string.fixed_qty_on_state else Res.string.fixed_qty_off_state
    )
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.width(QUANTITY_STEPPER_COLUMN_WIDTH),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Remove,
                contentDescription = stringResource(Res.string.decrease_quantity_content_description),
                modifier = Modifier
                    .size(STEPPER_ICON_SIZE)
                    .semantics { stateDescription = quantityState }
                    .clickable { onQuantityChange(-1) }
            )
            Text(
                text = item.quantity.toString(),
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier.width(QUANTITY_STEPPER_NUMBER_WIDTH)
            )
            Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = stringResource(Res.string.increase_quantity_content_description),
                modifier = Modifier
                    .size(STEPPER_ICON_SIZE)
                    .semantics { stateDescription = quantityState }
                    .clickable { onQuantityChange(1) }
            )
        }
        Box(
            modifier = Modifier.width(FIXED_QTY_COLUMN_WIDTH),
            contentAlignment = Alignment.Center
        ) {
            Switch(
                checked = item.isDurationIndependant,
                onCheckedChange = onDurationIndependantChange,
                modifier = Modifier.semantics { stateDescription = fixedQtyState },
            )
        }
        Box(
            modifier = Modifier.width(DELETE_COLUMN_WIDTH),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Delete,
                contentDescription = stringResource(Res.string.delete_item_content_description),
                modifier = Modifier
                    .size(STEPPER_ICON_SIZE)
                    .clickable(onClick = onDelete)
            )
        }
    }
}

@Composable
private fun ItemInBagCheckOptions(
    item: ItemInBagUiState.CheckMode,
    onCheckedChange: (Boolean) -> Unit = {},
    modifier: Modifier = Modifier,
    checkedOverride: Boolean? = null,
    onCheckboxFocusChanged: (Boolean) -> Unit = {},
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        modifier = modifier
    ) {
        val quantityDescription = stringResource(Res.string.quantity_state, item.quantity)
        Text(
            text = item.quantity.toString(),
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            // Replaces the raw number so TalkBack doesn't read "3" on top of "Quantity: 3".
            modifier = Modifier
                .width(QUANTITY_COLUMN_WIDTH)
                .clearAndSetSemantics { contentDescription = quantityDescription }
        )

        Box(
            modifier = Modifier.width(CHECKBOX_COLUMN_WIDTH),
            contentAlignment = Alignment.Center
        ) {
            val checked = checkedOverride ?: item.checked
            val packedState = stringResource(
                if (checked) Res.string.item_packed_state else Res.string.item_not_packed_state
            )
            val checkDescription = stringResource(Res.string.check_item_content_description, item.name)
            Checkbox(
                checked = checked,
                onCheckedChange = { onCheckedChange(it) },
                modifier = Modifier
                    .onFocusChanged { onCheckboxFocusChanged(it.isFocused) }
                    .semantics {
                        contentDescription = checkDescription
                        stateDescription = packedState
                    },
            )
        }
    }
}

@Preview
@Composable
fun ItemInBagCheckPreview() {
    MaterialTheme {
        Column(modifier = Modifier.background(Color.White)) {
            ItemInBagCheckOptions(
                ItemInBagUiState.CheckMode(
                    id = "item1",
                    name = "Name",
                    checked = true,
                    quantity = 5
                ), {}
            )
        }
    }
}

@Preview
@Composable
fun ItemInBagEditOptionsPreview() {
    MaterialTheme {
        Column(modifier = Modifier.background(Color.White)) {
            ItemInBagEditOptions(
                ItemInBagUiState.EditMode(
                    id = "item2",
                    name = "Name",
                    quantity = 2,
                    isDurationIndependant = true
                ), {}, {}, {}
            )
        }
    }
}


@Preview
@Composable
fun ItemInBagPreviewForCheck() {
    MaterialTheme {
        Column(modifier = Modifier.background(Color.White)) {
            ItemInBag(
                ItemInBagUiState.CheckMode(
                    id = "item1",
                    name = "Name",
                    checked = true,
                    quantity = 5
                )
            )
            ItemInBag(
                ItemInBagUiState.CheckMode(
                    id = "item2",
                    name = "Name",
                    checked = false,
                    quantity = 10
                )
            )
        }
    }
}

@Preview
@Composable
fun ItemInBagPreviewForEditing() {
    MaterialTheme {
        Column(modifier = Modifier.background(Color.White)) {
            ItemInBag(
                ItemInBagUiState.EditMode(
                    id = "item1",
                    name = "Name",
                    quantity = 5,
                    isDurationIndependant = false
                )
            )
            ItemInBag(
                ItemInBagUiState.EditMode(
                    id = "item2",
                    name = "Name",
                    quantity = 2,
                    isDurationIndependant = true
                )
            )
        }
    }
}
