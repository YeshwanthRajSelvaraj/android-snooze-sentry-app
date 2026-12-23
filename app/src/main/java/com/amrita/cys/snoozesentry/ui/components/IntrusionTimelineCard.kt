package com.amrita.cys.snoozesentry.ui.components

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.amrita.cys.snoozesentry.data.IntrusionEvent
import com.amrita.cys.snoozesentry.data.MonitoringSession
import com.amrita.cys.snoozesentry.data.SessionStatus
import com.amrita.cys.snoozesentry.ui.theme.*
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun IntrusionTimelineCard(
    session: MonitoringSession?,
    events: List<IntrusionEvent>,
    onPhotoClick: (String) -> Unit,
    onShareReport: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CyberCard),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = androidx.compose.ui.graphics.SolidColor(CyberCardBorder)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Header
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
                            .background(AmritaGold)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "PHASE 3: INTRUSION REPORT & TIMELINE",
                        color = TextPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )
                }

                IconButton(
                    onClick = onShareReport,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = "Share Report",
                        tint = AmritaGold
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Summary Metrics Row
            if (session != null) {
                val durationSec = if (session.endTime > 0) {
                    (session.endTime - session.startTime) / 1000
                } else {
                    (System.currentTimeMillis() - session.startTime) / 1000
                }

                val photosCount = events.count { !it.photoPath.isNullOrBlank() }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MetricBox(
                        label = "ABSENCE",
                        value = "${durationSec}s",
                        sub = if (session.endTime > 0) "Completed" else "Running",
                        color = CyberCyan,
                        modifier = Modifier.weight(1f)
                    )
                    MetricBox(
                        label = "PEAK SPIKE",
                        value = "${"%.1f".format(session.maxMotionG)}",
                        sub = "m/s² accel",
                        color = if (session.maxMotionG > 2.5f) CyberRed else CyberGreen,
                        modifier = Modifier.weight(1f)
                    )
                    MetricBox(
                        label = "APPS OPENED",
                        value = "${session.appsOpenedCount}",
                        sub = "Snoop Check",
                        color = if (session.appsOpenedCount > 0) CyberAmber else CyberGreen,
                        modifier = Modifier.weight(1f)
                    )
                    MetricBox(
                        label = "PHOTOS",
                        value = "$photosCount",
                        sub = "Front Cam",
                        color = AmritaGold,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))
            }

            // Timeline Items
            if (events.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(CyberSurface)
                        .padding(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.Timeline,
                            contentDescription = null,
                            tint = TextMuted,
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "No Intrusion Events Logged",
                            color = TextSecondary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "Arm unattended mode or tap 'Simulate Pickup' to test timeline.",
                            color = TextMuted,
                            fontSize = 11.sp
                        )
                    }
                }
            } else {
                Text(
                    text = "Summary Timeline Since Unattended:",
                    color = TextSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.height(10.dp))

                Column(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    events.forEachIndexed { index, ev ->
                        TimelineNodeRow(
                            event = ev,
                            isLast = index == events.lastIndex,
                            onPhotoClick = onPhotoClick
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Export & Share Report Button
            Button(
                onClick = onShareReport,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = AmritaCrimson),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Summarize,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Export & Share Forensic Audit Report",
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun MetricBox(
    label: String,
    value: String,
    sub: String,
    color: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(CyberSurface)
            .border(1.dp, CyberCardBorder, RoundedCornerShape(8.dp))
            .padding(vertical = 8.dp, horizontal = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = label,
                color = TextMuted,
                fontSize = 9.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                color = color,
                fontSize = 14.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = sub,
                color = TextSecondary,
                fontSize = 8.5.sp
            )
        }
    }
}

@Composable
private fun TimelineNodeRow(
    event: IntrusionEvent,
    isLast: Boolean,
    onPhotoClick: (String) -> Unit
) {
    val timeStr = remember(event.timestamp) {
        SimpleDateFormat("hh:mm:ss a", Locale.US).format(Date(event.timestamp))
    }

    val (nodeColor, nodeIcon) = when (event.eventType) {
        "SCREEN_OFF_ARMED", "MANUAL_ARMED" -> Pair(CyberAmber, Icons.Default.Lock)
        "PHONE_PICKED_UP", "MOTION_DETECTED" -> Pair(CyberRed, Icons.Default.Vibration)
        "APP_LAUNCHED" -> Pair(CyberCyan, Icons.Default.OpenInNew)
        "SCREEN_UNLOCKED" -> Pair(CyberGreen, Icons.Default.LockOpen)
        else -> Pair(AmritaGold, Icons.Default.Info)
    }

    Row(
        modifier = Modifier.fillMaxWidth()
    ) {
        // Vertical Timeline Spine & Dot
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.width(28.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(nodeColor.copy(alpha = 0.2f))
                    .border(1.5.dp, nodeColor, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = nodeIcon,
                    contentDescription = null,
                    tint = nodeColor,
                    modifier = Modifier.size(13.dp)
                )
            }

            if (!isLast) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(if (!event.photoPath.isNullOrBlank()) 100.dp else 45.dp)
                        .background(CyberCardBorder)
                )
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        // Content
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(bottom = if (isLast) 4.dp else 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = event.eventType.replace('_', ' '),
                    color = nodeColor,
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = timeStr,
                    color = TextMuted,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace
                )
            }

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = event.details,
                color = TextPrimary,
                fontSize = 11.5.sp
            )

            // Intruder Photo Thumbnail if available
            if (!event.photoPath.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(6.dp))

                val thumbBitmap = remember(event.photoPath) {
                    try {
                        val file = File(event.photoPath)
                        if (file.exists()) BitmapFactory.decodeFile(file.absolutePath) else null
                    } catch (_: Exception) { null }
                }

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(CyberSurface)
                        .border(1.dp, CyberRed.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                        .clickable { onPhotoClick(event.photoPath) }
                        .padding(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(54.dp, 40.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(CyberBackground),
                        contentAlignment = Alignment.Center
                    ) {
                        if (thumbBitmap != null) {
                            Image(
                                bitmap = thumbBitmap.asImageBitmap(),
                                contentDescription = "Evidence Thumbnail",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.CameraAlt,
                                contentDescription = null,
                                tint = CyberRed,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.CameraAlt,
                                contentDescription = null,
                                tint = CyberRed,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Intruder Selfie Captured",
                                color = CyberRed,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = "Tap to view full forensic evidence photo",
                            color = CyberCyan,
                            fontSize = 10.sp
                        )
                    }
                }
            }
        }
    }
}
