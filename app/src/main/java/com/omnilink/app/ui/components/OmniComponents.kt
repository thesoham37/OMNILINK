package com.omnilink.app.ui.components

import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BluetoothConnected
import androidx.compose.material.icons.rounded.BluetoothSearching
import androidx.compose.material.icons.rounded.Cable
import androidx.compose.material.icons.rounded.CellTower
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Contactless
import androidx.compose.material.icons.rounded.DesktopWindows
import androidx.compose.material.icons.rounded.DeviceHub
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.DevicesOther
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.Laptop
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.MonitorHeart
import androidx.compose.material.icons.rounded.Nfc
import androidx.compose.material.icons.rounded.PrecisionManufacturing
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material.icons.rounded.Router
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SettingsEthernet
import androidx.compose.material.icons.rounded.SettingsRemote
import androidx.compose.material.icons.rounded.SignalCellularAlt
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.Speaker
import androidx.compose.material.icons.rounded.TabletMac
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material.icons.rounded.Usb
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.Watch
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiFind
import androidx.compose.material.icons.rounded.WifiTethering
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import com.omnilink.app.ui.theme.OmniTheme
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Crisp Canvas-drawn OMNILINK infinity mark with glowing cyan → electric blue → blue-violet stroke.
 */
@Composable
fun OmniInfinityLogo(
    modifier: Modifier = Modifier,
    size: Dp = 88.dp,
    glowing: Boolean = true
) {
    val colors = OmniTheme.colors
    val height = size * 0.56f

    Canvas(modifier = modifier.size(width = size, height = height)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f
        val cy = h / 2f
        val rx = w * 0.40f
        val ry = h * 0.34f

        val path = Path().apply {
            moveTo(cx, cy)
            // Right lobe
            cubicTo(
                cx + rx * 0.46f, cy - ry * 1.15f,
                cx + rx * 1.05f, cy - ry * 1.02f,
                cx + rx * 1.05f, cy
            )
            cubicTo(
                cx + rx * 1.05f, cy + ry * 1.02f,
                cx + rx * 0.46f, cy + ry * 1.15f,
                cx, cy
            )
            // Left lobe
            cubicTo(
                cx - rx * 0.46f, cy - ry * 1.15f,
                cx - rx * 1.05f, cy - ry * 1.02f,
                cx - rx * 1.05f, cy
            )
            cubicTo(
                cx - rx * 1.05f, cy + ry * 1.02f,
                cx - rx * 0.46f, cy + ry * 1.15f,
                cx, cy
            )
            close()
        }

        val strokeWidth = min(w, h) * 0.16f
        val mainBrush = Brush.linearGradient(
            colors = listOf(colors.cyan, colors.brightBlue, colors.blueViolet),
            start = Offset(0f, h * 0.8f),
            end = Offset(w, h * 0.2f)
        )

        if (glowing) {
            val haloAlphaOuter = if (colors.isDark) 0.16f else 0.10f
            val haloAlphaInner = if (colors.isDark) 0.30f else 0.18f
            drawPath(
                path = path,
                brush = Brush.linearGradient(
                    colors = listOf(
                        colors.cyan.copy(alpha = haloAlphaOuter),
                        colors.electricBlue.copy(alpha = haloAlphaOuter),
                        colors.blueViolet.copy(alpha = haloAlphaOuter)
                    ),
                    start = Offset(0f, h),
                    end = Offset(w, 0f)
                ),
                style = Stroke(
                    width = strokeWidth * 2.5f,
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
            )
            drawPath(
                path = path,
                brush = Brush.linearGradient(
                    colors = listOf(
                        colors.cyan.copy(alpha = haloAlphaInner),
                        colors.brightBlue.copy(alpha = haloAlphaInner),
                        colors.blueViolet.copy(alpha = haloAlphaInner)
                    ),
                    start = Offset(0f, h),
                    end = Offset(w, 0f)
                ),
                style = Stroke(
                    width = strokeWidth * 1.55f,
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
            )
        }

        // Core infinity ribbon
        drawPath(
            path = path,
            brush = mainBrush,
            style = Stroke(
                width = strokeWidth,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )

        // Subtle luminous specular inner line
        drawPath(
            path = path,
            brush = Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.72f),
                    colors.cyan.copy(alpha = 0.48f),
                    Color.White.copy(alpha = 0.32f)
                ),
                start = Offset(0f, h * 0.65f),
                end = Offset(w, h * 0.35f)
            ),
            style = Stroke(
                width = strokeWidth * 0.24f,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )
    }
}

/**
 * Rounded 18dp surface card with subtle vertical gradient and refined 1dp border.
 */
@Composable
fun OmniCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    glowAccent: Color? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = OmniTheme.colors
    val shape = RoundedCornerShape(18.dp)

    val borderColor = glowAccent?.copy(alpha = if (colors.isDark) 0.58f else 0.45f)
        ?: colors.cardBorder

    val surfaceBrush = if (colors.isDark) {
        Brush.verticalGradient(
            colors = listOf(
                colors.surfaceElevated.copy(alpha = 0.72f),
                colors.surfaceCard.copy(alpha = 0.92f)
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                colors.surfaceCard,
                colors.surfaceCard.copy(alpha = 0.96f)
            )
        )
    }

    val shadowModifier = if (glowAccent != null && colors.isDark) {
        Modifier.shadow(
            elevation = 10.dp,
            shape = shape,
            ambientColor = glowAccent.copy(alpha = 0.35f),
            spotColor = glowAccent.copy(alpha = 0.35f)
        )
    } else if (!colors.isDark) {
        Modifier.shadow(
            elevation = 4.dp,
            shape = shape,
            ambientColor = Color.Black.copy(alpha = 0.06f),
            spotColor = Color.Black.copy(alpha = 0.06f)
        )
    } else {
        Modifier
    }

    val clickModifier = if (onClick != null) {
        Modifier.clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = ripple(color = (glowAccent ?: colors.cyan).copy(alpha = 0.25f)),
            onClick = onClick
        )
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .then(shadowModifier)
            .clip(shape)
            .background(brush = surfaceBrush, shape = shape)
            .border(width = 1.dp, color = borderColor, shape = shape)
            .then(clickModifier)
    ) {
        if (glowAccent != null) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                glowAccent.copy(alpha = if (colors.isDark) 0.14f else 0.06f),
                                Color.Transparent
                            ),
                            radius = 420f
                        )
                    )
            )
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            content = content
        )
    }
}

