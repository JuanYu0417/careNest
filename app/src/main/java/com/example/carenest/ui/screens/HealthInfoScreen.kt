package com.example.carenest.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.fromHtml
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.carenest.R
import com.example.carenest.ui.ScreenColumn
import com.example.carenest.data.HealthArticle

@Composable
fun HealthInfoScreen(onBack: () -> Unit, viewModel: HealthInfoViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ScreenColumn(title = stringResource(R.string.health_info_title), onBack = onBack) {
        when (uiState.loadState) {
            LoadState.LOADING -> {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
                Text(stringResource(R.string.loading))
            }

            LoadState.NO_DATA -> Text(stringResource(R.string.no_data))

            LoadState.ERROR -> {
                Text(stringResource(R.string.error_loading))
                Button(onClick = viewModel::loadArticles) {
                    Text(stringResource(R.string.retry))
                }
            }

            LoadState.SUCCESS -> uiState.articles.forEach { ArticleCard(it) }
        }
        Text(stringResource(R.string.source), style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun ArticleCard(article: HealthArticle) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(article.title, style = MaterialTheme.typography.titleLarge)
            // The summary from the API is simple HTML (paragraphs, lists).
            Text(AnnotatedString.fromHtml(article.summary), style = MaterialTheme.typography.bodyMedium)
        }
    }
}
