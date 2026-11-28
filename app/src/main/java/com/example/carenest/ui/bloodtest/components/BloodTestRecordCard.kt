package com.example.carenest.ui.bloodtest.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.carenest.R
import com.example.carenest.domain.HealthEvaluator
import com.example.carenest.domain.MeasurementFormat
import com.example.carenest.domain.model.BloodTestField
import com.example.carenest.domain.model.BloodTestRecord
import com.example.carenest.ui.theme.CareNestTheme
import java.time.LocalDate

@Composable
fun BloodTestRecordCard(
    record: BloodTestRecord,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val statuses = HealthEvaluator.evaluate(record)
    val overall = statuses.values.maxOrNull()

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            // Header: date + overall status
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = record.testDate.toDisplayText(),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.semantics { heading() },
                    )
                }
            }
            if (overall != null) {
                StatusBadge(
                    status = overall,
                    label = stringResource(R.string.overall_status, stringResource(overall.labelRes)),
                    modifier = Modifier.padding(top = 10.dp),
                )
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 14.dp))

            // Measurements
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                BloodTestField.entries.forEach { field ->
                    MetricRow(field = field, record = record)
                }
            }

            // Actions
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedButton(
                    onClick = onEdit,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 56.dp),
                    border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary),
                ) {
                    Text("✎  " + stringResource(R.string.action_edit), style = MaterialTheme.typography.labelLarge)
                }
                OutlinedButton(
                    onClick = onDelete,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 56.dp),
                    border = BorderStroke(2.dp, MaterialTheme.colorScheme.error),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                ) {
                    Text("✕  " + stringResource(R.string.action_delete), style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun MetricRow(field: BloodTestField, record: BloodTestRecord) {
    val value = record.valueOf(field)
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(field.shortLabelRes),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = if (value != null) "${MeasurementFormat.format(value)} ${field.unit}"
                else stringResource(R.string.not_measured),
                style = if (value != null) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyLarge,
                fontWeight = if (value != null) FontWeight.Bold else FontWeight.Normal,
                color = if (value != null) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (value != null) StatusBadge(HealthEvaluator.evaluate(field, value))
    }
}

@Preview(showBackground = true, widthDp = 380)
@Composable
private fun BloodTestRecordCardPreview() {
    CareNestTheme {
        BloodTestRecordCard(
            record = BloodTestRecord(
                id = 1,
                testDate = LocalDate.of(2026, 11, 20),
                totalCholesterol = 5.4,
                ldlCholesterol = 3.2,
                hdlCholesterol = 1.4,
                triglycerides = 1.5,
                fastingGlucose = 6.3,
                hba1c = 5.9,
            ),
            onEdit = {},
            onDelete = {},
            modifier = Modifier.padding(16.dp),
        )
    }
}
