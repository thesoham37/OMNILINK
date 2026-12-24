package com.omnilink.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.SignalCellularAlt
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Usb
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.omnilink.app.domain.model.CommunicationProtocol
import com.omnilink.app.domain.model.ConnectivityTechnology
import com.omnilink.app.domain.model.DiscoveryEvent
import com.omnilink.app.domain.model.DiscoveryScanState
import com.omnilink.app.ui.components.OmniBottomNavBar
import com.omnilink.app.ui.components.OmniCard
import com.omnilink.app.ui.components.OmniCircularIconBadge
import com.omnilink.app.ui.components.OmniDeviceIcon
import com.omnilink.app.ui.components.OmniPrimaryButton
import com.omnilink.app.ui.components.OmniRadarScanner
import com.omnilink.app.ui.components.OmniScreenBackground
import com.omnilink.app.ui.components.OmniStatusPill
import com.omnilink.app.ui.components.OmniTopBar
import com.omnilink.app.ui.theme.OmniTheme

@Composable
fun DeviceDiscoveryScreen(
    scanState: DiscoveryScanState,
    discoveries: List<DiscoveryEvent>,
    onStartScan: () -> Unit,
    onStopScan: () -> Unit,
    onSaveDiscovery: (DiscoveryEvent) -> Unit,
    onBack: () -> Unit,
    onNavigate: (String) -> Unit
) {
    val colors = OmniTheme.colors

    val counts = remember(discoveries) {
        var bt = 0
        var wifi = 0
        var services = 0
        var usb = 0
        discoveries.forEach { event ->
            when {
                event.technology in setOf(
                    ConnectivityTechnology.USB_C,
                    ConnectivityTechnology.USB_OTG,
                    ConnectivityTechnology.ETHERNET_ADAPTER
                ) -> usb++
                event.technology in setOf(
                    ConnectivityTechnology.BLUETOOTH_CLASSIC,
                    ConnectivityTechnology.BLE,
                    ConnectivityTechnology.GATT
                ) -> bt++
                event.protocol in setOf(
                    CommunicationProtocol.MDNS,
                    CommunicationProtocol.DNS_SD,
                    CommunicationProtocol.UPNP,
                    CommunicationProtocol.DLNA,
                    CommunicationProtocol.ONVIF
                ) || event.technology in setOf(
                    ConnectivityTechnology.NFC,
                    ConnectivityTechnology.UWB,
                    ConnectivityTechnology.INFRARED
                ) -> services++
                else -> wifi++
            }
        }
        DiscoveryBucketCounts(bt = bt, wifi = wifi, services = services, usb = usb)
    }

    OmniScreenBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            OmniTopBar(
                title = "Discover Devices",
                onBack = onBack
            )

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Radar scanner & dynamic status text
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        OmniRadarScanner(
                            isScanning = scanState.isScanning,
                            size = 196.dp
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = if (scanState.isScanning) "Scanning for devices..." else "Ready to scan",
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = colors.textPrimary,
                                fontWeight = FontWeight.SemiBold
                            ),
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = scanState.statusMessage.ifBlank {
                                "Looking for nearby devices via Wi-Fi, Bluetooth and more..."
                            },
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = colors.textSecondary
                            ),
                            textAlign = TextAlign.Center
                        )
                    }
                }

                // 4 category summary count rows matching reference board
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        DiscoveryCategoryCountRow(
                            title = "Bluetooth Devices",
                            count = counts.bt,
                            icon = Icons.Rounded.Bluetooth,
                            accent = colors.blueViolet
                        )
                        DiscoveryCategoryCountRow(
                            title = "Wi-Fi Devices",
                            count = counts.wifi,
                            icon = Icons.Rounded.Wifi,
                            accent = colors.cyan
                        )
                        DiscoveryCategoryCountRow(
                            title = "Nearby Services",
                            count = counts.services,
                            icon = Icons.Rounded.Radar,
                            accent = colors.amber
                        )
                        DiscoveryCategoryCountRow(
                            title = "USB Devices",
                            count = counts.usb,
                            icon = Icons.Rounded.Usb,
                            accent = colors.emerald
                        )
                    }
                }

                if (discoveries.isNotEmpty()) {
                    item {
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Discovered Devices",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    color = colors.textPrimary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                            OmniStatusPill(
                                text = "${discoveries.size} found",
                                color = colors.cyan
                            )
                        }
                    }

                    items(
                        items = discoveries,
                        key = { it.id }
                    ) { event ->
                        DiscoveryEventCard(
                            event = event,
                            onSave = { onSaveDiscovery(event) }
                        )
                    }
                } else {
                    item {
                        OmniCard {
                            Text(
                                text = if (scanState.isScanning) {
                                    "Listening for broadcasts across active radios..."
                                } else {
                                    "Tap \"Start Scan\" below to discover nearby Bluetooth, Wi-Fi, mDNS, and USB devices."
                                },
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = colors.textSecondary
                                ),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(8.dp)) }
            }

            // Bottom scan button + nav bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp)
            ) {
                OmniPrimaryButton(
                    text = if (scanState.isScanning) "Stop Scan" else "Start Scan",
                    icon = if (scanState.isScanning) Icons.Rounded.Stop else Icons.Rounded.Radar,
                    onClick = if (scanState.isScanning) onStopScan else onStartScan,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            OmniBottomNavBar(
                selectedRoute = "discovery",
                onNavigate = onNavigate
            )
        }
    }
}

