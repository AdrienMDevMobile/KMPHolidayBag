package m.adrien.kmpholiday.view.shared.scene

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import m.adrien.kmpholiday.domain.HolidayCategory
import m.adrien.kmpholiday.view.holidays.HolidayPalette

/** Background drawn behind a trip screen. */
enum class HolidayScene { Beach, Ski, Dance, Wood }

fun HolidayCategory.toScene(): HolidayScene = when (this) {
    HolidayCategory.Beach -> HolidayScene.Beach
    HolidayCategory.Ski -> HolidayScene.Ski
    HolidayCategory.Dance -> HolidayScene.Dance
    HolidayCategory.Other -> HolidayScene.Wood
}

@Composable
fun CategoryScene(
    scene: HolidayScene,
    palette: HolidayPalette,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) = when (scene) {
    HolidayScene.Beach -> BeachScene(palette, modifier, content)
    HolidayScene.Ski -> SkiScene(palette, modifier, content)
    HolidayScene.Dance -> DanceScene(palette, modifier, content)
    HolidayScene.Wood -> WoodSurface(modifier, content)
}
