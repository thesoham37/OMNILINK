package com.omnilink.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.ToggleOff
import androidx.compose.material.icons.rounded.Usb
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.omnilink.app.domain.model.ConnectivityTechnology
import com.omnilink.app.domain.model.ExpansionProviderDescriptor
import com.omnilink.app.domain.model.HardwareAvailability
import com.omnilink.app.domain.model.HardwareCheckItem
import com.omnilink.app.ui.components.OmniCard
import com.omnilink.app.ui.components.OmniCircularIconBadge
import com.omnilink.app.ui.components.OmniGlowingStatusRing
import com.omnilink.app.ui.components.OmniPrimaryButton
import com.omnilink.app.ui.components.OmniScreenBackground
import com.omnilink.app.ui.components.OmniStatusPill
import com.omnilink.app.ui.components.OmniTechIcon
import com.omnilink.app.ui.components.OmniTopBar
import com.omnilink.app.ui.theme.OmniTheme

@Composable
fun HardwareCheckerScreen(
    hardwareItems: List<HardwareCheckItem>,
    expansionDescriptors: List<ExpansionProviderDescriptor>,
    onRefresh: () -> Unit,
    onBack: () -> Unit,
    onContinue: () -> Unit
) {
    val colors = OmniTheme.colors
    val coreItems = remember(hardwareItems) {
        hardwareItems.filter { !it.technology.requiresExternalHardware }
            .ifEmpty { hardwareItems }
    }
    val availableCount = coreItems.count { it.availability == HardwareAvailability.AVAILABLE }
    val ringProgress = if (coreItems.isNotEmpty()) {
        availableCount.toFloat() / coreItems.size.toFloat()
    } else {
        0f
    }
    var expandedTechName by remember { mutableStateOf<String?>(null) }
    var expansionSectionOpen by remember { mutableStateOf(false) }

    val expansionTechItems = remember(hardwareItems, expansionDescriptors) {
        if (expansionDescriptors.isNotEmpty()) {
            expansionDescriptors
        } else {
            emptyList()
        }
    }

    OmniScreenBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            OmniTopBar(
                title = "Device Capability Check",
                onBack = onBack,
                trailing = {
                    IconButton(onClick = onRefresh) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Refresh capability check",
                            tint = colors.cyan
                        )
                    }
                }
            )

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        OmniGlowingStatusRing(
                            title = "$availableCount/${coreItems.size}",
                            subtitle = "Radios Ready",
                            statusColor = when {
                                availableCount == coreItems.size && coreItems.isNotEmpty() -> colors.emerald
                                availableCount > 0 -> colors.cyan
                                else -> colors.amber
                            },
                            progress = ringProgress,
                            showCheck = availableCount > 0,
                            size = 186.dp
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "Your Phone Supports",
                            style = MaterialTheme.typography.titleLarge.copy(
                                color = colors.textPrimary,
                                fontWeight = FontWeight.SemiBold
                            ),
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Tap any row to inspect hardware & permission details",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = colors.textSecondary
                            ),
                            textAlign = TextAlign.Center
                        )
                    }
                }

                items(
                    items = coreItems,
                    key = { it.technology.name }
                ) { item ->
                    val isExpanded = expandedTechName == item.technology.name
                    HardwareCheckRowCard(
                        item = item,
                        isExpanded = isExpanded,
                        onToggleExpand = {
                            expandedTechName = if (isExpanded) null else item.technology.name
                        }
                    )
                }

                if (expansionTechItems.isNotEmpty()) {
                    item {
                        Spacer(modifier = Modifier.height(4.dp))
                        OmniCard(
                            onClick = { expansionSectionOpen = !expansionSectionOpen },
                            glowAccent = if (expansionSectionOpen) colors.blueViolet else null
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .animateContentSize(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OmniCircularIconBadge(
                                    icon = Icons.Rounded.Extension,
                                    tint = colors.blueViolet,
                                    size = 42.dp
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "External Hardware Expansion",
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            color = colors.textPrimary,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    )
                                    Text(
                                        text = "Zigbee, Z-Wave, LoRaWAN, Thread, Matter, Ethernet & RFID",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            color = colors.textSecondary
                                        )
                                    )
                                }
                                OmniStatusPill(
                                    text = "${expansionTechItems.size}",
                                    color = colors.blueViolet
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = if (expansionSectionOpen) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                    contentDescription = if (expansionSectionOpen) "Collapse" else "Expand",
                                    tint = colors.textSecondary
                                )
                            }
                        }
                    }

                    item {
                        AnimatedVisibility(
                            visible = expansionSectionOpen,
                            enter = expandVertically() + fadeIn(),
                            exit = shrinkVertically() + fadeOut()
                        ) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.padding(top = 2.dp)
                            ) {
                                expansionTechItems.forEach { descriptor ->
                                    ExpansionDescriptorCard(descriptor = descriptor)
                                }
                            }
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(8.dp)) }
            }

            // Bottom pinned Continue button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.background.copy(alpha = if (colors.isDark) 0.92f else 0.96f))
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            ) {
                OmniPrimaryButton(
                    text = "Continue to Dashboard",
                    onClick = onContinue,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun HardwareCheckRowCard(
    item: HardwareCheckItem,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit
) {
    val colors = OmniTheme.colors
    val statusColor = availabilityColor(item.availability)
    val badgeTint = techAccentColor(item.technology)
    val statusLabel = availabilityShortLabel(item.availability)
    val statusIcon = availabilityIcon(item.availability)

    OmniCard(
        onClick = onToggleExpand,
        glowAccent = if (isExpanded) statusColor else null
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OmniCircularIconBadge(
                icon = OmniTechIcon(item.technology.name),
                tint = badgeTint,
                size = 42.dp
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.technology.displayName,
                    style = MaterialTheme.typography.titleSmall.copy(
                        color = colors.textPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                )
                Text(
                    text = "${item.technology.typicalRange} • ${item.technology.typicalSpeed}",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = colors.textSecondary
                    )
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            OmniStatusPill(
                text = statusLabel,
                color = statusColor,
                leadingIcon = statusIcon
            )
        }

        AnimatedVisibility(
            visible = isExpanded,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Column(modifier = Modifier.padding(top = 12.dp)) {
                HorizontalDivider(color = colors.cardBorder.copy(alpha = 0.6f))
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = item.detail.ifBlank { item.technology.description },
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = colors.textPrimary
                    )
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Security: ${item.technology.securityLevel}",
                        style = MaterialTheme.typography.labelSmall.copy(color = colors.textSecondary)
                    )
                    Text(
                        text = "Power: ${item.technology.powerProfile}",
                        style = MaterialTheme.typography.labelSmall.copy(color = colors.textSecondary)
                    )
                }
                if (!item.permissionName.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Permission: ${item.permissionName}",
                        style = MaterialTheme.typography.labelSmall.copy(color = colors.amber)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ExpansionDescriptorCard(descriptor: ExpansionProviderDescriptor) {
    val colors = OmniTheme.colors
    var expanded by remember { mutableStateOf(false) }
    val statusColor = if (descriptor.isAdapterDetected) colors.emerald else colors.amber

    OmniCard(
        onClick = { expanded = !expanded },
        glowAccent = if (descriptor.isAdapterDetected) colors.emerald else null
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OmniCircularIconBadge(
                icon = OmniTechIcon(descriptor.technology.name),
                tint = colors.blueViolet,
                size = 40.dp
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = descriptor.technology.displayName,
                    style = MaterialTheme.typography.titleSmall.copy(
                        color = colors.textPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                )
                Text(
                    text = descriptor.technology.hardwareRequirement ?: descriptor.integrationPattern,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = colors.textSecondary
                    )
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            OmniStatusPill(
                text = if (descriptor.isAdapterDetected) "Detected" else "Adapter Req.",
                color = statusColor
            )
        }

        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Column(modifier = Modifier.padding(top = 12.dp)) {
                HorizontalDivider(color = colors.cardBorder.copy(alpha = 0.6f))
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Pattern: ${descriptor.integrationPattern}",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = colors.textPrimary,
                        fontWeight = FontWeight.Medium
                    )
                )
                if (descriptor.protocolStack.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        descriptor.protocolStack.forEach { proto ->
                            OmniStatusPill(
                                text = proto.displayName,
                                color = colors.cyan
                            )
                        }
                    }
                }
                if (descriptor.hardwareExamples.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Compatible Hardware: ${descriptor.hardwareExamples.joinToString(", ")}",
                        style = MaterialTheme.typography.bodySmall.copy(color = colors.textSecondary)
                    )
                }
                if (descriptor.setupSteps.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Setup Steps:",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = colors.textPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    descriptor.setupSteps.forEachIndexed { idx, step ->
                        Text(
                            text = "${idx + 1}. $step",
                            style = MaterialTheme.typography.bodySmall.copy(color = colors.textSecondary)
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun availabilityColor(availability: HardwareAvailability): Color {
    val colors = OmniTheme.colors
    return when (availability) {
        HardwareAvailability.AVAILABLE -> colors.emerald
        HardwareAvailability.DISABLED -> colors.amber
        HardwareAvailability.PERMISSION_REQUIRED -> colors.amber
        HardwareAvailability.UNAVAILABLE -> colors.red
        HardwareAvailability.EXTERNAL_HARDWARE_REQUIRED -> colors.blueViolet
        HardwareAvailability.UNKNOWN -> colors.textMuted
    }
}

private fun availabilityShortLabel(availability: HardwareAvailability): String = when (availability) {
    HardwareAvailability.AVAILABLE -> "Available"
    HardwareAvailability.DISABLED -> "Disabled"
    HardwareAvailability.PERMISSION_REQUIRED -> "Permission"
    HardwareAvailability.UNAVAILABLE -> "Unavailable"
    HardwareAvailability.EXTERNAL_HARDWARE_REQUIRED -> "Adapter Req."
    HardwareAvailability.UNKNOWN -> "Unknown"
}

private fun availabilityIcon(availability: HardwareAvailability): ImageVector = when (availability) {
    HardwareAvailability.AVAILABLE -> Icons.Rounded.CheckCircle
    HardwareAvailability.DISABLED -> Icons.Rounded.ToggleOff
    HardwareAvailability.PERMISSION_REQUIRED -> Icons.Rounded.Lock
    HardwareAvailability.UNAVAILABLE -> Icons.Rounded.ErrorOutline
    HardwareAvailability.EXTERNAL_HARDWARE_REQUIRED -> Icons.Rounded.Usb
    HardwareAvailability.UNKNOWN -> Icons.Rounded.HelpOutline
}

@Composable
internal fun techAccentColor(technology: ConnectivityTechnology): Color {
    val colors = OmniTheme.colors
    return when (technology) {
        ConnectivityTechnology.WIFI,
        ConnectivityTechnology.WIFI_DIRECT,
        ConnectivityTechnology.WIFI_AWARE -> colors.cyan
        ConnectivityTechnology.BLUETOOTH_CLASSIC,
        ConnectivityTechnology.BLE,
        ConnectivityTechnology.GATT -> colors.brightBlue
        ConnectivityTechnology.NFC -> colors.amber
        ConnectivityTechnology.CELLULAR_4G_5G -> colors.emerald
        ConnectivityTechnology.USB_C,
        ConnectivityTechnology.USB_OTG -> Color(0xFF38BDF8)
        ConnectivityTechnology.INFRARED -> colors.red
        ConnectivityTechnology.UWB -> colors.blueViolet
        ConnectivityTechnology.ETHERNET_ADAPTER -> colors.emeraldBright
        ConnectivityTechnology.MATTER,
        ConnectivityTechnology.THREAD,
        ConnectivityTechnology.ZIGBEE,
        ConnectivityTechnology.Z_WAVE -> colors.blueViolet
        ConnectivityTechnology.LORAWAN -> colors.amber
        ConnectivityTechnology.RFID -> colors.cyan
    }
}
