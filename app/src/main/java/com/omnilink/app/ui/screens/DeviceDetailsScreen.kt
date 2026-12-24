package com.omnilink.app.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DevicesOther
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.LinkOff
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NetworkPing
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.PrecisionManufacturing
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.omnilink.app.R
import com.omnilink.app.domain.model.ConnectionRecommendation
import com.omnilink.app.domain.model.ConnectionState
import com.omnilink.app.domain.model.ControlActionType
import com.omnilink.app.domain.model.DeviceCategory
import com.omnilink.app.domain.model.DeviceControlAction
import com.omnilink.app.domain.model.DeviceRecord
import com.omnilink.app.domain.model.TrustLevel
import com.omnilink.app.ui.components.OmniCard
import com.omnilink.app.ui.components.OmniCircularIconBadge
import com.omnilink.app.ui.components.OmniDeviceIcon
import com.omnilink.app.ui.components.OmniPrimaryButton
import com.omnilink.app.ui.components.OmniScreenBackground
import com.omnilink.app.ui.components.OmniStatusPill
import com.omnilink.app.ui.components.OmniSwitch
import com.omnilink.app.ui.components.OmniTechIcon
import com.omnilink.app.ui.components.OmniTopBar
import com.omnilink.app.ui.theme.OmniTheme
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DeviceDetailsScreen(
    device: DeviceRecord?,
    recommendation: ConnectionRecommendation?,
    onBack: () -> Unit,
    onConnect: (String) -> Unit,
    onDisconnect: (String) -> Unit,
    onExecuteControl: (String, String, String?) -> Unit,
    onToggleTrust: (String, TrustLevel) -> Unit,
    onDelete: (String) -> Unit,
    onShare: (String) -> Unit
) {
    val colors = OmniTheme.colors
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showTrustDialog by remember { mutableStateOf(false) }
    var pendingConfirmControl by remember { mutableStateOf<Pair<DeviceControlAction, String?>?>(null) }

    OmniScreenBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            OmniTopBar(title = "Device Details", onBack = onBack)

            if (device == null) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    OmniCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            OmniCircularIconBadge(
                                icon = Icons.Rounded.DevicesOther,
                                tint = colors.textMuted,
                                size = 58.dp
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = "Device not found",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    color = colors.textPrimary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "This device may have been removed from your local ecosystem.",
                                style = MaterialTheme.typography.bodyMedium.copy(color = colors.textSecondary),
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(18.dp))
                            OmniPrimaryButton(text = "Go Back", onClick = onBack)
                        }
                    }
                }
                return@Column
            }

            val isConnected = device.connectionState == ConnectionState.CONNECTED
            val stateColor = when (device.connectionState) {
                ConnectionState.CONNECTED -> colors.emeraldBright
                ConnectionState.CONNECTING, ConnectionState.PAIRING -> colors.amber
                ConnectionState.AVAILABLE -> colors.cyan
                ConnectionState.ERROR -> colors.red
                ConnectionState.DISCONNECTED -> colors.textMuted
            }
            val trustColor = when (device.trustLevel) {
                TrustLevel.TRUSTED -> colors.emeraldBright
                TrustLevel.AUTHORISED -> colors.cyan
                TrustLevel.UNVERIFIED -> colors.amber
                TrustLevel.BLOCKED -> colors.red
            }

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Hero visual + name + status
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (device.category == DeviceCategory.LAPTOP || device.category == DeviceCategory.COMPUTER) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(180.dp)
                                    .clip(RoundedCornerShape(20.dp))
                                    .border(
                                        width = 1.dp,
                                        color = colors.cyan.copy(alpha = if (colors.isDark) 0.28f else 0.22f),
                                        shape = RoundedCornerShape(20.dp)
                                    )
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_laptop_hero),
                                    contentDescription = device.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.verticalGradient(
                                                colors = listOf(
                                                    Color.Transparent,
                                                    if (colors.isDark) colors.background.copy(alpha = 0.72f)
                                                    else Color.Transparent
                                                )
                                            )
                                        )
                                )
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(136.dp)
                                    .background(
                                        Brush.radialGradient(
                                            colors = listOf(
                                                stateColor.copy(alpha = if (colors.isDark) 0.26f else 0.14f),
                                                colors.electricBlue.copy(alpha = if (colors.isDark) 0.12f else 0.06f),
                                                Color.Transparent
                                            )
                                        ),
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(88.dp)
                                        .clip(CircleShape)
                                        .background(colors.surfaceCard)
                                        .border(
                                            1.5.dp,
                                            colors.cyan.copy(alpha = 0.55f),
                                            CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = OmniDeviceIcon(device.category.name),
                                        contentDescription = device.category.displayName,
                                        tint = colors.cyan,
                                        modifier = Modifier.size(44.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = device.name,
                            style = MaterialTheme.typography.headlineMedium.copy(
                                color = colors.textPrimary,
                                fontWeight = FontWeight.Bold
                            ),
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(stateColor)
                                )
                                Text(
                                    text = device.connectionState.displayName,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        color = stateColor,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                )
                            }
                            if (device.isDemoSample) {
                                OmniStatusPill(text = "DEMO SAMPLE", color = colors.amber)
                            }
                        }
                    }
                }

                // Key-value info card
                item {
                    OmniCard {
                        val speedLatency = if (device.speedMbps > 0f || device.latencyMs > 0) {
                            "${String.format(Locale.US, "%.1f", device.speedMbps)} Mbps • ${device.latencyMs} ms"
                        } else {
                            "—"
                        }
                        val rows = listOf(
                            Triple("Manufacturer", device.manufacturer, colors.textPrimary),
                            Triple("Model", device.model, colors.textPrimary),
                            Triple(
                                "Connection",
                                "${device.primaryTechnology.displayName} • ${device.primaryProtocol.displayName}",
                                colors.cyan
                            ),
                            Triple(
                                "IP / ID",
                                device.ipAddress ?: device.macOrHardwareId ?: "Not assigned",
                                colors.textPrimary
                            ),
                            Triple("Signal", device.signalQuality, colors.textPrimary),
                            Triple("Speed / Latency", speedLatency, colors.textPrimary),
                            Triple("Last Seen", formatRelativeTime(device.lastSeenEpochMs), colors.textPrimary),
                            Triple("Trust Level", device.trustLevel.displayName, trustColor)
                        )
                        rows.forEachIndexed { index, (label, value, valColor) ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 7.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.bodyMedium.copy(color = colors.textSecondary)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = value,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = valColor,
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    textAlign = TextAlign.End,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (index < rows.lastIndex) {
                                HorizontalDivider(color = colors.cardBorder.copy(alpha = 0.55f))
                            }
                        }
                    }
                }

                // Available Actions (4 circular buttons matching reference board)
                item {
                    OmniCard {
                        Text(
                            text = "Available Actions",
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = colors.textPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            CircularDeviceAction(
                                label = "Share",
                                icon = Icons.Rounded.Share,
                                tint = colors.brightBlue,
                                onClick = { onShare(device.id) }
                            )
                            CircularDeviceAction(
                                label = if (isConnected) "Disconnect" else "Connect",
                                icon = if (isConnected) Icons.Rounded.LinkOff else Icons.Rounded.Link,
                                tint = if (isConnected) colors.amber else colors.emeraldBright,
                                onClick = {
                                    if (isConnected) onDisconnect(device.id) else onConnect(device.id)
                                }
                            )
                            CircularDeviceAction(
                                label = "Trust",
                                icon = Icons.Rounded.VerifiedUser,
                                tint = trustColor,
                                onClick = { showTrustDialog = true }
                            )
                            CircularDeviceAction(
                                label = "Remove",
                                icon = Icons.Rounded.DeleteOutline,
                                tint = colors.red,
                                onClick = { showDeleteDialog = true }
                            )
                        }
                    }
                }

                // Intelligent Connection Recommendation card
                if (recommendation != null) {
                    item {
                        OmniCard(glowAccent = colors.blueViolet) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OmniCircularIconBadge(
                                    icon = Icons.Rounded.AutoAwesome,
                                    tint = colors.blueViolet,
                                    size = 34.dp
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Connection Recommendation",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            color = colors.textPrimary,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    )
                                    Text(
                                        text = "Ranked by signal, bandwidth & latency",
                                        style = MaterialTheme.typography.bodySmall.copy(color = colors.textSecondary)
                                    )
                                }
                            }
                            if (recommendation.bestMethod != null) {
                                val best = recommendation.bestMethod
                                Spacer(modifier = Modifier.height(12.dp))
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(colors.cyan.copy(alpha = if (colors.isDark) 0.12f else 0.08f))
                                        .border(1.dp, colors.cyan.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = OmniTechIcon(best.technology.name),
                                        contentDescription = null,
                                        tint = colors.cyan,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${best.technology.displayName} • ${best.protocol.displayName}",
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                color = colors.textPrimary,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        )
                                        val meta = buildList {
                                            best.signalStrengthDbm?.let { add("$it dBm") }
                                            best.bandwidthMbps?.let { add("${String.format(Locale.US, "%.0f", it)} Mbps") }
                                            best.latencyMs?.let { add("$it ms") }
                                        }.joinToString(" • ")
                                        if (meta.isNotEmpty()) {
                                            Text(
                                                text = meta,
                                                style = MaterialTheme.typography.bodySmall.copy(color = colors.textSecondary)
                                            )
                                        }
                                    }
                                    OmniStatusPill(text = "Score ${best.score}", color = colors.emeraldBright)
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = recommendation.rationale,
                                style = MaterialTheme.typography.bodySmall.copy(color = colors.textPrimary)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Recovery: ${recommendation.recoveryPolicy}",
                                style = MaterialTheme.typography.bodySmall.copy(color = colors.textSecondary)
                            )
                            if (recommendation.alternatives.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = "Alternatives",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = colors.textSecondary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    recommendation.alternatives.forEach { alt ->
                                        OmniStatusPill(
                                            text = "${alt.technology.shortName} • ${alt.protocol.displayName} (${alt.score})",
                                            color = colors.textSecondary,
                                            leadingIcon = OmniTechIcon(alt.technology.name)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Device-Specific Controls card (honest: ONLY renders device.controls)
                item {
                    OmniCard {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OmniCircularIconBadge(
                                icon = Icons.Rounded.Tune,
                                tint = colors.cyan,
                                size = 34.dp
                            )
                            Text(
                                text = "Device Controls",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = colors.textPrimary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        if (device.controls.isEmpty()) {
                            Text(
                                text = "This device does not expose remote controls over its current connection.",
                                style = MaterialTheme.typography.bodyMedium.copy(color = colors.textSecondary)
                            )
                        } else {
                            device.controls.forEachIndexed { idx, control ->
                                DeviceControlRow(
                                    control = control,
                                    onDispatch = { value ->
                                        if (control.requiresConfirmation) {
                                            pendingConfirmControl = control to value
                                        } else {
                                            onExecuteControl(device.id, control.id, value)
                                        }
                                    }
                                )
                                if (idx < device.controls.lastIndex) {
                                    HorizontalDivider(
                                        color = colors.cardBorder.copy(alpha = 0.5f),
                                        modifier = Modifier.padding(vertical = 8.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Capabilities & Permissions card
                item {
                    OmniCard {
                        Text(
                            text = "Capabilities & Permissions",
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = colors.textPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        if (device.capabilities.isEmpty()) {
                            Text(
                                text = "No capability descriptors reported by this device.",
                                style = MaterialTheme.typography.bodySmall.copy(color = colors.textSecondary)
                            )
                        } else {
                            device.capabilities.forEach { cap ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 6.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Icon(
                                        imageVector = if (cap.isSupported) Icons.Rounded.CheckCircle else Icons.Rounded.Block,
                                        contentDescription = null,
                                        tint = if (cap.isSupported) colors.emeraldBright else colors.textMuted,
                                        modifier = Modifier
                                            .padding(top = 2.dp)
                                            .size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text(
                                                text = cap.label,
                                                style = MaterialTheme.typography.bodyMedium.copy(
                                                    color = if (cap.isSupported) colors.textPrimary else colors.textMuted,
                                                    fontWeight = FontWeight.Medium
                                                )
                                            )
                                            Text(
                                                text = if (cap.isSupported) "Supported" else "Unsupported",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    color = if (cap.isSupported) colors.emeraldBright else colors.textMuted
                                                )
                                            )
                                        }
                                        if (cap.description.isNotBlank()) {
                                            Text(
                                                text = cap.description,
                                                style = MaterialTheme.typography.bodySmall.copy(color = colors.textSecondary)
                                            )
                                        }
                                        if (!cap.requiresPermission.isNullOrBlank()) {
                                            Text(
                                                text = "Permission: ${cap.requiresPermission}",
                                                style = MaterialTheme.typography.labelSmall.copy(color = colors.amber)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        HorizontalDivider(color = colors.cardBorder.copy(alpha = 0.55f))
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Required Permissions",
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = colors.textSecondary,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        if (device.permissionsRequired.isEmpty()) {
                            Text(
                                text = "No extra runtime permissions required.",
                                style = MaterialTheme.typography.bodySmall.copy(color = colors.emeraldBright)
                            )
                        } else {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                device.permissionsRequired.forEach { perm ->
                                    OmniStatusPill(
                                        text = perm.substringAfterLast('.'),
                                        color = colors.amber,
                                        leadingIcon = Icons.Rounded.Shield
                                    )
                                }
                            }
                        }

                        if (device.notes.isNotBlank()) {
                            Spacer(modifier = Modifier.height(12.dp))
                            HorizontalDivider(color = colors.cardBorder.copy(alpha = 0.55f))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = device.notes,
                                style = MaterialTheme.typography.bodySmall.copy(color = colors.textSecondary)
                            )
                        }
                    }
                }
            }
        }
    }

    if (showDeleteDialog && device != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            containerColor = colors.surfaceCard,
            titleContentColor = colors.textPrimary,
            textContentColor = colors.textSecondary,
            title = { Text("Remove ${device.name}?") },
            text = {
                Text("This removes the device record and its active configuration from your local OMNILINK database.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        onDelete(device.id)
                    }
                ) {
                    Text("Remove", color = colors.red, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancel", color = colors.textSecondary)
                }
            }
        )
    }

    if (showTrustDialog && device != null) {
        AlertDialog(
            onDismissRequest = { showTrustDialog = false },
            containerColor = colors.surfaceCard,
            titleContentColor = colors.textPrimary,
            textContentColor = colors.textSecondary,
            title = { Text("Set Trust Level") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    TrustLevel.entries.forEach { level ->
                        val selected = device.trustLevel == level
                        val levelColor = when (level) {
                            TrustLevel.TRUSTED -> colors.emeraldBright
                            TrustLevel.AUTHORISED -> colors.cyan
                            TrustLevel.UNVERIFIED -> colors.amber
                            TrustLevel.BLOCKED -> colors.red
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (selected) levelColor.copy(alpha = 0.14f)
                                    else colors.surfaceElevated.copy(alpha = 0.5f)
                                )
                                .border(
                                    1.dp,
                                    if (selected) levelColor else colors.cardBorder,
                                    RoundedCornerShape(12.dp)
                                )
                                .clickable {
                                    showTrustDialog = false
                                    onToggleTrust(device.id, level)
                                }
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = level.displayName,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = if (selected) levelColor else colors.textPrimary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = levelColor,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showTrustDialog = false }) {
                    Text("Close", color = colors.cyan)
                }
            }
        )
    }

    val confirmPair = pendingConfirmControl
    if (confirmPair != null && device != null) {
        val (ctrl, value) = confirmPair
        AlertDialog(
            onDismissRequest = { pendingConfirmControl = null },
            containerColor = colors.surfaceCard,
            titleContentColor = colors.textPrimary,
            textContentColor = colors.textSecondary,
            title = { Text("Confirm ${ctrl.label}") },
            text = {
                Text("Are you sure you want to execute \"${ctrl.label}\" on ${device.name}?")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        pendingConfirmControl = null
                        onExecuteControl(device.id, ctrl.id, value)
                    }
                ) {
                    Text("Confirm", color = colors.cyan, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingConfirmControl = null }) {
                    Text("Cancel", color = colors.textSecondary)
                }
            }
        )
    }
}

@Composable
private fun CircularDeviceAction(
    label: String,
    icon: ImageVector,
    tint: Color,
    onClick: () -> Unit
) {
    val colors = OmniTheme.colors
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            tint.copy(alpha = if (colors.isDark) 0.28f else 0.16f),
                            tint.copy(alpha = if (colors.isDark) 0.10f else 0.06f)
                        )
                    )
                )
                .border(1.dp, tint.copy(alpha = 0.5f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                color = colors.textPrimary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            ),
            maxLines = 1
        )
    }
}

@Composable
private fun DeviceControlRow(
    control: DeviceControlAction,
    onDispatch: (String?) -> Unit
) {
    val colors = OmniTheme.colors
    val icon = controlIconForKey(control.iconKey)

    when (control.actionType) {
        ControlActionType.TOGGLE -> {
            val isOn = control.currentValue.equals("true", ignoreCase = true) ||
                control.currentValue.equals("on", ignoreCase = true) ||
                control.currentValue == "1" ||
                control.currentValue.equals("enabled", ignoreCase = true)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OmniCircularIconBadge(
                    icon = icon,
                    tint = if (isOn) colors.cyan else colors.textMuted,
                    size = 36.dp
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = control.label,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = colors.textPrimary,
                            fontWeight = FontWeight.Medium
                        )
                    )
                    Text(
                        text = if (isOn) "Active" else "Off",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = if (isOn) colors.emeraldBright else colors.textMuted
                        )
                    )
                }
                OmniSwitch(
                    checked = isOn,
                    enabled = control.isEnabled,
                    onCheckedChange = { checked -> onDispatch(checked.toString()) }
                )
            }
        }

        ControlActionType.SLIDER -> {
            val min = control.minValue ?: 0f
            val max = (control.maxValue ?: 100f).coerceAtLeast(min + 1f)
            val initial = control.currentValue?.toFloatOrNull()?.coerceIn(min, max) ?: min
            var sliderValue by remember(control.id, control.currentValue) { mutableFloatStateOf(initial) }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OmniCircularIconBadge(icon = icon, tint = colors.cyan, size = 34.dp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = control.label,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = colors.textPrimary,
                                fontWeight = FontWeight.Medium
                            )
                        )
                    }
                    Text(
                        text = sliderValue.toInt().toString(),
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = colors.cyan,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }
                Slider(
                    value = sliderValue,
                    onValueChange = { sliderValue = it },
                    onValueChangeFinished = { onDispatch(sliderValue.toInt().toString()) },
                    valueRange = min..max,
                    enabled = control.isEnabled,
                    colors = SliderDefaults.colors(
                        thumbColor = colors.cyan,
                        activeTrackColor = colors.cyan,
                        inactiveTrackColor = colors.cardBorder
                    )
                )
            }
        }

        ControlActionType.BUTTON -> {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.surfaceElevated.copy(alpha = if (colors.isDark) 0.55f else 0.7f))
                    .border(1.dp, colors.cardBorder, RoundedCornerShape(12.dp))
                    .clickable(enabled = control.isEnabled) { onDispatch(null) }
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OmniCircularIconBadge(
                    icon = icon,
                    tint = colors.brightBlue,
                    size = 34.dp
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = control.label,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = if (control.isEnabled) colors.textPrimary else colors.textMuted,
                        fontWeight = FontWeight.Medium
                    ),
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "Run",
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = if (control.isEnabled) colors.cyan else colors.textMuted,
                        fontWeight = FontWeight.SemiBold
                    )
                )
            }
        }

        ControlActionType.TEXT_INPUT -> {
            var input by remember(control.id) { mutableStateOf(control.currentValue.orEmpty()) }
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = control.label,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = colors.textPrimary,
                        fontWeight = FontWeight.Medium
                    )
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = input,
                        onValueChange = { input = it },
                        singleLine = true,
                        enabled = control.isEnabled,
                        placeholder = { Text("Enter value") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = colors.cyan,
                            unfocusedBorderColor = colors.cardBorder,
                            focusedTextColor = colors.textPrimary,
                            unfocusedTextColor = colors.textPrimary
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.electricBlue)
                            .clickable(enabled = control.isEnabled && input.isNotBlank()) {
                                onDispatch(input.trim())
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Send,
                            contentDescription = "Send",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        ControlActionType.NAVIGATION -> {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(enabled = control.isEnabled) { onDispatch(null) }
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OmniCircularIconBadge(icon = icon, tint = colors.blueViolet, size = 34.dp)
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = control.label,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = colors.textPrimary,
                        fontWeight = FontWeight.Medium
                    ),
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = colors.textMuted
                )
            }
        }
    }
}