/**
 * Pill-shaped electric blue-to-cyan gradient primary action button.
 */
@Composable
fun OmniPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    isDestructive: Boolean = false
) {
    val colors = OmniTheme.colors
    val shape = RoundedCornerShape(50)

    val backgroundBrush = when {
        !enabled -> Brush.horizontalGradient(
            colors = listOf(
                colors.surfaceElevated.copy(alpha = 0.65f),
                colors.surfaceCard.copy(alpha = 0.65f)
            )
        )
        isDestructive -> Brush.horizontalGradient(
            colors = listOf(Color(0xFFB91C1C), colors.red)
        )
        else -> Brush.horizontalGradient(
            colors = listOf(colors.electricBlue, colors.brightBlue, colors.cyan)
        )
    }

    val borderColor = when {
        !enabled -> colors.cardBorder.copy(alpha = 0.5f)
        isDestructive -> colors.red.copy(alpha = 0.6f)
        else -> colors.cyan.copy(alpha = 0.55f)
    }

    val contentColor = if (enabled) Color.White else colors.textMuted

    val shadowModifier = if (enabled) {
        val glow = if (isDestructive) colors.red else colors.electricBlue
        Modifier.shadow(
            elevation = if (colors.isDark) 12.dp else 6.dp,
            shape = shape,
            ambientColor = glow.copy(alpha = 0.45f),
            spotColor = (if (isDestructive) colors.red else colors.cyan).copy(alpha = 0.45f)
        )
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .heightIn(min = 52.dp)
            .then(shadowModifier)
            .clip(shape)
            .background(brush = backgroundBrush, shape = shape)
            .border(width = 1.dp, color = borderColor, shape = shape)
            .clickable(
                enabled = enabled,
                role = Role.Button,
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = Color.White.copy(alpha = 0.25f)),
                onClick = onClick
            )
            .padding(horizontal = 24.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = contentColor
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (icon != null) {
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

/**
 * Compact glowing status badge pill (e.g., "System Ready", "DEMO", "Available").
 */
@Composable
fun OmniStatusPill(
    text: String,
    color: Color,
    leadingIcon: ImageVector? = null,
    modifier: Modifier = Modifier
) {
    val isDark = OmniTheme.colors.isDark
    val shape = RoundedCornerShape(50)

    Row(
        modifier = modifier
            .clip(shape)
            .background(color.copy(alpha = if (isDark) 0.18f else 0.12f))
            .border(
                width = 1.dp,
                color = color.copy(alpha = if (isDark) 0.55f else 0.42f),
                shape = shape
            )
            .padding(horizontal = 12.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(13.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium.copy(
                color = color,
                fontWeight = FontWeight.SemiBold
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Circular translucent tinted icon badge used in lists, hardware checks, and settings.
 */
@Composable
fun OmniCircularIconBadge(
    icon: ImageVector,
    tint: Color,
    size: Dp = 40.dp,
    modifier: Modifier = Modifier
) {
    val isDark = OmniTheme.colors.isDark
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        tint.copy(alpha = if (isDark) 0.28f else 0.18f),
                        tint.copy(alpha = if (isDark) 0.12f else 0.08f)
                    )
                )
            )
            .border(
                width = 1.dp,
                color = tint.copy(alpha = if (isDark) 0.42f else 0.30f),
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(size * 0.5f)
        )
    }
}

/**
 * Animated glowing concentric status ring used on Home Dashboard and Hardware Capability Checker.
 */
@Composable
fun OmniGlowingStatusRing(
    title: String,
    subtitle: String,
    statusColor: Color,
    progress: Float = 1f,
    showCheck: Boolean = true,
    modifier: Modifier = Modifier,
    size: Dp = 200.dp
) {
    val colors = OmniTheme.colors
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 850, easing = FastOutSlowInEasing),
        label = "statusRingProgress"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "statusRingGlow")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "statusRingPulse"
    )

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val minDim = this.size.minDimension
            val center = Offset(this.size.width / 2f, this.size.height / 2f)
            val strokePx = minDim * 0.038f
            val arcRadius = (minDim / 2f) - strokePx * 2.2f
            val topLeft = Offset(center.x - arcRadius, center.y - arcRadius)
            val arcSize = Size(arcRadius * 2f, arcRadius * 2f)

            // Ambient radial backdrop glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        statusColor.copy(alpha = (if (colors.isDark) 0.22f else 0.12f) * pulse),
                        statusColor.copy(alpha = (if (colors.isDark) 0.06f else 0.03f) * pulse),
                        Color.Transparent
                    ),
                    center = center,
                    radius = minDim * 0.54f
                ),
                radius = minDim * 0.54f,
                center = center
            )

            // Subtle dark inner disc
            drawCircle(
                color = if (colors.isDark) {
                    colors.backgroundDeep.copy(alpha = 0.72f)
                } else {
                    colors.surfaceCard.copy(alpha = 0.92f)
                },
                radius = arcRadius - strokePx * 0.7f,
                center = center
            )

            // Track ring
            drawCircle(
                color = statusColor.copy(alpha = 0.18f),
                radius = arcRadius,
                center = center,
                style = Stroke(width = strokePx)
            )

            // Outer faint concentric ring
            drawCircle(
                color = statusColor.copy(alpha = 0.14f * pulse),
                radius = arcRadius + strokePx * 1.4f,
                center = center,
                style = Stroke(width = 1.5.dp.toPx())
            )

            if (animatedProgress > 0f) {
                val sweepAngle = 360f * animatedProgress
                val arcGradient = Brush.sweepGradient(
                    colors = listOf(
                        statusColor,
                        colors.cyan,
                        statusColor.copy(alpha = 0.9f),
                        statusColor
                    ),
                    center = center
                )

                // Soft glow under active arc
                drawArc(
                    brush = arcGradient,
                    startAngle = -90f,
                    sweepAngle = sweepAngle,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    alpha = 0.30f * pulse,
                    style = Stroke(width = strokePx * 2.7f, cap = StrokeCap.Round)
                )

                // Crisp foreground arc
                drawArc(
                    brush = arcGradient,
                    startAngle = -90f,
                    sweepAngle = sweepAngle,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
            }
        }

        Column(
            modifier = Modifier
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (showCheck) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = statusColor,
                    modifier = Modifier.size((size.value * 0.19f).dp)
                )
                Spacer(modifier = Modifier.height(6.dp))
            }
            if (title.isNotEmpty()) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = colors.textPrimary,
                        fontWeight = FontWeight.Bold
                    ),
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (subtitle.isNotEmpty()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = colors.textSecondary
                    ),
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Infinite-animated cyan radar scanner with concentric rings, sweep beam, and pulsing blips.
 */
