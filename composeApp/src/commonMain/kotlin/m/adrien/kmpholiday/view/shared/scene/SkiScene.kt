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
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import m.adrien.kmpholiday.view.shared.theme.HolidayTheme
import m.adrien.kmpholiday.view.shared.theme.day

private val SkyTop = HolidayTheme.Ski.day.panel
private val Slope = HolidayTheme.Ski.day.accent
private val MoonlitSnow = Color(0xFF9FB4D9)

// Center x and top of the hill as fractions of the size, radius as a fraction of the height.
private class Hill(val x: Float, val top: Float, val radius: Float, val color: Color)

private class HillBrush(val brush: Brush, val radius: Float, val center: Offset)

/** Huge circles centered below the screen, their rims faded out, so only soft hilltops show. */
private fun hillsFor(size: Size, hills: List<Hill>) = hills.map { hill ->
    val r = size.height * hill.radius
    val center = Offset(size.width * hill.x, size.height * hill.top + r)
    val brush = Brush.radialGradient(
        0f to hill.color,
        0.93f to hill.color,
        1f to hill.color.copy(alpha = 0f),
        center = center,
        radius = r,
    )
    HillBrush(brush, r, center)
}

private fun DrawScope.drawHills(hills: List<HillBrush>) =
    hills.forEach { drawCircle(it.brush, radius = it.radius, center = it.center) }

/** Pale sky with three soft hills. */
@Composable
fun SkiScene(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    Box(
        modifier.drawWithCache {
            val sky = Brush.verticalGradient(listOf(SkyTop, Color.White))
            // Back to front.
            val hills = hillsFor(
                size,
                listOf(
                    Hill(0.15f, 0.42f, 0.55f, Slope.copy(alpha = 0.45f)),
                    Hill(0.85f, 0.50f, 0.50f, Slope.copy(alpha = 0.30f)),
                    Hill(0.45f, 0.66f, 0.60f, Color.White.copy(alpha = 0.9f)),
                ),
            )
            onDrawBehind {
                drawRect(sky)
                drawHills(hills)
            }
        },
        content = content,
    )
}

/** Night ski: navy sky, stars and moon glow, darkened slopes, moonlit snow in front. Same hills as SkiScene. */
@Composable
fun SkiNightScene(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    Box(
        modifier.drawWithCache {
            val sky = Brush.verticalGradient(listOf(NightTop, NightHorizon))
            val hills = hillsFor(
                size,
                listOf(
                    Hill(0.15f, 0.42f, 0.55f, Slope.copy(alpha = 0.5f).atNight(0.55f)),
                    Hill(0.85f, 0.50f, 0.50f, Slope.copy(alpha = 0.4f).atNight(0.45f)),
                    Hill(0.45f, 0.66f, 0.60f, MoonlitSnow.copy(alpha = 0.9f)),
                ),
            )
            val moonCenter = Offset(size.width * 0.25f, size.height * 0.30f)
            val moonRadius = size.width * 0.2f
            val moon = moonGlow(moonCenter, moonRadius)
            val stars = starsFor(size, 1.2.dp.toPx())
            onDrawBehind {
                drawRect(sky)
                drawStars(stars)
                drawCircle(moon, radius = moonRadius, center = moonCenter)
                drawHills(hills)
            }
        },
        content = content,
    )
}

@Preview(widthDp = 411, heightDp = 891)
@Composable
fun SkiScenePreview() = SkiScene(Modifier.fillMaxSize()) {}

@Preview(widthDp = 411, heightDp = 891)
@Composable
fun SkiNightScenePreview() = SkiNightScene(Modifier.fillMaxSize()) {}
