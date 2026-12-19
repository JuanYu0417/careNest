package com.example.carenest.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.carenest.R
import com.example.carenest.ui.ScreenColumn
import com.example.carenest.data.GlucoseEntry
import com.example.carenest.data.GlucoseStatus
import com.example.carenest.data.checkGlucose
import com.example.carenest.ui.theme.CareNestTheme
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@Composable
fun HomeScreen(
    onOpenHealthInfo: () -> Unit,
    onOpenAbout: () -> Unit,
    viewModel: HomeViewModel = viewModel(factory = HomeViewModel.Factory),
) {
    val history by viewModel.history.collectAsStateWithLifecycle()
    HomeContent(history, viewModel::save, viewModel::clearAll, onOpenHealthInfo, onOpenAbout)
}

/** The screen without the ViewModel, so it can be shown in a Preview. */
@Composable
private fun HomeContent(
    history: List<GlucoseEntry>,
    onSave: (Double) -> Unit,
    onClearAll: () -> Unit,
    onOpenHealthInfo: () -> Unit,
    onOpenAbout: () -> Unit,
) {
    ScreenColumn(title = stringResource(R.string.app_name)) {
        Text(stringResource(R.string.home_subtitle), style = MaterialTheme.typography.bodyLarge)
        GlucoseCheckCard(onSave)
        SavedResults(history, onClearAll)
        Button(onClick = onOpenHealthInfo, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.health_info_title))
        }
        OutlinedButton(onClick = onOpenAbout, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.about_title))
        }
    }
}

/** The user types a glucose value, sees "Low", "Normal" or "High", and can save it. */
@Composable
private fun GlucoseCheckCard(onSave: (Double) -> Unit) {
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
                Text(
                    text = stringResource(R.string.glucose_result, statusText(value)),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
            Button(
                onClick = {
                    if (value != null) onSave(value)
                    input = ""
                },
                enabled = value != null,
                modifier = Modifier.padding(top = 8.dp),
            ) {
                Text(stringResource(R.string.save))
            }
        }
    }
}

/** List of saved results, newest first: "5.4 mmol/L – Normal – 19.12.2026 14.32". */
@Composable
private fun SavedResults(history: List<GlucoseEntry>, onClearAll: () -> Unit) {
    var showConfirm by rememberSaveable { mutableStateOf(false) }

    Text(stringResource(R.string.saved_results_title), style = MaterialTheme.typography.titleLarge)
    if (history.isEmpty()) {
        Text(stringResource(R.string.no_saved_results), style = MaterialTheme.typography.bodyLarge)
    }
    history.forEach { entry ->
        Text(
            text = stringResource(R.string.saved_row, entry.value.toString(), statusText(entry.value), formatSavedAt(entry.savedAt)),
            style = MaterialTheme.typography.bodyLarge,
        )
    }
    if (history.isNotEmpty()) {
        OutlinedButton(onClick = { showConfirm = true }) {
            Text(stringResource(R.string.clear_all))
        }
    }

    // Deleting cannot be undone, so ask first.
    if (showConfirm) {
        AlertDialog(
            onDismissRequest = { showConfirm = false },
            title = { Text(stringResource(R.string.clear_all_title)) },
            text = { Text(stringResource(R.string.clear_all_message)) },
            confirmButton = {
                TextButton(onClick = {
                    onClearAll()
                    showConfirm = false
                }) { Text(stringResource(R.string.clear_all)) }
            },
            dismissButton = {
                TextButton(onClick = { showConfirm = false }) { Text(stringResource(R.string.cancel)) }
            },
        )
    }
}

@Composable
private fun statusText(value: Double): String = when (checkGlucose(value)) {
    GlucoseStatus.LOW -> stringResource(R.string.status_low)
    GlucoseStatus.NORMAL -> stringResource(R.string.status_normal)
    GlucoseStatus.HIGH -> stringResource(R.string.status_high)
}

/** Shows the save time in the phone's own date format and time zone. */
private fun formatSavedAt(millis: Long): String =
    DateTimeFormatter.ofLocalizedDateTime(FormatStyle.SHORT)
        .format(Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()))

@Preview(showBackground = true)
@Composable
private fun HomeScreenPreview() {
    CareNestTheme {
        HomeContent(
            history = listOf(GlucoseEntry(5.4, 1_766_150_000_000), GlucoseEntry(6.8, 1_766_000_000_000)),
            onSave = {},
            onClearAll = {},
            onOpenHealthInfo = {},
            onOpenAbout = {},
        )
    }
}