@Composable
fun OmniRadarScanner(
    isScanning: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 210.dp
) {
    val colors = OmniTheme.colors

    val sweepAngle: Float
    val centerPulse: Float
    if (isScanning) {
        val infiniteTransition = rememberInfiniteTransition(label = "radarScanner")
        val animatedSweep by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2800, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "radarSweepAngle"
        )
        val animatedPulse by infiniteTransition.animateFloat(
            initialValue = 0.78f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "radarCenterPulse"
        )
        sweepAngle = animatedSweep
        centerPulse = animatedPulse
    } else {
        sweepAngle = 0f
        centerPulse = 0.7f
    }

    val blips = remember {
        listOf(
            Triple(0.38f, 42f, 4.0f),
            Triple(0.64f, 128f, 3.5f),
            Triple(0.52f, 225f, 4.5f),
            Triple(0.76f, 305f, 3.2f),
            Triple(0.32f, 280f, 2.8f)
        )
    }

    Canvas(modifier = modifier.size(size)) {
        val minDim = this.size.minDimension
        val radius = minDim / 2f - 4.dp.toPx()
        val center = Offset(this.size.width / 2f, this.size.height / 2f)

        // Subtle circular radar backdrop
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    colors.cyan.copy(alpha = if (colors.isDark) 0.16f else 0.10f),
                    colors.electricBlue.copy(alpha = if (colors.isDark) 0.08f else 0.04f),
                    Color.Transparent
                ),
                center = center,
                radius = radius
            ),
            radius = radius,
            center = center
        )

        // Concentric rings
        val ringFractions = listOf(0.25f, 0.50f, 0.75f, 1.0f)
        ringFractions.forEach { fraction ->
            drawCircle(
                color = colors.cyan.copy(alpha = if (fraction == 1f) 0.36f else 0.20f),
                radius = radius * fraction,
                center = center,
                style = Stroke(width = if (fraction == 1f) 1.5.dp.toPx() else 1.dp.toPx())
            )
        }

        // Crosshairs
        drawLine(
            color = colors.cyan.copy(alpha = 0.16f),
            start = Offset(center.x - radius, center.y),
            end = Offset(center.x + radius, center.y),
            strokeWidth = 1.dp.toPx()
        )
        drawLine(
            color = colors.cyan.copy(alpha = 0.16f),
            start = Offset(center.x, center.y - radius),
            end = Offset(center.x, center.y + radius),
            strokeWidth = 1.dp.toPx()
        )

        if (isScanning) {
            rotate(degrees = sweepAngle, pivot = center) {
                drawArc(
                    brush = Brush.sweepGradient(
                        0.0f to Color.Transparent,
                        0.68f to Color.Transparent,
                        0.92f to colors.electricBlue.copy(alpha = 0.24f),
                        1.0f to colors.cyan.copy(alpha = 0.58f),
                        center = center
                    ),
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = true,
                    topLeft = Offset(center.x - radius, center.y - radius),
                    size = Size(radius * 2f, radius * 2f)
                )
                // Crisp leading beam line
                drawLine(
                    brush = Brush.linearGradient(
                        colors = listOf(colors.cyan.copy(alpha = 0.95f), colors.cyan.copy(alpha = 0.3f)),
                        start = center,
                        end = Offset(center.x + radius, center.y)
                    ),
                    start = center,
                    end = Offset(center.x + radius, center.y),
                    strokeWidth = 2.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        }

        // Blip dots reacting to sweep angle
        blips.forEach { (distFraction, angleDeg, dotRadiusDp) ->
            val rad = angleDeg * (PI / 180.0)
            val bx = center.x + (radius * distFraction) * cos(rad).toFloat()
            val by = center.y + (radius * distFraction) * sin(rad).toFloat()
            val delta = if (isScanning) {
                val raw = (sweepAngle - angleDeg + 360f) % 360f
                raw
            } else {
                180f
            }
            val visibility = if (isScanning) {
                (1f - (delta / 220f)).coerceIn(0.22f, 1f)
            } else {
                0.35f
            }
            val dotPx = dotRadiusDp.dp.toPx()
            drawCircle(
                color = colors.cyan.copy(alpha = 0.28f * visibility),
                radius = dotPx * 2.2f,
                center = Offset(bx, by)
            )
            drawCircle(
                color = colors.cyan.copy(alpha = visibility),
                radius = dotPx,
                center = Offset(bx, by)
            )
        }

        // Glowing center emitter orb
        val orbPulse = if (isScanning) centerPulse else 0.7f
        drawCircle(
            color = colors.cyan.copy(alpha = 0.28f * orbPulse),
            radius = 18.dp.toPx() * orbPulse,
            center = center
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color.White, colors.cyan, colors.electricBlue),
                center = center,
                radius = 9.dp.toPx()
            ),
            radius = 9.dp.toPx(),
            center = center
        )
    }
}

