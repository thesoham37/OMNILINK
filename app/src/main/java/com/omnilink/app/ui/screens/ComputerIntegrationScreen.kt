package com.omnilink.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.DesktopWindows
import androidx.compose.material.icons.rounded.FolderShared
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.LaptopMac
import androidx.compose.material.icons.rounded.LinkOff
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.TouchApp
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.omnilink.app.R
import com.omnilink.app.domain.model.DesktopPairSession
import com.omnilink.app.ui.components.OmniCard
import com.omnilink.app.ui.components.OmniCircularIconBadge
import com.omnilink.app.ui.components.OmniPrimaryButton
import com.omnilink.app.ui.components.OmniQrCodeView
import com.omnilink.app.ui.components.OmniScreenBackground
import com.omnilink.app.ui.components.OmniStatusPill
import com.omnilink.app.ui.components.OmniSwitch
import com.omnilink.app.ui.components.OmniTopBar
import com.omnilink.app.ui.theme.OmniTheme

@Composable
fun ComputerIntegrationScreen(
    pairSessions: List<DesktopPairSession>,
    currentQrSession: DesktopPairSession?,
    onGenerateQr: () -> Unit,
    onSimulatePair: () -> Unit,
    onToggleOption: (String, Boolean, Boolean, Boolean) -> Unit,
    onRevokeSession: (String) -> Unit,
    onBack: () -> Unit
) {
    val colors = OmniTheme.colors
    var sessionToRevoke by remember { mutableStateOf<DesktopPairSession?>(null) }

    OmniScreenBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            OmniTopBar(title = "Computer", onBack = onBack)

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Hero illustration matching reference board
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(190.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .border(
                                1.dp,
                                colors.cyan.copy(alpha = if (colors.isDark) 0.30f else 0.22f),
                                RoundedCornerShape(20.dp)
                            )
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_computer_link),
                            contentDescription = "Phone linked to laptop",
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
                                            if (colors.isDark) colors.background.copy(alpha = 0.65f)
                                            else Color.Transparent
                                        )
                                    )
                                )
                        )
                    }
                }

                // Title & subtitle
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Connect Your Laptop",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                color = colors.textPrimary,
                                fontWeight = FontWeight.Bold
                            ),
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Link Windows, macOS, or Linux with OMNILINK for encrypted sharing and control.",
                            style = MaterialTheme.typography.bodyMedium.copy(color = colors.textSecondary),
                            textAlign = TextAlign.Center
                        )
                    }
                }

                // Platform badges
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        PlatformBadge(
                            name = "Windows",
                            icon = Icons.Rounded.DesktopWindows,
                            modifier = Modifier.weight(1f)
                        )
                        PlatformBadge(
                            name = "macOS",
                            icon = Icons.Rounded.LaptopMac,
                            modifier = Modifier.weight(1f)
                        )
                        PlatformBadge(
                            name = "Linux",
                            icon = Icons.Rounded.Terminal,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Companion protocol ready • End-to-end encrypted WSS local channel",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = colors.textMuted,
                            fontSize = 11.sp
                        ),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Primary action button
                item {
                    OmniPrimaryButton(
                        text = if (currentQrSession == null) "Pair Laptop" else "Generate New QR Code",
                        icon = Icons.Rounded.QrCode2,
                        onClick = onGenerateQr,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Active QR pairing session card
                item {
                    AnimatedVisibility(visible = currentQrSession != null) {
                        currentQrSession?.let { qrSession ->
                            val remainingSec = ((qrSession.expiresAtEpochMs - System.currentTimeMillis()) / 1000L)
                                .coerceAtLeast(0L)
                            val expiryLabel = if (remainingSec > 0L) {
                                "Expires in ${remainingSec / 60}m ${remainingSec % 60}s"
                            } else {
                                "Code expired — generate a new QR"
                            }

                            OmniCard(glowAccent = colors.cyan) {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "Scan with Desktop Companion",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            color = colors.textPrimary,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    )
                                    Spacer(modifier = Modifier.height(14.dp))
                                    OmniQrCodeView(
                                        payload = qrSession.qrPayload,
                                        size = 200.dp
                                    )
                                    Spacer(modifier = Modifier.height(14.dp))

                                    // Pairing code pill
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(colors.cyan.copy(alpha = if (colors.isDark) 0.14f else 0.10f))
                                            .border(1.dp, colors.cyan.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                                            .padding(horizontal = 20.dp, vertical = 10.dp)
                                    ) {
                                        Text(
                                            text = qrSession.pairingCode,
                                            style = MaterialTheme.typography.headlineSmall.copy(
                                                color = colors.cyan,
                                                fontFamily = FontFamily.Monospace,
                                                fontWeight = FontWeight.Bold,
                                                letterSpacing = 3.sp
                                            )
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Fingerprint,
                                            contentDescription = null,
                                            tint = colors.textSecondary,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Text(
                                            text = "SHA-256: ${qrSession.fingerprintSha256.take(20)}…",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = colors.textSecondary,
                                                fontFamily = FontFamily.Monospace,
                                                fontSize = 11.sp
                                            )
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Schedule,
                                            contentDescription = null,
                                            tint = if (remainingSec > 0L) colors.amber else colors.red,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = expiryLabel,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = if (remainingSec > 0L) colors.amber else colors.red,
                                                fontSize = 11.sp
                                            )
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(14.dp))
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(50))
                                            .background(colors.emerald.copy(alpha = if (colors.isDark) 0.16f else 0.12f))
                                            .border(1.dp, colors.emeraldBright.copy(alpha = 0.55f), RoundedCornerShape(50))
                                            .clickable(onClick = onSimulatePair)
                                            .padding(vertical = 12.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.CheckCircle,
                                                contentDescription = null,
                                                tint = colors.emeraldBright,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Text(
                                                text = "Simulate Desktop Approval",
                                                style = MaterialTheme.typography.labelLarge.copy(
                                                    color = colors.emeraldBright,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Preview helper when no desktop companion app is running",
                                        style = MaterialTheme.typography.labelSmall.copy(color = colors.textMuted),
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }

                // Paired sessions list header
                item {
                    Text(
                        text = "Paired Computers (${pairSessions.size})",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = colors.textPrimary,
                            fontWeight = FontWeight.SemiBold
                        ),
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                if (pairSessions.isEmpty()) {
                    item {
                        OmniCard {
                            Text(
                                text = "No computers are paired yet. Tap \"Pair Laptop\" above to generate a cryptographic one-time pairing QR code.",
                                style = MaterialTheme.typography.bodyMedium.copy(color = colors.textSecondary)
                            )
                        }
                    }
                } else {
                    items(pairSessions, key = { it.sessionId }) { session ->
                        PairedComputerCard(
                            session = session,
                            onToggleOption = { clip, file, remote ->
                                onToggleOption(session.sessionId, clip, file, remote)
                            },
                            onRevoke = { sessionToRevoke = session }
                        )
                    }
                }
            }
        }
    }

    val revokeTarget = sessionToRevoke
    if (revokeTarget != null) {
        AlertDialog(
            onDismissRequest = { sessionToRevoke = null },
            containerColor = colors.surfaceCard,
            titleContentColor = colors.textPrimary,
            textContentColor = colors.textSecondary,
            title = { Text("Revoke ${revokeTarget.computerName}?") },
            text = {
                Text("This invalidates the paired session keys and disables clipboard, file sharing, and remote control.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        sessionToRevoke = null
                        onRevokeSession(revokeTarget.sessionId)
                    }
                ) {
                    Text("Revoke", color = colors.red, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { sessionToRevoke = null }) {
                    Text("Cancel", color = colors.textSecondary)
                }
            }
        )
    }
}

@Composable
private fun PlatformBadge(
    name: String,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    val colors = OmniTheme.colors
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(colors.surfaceCard.copy(alpha = if (colors.isDark) 0.8f else 1f))
            .border(1.dp, colors.cardBorder, RoundedCornerShape(14.dp))
            .padding(vertical = 10.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = name,
            tint = colors.cyan,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = name,
            style = MaterialTheme.typography.labelMedium.copy(
                color = colors.textPrimary,
                fontWeight = FontWeight.SemiBold
            ),
            maxLines = 1
        )
        Text(
            text = "Ready",
            style = MaterialTheme.typography.labelSmall.copy(color = colors.emeraldBright)
        )
    }
}

@Composable
private fun PairedComputerCard(
    session: DesktopPairSession,
    onToggleOption: (Boolean, Boolean, Boolean) -> Unit,
    onRevoke: () -> Unit
) {
    val colors = OmniTheme.colors
    val isPaired = session.status.equals("PAIRED", true) || session.status.equals("ACTIVE", true)
    val statusColor = when {
        isPaired -> colors.emeraldBright
        session.status.equals("REVOKED", true) -> colors.red
        else -> colors.amber
    }

    OmniCard(glowAccent = if (isPaired) colors.brightBlue else null) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OmniCircularIconBadge(
                icon = Icons.Rounded.Computer,
                tint = statusColor,
                size = 42.dp
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = session.computerName,
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = colors.textPrimary,
                        fontWeight = FontWeight.SemiBold
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${session.osType} • ${session.fingerprintSha256.take(12)}…",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = colors.textSecondary,
                        fontFamily = FontFamily.Monospace
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            OmniStatusPill(text = session.status, color = statusColor)
        }

        Spacer(modifier = Modifier.height(12.dp))
        HorizontalDivider(color = colors.cardBorder.copy(alpha = 0.55f))
        Spacer(modifier = Modifier.height(6.dp))

        SessionToggleRow(
            icon = Icons.Rounded.ContentPaste,
            label = "Clipboard Sync",
            checked = session.clipboardSyncEnabled,
            onCheckedChange = {
                onToggleOption(it, session.fileShareEnabled, session.remoteControlEnabled)
            }
        )
        SessionToggleRow(
            icon = Icons.Rounded.FolderShared,
            label = "File Sharing",
            checked = session.fileShareEnabled,
            onCheckedChange = {
                onToggleOption(session.clipboardSyncEnabled, it, session.remoteControlEnabled)
            }
        )
        SessionToggleRow(
            icon = Icons.Rounded.TouchApp,
            label = "Remote Control",
            checked = session.remoteControlEnabled,
            onCheckedChange = {
                onToggleOption(session.clipboardSyncEnabled, session.fileShareEnabled, it)
            }
        )

        Spacer(modifier = Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(colors.red.copy(alpha = if (colors.isDark) 0.14f else 0.09f))
                .border(1.dp, colors.red.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                .clickable(onClick = onRevoke)
                .padding(vertical = 9.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.LinkOff,
                    contentDescription = null,
                    tint = colors.red,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "Revoke Session",
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = colors.red,
                        fontWeight = FontWeight.SemiBold
                    )
                )
            }
        }
    }
}

@Composable
private fun SessionToggleRow(
    icon: ImageVector,
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val colors = OmniTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (checked) colors.cyan else colors.textMuted,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(color = colors.textPrimary),
            modifier = Modifier.weight(1f)
        )
        OmniSwitch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
