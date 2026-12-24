package com.omnilink.app.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.omnilink.app.domain.model.ConnectionSession
import com.omnilink.app.domain.model.MonitoringSnapshot
import com.omnilink.app.domain.model.SecurityEvent
import com.omnilink.app.domain.model.SecuritySeverity
import com.omnilink.app.ui.components.OmniBottomNavBar
import com.omnilink.app.ui.components.OmniCard
import com.omnilink.app.ui.components.OmniCircularIconBadge
import com.omnilink.app.ui.components.OmniScreenBackground
import com.omnilink.app.ui.components.OmniStatusPill
import com.omnilink.app.ui.components.OmniTechIcon
import com.omnilink.app.ui.components.OmniTopBar
import com.omnilink.app.ui.components.OmniWaveformChart
import com.omnilink.app.ui.theme.OmniTheme
import java.util.Locale

@Composable
fun ConnectionMonitoringScreen(
    snapshot: MonitoringSnapshot,
    waveformSamples: List<Float>,
    sessions: List<ConnectionSession>,
    securityEvents: List<SecurityEvent>,
    onClearSessions: () -> Unit,
    onNavigate: (String) -> Unit
) {
    val colors = OmniTheme.colors
    val tabs = remember { listOf("Live", "History", "Alerts") }
    var selectedTab by remember { mutableIntStateOf(0) }
    var showClearDialog by remember { mutableStateOf(false) }

    OmniScreenBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            OmniTopBar(
                title = "Monitoring",
                trailing = {
                    IconButton(
                        onClick = { showClearDialog = true },
                        enabled = sessions.isNotEmpty()
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteSweep,
                            contentDescription = "Clear session history",
                            tint = if (sessions.isNotEmpty()) colors.textSecondary else colors.textMuted.copy(alpha = 0.45f)
                        )
                    }
                }
            )

            // Segmented control tabs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.surfaceCard.copy(alpha = if (colors.isDark) 0.85f else 1f))
                    .border(1.dp, colors.cardBorder, RoundedCornerShape(14.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                tabs.forEachIndexed { index, title ->
                    val isSelected = selectedTab == index
                    val textColor by animateColorAsState(
                        targetValue = if (isSelected) Color.White else colors.textSecondary,
                        animationSpec = tween(180),
                        label = "monitorTabText"
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (isSelected) {
                                    Brush.horizontalGradient(listOf(colors.electricBlue, colors.brightBlue))
                                } else {
                                    Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                                }
                            )
                            .clickable { selectedTab = index }
                            .padding(vertical = 9.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (index == 2 && securityEvents.isNotEmpty()) "$title (${securityEvents.size})" else title,
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = textColor,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                            ),
                            maxLines = 1
                        )
                    }
                }
            }

            when (selectedTab) {
                0 -> LiveMonitoringContent(
                    snapshot = snapshot,
                    waveformSamples = waveformSamples,
                    recentSessions = sessions.take(5),
                    onViewAllHistory = { selectedTab = 1 },
                    modifier = Modifier.weight(1f)
                )
                1 -> HistoryMonitoringContent(
                    sessions = sessions,
                    modifier = Modifier.weight(1f)
                )
                else -> AlertsMonitoringContent(
                    events = securityEvents,
                    modifier = Modifier.weight(1f)
                )
            }

            OmniBottomNavBar(selectedRoute = "monitoring", onNavigate = onNavigate)
        }
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            containerColor = colors.surfaceCard,
            titleContentColor = colors.textPrimary,
            textContentColor = colors.textSecondary,
            title = { Text("Clear Session History?") },
            text = { Text("All recorded connection sessions will be removed from local storage.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showClearDialog = false
                        onClearSessions()
                    }
                ) {
                    Text("Clear", color = colors.red, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text("Cancel", color = colors.textSecondary)
                }
            }
        )
    }
}

