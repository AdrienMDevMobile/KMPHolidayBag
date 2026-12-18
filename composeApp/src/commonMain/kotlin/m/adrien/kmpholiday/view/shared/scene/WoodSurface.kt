package m.adrien.kmpholiday.view.shared.scene

import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

private val WoodLight = Color(0xFF836E5C)
private val WoodDark = Color(0xFF65503E)
private val GrainLight = Color(0xFF9A7856)

/** Cream for text and icons drawn on the wood. */
val OnWood = Color(0xFFF3E3C7)

// Fixed seed so the grain is identical across recompositions and rotations.
private const val SEED = 7
private const val GRAIN_LINES = 40
private const val GRAIN_ANGLE_DEG = 25f
private const val KNOT_COUNT = 2

/** Dark chalet wood background with straight diagonal grain. */
@Composable
fun WoodSurface(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) =
    Wood(modifier, withKnots = false, content)

/** Same wood, with knots the grain bends around. */
@Composable
fun WoodSurfaceWithKnots(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) =
    Wood(modifier, withKnots = true, content)

/** Night wood: the same wood under a navy veil, so the grain stays visible. */
@Composable
fun WoodNightSurface(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) =
    Wood(modifier, withKnots = false) { NightVeil(); content() }

/** Night wood with knots. */
@Composable
fun WoodNightSurfaceWithKnots(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) =
    Wood(modifier, withKnots = true) { NightVeil(); content() }

@Composable
private fun BoxScope.NightVeil() = Box(Modifier.matchParentSize().background(NightTop.copy(alpha = 0.5f)))

private class Knot(val center: Offset, val radius: Float)

@Composable
private fun Wood(modifier: Modifier, withKnots: Boolean, content: @Composable BoxScope.() -> Unit) {
    Box(
        modifier.drawWithCache {
            val knots = if (withKnots) knotsFor(size) else emptyList()
            val grain = grainFor(size, knots)
            val stroke = Stroke(width = 1.5.dp.toPx())
            val base = Brush.linearGradient(listOf(WoodLight, WoodDark)) // top-left -> bottom-right
            onDrawBehind {
                drawRect(base)
                grain.forEach { (path, color) -> drawPath(path, color, style = stroke) }
                knots.forEach { drawKnot(it) }
            }
        },
        content = content,
    )
}

private fun knotsFor(size: Size): List<Knot> {
    val random = Random(SEED + 1)
    val radius = size.minDimension * 0.035f
    // Each knot gets its own horizontal band and alternates left/right half, so they never bunch up.
    return List(KNOT_COUNT) { i ->
        val x = if (i % 2 == 0) random.nextFloat(0.1f, 0.35f) else random.nextFloat(0.65f, 0.9f)
        val y = (i + random.nextFloat(0.25f, 0.75f)) / KNOT_COUNT
        Knot(Offset(size.width * x, size.height * y), radius)
    }
}

/** Wavy lines along the grain direction; points near a knot are pushed sideways so the line flows around it. */
private fun grainFor(size: Size, knots: List<Knot>): List<Pair<Path, Color>> {
    val random = Random(SEED)
    val angle = GRAIN_ANGLE_DEG * PI.toFloat() / 180f
    val dir = Offset(cos(angle), sin(angle))
    val normal = Offset(-dir.y, dir.x)
    val center = Offset(size.width / 2, size.height / 2)
    val half = hypot(size.width, size.height) / 2 // lines cover the whole surface at any angle
    val steps = 80

    return List(GRAIN_LINES) { i ->
        val offset = -half + 2 * half * (i + random.nextFloat()) / GRAIN_LINES
        val amp = half * random.nextFloat(0.005f, 0.02f)
        val freq = random.nextFloat(1.5f, 4f) * PI.toFloat() / half
        val phase = random.nextFloat() * 2 * PI.toFloat()
        val path = Path()
        for (s in 0..steps) {
            val along = -half + 2 * half * s / steps
            var p = center + dir * along + normal * (offset + amp * sin(freq * along + phase))
            knots.forEach { k -> p += normal * bendAround(p - k.center, dir, normal, k.radius) }
            if (s == 0) path.moveTo(p.x, p.y) else path.lineTo(p.x, p.y)
        }
        val alpha = random.nextFloat(0.04f, 0.10f)
        path to (if (random.nextBoolean()) Color.Black else GrainLight).copy(alpha = alpha)
    }
}

/** Sideways push that is strongest at the knot and fades out with a gaussian falloff. */
private fun bendAround(v: Offset, dir: Offset, normal: Offset, radius: Float): Float {
    val a = v.x * dir.x + v.y * dir.y
    val h = v.x * normal.x + v.y * normal.y
    val reach = radius * 2.5f
    val falloff = exp(-(a * a / (reach * reach * 4) + h * h / (reach * reach)))
    return (if (h >= 0) 1f else -1f) * radius * 1.6f * falloff
}

/** Knot: dark oval along the grain, with faint swirl rings around it. */
private fun DrawScope.drawKnot(knot: Knot) {
    rotate(GRAIN_ANGLE_DEG, pivot = knot.center) {
        val r = knot.radius
        for (ring in 5 downTo 1) {
            val w = r * (1.6f + ring * 0.45f)
            val h = r * (0.7f + ring * 0.25f)
            drawOval(
                Color.Black.copy(alpha = 0.06f),
                topLeft = knot.center - Offset(w, h) + Offset(ring * r * 0.06f, 0f), // slight offset = swirl
                size = Size(w * 2, h * 2),
                style = Stroke(width = r * 0.08f),
            )
        }
        drawOval(
            Brush.radialGradient(listOf(Color(0xFF1E140C), WoodDark.copy(alpha = 0f)), center = knot.center, radius = r * 1.4f),
            topLeft = knot.center - Offset(r * 1.4f, r * 0.7f),
            size = Size(r * 2.8f, r * 1.4f),
        )
    }
}

private fun Random.nextFloat(from: Float, until: Float) = from + nextFloat() * (until - from)

@Preview
@Composable
fun WoodSurfacePreview() = WoodSurface(Modifier.fillMaxSize()) {}

@Preview
@Composable
fun WoodSurfaceWithKnotsPreview() = WoodSurfaceWithKnots(Modifier.fillMaxSize()) {}

@Preview
@Composable
fun WoodNightSurfaceWithKnotsPreview() = WoodNightSurfaceWithKnots(Modifier.fillMaxSize()) {}
