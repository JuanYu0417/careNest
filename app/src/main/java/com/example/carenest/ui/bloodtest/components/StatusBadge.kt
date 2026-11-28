package com.example.carenest.ui.bloodtest.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.carenest.domain.model.HealthStatus
import com.example.carenest.ui.theme.CareNestTheme
import com.example.carenest.ui.theme.StatusBorderlineContainer
import com.example.carenest.ui.theme.StatusBorderlineContent
import com.example.carenest.ui.theme.StatusHighContainer
import com.example.carenest.ui.theme.StatusHighContent
import com.example.carenest.ui.theme.StatusLowContainer
import com.example.carenest.ui.theme.StatusLowContent
import com.example.carenest.ui.theme.StatusNormalContainer
import com.example.carenest.ui.theme.StatusNormalContent

private data class StatusStyle(val container: Color, val content: Color, val symbol: String)

private fun HealthStatus.style(): StatusStyle = when (this) {
    HealthStatus.NORMAL -> StatusStyle(StatusNormalContainer, StatusNormalContent, "✓")
    HealthStatus.BORDERLINE -> StatusStyle(StatusBorderlineContainer, StatusBorderlineContent, "!")
    HealthStatus.HIGH -> StatusStyle(StatusHighContainer, StatusHighContent, "▲")
    HealthStatus.LOW -> StatusStyle(StatusLowContainer, StatusLowContent, "▼")
}

/**
 * Pill showing a health status. Meaning is conveyed by text and symbol as well
 * as color, so it is readable for users with color vision deficiency.
 */
@Composable
fun StatusBadge(
    status: HealthStatus,
    modifier: Modifier = Modifier,
    label: String = stringResource(status.labelRes),
) {
    val style = status.style()
    Surface(
        modifier = modifier.clearAndSetSemantics { contentDescription = label },
        shape = RoundedCornerShape(50),
        color = style.container,
        contentColor = style.content,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(text = style.symbol, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            Text(text = label, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
        }
    }
}

@Preview
@Composable
private fun StatusBadgePreview() {
    CareNestTheme {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            HealthStatus.entries.forEach { StatusBadge(it) }
        }
    }
}
