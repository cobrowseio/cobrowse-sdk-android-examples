package io.cobrowse.sample.compose.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.cobrowse.sample.compose.CobrowseSessionDelegate
import io.cobrowse.sample.core.R
import io.cobrowse.sample.data.SessionLatency
import io.cobrowse.sample.data.lastAliveText
import io.cobrowse.sample.data.latencyText

/**
 * Shows how responsive the current Cobrowse.io session is as a colored indicator, and
 * the session metrics in a popup when clicked.
 *
 * The SDK updates the session and its metrics in place. Compose skips a composable whose
 * parameters are the same objects as before, so the composables below read them from
 * [CobrowseSessionDelegate] rather than take them as parameters.
 */
@Composable
fun SessionStatusItem() {
    var showMetrics by remember { mutableStateOf(false) }

    ListItem(
        leadingContent = {
            Icon(painterResource(R.drawable.ic_speed), contentDescription = null)
        },
        headlineContent = { Text(stringResource(R.string.settings_item_session_status)) },
        supportingContent = {
            Text(stringResource(R.string.settings_item_session_status_summary))
        },
        trailingContent = {
            Box {
                SessionLatencyIndicator()
                DropdownMenu(
                    expanded = showMetrics,
                    onDismissRequest = { showMetrics = false },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    ProvideTextStyle(MaterialTheme.typography.bodyLarge) {
                        SessionMetrics()
                    }
                }
            }
        },
        modifier = Modifier.clickable { showMetrics = true }
    )
}

@Composable
private fun SessionLatencyIndicator() {
    val latency = SessionLatency.of(
        CobrowseSessionDelegate.current,
        CobrowseSessionDelegate.metrics
    )
    val description = stringResource(latency.description)

    Box(
        modifier = Modifier
            .size(24.dp)
            .background(color = colorResource(latency.color), shape = CircleShape)
            .semantics { contentDescription = description }
    )
}

@Composable
private fun SessionMetrics() {
    val session = CobrowseSessionDelegate.current
    val metrics = CobrowseSessionDelegate.metrics
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .width(300.dp)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = stringResource(R.string.session_metrics_title),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 6.dp),
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        if (session?.isActive == true) {
            SessionMetric(
                name = stringResource(R.string.session_metrics_latency),
                value = metrics.latencyText(context)
            )
            SessionMetric(
                name = stringResource(R.string.session_metrics_last_alive),
                value = metrics.lastAliveText(context)
            )
        } else {
            Text(
                text = stringResource(R.string.session_metrics_no_active_session),
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun SessionMetric(name: String, value: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(text = name, fontWeight = FontWeight.Bold)
        Text(text = value, modifier = Modifier.weight(1f), textAlign = TextAlign.End)
    }
}
