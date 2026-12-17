package m.adrien.kmpholiday.view.holidays

import m.adrien.kmpholiday.domain.HolidayCategory
import m.adrien.kmpholiday.view.shared.theme.toPalette
import kotlin.test.Test
import kotlin.test.assertEquals

class HolidayBagReminderPreviewConverterTest {

    @Test
    fun every_category_has_its_own_emoji() {
        val emojis = HolidayCategory.entries.map { it.toPalette().emoji }

        assertEquals(emojis.size, emojis.toSet().size)
    }

    @Test
    fun every_category_has_its_own_theme() {
        val themes = HolidayCategory.entries.map { it.toPalette().theme }

        assertEquals(themes.size, themes.toSet().size)
    }
}
