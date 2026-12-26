/*
 * Calculator for Android
 * SPDX-License-Identifier: GPL-3.0-or-later
 * Copyright holders are listed in COPYRIGHT.
 */

package xyz.serenitty.calculator.feature.mathnotes

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.roundToLong
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

/** Graph of one "y = …" line. Drag to move, pinch to zoom. */
@Composable
internal fun NoteGraph(modifier: Modifier, graph: LineResult.Graph, radianMode: Boolean) {
  // doubles: far from zero a float can't tell grid lines apart any more
  var view by remember { mutableStateOf(GraphView(0.0, 0.0, 0.0)) }
  var size by remember { mutableStateOf(IntSize.Zero) }
  val points by
    produceState(emptyList<GraphPoint?>(), graph.expression, view, size, radianMode) {
      if (size.width == 0 || view.unitsPerPx == 0.0) return@produceState
      // let a drag settle, the old curve moves with it meanwhile
      delay(SAMPLE_DELAY_MS)
      value =
        withContext(Dispatchers.Default) {
          val samples =
            (0..SAMPLES).map { index ->
              val x =
                view.centerX +
                  (index.toDouble() * size.width / SAMPLES - size.width / 2.0) * view.unitsPerPx
              evaluateGraph(graph.expression, x, radianMode)?.let { GraphPoint(x, it) }
            }
          splitAtPoles(samples, size.height * view.unitsPerPx) { x ->
            evaluateGraph(graph.expression, x, radianMode)
          }
        }
    }
  val colors = MaterialTheme.colorScheme
  val labelStyle = MaterialTheme.typography.labelSmall.copy(color = colors.onSurfaceVariant)
  // the default of 8 is less than the labels of one graph, each drag would lay them out again
  val measurer = rememberTextMeasurer(cacheSize = 64)

  Column(modifier) {
    Text(graph.label, style = MaterialTheme.typography.labelLarge, color = colors.onSurfaceVariant)
    Canvas(
      Modifier.fillMaxWidth()
        .height(GRAPH_HEIGHT)
        .clip(MaterialTheme.shapes.large)
        .background(colors.surfaceContainerHigh)
        .onSizeChanged {
          size = it
          if (view.unitsPerPx == 0.0 && it.width > 0) {
            view = view.copy(unitsPerPx = DEFAULT_SPAN / it.width)
          }
        }
        .pointerInput(Unit) {
          detectTransformGestures { _, pan, zoom, _ ->
            val unitsPerPx = view.unitsPerPx
            view =
              GraphView(
                centerX = (view.centerX - pan.x * unitsPerPx).coerceIn(-MAX_CENTER, MAX_CENTER),
                centerY = (view.centerY + pan.y * unitsPerPx).coerceIn(-MAX_CENTER, MAX_CENTER),
                unitsPerPx = (unitsPerPx / zoom).coerceIn(MIN_UNITS_PER_PX, MAX_UNITS_PER_PX),
              )
          }
        }
    ) {
      if (view.unitsPerPx == 0.0) return@Canvas
      val transform = GraphTransform(view, this.size.width, this.size.height)
      val step = niceStep(view.unitsPerPx * labelStyle.fontSize.toPx() * GRID_SPACING_EMS)
      val xs = gridValues(transform.left, transform.right, step)
      val ys = gridValues(transform.bottom, transform.top, step)
      drawGrid(transform, xs, ys, step, colors.outlineVariant, colors.outline)
      xs
        .filter { abs(it) > step / 2 }
        .forEach { x ->
          val at = transform.toScreen(x, 0.0)
          val text = measurer.measure(label(x), labelStyle)
          val y = at.y.coerceAtMost(this.size.height - text.size.height).coerceAtLeast(0f)
          drawText(text, topLeft = Offset(at.x + 2f, y))
        }
      ys
        .filter { abs(it) > step / 2 }
        .forEach { y ->
          val at = transform.toScreen(0.0, y)
          val text = measurer.measure(label(y), labelStyle)
          val x = (at.x + 2f).coerceAtMost(this.size.width - text.size.width).coerceAtLeast(2f)
          drawText(text, topLeft = Offset(x, at.y))
        }
      drawCurve(transform, points, colors.primary)
    }
  }
}

private data class GraphView(val centerX: Double, val centerY: Double, val unitsPerPx: Double)

internal data class GraphPoint(val x: Double, val y: Double)

private class GraphTransform(view: GraphView, val width: Float, val height: Float) {
  private val centerX = view.centerX
  private val centerY = view.centerY
  private val unitsPerPx = view.unitsPerPx
  val left = centerX - width / 2 * unitsPerPx
  val right = centerX + width / 2 * unitsPerPx
  val bottom = centerY - height / 2 * unitsPerPx
  val top = centerY + height / 2 * unitsPerPx

  fun screenX(x: Double) = width / 2 + (x - centerX) / unitsPerPx

  fun screenY(y: Double) = height / 2 - (y - centerY) / unitsPerPx

  fun toScreen(x: Double, y: Double) = Offset(screenX(x).toFloat(), screenY(y).toFloat())
}

/** Multiples of [step] between [from] and [to], counted by index so every line moves forward. */
private fun gridValues(from: Double, to: Double, step: Double): List<Double> {
  val first = ceil(from / step).toLong()
  val last = floor(to / step).toLong()
  return if (last - first > MAX_GRID_LINES) emptyList() else (first..last).map { it * step }
}

