package com.omnilink.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.omnilink.app.domain.model.CommunicationProtocol
import com.omnilink.app.domain.model.ConnectivityTechnology
import com.omnilink.app.domain.model.ExpansionProviderDescriptor
import com.omnilink.app.domain.model.ExpansionTier
import com.omnilink.app.domain.model.HardwareAvailability
import com.omnilink.app.domain.model.HardwareCheckItem
import com.omnilink.app.domain.model.ProtocolLayer
import com.omnilink.app.domain.model.RadioState
import com.omnilink.app.ui.components.OmniBottomNavBar
import com.omnilink.app.ui.components.OmniCard
import com.omnilink.app.ui.components.OmniCircularIconBadge
import com.omnilink.app.ui.components.OmniScreenBackground
import com.omnilink.app.ui.components.OmniStatusPill
import com.omnilink.app.ui.components.OmniSwitch
import com.omnilink.app.ui.components.OmniTechIcon
import com.omnilink.app.ui.components.OmniTopBar
import com.omnilink.app.ui.theme.OmniTheme

private val NativeTransportOrder = listOf(
    ConnectivityTechnology.WIFI,
    ConnectivityTechnology.BLUETOOTH_CLASSIC,
    ConnectivityTechnology.BLE,
    ConnectivityTechnology.NFC,
    ConnectivityTechnology.CELLULAR_4G_5G,
    ConnectivityTechnology.USB_C,
    ConnectivityTechnology.USB_OTG,
    ConnectivityTechnology.INFRARED,
    ConnectivityTechnology.UWB,
    ConnectivityTechnology.WIFI_DIRECT,
    ConnectivityTechnology.WIFI_AWARE,
    ConnectivityTechnology.GATT
)

private val FutureExpansionOrder = listOf(
    ConnectivityTechnology.MATTER,
    ConnectivityTechnology.THREAD,
    ConnectivityTechnology.ZIGBEE,
    ConnectivityTechnology.Z_WAVE,
    ConnectivityTechnology.LORAWAN,
    ConnectivityTechnology.RFID,
    ConnectivityTechnology.ETHERNET_ADAPTER
)

private val ProtocolLayerOrder = listOf(
    ProtocolLayer.TRANSPORT,
    ProtocolLayer.APPLICATION,
    ProtocolLayer.DISCOVERY,
    ProtocolLayer.MEDIA,
    ProtocolLayer.INDUSTRIAL
)

