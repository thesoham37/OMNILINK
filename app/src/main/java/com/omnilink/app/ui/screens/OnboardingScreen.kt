package com.omnilink.app.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.CellTower
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Nfc
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.SettingsRemote
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SignalCellularAlt
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material.icons.rounded.Usb
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.omnilink.app.R
import com.omnilink.app.ui.components.OmniCard
import com.omnilink.app.ui.components.OmniCircularIconBadge
import com.omnilink.app.ui.components.OmniPrimaryButton
import com.omnilink.app.ui.components.OmniScreenBackground
import com.omnilink.app.ui.components.OmniStatusPill
import com.omnilink.app.ui.theme.OmniTheme
import kotlinx.coroutines.launch

@Composable
fun OnboardingScreen(
    onGetStarted: () -> Unit,
    onSkip: () -> Unit
) {
    val colors = OmniTheme.colors
    val pagerState = rememberPagerState(pageCount = { 3 })
    val scope = rememberCoroutineScope()

    OmniScreenBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { page ->
                when (page) {
                    0 -> OnboardingWelcomePage()
                    1 -> OnboardingHubPage()
                    else -> OnboardingPrivacyPage()
                }
            }

            // Smooth animated indicator dots
            Row(
                modifier = Modifier.padding(vertical = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(3) { index ->
                    val isSelected = pagerState.currentPage == index
                    val width by animateDpAsState(
                        targetValue = if (isSelected) 26.dp else 8.dp,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium
                        ),
                        label = "dotWidth"
                    )
                    val dotColor by animateColorAsState(
                        targetValue = if (isSelected) colors.cyan else colors.textMuted.copy(alpha = 0.45f),
                        animationSpec = tween(220),
                        label = "dotColor"
                    )
                    Box(
                        modifier = Modifier
                            .height(8.dp)
                            .width(width)
                            .clip(RoundedCornerShape(50))
                            .background(
                                if (isSelected) {
                                    Brush.horizontalGradient(
                                        colors = listOf(colors.electricBlue, colors.cyan)
                                    )
                                } else {
                                    Brush.horizontalGradient(
                                        colors = listOf(dotColor, dotColor)
                                    )
                                }
                            )
                    )
                }
            }

            // Primary action pill + Skip text button
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                OmniPrimaryButton(
                    text = "Get Started",
                    icon = Icons.AutoMirrored.Rounded.ArrowForward,
                    onClick = {
                        if (pagerState.currentPage < 2) {
                            scope.launch {
                                pagerState.animateScrollToPage(pagerState.currentPage + 1)
                            }
                        } else {
                            onGetStarted()
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(6.dp))
                TextButton(
                    onClick = onSkip,
                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "Skip",
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = colors.textSecondary,
                            fontWeight = FontWeight.Medium
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun OnboardingWelcomePage() {
    val colors = OmniTheme.colors
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "Welcome to\nOMNILINK",
            style = MaterialTheme.typography.headlineLarge.copy(
                color = colors.textPrimary,
                fontWeight = FontWeight.Bold,
                lineHeight = 40.sp,
                letterSpacing = 0.6.sp
            ),
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "Connect • Control • Manage\nAll Your Devices",
            style = MaterialTheme.typography.bodyLarge.copy(
                color = colors.textSecondary,
                lineHeight = 24.sp
            ),
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(28.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(310.dp)
                .clip(RoundedCornerShape(24.dp))
                .border(
                    width = 1.dp,
                    color = colors.cyan.copy(alpha = if (colors.isDark) 0.35f else 0.25f),
                    shape = RoundedCornerShape(24.dp)
                )
                .background(Color(0xFF050B1A))
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_onboarding_ecosystem),
                contentDescription = "OMNILINK Device Ecosystem",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.0f to Color.Transparent,
                            0.72f to Color.Transparent,
                            1.0f to Color(0xAA050B1A)
                        )
                    )
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        OmniStatusPill(
            text = "One App. Infinite Possibilities.",
            color = colors.cyan
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OnboardingHubPage() {
    val colors = OmniTheme.colors
    val nativeTechs = listOf(
        Triple("Wi-Fi", Icons.Rounded.Wifi, colors.cyan),
        Triple("Bluetooth / BLE", Icons.Rounded.Bluetooth, colors.brightBlue),
        Triple("NFC", Icons.Rounded.Nfc, colors.amber),
        Triple("USB OTG", Icons.Rounded.Usb, colors.emerald),
        Triple("UWB", Icons.Rounded.TrackChanges, colors.blueViolet),
        Triple("Infrared", Icons.Rounded.SettingsRemote, colors.red),
        Triple("Cellular 4G/5G", Icons.Rounded.SignalCellularAlt, colors.emeraldBright)
    )
    val expansionTechs = listOf("Matter", "Thread", "Zigbee", "Z-Wave", "LoRaWAN")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(92.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            colors.cyan.copy(alpha = if (colors.isDark) 0.28f else 0.16f),
                            colors.electricBlue.copy(alpha = if (colors.isDark) 0.12f else 0.08f)
                        )
                    )
                )
                .border(
                    width = 1.5.dp,
                    color = colors.cyan.copy(alpha = 0.55f),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Hub,
                contentDescription = null,
                tint = colors.cyan,
                modifier = Modifier.size(44.dp)
            )
        }
        Spacer(modifier = Modifier.height(22.dp))
        Text(
            text = "Mobile-First\nUniversal Hub",
            style = MaterialTheme.typography.headlineLarge.copy(
                color = colors.textPrimary,
                fontWeight = FontWeight.Bold,
                lineHeight = 38.sp
            ),
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "Zero external hub required for built-in smartphone radios, plus clean expansion adapters for smart home mesh.",
            style = MaterialTheme.typography.bodyMedium.copy(
                color = colors.textSecondary,
                lineHeight = 21.sp
            ),
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(22.dp))

        OmniCard(glowAccent = colors.electricBlue) {
            Text(
                text = "Native Smartphone Radios",
                style = MaterialTheme.typography.titleSmall.copy(
                    color = colors.textPrimary,
                    fontWeight = FontWeight.SemiBold
                )
            )
            Spacer(modifier = Modifier.height(12.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                nativeTechs.forEach { (label, icon, tint) ->
                    OmniStatusPill(
                        text = label,
                        color = tint,
                        leadingIcon = icon
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        OmniCard(glowAccent = colors.blueViolet) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                OmniCircularIconBadge(
                    icon = Icons.Rounded.CellTower,
                    tint = colors.blueViolet,
                    size = 36.dp
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Future Ecosystem Expansion",
                        style = MaterialTheme.typography.titleSmall.copy(
                            color = colors.textPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                    Text(
                        text = "Ready for bridge & USB adapter modules",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = colors.textSecondary
                        )
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                expansionTechs.forEach { name ->
                    OmniStatusPill(
                        text = name,
                        color = colors.blueViolet
                    )
                }
            }
        }
    }
}

@Composable
private fun OnboardingPrivacyPage() {
    val colors = OmniTheme.colors
    val pillars = listOf(
        Triple(
            "Android Keystore AES-256-GCM",
            "Device credentials and pairing secrets stay encrypted in hardware-backed storage.",
            Icons.Rounded.Lock
        ),
        Triple(
            "Local-First Room Registry",
            "Your device inventory, logs, and rules live directly on your phone — zero cloud lock-in.",
            Icons.Rounded.Storage
        ),
        Triple(
            "Zero Tracking & Telemetry",
            "No third-party analytics, ads, or silent background scanning without consent.",
            Icons.Rounded.VisibilityOff
        ),
        Triple(
            "Capability-Gated Controls",
            "Every action checks permissions, hardware availability, and device trust level first.",
            Icons.Rounded.VerifiedUser
        )
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(92.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            colors.emerald.copy(alpha = if (colors.isDark) 0.28f else 0.16f),
                            colors.cyan.copy(alpha = if (colors.isDark) 0.10f else 0.06f)
                        )
                    )
                )
                .border(
                    width = 1.5.dp,
                    color = colors.emerald.copy(alpha = 0.55f),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Shield,
                contentDescription = null,
                tint = colors.emerald,
                modifier = Modifier.size(44.dp)
            )
        }
        Spacer(modifier = Modifier.height(22.dp))
        Text(
            text = "Private & Encrypted\nby Design",
            style = MaterialTheme.typography.headlineLarge.copy(
                color = colors.textPrimary,
                fontWeight = FontWeight.Bold,
                lineHeight = 38.sp
            ),
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "Built from the ground up with transparent security safeguards you can inspect anytime.",
            style = MaterialTheme.typography.bodyMedium.copy(
                color = colors.textSecondary,
                lineHeight = 21.sp
            ),
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(20.dp))

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            pillars.forEach { (title, description, icon) ->
                PrivacyPillarRow(
                    title = title,
                    description = description,
                    icon = icon,
                    accent = colors.emerald
                )
            }
        }
    }
}

@Composable
private fun PrivacyPillarRow(
    title: String,
    description: String,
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
                size = 42.dp
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        color = colors.textPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = colors.textSecondary,
                        lineHeight = 17.sp
                    )
                )
            }
        }
    }
}
