package com.example.carenest.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.carenest.R
import com.example.carenest.data.GlucoseStatus
import com.example.carenest.data.checkGlucose
import com.example.carenest.ui.theme.CareNestTheme

@Composable
fun HomeScreen(onOpenHealthInfo: () -> Unit, onOpenAbout: () -> Unit) {
    ScreenColumn(title = stringResource(R.string.app_name)) {
        Text(stringResource(R.string.home_subtitle), style = MaterialTheme.typography.bodyLarge)
        GlucoseCheckCard()
        Button(onClick = onOpenHealthInfo, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.health_info_title))
        }
        OutlinedButton(onClick = onOpenAbout, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.about_title))
        }
    }
}

/** The user types a glucose value and sees "Low", "Normal" or "High". */
@Composable
private fun GlucoseCheckCard() {
    var input by rememberSaveable { mutableStateOf("") }
    // Accept both "5.4" and "5,4". Null means the text is not a number.
    val value = input.replace(',', '.').toDoubleOrNull()

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(stringResource(R.string.glucose_title), style = MaterialTheme.typography.titleLarge)
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                label = { Text(stringResource(R.string.glucose_label)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            if (value != null) {
                val resultText = when (checkGlucose(value)) {
                    GlucoseStatus.LOW -> stringResource(R.string.status_low)
                    GlucoseStatus.NORMAL -> stringResource(R.string.status_normal)
                    GlucoseStatus.HIGH -> stringResource(R.string.status_high)
                }
                Text(
                    text = stringResource(R.string.glucose_result, resultText),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeScreenPreview() {
    CareNestTheme {
        HomeScreen(onOpenHealthInfo = {}, onOpenAbout = {})
    }
}
