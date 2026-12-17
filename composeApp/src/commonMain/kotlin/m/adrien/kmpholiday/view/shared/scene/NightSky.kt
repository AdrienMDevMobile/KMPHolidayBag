package m.adrien.kmpholiday.view.shared.scene

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.lerp
import kotlin.random.Random

// Shared pieces of the night scenes.
internal val NightTop = Color(0xFF0B1230)
internal val NightHorizon = Color(0xFF22305E)
private val Moon = Color(0xFFE6ECFF)

/** Pushes a day color toward the night sky, keeping its alpha. */
internal fun Color.atNight(amount: Float) = lerp(this, NightTop.copy(alpha = alpha), amount)

internal fun moonGlow(center: Offset, radius: Float) =
    Brush.radialGradient(listOf(Moon.copy(alpha = 0.55f), Moon.copy(alpha = 0f)), center = center, radius = radius)

/** Faint stars between 20% and 48% of the height, so the header zone stays calm. Fixed seed: stable across recompositions. */
internal fun starsFor(size: Size, radius: Float): List<Pair<Offset, Float>> {
    val random = Random(11)
    return List(40) {
        Offset(size.width * random.nextFloat(), size.height * (0.20f + random.nextFloat() * 0.28f)) to
            radius * (0.6f + random.nextFloat() * 0.6f)
    }
}

internal fun DrawScope.drawStars(stars: List<Pair<Offset, Float>>) =
    stars.forEachIndexed { i, (center, r) -> drawCircle(Moon.copy(alpha = 0.2f + (i % 4) * 0.08f), r, center) }
