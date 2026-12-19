package com.example.carenest.ui.healthinfo

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.fromHtml
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.carenest.R
import com.example.carenest.domain.model.BloodTestField
import com.example.carenest.domain.model.HealthInfoError
import com.example.carenest.domain.model.HealthTopic
import com.example.carenest.ui.bloodtest.components.shortLabelRes
import com.example.carenest.ui.components.EmptyMessageCard
import com.example.carenest.ui.components.ErrorMessageCard
import com.example.carenest.ui.components.LoadingIndicator
import com.example.carenest.ui.theme.CareNestTheme

/** Stateful entry point used by navigation. */
@Composable
fun HealthInfoRoute(
    onBack: () -> Unit,
    viewModel: HealthInfoViewModel = viewModel(factory = HealthInfoViewModel.Factory),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    HealthInfoScreen(
        uiState = uiState,
        onFieldSelected = viewModel::onFieldSelected,
        onRetry = viewModel::onRetry,
        onBack = onBack,
    )
}

@Composable
fun HealthInfoScreen(
    uiState: HealthInfoUiState,
    onFieldSelected: (BloodTestField) -> Unit,
    onRetry: () -> Unit,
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

            item(key = "chooser") {
                FieldChooser(selected = uiState.selectedField, onFieldSelected = onFieldSelected)
            }

            when (val topics = uiState.topics) {
                HealthTopicsState.Loading -> item(key = "loading") {
                    LoadingIndicator(message = stringResource(R.string.health_info_loading))
                }

                is HealthTopicsState.Error -> item(key = "error") {
                    ErrorMessageCard(
                        title = stringResource(R.string.health_info_error_title),
                        message = stringResource(topics.error.messageRes),
                        onRetry = onRetry,
                    )
                }

                HealthTopicsState.Empty -> item(key = "empty") {
                    EmptyMessageCard(
                        title = stringResource(R.string.health_info_empty_title),
                        message = stringResource(R.string.health_info_empty_body),
                    )
                }

                is HealthTopicsState.Success -> {
                    item(key = "count") {
                        Text(
                            text = pluralStringResource(R.plurals.health_info_articles, topics.topics.size, topics.topics.size),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 4.dp),
                        )
                    }
                    items(topics.topics, key = { "${uiState.selectedField}_${it.title}" }) { topic ->
                        HealthTopicCard(topic = topic)
                    }
                }
            }

            item(key = "source") {
                Text(
                    text = stringResource(R.string.health_info_source),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 4.dp),
                )
            }
            item(key = "disclaimer") {
                Text(
                    text = stringResource(R.string.disclaimer),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 4.dp),
                )
            }
        }
    }
}

private val HealthInfoError.messageRes: Int
    get() = when (this) {
        HealthInfoError.NO_CONNECTION -> R.string.health_info_error_no_connection
        HealthInfoError.SERVER_ERROR -> R.string.health_info_error_server
        HealthInfoError.UNEXPECTED -> R.string.health_info_error_unexpected
    }

@Composable
private fun Header(onBack: () -> Unit) {
    Column {
        TextButton(onClick = onBack, modifier = Modifier.heightIn(min = 48.dp)) {
            Text(stringResource(R.string.action_back_with_icon), style = MaterialTheme.typography.titleMedium)
        }
        Column(modifier = Modifier.padding(horizontal = 4.dp)) {
            Text(
                text = stringResource(R.string.health_info_title),
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.semantics { heading() },
            )
            Text(
                text = stringResource(R.string.health_info_subtitle),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp),
            )
        }
    }
}

@Composable
private fun FieldChooser(
    selected: BloodTestField,
    onFieldSelected: (BloodTestField) -> Unit,
) {
    Column(modifier = Modifier.padding(horizontal = 4.dp)) {
        Text(
            text = stringResource(R.string.health_info_choose_test),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(bottom = 8.dp),
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            BloodTestField.entries.forEach { field ->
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
private fun HealthTopicCard(topic: HealthTopic) {
    val uriHandler = LocalUriHandler.current
    val linkColor = MaterialTheme.colorScheme.primary
    val summary = remember(topic.summaryHtml, linkColor) {
        AnnotatedString.fromHtml(
            htmlString = topic.summaryHtml,
            linkStyles = TextLinkStyles(SpanStyle(color = linkColor, textDecoration = TextDecoration.Underline)),
        )
    }
    var expanded by rememberSaveable(topic.title) { mutableStateOf(false) }
    var isTruncated by remember(topic.title) { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = topic.title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.semantics { heading() },
            )
            if (summary.isNotBlank()) {
                Text(
                    text = summary,
                    style = MaterialTheme.typography.bodyLarge,
                    maxLines = if (expanded) Int.MAX_VALUE else COLLAPSED_LINES,
                    overflow = TextOverflow.Ellipsis,
                    onTextLayout = { if (!expanded) isTruncated = it.hasVisualOverflow },
                    modifier = Modifier.padding(top = 8.dp),
                )
                if (expanded || isTruncated) {
                    TextButton(
                        onClick = { expanded = !expanded },
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Text(
                            stringResource(if (expanded) R.string.health_info_show_less else R.string.health_info_show_more),
                            style = MaterialTheme.typography.titleMedium,
                        )
                    }
                }
            }
            if (topic.url != null) {
                OutlinedButton(
                    // No browser installed is the only realistic failure; nothing useful to do then.
                    onClick = { runCatching { uriHandler.openUri(topic.url) } },
                    modifier = Modifier
                        .padding(top = 8.dp)
                        .fillMaxWidth()
                        .heightIn(min = 56.dp),
                    border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary),
                ) {
                    Text(stringResource(R.string.health_info_read_full), style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}

private const val COLLAPSED_LINES = 6

@Preview(showBackground = true, heightDp = 1200)
@Composable
private fun HealthInfoScreenPreview() {
    CareNestTheme {
        HealthInfoScreen(
            uiState = HealthInfoUiState(
                selectedField = BloodTestField.HBA1C,
                topics = HealthTopicsState.Success(
                    listOf(
                        HealthTopic(
                            title = "Hemoglobin A1C (HbA1c) Test",
                            summaryHtml = "<h3>What is an HbA1c test?</h3><p>An HbA1c test is a blood test that " +
                                "shows what your average blood sugar level was over the past two to three months.</p>",
                            url = "https://medlineplus.gov/lab-tests/hemoglobin-a1c-hba1c-test/",
                        ),
                    ),
                ),
            ),
            onFieldSelected = {},
            onRetry = {},
            onBack = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun HealthInfoScreenErrorPreview() {
    CareNestTheme {
        HealthInfoScreen(
            uiState = HealthInfoUiState(topics = HealthTopicsState.Error(HealthInfoError.NO_CONNECTION)),
            onFieldSelected = {},
            onRetry = {},
            onBack = {},
        )
    }
}