@Composable
private fun LiveMonitoringContent(
    snapshot: MonitoringSnapshot,
    waveformSamples: List<Float>,
    recentSessions: List<ConnectionSession>,
    onViewAllHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = OmniTheme.colors
    val stabilityLabel = snapshot.stabilityLabel.ifBlank { "Connection Stable" }
    val waveColor = when {
        stabilityLabel.contains("degrad", ignoreCase = true) ||
            stabilityLabel.contains("weak", ignoreCase = true) -> colors.amber
        stabilityLabel.contains("offline", ignoreCase = true) ||
            stabilityLabel.contains("error", ignoreCase = true) -> colors.red
        else -> colors.emeraldBright
    }
    val signalQualityWord = when {
        snapshot.signalPercent >= 75 -> "Good"
        snapshot.signalPercent >= 45 -> "Fair"
        snapshot.signalPercent > 0 -> "Weak"
        else -> "Idle"
    }

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Waveform card
        item {
            OmniCard(glowAccent = waveColor) {
                OmniWaveformChart(
                    samples = waveformSamples,
                    lineColor = waveColor
                )
                Spacer(modifier = Modifier.height(12.dp))
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = stabilityLabel,
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = waveColor,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "Uptime: ${formatUptime(snapshot.uptimeSeconds)}",
                        style = MaterialTheme.typography.bodySmall.copy(color = colors.textSecondary)
                    )
                }
            }
        }

        // Primary 3 metrics row (Signal, Speed Mbps, Latency ms)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricTile(
                    label = "Signal",
                    value = "${snapshot.signalPercent}%",
                    sublabel = signalQualityWord,
                    accent = colors.emeraldBright,
                    modifier = Modifier.weight(1f)
                )
                MetricTile(
                    label = "Speed",
                    value = "${String.format(Locale.US, "%.1f", snapshot.speedMbps)}",
                    sublabel = "Mbps",
                    accent = colors.cyan,
                    modifier = Modifier.weight(1f)
                )
                MetricTile(
                    label = "Latency",
                    value = "${snapshot.avgLatencyMs}",
                    sublabel = "ms",
                    accent = colors.brightBlue,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Secondary telemetry row (Active Devices, Packets/s, Battery Impact)
        item {
            OmniCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    SecondaryTelemetryItem(
                        icon = Icons.Rounded.Devices,
                        label = "Active Devices",
                        value = snapshot.activeDeviceCount.toString(),
                        tint = colors.cyan,
                        modifier = Modifier.weight(1f)
                    )
                    SecondaryTelemetryItem(
                        icon = Icons.Rounded.Speed,
                        label = "Packets/s",
                        value = snapshot.packetsPerSec.toString(),
                        tint = colors.blueViolet,
                        modifier = Modifier.weight(1f)
                    )
                    SecondaryTelemetryItem(
                        icon = Icons.Rounded.BatteryChargingFull,
                        label = "Battery Impact",
                        value = snapshot.batteryImpactLabel,
                        tint = colors.emeraldBright,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Recent Activity header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Recent Activity",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = colors.textPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                )
                if (recentSessions.isNotEmpty()) {
                    Text(
                        text = "View All",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = colors.cyan,
                            fontWeight = FontWeight.SemiBold
                        ),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onViewAllHistory)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
        }

        if (recentSessions.isEmpty()) {
            item {
                OmniCard {
                    Text(
                        text = "No recent connection activity recorded yet. Connect a device to start collecting telemetry.",
                        style = MaterialTheme.typography.bodyMedium.copy(color = colors.textSecondary)
                    )
                }
            }
        } else {
            items(recentSessions, key = { it.id }) { session ->
                val isOk = session.status.equals("ACTIVE", true) || session.status.equals("COMPLETED", true)
                OmniCard(onClick = onViewAllHistory) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OmniCircularIconBadge(
                            icon = OmniTechIcon(session.technology.name),
                            tint = if (isOk) colors.emeraldBright else colors.amber,
                            size = 38.dp
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${session.deviceName} • ${session.status.replaceFirstChar { it.uppercase() }}",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = colors.textPrimary,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${session.technology.shortName} • ${formatRelativeTime(session.startedAtEpochMs)}",
                                style = MaterialTheme.typography.bodySmall.copy(color = colors.textSecondary)
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = null,
                            tint = colors.textMuted,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HistoryMonitoringContent(
    sessions: List<ConnectionSession>,
    modifier: Modifier = Modifier
) {
    val colors = OmniTheme.colors
    if (sessions.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            OmniCard {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    OmniCircularIconBadge(
                        icon = Icons.Rounded.History,
                        tint = colors.cyan,
                        size = 54.dp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "No Session History",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = colors.textPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Completed and active device links will appear here with duration and transfer metrics.",
                        style = MaterialTheme.typography.bodySmall.copy(color = colors.textSecondary),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
        return
    }

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(sessions, key = { it.id }) { session ->
            val statusColor = when (session.status.uppercase()) {
                "ACTIVE" -> colors.emeraldBright
                "COMPLETED" -> colors.cyan
                "FAILED", "ERROR" -> colors.red
                else -> colors.amber
            }
            val durationSec = ((session.endedAtEpochMs ?: System.currentTimeMillis()) - session.startedAtEpochMs)
                .coerceAtLeast(0L) / 1000L

            OmniCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OmniCircularIconBadge(
                        icon = OmniTechIcon(session.technology.name),
                        tint = statusColor,
                        size = 42.dp
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = session.deviceName,
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = colors.textPrimary,
                                fontWeight = FontWeight.SemiBold
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${session.technology.shortName} • ${session.protocol.displayName}",
                            style = MaterialTheme.typography.bodySmall.copy(color = colors.textSecondary)
                        )
                    }
                    OmniStatusPill(text = session.status, color = statusColor)
                }
                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = colors.cardBorder.copy(alpha = 0.55f))
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Duration: ${formatUptime(durationSec)}",
                        style = MaterialTheme.typography.labelSmall.copy(color = colors.textSecondary, fontSize = 11.sp)
                    )
                    Text(
                        text = "Data: ${formatBytes(session.bytesTransferred)}",
                        style = MaterialTheme.typography.labelSmall.copy(color = colors.textSecondary, fontSize = 11.sp)
                    )
                    Text(
                        text = "Avg ${session.avgLatencyMs} ms",
                        style = MaterialTheme.typography.labelSmall.copy(color = colors.cyan, fontSize = 11.sp)
                    )
                }
                if (!session.failureReason.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = session.failureReason,
                        style = MaterialTheme.typography.bodySmall.copy(color = colors.red)
                    )
                }
            }
        }
    }
}