/**
 * Smooth Canvas-drawn live ECG-style waveform chart with grid lines and vertical gradient fill.
 */
@Composable
fun OmniWaveformChart(
    samples: List<Float>,
    lineColor: Color,
    modifier: Modifier = Modifier
) {
    val colors = OmniTheme.colors

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(120.dp)
    ) {
        val w = size.width
        val h = size.height
        val padV = 10.dp.toPx()
        val usableH = (h - padV * 2f).coerceAtLeast(1f)

        // Subtle horizontal grid lines
        val gridRows = 4
        for (i in 0..gridRows) {
            val y = padV + usableH * (i.toFloat() / gridRows)
            drawLine(
                color = colors.cardBorder.copy(alpha = if (colors.isDark) 0.45f else 0.55f),
                start = Offset(0f, y),
                end = Offset(w, y),
                strokeWidth = 0.75.dp.toPx()
            )
        }

        // Subtle vertical grid lines
        val gridCols = 6
        for (i in 1 until gridCols) {
            val x = w * (i.toFloat() / gridCols)
            drawLine(
                color = colors.cardBorder.copy(alpha = if (colors.isDark) 0.28f else 0.35f),
                start = Offset(x, padV),
                end = Offset(x, h - padV),
                strokeWidth = 0.75.dp.toPx()
            )
        }

        if (samples.size < 2) {
            val midY = h / 2f
            drawLine(
                color = lineColor.copy(alpha = 0.55f),
                start = Offset(0f, midY),
                end = Offset(w, midY),
                strokeWidth = 2.dp.toPx()
            )
            return@Canvas
        }

        val minVal = samples.minOrNull() ?: 0f
        val maxVal = samples.maxOrNull() ?: 1f
        val span = (maxVal - minVal).takeIf { abs(it) > 0.0001f } ?: 1f
        val isUnitRange = minVal >= -0.05f && maxVal <= 1.05f

        val points = samples.mapIndexed { index, raw ->
            val x = w * (index.toFloat() / (samples.size - 1))
            val normalized = if (isUnitRange) {
                raw.coerceIn(0f, 1f)
            } else {
                ((raw - minVal) / span).coerceIn(0f, 1f)
            }
            val y = padV + usableH * (1f - normalized)
            Offset(x, y)
        }

        val linePath = Path().apply {
            moveTo(points.first().x, points.first().y)
            for (i in 0 until points.size - 1) {
                val p0 = points[i]
                val p1 = points[i + 1]
                val midX = (p0.x + p1.x) / 2f
                cubicTo(midX, p0.y, midX, p1.y, p1.x, p1.y)
            }
        }

        val fillPath = Path().apply {
            addPath(linePath)
            lineTo(points.last().x, h - padV)
            lineTo(points.first().x, h - padV)
            close()
        }

        // Gradient fill below curve
        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(
                    lineColor.copy(alpha = if (colors.isDark) 0.34f else 0.24f),
                    lineColor.copy(alpha = 0.06f),
                    Color.Transparent
                ),
                startY = padV,
                endY = h - padV
            )
        )

        // Outer soft glow line
        drawPath(
            path = linePath,
            color = lineColor.copy(alpha = 0.28f),
            style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        // Crisp foreground waveform
        drawPath(
            path = linePath,
            color = lineColor,
            style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        // Live endpoint indicator dot
        val last = points.last()
        drawCircle(
            color = lineColor.copy(alpha = 0.32f),
            radius = 8.dp.toPx(),
            center = last
        )
        drawCircle(
            color = Color.White,
            radius = 3.5.dp.toPx(),
            center = last
        )
    }
}

