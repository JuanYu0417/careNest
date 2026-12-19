package com.example.carenest.ui.bloodtest.list

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.carenest.R
import com.example.carenest.domain.model.BloodTestRecord
import com.example.carenest.ui.bloodtest.components.BloodTestRecordCard
import com.example.carenest.ui.bloodtest.components.toDisplayText
import com.example.carenest.ui.theme.CareNestTheme
import java.time.LocalDate

/**
 * Stateful entry point used by navigation.
 *
 * @param savedMessage message passed back by the form after saving, or null.
 */
@Composable
fun BloodTestListRoute(
    onAddRecord: () -> Unit,
    onEditRecord: (Long) -> Unit,
    onViewTrends: () -> Unit,
    savedMessage: SavedMessage?,
    onSavedMessageShown: () -> Unit,
    viewModel: BloodTestListViewModel = viewModel(factory = BloodTestListViewModel.Factory),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                BloodTestListEvent.RecordDeleted ->
                    snackbarHostState.showSnackbar(context.getString(R.string.msg_record_deleted))
            }
        }
    }

    LaunchedEffect(savedMessage) {
        if (savedMessage != null) {
            onSavedMessageShown()
            snackbarHostState.showSnackbar(context.getString(savedMessage.textRes))
        }
    }

    BloodTestListScreen(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onAddRecord = onAddRecord,
        onEditRecord = onEditRecord,
        onDeleteRecord = viewModel::onDeleteRecord,
        onViewTrends = onViewTrends,
    )
}

/** Confirmation shown after returning from the form. */
enum class SavedMessage(val textRes: Int) {
    SAVED(R.string.msg_record_saved),
    UPDATED(R.string.msg_record_updated),
}

@Composable
fun BloodTestListScreen(
    uiState: BloodTestListUiState,
    snackbarHostState: SnackbarHostState,
    onAddRecord: () -> Unit,
    onEditRecord: (Long) -> Unit,
    onDeleteRecord: (Long) -> Unit,
    onViewTrends: () -> Unit,
) {
    var pendingDeleteId by rememberSaveable { mutableStateOf<Long?>(null) }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = innerPadding.calculateTopPadding() + 16.dp,
                bottom = innerPadding.calculateBottomPadding() + 24.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item(key = "header") { Header() }

            item(key = "add") {
                Button(
                    onClick = onAddRecord,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 64.dp),
                ) {
                    Text("+  " + stringResource(R.string.action_add_record), style = MaterialTheme.typography.titleMedium)
                }
            }

            if (uiState.records.isNotEmpty()) {
                item(key = "trends") {
                    OutlinedButton(
                        onClick = onViewTrends,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 64.dp),
                        border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary),
                    ) {
                        Text("📈  " + stringResource(R.string.action_view_trends), style = MaterialTheme.typography.titleMedium)
                    }
                }
            }

            item(key = "records_title") { RecordsTitle(count = uiState.records.size) }

            when {
                uiState.isLoading -> item(key = "loading") {
                    Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }

                uiState.records.isEmpty() -> item(key = "empty") { EmptyRecords() }

                else -> items(uiState.records, key = { it.id }) { record ->
                    BloodTestRecordCard(
                        record = record,
                        onEdit = { onEditRecord(record.id) },
                        onDelete = { pendingDeleteId = record.id },
                        modifier = Modifier.animateItem(),
                    )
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

    // Deleting is permanent, so always ask first.
    val recordToDelete = uiState.records.find { it.id == pendingDeleteId }
    if (recordToDelete != null) {
        AlertDialog(
            onDismissRequest = { pendingDeleteId = null },
            title = { Text(stringResource(R.string.delete_dialog_title), style = MaterialTheme.typography.headlineSmall) },
            text = {
                Text(
                    stringResource(R.string.delete_dialog_body, recordToDelete.testDate.toDisplayText()),
                    style = MaterialTheme.typography.bodyLarge,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteRecord(recordToDelete.id)
                        pendingDeleteId = null
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                ) { Text(stringResource(R.string.action_delete), style = MaterialTheme.typography.titleMedium) }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteId = null }) {
                    Text(stringResource(R.string.action_cancel), style = MaterialTheme.typography.titleMedium)
                }
            },
        )
    }
}

@Composable
private fun Header() {
    Column(modifier = Modifier.padding(horizontal = 4.dp)) {
        Text(
            text = stringResource(R.string.blood_test_title),
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.semantics { heading() },
        )
        Text(
            text = stringResource(R.string.blood_test_subtitle),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}

@Composable
private fun RecordsTitle(count: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 4.dp, end = 4.dp, top = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.records_title),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .weight(1f)
                .semantics { heading() },
        )
        if (count > 0) {
            Text(
                text = stringResource(R.string.records_count, count),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun EmptyRecords() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Text(
                text = stringResource(R.string.records_empty_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            Text(
                text = stringResource(R.string.records_empty_body),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(top = 4.dp),
            )
        }
    }
}

@Preview(showBackground = true, heightDp = 1400)
@Composable
private fun BloodTestListScreenPreview() {
    CareNestTheme {
        BloodTestListScreen(
            uiState = BloodTestListUiState(
                isLoading = false,
                records = listOf(
                    BloodTestRecord(
                        id = 1,
                        testDate = LocalDate.of(2026, 10, 2),
                        totalCholesterol = 4.6,
                        ldlCholesterol = 2.7,
                        hdlCholesterol = 0.9,
                        triglycerides = 2.5,
                        fastingGlucose = 5.4,
                        postMealGlucose = 8.1,
                        hba1c = 5.5,
                    ),
                ),
            ),
            snackbarHostState = remember { SnackbarHostState() },
            onAddRecord = {},
            onEditRecord = {},
            onDeleteRecord = {},
            onViewTrends = {},
        )
    }
}
