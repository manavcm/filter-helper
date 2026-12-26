package io.github.manavcm.filterhelper.ui

import android.provider.Settings
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.LocalContext
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

private class Drop(val x: Float, val start: Float, val speed: Float, val size: Float)

private val clear = Random(4).let { r -> List(46) { Drop(r.nextFloat(), r.nextFloat(), .11f + r.nextFloat() * .10f, 1.6f + r.nextFloat() * 1.8f) } }
private val dirt = Random(9).let { r -> List(26) { Drop(r.nextFloat(), r.nextFloat(), .10f + r.nextFloat() * .06f, 3.4f + r.nextFloat() * 3f) } }

/**
 * The chosen filter at work: particles stay above the membrane, clear liquid
 * goes through. A smaller pore draws a closer membrane, a cloudy sample brings
 * more particles. It stands still when the phone's animations are off.
 */
@Composable
fun MembraneArt(poreUm: Double, cloudy: Boolean, modifier: Modifier = Modifier) {
    val resolver = LocalContext.current.contentResolver
    val moves = remember { Settings.Global.getFloat(resolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) > 0f }
    var time by remember { mutableFloatStateOf(6f) }
    LaunchedEffect(moves) {
        if (!moves) return@LaunchedEffect
        val from = withFrameNanos { it }
        while (true) withFrameNanos { time = 6f + (it - from) / 1e9f }
    }
    val fibres by animateFloatAsState(if (poreUm < 0.3) 30f else 19f, tween(600), label = "fibres")
    val amount by animateFloatAsState(if (cloudy) 1f else .5f, tween(700), label = "particles")

    Canvas(modifier) {
        val dp = density
        val wall = size.height * .60f
        clear.forEach { d ->
            val at = (d.start + time * d.speed) % 1f
            val sway = sin((at * 3 + d.x) * 2 * PI.toFloat()) * 3 * dp
            val edge = minOf(at, 1f - at) * 7f
            drawCircle(Look.WaterLight, d.size * dp, Offset(d.x * size.width + sway, at * size.height), alpha = edge.coerceIn(0f, .85f))
        }
        dirt.take((dirt.size * amount).toInt()).forEachIndexed { i, d ->
            // falls once, then rests on the membrane and trembles a little
            val rest = wall - (d.size + 5 + (i % 3) * 6.5f) * dp
            val y = minOf(rest, -20 * dp + (time - d.start * 5f).coerceAtLeast(0f) * d.speed * size.height * 1.5f)
            drawCircle(Look.Amber, d.size * dp, Offset(d.x * size.width + sin(time * 1.4f + i) * dp, y + sin(time * 2f + i * 2) * .7f * dp))
        }
        val step = size.width / fibres
        var x = step / 2
        while (x < size.width + step) {
            drawRoundRect(Look.Paper, Offset(x - step * .38f, wall - 3 * dp), Size(step * .76f, 6 * dp), CornerRadius(3 * dp))
            x += step
        }
    }
}