@Composable
fun ConnectionsScreen(
    radioStates: Map<ConnectivityTechnology, RadioState>,
    hardwareItems: List<HardwareCheckItem>,
    expansionDescriptors: List<ExpansionProviderDescriptor>,
    protocols: List<CommunicationProtocol>,
    onToggleTechnology: (ConnectivityTechnology, Boolean) -> Unit,
    onRefresh: () -> Unit,
    onBack: () -> Unit,
    onNavigate: (String) -> Unit
) {
    val colors = OmniTheme.colors
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Transports, 1 = Protocols

    val hardwareMap = remember(hardwareItems) {
        hardwareItems.associateBy { it.technology }
    }
    val descriptorMap = remember(expansionDescriptors) {
        expansionDescriptors.associateBy { it.technology }
    }
    val groupedProtocols = remember(protocols) {
        ProtocolLayerOrder.mapNotNull { layer ->
            val list = protocols.filter { it.layer == layer }
            if (list.isNotEmpty()) layer to list else null
        }
    }

    OmniScreenBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            OmniTopBar(
                title = "Connections",
                onBack = onBack,
                trailing = {
                    IconButton(onClick = onRefresh) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Refresh connections",
                            tint = colors.cyan
                        )
                    }
                }
            )

            // Segmented Tabs: Transports vs Protocols
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
            ) {
                ConnectionsSegmentedTabs(
                    tabs = listOf("Transports", "Protocols (${protocols.size})"),
                    selectedIndex = selectedTab,
                    onSelect = { selectedTab = it }
                )
            }

            if (selectedTab == 0) {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Text(
                            text = "Native Physical Radios",
                            style = MaterialTheme.typography.titleSmall.copy(
                                color = colors.textSecondary,
                                fontWeight = FontWeight.SemiBold
                            ),
                            modifier = Modifier.padding(start = 4.dp, bottom = 2.dp)
                        )
                    }

                    items(
                        items = NativeTransportOrder,
                        key = { it.name }
                    ) { tech ->
                        val radio = radioStates[tech]
                        val hw = hardwareMap[tech]
                        NativeTransportCard(
                            technology = tech,
                            radioState = radio,
                            hardwareItem = hw,
                            onToggle = { enabled -> onToggleTechnology(tech, enabled) }
                        )
                    }

                    item {
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp, vertical = 2.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Future & External Hardware",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    color = colors.textSecondary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                            OmniStatusPill(
                                text = "Adapter / Bridge",
                                color = colors.blueViolet
                            )
                        }
                    }

                    items(
                        items = FutureExpansionOrder,
                        key = { it.name }
                    ) { tech ->
                        ExpansionTransportCard(
                            technology = tech,
                            descriptor = descriptorMap[tech]
                        )
                    }

                    item { Spacer(modifier = Modifier.height(8.dp)) }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        OmniCard(glowAccent = colors.cyan) {
                            Text(
                                text = "Separated Protocol Layer",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    color = colors.textPrimary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "OMNILINK keeps logical communication protocols strictly separate from physical wireless or wired transports.",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = colors.textSecondary
                                )
                            )
                        }
                    }

                    groupedProtocols.forEach { (layer, layerProtocols) ->
                        item(key = "header_${layer.name}") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 4.dp, top = 6.dp, bottom = 2.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = layer.displayName.uppercase(),
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        color = protocolLayerColor(layer),
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                Text(
                                    text = "${layerProtocols.size} protocol${if (layerProtocols.size == 1) "" else "s"}",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = colors.textMuted
                                    )
                                )
                            }
                        }

                        items(
                            items = layerProtocols,
                            key = { it.name }
                        ) { protocol ->
                            ProtocolCard(protocol = protocol)
                        }
                    }

                    item { Spacer(modifier = Modifier.height(8.dp)) }
                }
            }

            OmniBottomNavBar(
                selectedRoute = "connections",
                onNavigate = onNavigate
            )
        }
    }
}

