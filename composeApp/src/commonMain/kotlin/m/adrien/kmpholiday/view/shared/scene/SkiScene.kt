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

// Center x and top of the hill as fractions of the size, radius as a fraction of the height.
private class Hill(val x: Float, val top: Float, val radius: Float, val color: Color)

/** Pale sky with three soft hills: huge circles centered below the screen, their rims faded out. */
@Composable
fun SkiScene(palette: HolidayPalette, modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    Box(
        modifier.drawWithCache {
            val sky = Brush.verticalGradient(listOf(palette.light, Color.White))
            // Back to front.
            val hills = listOf(
                Hill(0.15f, 0.42f, 0.55f, palette.main.copy(alpha = 0.45f)),
                Hill(0.85f, 0.50f, 0.50f, palette.main.copy(alpha = 0.30f)),
                Hill(0.45f, 0.66f, 0.60f, Color.White.copy(alpha = 0.9f)),
            ).map { hill ->
                val r = size.height * hill.radius
                val center = Offset(size.width * hill.x, size.height * hill.top + r)
                val brush = Brush.radialGradient(
                    0f to hill.color,
                    0.93f to hill.color,
                    1f to hill.color.copy(alpha = 0f),
                    center = center,
                    radius = r,
                )
                Triple(brush, r, center)
            }
            onDrawBehind {
                drawRect(sky)
                hills.forEach { (brush, r, center) -> drawCircle(brush, radius = r, center = center) }
            }
        },
        content = content,
    )
}

@Preview(widthDp = 411, heightDp = 891)
@Composable
fun SkiScenePreview() = SkiScene(HolidayPalette.Ski, Modifier.fillMaxSize()) {}
