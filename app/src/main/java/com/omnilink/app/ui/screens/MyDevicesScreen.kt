package com.omnilink.app.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DevicesOther
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.omnilink.app.domain.model.ConnectionState
import com.omnilink.app.domain.model.DeviceCategory
import com.omnilink.app.domain.model.DeviceRecord
import com.omnilink.app.ui.components.OmniBottomNavBar
import com.omnilink.app.ui.components.OmniCard
import com.omnilink.app.ui.components.OmniCircularIconBadge
import com.omnilink.app.ui.components.OmniDeviceIcon
import com.omnilink.app.ui.components.OmniPrimaryButton
import com.omnilink.app.ui.components.OmniScreenBackground
import com.omnilink.app.ui.components.OmniStatusPill
import com.omnilink.app.ui.components.OmniTechIcon
import com.omnilink.app.ui.components.OmniTopBar
import com.omnilink.app.ui.theme.OmniTheme

@Composable
fun MyDevicesScreen(
    devices: List<DeviceRecord>,
    selectedFilter: String,
    searchQuery: String,
    onFilterChange: (String) -> Unit,
    onSearchChange: (String) -> Unit,
    onDeviceClick: (String) -> Unit,
    onAddClick: () -> Unit,
    onNavigate: (String) -> Unit
) {
    val colors = OmniTheme.colors
    val filterOptions = remember { DeviceCategory.filterGroups }

    val filteredDevices = remember(devices, selectedFilter, searchQuery) {
        val query = searchQuery.trim().lowercase()
        devices.filter { device ->
            val matchesFilter = selectedFilter.equals("All", ignoreCase = true) ||
                device.category.filterGroup.equals(selectedFilter, ignoreCase = true)
            val matchesQuery = query.isEmpty() ||
                device.name.lowercase().contains(query) ||
                device.manufacturer.lowercase().contains(query) ||
                device.model.lowercase().contains(query) ||
                (device.roomOrZone?.lowercase()?.contains(query) == true) ||
                device.category.displayName.lowercase().contains(query) ||
                device.category.filterGroup.lowercase().contains(query) ||
                (device.ipAddress?.lowercase()?.contains(query) == true)
            matchesFilter && matchesQuery
        }
    }

    val connectedCount = remember(devices) {
        devices.count { it.connectionState == ConnectionState.CONNECTED }
    }

    OmniScreenBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            OmniTopBar(
                title = "My Devices",
                trailing = {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .shadow(
                                elevation = if (colors.isDark) 8.dp else 3.dp,
                                shape = CircleShape,
                                ambientColor = colors.electricBlue.copy(alpha = 0.5f),
                                spotColor = colors.cyan.copy(alpha = 0.4f)
                            )
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(colors.electricBlue, colors.cyan)
                                )
                            )
                            .clickable(onClick = onAddClick),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Discover or add device",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            )

            // Search bar
            DevicesSearchBar(
                query = searchQuery,
                onQueryChange = onSearchChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            )

            // Filter chips row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                filterOptions.forEach { group ->
                    val isSelected = selectedFilter.equals(group, ignoreCase = true)
                    DeviceFilterChip(
                        label = group,
                        selected = isSelected,
                        onClick = { onFilterChange(group) }
                    )
                }
            }

            // Summary strip
            if (devices.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${filteredDevices.size} ${if (filteredDevices.size == 1) "device" else "devices"} shown",
                        style = MaterialTheme.typography.bodySmall.copy(color = colors.textSecondary)
                    )
                    Text(
                        text = "$connectedCount connected",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = if (connectedCount > 0) colors.emeraldBright else colors.textMuted,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }
            }

            if (filteredDevices.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    OmniCard(
                        glowAccent = colors.cyan,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            OmniCircularIconBadge(
                                icon = Icons.Rounded.DevicesOther,
                                tint = colors.cyan,
                                size = 60.dp
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = if (devices.isEmpty()) "No Devices Paired Yet" else "No Matching Devices",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    color = colors.textPrimary,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = if (devices.isEmpty()) {
                                    "Scan nearby Wi-Fi, Bluetooth, BLE, NFC, and USB transports to add devices to your local ecosystem."
                                } else {
                                    "Try clearing your search or switching to the All filter to view every saved device."
                                },
                                style = MaterialTheme.typography.bodyMedium.copy(color = colors.textSecondary),
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(18.dp))
                            OmniPrimaryButton(
                                text = "Discover Devices",
                                icon = Icons.Rounded.Radar,
                                onClick = onAddClick
                            )
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredDevices, key = { it.id }) { device ->
                        DeviceListCard(
                            device = device,
                            onClick = { onDeviceClick(device.id) }
                        )
                    }
                }
            }

            OmniBottomNavBar(selectedRoute = "devices", onNavigate = onNavigate)
        }
    }
}