private data class DiscoveryBucketCounts(
    val bt: Int,
    val wifi: Int,
    val services: Int,
    val usb: Int
)

@Composable
private fun DiscoveryCategoryCountRow(
    title: String,
    count: Int,
    icon: ImageVector,
    accent: Color
) {
    val colors = OmniTheme.colors
    OmniCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OmniCircularIconBadge(
                icon = icon,
                tint = accent,
                size = 34.dp
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = colors.textPrimary,
                    fontWeight = FontWeight.Medium
                ),
                modifier = Modifier.weight(1f)
            )
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.titleMedium.copy(
                    color = if (count > 0) accent else colors.textSecondary,
                    fontWeight = FontWeight.Bold
                )
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DiscoveryEventCard(
    event: DiscoveryEvent,
    onSave: () -> Unit
) {
    val colors = OmniTheme.colors
    val isDemo = remember(event) {
        event.id.startsWith("demo", ignoreCase = true) ||
            event.rawMetadata["demo"].equals("true", ignoreCase = true) ||
            event.rawMetadata["source"]?.contains("demo", ignoreCase = true) == true
    }

    OmniCard(
        glowAccent = if (event.isAlreadySaved) colors.emerald else null
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OmniCircularIconBadge(
                icon = OmniDeviceIcon(event.inferredCategory.name),
                tint = techAccentColor(event.technology),
                size = 42.dp
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = event.deviceName,
                    style = MaterialTheme.typography.titleSmall.copy(
                        color = colors.textPrimary,
                        fontWeight = FontWeight.SemiBold
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${event.inferredCategory.displayName} • ${event.address}",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = colors.textSecondary
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            SaveDiscoveryButton(
                saved = event.isAlreadySaved,
                onClick = onSave
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            OmniStatusPill(
                text = event.technology.shortName,
                color = techAccentColor(event.technology)
            )
            OmniStatusPill(
                text = event.protocol.displayName,
                color = colors.cyan
            )
            if (event.rssiDbm != null) {
                OmniStatusPill(
                    text = "${event.rssiDbm} dBm",
                    color = rssiColor(event.rssiDbm),
                    leadingIcon = Icons.Rounded.SignalCellularAlt
                )
            }
            if (isDemo) {
                OmniStatusPill(
                    text = "DEMO",
                    color = colors.amber
                )
            }
            if (event.requiresExternalHardware) {
                OmniStatusPill(
                    text = "External HW",
                    color = colors.blueViolet
                )
            }
        }
    }
}

@Composable
private fun SaveDiscoveryButton(
    saved: Boolean,
    onClick: () -> Unit
) {
    val colors = OmniTheme.colors
    val shape = RoundedCornerShape(50)
    val tint = if (saved) colors.emerald else colors.cyan

    Row(
        modifier = Modifier
            .clip(shape)
            .background(tint.copy(alpha = if (colors.isDark) 0.16f else 0.12f))
            .border(width = 1.dp, color = tint.copy(alpha = 0.55f), shape = shape)
            .clickable(enabled = !saved, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = if (saved) Icons.Rounded.Check else Icons.Rounded.Save,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(14.dp)
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = if (saved) "Saved" else "Save",
            style = MaterialTheme.typography.labelMedium.copy(
                color = tint,
                fontWeight = FontWeight.SemiBold
            )
        )
    }
}

@Composable
private fun rssiColor(rssiDbm: Int): Color {
    val colors = OmniTheme.colors
    return when {
        rssiDbm >= -60 -> colors.emerald
        rssiDbm >= -75 -> colors.amber
        else -> colors.red
    }
}
