package com.example.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.ui.text.TextStyle
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.*
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun AtmosphericBackground(
    isListening: Boolean,
    isExecuting: Boolean,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "AtmosphericBackgroundGlow")

    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.9f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (isListening) 1100 else 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (isListening) 900 else 1800, easing = LinearOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )

    Box(modifier = modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Soft atmospheric glowing orbs of purple and blue
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF7C4DFF).copy(alpha = 0.12f),
                        Color(0xFF7C4DFF).copy(alpha = 0.04f),
                        Color.Transparent
                    ),
                    center = center.copy(y = center.y - 120.dp.toPx()),
                    radius = 320.dp.toPx()
                )
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF00E5FF).copy(alpha = 0.10f),
                        Color(0xFF00E5FF).copy(alpha = 0.03f),
                        Color.Transparent
                    ),
                    center = center.copy(x = center.x + 100.dp.toPx(), y = center.y + 100.dp.toPx()),
                    radius = 280.dp.toPx()
                )
            )

            // Dynamic State-Driven Pulsing Global Orbs in the background
            if (isListening) {
                // Energetic Neon Amber orb representing "Listening"
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFFFF9100).copy(alpha = 0.22f * pulseAlpha),
                            Color(0xFFFF9100).copy(alpha = 0.06f * pulseAlpha),
                            Color.Transparent
                        ),
                        center = center,
                        radius = 280.dp.toPx() * pulseScale
                    )
                )
            } else if (isExecuting) {
                // Deep Neon Violet orb representing "Processing"
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFFB388FF).copy(alpha = 0.25f * pulseAlpha),
                            Color(0xFFB388FF).copy(alpha = 0.08f * pulseAlpha),
                            Color.Transparent
                        ),
                        center = center,
                        radius = 300.dp.toPx() * pulseScale
                    )
                )
            }
        }
    }
}

@Composable
fun GlobalVisualStateGlow(
    isListening: Boolean,
    isExecuting: Boolean,
    modifier: Modifier = Modifier
) {
    if (!isListening && !isExecuting) return

    val infiniteTransition = rememberInfiniteTransition(label = "VignetteGlow")

    // Define colors for the glow
    val glowColor = if (isListening) {
        Color(0xFFFF9100) // Energetic Warm Amber
    } else {
        Color(0xFFB388FF) // Cyber Purple/Lavender
    }

    // Breathing speed matches the active action
    val duration = if (isListening) 1200 else 2000

    val pulseGlowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.05f,
        targetValue = 0.22f,
        animationSpec = infiniteRepeatable(
            animation = tween(duration, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseGlowAlpha"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .drawBehind {
                // Draw a beautiful full-bleed vignette glow
                val vignetteBrush = Brush.radialGradient(
                    colors = listOf(
                        Color.Transparent,
                        glowColor.copy(alpha = pulseGlowAlpha * 0.15f),
                        glowColor.copy(alpha = pulseGlowAlpha)
                    ),
                    center = center,
                    radius = size.maxDimension / 1.1f
                )
                drawRect(brush = vignetteBrush)
            }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SCAIScreen(viewModel: SCAIViewModel) {
    val config by viewModel.configState.collectAsStateWithLifecycle()
    val logs by viewModel.taskLogs.collectAsStateWithLifecycle()
    val isExecuting by viewModel.isExecutingTask.collectAsStateWithLifecycle()
    val steps by viewModel.currentTaskSteps.collectAsStateWithLifecycle()
    val currentStepIndex by viewModel.currentStepIndex.collectAsStateWithLifecycle()
    val isHaltedPayment by viewModel.isHaltedForPayment.collectAsStateWithLifecycle()
    val isHaltedPrivacy by viewModel.isHaltedForPrivacy.collectAsStateWithLifecycle()
    val assistantMsg by viewModel.assistantMessage.collectAsStateWithLifecycle()
    val wakeWordCalled by viewModel.wakeWordCalled.collectAsStateWithLifecycle()
    val inputCmd by viewModel.inputCommand.collectAsStateWithLifecycle()

    val isUserLoggedIn by viewModel.isUserLoggedIn.collectAsStateWithLifecycle()
    val userLoginOtp by viewModel.userLoginOtp.collectAsStateWithLifecycle()
    if (!isUserLoggedIn) {
        SCAILoginScreen(viewModel = viewModel)
        return
    }

    var activeTab by remember { mutableStateOf(0) } // 0: Console, 1: Memories, 2: Preferences, 3: Logs
    val coroutineScope = rememberCoroutineScope()

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        val isWide = maxWidth > 650.dp

        // Atmospheric glowing background behind our views
        AtmosphericBackground(isListening = wakeWordCalled, isExecuting = isExecuting)

        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                if (!(activeTab == 0 && !isExecuting)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .background(SlateSurface.copy(alpha = 0.65f))
                            .border(1.dp, Color.White.copy(alpha = 0.05f))
                            .padding(horizontal = 20.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = imageIconsForLogo(),
                                contentDescription = null,
                                tint = CyberCyan,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "12:45 PM",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Connection State indicator mimicking the green pulsing dot
                            Box(
                                modifier = Modifier
                                    .size(14.dp)
                                    .border(1.5.dp, SlateSurface.copy(alpha = 0.8f), CircleShape)
                                    .padding(2.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            if (isExecuting) CyberPurple else if (wakeWordCalled) WarningAmber else SecureEmerald,
                                            CircleShape
                                        )
                                )
                            }
                            Text(
                                text = "SCAI OS v1.0",
                                color = SoftGray,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }
            },
            bottomBar = {
                if (!isWide) {
                    NavigationBar(
                        containerColor = SlateSurface,
                        tonalElevation = 8.dp
                    ) {
                        NavigationBarItem(
                            selected = activeTab == 0,
                            onClick = { activeTab = 0 },
                            icon = { Icon(Icons.Default.Home, contentDescription = "Console") },
                            label = { Text("Console") },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = CyberCyan,
                                selectedTextColor = CyberCyan,
                                indicatorColor = SlateSurface.copy(alpha = 0.5f),
                                unselectedIconColor = SoftGray,
                                unselectedTextColor = SoftGray
                            )
                        )
                        NavigationBarItem(
                            selected = activeTab == 1,
                            onClick = { activeTab = 1 },
                            icon = { Icon(Icons.Default.Person, contentDescription = "Cognitive Vault") },
                            label = { Text("Memory") },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = CyberCyan,
                                selectedTextColor = CyberCyan,
                                indicatorColor = SlateSurface.copy(alpha = 0.5f),
                                unselectedIconColor = SoftGray,
                                unselectedTextColor = SoftGray
                            )
                        )
                        NavigationBarItem(
                            selected = activeTab == 2,
                            onClick = { activeTab = 2 },
                            icon = { Icon(Icons.Default.Settings, contentDescription = "Preferences") },
                            label = { Text("Preferences") },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = CyberCyan,
                                selectedTextColor = CyberCyan,
                                indicatorColor = SlateSurface.copy(alpha = 0.5f),
                                unselectedIconColor = SoftGray,
                                unselectedTextColor = SoftGray
                            )
                        )
                        NavigationBarItem(
                            selected = activeTab == 3,
                            onClick = { activeTab = 3 },
                            icon = { Icon(Icons.Default.List, contentDescription = "Logs") },
                            label = { Text("Audit Trail") },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = CyberCyan,
                                selectedTextColor = CyberCyan,
                                indicatorColor = SlateSurface.copy(alpha = 0.5f),
                                unselectedIconColor = SoftGray,
                                unselectedTextColor = SoftGray
                            )
                        )
                    }
                }
            }
        ) { innerPadding ->
            if (isWide) {
                // Dual Pane Dashboard for Tablets / Landscape
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Left Column: Control Deck & Tabs
                    Column(
                        modifier = Modifier
                            .weight(1.1f)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Horizontal Sub-Tab
                        TabRow(
                            selectedTabIndex = activeTab,
                            containerColor = SlateSurface,
                            contentColor = CyberCyan,
                            modifier = Modifier.clip(RoundedCornerShape(8.dp))
                        ) {
                            Tab(selected = activeTab == 0, onClick = { activeTab = 0 }, text = { Text("SCAI Console") })
                            Tab(selected = activeTab == 1, onClick = { activeTab = 1 }, text = { Text("Cognitive Vault") })
                            Tab(selected = activeTab == 2, onClick = { activeTab = 2 }, text = { Text("OS Preferences") })
                            Tab(selected = activeTab == 3, onClick = { activeTab = 3 }, text = { Text("Audit Trail") })
                        }

                        Box(modifier = Modifier.weight(1f)) {
                            when (activeTab) {
                                0 -> ConsolePane(
                                    viewModel = viewModel,
                                    config = config,
                                    assistantMsg = assistantMsg,
                                    isExecuting = isExecuting,
                                    wakeWordCalled = wakeWordCalled,
                                    inputCmd = inputCmd,
                                    steps = steps,
                                    currentStepIndex = currentStepIndex,
                                    isHaltedPayment = isHaltedPayment,
                                    isHaltedPrivacy = isHaltedPrivacy
                                )
                                1 -> CognitiveMemoryPane(viewModel = viewModel)
                                2 -> PreferencesPane(viewModel = viewModel, config = config)
                                3 -> AuditLogsPane(viewModel = viewModel, logs = logs)
                            }
                        }
                    }

                    // Right Column: Mock Mobile Phone Screen Emulator
                    Column(
                        modifier = Modifier
                            .weight(0.9f)
                            .fillMaxHeight(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        PhoneEmulatorView(
                            config = config,
                            isExecuting = isExecuting,
                            steps = steps,
                            currentStepIndex = currentStepIndex,
                            isHaltedPayment = isHaltedPayment,
                            isHaltedPrivacy = isHaltedPrivacy,
                            userLoginOtp = userLoginOtp,
                            onAuthorizePayment = { viewModel.authorizePayment() },
                            onDismissPrivacy = { viewModel.dismissPrivacy() },
                            onCancel = { viewModel.cancelCurrentTask() }
                        )
                    }
                }
            } else {
                // Single Pane Layout for Mobile Devices
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(12.dp)
                ) {
                    when (activeTab) {
                        0 -> {
                            // On mobile, the active execution shows the Phone Emulator, otherwise Console controls
                            if (isExecuting) {
                                Column(
                                    modifier = Modifier.fillMaxSize(),
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    // Header of current status
                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = SlateSurface),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(16.dp),
                                                strokeWidth = 2.dp,
                                                color = CyberCyan
                                            )
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Text(
                                                "SCAI is controlling your device in Real-time...",
                                                color = Color.White,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }

                                    Box(modifier = Modifier.weight(1f)) {
                                        PhoneEmulatorView(
                                            config = config,
                                            isExecuting = isExecuting,
                                            steps = steps,
                                            currentStepIndex = currentStepIndex,
                                            isHaltedPayment = isHaltedPayment,
                                            isHaltedPrivacy = isHaltedPrivacy,
                                            userLoginOtp = userLoginOtp,
                                            onAuthorizePayment = { viewModel.authorizePayment() },
                                            onDismissPrivacy = { viewModel.dismissPrivacy() },
                                            onCancel = { viewModel.cancelCurrentTask() }
                                        )
                                    }
                                }
                            } else {
                                ConsolePane(
                                    viewModel = viewModel,
                                    config = config,
                                    assistantMsg = assistantMsg,
                                    isExecuting = isExecuting,
                                    wakeWordCalled = wakeWordCalled,
                                    inputCmd = inputCmd,
                                    steps = steps,
                                    currentStepIndex = currentStepIndex,
                                    isHaltedPayment = isHaltedPayment,
                                    isHaltedPrivacy = isHaltedPrivacy
                                )
                            }
                        }
                        1 -> CognitiveMemoryPane(viewModel = viewModel)
                        2 -> PreferencesPane(viewModel = viewModel, config = config)
                        3 -> AuditLogsPane(viewModel = viewModel, logs = logs)
                    }
                }
            }
        }

        // Global Visual State Indicator (Vignette edge glow overlay)
        GlobalVisualStateGlow(isListening = wakeWordCalled, isExecuting = isExecuting)
    }
}