/**
 * Clean top app bar supporting optional back arrow, menu button, centered title, and trailing slot.
 */
@Composable
fun OmniTopBar(
    title: String,
    onBack: (() -> Unit)? = null,
    onMenu: (() -> Unit)? = null,
    trailing: @Composable RowScope.() -> Unit = {}
) {
    val colors = OmniTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.width(48.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            when {
                onBack != null -> IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = colors.textPrimary
                    )
                }
                onMenu != null -> IconButton(onClick = onMenu) {
                    Icon(
                        imageVector = Icons.Rounded.Menu,
                        contentDescription = "Menu",
                        tint = colors.textPrimary
                    )
                }
            }
        }

        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge.copy(
                color = colors.textPrimary,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.4.sp
            ),
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )

        Row(
            modifier = Modifier
                .widthIn(min = 48.dp)
                .padding(end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.End,
            content = trailing
        )
    }
}

private data class OmniNavItem(
    val route: String,
    val label: String,
    val icon: ImageVector
)

private val OmniBottomNavItems = listOf(
    OmniNavItem(route = "home", label = "Home", icon = Icons.Rounded.Home),
    OmniNavItem(route = "discovery", label = "Discover", icon = Icons.Rounded.Radar),
    OmniNavItem(route = "devices", label = "Devices", icon = Icons.Rounded.Devices),
    OmniNavItem(route = "monitoring", label = "Monitor", icon = Icons.Rounded.MonitorHeart),
    OmniNavItem(route = "settings", label = "Settings", icon = Icons.Rounded.Settings)
)

