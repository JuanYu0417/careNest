package com.example.carenest.ui.bloodtest.form

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.carenest.R
import com.example.carenest.domain.model.BloodTestField
import com.example.carenest.domain.model.BloodTestGroup
import com.example.carenest.ui.bloodtest.components.MeasurementInput
import com.example.carenest.ui.bloodtest.components.TestDateSelector
import com.example.carenest.ui.bloodtest.components.titleRes
import com.example.carenest.ui.theme.CareNestTheme
import java.time.LocalDate

/** Stateful entry point used by navigation. */
@Composable
fun BloodTestFormRoute(
    onExit: () -> Unit,
    viewModel: BloodTestFormViewModel = viewModel(factory = BloodTestFormViewModel.Factory),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    // After a successful save: confirm with a short message and go back to the list.
    LaunchedEffect(uiState.isSaved) {
        if (uiState.isSaved) {
            val message = if (uiState.isEditing) R.string.msg_record_updated else R.string.msg_record_saved
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            onExit()
        }
    }

    // System back moves to the previous page; on the first page it leaves the flow.
    BackHandler(enabled = uiState.step != FormStep.DATE) { viewModel.onBack() }

    BloodTestFormScreen(
        uiState = uiState,
        onDateSelected = viewModel::onDateSelected,
        onValueChange = viewModel::onValueChange,
        onNext = viewModel::onNext,
        onBack = { if (!viewModel.onBack()) onExit() },
        onSave = viewModel::onSave,
    )
}

@Composable
fun BloodTestFormScreen(
    uiState: BloodTestFormUiState,
    onDateSelected: (LocalDate) -> Unit,
    onValueChange: (BloodTestField, String) -> Unit,
    onNext: () -> Unit,
    onBack: () -> Unit,
    onSave: () -> Unit,
) {
    val scrollState = rememberScrollState()
    // Each page starts at the top.
    LaunchedEffect(uiState.step) { scrollState.scrollTo(0) }

    Scaffold(containerColor = MaterialTheme.colorScheme.background) { innerPadding ->
        if (uiState.isLoading) {
            Box(Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
                .imePadding()
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            StepHeader(isEditing = uiState.isEditing, step = uiState.step)

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                ) {
                    when (uiState.step) {
                        FormStep.DATE -> TestDateSelector(
                            date = uiState.testDate,
                            onDateSelected = onDateSelected,
                            isError = uiState.formError == FormError.FUTURE_DATE,
                            showTitle = false,
                        )

                        FormStep.GLUCOSE -> MeasurementGroup(
                            group = BloodTestGroup.BLOOD_GLUCOSE,
                            uiState = uiState,
                            onValueChange = onValueChange,
                            showGroupTitle = false,
                        )

                        FormStep.OTHER -> {
                            MeasurementGroup(BloodTestGroup.CHOLESTEROL_AND_LIPIDS, uiState, onValueChange)
                            HorizontalDivider()
                            MeasurementGroup(BloodTestGroup.LONG_TERM_GLUCOSE_CONTROL, uiState, onValueChange)
                        }
                    }
                }
            }

            uiState.formError?.let { FormErrorText(it) }

            StepActions(
                step = uiState.step,
                isEditing = uiState.isEditing,
                isSaving = uiState.isSaving,
                onNext = onNext,
                onBack = onBack,
                onSave = onSave,
            )
        }
    }
}