@Composable
private fun ConnectionsSegmentedTabs(
    tabs: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit
) {
    val colors = OmniTheme.colors
    val shape = RoundedCornerShape(14.dp)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.surfaceCard)
            .border(width = 1.dp, color = colors.cardBorder, shape = shape)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        tabs.forEachIndexed { index, label ->
            val selected = index == selectedIndex
            val textColor by animateColorAsState(
                targetValue = if (selected) Color.White else colors.textSecondary,
                animationSpec = tween(180),
                label = "tabTextColor"
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        if (selected) {
                            Brush.horizontalGradient(
                                colors = listOf(colors.electricBlue, colors.cyan)
                            )
                        } else {
                            Brush.horizontalGradient(
                                colors = listOf(Color.Transparent, Color.Transparent)
                            )
                        }
                    )
                    .clickable { onSelect(index) }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge.copy(
                        color = textColor,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun NativeTransportCard(
    technology: ConnectivityTechnology,
    radioState: RadioState?,
    hardwareItem: HardwareCheckItem?,
    onToggle: (Boolean) -> Unit
) {
    val colors = OmniTheme.colors
    val isAvailable = radioState?.isAvailable
        ?: (hardwareItem?.availability != HardwareAvailability.UNAVAILABLE)
    val isEnabled = radioState?.isEnabled ?: false
    val accent = techAccentColor(technology)
    val subtitle = when {
        radioState?.statusLabel?.isNotBlank() == true -> radioState.statusLabel
        hardwareItem != null -> hardwareItem.availability.displayName
        else -> technology.typicalSpeed
    }
    val canToggle = isAvailable && radioState?.requiresExternalHardware != true

    OmniCard(
        glowAccent = if (isEnabled && isAvailable) accent else null
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OmniCircularIconBadge(
                icon = OmniTechIcon(technology.name),
                tint = if (isEnabled && isAvailable) accent else colors.textMuted,
                size = 42.dp
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = technology.displayName,
                    style = MaterialTheme.typography.titleSmall.copy(
                        color = colors.textPrimary,
                        fontWeight = FontWeight.SemiBold
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = when {
                                !isAvailable -> colors.red
                                radioState?.requiresPermission == true -> colors.amber
                                isEnabled -> colors.emerald
                                else -> colors.textSecondary
                            },
                            fontWeight = FontWeight.Medium
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "• ${technology.typicalRange}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = colors.textMuted
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(modifier = Modifier.width(10.dp))
            OmniSwitch(
                checked = isEnabled,
                enabled = canToggle,
                onCheckedChange = onToggle
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ExpansionTransportCard(
    technology: ConnectivityTechnology,
    descriptor: ExpansionProviderDescriptor?
) {
    val colors = OmniTheme.colors
    var expanded by remember { mutableStateOf(false) }
    val detected = descriptor?.isAdapterDetected == true
    val badgeLabel = when {
        detected -> "Detected"
        technology.expansionTier == ExpansionTier.ADAPTER_REQUIRED -> "Adapter Req."
        technology.expansionTier == ExpansionTier.GATEWAY_REQUIRED -> "Gateway Req."
        else -> "Future HW"
    }
    val badgeColor = if (detected) colors.emerald else colors.blueViolet

    OmniCard(
        onClick = { expanded = !expanded },
        glowAccent = if (detected) colors.emerald else null
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OmniCircularIconBadge(
                icon = OmniTechIcon(technology.name),
                tint = badgeColor,
                size = 40.dp
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = technology.displayName,
                    style = MaterialTheme.typography.titleSmall.copy(
                        color = colors.textPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                )
                Text(
                    text = technology.hardwareRequirement ?: technology.description,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = colors.textSecondary
                    ),
                    maxLines = if (expanded) 4 else 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            OmniStatusPill(
                text = badgeLabel,
                color = badgeColor
            )
        }

        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Column(modifier = Modifier.padding(top = 10.dp)) {
                HorizontalDivider(color = colors.cardBorder.copy(alpha = 0.6f))
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = technology.description,
                    style = MaterialTheme.typography.bodySmall.copy(color = colors.textPrimary)
                )
                if (descriptor != null && descriptor.hardwareExamples.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Hardware: ${descriptor.hardwareExamples.joinToString(", ")}",
                        style = MaterialTheme.typography.labelSmall.copy(color = colors.textSecondary)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    OmniStatusPill(text = "Range: ${technology.typicalRange}", color = colors.cyan)
                    OmniStatusPill(text = technology.securityLevel, color = colors.emerald)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProtocolCard(protocol: CommunicationProtocol) {
    val colors = OmniTheme.colors
    val layerColor = protocolLayerColor(protocol.layer)
    val encryptionColor = if (protocol.isEncryptedByDefault) colors.emerald else colors.amber

    OmniCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = protocol.displayName,
                    style = MaterialTheme.typography.titleSmall.copy(
                        color = colors.textPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = protocol.purpose,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = colors.textSecondary
                    )
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            OmniStatusPill(
                text = if (protocol.isEncryptedByDefault) "Encrypted" else "Cleartext",
                color = encryptionColor,
                leadingIcon = if (protocol.isEncryptedByDefault) Icons.Rounded.Lock else Icons.Rounded.WarningAmber
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            OmniStatusPill(
                text = if (protocol.defaultPort != null) "Port ${protocol.defaultPort}" else "Dynamic Port",
                color = layerColor
            )
            if (!protocol.uriScheme.isNullOrBlank()) {
                OmniStatusPill(
                    text = "${protocol.uriScheme}://",
                    color = colors.cyan
                )
            }
        }

        if (protocol.compatibleTransports.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Transports: ${protocol.compatibleTransports.joinToString(" • ") { it.shortName }}",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = colors.textMuted
                )
            )
        }
    }
}

@Composable
private fun protocolLayerColor(layer: ProtocolLayer): Color {
    val colors = OmniTheme.colors
    return when (layer) {
        ProtocolLayer.TRANSPORT -> colors.cyan
        ProtocolLayer.APPLICATION -> colors.brightBlue
        ProtocolLayer.DISCOVERY -> colors.amber
        ProtocolLayer.MEDIA -> colors.blueViolet
        ProtocolLayer.INDUSTRIAL -> colors.emerald
    }
}
