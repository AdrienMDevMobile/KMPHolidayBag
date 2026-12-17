package m.adrien.kmpholiday.view.shared.scene

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.tooling.preview.Preview
import m.adrien.kmpholiday.view.shared.theme.HolidayTheme
import m.adrien.kmpholiday.view.shared.theme.day

private val StageTop = Color(0xFF1C0E1A)
private val StageBottom = Color(0xFF2E1430)
private val Purple = Color(0xFF8E44AD)
private val Peach = Color(0xFFFFC48C)
private val Pink = HolidayTheme.Dance.day.accent
private val Room = HolidayTheme.Dance.day.panel

/** Three glows at fixed spots (left, right, bottom), same layout by day and by night. */
private fun glowsFor(size: Size, colors: List<Color>): Pair<Float, List<Pair<Offset, Brush>>> {
    val r = size.width * 0.45f
    val centers = listOf(
        Offset(size.width * 0.2f, size.height * 0.55f),
        Offset(size.width * 0.8f, size.height * 0.45f),
        Offset(size.width * 0.5f, size.height * 0.85f),
    )
    return r to centers.zip(colors) { center, color ->
        center to Brush.radialGradient(listOf(color, color.copy(alpha = 0f)), center = center, radius = r)
    }
}

/** Bright studio in pink, soft daylight glows (pink, purple, peach), faintly tinted dance floor at the bottom. */
@Composable
fun DanceDayScene(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    Box(
        modifier.drawWithCache {
            val room = Brush.verticalGradient(
                0f to Color.White,
                0.45f to Room,
                0.78f to Room,
                1f to lerp(Room, Pink, 0.25f), // dance floor
            )
            val (r, glows) = glowsFor(size, listOf(Pink.copy(alpha = 0.25f), Purple.copy(alpha = 0.2f), Peach.copy(alpha = 0.35f)))
            onDrawBehind {
                drawRect(room)
                glows.forEach { (center, brush) -> drawCircle(brush, radius = r, center = center) }
            }
        },
        content = content,
    )
}

/** Dark stage with pink/purple spotlight glows, all kept below the header zone. */
@Composable
fun DanceNightScene(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    Box(
        modifier.drawWithCache {
            val stage = Brush.verticalGradient(listOf(StageTop, StageBottom))
            val (r, glows) = glowsFor(size, listOf(Pink.copy(alpha = 0.55f), Purple.copy(alpha = 0.55f), Pink.copy(alpha = 0.40f)))
            onDrawBehind {
                drawRect(stage)
                glows.forEach { (center, brush) -> drawCircle(brush, radius = r, center = center) }
            }
        },
        content = content,
    )
}

@Preview(widthDp = 411, heightDp = 891)
@Composable
fun DanceDayScenePreview() = DanceDayScene(Modifier.fillMaxSize()) {}

@Preview(widthDp = 411, heightDp = 891)
@Composable
fun DanceNightScenePreview() = DanceNightScene(Modifier.fillMaxSize()) {}