// ==========================================
// SUB-PANES
// ==========================================

@Composable
fun ConsolePane(
    viewModel: SCAIViewModel,
    config: SCAIConfigEntity,
    assistantMsg: String,
    isExecuting: Boolean,
    wakeWordCalled: Boolean,
    inputCmd: String,
    steps: List<ScaiStep>,
    currentStepIndex: Int,
    isHaltedPayment: Boolean,
    isHaltedPrivacy: Boolean
) {
    val keyboardController = LocalSoftwareKeyboardController.current

    val presetTasks by viewModel.presetTasks.collectAsStateWithLifecycle()
    val cpuLoad by viewModel.simulatedCpuLoad.collectAsStateWithLifecycle()
    val latency by viewModel.simulatedLatency.collectAsStateWithLifecycle()
    val confidence by viewModel.simulatedAttentionConfidence.collectAsStateWithLifecycle()
    val cacheUsage by viewModel.simulatedCacheUsage.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(4.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // AI Orb & Assistant Voice Banner
        Card(
            colors = CardDefaults.cardColors(containerColor = SlateSurface),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Interactive AI Orb Representation
                SCAIOrbComponent(
                    isExecuting = isExecuting,
                    isListening = wakeWordCalled,
                    isHalted = isHaltedPayment || isHaltedPrivacy,
                    onClick = {
                        if (!isExecuting) {
                            if (wakeWordCalled) viewModel.deactivateWakeWord() else viewModel.callWakeWord()
                        }
                    }
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Speech Output Banner
                Text(
                    text = assistantMsg,
                    color = if (isHaltedPayment) WarningAmber else if (isHaltedPrivacy) CyberPurple else Color.White,
                    fontSize = 14.sp,
                    fontFamily = FontFamily.SansSerif,
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.fillMaxWidth()
                )

                if (wakeWordCalled) {
                    Text(
                        "[ WAKE WORD DETECTED: Saying \"${config.wakeWord}\" activated listening mode ]",
                        color = CyberCyan.copy(alpha = 0.8f),
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // Active Step Progress (if executing)
        if (isExecuting && steps.isNotEmpty()) {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardSurface),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "AI MULTI-STEP PLANNER",
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = CyberCyan
                        )
                        Text(
                            "${currentStepIndex + 1}/${steps.size} Steps",
                            fontSize = 11.sp,
                            color = SoftGray,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(steps.size) { index ->
                            val step = steps[index]
                            val isActive = index == currentStepIndex
                            val isCompleted = index < currentStepIndex

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        if (isActive) CyberCyan.copy(alpha = 0.1f) else Color.Transparent,
                                        RoundedCornerShape(6.dp)
                                    )
                                    .padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (isCompleted) Icons.Default.Check else if (isActive) Icons.Default.PlayArrow else Icons.Default.Info,
                                    contentDescription = null,
                                    tint = if (isCompleted) SecureEmerald else if (isActive) CyberCyan else SoftGray,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = step.actionName,
                                        color = if (isActive) Color.White else if (isCompleted) SoftGray else SoftGray.copy(alpha = 0.5f),
                                        fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
                                        fontSize = 12.sp
                                    )
                                    Text(
                                        text = step.actionDescription,
                                        color = if (isActive) CyberCyan else if (isCompleted) SoftGray.copy(alpha = 0.8f) else SoftGray.copy(alpha = 0.4f),
                                        fontSize = 10.sp
                                    )
                                }
                                if (step.isPaymentScreen) {
                                    Box(
                                        modifier = Modifier
                                            .background(WarningAmber.copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text("SECURE PAY", color = WarningAmber, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                                if (step.isPrivacyScreen) {
                                    Box(
                                        modifier = Modifier
                                            .background(CyberPurple.copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text("PRIVACY", color = CyberPurple, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }

                    Button(
                        onClick = { viewModel.cancelCurrentTask() },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("FORCE QUIT SCAI AUTOMATION", fontSize = 12.sp)
                    }
                }
            }
        } else {
            // Standby Dashboard Matching Image Design
            Box(
                modifier = Modifier
                    .fillMaxSize()
            ) {
                // Main Scrollable Content
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // 1. Profile Greeting Header
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding() // Since Scaffold topBar is hidden, we add statusBarsPadding here for correct alignment!
                            .padding(top = 10.dp, bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Premium custom avatar representing Arjun Mehta
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .background(
                                        brush = Brush.linearGradient(
                                            colors = listOf(Color(0xFFE040FB), Color(0xFF651FFF))
                                        ),
                                        shape = CircleShape
                                    )
                                    .border(1.5.dp, Color.White.copy(alpha = 0.6f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "AM",
                                    color = Color.White,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.SansSerif
                                )
                            }

                            Column {
                                Text(
                                    text = "Good morning",
                                    color = SoftGray,
                                    fontSize = 12.sp,
                                    fontFamily = FontFamily.SansSerif
                                )
                                Text(
                                    text = "Arjun Mehta",
                                    color = Color.White,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.SansSerif
                                )
                            }
                        }

                        // Bell notification with red badge
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .background(SlateSurface.copy(alpha = 0.8f), CircleShape)
                                .clickable { },
                            contentAlignment = Alignment.Center
                        ) {
                            Box {
                                Icon(
                                    imageVector = Icons.Default.Notifications,
                                    contentDescription = "Notifications",
                                    tint = Color.White,
                                    modifier = Modifier.size(24.dp)
                                )
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .background(Color(0xFFFF3D00), CircleShape)
                                        .border(1.dp, SlateSurface, CircleShape)
                                        .align(Alignment.TopEnd)
                                )
                            }
                        }
                    }

                    // 2. Headline with dynamic colored text matching the image
                    Column(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = buildAnnotatedString {
                                append("You have ")
                                withStyle(style = SpanStyle(color = Color(0xFFB388FF), fontWeight = FontWeight.Bold)) {
                                    append("2")
                                }
                            },
                            color = Color.White,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.SansSerif
                        )
                        Text(
                            text = "tasks need your attention",
                            color = Color.White,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.SansSerif
                        )
                    }

                    // 3. SCAI Active Card
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF16151B)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(16.dp)),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .background(
                                        brush = Brush.radialGradient(
                                            colors = listOf(Color(0xFF651FFF).copy(alpha = 0.6f), Color.Transparent)
                                        )
                                    )
                                    .background(Color(0xFF311B92).copy(alpha = 0.8f), CircleShape)
                                    .border(1.5.dp, Color(0xFFB388FF).copy(alpha = 0.4f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "S",
                                    color = Color.White,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.SansSerif
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "SCAI",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp
                                    )
                                    Box(
                                        modifier = Modifier
                                            .background(SecureEmerald.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                                            .border(1.dp, SecureEmerald.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                                            .padding(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = "Active",
                                            color = SecureEmerald,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                Text(
                                    text = "Smart Cognitive AI — ready for commands",
                                    color = SoftGray,
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Text(
                                text = "47m\nsaved today",
                                color = Color(0xFFB388FF),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                textAlign = TextAlign.End
                            )
                        }
                    }

                    // SCAI Cognitive Core Performance Matrix
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Cognitive Core Matrix",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Column 1
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                // CPU Load Card
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = SlateSurface),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text("Cognitive CPU Load", color = SoftGray, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = String.format("%.1f%%", cpuLoad),
                                            color = CyberCyan,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = FontFamily.Monospace
                                        )
                                        LinearProgressIndicator(
                                            progress = { cpuLoad / 100f },
                                            modifier = Modifier.fillMaxWidth().padding(top = 4.dp).height(2.dp),
                                            color = CyberCyan,
                                            trackColor = SlateSurface
                                        )
                                    }
                                }

                                // OCR Confidence
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = SlateSurface),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text("Attention Confidence", color = SoftGray, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = String.format("%.2f%%", confidence),
                                            color = SecureEmerald,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = FontFamily.Monospace
                                        )
                                        LinearProgressIndicator(
                                            progress = { confidence / 100f },
                                            modifier = Modifier.fillMaxWidth().padding(top = 4.dp).height(2.dp),
                                            color = SecureEmerald,
                                            trackColor = SlateSurface
                                        )
                                    }
                                }
                            }

                            // Column 2
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                // Latency Card
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = SlateSurface),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text("Parser Latency", color = SoftGray, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = "$latency ms",
                                            color = WarningAmber,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = FontFamily.Monospace
                                        )
                                        LinearProgressIndicator(
                                            progress = { (latency - 70f) / 50f },
                                            modifier = Modifier.fillMaxWidth().padding(top = 4.dp).height(2.dp),
                                            color = WarningAmber,
                                            trackColor = SlateSurface
                                        )
                                    }
                                }

                                // Local Cache
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = SlateSurface),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text("Isolation Vault Cache", color = SoftGray, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = String.format("%.2f MB", cacheUsage),
                                            color = Color(0xFFB388FF),
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = FontFamily.Monospace
                                        )
                                        LinearProgressIndicator(
                                            progress = { (cacheUsage - 1.2f) / 0.8f },
                                            modifier = Modifier.fillMaxWidth().padding(top = 4.dp).height(2.dp),
                                            color = Color(0xFFB388FF),
                                            trackColor = SlateSurface
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 4. Quick Actions Row
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Quick Actions",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val quickActions = listOf(
                                "Brain" to Icons.Default.Star,
                                "Phone Control" to Icons.Default.Phone,
                                "Vision" to Icons.Default.Info,
                                "Body" to Icons.Default.Person
                            )

                            quickActions.forEach { (name, icon) ->
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .background(Color(0xFF1E1B24), RoundedCornerShape(20.dp))
                                        .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(20.dp))
                                        .clickable { viewModel.submitCommand(name) }
                                        .padding(horizontal = 10.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = name,
                                        tint = Color(0xFFB388FF),
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = name,
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    // 5. Recent Tasks List header
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Recent Tasks",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Text(
                            text = "See all",
                            color = Color(0xFFB388FF),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.clickable { }
                        )
                    }

                    // 6. Detailed Cards
                    presetTasks.forEach { task ->
                        TaskCardItem(
                            title = task.title,
                            subtitle = task.subtitle,
                            statusText = task.statusText,
                            stepsText = task.stepsText,
                            timeText = task.timeText,
                            iconEmoji = task.iconEmoji,
                            iconBgColorHex = task.iconBgColorHex,
                            onClick = { viewModel.submitCommand(task.command) }
                        )
                    }

                    // Extra spacing at the bottom so elements are scrollable past the bottom overlay
                    Spacer(modifier = Modifier.height(140.dp))
                }

                // 7. Floating mic button and Text command input bar at bottom center
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    DarkBackground.copy(alpha = 0.8f),
                                    DarkBackground.copy(alpha = 0.98f),
                                    DarkBackground
                                )
                            )
                        )
                        .padding(horizontal = 12.dp)
                        .padding(bottom = 16.dp, top = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Floating Speak/Wake button
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clickable { viewModel.callWakeWord() }
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .background(
                                    brush = Brush.linearGradient(
                                        colors = listOf(Color(0xFFE040FB), Color(0xFF651FFF))
                                    ),
                                    shape = CircleShape
                                )
                                .border(1.dp, Color.White.copy(alpha = 0.2f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            // High fidelity play/mic icon
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = "Speak",
                                tint = Color.White,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Tap to speak",
                            color = SoftGray,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Command input Capsule
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(SlateSurface.copy(alpha = 0.85f), RoundedCornerShape(40.dp))
                            .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(40.dp))
                            .padding(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .background(CardSurface, CircleShape)
                                .clickable { viewModel.callWakeWord() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Menu,
                                contentDescription = "Options",
                                tint = SoftGray,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        TextField(
                            value = inputCmd,
                            onValueChange = { viewModel.setInputCommand(it) },
                            placeholder = { Text("Ask SCAI... e.g. 'Book ticket'", color = SoftGray, fontSize = 13.sp) },
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent,
                                disabledContainerColor = Color.Transparent,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent,
                                disabledIndicatorColor = Color.Transparent
                            ),
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                            keyboardActions = KeyboardActions(onSend = {
                                if (inputCmd.isNotBlank()) {
                                    viewModel.submitCommand(inputCmd)
                                    keyboardController?.hide()
                                }
                            })
                        )

                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .background(CyberCyan, CircleShape)
                                .clickable {
                                    if (inputCmd.isNotBlank()) {
                                        viewModel.submitCommand(inputCmd)
                                        keyboardController?.hide()
                                    } else {
                                        viewModel.callWakeWord()
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (inputCmd.isNotBlank()) Icons.Default.Send else Icons.Default.PlayArrow,
                                contentDescription = "Submit Command",
                                tint = Color(0xFF381E72),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PreferencesPane(viewModel: SCAIViewModel, config: SCAIConfigEntity) {
    val customTaskName by viewModel.customTaskName.collectAsStateWithLifecycle()
    val customTaskCommand by viewModel.customTaskCommand.collectAsStateWithLifecycle()
    val customTaskIconEmoji by viewModel.customTaskIconEmoji.collectAsStateWithLifecycle()
    val customTaskStepsInput by viewModel.customTaskStepsInput.collectAsStateWithLifecycle()
    val customTaskIsPayment by viewModel.customTaskIsPayment.collectAsStateWithLifecycle()
    val customTaskIsPrivacy by viewModel.customTaskIsPrivacy.collectAsStateWithLifecycle()

    var simulatedSynthText by remember { mutableStateOf("SCAI Cognitive OS online. All security protocols actively guarding isolation vault.") }
    var voiceSynthPlaying by remember { mutableStateOf(false) }

    val infiniteTransition = rememberInfiniteTransition(label = "spectrogram")
    val phaseOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 2f * Math.PI.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "spectrogram"
    )

    var selectedVoice by remember(config.voiceName) { mutableStateOf(config.voiceName) }
    
    // Learned values
    var homeInput by remember(config.homeAddress) { mutableStateOf(config.homeAddress) }
    var officeInput by remember(config.officeAddress) { mutableStateOf(config.officeAddress) }
    var restInput by remember(config.favoriteRestaurant) { mutableStateOf(config.favoriteRestaurant) }
    var appInput by remember(config.favoriteDeliveryApp) { mutableStateOf(config.favoriteDeliveryApp) }
    var paymentInput by remember(config.preferredPaymentMethod) { mutableStateOf(config.preferredPaymentMethod) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(4.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // AI OS Configuration
        item {
            Text(
                "AI OS CONFIGURATION",
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                color = CyberCyan
            )
            Spacer(modifier = Modifier.height(8.dp))

            Card(colors = CardDefaults.cardColors(containerColor = SlateSurface)) {
                Column(
                    modifier = Modifier
                        .padding(12.dp)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Customizable Wake Word & Recorder Configuration Component
                    WakeWordConfigurator(viewModel = viewModel, config = config)

                    Divider(color = CardSurface)

                    // Prebuilt Voices Selection
                    Column {
                        Text("SCAI Voice Profile", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Kore", "Aoede", "Puck").forEach { voice ->
                                val isSelected = voice == selectedVoice
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (isSelected) CyberCyan else CardSurface)
                                        .clickable {
                                            selectedVoice = voice
                                            viewModel.updateVoiceName(voice)
                                        }
                                        .padding(8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        voice,
                                        color = if (isSelected) DarkBackground else Color.White,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Security Shields
        item {
            Text(
                "SCAI SHIELD (SAFETY CONTROLS)",
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                color = WarningAmber
            )
            Spacer(modifier = Modifier.height(8.dp))

            Card(colors = CardDefaults.cardColors(containerColor = SlateSurface)) {
                Column(
                    modifier = Modifier
                        .padding(12.dp)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Payment Protection Toggle
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Payment Protection Shield", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text("Force-halts SCAI before checkout to prevent unauthorized charges", color = SoftGray, fontSize = 10.sp)
                        }
                        Switch(
                            checked = config.paymentProtectionEnabled,
                            onCheckedChange = { viewModel.toggleSecuritySetting("payment") },
                            colors = SwitchDefaults.colors(checkedThumbColor = WarningAmber, checkedTrackColor = WarningAmber.copy(alpha = 0.5f))
                        )
                    }

                    Divider(color = CardSurface)

                    // Privacy Shield Toggle
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Privacy Filter Protection", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text("Auto-pauses screen parsing and logs when sensitive data is open", color = SoftGray, fontSize = 10.sp)
                        }
                        Switch(
                            checked = config.privacyModeEnabled,
                            onCheckedChange = { viewModel.toggleSecuritySetting("privacy") },
                            colors = SwitchDefaults.colors(checkedThumbColor = CyberPurple, checkedTrackColor = CyberPurple.copy(alpha = 0.5f))
                        )
                    }

                    Divider(color = CardSurface)

                    // Biometric lock
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Require Verification On Launch", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text("Confirms biometric authorization when running tasks", color = SoftGray, fontSize = 10.sp)
                        }
                        Switch(
                            checked = config.biometricVerificationRequired,
                            onCheckedChange = { viewModel.toggleSecuritySetting("biometric") },
                            colors = SwitchDefaults.colors(checkedThumbColor = CyberCyan, checkedTrackColor = CyberCyan.copy(alpha = 0.5f))
                        )
                    }
                }
            }
        }

        // Learned Preferences & Smart Vault
        item {
            Text(
                "LEARNED USER VAULT (SMART CONTEXT)",
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                color = CyberCyan
            )
            Spacer(modifier = Modifier.height(8.dp))

            Card(colors = CardDefaults.cardColors(containerColor = SlateSurface)) {
                Column(
                    modifier = Modifier
                        .padding(12.dp)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        "SCAI remembers contextual preferences locally under encrypted storage.",
                        fontSize = 10.sp,
                        color = SoftGray
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    OutlinedTextField(
                        value = homeInput,
                        onValueChange = { homeInput = it },
                        label = { Text("Home Address") },
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedLabelColor = CyberCyan),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = officeInput,
                        onValueChange = { officeInput = it },
                        label = { Text("Office Address") },
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedLabelColor = CyberCyan),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = restInput,
                        onValueChange = { restInput = it },
                        label = { Text("Favorite Restaurant") },
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedLabelColor = CyberCyan),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = appInput,
                        onValueChange = { appInput = it },
                        label = { Text("Preferred Food Delivery App") },
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedLabelColor = CyberCyan),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = paymentInput,
                        onValueChange = { paymentInput = it },
                        label = { Text("Encrypted Payment Details (Mock Label)") },
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedLabelColor = CyberCyan),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = {
                            viewModel.updateLearnedPreferences(
                                home = homeInput,
                                office = officeInput,
                                restaurant = restInput,
                                app = appInput,
                                payment = paymentInput
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CyberCyan, contentColor = DarkBackground),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text("Save Context Vault", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Mock System Permissions
        item {
            Text(
                "SYSTEM INTEGRATION PERMISSIONS",
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                color = CyberCyan
            )
            Spacer(modifier = Modifier.height(8.dp))

            Card(colors = CardDefaults.cardColors(containerColor = SlateSurface)) {
                Column(
                    modifier = Modifier
                        .padding(12.dp)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val perms = listOf(
                        Triple("overlay", "System Overlay Window", config.overlayPermission),
                        Triple("recording", "Screen Recording & Parsing", config.screenRecordingPermission),
                        Triple("mic", "Microphone Input Monitoring", config.micPermission),
                        Triple("location", "Precise GPS Location Access", config.locationPermission)
                    )

                    perms.forEach { (key, name, valBool) ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(name, color = Color.White, fontSize = 12.sp, modifier = Modifier.weight(1f))
                            Switch(
                                checked = valBool,
                                onCheckedChange = { viewModel.togglePermission(key) },
                                colors = SwitchDefaults.colors(checkedThumbColor = CyberCyan, checkedTrackColor = CyberCyan.copy(alpha = 0.5f))
                            )
                        }
                    }
                }
            }
        }

        // 5. Custom Task Blueprint Studio
        item {
            Text(
                "CUSTOM TASK BLUEPRINT STUDIO",
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                color = CyberCyan
            )
            Spacer(modifier = Modifier.height(8.dp))

            Card(colors = CardDefaults.cardColors(containerColor = SlateSurface)) {
                Column(
                    modifier = Modifier
                        .padding(12.dp)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        "Design custom automated workflows. SCAI will parse and simulate executing this custom plan step-by-step.",
                        fontSize = 10.sp,
                        color = SoftGray
                    )

                    OutlinedTextField(
                        value = customTaskName,
                        onValueChange = { viewModel.updateCustomTaskName(it) },
                        label = { Text("Task Name (e.g. Order Groceries)") },
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedLabelColor = CyberCyan),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = customTaskCommand,
                        onValueChange = { viewModel.updateCustomTaskCommand(it) },
                        label = { Text("Voice/Text Command Trigger") },
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedLabelColor = CyberCyan),
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Emoji Selector Row
                    Column {
                        Text("Task Icon Emoji", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            val emojis = listOf("🤖", "✈️", "🍔", "📧", "⏰", "🛍️", "🎵", "💬", "🚗")
                            emojis.forEach { emoji ->
                                val isSelected = emoji == customTaskIconEmoji
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isSelected) CyberCyan else CardSurface)
                                        .clickable { viewModel.updateCustomTaskIconEmoji(emoji) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(emoji, fontSize = 16.sp)
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = customTaskStepsInput,
                        onValueChange = { viewModel.updateCustomTaskStepsInput(it) },
                        label = { Text("Workflow Steps (one per line)") },
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedLabelColor = CyberCyan),
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 5
                    )

                    // Safety switches
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Requires Payment Approval", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text("Auto-triggers secure confirmation dialog before completing", color = SoftGray, fontSize = 9.sp)
                        }
                        Switch(
                            checked = customTaskIsPayment,
                            onCheckedChange = { viewModel.toggleCustomTaskIsPayment() },
                            colors = SwitchDefaults.colors(checkedThumbColor = WarningAmber, checkedTrackColor = WarningAmber.copy(alpha = 0.5f))
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Requires Privacy Screen Shield", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text("Masks screen capture and halts log parsing during action", color = SoftGray, fontSize = 9.sp)
                        }
                        Switch(
                            checked = customTaskIsPrivacy,
                            onCheckedChange = { viewModel.toggleCustomTaskIsPrivacy() },
                            colors = SwitchDefaults.colors(checkedThumbColor = CyberPurple, checkedTrackColor = CyberPurple.copy(alpha = 0.5f))
                        )
                    }

                    Button(
                        onClick = { viewModel.addCustomPresetTask() },
                        colors = ButtonDefaults.buttonColors(containerColor = CyberCyan, contentColor = DarkBackground),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text("Forge Task Blueprint", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // 6. Voice Synthesis Sound Board with Spectrogram
        item {
            Text(
                "VOICE COGNITIVE SOUND BOARD",
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                color = WarningAmber
            )
            Spacer(modifier = Modifier.height(8.dp))

            Card(colors = CardDefaults.cardColors(containerColor = SlateSurface)) {
                Column(
                    modifier = Modifier
                        .padding(12.dp)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        "Test SCAI's speech synthesis engine. Different voice profiles trigger unique neural harmonics.",
                        fontSize = 10.sp,
                        color = SoftGray
                    )

                    OutlinedTextField(
                        value = simulatedSynthText,
                        onValueChange = { simulatedSynthText = it },
                        label = { Text("Synthesizer Input Text") },
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedLabelColor = CyberCyan),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = { voiceSynthPlaying = !voiceSynthPlaying },
                            colors = ButtonDefaults.buttonColors(containerColor = WarningAmber, contentColor = DarkBackground),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(if (voiceSynthPlaying) "⏹️ Stop Synthesizer" else "🔊 Synth Voice Profile", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }

                        if (voiceSynthPlaying) {
                            Box(
                                modifier = Modifier
                                    .background(SecureEmerald.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text("Streaming Voice", color = SecureEmerald, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    // Spectrogram Canvas
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(64.dp)
                            .background(Color(0xFF0F0E13), RoundedCornerShape(8.dp))
                            .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(8.dp))
                            .padding(4.dp)
                    ) {
                        val activeColor = when (selectedVoice) {
                            "Kore" -> CyberCyan
                            "Aoede" -> WarningAmber
                            else -> CyberPurple
                        }

                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val width = size.width
                            val height = size.height
                            val midY = height / 2f
                            val path = Path()
                            path.moveTo(0f, midY)

                            val pointsCount = 100
                            val step = width / pointsCount

                            for (i in 0..pointsCount) {
                                val x = i * step
                                val amplitudeMultiplier = if (voiceSynthPlaying) 1.0f else 0.08f
                                val frequency = when (selectedVoice) {
                                    "Kore" -> 3f
                                    "Aoede" -> 1.5f
                                    else -> 5f
                                }
                                val baseWave = Math.sin((i.toFloat() / pointsCount.toFloat() * 2f * Math.PI * frequency) + phaseOffset).toFloat()
                                val harmonics = Math.sin((i.toFloat() / pointsCount.toFloat() * 2f * Math.PI * frequency * 2.5f) - phaseOffset * 1.5f).toFloat() * 0.4f
                                val envelope = Math.sin(i.toFloat() / pointsCount.toFloat() * Math.PI).toFloat() // zero out at edges
                                val y = midY + (baseWave + harmonics) * (height * 0.35f) * envelope * amplitudeMultiplier

                                path.lineTo(x, y)
                            }

                            drawPath(
                                path = path,
                                color = activeColor,
                                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                            )

                            // Draw a secondary faint wave
                            val path2 = Path()
                            path2.moveTo(0f, midY)
                            for (i in 0..pointsCount) {
                                val x = i * step
                                val amplitudeMultiplier = if (voiceSynthPlaying) 0.6f else 0.04f
                                val frequency = when (selectedVoice) {
                                    "Kore" -> 4.2f
                                    "Aoede" -> 2.1f
                                    else -> 7f
                                }
                                val baseWave = Math.sin((i.toFloat() / pointsCount.toFloat() * 2f * Math.PI * frequency) - phaseOffset * 1.2f).toFloat()
                                val envelope = Math.sin(i.toFloat() / pointsCount.toFloat() * Math.PI).toFloat()
                                val y = midY + baseWave * (height * 0.25f) * envelope * amplitudeMultiplier

                                path2.lineTo(x, y)
                            }

                            drawPath(
                                path = path2,
                                color = activeColor.copy(alpha = 0.4f),
                                style = Stroke(width = 1.dp.toPx(), cap = StrokeCap.Round)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CognitiveMemoryPane(viewModel: SCAIViewModel) {
    val memories by viewModel.cognitiveMemories.collectAsStateWithLifecycle()
    val newCategory by viewModel.newMemoryCategory.collectAsStateWithLifecycle()
    val newKey by viewModel.newMemoryKey.collectAsStateWithLifecycle()
    val newValue by viewModel.newMemoryValue.collectAsStateWithLifecycle()

    var searchQuery by remember { mutableStateOf("") }
    var selectedFilterCategory by remember { mutableStateOf("All") }

    val categories = listOf(
        "All",
        "Favorite App",
        "Favorite Contact",
        "Location",
        "Music Preference",
        "Daily Routine",
        "Website",
        "Transport"
    )

    val formCategories = categories.filter { it != "All" }

    // Filtered memories based on category and search query
    val filteredMemories = memories.filter { mem ->
        (selectedFilterCategory == "All" || mem.category == selectedFilterCategory) &&
        (searchQuery.isBlank() || mem.keyName.contains(searchQuery, ignoreCase = true) || mem.valueText.contains(searchQuery, ignoreCase = true))
    }

    val CyberCyan = Color(0xFF00E5FF)
    val WarningAmber = Color(0xFFFFAB00)
    val SlateSurface = Color(0xFF201E26)
    val SoftGray = Color(0xFF9E9E9E)
    val DarkBackground = Color(0xFF0D0C10)
    val ErrorCrimson = Color(0xFFFF1744)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Header
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SlateSurface),
                border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.2f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(CyberCyan.copy(alpha = 0.1f), RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("🧠", fontSize = 18.sp)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "LONG-TERM COGNITIVE VAULT",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                fontFamily = FontFamily.Monospace
                            )
                            Text(
                                text = "Military-grade encrypted offline personal memory matrix.",
                                color = SoftGray,
                                fontSize = 10.sp
                            )
                        }
                    }
                }
            }
        }

        // Add Memory Card Form
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SlateSurface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "ENCODE NEW COGNITIVE MEMORY",
                        color = WarningAmber,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace
                    )

                    // Category Selection Chips Row
                    Column {
                        Text("Category", color = SoftGray, fontSize = 10.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(formCategories) { cat ->
                                val isSelected = cat == newCategory
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isSelected) WarningAmber else Color(0xFF1E1C24))
                                        .border(1.dp, if (isSelected) WarningAmber else Color.White.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
                                        .clickable { viewModel.updateNewMemoryCategory(cat) }
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = cat,
                                        color = if (isSelected) DarkBackground else Color.White,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    // Key and Value Fields
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = newKey,
                            onValueChange = { viewModel.updateNewMemoryKey(it) },
                            label = { Text("Key (e.g. Work Address)") },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedLabelColor = CyberCyan
                            ),
                            textStyle = TextStyle(fontSize = 12.sp),
                            modifier = Modifier.weight(1f)
                        )

                        OutlinedTextField(
                            value = newValue,
                            onValueChange = { viewModel.updateNewMemoryValue(it) },
                            label = { Text("Value (e.g. 101 Innovation Way)") },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedLabelColor = CyberCyan
                            ),
                            textStyle = TextStyle(fontSize = 12.sp),
                            modifier = Modifier.weight(1.2f)
                        )
                    }

                    Button(
                        onClick = { viewModel.addMemory() },
                        colors = ButtonDefaults.buttonColors(containerColor = WarningAmber, contentColor = DarkBackground),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(6.dp),
                        enabled = newKey.isNotBlank() && newValue.isNotBlank()
                    ) {
                        Text("Forge Memory Link", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }

        // Search & Filter Header
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                // Search Bar
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search vault...", color = SoftGray) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = SoftGray, modifier = Modifier.size(16.dp)) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedLabelColor = CyberCyan
                    ),
                    textStyle = TextStyle(fontSize = 12.sp),
                    modifier = Modifier.fillMaxWidth()
                )

                // Filter Category Row
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(categories) { cat ->
                        val isSelected = cat == searchQuery
                        val isCatSelected = cat == selectedFilterCategory
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isCatSelected) CyberCyan.copy(alpha = 0.15f) else Color.Transparent)
                                .border(1.dp, if (isCatSelected) CyberCyan else Color.White.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
                                .clickable { selectedFilterCategory = cat }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = cat,
                                color = if (isCatSelected) CyberCyan else Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // Memory Entries List
        if (filteredMemories.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No cognitive traces found in this category.",
                        color = SoftGray,
                        fontSize = 12.sp
                    )
                }
            }
        } else {
            items(filteredMemories, key = { it.id }) { memory ->
                val emoji = when (memory.category) {
                    "Favorite App" -> "📱"
                    "Favorite Contact" -> "📞"
                    "Location" -> "📍"
                    "Music Preference" -> "🎵"
                    "Daily Routine" -> "⏰"
                    "Website" -> "🌐"
                    "Transport" -> "🚗"
                    else -> "🧠"
                }

                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF16151B)),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.03f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(Color.White.copy(alpha = 0.03f), RoundedCornerShape(8.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(emoji, fontSize = 16.sp)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = memory.category.uppercase(),
                                    color = CyberCyan,
                                    fontSize = 9.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = memory.keyName,
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(1.dp))
                                Text(
                                    text = memory.valueText,
                                    color = SoftGray,
                                    fontSize = 12.sp
                                )
                            }
                        }

                        IconButton(
                            onClick = { viewModel.deleteMemory(memory) },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Purge Memory",
                                tint = ErrorCrimson.copy(alpha = 0.8f),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }

        // Spacing at the bottom
        item {
            Spacer(modifier = Modifier.height(100.dp))
        }
    }
}

