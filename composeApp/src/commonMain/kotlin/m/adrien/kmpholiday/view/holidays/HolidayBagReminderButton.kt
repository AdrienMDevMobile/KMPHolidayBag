package m.adrien.kmpholiday.view.holidays

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kmpholiday.composeapp.generated.resources.Res
import kmpholiday.composeapp.generated.resources.view_details_content_description
import m.adrien.kmpholiday.view.shared.scene.WoodSurfaceWithKnots
import m.adrien.kmpholiday.view.shared.theme.HolidayPalette
import m.adrien.kmpholiday.view.shared.theme.borderBrush
import m.adrien.kmpholiday.view.shared.theme.colors
import org.jetbrains.compose.resources.stringResource

private val PostcardShape = RoundedCornerShape(24.dp)

/** Trip "postcard": see-through card on the wood, outlined with the trip's gradient. */
@Composable
fun HolidayBagReminderButton(
    uiState: HolidayBagReminderPreviewUiState,
    onClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = uiState.palette
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(96.dp)
            .clip(PostcardShape)
            .border(5.dp, palette.theme.colors().borderBrush, PostcardShape)
            .clickable { onClick(uiState.id) }
            .padding(20.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Decorative: TalkBack reads only the trip name.
        Text(palette.emoji, fontSize = 36.sp, modifier = Modifier.clearAndSetSemantics {})
        Spacer(Modifier.width(16.dp))
        Text(
            text = uiState.name,
            color = Color.White,
            fontSize = 20.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f),
        )
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = stringResource(Res.string.view_details_content_description),
            tint = Color.White,
        )
    }
}

@Composable
@Preview
fun HolidayBagReminderButtonPreview() {
    WoodSurfaceWithKnots {
        HolidayBagReminderButton(
            uiState = HolidayBagReminderPreviewUiState(
                name = "Plage",
                id = "1",
                palette = HolidayPalette.Beach,
            ),
            onClick = {},
        )
    }
}