/**
 * 5-tab bottom navigation bar matching the OMNILINK reference board.
 */
@Composable
fun OmniBottomNavBar(
    selectedRoute: String,
    onNavigate: (String) -> Unit
) {
    val colors = OmniTheme.colors

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                if (colors.isDark) {
                    colors.navBarBg.copy(alpha = 0.96f)
                } else {
                    colors.navBarBg
                }
            )
            .navigationBarsPadding()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(colors.cardBorder.copy(alpha = if (colors.isDark) 0.7f else 0.9f))
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            OmniBottomNavItems.forEach { item ->
                val isSelected = selectedRoute.equals(item.route, ignoreCase = true)
                val tint by animateColorAsState(
                    targetValue = if (isSelected) colors.cyan else colors.textMuted,
                    animationSpec = tween(durationMillis = 200),
                    label = "navItemTint"
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(color = colors.cyan.copy(alpha = 0.18f)),
                            onClick = { onNavigate(item.route) }
                        )
                        .padding(vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(
                                if (isSelected) {
                                    colors.cyan.copy(alpha = if (colors.isDark) 0.16f else 0.12f)
                                } else {
                                    Color.Transparent
                                }
                            )
                            .padding(horizontal = 14.dp, vertical = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = item.label,
                            tint = tint,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = tint,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/**
 * Generates and renders a crisp, real scannable QR code on a white rounded container using ZXing.
 */
@Composable
fun OmniQrCodeView(
    payload: String,
    modifier: Modifier = Modifier,
    size: Dp = 200.dp
) {
    val colors = OmniTheme.colors
    val qrBitmap = remember(payload) {
        if (payload.isBlank()) {
            null
        } else {
            runCatching {
                val matrixSize = 512
                val hints = mapOf(
                    EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.M,
                    EncodeHintType.MARGIN to 1,
                    EncodeHintType.CHARACTER_SET to "UTF-8"
                )
                val bitMatrix = QRCodeWriter().encode(
                    payload,
                    BarcodeFormat.QR_CODE,
                    matrixSize,
                    matrixSize,
                    hints
                )
                val width = bitMatrix.width
                val height = bitMatrix.height
                val pixels = IntArray(width * height)
                val darkColor = AndroidColor.rgb(5, 11, 26)
                val lightColor = AndroidColor.WHITE
                for (y in 0 until height) {
                    val rowOffset = y * width
                    for (x in 0 until width) {
                        pixels[rowOffset + x] = if (bitMatrix[x, y]) darkColor else lightColor
                    }
                }
                Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).apply {
                    setPixels(pixels, 0, width, 0, 0, width, height)
                }
            }.getOrNull()
        }
    }

    Box(
        modifier = modifier
            .size(size)
            .shadow(
                elevation = if (colors.isDark) 14.dp else 6.dp,
                shape = RoundedCornerShape(18.dp),
                ambientColor = colors.cyan.copy(alpha = 0.25f),
                spotColor = colors.cyan.copy(alpha = 0.25f)
            )
            .clip(RoundedCornerShape(18.dp))
            .background(Color.White)
            .border(
                width = 1.5.dp,
                color = colors.cyan.copy(alpha = 0.45f),
                shape = RoundedCornerShape(18.dp)
            )
            .padding(12.dp),
        contentAlignment = Alignment.Center
    ) {
        if (qrBitmap != null) {
            Image(
                bitmap = qrBitmap.asImageBitmap(),
                contentDescription = "QR Pairing Code",
                filterQuality = FilterQuality.None,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.QrCode2,
                    contentDescription = "QR unavailable",
                    tint = Color(0xFF475569),
                    modifier = Modifier.size(48.dp)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "QR unavailable",
                    style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF475569))
                )
            }
        }
    }
}

