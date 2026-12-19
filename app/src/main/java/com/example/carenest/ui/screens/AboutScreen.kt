package com.example.carenest.ui.screens

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.example.carenest.R
import com.example.carenest.ui.ScreenColumn
import com.example.carenest.ui.theme.CareNestTheme

@Composable
fun AboutScreen(onBack: () -> Unit) {
    ScreenColumn(title = stringResource(R.string.about_title), onBack = onBack) {
        Text(stringResource(R.string.about_body), style = MaterialTheme.typography.bodyLarge)
        Text(stringResource(R.string.disclaimer), style = MaterialTheme.typography.bodyLarge)
    }
}

@Preview(showBackground = true)
@Composable
private fun AboutScreenPreview() {
    CareNestTheme {
        AboutScreen(onBack = {})
    }
}