@Composable
private fun AlertsMonitoringContent(
    events: List<SecurityEvent>,
    modifier: Modifier = Modifier
) {
    val colors = OmniTheme.colors
    if (events.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            OmniCard(glowAccent = colors.emerald) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    OmniCircularIconBadge(
                        icon = Icons.Rounded.CheckCircle,
                        tint = colors.emeraldBright,
                        size = 54.dp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "All Clear",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = colors.textPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "No security alerts or connection anomalies recorded.",
                        style = MaterialTheme.typography.bodySmall.copy(color = colors.textSecondary),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
        return
    }

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(events, key = { it.id }) { event ->
            val sevColor = severityColor(event.severity)
            val sevIcon = when (event.severity) {
                SecuritySeverity.CRITICAL, SecuritySeverity.HIGH -> Icons.Rounded.ErrorOutline
                SecuritySeverity.MEDIUM -> Icons.Rounded.WarningAmber
                SecuritySeverity.LOW -> Icons.Rounded.Security
                SecuritySeverity.INFO -> Icons.Rounded.Info
            }
            OmniCard(
                glowAccent = if (event.severity == SecuritySeverity.CRITICAL || event.severity == SecuritySeverity.HIGH) {
                    sevColor
                } else null
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top
                ) {
                    OmniCircularIconBadge(
                        icon = sevIcon,
                        tint = sevColor,
                        size = 38.dp
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OmniStatusPill(text = event.severity.displayName, color = sevColor)
                            Text(
                                text = formatRelativeTime(event.timestampEpochMs),
                                style = MaterialTheme.typography.labelSmall.copy(color = colors.textMuted)
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = event.title,
                            style = MaterialTheme.typography.titleSmall.copy(
                                color = colors.textPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = event.description,
                            style = MaterialTheme.typography.bodySmall.copy(color = colors.textSecondary)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricTile(
    label: String,
    value: String,
    sublabel: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val colors = OmniTheme.colors
    OmniCard(modifier = modifier) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(color = colors.textSecondary)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall.copy(
                    color = accent,
                    fontWeight = FontWeight.Bold
                ),
                maxLines = 1
            )
            Text(
                text = sublabel,
                style = MaterialTheme.typography.labelSmall.copy(color = colors.textMuted)
            )
        }
    }
}

@Composable
private fun SecondaryTelemetryItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    tint: Color,
    modifier: Modifier = Modifier
) {
    val colors = OmniTheme.colors
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(CircleShape)
                .background(tint.copy(alpha = if (colors.isDark) 0.16f else 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(16.dp)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge.copy(
                color = colors.textPrimary,
                fontWeight = FontWeight.Bold
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(color = colors.textMuted),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
internal fun severityColor(severity: SecuritySeverity): Color {
    val colors = OmniTheme.colors
    return when (severity) {
        SecuritySeverity.CRITICAL, SecuritySeverity.HIGH -> colors.red
        SecuritySeverity.MEDIUM -> colors.amber
        SecuritySeverity.LOW -> colors.cyan
        SecuritySeverity.INFO -> colors.emeraldBright
    }
}

private fun formatUptime(totalSeconds: Long): String {
    val s = totalSeconds.coerceAtLeast(0L)
    val days = s / 86400
    val hours = (s % 86400) / 3600
    val mins = (s % 3600) / 60
    val secs = s % 60
    return when {
        days > 0 -> "${days}d ${hours}h"
        hours > 0 -> "${hours}h ${mins}m"
        mins > 0 -> "${mins}m ${secs}s"
        else -> "${secs}s"
    }
}

private fun formatBytes(bytes: Long): String {
    val b = bytes.coerceAtLeast(0L)
    return when {
        b >= 1_000_000_000L -> String.format(Locale.US, "%.2f GB", b / 1_000_000_000.0)
        b >= 1_000_000L -> String.format(Locale.US, "%.1f MB", b / 1_000_000.0)
        b >= 1_000L -> String.format(Locale.US, "%.1f KB", b / 1_000.0)
        else -> "$b B"
    }
}
