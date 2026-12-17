package m.adrien.kmpholiday.view.shared.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import m.adrien.kmpholiday.view.shared.scene.OnWood

/**
 * Colors of a trip theme, as background / text pairs (like M3 color roles). Each pair is checked for
 * WCAG AA contrast (4.5:1) in HolidayThemeColorsTest. [onScene] is drawn on a gradient scene, so it isn't.
 */
data class HolidayThemeColors(
    val panel: Color,
    val onPanel: Color,
    val accent: Color,
    val onAccent: Color,
    val onScene: Color,
)

private val DarkText = Color(0xFF1F1F1F)
private val NightNavy = Color(0xFF0B1230)
private val NightText = Color(0xFFECEFF7)

// Black check mark: #1F1F1F only reaches 4.37:1 on the Dance pink.
private fun dayColors(light: Color, main: Color, onScene: Color) =
    HolidayThemeColors(panel = light, onPanel = DarkText, accent = main, onAccent = Color.Black, onScene = onScene)

// M3 dark-scheme style: dark container tinted by the theme color, lighter accent with dark content.
private fun nightColors(main: Color) = HolidayThemeColors(
    panel = lerp(main, NightNavy, 0.8f),
    onPanel = NightText,
    accent = lerp(main, Color.White, 0.35f),
    onAccent = NightNavy,
    onScene = OnWood,
)

private val BeachMain = Color(0xFF2EC4B6)
private val SkiMain = Color(0xFF5DA9E9)
private val DanceMain = Color(0xFFE0479E)
private val WoodMain = Color(0xFFE8A33D)

private val BeachDay = dayColors(Color(0xFFFFF1D6), BeachMain, DarkText)
private val SkiDay = dayColors(Color(0xFFEAF4FF), SkiMain, DarkText)
private val DanceDay = dayColors(Color(0xFFFFE3F1), DanceMain, DarkText)
private val WoodDay = dayColors(Color(0xFFFFE8C2), WoodMain, OnWood)

private val BeachNight = nightColors(BeachMain)
private val SkiNight = nightColors(SkiMain)
private val DanceNight = nightColors(DanceMain)
private val WoodNight = nightColors(WoodMain)

/** Day colors; scenes draw from these even at night (their night versions darken them). */
val HolidayTheme.day: HolidayThemeColors
    get() = when (this) {
        HolidayTheme.Beach -> BeachDay
        HolidayTheme.Ski -> SkiDay
        HolidayTheme.Dance -> DanceDay
        HolidayTheme.Wood -> WoodDay
    }

val HolidayTheme.night: HolidayThemeColors
    get() = when (this) {
        HolidayTheme.Beach -> BeachNight
        HolidayTheme.Ski -> SkiNight
        HolidayTheme.Dance -> DanceNight
        HolidayTheme.Wood -> WoodNight
    }

fun HolidayTheme.colors(night: Boolean): HolidayThemeColors = if (night) this.night else day

/** Night follows the system dark theme. */
@Composable
fun HolidayTheme.colors(): HolidayThemeColors = colors(isSystemInDarkTheme())

/** Trip card border on the home screen. */
val HolidayThemeColors.borderBrush: Brush
    get() = Brush.linearGradient(listOf(panel, accent))
