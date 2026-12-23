package com.amrita.cys.snoozesentry.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.amrita.cys.snoozesentry.data.SessionStatus
import com.amrita.cys.snoozesentry.ui.components.*
import com.amrita.cys.snoozesentry.ui.theme.*

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val cameraGranted = permissions[Manifest.permission.CAMERA] ?: false
        val notifGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissions[Manifest.permission.POST_NOTIFICATIONS] ?: false
        } else true

        if (cameraGranted) {
            Toast.makeText(this, "Front Camera trigger enabled for intrusion detection", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        requestRequiredPermissions()

        setContent {
            SnoozeSentryTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = CyberBackground
                ) {
                    MainScreen(
                        viewModel = viewModel,
                        onShareReport = { shareReport(viewModel.generateIncidentReport()) }
                    )
                }
            }
        }
    }

    private fun requestRequiredPermissions() {
        val list = mutableListOf(Manifest.permission.CAMERA)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            list.add(Manifest.permission.POST_NOTIFICATIONS)
        }
        val notGranted = list.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }
        if (notGranted.isNotEmpty()) {
            permissionLauncher.launch(notGranted.toTypedArray())
        }
    }

    private fun shareReport(reportText: String) {
        val sendIntent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, reportText)
            putExtra(Intent.EXTRA_SUBJECT, "SnoozeSentry Intrusion Forensic Report - Tamizh Selvi L")
            type = "text/plain"
        }
        val shareIntent = Intent.createChooser(sendIntent, "Export Forensic Report")
        startActivity(shareIntent)
    }
}

@Composable
fun MainScreen(
    viewModel: MainViewModel,
    onShareReport: () -> Unit
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableStateOf(0) }
    var selectedPhotoPath by remember { mutableStateOf<String?>(null) }

    val currentSession by viewModel.currentSession.collectAsState()
    val currentEvents by viewModel.currentEvents.collectAsState()
    val currentAppUsage by viewModel.currentAppUsage.collectAsState()
    val telemetry by viewModel.telemetry.collectAsState()
    val sensitivity by viewModel.sensitivity.collectAsState()
    val isUsageGranted = remember { viewModel.isUsagePermissionGranted() }

    Scaffold(
        topBar = {
            AmritaStudentHeader()
        },
        bottomBar = {
            NavigationBar(
                containerColor = CyberSurface,
                contentColor = TextPrimary
            ) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.Sensors, contentDescription = "Monitor") },
                    label = { Text("Phase 1: Motion", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = AmritaCrimson,
                        selectedTextColor = AmritaGold,
                        indicatorColor = AmritaCrimson.copy(alpha = 0.2f),
                        unselectedIconColor = TextMuted,
                        unselectedTextColor = TextMuted
                    )
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Default.Apps, contentDescription = "Apps") },
                    label = { Text("Phase 2: Apps", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = CyberCyan,
                        selectedTextColor = CyberCyan,
                        indicatorColor = CyberCyan.copy(alpha = 0.2f),
                        unselectedIconColor = TextMuted,
                        unselectedTextColor = TextMuted
                    )
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Default.Report, contentDescription = "Report") },
                    label = { Text("Phase 3: Report", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = AmritaGold,
                        selectedTextColor = AmritaGold,
                        indicatorColor = AmritaGold.copy(alpha = 0.2f),
                        unselectedIconColor = TextMuted,
                        unselectedTextColor = TextMuted
                    )
                )
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            when (selectedTab) {
                0 -> {
                    // TAB 0: PHASE 1 - Lock State & Motion Monitor
                    item {
                        SensorTelemetryCard(
                            telemetry = telemetry,
                            sensitivity = sensitivity,
                            sessionStatus = currentSession?.status ?: SessionStatus.IDLE,
                            onSensitivityChange = { viewModel.onSensitivityChanged(it) },
                            onSimulatePickup = { viewModel.simulatePickup() },
                            onToggleArm = { viewModel.toggleArm(context) }
                        )
                    }

                    item {
                        InstructionCard(
                            phaseTitle = "PHASE 1: LOCK STATE & MOTION DETECTION INSTRUCTIONS",
                            bulletPoints = listOf(
                                "1. When you turn off the screen or tap 'Arm Unattended Mode', the background service arms the accelerometer.",
                                "2. The sensor tracks 3-axis motion and calculates magnitude |a| - 9.81 m/s².",
                                "3. If someone picks up your phone while away (motion > threshold), an intrusion event is logged.",
                                "4. The front-facing camera silently snaps an intruder proof selfie photo."
                            ),
                            tagColor = AmritaCrimson
                        )
                    }
                }

                1 -> {
                    // TAB 1: PHASE 2 - App Usage Tracker
                    item {
                        AppUsageSection(
                            apps = currentAppUsage,
                            isPermissionGranted = isUsageGranted,
                            onGrantPermission = { viewModel.openUsageSettings(context) },
                            onSimulateAppSnoop = { viewModel.simulateAppSnoop() }
                        )
                    }

                    item {
                        InstructionCard(
                            phaseTitle = "PHASE 2: APP USAGE TRACKER EXPLANATION",
                            bulletPoints = listOf(
                                "1. Uses Android UsageStatsManager to inspect apps opened during the absence window.",
                                "2. Flags snooped private apps: WhatsApp, Telegram, Gallery/Photos, File Manager, and Settings.",
                                "3. Calculates exact timestamps and foreground engagement durations.",
                                "4. Feeds directly into Phase 3's Forensic Timeline."
                            ),
                            tagColor = CyberCyan
                        )
                    }
                }

                2 -> {
                    // TAB 2: PHASE 3 - Intrusion Report Screen
                    item {
                        IntrusionTimelineCard(
                            session = currentSession,
                            events = currentEvents,
                            onPhotoClick = { selectedPhotoPath = it },
                            onShareReport = onShareReport
                        )
                    }

                    item {
                        InstructionCard(
                            phaseTitle = "PHASE 3: FORENSIC INTRUSION TIMELINE & AUDIT",
                            bulletPoints = listOf(
                                "1. Displays a chronological step-by-step timeline of everything that happened while away.",
                                "2. Tapping any photo thumbnail opens the full forensic camera evidence dialog.",
                                "3. Tap 'Export & Share Forensic Audit Report' to send or save a verified incident certificate with Tamizh Selvi L & Amrita branding."
                            ),
                            tagColor = AmritaGold
                        )
                    }
                }
            }
        }
    }

    // Modal Dialog for viewing enlarged intruder photo
    selectedPhotoPath?.let { path ->
        IntruderPhotoDialog(
            photoPath = path,
            onDismiss = { selectedPhotoPath = null }
        )
    }
}

@Composable
private fun InstructionCard(
    phaseTitle: String,
    bulletPoints: List<String>,
    tagColor: androidx.compose.ui.graphics.Color
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = CyberCard.copy(alpha = 0.7f)),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = androidx.compose.ui.graphics.SolidColor(CyberCardBorder)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = null,
                    tint = tagColor,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = phaseTitle,
                    color = tagColor,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            bulletPoints.forEach { pt ->
                Text(
                    text = pt,
                    color = TextSecondary,
                    fontSize = 11.5.sp,
                    lineHeight = 16.sp,
                    modifier = Modifier.padding(vertical = 2.dp)
                )
            }
        }
    }
}
