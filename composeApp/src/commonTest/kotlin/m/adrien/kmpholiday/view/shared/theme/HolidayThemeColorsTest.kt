package m.adrien.kmpholiday.view.shared.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import kotlin.math.max
import kotlin.math.min
import kotlin.test.Test
import kotlin.test.assertTrue

class HolidayThemeColorsTest {

    @Test
    fun every_text_pair_meets_wcag_aa_by_day_and_by_night() {
        HolidayTheme.entries.forEach { theme ->
            listOf("day" to theme.day, "night" to theme.night).forEach { (time, colors) ->
                assertReadable(colors.panel, colors.onPanel, "$theme $time panel")
                assertReadable(colors.accent, colors.onAccent, "$theme $time accent")
            }
        }
    }

    private fun assertReadable(background: Color, text: Color, label: String) {
        val a = background.luminance()
        val b = text.luminance()
        val ratio = (max(a, b) + 0.05f) / (min(a, b) + 0.05f)
        assertTrue(ratio >= 4.5f, "$label contrast is $ratio, expected >= 4.5")
    }
}
