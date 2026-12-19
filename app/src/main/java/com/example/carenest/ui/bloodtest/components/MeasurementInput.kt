package com.example.carenest.ui.bloodtest.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.carenest.R
import com.example.carenest.domain.MeasurementFormat
import com.example.carenest.domain.model.BloodTestField
import com.example.carenest.domain.model.HealthStatus
import com.example.carenest.ui.bloodtest.form.FieldError
import com.example.carenest.ui.theme.CareNestTheme

/**
 * One measurement row:
 *
 *   Triglycerides            [  1.5  ]
 *   mmol/L
 *   Normal: below 1.7 mmol/L   ✓ Normal
 */
@Composable
fun MeasurementInput(
    field: BloodTestField,
    value: String,
    onValueChange: (String) -> Unit,
    error: FieldError?,
    status: HealthStatus?,
    modifier: Modifier = Modifier,
    imeAction: ImeAction = ImeAction.Next,
) {
    val label = stringResource(field.labelRes)
    val unit = field.unitText()
    val accessibilityLabel = stringResource(R.string.measurement_input_description, label, unit)

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = unit,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                // The visible label sits to the left, so give TalkBack its own label.
                modifier = Modifier
                    .width(136.dp)
                    .semantics { contentDescription = accessibilityLabel },
                textStyle = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                ),
                singleLine = true,
                isError = error != null,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Decimal,
                    imeAction = imeAction,
                ),
            )
        }

        if (error != null) {
            Text(
                text = when (error) {
                    FieldError.INVALID_NUMBER -> stringResource(R.string.error_invalid_number)
                    FieldError.OUT_OF_RANGE -> stringResource(
                        R.string.error_out_of_range,
                        MeasurementFormat.format(field.minValid),
                        MeasurementFormat.format(field.maxValid),
                        unit,
                    )
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(top = 6.dp),
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = stringResource(field.referenceRes),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f),
            )
            if (status != null) StatusBadge(status)
        }
    }
}

@Preview(showBackground = true, widthDp = 380)
@Composable
private fun MeasurementInputPreview() {
    CareNestTheme {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            MeasurementInput(
                field = BloodTestField.TRIGLYCERIDES,
                value = "1.5",
                onValueChange = {},
                error = null,
                status = HealthStatus.NORMAL,
            )
            MeasurementInput(
                field = BloodTestField.POST_MEAL_GLUCOSE,
                value = "",
                onValueChange = {},
                error = null,
                status = null,
            )
            MeasurementInput(
                field = BloodTestField.HBA1C,
                value = "65",
                onValueChange = {},
                error = FieldError.OUT_OF_RANGE,
                status = null,
            )
        }
    }
}
