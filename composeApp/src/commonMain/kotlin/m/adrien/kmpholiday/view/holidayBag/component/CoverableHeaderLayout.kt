package m.adrien.kmpholiday.view.holidayBag.component

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

/**
 * [header] with [content] below it. When [coverEnabled], scrolling a list inside [content] down first slides
 * the whole [content] up over the fixed header (one offset shared by every list), fading the header out as it's
 * covered, and the header comes back once the scrolled list is back at its top.
 */
@Composable
fun CoverableHeaderLayout(
    coverEnabled: Boolean,
    header: @Composable () -> Unit,
    content: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    spacing: Dp = 16.dp,
) {
    val cover = remember { CoverConnection() }
    LaunchedEffect(coverEnabled) { if (!coverEnabled) cover.offset = 0f }

    Layout(
        contents = listOf(header, content),
        modifier = if (coverEnabled) modifier.nestedScroll(cover) else modifier,
    ) { (headerMeasurables, contentMeasurables), constraints ->
        val loose = constraints.copy(minHeight = 0)
        val headerPlaceables = headerMeasurables.map { it.measure(loose) }
        val headerSpace = (headerPlaceables.maxOfOrNull { it.height } ?: 0) + spacing.roundToPx()
        cover.maxOffset = headerSpace.toFloat()
        val top = (headerSpace - cover.offset.roundToInt()).coerceAtLeast(0)
        val contentPlaceables = contentMeasurables.map {
            it.measure(loose.copy(maxHeight = (constraints.maxHeight - top).coerceAtLeast(0)))
        }
        layout(constraints.maxWidth, constraints.maxHeight) {
            // Alpha read in the layer block: scrolling only redraws the header, no re-layout.
            headerPlaceables.forEach {
                it.placeWithLayer(0, 0) {
                    alpha = if (cover.maxOffset > 0f) 1f - cover.offset / cover.maxOffset else 1f
                }
            }
            // Placed after the header, so it's drawn over it.
            contentPlaceables.forEach { it.place(0, top) }
        }
    }
}

private class CoverConnection : NestedScrollConnection {
    var offset by mutableFloatStateOf(0f)
    var maxOffset = 0f

    // Scrolling down (available.y < 0): cover the header before the list scrolls.
    override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
        if (available.y >= 0f) return Offset.Zero
        val newOffset = (offset - available.y).coerceAtMost(maxOffset)
        val consumed = newOffset - offset
        offset = newOffset
        return Offset(0f, -consumed)
    }

    // Scrolling up: only what the list couldn't use (it's back at its top) uncovers the header.
    override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
        if (available.y <= 0f) return Offset.Zero
        val newOffset = (offset - available.y).coerceAtLeast(0f)
        val used = offset - newOffset
        offset = newOffset
        return Offset(0f, used)
    }
}
