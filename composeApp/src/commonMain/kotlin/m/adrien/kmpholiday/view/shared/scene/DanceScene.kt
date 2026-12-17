package m.adrien.kmpholiday.view.shared.scene

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import m.adrien.kmpholiday.view.holidays.HolidayPalette

private val StageTop = Color(0xFF1C0E1A)
private val StageBottom = Color(0xFF2E1430)
private val Purple = Color(0xFF8E44AD)

/** Dark stage with pink/purple spotlight glows, all kept below the header zone. */
@Composable
fun DanceScene(palette: HolidayPalette, modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    Box(
        modifier.drawWithCache {
            val stage = Brush.verticalGradient(listOf(StageTop, StageBottom))
            val r = size.width * 0.45f
            val spots = listOf(
                Offset(size.width * 0.2f, size.height * 0.55f) to palette.main.copy(alpha = 0.55f),
                Offset(size.width * 0.8f, size.height * 0.45f) to Purple.copy(alpha = 0.55f),
                Offset(size.width * 0.5f, size.height * 0.85f) to palette.main.copy(alpha = 0.40f),
            ).map { (center, color) ->
                center to Brush.radialGradient(listOf(color, color.copy(alpha = 0f)), center = center, radius = r)
            }
            onDrawBehind {
                drawRect(stage)
                spots.forEach { (center, brush) -> drawCircle(brush, radius = r, center = center) }
            }
        },
        content = content,
    )
}

@Preview(widthDp = 411, heightDp = 891)
@Composable
fun DanceScenePreview() = DanceScene(HolidayPalette.Dance, Modifier.fillMaxSize()) {}
