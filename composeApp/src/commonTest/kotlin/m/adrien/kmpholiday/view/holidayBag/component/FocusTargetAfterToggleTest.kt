package m.adrien.kmpholiday.view.holidayBag.component

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class FocusTargetAfterToggleTest {

    private val ids = listOf("a", "b", "c", "d")

    @Test
    fun picksTheRowBelow() {
        assertEquals("c", focusTargetAfterToggle(ids, "b", emptySet()))
    }

    @Test
    fun picksTheRowAboveWhenToggledRowIsLast() {
        assertEquals("c", focusTargetAfterToggle(ids, "d", emptySet()))
    }

    @Test
    fun skipsVanishingRows() {
        assertEquals("d", focusTargetAfterToggle(ids, "b", setOf("c")))
        assertEquals("a", focusTargetAfterToggle(ids, "c", setOf("b", "d")))
    }

    @Test
    fun returnsNullWhenNoOtherRowOrUnknownId() {
        assertNull(focusTargetAfterToggle(listOf("a"), "a", emptySet()))
        assertNull(focusTargetAfterToggle(ids, "z", emptySet()))
    }
}
