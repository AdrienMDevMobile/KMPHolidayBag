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
import androidx.compose.ui.unit.dp
import m.adrien.kmpholiday.view.shared.theme.HolidayTheme
import m.adrien.kmpholiday.view.shared.theme.day

private val Sky = Color(0xFFBFE4F2)
private val Horizon = Color(0xFFE3F5FA)
private val Sand = Color(0xFFF3DDB0)
private val Sun = Color(0xFFFFF3C4)
private val Sea = HolidayTheme.Beach.day.accent
private val Shore = HolidayTheme.Beach.day.panel

/** Sky, turquoise sea band, sand, and a soft sun glow kept below the header zone. */
@Composable
fun BeachScene(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    Box(
        modifier.drawWithCache {
            val bands = Brush.verticalGradient(
                0f to Sky,
                0.40f to Horizon,
                0.50f to Sea.copy(alpha = 0.75f),
                0.64f to Sea,
                0.74f to Shore,
                1f to Sand,
            )
            val sunCenter = Offset(size.width * 0.78f, size.height * 0.36f)
            val sunRadius = size.width * 0.3f
            val sun = Brush.radialGradient(listOf(Sun, Sun.copy(alpha = 0f)), center = sunCenter, radius = sunRadius)
            onDrawBehind {
                drawRect(bands)
                drawCircle(sun, radius = sunRadius, center = sunCenter)
            }
        },
        content = content,
    )
}

/** Night beach: navy sky, dark sea, dim sand, moon glow where the sun was. */
@Composable
fun BeachNightScene(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    Box(
        modifier.drawWithCache {
            val bands = Brush.verticalGradient(
                0f to NightTop,
                0.40f to NightHorizon,
                0.50f to Sea.copy(alpha = 0.75f).atNight(0.6f),
                0.64f to Sea.atNight(0.7f),
                0.74f to Shore.atNight(0.65f),
                1f to Sand.atNight(0.7f),
            )
            val moonCenter = Offset(size.width * 0.78f, size.height * 0.34f)
            val moonRadius = size.width * 0.22f
            val moon = moonGlow(moonCenter, moonRadius)
            val stars = starsFor(size, 1.2.dp.toPx())
            onDrawBehind {
                drawRect(bands)
                drawStars(stars)
                drawCircle(moon, radius = moonRadius, center = moonCenter)
            }
        },
        content = content,
    )
}

@Preview(widthDp = 411, heightDp = 891)
@Composable
fun BeachScenePreview() = BeachScene(Modifier.fillMaxSize()) {}

@Preview(widthDp = 411, heightDp = 891)
@Composable
fun BeachNightScenePreview() = BeachNightScene(Modifier.fillMaxSize()) {}