/**
 * Full-screen atmospheric background matching OMNILINK dark midnight-navy and clean daylight light themes.
 */
@Composable
fun OmniScreenBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val colors = OmniTheme.colors

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                if (colors.isDark) {
                    Brush.verticalGradient(
                        colors = listOf(
                            colors.backgroundDeep,
                            colors.background,
                            Color(0xFF030712)
                        )
                    )
                } else {
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFFEAF2FC),
                            colors.background,
                            Color(0xFFF8FAFE)
                        )
                    )
                }
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Subtle top-center atmospheric glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        if (colors.isDark) colors.electricBlue.copy(alpha = 0.16f)
                        else colors.cyan.copy(alpha = 0.08f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.5f, size.height * 0.06f),
                    radius = size.width * 0.92f
                ),
                radius = size.width * 0.92f,
                center = Offset(size.width * 0.5f, size.height * 0.06f)
            )
            // Subtle lower accent glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        if (colors.isDark) colors.cyan.copy(alpha = 0.07f)
                        else colors.electricBlue.copy(alpha = 0.04f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.85f, size.height * 0.88f),
                    radius = size.width * 0.72f
                ),
                radius = size.width * 0.72f,
                center = Offset(size.width * 0.85f, size.height * 0.88f)
            )
        }
        content()
    }
}

/**
 * Refined glowing cyan toggle switch matching the Connections screen in the reference board.
 */
@Composable
fun OmniSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    enabled: Boolean = true
) {
    val colors = OmniTheme.colors
    val trackWidth = 50.dp
    val trackHeight = 28.dp
    val thumbSize = 22.dp
    val thumbPadding = 3.dp

    val thumbOffset by animateDpAsState(
        targetValue = if (checked) trackWidth - thumbSize - thumbPadding else thumbPadding,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "omniSwitchThumb"
    )

    val trackColor by animateColorAsState(
        targetValue = when {
            !enabled && checked -> colors.cyan.copy(alpha = 0.35f)
            !enabled -> colors.cardBorder.copy(alpha = 0.35f)
            checked -> colors.cyan
            else -> if (colors.isDark) Color(0xFF12233E) else Color(0xFFCBD5E1)
        },
        animationSpec = tween(durationMillis = 180),
        label = "omniSwitchTrack"
    )

    val borderColor = when {
        !enabled -> colors.cardBorder.copy(alpha = 0.3f)
        checked -> colors.cyan.copy(alpha = 0.9f)
        else -> colors.cardBorder
    }

    Box(
        modifier = Modifier
            .size(width = trackWidth, height = trackHeight)
            .clip(RoundedCornerShape(50))
            .background(
                if (checked && enabled) {
                    Brush.horizontalGradient(
                        colors = listOf(colors.electricBlue, colors.cyan)
                    )
                } else {
                    Brush.horizontalGradient(
                        colors = listOf(trackColor, trackColor)
                    )
                }
            )
            .border(width = 1.dp, color = borderColor, shape = RoundedCornerShape(50))
            .toggleable(
                value = checked,
                enabled = enabled,
                role = Role.Switch,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onValueChange = onCheckedChange
            ),
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .size(thumbSize)
                .shadow(elevation = if (enabled) 3.dp else 0.dp, shape = CircleShape)
                .clip(CircleShape)
                .background(if (enabled) Color.White else Color.White.copy(alpha = 0.6f))
        )
    }
}