private fun DrawScope.drawGrid(
  transform: GraphTransform,
  xs: List<Double>,
  ys: List<Double>,
  step: Double,
  grid: Color,
  axis: Color,
) {
  xs.forEach { x ->
    val screenX = transform.toScreen(x, 0.0).x
    drawLine(
      if (abs(x) < step / 2) axis else grid,
      Offset(screenX, 0f),
      Offset(screenX, size.height),
    )
  }
  ys.forEach { y ->
    val screenY = transform.toScreen(0.0, y).y
    drawLine(
      if (abs(y) < step / 2) axis else grid,
      Offset(0f, screenY),
      Offset(size.width, screenY),
    )
  }
}

/**
 * Breaks the line at poles, as at the middle of 1/x: where two samples are more than [viewHeight]
 * apart and halving the interval never brings the jump down. A steep or curved but continuous
 * stretch shrinks with each halving and stays whole.
 */
internal suspend fun splitAtPoles(
  samples: List<GraphPoint?>,
  viewHeight: Double,
  evaluate: suspend (Double) -> Double?,
): List<GraphPoint?> {
  val result = mutableListOf<GraphPoint?>()
  samples.forEachIndexed { index, point ->
    val previous = samples.getOrNull(index - 1)
    val pole =
      if (point == null || previous == null) false
      else abs(point.y - previous.y) > viewHeight && isPole(previous, point, viewHeight, evaluate)
    if (pole) result += null
    result += point
  }
  return result
}

/**
 * Follows the larger half of the jump down [POLE_DEPTH] halvings at most. A continuous stretch
 * either drops under [viewHeight] or keeps shrinking; a pole's jump stays or grows.
 */
private suspend fun isPole(
  from: GraphPoint,
  to: GraphPoint,
  viewHeight: Double,
  evaluate: suspend (Double) -> Double?,
): Boolean {
  var left = from
  var right = to
  var jump = abs(to.y - from.y)
  var contracting = false
  var depth = 0
  while (depth < POLE_DEPTH && jump > viewHeight) {
    val x = (left.x + right.x) / 2
    val middle = GraphPoint(x, evaluate(x) ?: return true)
    // the half with the bigger jump holds the pole, if there is one
    if (abs(middle.y - left.y) >= abs(right.y - middle.y)) right = middle else left = middle
    val halfJump = abs(right.y - left.y)
    contracting = halfJump < jump * CONTRACTION
    jump = halfJump
    depth++
  }
  return jump > viewHeight && !contracting
}

private fun DrawScope.drawCurve(
  transform: GraphTransform,
  points: List<GraphPoint?>,
  color: Color,
) {
  val path = Path()
  var last: Pair<Double, Double>? = null
  // segments are clipped to a margin around the canvas: steep lines stay, huge values can't
  // overflow the float coordinates of the path
  val margin = CLIP_MARGIN.toPx().toDouble()
  points.zipWithNext().forEach { (from, to) ->
    if (from == null || to == null) return@forEach
    val segment =
      clip(
        transform.screenX(from.x),
        transform.screenY(from.y),
        transform.screenX(to.x),
        transform.screenY(to.y),
        -margin,
        size.width + margin,
        -margin,
        size.height + margin,
      ) ?: return@forEach
    val start = segment.first
    if (start != last) path.moveTo(start.first.toFloat(), start.second.toFloat())
    path.lineTo(segment.second.first.toFloat(), segment.second.second.toFloat())
    last = segment.second
  }
  drawPath(path, color, style = Stroke(width = CURVE_WIDTH.toPx()))
}

/** Liang–Barsky: the part of the segment inside the box, null when none is. */
internal fun clip(
  x1: Double,
  y1: Double,
  x2: Double,
  y2: Double,
  left: Double,
  right: Double,
  top: Double,
  bottom: Double,
): Pair<Pair<Double, Double>, Pair<Double, Double>>? {
  val dx = x2 - x1
  val dy = y2 - y1
  var enter = 0.0
  var exit = 1.0
  val edges = listOf(-dx to x1 - left, dx to right - x1, -dy to y1 - top, dy to bottom - y1)
  var outside = false
  for ((p, q) in edges) {
    when {
      // parallel to this edge: inside or outside along the whole length
      p == 0.0 -> outside = outside || q < 0
      p < 0 -> enter = maxOf(enter, q / p)
      else -> exit = minOf(exit, q / p)
    }
  }
  return if (outside || enter > exit) null
  else (x1 + enter * dx to y1 + enter * dy) to (x1 + exit * dx to y1 + exit * dy)
}

/** 1, 2 or 5 times a power of ten, the nearest at or above [raw]. */
internal fun niceStep(raw: Double): Double {
  val power = 10.0.pow(floor(log10(raw)))
  return NICE_STEPS.first { it * power >= raw } * power
}

internal fun label(value: Double): String {
  val rounded = (value * LABEL_ROUNDING).roundToLong() / LABEL_ROUNDING.toDouble()
  return if (rounded == floor(rounded)) rounded.toLong().toString() else rounded.toString()
}

private val GRAPH_HEIGHT = 260.dp
private val CURVE_WIDTH = 3.dp
private val CLIP_MARGIN = 8.dp
private const val POLE_DEPTH = 10
// a line halves its jump with each halving, anything near that is continuous
private const val CONTRACTION = 0.75
private const val SAMPLES = 200
private const val SAMPLE_DELAY_MS = 120L
private const val DEFAULT_SPAN = 20.0
// in font sizes, so the labels keep their distance with large text
private const val GRID_SPACING_EMS = 4.2
private const val MIN_UNITS_PER_PX = 1e-5
private const val MAX_UNITS_PER_PX = 1e4
private const val MAX_CENTER = 1e9
private const val MAX_GRID_LINES = 200
private const val LABEL_ROUNDING = 1_000_000
private val NICE_STEPS = listOf(1.0, 2.0, 5.0, 10.0)
