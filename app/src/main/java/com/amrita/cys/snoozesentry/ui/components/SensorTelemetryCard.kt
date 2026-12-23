package com.amrita.cys.snoozesentry.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.amrita.cys.snoozesentry.data.SensorTelemetry
import com.amrita.cys.snoozesentry.data.SessionStatus
import com.amrita.cys.snoozesentry.ui.theme.*

@Composable
fun SensorTelemetryCard(
    telemetry: SensorTelemetry,
    sensitivity: Float,
    sessionStatus: SessionStatus,
    onSensitivityChange: (Float) -> Unit,
    onSimulatePickup: () -> Unit,
    onToggleArm: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isArmed = sessionStatus == SessionStatus.ARMED
    val isAlert = sessionStatus == SessionStatus.INTRUSION_DETECTED

    val statusColor by animateColorAsState(
        targetValue = when {
            isAlert -> CyberRed
            isArmed -> CyberAmber
            else -> CyberGreen
        },
        label = "statusColor"
    )

    val motionFraction by animateFloatAsState(
        targetValue = (telemetry.delta / 6f).coerceIn(0f, 1f),
        label = "motionFraction"
    )

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CyberCard),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = Brush.horizontalGradient(
                listOf(statusColor.copy(alpha = 0.5f), CyberCardBorder)
            )
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(statusColor)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "PHASE 1: MOTION & LOCK MONITOR",
                        color = TextPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )
                }

                // Status Badge
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = statusColor.copy(alpha = 0.2f),
                    border = CardDefaults.outlinedCardBorder().copy(
                        brush = Brush.horizontalGradient(listOf(statusColor, statusColor))
                    )
                ) {
                    Text(
                        text = when (sessionStatus) {
                            SessionStatus.ARMED -> "ARMED / SNOOZE ACTIVE"
                            SessionStatus.INTRUSION_DETECTED -> "🚨 INTRUSION DETECTED"
                            SessionStatus.RESOLVED_SAFE -> "RESOLVED (SAFE)"
                            SessionStatus.IDLE -> "STANDBY (READY)"
                        },
                        color = statusColor,
                        fontSize = 10.5.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Accelerometer 3-Axis Display
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AxisTile(name = "X-AXIS", value = telemetry.x, unit = "m/s²", modifier = Modifier.weight(1f))
                AxisTile(name = "Y-AXIS", value = telemetry.y, unit = "m/s²", modifier = Modifier.weight(1f))
                AxisTile(name = "Z-AXIS", value = telemetry.z, unit = "m/s²", modifier = Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Live Motion Delta Meter
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(CyberSurface)
                    .padding(12.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Physical Motion Spike (Δa):",
                            color = TextSecondary,
                            fontSize = 12.sp
                        )
                        Text(
                            text = "${"%.2f".format(telemetry.delta)} m/s² (Threshold: ${"%.1f".format(sensitivity)})",
                            color = if (telemetry.delta > sensitivity) CyberRed else CyberCyan,
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    LinearProgressIndicator(
                        progress = { motionFraction },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = if (telemetry.delta > sensitivity) CyberRed else CyberCyan,
                        trackColor = CyberCardBorder
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (telemetry.isStill) "State: Still on Desk" else "State: Motion Detected",
                            color = if (telemetry.isStill) CyberGreen else CyberAmber,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = "Peak: |a| = ${"%.2f".format(telemetry.magnitude)} m/s²",
                            color = TextMuted,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Sensitivity Threshold Controls
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Pickup Sensitivity Threshold:",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                    Text(
                        text = "${"%.1f".format(sensitivity)} m/s²",
                        color = AmritaGold,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                }

                Slider(
                    value = sensitivity,
                    onValueChange = onSensitivityChange,
                    valueRange = 1.0f..5.0f,
                    steps = 8,
                    colors = SliderDefaults.colors(
                        thumbColor = AmritaCrimson,
                        activeTrackColor = AmritaCrimson,
                        inactiveTrackColor = CyberCardBorder
                    )
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "High (1.2)", color = TextMuted, fontSize = 10.sp)
                    Text(text = "Normal (2.6)", color = TextMuted, fontSize = 10.sp)
                    Text(text = "Low (4.5)", color = TextMuted, fontSize = 10.sp)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Arm / Disarm Button
                Button(
                    onClick = onToggleArm,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isArmed) CyberRed else AmritaCrimson
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(
                        imageVector = if (isArmed) Icons.Default.LockOpen else Icons.Default.Lock,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isArmed) "Disarm Monitor" else "Arm Unattended Mode",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Simulate Pickup Button (for quick professor/demo presentation)
                OutlinedButton(
                    onClick = onSimulatePickup,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = CyberCyan
                    ),
                    border = ButtonDefaults.outlinedButtonBorder.copy(
                        brush = Brush.horizontalGradient(listOf(CyberCyan, CyberCyan))
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Vibration,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Simulate Pickup",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun AxisTile(
    name: String,
    value: Float,
    unit: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(CyberSurface)
            .border(1.dp, CyberCardBorder, RoundedCornerShape(8.dp))
            .padding(vertical = 8.dp, horizontal = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = name,
                color = TextMuted,
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "${"%.2f".format(value)}",
                color = TextPrimary,
                fontSize = 13.5.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = unit,
                color = TextMuted,
                fontSize = 9.sp
            )
        }
    }
}
