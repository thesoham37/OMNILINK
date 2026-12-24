package com.omnilink.app.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Laptop
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Nfc
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SignalCellularAlt
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.omnilink.app.domain.model.ConnectionState
import com.omnilink.app.domain.model.ConnectivityTechnology
import com.omnilink.app.domain.model.DeviceRecord
import com.omnilink.app.domain.model.HardwareAvailability
import com.omnilink.app.domain.model.HardwareCheckItem
import com.omnilink.app.domain.model.MonitoringSnapshot
import com.omnilink.app.domain.model.RadioState
import com.omnilink.app.ui.components.OmniBottomNavBar
import com.omnilink.app.ui.components.OmniCard
import com.omnilink.app.ui.components.OmniCircularIconBadge
import com.omnilink.app.ui.components.OmniDeviceIcon
import com.omnilink.app.ui.components.OmniGlowingStatusRing
import com.omnilink.app.ui.components.OmniPrimaryButton
import com.omnilink.app.ui.components.OmniScreenBackground
import com.omnilink.app.ui.components.OmniStatusPill
import com.omnilink.app.ui.components.OmniTopBar
import com.omnilink.app.ui.theme.OmniTheme
import java.util.Locale

@Composable
fun HomeDashboardScreen(
    devices: List<DeviceRecord>,
    radioStates: Map<ConnectivityTechnology, RadioState>,
    monitoringSnapshot: MonitoringSnapshot,
    hardwareSummary: List<HardwareCheckItem>,
    onNavigate: (String) -> Unit,
    onDeviceClick: (String) -> Unit,
    onOpenHardwareChecker: () -> Unit,
    onOpenConnections: () -> Unit,
    onOpenSecurity: () -> Unit,
    onOpenComputer: () -> Unit
) {
    val colors = OmniTheme.colors
    val connectedCount = remember(devices) {
        devices.count { it.connectionState == ConnectionState.CONNECTED }
    }
    val ringProgress = if (devices.isNotEmpty()) {
        (connectedCount.toFloat() / devices.size.toFloat()).coerceIn(0.08f, 1f)
    } else {
        0.15f
    }

    val coreHardware = remember(hardwareSummary) {
        hardwareSummary.filter { !it.technology.requiresExternalHardware }
    }
    val availableHardwareCount = remember(coreHardware) {
        coreHardware.count { it.availability == HardwareAvailability.AVAILABLE }
    }

    val wifiState = radioStates[ConnectivityTechnology.WIFI]
    val btState = radioStates[ConnectivityTechnology.BLUETOOTH_CLASSIC]
        ?: radioStates[ConnectivityTechnology.BLE]
    val cellularState = radioStates[ConnectivityTechnology.CELLULAR_4G_5G]
    val nfcState = radioStates[ConnectivityTechnology.NFC]

    OmniScreenBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            OmniTopBar(
                title = "OMNILINK",
                trailing = {
                    IconButton(onClick = onOpenComputer) {
                        Icon(
                            imageVector = Icons.Rounded.Laptop,
                            contentDescription = "Desktop Link",
                            tint = colors.cyan
                        )
                    }
                    IconButton(onClick = onOpenSecurity) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = "Security Centre",
                            tint = colors.emerald
                        )
                    }
                }
            )

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Status pill + Hero glowing ring
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        OmniStatusPill(
                            text = "System Ready",
                            color = colors.emerald,
                            leadingIcon = Icons.Rounded.CheckCircle
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        OmniGlowingStatusRing(
                            title = "$connectedCount Connected",
                            subtitle = "${devices.size} Total Devices",
                            statusColor = if (connectedCount > 0) colors.emerald else colors.cyan,
                            progress = ringProgress,
                            showCheck = true,
                            size = 204.dp
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            MiniTelemetryChip(
                                label = "Speed",
                                value = "${String.format(Locale.US, "%.0f", monitoringSnapshot.speedMbps)} Mbps"
                            )
                            MiniTelemetryChip(
                                label = "Latency",
                                value = "${monitoringSnapshot.avgLatencyMs} ms"
                            )
                            MiniTelemetryChip(
                                label = "Signal",
                                value = "${monitoringSnapshot.signalPercent}%"
                            )
                        }
                    }
                }

                // 2x2 Quick Radio Status Grid
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            QuickRadioTile(
                                title = "Wi-Fi",
                                status = wifiState?.statusLabel ?: "Checking",
                                isActive = wifiState?.isEnabled == true,
                                icon = Icons.Rounded.Wifi,
                                accent = colors.cyan,
                                onClick = onOpenConnections,
                                modifier = Modifier.weight(1f)
                            )
                            QuickRadioTile(
                                title = "Bluetooth",
                                status = btState?.statusLabel ?: "Checking",
                                isActive = btState?.isEnabled == true,
                                icon = Icons.Rounded.Bluetooth,
                                accent = colors.brightBlue,
                                onClick = onOpenConnections,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            QuickRadioTile(
                                title = "Internet",
                                status = cellularState?.statusLabel ?: "4G/5G",
                                isActive = cellularState?.isEnabled == true,
                                icon = Icons.Rounded.SignalCellularAlt,
                                accent = colors.emerald,
                                onClick = onOpenConnections,
                                modifier = Modifier.weight(1f)
                            )
                            QuickRadioTile(
                                title = "NFC",
                                status = nfcState?.statusLabel ?: "Ready",
                                isActive = nfcState?.isEnabled == true && nfcState.isAvailable,
                                icon = Icons.Rounded.Nfc,
                                accent = colors.amber,
                                onClick = onOpenConnections,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // Quick ecosystem row
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        EcosystemShortcutCard(
                            title = "Hardware",
                            subtitle = if (coreHardware.isNotEmpty()) "$availableHardwareCount/${coreHardware.size} OK" else "Check",
                            icon = Icons.Rounded.Memory,
                            accent = colors.cyan,
                            onClick = onOpenHardwareChecker,
                            modifier = Modifier.weight(1f)
                        )
                        EcosystemShortcutCard(
                            title = "Security",
                            subtitle = "Encrypted",
                            icon = Icons.Rounded.Shield,
                            accent = colors.emerald,
                            onClick = onOpenSecurity,
                            modifier = Modifier.weight(1f)
                        )
                        EcosystemShortcutCard(
                            title = "Desktop",
                            subtitle = "Link PC",
                            icon = Icons.Rounded.Laptop,
                            accent = colors.blueViolet,
                            onClick = onOpenComputer,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // My Devices section header + horizontal carousel
                item {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "My Devices",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = colors.textPrimary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                            Row(
                                modifier = Modifier
                                    .clip(MaterialTheme.shapes.small)
                                    .clickable { onNavigate("devices") }
                                    .padding(horizontal = 6.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "View All",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        color = colors.cyan,
                                        fontWeight = FontWeight.Medium
                                    )
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                    contentDescription = "View all devices",
                                    tint = colors.cyan,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        if (devices.isEmpty()) {
                            Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                                OmniCard {
                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        OmniCircularIconBadge(
                                            icon = Icons.Rounded.Radar,
                                            tint = colors.cyan,
                                            size = 44.dp
                                        )
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Text(
                                            text = "No devices paired yet",
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                color = colors.textPrimary,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "Scan nearby Wi-Fi, Bluetooth, and USB devices.",
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                color = colors.textSecondary
                                            )
                                        )
                                        Spacer(modifier = Modifier.height(12.dp))
                                        OmniPrimaryButton(
                                            text = "Discover Devices",
                                            onClick = { onNavigate("discovery") }
                                        )
                                    }
                                }
                            }
                        } else {
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 20.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(
                                    items = devices,
                                    key = { it.id }
                                ) { device ->
                                    DashboardDeviceCard(
                                        device = device,
                                        onClick = { onDeviceClick(device.id) }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            OmniBottomNavBar(
                selectedRoute = "home",
                onNavigate = onNavigate
            )
        }
    }
}

@Composable
private fun MiniTelemetryChip(label: String, value: String) {
    val colors = OmniTheme.colors
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = "$label ",
            style = MaterialTheme.typography.labelSmall.copy(color = colors.textMuted)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelSmall.copy(
                color = colors.textPrimary,
                fontWeight = FontWeight.SemiBold
            )
        )
    }
}

