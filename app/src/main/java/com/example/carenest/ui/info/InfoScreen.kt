package com.example.carenest.ui.info

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.carenest.R
import com.example.carenest.ui.theme.CareNestTheme

/** Static "About CareNest" screen. */
@Composable
fun InfoScreen(onBack: () -> Unit) {
    Scaffold(containerColor = MaterialTheme.colorScheme.background) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(innerPadding)
                .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            TextButton(onClick = onBack, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(stringResource(R.string.action_back_with_icon), style = MaterialTheme.typography.titleMedium)
            }
            Column(modifier = Modifier.padding(horizontal = 4.dp)) {
                Text(
                    text = stringResource(R.string.info_title),
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.semantics { heading() },
                )
                Text(
                    text = stringResource(R.string.info_subtitle),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }

            InfoSection(titleRes = R.string.info_what_title, bodyRes = listOf(R.string.info_what_body))
            InfoSection(
                titleRes = R.string.info_features_title,
                bodyRes = listOf(
                    R.string.info_feature_records,
                    R.string.info_feature_status,
                    R.string.info_feature_trends,
                    R.string.info_feature_learn,
                ),
            )
            InfoSection(titleRes = R.string.info_source_title, bodyRes = listOf(R.string.info_source_body))
            InfoSection(titleRes = R.string.info_privacy_title, bodyRes = listOf(R.string.info_privacy_body))
            InfoSection(
                titleRes = R.string.info_important_title,
                bodyRes = listOf(R.string.disclaimer),
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
            )
        }
    }
}

@Composable
private fun InfoSection(
    @StringRes titleRes: Int,
    bodyRes: List<Int>,
    containerColor: Color = MaterialTheme.colorScheme.surface,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = stringResource(titleRes),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.semantics { heading() },
            )
            bodyRes.forEach { res ->
                Text(text = stringResource(res), style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}

@Preview(showBackground = true, heightDp = 1300)
@Composable
private fun InfoScreenPreview() {
    CareNestTheme {
        InfoScreen(onBack = {})
    }
}
