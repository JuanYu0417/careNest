package com.example.carenest.ui.bloodtest.trend

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.carenest.R
import com.example.carenest.domain.FieldTrend
import com.example.carenest.domain.MeasurementFormat
import com.example.carenest.domain.TrendAnalyzer
import com.example.carenest.domain.model.BloodTestField
import com.example.carenest.domain.model.BloodTestRecord
import com.example.carenest.domain.model.HealthStatus
import com.example.carenest.ui.bloodtest.components.labelRes
import com.example.carenest.ui.bloodtest.components.measurementText
import com.example.carenest.ui.theme.CareNestTheme
import com.example.carenest.ui.theme.StatusBorderlineContent
import com.example.carenest.ui.theme.StatusHighContent
import com.example.carenest.ui.theme.StatusLowContent
import com.example.carenest.ui.theme.StatusNormalContainer
import com.example.carenest.ui.theme.StatusNormalContent
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import kotlin.math.max
import kotlin.math.min

private val shortDateFormatter: DateTimeFormatter = DateTimeFormatter.ofLocalizedDate(FormatStyle.SHORT)

private const val Y_TICKS = 4

internal fun HealthStatus.pointColor(): Color = when (this) {
    HealthStatus.NORMAL -> StatusNormalContent
    HealthStatus.BORDERLINE -> StatusBorderlineContent
    HealthStatus.HIGH -> StatusHighContent
    HealthStatus.LOW -> StatusLowContent
}

/**
 * Line chart of one field over time. The normal range is drawn as a shaded band
 * and each point is colored by its health status. The chart is a single
 * accessibility node; the full list of values is shown as text below it.
 */
@Composable
fun TrendChart(trend: FieldTrend, modifier: Modifier = Modifier) {
    val points = trend.points
    if (points.isEmpty()) return

    val textMeasurer = rememberTextMeasurer()
    val labelStyle = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
    val lineColor = MaterialTheme.colorScheme.primary
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val pointOutline = MaterialTheme.colorScheme.surface

    val description = stringResource(
        R.string.trend_chart_description,
        stringResource(trend.field.labelRes),
        points.size,
        points.first().date.format(shortDateFormatter),
        points.last().date.format(shortDateFormatter),
        measurementText(points.last().value, trend.field.unit),
    )

    // Y range covers every value and both band edges, with some breathing room.
    val bounds = points.map { it.value } + listOfNotNull(trend.normalRange.min, trend.normalRange.max)
    val rawMin = bounds.min()
    val rawMax = bounds.max()
    val pad = max((rawMax - rawMin) * 0.15, 0.5)
    val yMin = max(0.0, rawMin - pad)
    val yMax = rawMax + pad

    val firstDay = points.first().date.toEpochDay()
    val daySpan = points.last().date.toEpochDay() - firstDay

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(260.dp)
            .clearAndSetSemantics { contentDescription = description },
    ) {
        val yLabels = (0..Y_TICKS).map { i -> yMin + (yMax - yMin) * i / Y_TICKS }
        val yLabelLayouts = yLabels.map { textMeasurer.measure(MeasurementFormat.format(it), labelStyle) }
        val leftInset = yLabelLayouts.maxOf { it.size.width } + 12.dp.toPx()
        val firstDateLayout = textMeasurer.measure(points.first().date.format(shortDateFormatter), labelStyle)
        val lastDateLayout = textMeasurer.measure(points.last().date.format(shortDateFormatter), labelStyle)
        val bottomInset = firstDateLayout.size.height + 10.dp.toPx()
        val topInset = 12.dp.toPx()
        // Keep the last point and its date label inside the canvas.
        val rightInset = max(16.dp.toPx(), lastDateLayout.size.width / 2f)

        val plotLeft = leftInset
        val plotRight = size.width - rightInset
        val plotTop = topInset
        val plotBottom = size.height - bottomInset
        val plotWidth = plotRight - plotLeft
        val plotHeight = plotBottom - plotTop

        fun yFor(value: Double): Float =
            plotBottom - ((value - yMin) / (yMax - yMin) * plotHeight).toFloat()

        fun xFor(index: Int, date: LocalDate): Float = when {
            points.size == 1 -> plotLeft + plotWidth / 2f
            // All on the same day: spread evenly so points don't overlap.
            daySpan == 0L -> plotLeft + plotWidth * index / (points.size - 1)
            else -> plotLeft + plotWidth * ((date.toEpochDay() - firstDay).toFloat() / daySpan)
        }

        // Normal range band.
        val bandTop = yFor(min(trend.normalRange.max ?: yMax, yMax))
        val bandBottom = yFor(max(trend.normalRange.min ?: yMin, yMin))
        drawRect(
            color = StatusNormalContainer.copy(alpha = 0.55f),
            topLeft = Offset(plotLeft, bandTop),
            size = Size(plotWidth, bandBottom - bandTop),
        )

        // Grid lines and Y labels.
        yLabels.forEachIndexed { i, value ->
            val y = yFor(value)
            drawLine(gridColor, Offset(plotLeft, y), Offset(plotRight, y), strokeWidth = 1.dp.toPx())
            val layout = yLabelLayouts[i]
            drawText(
                layout,
                topLeft = Offset(leftInset - 8.dp.toPx() - layout.size.width, y - layout.size.height / 2f),
            )
        }

        // X labels: first and last date.
        val xLabelTop = plotBottom + 6.dp.toPx()
        val firstX = xFor(0, points.first().date)
        val lastX = xFor(points.lastIndex, points.last().date)
        if (points.size == 1) {
            drawText(firstDateLayout, topLeft = Offset(firstX - firstDateLayout.size.width / 2f, xLabelTop))
        } else {
            drawText(firstDateLayout, topLeft = Offset(max(0f, firstX - firstDateLayout.size.width / 2f), xLabelTop))
            drawText(lastDateLayout, topLeft = Offset(lastX - lastDateLayout.size.width / 2f, xLabelTop))
        }

        val offsets = points.mapIndexed { i, p -> Offset(xFor(i, p.date), yFor(p.value)) }

        // Line.
        if (offsets.size > 1) {
            val path = Path().apply {
                moveTo(offsets.first().x, offsets.first().y)
                offsets.drop(1).forEach { lineTo(it.x, it.y) }
            }
            drawPath(
                path = path,
                color = lineColor,
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
            )
        }

        // Points.
        offsets.forEachIndexed { i, offset ->
            drawCircle(color = pointOutline, radius = 9.dp.toPx(), center = offset)
            drawCircle(color = points[i].status.pointColor(), radius = 6.5.dp.toPx(), center = offset)
        }
    }
}

@Preview(showBackground = true, widthDp = 380)
@Composable
private fun TrendChartPreview() {
    val records = listOf(
        BloodTestRecord(id = 1, testDate = LocalDate.of(2026, 1, 10), fastingGlucose = 7.2),
        BloodTestRecord(id = 2, testDate = LocalDate.of(2026, 4, 2), fastingGlucose = 6.6),
        BloodTestRecord(id = 3, testDate = LocalDate.of(2026, 7, 15), fastingGlucose = 6.0),
        BloodTestRecord(id = 4, testDate = LocalDate.of(2026, 10, 30), fastingGlucose = 5.6),
    )
    CareNestTheme {
        TrendChart(
            trend = TrendAnalyzer.trendFor(BloodTestField.FASTING_GLUCOSE, records),
            modifier = Modifier.padding(16.dp),
        )
    }
}
