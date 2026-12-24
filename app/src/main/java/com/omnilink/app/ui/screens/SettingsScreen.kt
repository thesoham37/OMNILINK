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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoMode
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EnhancedEncryption
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.SettingsSuggest
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.omnilink.app.domain.model.ThemeMode
import com.omnilink.app.domain.model.UserPreferences
import com.omnilink.app.ui.components.OmniBottomNavBar
import com.omnilink.app.ui.components.OmniCard
import com.omnilink.app.ui.components.OmniCircularIconBadge
import com.omnilink.app.ui.components.OmniInfinityLogo
import com.omnilink.app.ui.components.OmniScreenBackground
import com.omnilink.app.ui.components.OmniStatusPill
import com.omnilink.app.ui.components.OmniSwitch
import com.omnilink.app.ui.components.OmniTopBar
import com.omnilink.app.ui.theme.OmniTheme

@Composable
fun SettingsScreen(
    preferences: UserPreferences,
    onThemeModeChange: (ThemeMode) -> Unit,
    onAutoReconnectChange: (Boolean) -> Unit,
    onStrictEncryptionChange: (Boolean) -> Unit,
    onLowBatteryThrottleChange: (Boolean) -> Unit,
    onDemoCatalogChange: (Boolean) -> Unit,
    onClipboardSyncChange: (Boolean) -> Unit,
    onClearDemoDevices: () -> Unit,
    onRestoreDemoDevices: () -> Unit,
    onOpenHardwareChecker: () -> Unit,
    onOpenSecurity: () -> Unit,
    onOpenComputer: () -> Unit,
    onOpenConnections: () -> Unit,
    onNavigate: (String) -> Unit
) {
    val colors = OmniTheme.colors
    var showClearDemoDialog by remember { mutableStateOf(false) }

    OmniScreenBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            OmniTopBar(title = "Settings")

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Profile card
                item {
                    OmniCard(glowAccent = colors.electricBlue) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.linearGradient(
                                            listOf(colors.electricBlue, colors.cyan)
                                        )
                                    )
                                    .border(1.5.dp, colors.cyan.copy(alpha = 0.6f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Person,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = preferences.userDisplayName,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        color = colors.textPrimary,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = preferences.userEmail,
                                    style = MaterialTheme.typography.bodySmall.copy(color = colors.textSecondary),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                OmniStatusPill(text = "Local-First", color = colors.emeraldBright)
                            }
                        }
                    }
                }

                // Theme selector
                item {
                    OmniCard {
                        Text(
                            text = "Appearance",
                            style = MaterialTheme.typography.titleSmall.copy(
                                color = colors.textPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(colors.backgroundDeep.copy(alpha = if (colors.isDark) 0.7f else 0.9f))
                                .border(1.dp, colors.cardBorder, RoundedCornerShape(12.dp))
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            val themeOptions = listOf(
                                Triple(ThemeMode.DARK, "Dark", Icons.Rounded.DarkMode),
                                Triple(ThemeMode.LIGHT, "Light", Icons.Rounded.LightMode),
                                Triple(ThemeMode.SYSTEM, "System", Icons.Rounded.SettingsSuggest)
                            )
                            themeOptions.forEach { (mode, label, icon) ->
                                val isSelected = preferences.themeMode == mode
                                val contentColor by animateColorAsState(
                                    targetValue = if (isSelected) Color.White else colors.textSecondary,
                                    animationSpec = tween(180),
                                    label = "themeModeText"
                                )
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(9.dp))
                                        .background(
                                            if (isSelected) {
                                                Brush.horizontalGradient(listOf(colors.electricBlue, colors.brightBlue))
                                            } else {
                                                Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                                            }
                                        )
                                        .clickable { onThemeModeChange(mode) }
                                        .padding(vertical = 9.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = null,
                                        tint = contentColor,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            color = contentColor,
                                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                                        )
                                    )
                                }
                            }
                        }
                    }
                }

                // Navigation rows matching reference board
                item {
                    OmniCard {
                        SettingsNavRow(
                            icon = Icons.Rounded.Memory,
                            tint = colors.cyan,
                            title = "Hardware Capability Checker",
                            subtitle = "Verify radios, sensors & external adapters",
                            onClick = onOpenHardwareChecker
                        )
                        HorizontalDivider(color = colors.cardBorder.copy(alpha = 0.55f))
                        SettingsNavRow(
                            icon = Icons.Rounded.Hub,
                            tint = colors.brightBlue,
                            title = "Connections & Protocols",
                            subtitle = "Wi-Fi, Bluetooth, NFC, UWB, Mesh & more",
                            onClick = onOpenConnections
                        )
                        HorizontalDivider(color = colors.cardBorder.copy(alpha = 0.55f))
                        SettingsNavRow(
                            icon = Icons.Rounded.Security,
                            tint = colors.emeraldBright,
                            title = "Security Centre",
                            subtitle = "Keystore encryption, trust & audit checks",
                            onClick = onOpenSecurity
                        )
                        HorizontalDivider(color = colors.cardBorder.copy(alpha = 0.55f))
                        SettingsNavRow(
                            icon = Icons.Rounded.Computer,
                            tint = colors.blueViolet,
                            title = "Computer Integration",
                            subtitle = "Pair Windows, macOS, or Linux desktop",
                            onClick = onOpenComputer
                        )
                    }
                }

                // Interactive preference toggles
                item {
                    OmniCard {
                        Text(
                            text = "App Preferences",
                            style = MaterialTheme.typography.titleSmall.copy(
                                color = colors.textPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        SettingsToggleRow(
                            icon = Icons.Rounded.AutoMode,
                            tint = colors.cyan,
                            title = "Auto-Reconnect",
                            subtitle = "Reconnect trusted devices automatically",
                            checked = preferences.autoReconnect,
                            onCheckedChange = onAutoReconnectChange
                        )
                        HorizontalDivider(color = colors.cardBorder.copy(alpha = 0.45f))
                        SettingsToggleRow(
                            icon = Icons.Rounded.EnhancedEncryption,
                            tint = colors.emeraldBright,
                            title = "Strict Encryption Only",
                            subtitle = "Block unencrypted LAN transports by default",
                            checked = preferences.strictEncryptionOnly,
                            onCheckedChange = onStrictEncryptionChange
                        )
                        HorizontalDivider(color = colors.cardBorder.copy(alpha = 0.45f))
                        SettingsToggleRow(
                            icon = Icons.Rounded.BatterySaver,
                            tint = colors.amber,
                            title = "Low-Battery Scan Throttle",
                            subtitle = "Reduce discovery cadence when battery is low",
                            checked = preferences.lowBatteryThrottle,
                            onCheckedChange = onLowBatteryThrottleChange
                        )
                        HorizontalDivider(color = colors.cardBorder.copy(alpha = 0.45f))
                        SettingsToggleRow(
                            icon = Icons.Rounded.ContentPaste,
                            tint = colors.brightBlue,
                            title = "Clipboard Sync Default",
                            subtitle = "Enable clipboard sync for new desktop pairs",
                            checked = preferences.clipboardSyncDefault,
                            onCheckedChange = onClipboardSyncChange
                        )
                        HorizontalDivider(color = colors.cardBorder.copy(alpha = 0.45f))
                        SettingsToggleRow(
                            icon = Icons.Rounded.Science,
                            tint = colors.blueViolet,
                            title = "Show Demo Catalog",
                            subtitle = "Display clearly labeled sample devices",
                            checked = preferences.demoCatalogEnabled,
                            onCheckedChange = onDemoCatalogChange
                        )
                    }
                }

                // Data Management card
                item {
                    OmniCard {
                        Text(
                            text = "Data Management",
                            style = MaterialTheme.typography.titleSmall.copy(
                                color = colors.textPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(colors.red.copy(alpha = if (colors.isDark) 0.14f else 0.09f))
                                    .border(1.dp, colors.red.copy(alpha = 0.42f), RoundedCornerShape(12.dp))
                                    .clickable { showClearDemoDialog = true }
                                    .padding(vertical = 11.dp, horizontal = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = null,
                                        tint = colors.red,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "Clear Demo Devices",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            color = colors.red,
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(colors.cyan.copy(alpha = if (colors.isDark) 0.14f else 0.09f))
                                    .border(1.dp, colors.cyan.copy(alpha = 0.42f), RoundedCornerShape(12.dp))
                                    .clickable(onClick = onRestoreDemoDevices)
                                    .padding(vertical = 11.dp, horizontal = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Restore,
                                        contentDescription = null,
                                        tint = colors.cyan,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "Restore Demo Devices",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            color = colors.cyan,
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }

                // About OMNILINK card
                item {
                    OmniCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OmniInfinityLogo(size = 54.dp, glowing = colors.isDark)
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "OMNILINK v1.0.0",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        color = colors.textPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                Text(
                                    text = "One Phone. All Connections. One Universal Ecosystem.",
                                    style = MaterialTheme.typography.bodySmall.copy(color = colors.textSecondary)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Zero cloud telemetry • Local encrypted storage only",
                                    style = MaterialTheme.typography.labelSmall.copy(color = colors.emeraldBright)
                                )
                            }
                        }
                    }
                }
            }

            OmniBottomNavBar(selectedRoute = "settings", onNavigate = onNavigate)
        }
    }

    if (showClearDemoDialog) {
        AlertDialog(
            onDismissRequest = { showClearDemoDialog = false },
            containerColor = colors.surfaceCard,
            titleContentColor = colors.textPrimary,
            textContentColor = colors.textSecondary,
            title = { Text("Clear Demo Devices?") },
            text = {
                Text("Only sample devices marked as DEMO will be removed. Your real paired devices remain untouched.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showClearDemoDialog = false
                        onClearDemoDevices()
                    }
                ) {
                    Text("Clear", color = colors.red, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDemoDialog = false }) {
                    Text("Cancel", color = colors.textSecondary)
                }
            }
        )
    }
}

@Composable
private fun SettingsNavRow(
    icon: ImageVector,
    tint: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    val colors = OmniTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        OmniCircularIconBadge(icon = icon, tint = tint, size = 38.dp)
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = colors.textPrimary,
                    fontWeight = FontWeight.SemiBold
                )
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.copy(color = colors.textSecondary),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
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

@Composable
private fun SettingsToggleRow(
    icon: ImageVector,
    tint: Color,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val colors = OmniTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        OmniCircularIconBadge(icon = icon, tint = tint, size = 36.dp)
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = colors.textPrimary,
                    fontWeight = FontWeight.Medium
                )
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.copy(color = colors.textSecondary),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        OmniSwitch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