private fun controlIconForKey(key: String): ImageVector = when (key.lowercase()) {
    "power" -> Icons.Rounded.PowerSettingsNew
    "volume" -> Icons.Rounded.VolumeUp
    "brightness" -> Icons.Rounded.WbSunny
    "mute" -> Icons.Rounded.VolumeOff
    "upload" -> Icons.Rounded.Upload
    "clipboard" -> Icons.Rounded.ContentPaste
    "lock" -> Icons.Rounded.Lock
    "play" -> Icons.Rounded.PlayArrow
    "anc" -> Icons.Rounded.GraphicEq
    "printer" -> Icons.Rounded.Print
    "sensor" -> Icons.Rounded.Sensors
    "industrial" -> Icons.Rounded.PrecisionManufacturing
    "ping" -> Icons.Rounded.NetworkPing
    else -> Icons.Rounded.Tune
}

internal fun formatRelativeTime(epochMs: Long): String {
    if (epochMs <= 0L) return "Unknown"
    val diffSec = ((System.currentTimeMillis() - epochMs) / 1000L).coerceAtLeast(0L)
    return when {
        diffSec < 15 -> "Just now"
        diffSec < 60 -> "${diffSec}s ago"
        diffSec < 3600 -> "${diffSec / 60}m ago"
        diffSec < 86400 -> "${diffSec / 3600}h ago"
        else -> "${diffSec / 86400}d ago"
    }
}
