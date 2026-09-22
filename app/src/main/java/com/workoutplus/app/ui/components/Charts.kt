package com.workoutplus.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class LinePoint(val x: Float, val y: Float)

@Composable
fun LineChart(
    points: List<LinePoint>,
    modifier: Modifier = Modifier,
    lineColor: Color = MaterialTheme.colorScheme.primary,
) {
    if (points.size < 2) return
    val measurer = rememberTextMeasurer()
    val gridColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.2f)
    val labelColor = MaterialTheme.colorScheme.onSurfaceVariant
    val pointColor = lineColor

    Canvas(modifier.fillMaxWidth().height(200.dp)) {
        val padLeft = 44.dp.toPx()
        val padBottom = 24.dp.toPx()
        val padTop = 12.dp.toPx()
        val w = size.width - padLeft - 8.dp.toPx()
        val h = size.height - padBottom - padTop
        val minX = points.minOf { it.x }
        val maxX = points.maxOf { it.x }
        val minY = points.minOf { it.y }
        val maxY = points.maxOf { it.y }
        val spanX = (maxX - minX).takeIf { it > 0 } ?: 1f
        val spanY = (maxY - minY).takeIf { it > 0 } ?: 1f

        fun px(p: LinePoint) = padLeft + (p.x - minX) / spanX * w
        fun py(p: LinePoint) = padTop + h - (p.y - minY) / spanY * h

        // grid lines
        for (i in 0..4) {
            val yy = padTop + h * i / 4f
            drawLine(gridColor, Offset(padLeft, yy), Offset(padLeft + w, yy), strokeWidth = 1f)
        }
        // y labels
        for (i in 0..2) {
            val value = maxY - (maxY - minY) * i / 2f
            val layout = measurer.measure(FmtText(value), style = androidx.compose.ui.text.TextStyle(fontSize = 10.sp, color = labelColor))
            drawText(layout, topLeft = Offset(0f, padTop + h * i / 2f - layout.size.height / 2f))
        }

        val path = Path()
        points.forEachIndexed { i, p ->
            if (i == 0) path.moveTo(px(p), py(p)) else path.lineTo(px(p), py(p))
        }
        drawPath(path, lineColor, style = Stroke(width = 2.5.dp.toPx()))
        points.forEach { p ->
            drawCircle(pointColor, radius = 4.dp.toPx(), center = Offset(px(p), py(p)))
        }
    }
}

private fun FmtText(d: Float): String {
    val r = Math.round(d * 10f) / 10f
    return if (r == r.toLong().toFloat()) r.toLong().toString() else r.toString()
}

data class BarRow(val label: String, val value: Float, val color: Color)

@Composable
fun HorizontalBars(
    rows: List<BarRow>,
    modifier: Modifier = Modifier,
    annotation: (Float) -> String = { FmtText(it) },
) {
    if (rows.isEmpty()) return
    val measurer = rememberTextMeasurer()
    val labelColor = MaterialTheme.colorScheme.onSurfaceVariant
    val max = rows.maxOf { it.value }.takeIf { it > 0 } ?: 1f
    val rowHeight = 26.dp

    Canvas(modifier.fillMaxWidth().height(rowHeight * rows.size + 12.dp)) {
        val labelWidth = 120.dp.toPx()
        val valueWidth = 44.dp.toPx()
        val barMax = size.width - labelWidth - valueWidth - 8.dp.toPx()
        val rowH = rowHeight.toPx()
        rows.forEachIndexed { i, row ->
            val y = i * rowH + rowH / 2
            val layout = measurer.measure(
                row.label,
                style = androidx.compose.ui.text.TextStyle(fontSize = 11.sp, color = labelColor)
            )
            drawText(layout, topLeft = Offset(0f, y - layout.size.height / 2f))
            val barW = (row.value / max) * barMax
            drawRoundRect(
                color = row.color,
                topLeft = Offset(labelWidth, y - 7.dp.toPx()),
                size = androidx.compose.ui.geometry.Size(barW.coerceAtLeast(0f), 14.dp.toPx()),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(4.dp.toPx())
            )
            val vLayout = measurer.measure(
                annotation(row.value),
                style = androidx.compose.ui.text.TextStyle(fontSize = 10.sp, color = labelColor)
            )
            drawText(vLayout, topLeft = Offset(labelWidth + barW + 6.dp.toPx(), y - vLayout.size.height / 2f))
        }
    }
}

data class VBar(val label: String, val value: Float)

@Composable
fun VerticalBars(
    bars: List<VBar>,
    modifier: Modifier = Modifier,
    barColor: Color = MaterialTheme.colorScheme.primary,
    average: Float? = null,
) {
    if (bars.isEmpty()) return
    val measurer = rememberTextMeasurer()
    val labelColor = MaterialTheme.colorScheme.onSurfaceVariant
    val max = maxOf(bars.maxOf { it.value }, average ?: 0f).takeIf { it > 0 } ?: 1f

    Canvas(modifier.fillMaxWidth().height(200.dp)) {
        val padLeft = 40.dp.toPx()
        val padBottom = 22.dp.toPx()
        val padTop = 10.dp.toPx()
        val w = size.width - padLeft - 8.dp.toPx()
        val h = size.height - padBottom - padTop
        val slot = w / bars.size
        val barW = slot * 0.55f

        for (i in 0..4) {
            val yy = padTop + h * i / 4f
            drawLine(labelColor.copy(alpha = 0.15f), Offset(padLeft, yy), Offset(padLeft + w, yy), strokeWidth = 1f)
        }
        for (i in 0..2) {
            val value = max - max * i / 2f
            val layout = measurer.measure(FmtText(value), style = androidx.compose.ui.text.TextStyle(fontSize = 10.sp, color = labelColor))
            drawText(layout, topLeft = Offset(0f, padTop + h * i / 2f - layout.size.height / 2f))
        }

        bars.forEachIndexed { i, bar ->
            val barH = (bar.value / max) * h
            val x = padLeft + i * slot + (slot - barW) / 2
            drawRoundRect(
                color = barColor,
                topLeft = Offset(x, padTop + h - barH),
                size = androidx.compose.ui.geometry.Size(barW, barH.coerceAtLeast(0f)),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(4.dp.toPx())
            )
            val layout = measurer.measure(bar.label, style = androidx.compose.ui.text.TextStyle(fontSize = 9.sp, color = labelColor))
            drawText(layout, topLeft = Offset(x + barW / 2 - layout.size.width / 2, padTop + h + 4.dp.toPx()))
        }

        if (average != null && average > 0) {
            val yy = padTop + h - (average / max) * h
            drawLine(labelColor, Offset(padLeft, yy), Offset(padLeft + w, yy), strokeWidth = 1.5f)
        }
    }
}