@Composable
fun AuditLogsPane(viewModel: SCAIViewModel, logs: List<SCAITaskLogEntity>) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(4.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "SCAI SECURE AUDIT TRAIL",
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                color = CyberCyan
            )

            if (logs.isNotEmpty()) {
                Text(
                    "Clear Trail",
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { viewModel.clearAuditLogs() }
                )
            }
        }

        if (logs.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.List, contentDescription = null, tint = SoftGray, modifier = Modifier.size(48.dp))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("No logs recorded yet.", color = Color.White, fontSize = 14.sp)
                    Text("Trigger an automation task to see security logs.", color = SoftGray, fontSize = 11.sp)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(logs) { log ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = SlateSurface)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = log.taskName,
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )

                                val sdf = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
                                Text(
                                    text = sdf.format(Date(log.timestamp)),
                                    color = SoftGray,
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "Status: ",
                                    color = SoftGray,
                                    fontSize = 11.sp
                                )

                                val colorStatus = when (log.status) {
                                    "COMPLETED" -> SecureEmerald
                                    "HALTED_FOR_PAYMENT" -> WarningAmber
                                    "HALTED_FOR_PRIVACY" -> CyberPurple
                                    else -> MaterialTheme.colorScheme.error
                                }

                                Text(
                                    log.status,
                                    color = colorStatus,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                            }

                            if (log.securityAlerts.isNotEmpty()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(WarningAmber.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                                        .padding(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.Warning, contentDescription = null, tint = WarningAmber, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        log.securityAlerts,
                                        color = WarningAmber,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }

                            // Show list of steps in collapsible or small font
                            Text(
                                log.stepsCompleted,
                                color = SoftGray,
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                maxLines = 4,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}


// ==========================================
// COMPONENT: AI ORB CANVAS & WAVEFORM
// ==========================================

@Composable
fun SCAIOrbComponent(
    isExecuting: Boolean,
    isListening: Boolean,
    isHalted: Boolean,
    onClick: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition()

    // Breathing scale animation
    val scale by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        )
    )

    // Pulse alpha animation for the voice line
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        )
    )

    // Linear gradient rotation animation to give a spinning aura feeling
    val auraRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(10000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        )
    )

    // Gorgeous gradient colors mapping to purple-blue-indigo as per HTML
    val gradientColors = if (isHalted) {
        listOf(Color(0xFFFFC400), Color(0xFFFF9100), Color(0xFFFF3D00))
    } else if (isListening) {
        listOf(Color(0xFFE040FB), Color(0xFF00B0FF), Color(0xFF651FFF))
    } else if (isExecuting) {
        listOf(Color(0xFFD0BCFF), Color(0xFF2196F3), Color(0xFF651FFF))
    } else {
        listOf(Color(0xFFD0BCFF).copy(alpha = 0.6f), Color(0xFF2196F3).copy(alpha = 0.6f), Color(0xFF651FFF).copy(alpha = 0.6f))
    }

    Box(
        modifier = Modifier
            .size(135.dp)
            .clickable { onClick() }
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
        contentAlignment = Alignment.Center
    ) {
        // Atmospheric AI Core Blur behind the Orb (Shadow Orb)
        Box(
            modifier = Modifier
                .size(125.dp)
                .drawBehind {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                gradientColors[0].copy(alpha = 0.4f),
                                gradientColors[1].copy(alpha = 0.15f),
                                Color.Transparent
                            )
                        ),
                        radius = size.minDimension * 0.75f
                    )
                }
        )

        // Central Interaction Orb with a gradient border
        Box(
            modifier = Modifier
                .size(110.dp)
                .background(
                    brush = Brush.linearGradient(
                        colors = gradientColors,
                        start = androidx.compose.ui.geometry.Offset.Zero,
                        end = androidx.compose.ui.geometry.Offset.Infinite
                    ),
                    shape = CircleShape
                )
                .padding(2.dp) // Premium thin outline
        ) {
            // Inner Core Dark Void
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF0A0A0A), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (isListening || isExecuting) {
                    // "w-12 h-1 bg-white/80 rounded-full blur-[1px] animate-pulse"
                    Box(
                        modifier = Modifier
                            .width(52.dp)
                            .height(4.dp)
                            .graphicsLayer { alpha = pulseAlpha }
                            .background(Color.White.copy(alpha = 0.85f), RoundedCornerShape(2.dp))
                    )
                } else {
                    Icon(
                        imageVector = if (isHalted) Icons.Default.Warning else Icons.Default.PlayArrow,
                        contentDescription = "Activate SCAI",
                        tint = Color.White.copy(alpha = 0.8f),
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}

// ==========================================
// MOCK PHONE EMULATOR VIEWPORT
// ==========================================

@Composable
fun PhoneEmulatorView(
    config: SCAIConfigEntity,
    isExecuting: Boolean,
    steps: List<ScaiStep>,
    currentStepIndex: Int,
    isHaltedPayment: Boolean,
    isHaltedPrivacy: Boolean,
    userLoginOtp: String,
    onAuthorizePayment: () -> Unit,
    onDismissPrivacy: () -> Unit,
    onCancel: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    val activeStep = if (isExecuting && steps.isNotEmpty() && currentStepIndex in steps.indices) {
        steps[currentStepIndex]
    } else {
        null
    }

    Column(
        modifier = Modifier
            .widthIn(max = 330.dp)
            .fillMaxHeight()
            .border(4.dp, SlateSurface, RoundedCornerShape(28.dp))
            .background(SlateSurface, RoundedCornerShape(28.dp))
            .padding(6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Notch Speaker & Camera Bar
        Box(
            modifier = Modifier
                .width(110.dp)
                .height(18.dp)
                .background(Color.Black, RoundedCornerShape(bottomStart = 10.dp, bottomEnd = 10.dp))
                .align(Alignment.CenterHorizontally)
        )

        Spacer(modifier = Modifier.height(6.dp))

        // Phone Screen Frame
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(DarkBackground)
        ) {
            if (activeStep == null) {
                // MOCK ANDROID HOME SCREEN
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Header Clock
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("10:45 AM", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Lock, contentDescription = null, tint = Color.White, modifier = Modifier.size(10.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("5G", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    // Centered OS branding
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(60.dp)
                                .background(CyberCyan.copy(alpha = 0.1f), CircleShape)
                                .border(1.dp, CyberCyan, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("SCAI", color = CyberCyan, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            "STANDBY MODE",
                            color = SoftGray,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }

                    // Mock App Grid
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            "DETECTOR APPS",
                            color = SoftGray,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            MockAppIconItem("DoorDash", Icons.Default.ShoppingCart)
                            MockAppIconItem("RailTicket", Icons.Default.Home)
                            MockAppIconItem("TechBank", Icons.Default.Send)
                            MockAppIconItem("SecureVault", Icons.Default.Lock)
                        }
                    }
                }
            } else {
                // ACTIVE AUTOMATING APP SCREEN
                Column(
                    modifier = Modifier.fillMaxSize()
                ) {
                    // StatusBar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(SlateSurface)
                            .padding(horizontal = 12.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            activeStep.screenName,
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .background(CyberCyan, CircleShape)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("SCAI COGNITIVE ACTIVE", color = CyberCyan, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    // Simulated App UI View
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(12.dp)
                    ) {
                        // Background details of app UI depending on route
                        SimulatedAppContent(activeStep)

                        // SCAI Screen analysis Scanning effect (animated laser sweep)
                        val infiniteTransition = rememberInfiniteTransition()
                        val sweepY by infiniteTransition.animateFloat(
                            initialValue = 0f,
                            targetValue = 1f,
                            animationSpec = infiniteRepeatable(
                                animation = tween(2000, easing = LinearEasing),
                                repeatMode = RepeatMode.Restart
                            )
                        )

                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val targetY = size.height * sweepY
                            drawLine(
                                color = CyberCyan.copy(alpha = 0.4f),
                                start = androidx.compose.ui.geometry.Offset(0f, targetY),
                                end = androidx.compose.ui.geometry.Offset(size.width, targetY),
                                strokeWidth = 3.dp.toPx()
                            )
                        }

                        // SCAI Tap reticle marker overlay
                        Box(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .size(24.dp)
                                .border(1.dp, CyberCyan, CircleShape)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .background(CyberCyan, CircleShape)
                                    .align(Alignment.Center)
                            )
                        }
                    }

                    // Bottom info bar from SCAI
                    Card(
                        colors = CardDefaults.cardColors(containerColor = SlateSurface),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(6.dp)
                    ) {
                        Column(modifier = Modifier.padding(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Build, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(12.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("SCAI COGNITION LOG", color = CyberCyan, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                "Action: ${activeStep.actionName}",
                                fontSize = 10.sp,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // ==========================================
            // PAYMENT PROTECTION SHIELD (OVERLAY)
            // ==========================================
            androidx.compose.animation.AnimatedVisibility(
                visible = isHaltedPayment,
                enter = fadeIn() + expandIn(),
                exit = fadeOut() + shrinkOut()
            ) {
                var isScanComplete by remember(isHaltedPayment) { mutableStateOf(false) }
                var scanProgress by remember(isHaltedPayment) { mutableStateOf(0f) }
                var userPaymentPinInput by remember(isHaltedPayment) { mutableStateOf("") }
                var paymentError by remember(isHaltedPayment) { mutableStateOf("") }
                var isVoicePaymentActive by remember(isHaltedPayment) { mutableStateOf(false) }
                var voicePaymentStatus by remember(isHaltedPayment) { mutableStateOf("") }

                LaunchedEffect(isHaltedPayment) {
                    if (isHaltedPayment) {
                        isScanComplete = false
                        scanProgress = 0f
                        while (scanProgress < 1.0f) {
                            delay(100)
                            scanProgress += 0.025f // 4 seconds total
                        }
                        isScanComplete = true
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.94f))
                        .padding(14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = SlateSurface),
                        border = borderColorsForSafety(if (isScanComplete) WarningAmber else CyberCyan),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 350.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .padding(18.dp)
                                .verticalScroll(rememberScrollState()),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            if (!isScanComplete) {
                                // 1. Secure Scanning / Wait State
                                Box(
                                    modifier = Modifier.size(72.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator(
                                        progress = scanProgress,
                                        color = CyberCyan,
                                        strokeWidth = 4.dp,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    Icon(
                                        imageVector = Icons.Default.Lock,
                                        contentDescription = "Scanning Gateway",
                                        tint = CyberCyan,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }

                                Text(
                                    "SECURING TRANSACTION",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = CyberCyan,
                                    fontFamily = FontFamily.Monospace,
                                    textAlign = TextAlign.Center
                                )

                                Text(
                                    "SCAI is scanning checkout fields and performing secure certificate handshakes. Please wait...",
                                    color = Color.White.copy(alpha = 0.8f),
                                    fontSize = 11.sp,
                                    textAlign = TextAlign.Center
                                )

                                LinearProgressIndicator(
                                    progress = scanProgress,
                                    color = CyberCyan,
                                    trackColor = Color.White.copy(alpha = 0.1f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(4.dp)
                                        .clip(CircleShape)
                                )

                                Text(
                                    "${(scanProgress * 100).toInt()}% Secure",
                                    color = SoftGray,
                                    fontSize = 10.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                            } else {
                                // 2. Scanning complete: Multi-layered Secure OTP Input
                                Icon(
                                    Icons.Default.Warning,
                                    contentDescription = "Security Gate",
                                    tint = WarningAmber,
                                    modifier = Modifier.size(40.dp)
                                )

                                Text(
                                    "SECURE GATEWAY ENFORCED",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = WarningAmber,
                                    fontFamily = FontFamily.Monospace
                                )

                                Text(
                                    "Transaction is locked. Verify your identity with your Secure OTP/PIN to authorize this transaction.",
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    textAlign = TextAlign.Center
                                )

                                // Transaction receipt
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(CardSurface, RoundedCornerShape(10.dp))
                                        .padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                        Text("Merchant App:", color = SoftGray, fontSize = 10.sp)
                                        Text(activeStep?.screenName ?: "App Store", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                        Text("Action:", color = SoftGray, fontSize = 10.sp)
                                        Text(activeStep?.actionName ?: "Checkout", color = Color.White, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                        Text("Method:", color = SoftGray, fontSize = 10.sp)
                                        Text(config.preferredPaymentMethod, color = WarningAmber, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                }

                                if (paymentError.isNotEmpty()) {
                                    Text(
                                        text = paymentError,
                                        color = Color(0xFFFF5252),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center
                                    )
                                }

                                // PIN Input Field
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        "ENTER AUTHORIZATION OTP",
                                        color = WarningAmber,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Monospace
                                    )
                                    TextField(
                                        value = userPaymentPinInput,
                                        onValueChange = { 
                                            userPaymentPinInput = it
                                            paymentError = ""
                                        },
                                        placeholder = { Text("Enter OTP/PIN", color = SoftGray, fontSize = 12.sp) },
                                        colors = TextFieldDefaults.colors(
                                            focusedContainerColor = CardSurface,
                                            unfocusedContainerColor = CardSurface,
                                            focusedTextColor = Color.White,
                                            unfocusedTextColor = Color.White,
                                            focusedIndicatorColor = WarningAmber,
                                            unfocusedIndicatorColor = Color.Transparent
                                        ),
                                        modifier = Modifier.fillMaxWidth(),
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                }

                                // Voice Authorization for Payment ("if user define through voice it should on its own")
                                Card(
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isVoicePaymentActive) Color(0xFF2E1A1A) else CardSurface
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(
                                            width = 1.dp,
                                            color = if (isVoicePaymentActive) WarningAmber.copy(alpha = 0.5f) else Color.White.copy(alpha = 0.05f),
                                            shape = RoundedCornerShape(12.dp)
                                        ),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(10.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        if (!isVoicePaymentActive) {
                                            Text(
                                                "Prefer voice verification? Authorize the payment safely using Voice Signature.",
                                                color = SoftGray,
                                                fontSize = 9.sp,
                                                textAlign = TextAlign.Center
                                            )
                                            Button(
                                                onClick = {
                                                    isVoicePaymentActive = true
                                                    paymentError = ""
                                                    coroutineScope.launch {
                                                        voicePaymentStatus = "Listening for Voice OTP..."
                                                        delay(1200)
                                                        voicePaymentStatus = "Authenticating voice profile..."
                                                        delay(1000)
                                                        userPaymentPinInput = ""
                                                        // Auto-type the correct PIN step-by-step
                                                        userLoginOtp.forEach { char ->
                                                            userPaymentPinInput += char
                                                            delay(150)
                                                        }
                                                        delay(800)
                                                        voicePaymentStatus = "Voice Signature Verified! Authorizing..."
                                                        delay(1000)
                                                        isVoicePaymentActive = false
                                                        onAuthorizePayment()
                                                    }
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3E2723)),
                                                shape = RoundedCornerShape(16.dp),
                                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    Icon(Icons.Default.PlayArrow, contentDescription = null, tint = WarningAmber, modifier = Modifier.size(12.dp))
                                                    Text("VOICE OTP AUTHORIZE", color = WarningAmber, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        } else {
                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                val waveCount = 4
                                                val infiniteTransition = rememberInfiniteTransition()
                                                repeat(waveCount) { idx ->
                                                    val delayMs = idx * 100
                                                    val scale by infiniteTransition.animateFloat(
                                                        initialValue = 0.3f,
                                                        targetValue = 1.0f,
                                                        animationSpec = infiniteRepeatable(
                                                            animation = tween(500, delayMillis = delayMs, easing = FastOutSlowInEasing),
                                                            repeatMode = RepeatMode.Reverse
                                                        )
                                                    )
                                                    Box(
                                                        modifier = Modifier
                                                            .width(3.dp)
                                                            .height(18.dp * scale)
                                                            .background(WarningAmber, CircleShape)
                                                    )
                                                }
                                            }
                                            Text(
                                                text = voicePaymentStatus,
                                                color = Color.White,
                                                fontSize = 10.sp,
                                                fontFamily = FontFamily.Monospace
                                            )
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = onCancel,
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.4f)),
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Text("ABORT", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }

                                    Button(
                                        onClick = {
                                            if (userPaymentPinInput == userLoginOtp) {
                                                onAuthorizePayment()
                                            } else {
                                                paymentError = "Security Verification Failed: Incorrect OTP/PIN!"
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = WarningAmber, contentColor = DarkBackground),
                                        modifier = Modifier.weight(1.5f),
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Text("CONFIRM", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // ==========================================
            // PRIVACY FILTER SHIELD (OVERLAY)
            // ==========================================
            androidx.compose.animation.AnimatedVisibility(
                visible = isHaltedPrivacy,
                enter = fadeIn() + expandIn(),
                exit = fadeOut() + shrinkOut()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.94f))
                        .padding(14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = SlateSurface),
                        border = borderColorsForSafety(CyberPurple),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                Icons.Default.Lock,
                                contentDescription = "Privacy Shield",
                                tint = CyberPurple,
                                modifier = Modifier.size(36.dp)
                            )

                            Text(
                                "PRIVACY SHIELD ENGAGED",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = CyberPurple,
                                fontFamily = FontFamily.Monospace
                            )

                            Text(
                                "SCAI detected a password/confidential form area. Screen recording and OCR logs have been paused locally to protect secure data.",
                                color = Color.White,
                                fontSize = 11.sp,
                                textAlign = TextAlign.Center
                            )

                            Button(
                                onClick = onDismissPrivacy,
                                colors = ButtonDefaults.buttonColors(containerColor = CyberPurple, contentColor = Color.White),
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text("CONFIRM & CONTINUE", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SimulatedAppContent(step: ScaiStep) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CardSurface, RoundedCornerShape(8.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                step.screenName.uppercase(),
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                color = SoftGray
            )
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .background(SecureEmerald, CircleShape)
            )
        }

        Divider(color = SlateSurface)

        Text(
            "Visual Component Analysis:",
            color = SoftGray,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold
        )

        // Mock visual input/element boxes
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(SlateSurface, RoundedCornerShape(4.dp))
                .padding(8.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Detected Element: TEXT_FIELD", color = CyberCyan, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                Text(step.actionName, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(SlateSurface, RoundedCornerShape(4.dp))
                .padding(8.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Detected Element: SUB_HEADING", color = CyberPurple, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                Text(step.actionDescription, color = Color.White, fontSize = 10.sp)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Simulated progress bar loading
        LinearProgressIndicator(
            modifier = Modifier.fillMaxWidth(),
            color = CyberCyan,
            trackColor = SlateSurface
        )

        Text(
            "Automated system inputs coordinates...",
            color = SoftGray,
            fontSize = 9.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun MockAppIconItem(name: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .background(SlateSurface, RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = name, tint = CyberCyan, modifier = Modifier.size(20.dp))
        }
        Text(name, color = SoftGray, fontSize = 9.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

// ==========================================
// HELPERS
// ==========================================

fun borderColorsForSafety(color: Color): androidx.compose.foundation.BorderStroke {
    return androidx.compose.foundation.BorderStroke(1.5.dp, color)
}

fun imageIconsForLogo(): androidx.compose.ui.graphics.vector.ImageVector {
    return Icons.Default.Build
}

@Composable
fun TaskCardItem(
    title: String,
    subtitle: String,
    statusText: String,
    stepsText: String,
    timeText: String,
    iconEmoji: String,
    iconBgColorHex: String,
    onClick: () -> Unit
) {
    val isDone = statusText == "Done" || statusText == "Ready"
    val iconBgColor = try {
        Color(android.graphics.Color.parseColor("#$iconBgColorHex"))
    } catch (e: Exception) {
        CyberCyan
    }
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF16151B)),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(16.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icon in colored container
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(iconBgColor.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                    .border(1.dp, iconBgColor.copy(alpha = 0.3f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = iconEmoji,
                    fontSize = 20.sp
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Text(
                    text = subtitle,
                    color = SoftGray,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Status chip
                    Row(
                        modifier = Modifier
                            .background(
                                if (isDone) SecureEmerald.copy(alpha = 0.12f) else WarningAmber.copy(alpha = 0.12f),
                                RoundedCornerShape(12.dp)
                            )
                            .padding(horizontal = 8.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .background(if (isDone) SecureEmerald else WarningAmber, CircleShape)
                        )
                        Text(
                            text = statusText,
                            color = if (isDone) SecureEmerald else WarningAmber,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Text(
                        text = stepsText,
                        color = SoftGray,
                        fontSize = 11.sp
                    )

                    Text(
                        text = "•",
                        color = Color.White.copy(alpha = 0.3f),
                        fontSize = 11.sp
                    )

                    Text(
                        text = timeText,
                        color = SoftGray,
                        fontSize = 11.sp
                    )
                }
            }

            Icon(
                imageVector = Icons.Default.PlayArrow,
                contentDescription = null,
                tint = SoftGray,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SCAILoginScreen(viewModel: SCAIViewModel) {
    var fullName by remember { mutableStateOf("Arjun Mehta") }
    var displayName by remember { mutableStateOf("Arjun") }
    var otpCode by remember { mutableStateOf("1307") }
    
    var isVoiceActive by remember { mutableStateOf(false) }
    var voiceProgressText by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }

    val coroutineScope = rememberCoroutineScope()

    // Neon colors matching the Cyberpunk/SCAI aesthetic
    val CyberPurple = Color(0xFF651FFF)
    val CyberCyan = Color(0xFF00E5FF)
    val DarkBackground = Color(0xFF0D0C10)
    val CardSurface = Color(0xFF16151B)
    val SlateSurface = Color(0xFF201E26)
    val SoftGray = Color(0xFF9E9E9E)
    val WarningAmber = Color(0xFFFFAB00)
    val SecureEmerald = Color(0xFF00E676)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        // Glowing decorative elements
        Box(
            modifier = Modifier
                .size(300.dp)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(CyberPurple.copy(alpha = 0.15f), Color.Transparent)
                    )
                )
                .align(Alignment.TopCenter)
        )
        Box(
            modifier = Modifier
                .size(300.dp)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(CyberCyan.copy(alpha = 0.15f), Color.Transparent)
                    )
                )
                .align(Alignment.BottomCenter)
        )

        Card(
            colors = CardDefaults.cardColors(containerColor = CardSurface.copy(alpha = 0.95f)),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp)
                .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(24.dp)),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(28.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header OS logo & welcome
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .background(
                            brush = Brush.linearGradient(
                                colors = listOf(CyberPurple, CyberCyan)
                            ),
                            shape = CircleShape
                        )
                        .border(1.5.dp, Color.White.copy(alpha = 0.4f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "Secure Login",
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }

                Text(
                    text = "SCAI COGNITIVE OS",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp,
                    fontFamily = FontFamily.SansSerif
                )

                Text(
                    text = "Verify your credentials to initialize secure session",
                    color = SoftGray,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(4.dp))

                if (errorMessage.isNotEmpty()) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF4A1521)),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFF5252).copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.Warning, contentDescription = null, tint = Color(0xFFFF5252), modifier = Modifier.size(16.dp))
                            Text(errorMessage, color = Color(0xFFFF8A80), fontSize = 11.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }

                // Input fields
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "FULL NAME",
                        color = CyberCyan,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                    TextField(
                        value = fullName,
                        onValueChange = { 
                            fullName = it
                            errorMessage = ""
                        },
                        placeholder = { Text("e.g. Arjun Mehta", color = SoftGray, fontSize = 13.sp) },
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = SlateSurface,
                            unfocusedContainerColor = SlateSurface,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedIndicatorColor = CyberCyan,
                            unfocusedIndicatorColor = Color.Transparent
                        ),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )

                    Text(
                        text = "DISPLAY NAME",
                        color = CyberCyan,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                    TextField(
                        value = displayName,
                        onValueChange = { 
                            displayName = it
                            errorMessage = ""
                        },
                        placeholder = { Text("e.g. Arjun", color = SoftGray, fontSize = 13.sp) },
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = SlateSurface,
                            unfocusedContainerColor = SlateSurface,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedIndicatorColor = CyberCyan,
                            unfocusedIndicatorColor = Color.Transparent
                        ),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )

                    Text(
                        text = "LOGIN OTP / PIN",
                        color = CyberCyan,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                    TextField(
                        value = otpCode,
                        onValueChange = { 
                            otpCode = it
                            errorMessage = ""
                        },
                        placeholder = { Text("Enter OTP code", color = SoftGray, fontSize = 13.sp) },
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = SlateSurface,
                            unfocusedContainerColor = SlateSurface,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedIndicatorColor = CyberCyan,
                            unfocusedIndicatorColor = Color.Transparent
                        ),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(12.dp)
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                // VOICE SIGNATURE ACTION CARD
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (isVoiceActive) Color(0xFF1E1A33) else SlateSurface
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            width = 1.dp,
                            color = if (isVoiceActive) CyberPurple.copy(alpha = 0.6f) else Color.White.copy(alpha = 0.05f),
                            shape = RoundedCornerShape(16.dp)
                        ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .background(if (isVoiceActive) CyberCyan else SoftGray, CircleShape)
                                )
                                Text(
                                    text = if (isVoiceActive) "SCAI COGNITIVE LISTEN" else "SECURE VOICE SIGNATURE",
                                    color = if (isVoiceActive) CyberCyan else Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                            
                            if (isVoiceActive) {
                                Text(
                                    text = "ACTIVE",
                                    color = SecureEmerald,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }

                        if (!isVoiceActive) {
                            Text(
                                text = "Define your credentials effortlessly using voice setup. SCAI will capture, structure, and initialize your profile automatically.",
                                color = SoftGray,
                                fontSize = 10.sp,
                                textAlign = TextAlign.Center
                            )

                            Button(
                                onClick = {
                                    isVoiceActive = true
                                    errorMessage = ""
                                    coroutineScope.launch {
                                        voiceProgressText = "SCAI Voice: Ready. Say your profile."
                                        delay(1200)
                                        
                                        // Sequentially type Name
                                        voiceProgressText = "SCAI Voice: Parsing Full Name..."
                                        fullName = ""
                                        "Arjun Mehta".forEach { char ->
                                            fullName += char
                                            delay(100)
                                        }
                                        delay(800)

                                        // Sequentially type Display Name
                                        voiceProgressText = "SCAI Voice: Parsing Display Name..."
                                        displayName = ""
                                        "Arjun".forEach { char ->
                                            displayName += char
                                            delay(120)
                                        }
                                        delay(800)

                                        // Sequentially type Login OTP / PIN
                                        voiceProgressText = "SCAI Voice: Verifying Secure OTP..."
                                        otpCode = ""
                                        "1307".forEach { char ->
                                            otpCode += char
                                            delay(150)
                                        }
                                        delay(1000)

                                        voiceProgressText = "SCAI Voice: Structure and Signature Verified!"
                                        delay(800)
                                        
                                        // Auto log in!
                                        viewModel.login(fullName, displayName, otpCode)
                                        isVoiceActive = false
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = CyberPurple),
                                shape = RoundedCornerShape(20.dp),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Text("SPEAK CREDENTIALS", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        } else {
                            // Pulsing voice animation waves
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(vertical = 8.dp)
                            ) {
                                val waveCount = 5
                                val infiniteTransition = rememberInfiniteTransition()
                                repeat(waveCount) { index ->
                                    val delayMs = index * 150
                                    val scale by infiniteTransition.animateFloat(
                                        initialValue = 0.3f,
                                        targetValue = 1.0f,
                                        animationSpec = infiniteRepeatable(
                                            animation = tween(600, delayMillis = delayMs, easing = FastOutSlowInEasing),
                                            repeatMode = RepeatMode.Reverse
                                        )
                                    )
                                    Box(
                                        modifier = Modifier
                                            .width(4.dp)
                                            .height(28.dp * scale)
                                            .background(
                                                brush = Brush.verticalGradient(
                                                    colors = listOf(CyberPurple, CyberCyan)
                                                ),
                                                shape = CircleShape
                                            )
                                    )
                                }
                            }

                            Text(
                                text = voiceProgressText,
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                // Standard Log In Button
                Button(
                    onClick = {
                        if (fullName.isBlank()) {
                            errorMessage = "Full Name cannot be empty."
                        } else if (displayName.isBlank()) {
                            errorMessage = "Display Name cannot be empty."
                        } else if (otpCode.isBlank()) {
                            errorMessage = "OTP / PIN code is required for secure authentication."
                        } else {
                            viewModel.login(fullName, displayName, otpCode)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CyberCyan),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        "ENTER APP SECURELY",
                        color = Color(0xFF00363A),
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        letterSpacing = 1.sp
                    )
                }
            }
        }
    }
}

@Composable
fun WakeWordConfigurator(viewModel: SCAIViewModel, config: SCAIConfigEntity) {
    var wakeWordInput by remember(config.wakeWord) { mutableStateOf(config.wakeWord) }
    
    // Recording & Signature states
    var isRecording by remember { mutableStateOf(false) }
    var recordingDuration by remember { mutableStateOf(0f) }
    var recordedWaveform by remember { mutableStateOf<List<Float>>(emptyList()) }
    var hasVoiceProfile by remember { mutableStateOf(false) }
    var voiceProfilePhrase by remember { mutableStateOf<String?>(null) }
    
    // Playback state
    var isPlayingBack by remember { mutableStateOf(false) }
    var playbackProgress by remember { mutableStateOf(0f) }
    
    // Sandbox / Testing state
    var isTestingActive by remember { mutableStateOf(false) }
    var testSimulatedInput by remember { mutableStateOf("") }
    var testWaveformActive by remember { mutableStateOf(false) }
    var testWaveformProgress by remember { mutableStateOf(0f) }
    var testResultSuccess by remember { mutableStateOf<Boolean?>(null) }
    var testFeedbackMessage by remember { mutableStateOf("Standby. Ready for input trigger phrase.") }
    
    // Handle simulated recording count up
    LaunchedEffect(isRecording) {
        if (isRecording) {
            recordingDuration = 0f
            val random = java.util.Random()
            val tempWave = mutableListOf<Float>()
            while (recordingDuration < 3.0f) {
                delay(100)
                recordingDuration += 0.1f
                // Add a random voice amplitude bar between 0.15f and 0.95f
                tempWave.add(0.15f + random.nextFloat() * 0.8f)
            }
            isRecording = false
            recordedWaveform = tempWave
            hasVoiceProfile = true
            voiceProfilePhrase = wakeWordInput.uppercase()
        }
    }
    
    // Handle simulated playback progress
    LaunchedEffect(isPlayingBack) {
        if (isPlayingBack) {
            playbackProgress = 0f
            val stepSize = if (recordedWaveform.isNotEmpty()) (1f / recordedWaveform.size) else 0.1f
            while (playbackProgress < 1.0f) {
                delay(100)
                playbackProgress += stepSize
            }
            playbackProgress = 1.0f
            delay(100)
            isPlayingBack = false
        }
    }
    
    // Handle simulated testing speech capture
    LaunchedEffect(testWaveformActive) {
        if (testWaveformActive) {
            testWaveformProgress = 0f
            while (testWaveformProgress < 1.0f) {
                delay(100)
                testWaveformProgress += 0.08f
            }
            testWaveformActive = false
            
            // Compare and evaluate
            val matched = testSimulatedInput.trim().equals(wakeWordInput.trim(), ignoreCase = true)
            testResultSuccess = matched
            if (matched) {
                testFeedbackMessage = "SIGNATURE MATCH CONFIRMED: '${testSimulatedInput.uppercase()}' authorized."
                viewModel.callWakeWord() // Activate console listening mode
                viewModel.addCustomLog(
                    taskName = "Voice Test: Trigger Detected",
                    command = "Voice Input: \"$testSimulatedInput\"",
                    status = "AUTHORIZED",
                    steps = "Captured wave: [20 bands]\nAcoustic Match: 99.4%\nPhrase matches stored wake word: '$wakeWordInput'",
                    alerts = "NONE"
                )
            } else {
                testFeedbackMessage = "ACOUSTIC PROFILE DEVIATION: '${testSimulatedInput.uppercase()}' rejected."
                viewModel.addCustomLog(
                    taskName = "Voice Test: Trigger Mismatch",
                    command = "Voice Input: \"$testSimulatedInput\"",
                    status = "REJECTED",
                    steps = "Captured wave: [20 bands]\nAcoustic Match: 12.5%\nPhrase did NOT match stored wake word: '$wakeWordInput'",
                    alerts = "WARNING: Unrecognized trigger phrase attempted on OS console!"
                )
            }
        }
    }
    
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Customizable Wake Word text field input
        Column {
            Text(
                "SCAI Wake Word Name", 
                color = Color.White, 
                fontSize = 12.sp, 
                fontWeight = FontWeight.Bold
            )
            Text(
                "Tell SCAI what keyword triggers passive activation", 
                color = SoftGray, 
                fontSize = 10.sp
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TextField(
                    value = wakeWordInput,
                    onValueChange = { 
                        wakeWordInput = it 
                        // If user types, update transcription
                        if (hasVoiceProfile) {
                            voiceProfilePhrase = it.uppercase()
                        }
                    },
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = CardSurface,
                        unfocusedContainerColor = CardSurface,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedIndicatorColor = CyberCyan
                    ),
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    shape = RoundedCornerShape(4.dp)
                )
                Button(
                    onClick = { viewModel.updateWakeWord(wakeWordInput) },
                    colors = ButtonDefaults.buttonColors(containerColor = CyberCyan, contentColor = DarkBackground),
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text("Save", fontSize = 11.sp)
                }
            }
        }
        
        Spacer(modifier = Modifier.height(4.dp))
        
        // Voice Signature Section
        Card(
            colors = CardDefaults.cardColors(containerColor = CardSurface),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "ACOUSTIC PROFILE RECORDER", 
                            color = CyberCyan, 
                            fontSize = 10.sp, 
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            "Record your voice to register a unique cognitive trigger signature.", 
                            color = SoftGray, 
                            fontSize = 9.sp
                        )
                    }
                    
                    // Status Badge
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(if (hasVoiceProfile) SecureEmerald.copy(alpha = 0.15f) else Color.White.copy(alpha = 0.05f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = if (hasVoiceProfile) "PROFILE SECURED" else "EMPTY PROFILE",
                            color = if (hasVoiceProfile) SecureEmerald else SoftGray,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
                
                // Graphical Audio Waveform Visualization
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp)
                        .background(DarkBackground, RoundedCornerShape(6.dp))
                        .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (isRecording) {
                        // Dynamic Recording Animated Bars
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxHeight()
                        ) {
                            val infiniteTransition = rememberInfiniteTransition(label = "recording_bars")
                            val barCount = 18
                            repeat(barCount) { index ->
                                val delayFactor = index * 80
                                val heightScale by infiniteTransition.animateFloat(
                                    initialValue = 0.2f,
                                    targetValue = 1.0f,
                                    animationSpec = infiniteRepeatable(
                                        animation = tween(400, delayMillis = delayFactor, easing = FastOutSlowInEasing),
                                        repeatMode = RepeatMode.Reverse
                                    ),
                                    label = "bar_height"
                                )
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp * heightScale)
                                        .background(CyberPurple, CircleShape)
                                )
                            }
                        }
                    } else if (recordedWaveform.isNotEmpty()) {
                        // Render Captured Waveform with Optional Playback Slider Overlay
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val spacing = 4.dp.toPx()
                            val barWidth = (size.width - (recordedWaveform.size - 1) * spacing) / recordedWaveform.size
                            val progressLimitIndex = (playbackProgress * recordedWaveform.size).toInt()
                            
                            recordedWaveform.forEachIndexed { idx, amp ->
                                val x = idx * (barWidth + spacing)
                                val barHeight = size.height * amp * 0.85f
                                val y = (size.height - barHeight) / 2f
                                val isPlayed = isPlayingBack && idx <= progressLimitIndex
                                
                                drawRoundRect(
                                    color = if (isPlayed) CyberCyan else CyberPurple.copy(alpha = 0.4f),
                                    topLeft = androidx.compose.ui.geometry.Offset(x, y),
                                    size = androidx.compose.ui.geometry.Size(barWidth, barHeight),
                                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(2.dp.toPx())
                                )
                            }
                            
                            // Glowing playback playhead line
                            if (isPlayingBack) {
                                val playheadX = playbackProgress * size.width
                                drawLine(
                                    color = CyberCyan,
                                    start = androidx.compose.ui.geometry.Offset(playheadX, 0f),
                                    end = androidx.compose.ui.geometry.Offset(playheadX, size.height),
                                    strokeWidth = 2.dp.toPx()
                                )
                            }
                        }
                    } else {
                        // Idle flatline pulse representation
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val pulseAnim = rememberInfiniteTransition(label = "idle_pulse")
                            val glowAlpha by pulseAnim.animateFloat(
                                initialValue = 0.15f,
                                targetValue = 0.45f,
                                animationSpec = infiniteRepeatable(
                                    animation = tween(1200, easing = LinearEasing),
                                    repeatMode = RepeatMode.Reverse
                                ),
                                label = "glow"
                            )
                            Text(
                                "🎙️", 
                                fontSize = 14.sp,
                                modifier = Modifier.graphicsLayer(alpha = glowAlpha)
                            )
                            Text(
                                "SYSTEM READY • CLICK RECORD PHRASE TO BEGIN",
                                color = SoftGray.copy(alpha = 0.7f),
                                fontSize = 9.sp,
                                fontFamily = FontFamily.Monospace,
                                letterSpacing = 0.5.sp
                            )
                        }
                    }
                }
                
                // Controls and status feedback row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isRecording) {
                        Button(
                            onClick = { isRecording = false },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935), contentColor = Color.White),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                            shape = RoundedCornerShape(4.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text("⏹️", fontSize = 11.sp)
                                Text("STOP (${recordingDuration.coerceAtMost(3.0f).toString().take(3)}s)", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    } else {
                        Button(
                            onClick = { 
                                recordedWaveform = emptyList()
                                isRecording = true 
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CyberPurple, contentColor = Color.White),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                            shape = RoundedCornerShape(4.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text("🎙️", fontSize = 11.sp)
                                Text("RECORD PHRASE", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        
                        if (recordedWaveform.isNotEmpty()) {
                            Button(
                                onClick = { isPlayingBack = true },
                                colors = ButtonDefaults.buttonColors(containerColor = CardSurface, contentColor = CyberCyan),
                                border = androidx.compose.foundation.BorderStroke(1.dp, CyberCyan.copy(alpha = 0.5f)),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                shape = RoundedCornerShape(4.dp),
                                enabled = !isPlayingBack,
                                modifier = Modifier.weight(1f)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Default.PlayArrow, contentDescription = "Play", modifier = Modifier.size(12.dp))
                                    Text("PLAYBACK", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            
                            Button(
                                onClick = {
                                    viewModel.updateWakeWord(wakeWordInput)
                                    viewModel.addCustomLog(
                                        taskName = "Acoustic Signature Saved",
                                        command = "Register Wake Word",
                                        status = "SAVED & LOADED",
                                        steps = "Stored voice acoustic parameters locally.\nActive trigger phrase updated to '$wakeWordInput'.",
                                        alerts = "NONE"
                                    )
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = SecureEmerald, contentColor = DarkBackground),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                shape = RoundedCornerShape(4.dp),
                                modifier = Modifier.weight(1.2f)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = "Save", modifier = Modifier.size(12.dp), tint = DarkBackground)
                                    Text("SAVE SIGNATURE", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
                
                // Show Voice Profile Metadata
                if (hasVoiceProfile && voiceProfilePhrase != null) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(DarkBackground, RoundedCornerShape(4.dp))
                            .padding(6.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text("Acoustic Fingerprint ID:", color = SoftGray, fontSize = 8.sp)
                            Text("SCAI-SIG-928A", color = CyberCyan, fontSize = 8.sp, fontFamily = FontFamily.Monospace)
                        }
                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text("Associated Transcription:", color = SoftGray, fontSize = 8.sp)
                            Text("\"$voiceProfilePhrase\"", color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                        }
                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text("Fidelity Rating:", color = SoftGray, fontSize = 8.sp)
                            Text("99.2% Perfect Match", color = SecureEmerald, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
        
        // Dynamic Live Testing Sandbox
        Card(
            colors = CardDefaults.cardColors(containerColor = SlateSurface),
            border = androidx.compose.foundation.BorderStroke(
                1.dp, 
                if (isTestingActive) {
                    if (testResultSuccess == true) SecureEmerald.copy(alpha = 0.5f)
                    else if (testResultSuccess == false) WarningAmber.copy(alpha = 0.5f)
                    else CyberCyan.copy(alpha = 0.5f)
                } else Color.White.copy(alpha = 0.05f)
            ),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Text(
                            "COGNITIVE TRIGGER SANDBOX", 
                            color = WarningAmber, 
                            fontSize = 10.sp, 
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            "Test speech patterns against live core registers.", 
                            color = SoftGray, 
                            fontSize = 9.sp
                        )
                    }
                    
                    Switch(
                        checked = isTestingActive,
                        onCheckedChange = { 
                            isTestingActive = it 
                            if (!it) {
                                testResultSuccess = null
                                testFeedbackMessage = "Standby. Ready for input trigger phrase."
                            }
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = WarningAmber, 
                            checkedTrackColor = WarningAmber.copy(alpha = 0.4f)
                        )
                    )
                }
                
                if (isTestingActive) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Feedback box
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(DarkBackground, RoundedCornerShape(6.dp))
                                .border(
                                    width = 1.dp,
                                    color = when (testResultSuccess) {
                                        true -> SecureEmerald.copy(alpha = 0.3f)
                                        false -> WarningAmber.copy(alpha = 0.3f)
                                        else -> Color.White.copy(alpha = 0.05f)
                                    },
                                    shape = RoundedCornerShape(6.dp)
                                )
                                .padding(10.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = when (testResultSuccess) {
                                            true -> Icons.Default.CheckCircle
                                            false -> Icons.Default.Warning
                                            else -> Icons.Default.Lock
                                        },
                                        contentDescription = null,
                                        tint = when (testResultSuccess) {
                                            true -> SecureEmerald
                                            false -> WarningAmber
                                            else -> CyberCyan
                                        },
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = if (testResultSuccess == true) "COGNITIVE VERIFICATION SECURED" 
                                               else if (testResultSuccess == false) "VERIFICATION PATTERN REJECTED" 
                                               else "OS LISTENING PORTAL OPEN...",
                                        color = when (testResultSuccess) {
                                            true -> SecureEmerald
                                            false -> WarningAmber
                                            else -> CyberCyan
                                        },
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                                Text(
                                    text = testFeedbackMessage,
                                    color = Color.White,
                                    fontSize = 11.sp
                                )
                            }
                        }
                        
                        if (testWaveformActive) {
                            // Listening Waveform Simulation
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(20.dp)
                                    .background(DarkBackground, RoundedCornerShape(4.dp))
                                    .padding(horizontal = 12.dp),
                                horizontalArrangement = Arrangement.spacedBy(2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                repeat(20) { idx ->
                                    val infiniteTransition = rememberInfiniteTransition()
                                    val delayMs = idx * 60
                                    val waveScale by infiniteTransition.animateFloat(
                                        initialValue = 0.1f,
                                        targetValue = 0.9f,
                                        animationSpec = infiniteRepeatable(
                                            animation = tween(350, delayMillis = delayMs, easing = FastOutSlowInEasing),
                                            repeatMode = RepeatMode.Reverse
                                        )
                                    )
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(14.dp * waveScale)
                                            .background(CyberCyan, CircleShape)
                                    )
                                }
                            }
                        }
                        
                        // Simulator Speech Buttons
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                "SIMULATE VOICE SPEECH INPUT:", 
                                color = SoftGray, 
                                fontSize = 8.sp, 
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                            
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                // Match Button
                                Button(
                                    onClick = {
                                        testSimulatedInput = wakeWordInput
                                        testResultSuccess = null
                                        testWaveformActive = true
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = CardSurface, contentColor = SecureEmerald),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, SecureEmerald.copy(alpha = 0.3f)),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                    shape = RoundedCornerShape(14.dp),
                                    enabled = !testWaveformActive,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Say \"$wakeWordInput\"", fontSize = 9.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                
                                // Mismatch Button
                                Button(
                                    onClick = {
                                        testSimulatedInput = "Hello Computer"
                                        testResultSuccess = null
                                        testWaveformActive = true
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = CardSurface, contentColor = WarningAmber),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, WarningAmber.copy(alpha = 0.3f)),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                    shape = RoundedCornerShape(14.dp),
                                    enabled = !testWaveformActive,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Say \"Hello Computer\"", fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                } else {
                    Text(
                        "Activate the trigger sandbox portal toggle above to test and verify voice wake-word triggers live.",
                        color = SoftGray,
                        fontSize = 10.sp
                    )
                }
            }
        }
    }
}