@Composable
private fun DevicesSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = OmniTheme.colors
    val shape = RoundedCornerShape(14.dp)

    Row(
        modifier = modifier
            .height(46.dp)
            .clip(shape)
            .background(if (colors.isDark) colors.surfaceCard.copy(alpha = 0.88f) else colors.surfaceCard)
            .border(1.dp, colors.cardBorder, shape)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Rounded.Search,
            contentDescription = null,
            tint = colors.textMuted,
            modifier = Modifier.size(19.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterStart
        ) {
            if (query.isEmpty()) {
                Text(
                    text = "Search by name, brand, room, or type…",
                    style = MaterialTheme.typography.bodyMedium.copy(color = colors.textMuted),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium.copy(color = colors.textPrimary),
                cursorBrush = SolidColor(colors.cyan),
                modifier = Modifier.fillMaxWidth()
            )
        }
        if (query.isNotEmpty()) {
            IconButton(
                onClick = { onQueryChange("") },
                modifier = Modifier.size(28.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Clear search",
                    tint = colors.textSecondary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun DeviceFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val colors = OmniTheme.colors
    val shape = RoundedCornerShape(50)
    val textColor by animateColorAsState(
        targetValue = if (selected) Color.White else colors.textSecondary,
        animationSpec = tween(180),
        label = "chipTextColor"
    )
    val borderColor = if (selected) colors.cyan.copy(alpha = 0.7f) else colors.cardBorder

    Box(
        modifier = Modifier
            .clip(shape)
            .background(
                if (selected) {
                    Brush.horizontalGradient(listOf(colors.electricBlue, colors.brightBlue))
                } else {
                    Brush.horizontalGradient(
                        listOf(
                            colors.surfaceCard.copy(alpha = if (colors.isDark) 0.75f else 1f),
                            colors.surfaceCard.copy(alpha = if (colors.isDark) 0.75f else 1f)
                        )
                    )
                }
            )
            .border(1.dp, borderColor, shape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = colors.cyan.copy(alpha = 0.25f)),
                onClick = onClick
            )
            .padding(horizontal = 16.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                color = textColor,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
            ),
            maxLines = 1
        )
    }
}

@Composable
private fun DeviceListCard(
    device: DeviceRecord,
    onClick: () -> Unit
) {
    val colors = OmniTheme.colors
    val stateColor = when (device.connectionState) {
        ConnectionState.CONNECTED -> colors.emeraldBright
        ConnectionState.CONNECTING, ConnectionState.PAIRING -> colors.amber
        ConnectionState.AVAILABLE -> colors.cyan
        ConnectionState.ERROR -> colors.red
        ConnectionState.DISCONNECTED -> colors.textMuted
    }
    val categoryAccent = when (device.category.filterGroup) {
        "Computer" -> colors.brightBlue
        "Audio" -> colors.cyan
        "Home" -> colors.blueViolet
        "Mobile" -> colors.emerald
        "Industrial" -> colors.amber
        else -> colors.cyan
    }

    val subtitleText = buildString {
        if (!device.ipAddress.isNullOrBlank()) {
            append(device.ipAddress)
        } else if (device.batteryPercent != null) {
            append("Battery: ${device.batteryPercent}%")
        } else if (!device.roomOrZone.isNullOrBlank()) {
            append(device.roomOrZone)
        } else {
            append(device.manufacturer)
        }
        if (device.ipAddress != null && !device.roomOrZone.isNullOrBlank()) {
            append(" • ${device.roomOrZone}")
        }
    }

    OmniCard(
        onClick = onClick,
        glowAccent = if (device.connectionState == ConnectionState.CONNECTED) categoryAccent.copy(alpha = 0.65f) else null
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OmniCircularIconBadge(
                icon = OmniDeviceIcon(device.category.name),
                tint = categoryAccent,
                size = 46.dp
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = device.name,
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = colors.textPrimary,
                            fontWeight = FontWeight.SemiBold
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (device.isDemoSample) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(colors.amber.copy(alpha = if (colors.isDark) 0.16f else 0.12f))
                                .border(
                                    0.75.dp,
                                    colors.amber.copy(alpha = 0.45f),
                                    RoundedCornerShape(6.dp)
                                )
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "DEMO",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = colors.amber,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.5.sp
                                )
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(3.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(stateColor)
                    )
                    Text(
                        text = device.connectionState.displayName,
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = stateColor,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                    if (device.batteryPercent != null && !device.ipAddress.isNullOrBlank()) {
                        Text(
                            text = "•",
                            style = MaterialTheme.typography.bodySmall.copy(color = colors.textMuted)
                        )
                        Icon(
                            imageVector = Icons.Rounded.BatteryStd,
                            contentDescription = null,
                            tint = colors.textSecondary,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "${device.batteryPercent}%",
                            style = MaterialTheme.typography.bodySmall.copy(color = colors.textSecondary)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitleText,
                    style = MaterialTheme.typography.bodySmall.copy(color = colors.textSecondary),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(8.dp))
                OmniStatusPill(
                    text = "${device.primaryTechnology.shortName} • ${device.primaryProtocol.displayName}",
                    color = colors.cyan,
                    leadingIcon = OmniTechIcon(device.primaryTechnology.name)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = "View device details",
                tint = colors.textMuted,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}