@Composable
private fun StepHeader(isEditing: Boolean, step: FormStep) {
    val (titleRes, hintRes) = when (step) {
        FormStep.DATE -> R.string.step_title_date to R.string.step_hint_date
        FormStep.GLUCOSE -> R.string.step_title_glucose to R.string.step_hint_glucose
        FormStep.OTHER -> R.string.step_title_other to R.string.step_hint_other
    }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = stringResource(if (isEditing) R.string.form_title_edit else R.string.form_title_add),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = stringResource(R.string.step_of, step.number, FormStep.COUNT),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.SemiBold,
        )
        LinearProgressIndicator(
            progress = { step.number / FormStep.COUNT.toFloat() },
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp),
        )
        Text(
            text = stringResource(titleRes),
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier
                .padding(top = 8.dp)
                .semantics { heading() },
        )
        Text(
            text = stringResource(hintRes),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun MeasurementGroup(
    group: BloodTestGroup,
    uiState: BloodTestFormUiState,
    onValueChange: (BloodTestField, String) -> Unit,
    showGroupTitle: Boolean = true,
) {
    val fields = BloodTestField.entries.filter { it.group == group }
    // "Done" on the keyboard after the last field of the page.
    val lastOnPage = BloodTestField.entries.last { it.step == uiState.step }

    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
        if (showGroupTitle) {
            Text(
                text = stringResource(group.titleRes),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.semantics { heading() },
            )
        }
        fields.forEach { field ->
            MeasurementInput(
                field = field,
                value = uiState.input(field),
                onValueChange = { onValueChange(field, it) },
                error = uiState.fieldErrors[field],
                status = uiState.liveStatus(field),
                imeAction = if (field == lastOnPage) ImeAction.Done else ImeAction.Next,
            )
        }
    }
}

@Composable
private fun FormErrorText(error: FormError) {
    Text(
        text = stringResource(
            when (error) {
                FormError.NO_VALUES -> R.string.error_no_values
                FormError.FUTURE_DATE -> R.string.error_future_date
                FormError.LOAD_FAILED -> R.string.error_load_record_failed
                FormError.SAVE_FAILED -> R.string.error_save_failed
            }
        ),
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.error,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Assertive },
    )
}

@Composable
private fun StepActions(
    step: FormStep,
    isEditing: Boolean,
    isSaving: Boolean,
    onNext: () -> Unit,
    onBack: () -> Unit,
    onSave: () -> Unit,
) {
    val saveText = stringResource(if (isEditing) R.string.action_update_record else R.string.action_save_record)
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        when (step) {
            FormStep.DATE -> {
                PrimaryAction(text = stringResource(R.string.action_next), onClick = onNext)
                SecondaryAction(text = stringResource(R.string.action_cancel), onClick = onBack)
            }

            FormStep.GLUCOSE -> {
                PrimaryAction(text = saveText, onClick = onSave, enabled = !isSaving)
                OutlinedButton(
                    onClick = onNext,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 72.dp),
                    border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary),
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(stringResource(R.string.action_other_tests), style = MaterialTheme.typography.titleMedium)
                        Text(
                            stringResource(R.string.action_other_tests_desc),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
                SecondaryAction(text = stringResource(R.string.action_back), onClick = onBack)
            }

            FormStep.OTHER -> {
                PrimaryAction(text = saveText, onClick = onSave, enabled = !isSaving)
                SecondaryAction(text = stringResource(R.string.action_back), onClick = onBack)
            }
        }
    }
}

@Composable
private fun PrimaryAction(text: String, onClick: () -> Unit, enabled: Boolean = true) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 60.dp),
    ) { Text(text, style = MaterialTheme.typography.titleMedium) }
}

@Composable
private fun SecondaryAction(text: String, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 60.dp),
        border = BorderStroke(2.dp, MaterialTheme.colorScheme.outline),
    ) { Text(text, style = MaterialTheme.typography.titleMedium) }
}

@Preview(showBackground = true, heightDp = 900, name = "Page 2 – Blood glucose")
@Composable
private fun GlucosePagePreview() {
    CareNestTheme {
        BloodTestFormScreen(
            uiState = BloodTestFormUiState(
                testDate = LocalDate.of(2026, 11, 28),
                step = FormStep.GLUCOSE,
                inputs = mapOf(BloodTestField.FASTING_GLUCOSE to "6.4"),
            ),
            onDateSelected = {},
            onValueChange = { _, _ -> },
            onNext = {},
            onBack = {},
            onSave = {},
        )
    }
}
