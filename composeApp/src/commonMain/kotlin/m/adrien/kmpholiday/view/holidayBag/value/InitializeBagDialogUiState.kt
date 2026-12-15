package m.adrien.kmpholiday.view.holidayBag.value

import org.jetbrains.compose.resources.StringResource

data class InitializeBagDialogUiState(
    val durationDefault: Int,
    val duration: String = "",
    val error: StringResource? = null,
)
