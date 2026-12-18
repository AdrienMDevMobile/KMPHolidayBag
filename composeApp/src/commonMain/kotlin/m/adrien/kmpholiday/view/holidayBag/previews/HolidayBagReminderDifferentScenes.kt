package m.adrien.kmpholiday.view.holidayBag.previews

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.AndroidUiModes.UI_MODE_NIGHT_YES
import androidx.compose.ui.tooling.preview.AndroidUiModes.UI_MODE_TYPE_NORMAL
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import m.adrien.kmpholiday.view.holidayBag.HolidayBagReminderPage
import m.adrien.kmpholiday.view.holidayBag.value.HolidayBagReminderUiState
import m.adrien.kmpholiday.view.holidayBag.value.ItemInBagUiState
import m.adrien.kmpholiday.view.shared.theme.HolidayPalette

private class HolidayPaletteProvider : PreviewParameterProvider<HolidayPalette> {
    override val values = sequenceOf(HolidayPalette.Beach, HolidayPalette.Ski, HolidayPalette.Dance, HolidayPalette.Other)
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = UI_MODE_NIGHT_YES or UI_MODE_TYPE_NORMAL)
@Composable
fun HolidayBagReminderScenePreview(@PreviewParameter(HolidayPaletteProvider::class) palette: HolidayPalette) {
    MaterialTheme {
        HolidayBagReminderPage(
            uiState = HolidayBagReminderUiState.Value(
                name = "Summer Vacation",
                durationDay = 14,
                items = listOf(
                    ItemInBagUiState.CheckMode(id = "sunglasses", name = "Sunglasses", checked = false, quantity = 1),
                    ItemInBagUiState.CheckMode(id = "swimsuit", name = "Swimsuit", checked = true, quantity = 2),
                ),
                palette = palette,
            ),
            onEditModeToggle = { },
            onItemCheckedChange = { _, _ -> },
            onDurationChange = { },
            onReinitialize = { },
            initializeBagDialogUiState = null,
            onValidateReinitialize = { },
            onCancelReinitialize = { },
            onReinitializeDurationChange = { },
            onBackPressed = { },
        )
    }
}