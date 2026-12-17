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

private val Sky = Color(0xFFBFE4F2)
private val Horizon = Color(0xFFE3F5FA)
private val Sand = Color(0xFFF3DDB0)
private val Sun = Color(0xFFFFF3C4)

/** Sky, turquoise sea band, sand, and a soft sun glow kept below the header zone. */
@Composable
fun BeachScene(palette: HolidayPalette, modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    Box(
        modifier.drawWithCache {
            val bands = Brush.verticalGradient(
                0f to Sky,
                0.40f to Horizon,
                0.50f to palette.main.copy(alpha = 0.75f),
                0.64f to palette.main,
                0.74f to palette.light,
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

@Preview(widthDp = 411, heightDp = 891)
@Composable
fun BeachScenePreview() = BeachScene(HolidayPalette.Beach, Modifier.fillMaxSize()) {}
