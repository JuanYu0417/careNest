package com.example.carenest.ui.bloodtest.trend

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.carenest.R
import com.example.carenest.domain.FieldTrend
import com.example.carenest.domain.MeasurementFormat
import com.example.carenest.domain.TrendAnalyzer
import com.example.carenest.domain.TrendAssessment
import com.example.carenest.domain.TrendChange
import com.example.carenest.domain.TrendDirection
import com.example.carenest.domain.TrendPoint
import com.example.carenest.domain.model.BloodTestField
import com.example.carenest.domain.model.BloodTestRecord
import com.example.carenest.domain.model.HealthStatus
import com.example.carenest.ui.bloodtest.components.StatusBadge
import com.example.carenest.ui.bloodtest.components.labelRes
import com.example.carenest.ui.bloodtest.components.referenceRes
import com.example.carenest.ui.bloodtest.components.shortLabelRes
import com.example.carenest.ui.bloodtest.components.toDisplayText
import com.example.carenest.ui.theme.CareNestTheme
import java.time.LocalDate
import kotlin.math.abs

/** Stateful entry point used by navigation. */
@Composable
fun BloodTestTrendRoute(
    onBack: () -> Unit,
    viewModel: BloodTestTrendViewModel = viewModel(factory = BloodTestTrendViewModel.Factory),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    BloodTestTrendScreen(
        uiState = uiState,
        onFieldSelected = viewModel::onFieldSelected,
        onBack = onBack,
    )
}

@Composable
fun BloodTestTrendScreen(
    uiState: BloodTestTrendUiState,
    onFieldSelected: (BloodTestField) -> Unit,
    onBack: () -> Unit,
) {
    Scaffold(containerColor = MaterialTheme.colorScheme.background) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = innerPadding.calculateTopPadding() + 8.dp,
                bottom = innerPadding.calculateBottomPadding() + 24.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item(key = "header") { Header(onBack = onBack) }

            val trend = uiState.trend
            when {
                uiState.isLoading -> item(key = "loading") {
                    Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }

                trend == null -> item(key = "empty") { EmptyTrend() }

                else -> {
                    item(key = "chooser") {
                        FieldChooser(
                            fields = uiState.availableFields,
                            selected = uiState.selectedField,
                            onFieldSelected = onFieldSelected,
                        )
                    }
                    item(key = "summary") { SummaryCard(trend) }
                    item(key = "chart") { ChartCard(trend) }
                    item(key = "history_title") { HistoryTitle(count = trend.points.size) }
                    // Newest first, like the records list.
                    items(trend.points.asReversed(), key = { "point_${it.recordId}" }) { point ->
                        HistoryRow(point = point, unit = trend.field.unit)
                    }
                }
            }

            item(key = "disclaimer") {
                Text(
                    text = stringResource(R.string.disclaimer),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp),
                )
            }
        }
    }
}

@Composable
private fun Header(onBack: () -> Unit) {
    Column {
        TextButton(onClick = onBack, modifier = Modifier.heightIn(min = 48.dp)) {
            Text("←  " + stringResource(R.string.action_back), style = MaterialTheme.typography.titleMedium)
        }
        Column(modifier = Modifier.padding(horizontal = 4.dp)) {
            Text(
                text = stringResource(R.string.trend_title),
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.semantics { heading() },
            )
            Text(
                text = stringResource(R.string.trend_subtitle),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp),
            )
        }
    }
}

@Composable
private fun FieldChooser(
    fields: List<BloodTestField>,
    selected: BloodTestField?,
    onFieldSelected: (BloodTestField) -> Unit,
) {
    Column(modifier = Modifier.padding(horizontal = 4.dp)) {
        Text(
            text = stringResource(R.string.trend_choose_test),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(bottom = 8.dp),
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            fields.forEach { field ->
                FilterChip(
                    selected = field == selected,
                    onClick = { onFieldSelected(field) },
                    label = {
                        Text(stringResource(field.shortLabelRes), style = MaterialTheme.typography.labelLarge)
                    },
                    modifier = Modifier.heightIn(min = 48.dp),
                )
            }
        }
    }
}