/**
 * Maps a device category identifier string to a Material Rounded icon without depending on domain enums.
 */
fun OmniDeviceIcon(categoryName: String): ImageVector = when (categoryName.trim().uppercase()) {
    "SMARTPHONE", "PHONE", "MOBILE" -> Icons.Rounded.Smartphone
    "LAPTOP" -> Icons.Rounded.Laptop
    "COMPUTER", "DESKTOP", "PC" -> Icons.Rounded.DesktopWindows
    "TABLET" -> Icons.Rounded.TabletMac
    "TELEVISION", "TV", "SMART_TV" -> Icons.Rounded.Tv
    "CAMERA", "IP_CAMERA", "CCTV" -> Icons.Rounded.Videocam
    "SPEAKER", "AUDIO_SPEAKER", "SOUNDBAR" -> Icons.Rounded.Speaker
    "HEADPHONES", "HEADSET", "EARBUDS" -> Icons.Rounded.Headphones
    "PRINTER" -> Icons.Rounded.Print
    "WEARABLE", "WATCH", "SMARTWATCH" -> Icons.Rounded.Watch
    "SMART_HOME_APPLIANCE", "SMART_HOME", "APPLIANCE", "LIGHT", "BULB", "SMART_BULB" -> Icons.Rounded.Lightbulb
    "SENSOR", "IOT_SENSOR" -> Icons.Rounded.Sensors
    "INDUSTRIAL", "PLC", "MACHINERY", "MODBUS" -> Icons.Rounded.PrecisionManufacturing
    else -> Icons.Rounded.DevicesOther
}

/**
 * Maps a connectivity technology identifier string to a Material Rounded icon without depending on domain enums.
 */
fun OmniTechIcon(techName: String): ImageVector = when (techName.trim().uppercase()) {
    "WIFI", "WI-FI", "WI_FI" -> Icons.Rounded.Wifi
    "WIFI_DIRECT", "WI-FI_DIRECT", "P2P" -> Icons.Rounded.WifiTethering
    "WIFI_AWARE", "NAN" -> Icons.Rounded.WifiFind
    "BLUETOOTH_CLASSIC", "BLUETOOTH", "BT" -> Icons.Rounded.Bluetooth
    "BLE", "BLUETOOTH_LE" -> Icons.Rounded.BluetoothSearching
    "GATT" -> Icons.Rounded.BluetoothConnected
    "NFC" -> Icons.Rounded.Nfc
    "UWB" -> Icons.Rounded.TrackChanges
    "INFRARED", "IR" -> Icons.Rounded.SettingsRemote
    "CELLULAR_4G_5G", "CELLULAR", "MOBILE", "MOBILE_NETWORK", "4G", "5G" -> Icons.Rounded.SignalCellularAlt
    "USB_C", "USBC", "USB" -> Icons.Rounded.Usb
    "USB_OTG", "OTG" -> Icons.Rounded.Cable
    "ETHERNET_ADAPTER", "ETHERNET", "LAN" -> Icons.Rounded.SettingsEthernet
    "MATTER" -> Icons.Rounded.Hub
    "THREAD" -> Icons.Rounded.Router
    "ZIGBEE" -> Icons.Rounded.DeviceHub
    "Z_WAVE", "ZWAVE" -> Icons.Rounded.Radar
    "LORAWAN", "LORA" -> Icons.Rounded.CellTower
    "RFID" -> Icons.Rounded.Contactless
    else -> Icons.Rounded.Hub
}