@Composable
private fun QuickRadioTile(
    title: String,
    status: String,
    isActive: Boolean,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = OmniTheme.colors
    OmniCard(
        modifier = modifier,
        onClick = onClick,
        glowAccent = if (isActive) accent else null
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OmniCircularIconBadge(
                icon = icon,
                tint = if (isActive) accent else colors.textMuted,
                size = 38.dp
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        color = colors.textPrimary,
                        fontWeight = FontWeight.SemiBold
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = status,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = if (isActive) accent else colors.textSecondary,
                        fontWeight = FontWeight.Medium
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun EcosystemShortcutCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = OmniTheme.colors
    OmniCard(
        modifier = modifier,
        onClick = onClick
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            OmniCircularIconBadge(
                icon = icon,
                tint = accent,
                size = 36.dp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge.copy(
                    color = colors.textPrimary,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = colors.textSecondary,
                    fontSize = 11.sp
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun DashboardDeviceCard(
    device: DeviceRecord,
    onClick: () -> Unit
) {
    val colors = OmniTheme.colors
    val stateColor = when (device.connectionState) {
        ConnectionState.CONNECTED -> colors.emerald
        ConnectionState.CONNECTING, ConnectionState.PAIRING -> colors.cyan
        ConnectionState.AVAILABLE -> colors.brightBlue
        ConnectionState.ERROR -> colors.red
        ConnectionState.DISCONNECTED -> colors.textMuted
    }

    OmniCard(
        modifier = Modifier.width(152.dp),
        onClick = onClick,
        glowAccent = if (device.connectionState == ConnectionState.CONNECTED) colors.cyan else null
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            OmniCircularIconBadge(
                icon = OmniDeviceIcon(device.category.name),
                tint = techAccentColor(device.primaryTechnology),
                size = 38.dp
            )
            if (device.isDemoSample) {
                OmniStatusPill(
                    text = "DEMO",
                    color = colors.amber
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = device.name,
            style = MaterialTheme.typography.titleSmall.copy(
                color = colors.textPrimary,
                fontWeight = FontWeight.SemiBold
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(3.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(stateColor)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = device.connectionState.displayName,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = stateColor,
                    fontWeight = FontWeight.Medium
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = device.primaryTechnology.shortName,
            style = MaterialTheme.typography.labelSmall.copy(
                color = colors.textMuted
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