@Composable
private fun SummaryCard(trend: FieldTrend) {
    val latest = trend.latest ?: return
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = stringResource(trend.field.labelRes),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.semantics { heading() },
            )
            Text(
                text = stringResource(trend.field.referenceRes),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 14.dp))

            Text(
                text = stringResource(R.string.trend_latest),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "${MeasurementFormat.format(latest.value)} ${trend.field.unit}",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                )
                StatusBadge(latest.status)
            }
            Text(
                text = latest.date.toDisplayText(),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            val change = trend.change
            if (change != null) {
                ChangeRow(change = change, unit = trend.field.unit, modifier = Modifier.padding(top = 16.dp))
            } else {
                Text(
                    text = stringResource(R.string.trend_one_point),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 16.dp),
                )
            }
        }
    }
}

@Composable
private fun ChangeRow(change: TrendChange, unit: String, modifier: Modifier = Modifier) {
    val arrow = when (change.direction) {
        TrendDirection.UP -> "↑"
        TrendDirection.DOWN -> "↓"
        TrendDirection.SAME -> "→"
    }
    val sign = when (change.direction) {
        TrendDirection.UP -> "+"
        TrendDirection.DOWN -> "−"
        TrendDirection.SAME -> "±"
    }
    // Reuse the status palette so "good" and "bad" look the same as elsewhere in the app.
    val (assessmentRes, assessmentStatus) = when (change.assessment) {
        TrendAssessment.IMPROVING -> R.string.trend_improving to HealthStatus.NORMAL
        TrendAssessment.WORSENING -> R.string.trend_worsening to HealthStatus.HIGH
        TrendAssessment.STEADY -> R.string.trend_steady to null
    }

    Column(modifier = modifier) {
        Text(
            text = stringResource(R.string.trend_change_since, change.previous.date.toDisplayText()),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "$arrow $sign${MeasurementFormat.format(abs(change.difference))} $unit",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
            )
            if (assessmentStatus != null) {
                StatusBadge(status = assessmentStatus, label = stringResource(assessmentRes))
            } else {
                Text(
                    text = stringResource(assessmentRes),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun ChartCard(trend: FieldTrend) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(modifier = Modifier.padding(start = 8.dp, end = 12.dp, top = 16.dp, bottom = 16.dp)) {
            TrendChart(trend = trend)
            Text(
                text = stringResource(R.string.trend_normal_band),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 12.dp, top = 8.dp),
            )
        }
    }
}

@Composable
private fun HistoryTitle(count: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 4.dp, end = 4.dp, top = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.trend_history),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .weight(1f)
                .semantics { heading() },
        )
        Text(
            text = pluralStringResource(R.plurals.trend_measurements, count, count),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun HistoryRow(point: TrendPoint, unit: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Same dot color as in the chart, to link the two.
            Surface(shape = CircleShape, color = point.status.pointColor(), modifier = Modifier.size(14.dp)) {}
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = point.date.toDisplayText(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = "${MeasurementFormat.format(point.value)} $unit",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }
            StatusBadge(point.status)
        }
    }
}

@Composable
private fun EmptyTrend() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Text(
                text = stringResource(R.string.trend_empty_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            Text(
                text = stringResource(R.string.trend_empty_body),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(top = 4.dp),
            )
        }
    }
}

@Preview(showBackground = true, heightDp = 1600)
@Composable
private fun BloodTestTrendScreenPreview() {
    val records = listOf(
        BloodTestRecord(id = 1, testDate = LocalDate.of(2026, 1, 10), fastingGlucose = 7.2, ldlCholesterol = 3.4),
        BloodTestRecord(id = 2, testDate = LocalDate.of(2026, 4, 2), fastingGlucose = 6.6),
        BloodTestRecord(id = 3, testDate = LocalDate.of(2026, 7, 15), fastingGlucose = 6.0, hba1c = 5.9),
        BloodTestRecord(id = 4, testDate = LocalDate.of(2026, 10, 30), fastingGlucose = 5.6, ldlCholesterol = 2.8),
    )
    CareNestTheme {
        BloodTestTrendScreen(
            uiState = BloodTestTrendUiState(
                isLoading = false,
                availableFields = TrendAnalyzer.measuredFields(records),
                selectedField = BloodTestField.FASTING_GLUCOSE,
                trend = TrendAnalyzer.trendFor(BloodTestField.FASTING_GLUCOSE, records),
            ),
            onFieldSelected = {},
            onBack = {},
        )
    }
}
