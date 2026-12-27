package com.northfield.studsheet.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.northfield.studsheet.data.local.JobEntity
import com.northfield.studsheet.domain.JobTakeoffSummary
import com.northfield.studsheet.ui.theme.TabularMetricLarge
import java.util.Locale

@Composable
fun WorkbenchSummaryHeader(
    summary: JobTakeoffSummary?,
    isPro: Boolean,
    onOpenJobSwitcher: () -> Unit,
    onQuickAddRoom: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                OutlinedButton(
                    onClick = onOpenJobSwitcher,
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .testTag("job_selector_button"),
                ) {
                    Icon(Icons.Outlined.FolderOpen, contentDescription = "Switch Job")
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = summary?.jobName ?: "StudSheet Takeoff",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(Modifier.width(8.dp))
                if (isPro) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                    ) {
                        Text(
                            text = "PRO",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                    Spacer(Modifier.width(6.dp))
                }
                FilledTonalButton(
                    onClick = onQuickAddRoom,
                    modifier = Modifier.testTag("add_room_button"),
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = "Add Room")
                    Spacer(Modifier.width(4.dp))
                    Text("Room")
                }
            }

            Spacer(Modifier.height(10.dp))
            SummaryMetricRow(summary = summary)
        }
    }
}

@Composable
private fun SummaryMetricRow(summary: JobTakeoffSummary?) {
    val isLargeFont = LocalDensity.current.fontScale >= 1.25f
    val sheetsVal = "${summary?.totalSheets ?: 0}"
    val mudVal = String.format(Locale.US, "%.1f", summary?.totalMudGallons ?: 0.0)
    val studsVal = "${summary?.totalStuds ?: 0}"
    val costVal = "$${String.format(Locale.US, "%.0f", summary?.totalCost?.totalCost ?: 0.0)}"
    if (isLargeFont) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MatrixMetricTile("SHEETS", sheetsVal, Modifier.weight(1f).testTag("metric_total_sheets"))
                MatrixMetricTile("MUD GAL", mudVal, Modifier.weight(1f).testTag("metric_total_mud"))
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MatrixMetricTile("STUDS", studsVal, Modifier.weight(1f).testTag("metric_total_studs"))
                MatrixMetricTile("EST COST", costVal, Modifier.weight(1f))
            }
        }
    } else {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            MatrixMetricTile("SHEETS", sheetsVal, Modifier.weight(1f).testTag("metric_total_sheets"))
            MatrixMetricTile("MUD GAL", mudVal, Modifier.weight(1f).testTag("metric_total_mud"))
            MatrixMetricTile("STUDS", studsVal, Modifier.weight(1f).testTag("metric_total_studs"))
            MatrixMetricTile("EST COST", costVal, Modifier.weight(1f))
        }
    }
}

@Composable
fun MatrixMetricTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
    ) {
        Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            AnimatedContent(targetState = value, label = "metric_roll") { target ->
                Text(
                    text = target,
                    style = TabularMetricLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
fun JobSwitcherDialog(
    jobs: List<JobEntity>,
    activeJobId: String,
    onSelectJob: (String) -> Unit,
    onCreateJob: (String, String) -> Unit,
    onDeleteActiveJob: () -> Unit,
    onDismiss: () -> Unit,
) {
    var newJobName by rememberSaveable { mutableStateOf("") }
    var newClientName by rememberSaveable { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Takeoff Jobs") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                jobs.forEach { job ->
                    JobListItemCard(
                        job = job,
                        selected = job.id == activeJobId,
                        onClick = {
                            onSelectJob(job.id)
                            onDismiss()
                        },
                    )
                }

                Spacer(Modifier.height(4.dp))
                OutlinedTextField(
                    value = newJobName,
                    onValueChange = { newJobName = it },
                    label = { Text("New Job Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = newClientName,
                    onValueChange = { newClientName = it },
                    label = { Text("Client / GC (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (newJobName.isNotBlank()) {
                        onCreateJob(newJobName, newClientName)
                    }
                    onDismiss()
                },
            ) {
                Text(if (newJobName.isNotBlank()) "Create Job" else "Done")
            }
        },
        dismissButton = {
            if (jobs.size > 1) {
                TextButton(
                    onClick = {
                        onDeleteActiveJob()
                        onDismiss()
                    },
                ) {
                    Text("Delete Current", color = MaterialTheme.colorScheme.error)
                }
            } else {
                TextButton(onClick = onDismiss) {
                    Text("Close")
                }
            }
        },
    )
}

@Composable
private fun JobListItemCard(
    job: JobEntity,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = if (selected) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceVariant
        },
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(
                text = job.name,
                style = MaterialTheme.typography.titleSmall,
                color = if (selected) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
            )
            if (job.clientName.isNotBlank()) {
                Text(
                    text = job.clientName,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (selected) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                )
            }
        }
    }
}
