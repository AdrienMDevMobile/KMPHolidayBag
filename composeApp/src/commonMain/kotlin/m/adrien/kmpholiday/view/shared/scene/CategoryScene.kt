package m.adrien.kmpholiday.view.shared.scene

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import m.adrien.kmpholiday.view.shared.theme.HolidayTheme

/** Background drawn behind a trip screen, day or night version of the theme's scene. */
@Composable
fun CategoryScene(
    theme: HolidayTheme,
    night: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) = when (theme) {
    HolidayTheme.Beach -> if (night) BeachNightScene(modifier, content) else BeachScene(modifier, content)
    HolidayTheme.Ski -> if (night) SkiNightScene(modifier, content) else SkiScene(modifier, content)
    HolidayTheme.Dance -> if (night) DanceNightScene(modifier, content) else DanceDayScene(modifier, content)
    HolidayTheme.Wood -> if (night) WoodNightSurface(modifier, content) else WoodSurface(modifier, content)
}
