package m.adrien.kmpholiday.view.holidayBag.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kmpholiday.composeapp.generated.resources.Res
import kmpholiday.composeapp.generated.resources.fixed_qty_column_title
import kmpholiday.composeapp.generated.resources.fixed_qty_info_content_description
import kmpholiday.composeapp.generated.resources.quantity_column_title
import org.jetbrains.compose.resources.stringResource

@Composable
fun ItemsInBagListHeader(
    isEditingOn: Boolean,
    onFixedQtyInfoClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Spacer(modifier = Modifier.weight(1f))

        if (isEditingOn) {
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = stringResource(Res.string.quantity_column_title),
                    style = MaterialTheme.typography.labelMedium,
                    textAlign = TextAlign.Center,
                    // Hidden from TalkBack: each row's stepper already announces its quantity.
                    modifier = Modifier
                        .width(QUANTITY_STEPPER_COLUMN_WIDTH)
                        .clearAndSetSemantics {}
                )
                Row(
                    modifier = Modifier.width(FIXED_QTY_COLUMN_WIDTH),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = stringResource(Res.string.fixed_qty_column_title),
                        style = MaterialTheme.typography.labelMedium,
                        textAlign = TextAlign.Center
                    )
                    IconButton(
                        onClick = onFixedQtyInfoClick,
                        modifier = Modifier.size(20.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.HelpOutline,
                            contentDescription = stringResource(Res.string.fixed_qty_info_content_description),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(DELETE_COLUMN_WIDTH))
            }
        } else {
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = stringResource(Res.string.quantity_column_title),
                    style = MaterialTheme.typography.labelMedium,
                    textAlign = TextAlign.Center,
                    // Hidden from TalkBack: each row already announces its quantity with the name.
                    modifier = Modifier
                        .width(QUANTITY_COLUMN_WIDTH)
                        .clearAndSetSemantics {}
                )
                Spacer(modifier = Modifier.width(CHECKBOX_COLUMN_WIDTH))
            }
        }
    }
}