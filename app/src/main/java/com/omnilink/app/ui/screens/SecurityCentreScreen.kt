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
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.omnilink.app.R
import com.omnilink.app.domain.model.SecurityAuditItem
import com.omnilink.app.domain.model.SecurityCheckStatus
import com.omnilink.app.domain.model.SecurityEvent
import com.omnilink.app.domain.model.SecuritySeverity
import com.omnilink.app.ui.components.OmniCard
import com.omnilink.app.ui.components.OmniCircularIconBadge
import com.omnilink.app.ui.components.OmniPrimaryButton
import com.omnilink.app.ui.components.OmniScreenBackground
import com.omnilink.app.ui.components.OmniStatusPill
import com.omnilink.app.ui.components.OmniTopBar
import com.omnilink.app.ui.theme.OmniTheme

@Composable
fun SecurityCentreScreen(
    auditItems: List<SecurityAuditItem>,
    securityEvents: List<SecurityEvent>,
    keystoreBacked: Boolean,
    trustedDeviceCount: Int,
    onRunAudit: () -> Unit,
    onClearEvents: () -> Unit,
    onBack: () -> Unit
) {
    val colors = OmniTheme.colors
    var expandedItemId by remember { mutableStateOf<String?>(null) }

    val passCount = remember(auditItems) { auditItems.count { it.status == SecurityCheckStatus.PASS } }
    val warnCount = remember(auditItems) { auditItems.count { it.status == SecurityCheckStatus.WARN } }
    val actionCount = remember(auditItems) { auditItems.count { it.status == SecurityCheckStatus.ACTION_REQUIRED } }

    OmniScreenBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            OmniTopBar(title = "Security Centre", onBack = onBack)

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Hero shield visual matching reference board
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
                            painter = painterResource(id = R.drawable.img_security_shield),
                            contentDescription = "OMNILINK Security Shield",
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

                // Headline + Keystore & trusted device badges
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = if (actionCount > 0) "Attention Recommended" else "Your Data is Secure",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                color = colors.textPrimary,
                                fontWeight = FontWeight.Bold
                            ),
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "End-to-End Local Protection",
                            style = MaterialTheme.typography.bodyMedium.copy(color = colors.textSecondary),
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OmniStatusPill(
                                text = if (keystoreBacked) "Hardware Keystore" else "Software Fallback",
                                color = if (keystoreBacked) colors.emeraldBright else colors.amber,
                                leadingIcon = Icons.Rounded.Key
                            )
                            OmniStatusPill(
                                text = "$trustedDeviceCount Trusted",
                                color = colors.cyan,
                                leadingIcon = Icons.Rounded.VerifiedUser
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "AES-256-GCM encryption for stored device secrets & pairing tokens",
                            style = MaterialTheme.typography.labelSmall.copy(color = colors.textMuted),
                            textAlign = TextAlign.Center
                        )
                    }
                }

                // Audit summary counts
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AuditCountPill("Passed", passCount, colors.emeraldBright, Modifier.weight(1f))
                        AuditCountPill("Warnings", warnCount, colors.amber, Modifier.weight(1f))
                        AuditCountPill("Action", actionCount, colors.red, Modifier.weight(1f))
                    }
                }

                // Checklist of expandable SecurityAuditItem rows
                item {
                    OmniCard {
                        Text(
                            text = "Security Checklist",
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = colors.textPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        if (auditItems.isEmpty()) {
                            Text(
                                text = "Run a security audit to inspect encryption status, trust settings, and network policy.",
                                style = MaterialTheme.typography.bodySmall.copy(color = colors.textSecondary)
                            )
                        } else {
                            auditItems.forEachIndexed { index, item ->
                                val isExpanded = expandedItemId == item.id
                                SecurityAuditRow(
                                    item = item,
                                    expanded = isExpanded,
                                    onClick = {
                                        expandedItemId = if (isExpanded) null else item.id
                                    }
                                )
                                if (index < auditItems.lastIndex) {
                                    HorizontalDivider(color = colors.cardBorder.copy(alpha = 0.5f))
                                }
                            }
                        }
                    }
                }

                // Run Security Audit button
                item {
                    OmniPrimaryButton(
                        text = "Run Security Audit",
                        icon = Icons.Rounded.VerifiedUser,
                        onClick = onRunAudit,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Recent Security Events section
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 2.dp, vertical = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Recent Security Events",
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = colors.textPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                        if (securityEvents.isNotEmpty()) {
                            Text(
                                text = "Clear",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    color = colors.red,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable(onClick = onClearEvents)
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                if (securityEvents.isEmpty()) {
                    item {
                        OmniCard {
                            Text(
                                text = "No security events logged. OMNILINK keeps all audit records strictly on this device.",
                                style = MaterialTheme.typography.bodySmall.copy(color = colors.textSecondary)
                            )
                        }
                    }
                } else {
                    items(securityEvents, key = { it.id }) { event ->
                        val sevColor = severityColor(event.severity)
                        val sevIcon = when (event.severity) {
                            SecuritySeverity.CRITICAL, SecuritySeverity.HIGH -> Icons.Rounded.ErrorOutline
                            SecuritySeverity.MEDIUM -> Icons.Rounded.WarningAmber
                            SecuritySeverity.LOW -> Icons.Rounded.Security
                            SecuritySeverity.INFO -> Icons.Rounded.Info
                        }
                        OmniCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.Top
                            ) {
                                OmniCircularIconBadge(icon = sevIcon, tint = sevColor, size = 36.dp)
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
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            color = colors.textPrimary,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    )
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
        }
    }
}

@Composable
private fun AuditCountPill(
    label: String,
    count: Int,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val colors = OmniTheme.colors
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(accent.copy(alpha = if (colors.isDark) 0.12f else 0.08f))
            .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
            .padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = count.toString(),
            style = MaterialTheme.typography.titleLarge.copy(
                color = accent,
                fontWeight = FontWeight.Bold
            )
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(color = colors.textSecondary)
        )
    }
}

@Composable
private fun SecurityAuditRow(
    item: SecurityAuditItem,
    expanded: Boolean,
    onClick: () -> Unit
) {
    val colors = OmniTheme.colors
    val statusColor = when (item.status) {
        SecurityCheckStatus.PASS -> colors.emeraldBright
        SecurityCheckStatus.WARN -> colors.amber
        SecurityCheckStatus.ACTION_REQUIRED -> colors.red
    }
    val statusIcon = when (item.status) {
        SecurityCheckStatus.PASS -> Icons.Rounded.CheckCircle
        SecurityCheckStatus.WARN -> Icons.Rounded.WarningAmber
        SecurityCheckStatus.ACTION_REQUIRED -> Icons.Rounded.ErrorOutline
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = statusIcon,
                contentDescription = item.status.displayName,
                tint = statusColor,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = colors.textPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                )
                Text(
                    text = "${item.category} • ${item.status.displayName}",
                    style = MaterialTheme.typography.labelSmall.copy(color = statusColor)
                )
            }
            Icon(
                imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                contentDescription = if (expanded) "Collapse" else "Expand",
                tint = colors.textMuted,
                modifier = Modifier.size(20.dp)
            )
        }
        AnimatedVisibility(visible = expanded) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 34.dp, top = 8.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.surfaceElevated.copy(alpha = if (colors.isDark) 0.55f else 0.7f))
                    .padding(10.dp)
            ) {
                Text(
                    text = item.description,
                    style = MaterialTheme.typography.bodySmall.copy(color = colors.textPrimary)
                )
                if (item.detail.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = item.detail,
                        style = MaterialTheme.typography.bodySmall.copy(color = colors.textSecondary)
                    )
                }
            }
        }
    }
}
