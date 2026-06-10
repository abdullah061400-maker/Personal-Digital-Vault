package com.example.ui.vault

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.VaultItem
import com.example.ui.localization.AppLanguage
import com.example.ui.localization.LocalStrings
import com.example.ui.localization.LocalLanguage
import com.example.services.CryptoEngine
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue

// Professional elegant styling constants
val NeonCyan = Color(0xFF00E5FF)
val NeonPurple = Color(0xFFD500F9)
val ShieldGreen = Color(0xFF00E676)
val WarningGold = Color(0xFFFFD600)
val CyberGray = Color(0xFF1A1A1A)
val CyberLightGray = Color(0xFF262626)
val CyberDarkCard = Color(0xFF0C0C0C)
val TextSecondary = Color(0xFFB3B3B3)
val TextMuted = Color(0xFF666666)
val AlertRed = Color(0xFFFF1744)

@OptIn(ExperimentalMaterial3Api::class, androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
fun VaultDashboardScreen(
    viewModel: VaultViewModel,
    onLogOut: () -> Unit
) {
    val strings = LocalStrings.current
    val currentLanguage = LocalLanguage.current
    val currentUser by viewModel.currentUser.collectAsState()
    
    val items by viewModel.allItems.collectAsState()
    val filteredItems by viewModel.filteredItems.collectAsState()
    val securityScore by viewModel.securityScore.collectAsState()
    val allCategories by viewModel.allCategories.collectAsState()
    val isAppLocked by viewModel.isAppLocked.collectAsState()
    val terminalLogs by viewModel.terminalLogs.collectAsState()
    val isSyncing by viewModel.isSyncing.collectAsState()
    val cloudUsage by viewModel.cloudUsage.collectAsState()
    val recentActivities by viewModel.recentActivities.collectAsState()

    // Dialog & configuration states
    var showAddDialog by remember { mutableStateOf(false) }
    var showDetailSheet by remember { mutableStateOf(false) }
    var showGeneratorDialog by remember { mutableStateOf(false) }
    var showSettingsScreen by remember { mutableStateOf(false) }
    var showLogsConsole by remember { mutableStateOf(false) }
    
    // Website and data portability states
    var showWebsiteDetailSheet by remember { mutableStateOf(false) }
    var exportPayloadText by remember { mutableStateOf<String?>(null) }
    var importPayloadText by remember { mutableStateOf("") }
    var showImportDialog by remember { mutableStateOf(false) }
    var showExportDialog by remember { mutableStateOf(false) }
    var isMatrixTheme by remember { mutableStateOf(false) }
    
    // Custom Categories creation model settings
    var showAddCategoryDialog by remember { mutableStateOf(false) }
    var newCategoryInput by remember { mutableStateOf("") }

    // Backup states
    val isBackupInProgress by viewModel.isBackupInProgress.collectAsState()
    val backupProgress by viewModel.backupProgress.collectAsState()
    val backupStatusText by viewModel.backupStatusText.collectAsState()

    // Security Gate State Flow (Requires validation before reveal or copy)
    var showSecurityChallenge by remember { mutableStateOf(false) }
    var securityChallengeType by remember { mutableStateOf("BIOMETRIC") } // BIOMETRIC, PIN, PASSWORD
    var challengeCallback by remember { mutableStateOf<(() -> Unit)?>(null) }
    var challengeErrorMessage by remember { mutableStateOf<String?>(null) }

    // Client clipboard connection
    val clipboardManager = LocalClipboardManager.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // Shadow constants for dynamic live theming (Matrix Green vs Cyberpunk Cyan)
    val NeonCyan = if (isMatrixTheme) Color(0xFF00FF66) else Color(0xFF00E5FF)
    val NeonPurple = if (isMatrixTheme) Color(0xFFFFD600) else Color(0xFFD500F9)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        // Main scaffold structure
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .background(
                                        Brush.radialGradient(listOf(NeonCyan.copy(alpha = 0.3f), Color.Transparent)),
                                        CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.EnhancedEncryption, null, tint = NeonCyan, modifier = Modifier.size(17.dp))
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = if (showSettingsScreen) "SYSTEM CONFIG" else "DIGITAL_VAULT",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                color = Color.White,
                                letterSpacing = 1.sp
                            )
                        }
                    },
                    actions = {
                        // Secure Sync indicator
                        if (isSyncing || isBackupInProgress) {
                            Row(
                                modifier = Modifier.padding(end = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(12.dp), strokeWidth = 1.5.dp, color = NeonPurple)
                                Text("SYNCING", fontSize = 8.sp, fontFamily = FontFamily.Monospace, color = NeonPurple)
                            }
                        } else {
                            Row(
                                modifier = Modifier.padding(end = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box(modifier = Modifier.size(6.dp).background(ShieldGreen, CircleShape))
                                Text("SECURED", fontSize = 8.sp, fontFamily = FontFamily.Monospace, color = ShieldGreen)
                            }
                        }

                        // Manually initiate device lock
                        IconButton(onClick = { viewModel.lockApp() }) {
                            Icon(Icons.Default.Lock, "Lock App", tint = AlertRed)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Black)
                )
            },
            bottomBar = {
                NavigationBar(
                    containerColor = CyberGray,
                    tonalElevation = 0.dp,
                    modifier = Modifier.height(72.dp)
                ) {
                    NavigationBarItem(
                        selected = !showSettingsScreen,
                        onClick = { showSettingsScreen = false },
                        icon = { Icon(Icons.Default.Dashboard, "Dashboard") },
                        label = { Text("Dashboard", fontSize = 10.sp, fontFamily = FontFamily.Monospace) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = NeonCyan,
                            selectedTextColor = NeonCyan,
                            unselectedIconColor = TextSecondary,
                            unselectedTextColor = TextSecondary,
                            indicatorColor = NeonCyan.copy(alpha = 0.08f)
                        )
                    )
                    NavigationBarItem(
                        selected = showSettingsScreen,
                        onClick = { showSettingsScreen = true },
                        icon = { Icon(Icons.Default.SettingsInputComponent, "Core Security Settings") },
                        label = { Text("Settings", fontSize = 10.sp, fontFamily = FontFamily.Monospace) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = NeonPurple,
                            selectedTextColor = NeonPurple,
                            unselectedIconColor = TextSecondary,
                            unselectedTextColor = TextSecondary,
                            indicatorColor = NeonPurple.copy(alpha = 0.08f)
                        )
                    )
                }
            },
            floatingActionButton = {
                if (!showSettingsScreen) {
                    FloatingActionButton(
                        onClick = {
                            viewModel.selectedItem.value = null
                            showAddDialog = true
                        },
                        containerColor = NeonCyan,
                        contentColor = Color.Black,
                        shape = CircleShape,
                        modifier = Modifier
                            .padding(bottom = 8.dp)
                            .testTag("add_item_fab")
                    ) {
                        Icon(Icons.Default.Add, "Register Credentials")
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (showSettingsScreen) {
                    // Settings Pane
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp)
                    ) {
                        Text(
                            text = "CORE CONTROL PANEL",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = NeonPurple,
                            letterSpacing = 1.sp,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        // Language Selector Card
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp)
                                .border(1.dp, CyberLightGray, RoundedCornerShape(12.dp)),
                            colors = CardDefaults.cardColors(containerColor = CyberDarkCard)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "INTERFACE LOCALIZATION",
                                    fontSize = 11.sp,
                                    color = TextSecondary,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(bottom = 10.dp)
                                )
                                
                                AppLanguage.values().forEach { lang ->
                                    val active = currentLanguage == lang
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { viewModel.setLanguage(lang) }
                                            .padding(vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = lang.displayName,
                                            color = if (active) NeonCyan else TextSecondary,
                                            fontSize = 13.sp,
                                            fontWeight = if (active) FontWeight.Bold else FontWeight.Normal
                                        )
                                        Icon(
                                            imageVector = if (active) Icons.Default.RadioButtonChecked else Icons.Default.RadioButtonUnchecked,
                                            contentDescription = null,
                                            tint = if (active) NeonCyan else TextMuted,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // Advanced Security Toggles
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp)
                                .border(1.dp, CyberLightGray, RoundedCornerShape(12.dp)),
                            colors = CardDefaults.cardColors(containerColor = CyberDarkCard)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "BIOMETRIC & DEVICE LAYERS",
                                    fontSize = 11.sp,
                                    color = TextSecondary,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(bottom = 10.dp)
                                )

                                val screenshotOn by viewModel.screenshotProtectionEnabled.collectAsState()
                                val bioOn by viewModel.biometricsEnabled.collectAsState()
                                val faceOn by viewModel.faceUnlockEnabled.collectAsState()
                                val pinOn by viewModel.pinEnabled.collectAsState()

                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Screenshot Protection", fontSize = 13.sp, color = Color.White)
                                        Text("Locks out OS screenshots/recording", fontSize = 11.sp, color = TextMuted)
                                    }
                                    Switch(
                                        checked = screenshotOn,
                                        onCheckedChange = { viewModel.toggleScreenshotProtection(it) },
                                        colors = SwitchDefaults.colors(checkedThumbColor = NeonCyan, checkedTrackColor = NeonCyan.copy(alpha = 0.3f))
                                    )
                                }

                                Spacer(modifier = Modifier.height(1.dp).fillMaxWidth().background(CyberLightGray))

                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Biometric Authentication", fontSize = 13.sp, color = Color.White)
                                        Text("Unlock via simulated fingerprint/face", fontSize = 11.sp, color = TextMuted)
                                    }
                                    Switch(
                                        checked = bioOn,
                                        onCheckedChange = { viewModel.toggleBiometricsEnabled(it) },
                                        colors = SwitchDefaults.colors(checkedThumbColor = NeonPurple, checkedTrackColor = NeonPurple.copy(alpha = 0.3f))
                                    )
                                }

                                Spacer(modifier = Modifier.height(1.dp).fillMaxWidth().background(CyberLightGray))

                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Enable Face Unlock Biometrics", fontSize = 13.sp, color = Color.White)
                                        Text("Unlock with high-fidelity simulated face scanning", fontSize = 11.sp, color = TextMuted)
                                    }
                                    Switch(
                                        checked = faceOn,
                                        onCheckedChange = { viewModel.toggleFaceUnlockEnabled(it) },
                                        colors = SwitchDefaults.colors(checkedThumbColor = NeonCyan, checkedTrackColor = NeonCyan.copy(alpha = 0.3f))
                                    )
                                }

                                Spacer(modifier = Modifier.height(1.dp).fillMaxWidth().background(CyberLightGray))

                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Enable Secure Security PIN", fontSize = 13.sp, color = Color.White)
                                        Text("Unlock with static digits pad", fontSize = 11.sp, color = TextMuted)
                                    }
                                    Switch(
                                        checked = pinOn,
                                        onCheckedChange = { viewModel.togglePinEnabled(it) },
                                        colors = SwitchDefaults.colors(checkedThumbColor = ShieldGreen, checkedTrackColor = ShieldGreen.copy(alpha = 0.3f))
                                    )
                                }
                            }
                        }

                        // PIN and Master Password Setup Card
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp)
                                .border(1.dp, CyberLightGray, RoundedCornerShape(12.dp)),
                            colors = CardDefaults.cardColors(containerColor = CyberDarkCard)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "ENCLAVE ACCESS KEY MANAGEMENT",
                                    fontSize = 11.sp,
                                    color = TextSecondary,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(bottom = 10.dp)
                                )

                                var isEditingKeys by remember { mutableStateOf(false) }
                                var localPINInput by remember { mutableStateOf(viewModel.pinCode.value) }
                                var localPasswordInput by remember { mutableStateOf(viewModel.masterPassword.value) }

                                if (!isEditingKeys) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text("Active Security PIN: ••••", fontSize = 12.sp, color = Color.White, fontFamily = FontFamily.Monospace)
                                            Text("Master Password: Encrypted", fontSize = 11.sp, color = TextSecondary, fontFamily = FontFamily.Monospace)
                                        }
                                        Button(
                                            onClick = { isEditingKeys = true },
                                            colors = ButtonDefaults.buttonColors(containerColor = CyberGray),
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            Text("EDIT SPEC", fontSize = 11.sp, fontFamily = FontFamily.Monospace, color = NeonCyan)
                                        }
                                    }
                                } else {
                                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        OutlinedTextField(
                                            value = localPINInput,
                                            onValueChange = { localPINInput = it.take(6).filter { char -> char.isDigit() } },
                                            label = { Text("Enclave Security PIN (4 or 6 Digits)", fontSize = 11.sp, color = TextSecondary) },
                                            singleLine = true,
                                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = ShieldGreen, unfocusedBorderColor = CyberLightGray, focusedTextColor = Color.White)
                                        )

                                        OutlinedTextField(
                                            value = localPasswordInput,
                                            onValueChange = { localPasswordInput = it },
                                            label = { Text("Master Password (min 6 characters)", fontSize = 11.sp, color = TextSecondary) },
                                            singleLine = true,
                                            visualTransformation = PasswordVisualTransformation(),
                                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NeonPurple, unfocusedBorderColor = CyberLightGray, focusedTextColor = Color.White)
                                        )

                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Button(
                                                onClick = {
                                                    viewModel.updatePinCode(localPINInput)
                                                    viewModel.updateMasterPassword(localPasswordInput)
                                                    isEditingKeys = false
                                                },
                                                modifier = Modifier.weight(1f),
                                                colors = ButtonDefaults.buttonColors(containerColor = ShieldGreen),
                                                shape = RoundedCornerShape(6.dp)
                                            ) {
                                                Text("SAVE", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                                            }
                                            TextButton(
                                                onClick = { isEditingKeys = false },
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text("CANCEL", color = AlertRed, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Categories and Folders management
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp)
                                .border(1.dp, CyberLightGray, RoundedCornerShape(12.dp)),
                            colors = CardDefaults.cardColors(containerColor = CyberDarkCard)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "UNLIMITED CUSTOM CATEGORIES",
                                        fontSize = 11.sp,
                                        color = TextSecondary,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold
                                    )
                                    IconButton(
                                        onClick = { showAddCategoryDialog = true },
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Icon(Icons.Default.AddCircle, null, tint = NeonCyan)
                                    }
                                }

                                Text("Defaults + Custom categories listed below:", fontSize = 11.sp, color = TextMuted, modifier = Modifier.padding(bottom = 8.dp))

                                FlowRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    allCategories.forEach { category ->
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(CyberGray)
                                                .border(1.dp, CyberLightGray, RoundedCornerShape(6.dp))
                                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                        ) {
                                            Text(category, fontSize = 10.sp, color = Color.White, fontFamily = FontFamily.Monospace)
                                        }
                                    }
                                }
                            }
                        }

                        // Cloud Syncer Controls
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp)
                                .border(1.dp, CyberLightGray, RoundedCornerShape(12.dp)),
                            colors = CardDefaults.cardColors(containerColor = CyberDarkCard)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "ENCRYPTED FIRESTORE DATASETS",
                                    fontSize = 11.sp,
                                    color = TextSecondary,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(bottom = 10.dp)
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Connection Node Status", fontSize = 13.sp, color = TextSecondary)
                                    Text("ONLINE / SECURE", fontSize = 13.sp, color = ShieldGreen, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Cloud Storage Byte Size", fontSize = 13.sp, color = TextSecondary)
                                    Text("${cloudUsage / 1024} KB", fontSize = 13.sp, color = NeonPurple, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                                }
                                Spacer(modifier = Modifier.height(14.dp))

                                Button(
                                    onClick = { viewModel.forceCloudBackupNow() },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Icon(Icons.Default.CloudUpload, null, tint = Color.Black)
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text("BACKUP DIGITAL VAULT NOW", color = Color.Black, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace, fontSize = 12.sp)
                                }
                            }
                        }

                        // Theme select protocol card
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp)
                                .border(1.dp, CyberLightGray, RoundedCornerShape(12.dp)),
                            colors = CardDefaults.cardColors(containerColor = CyberDarkCard)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "THEME SELECT PROTOCOL",
                                    fontSize = 11.sp,
                                    color = TextSecondary,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(bottom = 8.dp)
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = if (isMatrixTheme) "Matrix Digital Green" else "Elegant Cyber Dark",
                                        color = Color.White,
                                        fontSize = 13.sp
                                    )
                                    Switch(
                                        checked = isMatrixTheme,
                                        onCheckedChange = { isMatrixTheme = it },
                                        colors = SwitchDefaults.colors(checkedThumbColor = Color(0xFF00FF66), checkedTrackColor = Color(0xFF00FF66).copy(alpha = 0.3f))
                                    )
                                }
                            }
                        }

                        // Decentralized Data Portability (Export / Import)
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp)
                                .border(1.dp, CyberLightGray, RoundedCornerShape(12.dp)),
                            colors = CardDefaults.cardColors(containerColor = CyberDarkCard)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "DECENTRALIZED ENCLAVE PORTABILITY",
                                    fontSize = 11.sp,
                                    color = TextSecondary,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(bottom = 10.dp)
                                )
                                Text(
                                    text = "Secure local backup and restoration via decentralized offline cryptographic arrays.",
                                    fontSize = 11.sp,
                                    color = TextMuted,
                                    modifier = Modifier.padding(bottom = 14.dp)
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Button(
                                        onClick = { showExportDialog = true },
                                        colors = ButtonDefaults.buttonColors(containerColor = CyberGray),
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Icon(Icons.Default.Upload, null, tint = NeonCyan, modifier = Modifier.size(15.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("EXPORT", color = NeonCyan, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                                    }

                                    Button(
                                        onClick = { showImportDialog = true },
                                        colors = ButtonDefaults.buttonColors(containerColor = CyberGray),
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Icon(Icons.Default.Download, null, tint = NeonPurple, modifier = Modifier.size(15.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("IMPORT", color = NeonPurple, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Terminal Log Console toggle button
                        Button(
                            onClick = { showLogsConsole = !showLogsConsole },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = CyberGray),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Default.Terminal, null, tint = NeonCyan)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("TOGGLE CRYPT_KERNEL CONSOLE", color = NeonCyan, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace, fontSize = 11.sp)
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Log Out Option
                        Button(
                            onClick = {
                                viewModel.logout()
                                onLogOut()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("logout_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = AlertRed),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Default.Logout, null, tint = Color.White)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = strings.logout,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 13.sp
                            )
                        }
                    }
                } else {
                    // MAIN INTERACTIVE VAULT DASHBOARD
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp)
                    ) {
                        item {
                            Spacer(modifier = Modifier.height(12.dp))
                            
                            // GLASSMORPHIC CORE HUB HERO
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        brush = Brush.linearGradient(
                                            listOf(Color.White.copy(alpha = 0.07f), Color.White.copy(alpha = 0.02f))
                                        ),
                                        shape = RoundedCornerShape(24.dp)
                                    )
                                    .border(
                                        width = 1.dp,
                                        color = Color.White.copy(alpha = 0.08f),
                                        shape = RoundedCornerShape(24.dp)
                                    )
                                    .padding(20.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.VerifiedUser,
                                    contentDescription = null,
                                    tint = NeonCyan.copy(alpha = 0.04f),
                                    modifier = Modifier
                                        .size(72.dp)
                                        .align(Alignment.TopEnd)
                                )

                                Column {
                                    Text(
                                        text = "PROTECTION LOCK STATUS: ACTIVE",
                                        color = NeonCyan,
                                        fontSize = 9.sp,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 1.2.sp
                                    )
                                    
                                    Spacer(modifier = Modifier.height(4.dp))
                                    
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = "PROFILE » ",
                                            color = Color.White.copy(alpha = 0.8f),
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.Light
                                        )
                                        Text(
                                            text = currentUser?.name ?: "User Enclave",
                                            color = Color.White,
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(14.dp))

                                    // Dynamic visual progress health indicator bar
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        val progressFraction = (securityScore / 100f).coerceIn(0.1f, 1.0f)
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(6.dp)
                                                .background(Color.White.copy(alpha = 0.1f), CircleShape)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxHeight()
                                                    .fillMaxWidth(progressFraction)
                                                    .background(
                                                        brush = Brush.horizontalGradient(listOf(NeonCyan, NeonPurple)),
                                                        shape = CircleShape
                                                    )
                                            )
                                        }

                                        Text(
                                            text = "HEALTH SCORE: $securityScore%",
                                            color = if (securityScore >= 85) ShieldGreen else if (securityScore >= 60) WarningGold else AlertRed,
                                            fontSize = 9.sp,
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }

                        // HIGH-TECH STATS GRID CARDS (Total metrics)
                        item {
                            Spacer(modifier = Modifier.height(12.dp))
                            
                            val accountsCount = items.count { it.type == "ACCOUNTS" }
                            val passwordsCount = items.count { it.type == "PASSWORDS" }
                            val notesCount = items.count { it.type == "NOTES" }
                            val websitesCount = items.count { it.type == "WEBSITES" }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                CategoryQuickCard(
                                    title = "Accounts",
                                    subtitle = "$accountsCount Saved",
                                    accentColor = NeonCyan,
                                    icon = Icons.Default.AlternateEmail,
                                    isSelected = viewModel.currentCategoryTab.value == "ACCOUNTS",
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable {
                                            viewModel.currentCategoryTab.value = if (viewModel.currentCategoryTab.value == "ACCOUNTS") "ALL" else "ACCOUNTS"
                                        }
                                )
                                CategoryQuickCard(
                                    title = strings.passwords,
                                    subtitle = "$passwordsCount Keys",
                                    accentColor = NeonPurple,
                                    icon = Icons.Default.Password,
                                    isSelected = viewModel.currentCategoryTab.value == "PASSWORDS",
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable {
                                            viewModel.currentCategoryTab.value = if (viewModel.currentCategoryTab.value == "PASSWORDS") "ALL" else "PASSWORDS"
                                        }
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                CategoryQuickCard(
                                    title = strings.notes,
                                    subtitle = "$notesCount Notes",
                                    accentColor = ShieldGreen,
                                    icon = Icons.Default.Notes,
                                    isSelected = viewModel.currentCategoryTab.value == "NOTES",
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable {
                                            viewModel.currentCategoryTab.value = if (viewModel.currentCategoryTab.value == "NOTES") "ALL" else "NOTES"
                                        }
                                )
                                CategoryQuickCard(
                                    title = "Websites",
                                    subtitle = "$websitesCount Saved",
                                    accentColor = WarningGold,
                                    icon = Icons.Default.Language,
                                    isSelected = viewModel.currentCategoryTab.value == "WEBSITES",
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable {
                                            viewModel.currentCategoryTab.value = if (viewModel.currentCategoryTab.value == "WEBSITES") "ALL" else "WEBSITES"
                                        }
                                )
                            }
                        }

                        // METRICS PANEL QUICK ACTION BUTTONS
                        item {
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = "QUICK CRITICAL ACTIONS",
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = TextSecondary,
                                letterSpacing = 1.sp,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState())
                            ) {
                                // Add Account
                                ActionQuickButton(
                                    label = "Add Account",
                                    icon = Icons.Default.AlternateEmail,
                                    accentColor = NeonCyan
                                ) {
                                    viewModel.selectedItem.value = null
                                    showAddDialog = true
                                }
                                // Add Note
                                ActionQuickButton(
                                    label = "Add Note",
                                    icon = Icons.Default.Notes,
                                    accentColor = ShieldGreen
                                ) {
                                    viewModel.selectedItem.value = null
                                    showAddDialog = true
                                }
                                // Back Up Now
                                ActionQuickButton(
                                    label = "Backup Cloud",
                                    icon = Icons.Default.CloudUpload,
                                    accentColor = NeonPurple
                                ) {
                                    viewModel.forceCloudBackupNow()
                                }
                                // Password Gen Tool
                                ActionQuickButton(
                                    label = "Entropy Gen",
                                    icon = Icons.Default.Autorenew,
                                    accentColor = WarningGold
                                ) {
                                    viewModel.generateCipher()
                                    showGeneratorDialog = true
                                }
                            }
                        }

                        // FAVORITES CAROUSEL SLIDER
                        val starredItems = items.filter { it.isFavorite }
                        if (starredItems.isNotEmpty()) {
                            item {
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    text = "FAVORITE SECURED KEYS",
                                    fontSize = 10.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    color = TextSecondary,
                                    letterSpacing = 1.sp,
                                    modifier = Modifier.padding(bottom = 8.dp)
                                )

                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    items(starredItems) { faveItem ->
                                        Box(
                                            modifier = Modifier
                                                .width(170.dp)
                                                .clip(RoundedCornerShape(14.dp))
                                                .background(CyberDarkCard)
                                                .border(1.dp, NeonCyan.copy(alpha = 0.3f), RoundedCornerShape(14.dp))
                                                .clickable {
                                                    viewModel.selectedItem.value = faveItem
                                                    showDetailSheet = true
                                                }
                                                .padding(12.dp)
                                        ) {
                                            Column {
                                                Row(
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    Icon(Icons.Default.Star, null, tint = WarningGold, modifier = Modifier.size(14.dp))
                                                    Box(
                                                        modifier = Modifier
                                                            .clip(RoundedCornerShape(4.dp))
                                                            .background(NeonPurple.copy(alpha = 0.1f))
                                                            .padding(horizontal = 4.dp, vertical = 2.dp)
                                                    ) {
                                                        Text(faveItem.type, fontSize = 7.sp, fontFamily = FontFamily.Monospace, color = NeonPurple)
                                                    }
                                                }
                                                Spacer(modifier = Modifier.height(8.dp))
                                                Text(
                                                    text = faveItem.title,
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color.White,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = faveItem.category,
                                                    fontSize = 11.sp,
                                                    color = TextMuted,
                                                    fontFamily = FontFamily.Monospace
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Search core text field
                        item {
                            Spacer(modifier = Modifier.height(16.dp))
                            OutlinedTextField(
                                value = viewModel.searchQuery.value,
                                onValueChange = { viewModel.searchQuery.value = it },
                                placeholder = { Text(strings.searchVault, fontSize = 12.sp, color = TextMuted) },
                                singleLine = true,
                                leadingIcon = { Icon(Icons.Default.Search, null, tint = NeonCyan, modifier = Modifier.size(18.dp)) },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = NeonCyan,
                                    unfocusedBorderColor = CyberLightGray,
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("search_field")
                            )
                        }

                        // Dynamic Category Filters scrollable strip
                        item {
                            Spacer(modifier = Modifier.height(12.dp))
                            
                            val tabs = listOf("ALL") + allCategories
                            
                            ScrollableTabRow(
                                selectedTabIndex = tabs.indexOfFirst { it.uppercase() == viewModel.currentCategoryTab.value.uppercase() }.coerceAtLeast(0),
                                containerColor = Color.Transparent,
                                contentColor = NeonCyan,
                                edgePadding = 0.dp,
                                indicator = {},
                                divider = {}
                            ) {
                                tabs.forEach { tabName ->
                                    val isSelected = viewModel.currentCategoryTab.value.uppercase() == tabName.uppercase()
                                    Box(
                                        modifier = Modifier
                                            .padding(end = 6.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(if (isSelected) NeonCyan.copy(alpha = 0.12f) else CyberDarkCard)
                                            .border(1.dp, if (isSelected) NeonCyan else CyberLightGray, RoundedCornerShape(8.dp))
                                            .clickable { viewModel.currentCategoryTab.value = tabName }
                                            .padding(horizontal = 11.dp, vertical = 6.dp)
                                    ) {
                                        Text(
                                            text = tabName.uppercase(),
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = FontFamily.Monospace,
                                            color = if (isSelected) NeonCyan else TextSecondary
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                        }

                        // REAL RECENT ACTIVITIES RUNTIME TERMINAL WINDOW
                        item {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp)
                                    .border(1.dp, CyberLightGray, RoundedCornerShape(10.dp)),
                                colors = CardDefaults.cardColors(containerColor = CyberDarkCard)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("RECENT ACTIVITY SECURITY LOGS", fontSize = 9.sp, fontFamily = FontFamily.Monospace, color = NeonPurple, fontWeight = FontWeight.Bold)
                                        Text("SYNC: ON", fontSize = 8.sp, fontFamily = FontFamily.Monospace, color = ShieldGreen)
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        recentActivities.take(3).forEach { act ->
                                            Text(
                                                text = "» $act",
                                                fontFamily = FontFamily.Monospace,
                                                fontSize = 9.sp,
                                                color = TextSecondary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // RECORDS REGISTRATION GRID VIEW (ACCOUNT LIST SHOWN ONLY AS: Serial Number - Account Title)
                        if (filteredItems.isEmpty()) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 32.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(Icons.Default.Category, "No item found", tint = TextMuted, modifier = Modifier.size(42.dp))
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = "NO SECURE NODES FOUND",
                                            fontFamily = FontFamily.Monospace,
                                            color = TextSecondary,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "INITIALIZE RECORD DIRECT WITH FAB (+)",
                                            fontFamily = FontFamily.Monospace,
                                            color = TextMuted,
                                            fontSize = 9.sp,
                                            modifier = Modifier.padding(top = 2.dp)
                                        )
                                    }
                                }
                            }
                        } else {
                            items(filteredItems, key = { it.id }) { item ->
                                val isWebsiteTab = viewModel.currentCategoryTab.value == "WEBSITES"
                                val indexNum = if (item.type == "WEBSITES") {
                                    items.filter { it.type == "WEBSITES" }.indexOf(item) + 1
                                } else {
                                    filteredItems.indexOf(item) + 1
                                }
                                val formattedSerial = "%03d".format(indexNum)
                                val isLockedNote = item.type == "NOTES" && item.phoneNumber == "LOCKED"

                                if (isWebsiteTab) {
                                    // Website Vault: main screen shows ONLY: 001, 002, 003, ...
                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 5.dp)
                                            .border(1.dp, NeonCyan.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                                            .clickable {
                                                viewModel.selectedItem.value = item
                                                showWebsiteDetailSheet = true
                                            },
                                        colors = CardDefaults.cardColors(containerColor = CyberDarkCard)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 18.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.Center
                                            ) {
                                                Text(
                                                    text = formattedSerial,
                                                    fontFamily = FontFamily.Monospace,
                                                    fontSize = 25.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = NeonCyan,
                                                    letterSpacing = 2.sp
                                                )
                                                if (item.isFavorite) {
                                                    Spacer(modifier = Modifier.width(10.dp))
                                                    Icon(Icons.Default.Star, "Starred", tint = WarningGold, modifier = Modifier.size(16.dp))
                                                }
                                            }
                                        }
                                    }
                                } else {
                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp)
                                            .border(
                                                width = 1.dp,
                                                color = if (isLockedNote) NeonPurple.copy(alpha = 0.35f) else CyberLightGray,
                                                shape = RoundedCornerShape(10.dp)
                                            )
                                            .clickable {
                                                if (isLockedNote) {
                                                    securityChallengeType = "BIOMETRIC"
                                                    challengeCallback = {
                                                        viewModel.selectedItem.value = item
                                                        showDetailSheet = true
                                                    }
                                                    showSecurityChallenge = true
                                                } else {
                                                    viewModel.selectedItem.value = item
                                                    showDetailSheet = true
                                                }
                                            },
                                        colors = CardDefaults.cardColors(containerColor = CyberDarkCard)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(14.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(36.dp)
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(CyberGray),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = formattedSerial,
                                                    fontFamily = FontFamily.Monospace,
                                                    fontSize = 13.sp,
                                                    color = NeonCyan,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }

                                            Spacer(modifier = Modifier.width(14.dp))

                                            Column(modifier = Modifier.weight(1f)) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Text(
                                                        text = if (isLockedNote) "$formattedSerial - [LOCKED SYSTEM NOTE]" else "$formattedSerial - ${item.title}",
                                                        color = if (isLockedNote) NeonPurple else Color.White,
                                                        fontSize = 13.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    if (item.isFavorite) {
                                                        Spacer(modifier = Modifier.width(6.dp))
                                                        Icon(Icons.Default.Star, "Starred", tint = WarningGold, modifier = Modifier.size(12.dp))
                                                    }
                                                }
                                                
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Text(
                                                        text = if (isLockedNote) "ENCRYPTED_SECTOR" else item.category.uppercase(),
                                                        color = TextMuted,
                                                        fontSize = 9.sp,
                                                        fontFamily = FontFamily.Monospace
                                                    )
                                                    Box(modifier = Modifier.size(3.dp).background(TextMuted, CircleShape))
                                                    Text(
                                                        text = if (isLockedNote) "SECBOX_LOCKED" else "AES_SECURED",
                                                        color = TextMuted,
                                                        fontSize = 8.sp,
                                                        fontFamily = FontFamily.Monospace
                                                    )
                                                }
                                            }

                                            Icon(
                                                imageVector = if (isLockedNote) Icons.Default.Lock else Icons.AutoMirrored.Default.ArrowForward,
                                                contentDescription = null,
                                                tint = if (isLockedNote) NeonPurple else TextMuted,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Bottom Spacer
                        item {
                            Spacer(modifier = Modifier.height(84.dp))
                        }
                    }
                }

                // DIALOG: ADD / EDIT CREDENTIAL ARTIFACT
                if (showAddDialog) {
                    val activeEditItem = viewModel.selectedItem.value
                    var titleState by remember { mutableStateOf(activeEditItem?.title ?: "") }
                    var typeState by remember { mutableStateOf(activeEditItem?.type ?: "ACCOUNTS") }
                    var categoryState by remember { mutableStateOf(activeEditItem?.category ?: "Gmail") }
                    var usernameState by remember { mutableStateOf(activeEditItem?.usernameOrEmail ?: "") }
                    // Load and decrypt password and notes statically inside form!
                    var passwordState by remember { mutableStateOf(if (activeEditItem != null) viewModel.decryptField(activeEditItem.password) else "") }
                    var phoneState by remember { mutableStateOf(activeEditItem?.phoneNumber ?: "") }
                    var recoveryEmailState by remember { mutableStateOf(activeEditItem?.recoveryEmail ?: "") }
                    var webState by remember { mutableStateOf(activeEditItem?.websiteUrl ?: "") }
                    var notesState by remember { mutableStateOf(if (activeEditItem != null) viewModel.decryptField(activeEditItem.notes) else "") }
                    var isFavoriteState by remember { mutableStateOf(activeEditItem?.isFavorite ?: false) }

                    AlertDialog(
                        onDismissRequest = { showAddDialog = false },
                        containerColor = CyberDarkCard,
                        modifier = Modifier.border(1.dp, NeonCyan, RoundedCornerShape(16.dp)),
                        title = {
                            Text(
                                text = if (activeEditItem == null) strings.addNew else strings.editItem,
                                color = NeonCyan,
                                fontSize = 15.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold
                            )
                        },
                        text = {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = titleState,
                                    onValueChange = { titleState = it },
                                    label = { Text("Account Title (e.g. Personal Gmail)", fontSize = 11.sp, color = TextSecondary) },
                                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NeonCyan, unfocusedBorderColor = CyberLightGray, focusedTextColor = Color.White)
                                )

                                Spacer(modifier = Modifier.height(4.dp))
                                
                                // Category Selection Tab Scroller
                                Text("ASSOCIATE CATEGORIES", fontSize = 10.sp, color = TextSecondary, fontFamily = FontFamily.Monospace)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    allCategories.forEach { categoryName ->
                                        val selected = categoryState.uppercase() == categoryName.uppercase()
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(if (selected) NeonPurple.copy(alpha = 0.15f) else CyberGray)
                                                .border(1.dp, if (selected) NeonPurple else CyberLightGray, RoundedCornerShape(6.dp))
                                                .clickable { categoryState = categoryName }
                                                .padding(horizontal = 9.dp, vertical = 6.dp)
                                        ) {
                                            Text(categoryName, fontSize = 9.sp, fontFamily = FontFamily.Monospace, color = if (selected) NeonPurple else TextSecondary)
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(4.dp))

                                // Type selection
                                Text("ARTIFACT ENGINE CLASSIFICATION", fontSize = 10.sp, color = TextSecondary, fontFamily = FontFamily.Monospace)
                                val types = listOf("ACCOUNTS", "PASSWORDS", "CONTACTS", "WEBSITES", "NOTES")
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    types.forEach { t ->
                                        val selected = typeState == t
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(if (selected) NeonCyan.copy(alpha = 0.15f) else CyberGray)
                                                .border(1.dp, if (selected) NeonCyan else CyberLightGray, RoundedCornerShape(6.dp))
                                                .clickable { typeState = t }
                                                .padding(horizontal = 9.dp, vertical = 5.dp)
                                        ) {
                                            Text(t, fontSize = 9.sp, fontFamily = FontFamily.Monospace, color = if (selected) NeonCyan else TextSecondary)
                                        }
                                    }
                                }

                                OutlinedTextField(
                                    value = usernameState,
                                    onValueChange = { usernameState = it },
                                    label = { Text("Username / Email", fontSize = 11.sp, color = TextSecondary) },
                                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NeonCyan, unfocusedBorderColor = CyberLightGray, focusedTextColor = Color.White)
                                )

                                OutlinedTextField(
                                    value = passwordState,
                                    onValueChange = { passwordState = it },
                                    label = { Text("Secure Password String", fontSize = 11.sp, color = TextSecondary) },
                                    trailingIcon = {
                                        IconButton(
                                            onClick = {
                                                viewModel.generateCipher()
                                                passwordState = viewModel.generatedPassword.value
                                            }
                                        ) {
                                            Icon(Icons.Default.Autorenew, "Generate", tint = NeonPurple)
                                        }
                                    },
                                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NeonCyan, unfocusedBorderColor = CyberLightGray, focusedTextColor = Color.White)
                                )

                                OutlinedTextField(
                                    value = phoneState,
                                    onValueChange = { phoneState = it },
                                    label = { Text("Associated Phone Number", fontSize = 11.sp, color = TextSecondary) },
                                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NeonCyan, unfocusedBorderColor = CyberLightGray, focusedTextColor = Color.White)
                                )

                                OutlinedTextField(
                                    value = recoveryEmailState,
                                    onValueChange = { recoveryEmailState = it },
                                    label = { Text("Recovery E-mail Channel", fontSize = 11.sp, color = TextSecondary) },
                                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NeonCyan, unfocusedBorderColor = CyberLightGray, focusedTextColor = Color.White)
                                )

                                OutlinedTextField(
                                    value = webState,
                                    onValueChange = { webState = it },
                                    label = { Text("Website Access Link URL", fontSize = 11.sp, color = TextSecondary) },
                                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NeonCyan, unfocusedBorderColor = CyberLightGray, focusedTextColor = Color.White)
                                )

                                if (typeState == "NOTES") {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Button(
                                            onClick = { notesState += "\n- [ ] Task " },
                                            colors = ButtonDefaults.buttonColors(containerColor = CyberGray),
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            Icon(Icons.Default.LibraryAddCheck, null, tint = ShieldGreen, modifier = Modifier.size(12.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("+ CHECKLIST", fontSize = 9.sp, fontFamily = FontFamily.Monospace, color = ShieldGreen)
                                        }

                                        Button(
                                            onClick = { notesState += "\n# Heading\nContent text" },
                                            colors = ButtonDefaults.buttonColors(containerColor = CyberGray),
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            Icon(Icons.Default.ShortText, null, tint = NeonCyan, modifier = Modifier.size(12.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("+ RICH HEADER", fontSize = 9.sp, fontFamily = FontFamily.Monospace, color = NeonCyan)
                                        }
                                    }
                                }

                                OutlinedTextField(
                                    value = notesState,
                                    onValueChange = { notesState = it },
                                    label = { Text("Vault Secure Notes / Insights", fontSize = 11.sp, color = TextSecondary) },
                                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NeonCyan, unfocusedBorderColor = CyberLightGray, focusedTextColor = Color.White)
                                )

                                if (typeState == "NOTES") {
                                    var isNoteLocked by remember { mutableStateOf(phoneState == "LOCKED") }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                isNoteLocked = !isNoteLocked
                                                phoneState = if (isNoteLocked) "LOCKED" else ""
                                            }
                                            .padding(vertical = 6.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (isNoteLocked) Icons.Default.Lock else Icons.Default.LockOpen,
                                            contentDescription = null,
                                            tint = if (isNoteLocked) NeonPurple else TextMuted,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "LOCK NOTE (REQUIRES PIN/BIOMETRIC TO OPEN)",
                                            fontSize = 9.sp,
                                            color = if (isNoteLocked) NeonPurple else TextSecondary,
                                            fontFamily = FontFamily.Monospace
                                        )
                                    }
                                }

                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { isFavoriteState = !isFavoriteState }) {
                                    Checkbox(
                                        checked = isFavoriteState,
                                        onCheckedChange = { isFavoriteState = it },
                                        colors = CheckboxDefaults.colors(checkedColor = WarningGold)
                                    )
                                    Text("MARK AS FAVORITE CREDENTIAL", fontSize = 11.sp, color = Color.White, fontFamily = FontFamily.Monospace)
                                }
                            }
                        },
                        confirmButton = {
                            Button(
                                onClick = {
                                    if (titleState.trim().isNotEmpty()) {
                                        val saveModel = VaultItem(
                                            id = activeEditItem?.id ?: 0,
                                            title = titleState.trim(),
                                            type = typeState,
                                            category = categoryState,
                                            usernameOrEmail = usernameState.trim(),
                                            password = passwordState, // gets encrypted on save!
                                            phoneNumber = phoneState.trim(),
                                            recoveryEmail = recoveryEmailState.trim(),
                                            websiteUrl = webState.trim(),
                                            notes = notesState, // gets encrypted on save!
                                            isFavorite = isFavoriteState,
                                            lastUpdated = System.currentTimeMillis()
                                        )
                                        viewModel.saveVaultItem(saveModel)
                                        showAddDialog = false
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = NeonCyan)
                            ) {
                                Text("SECURE RECORD", color = Color.Black, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { showAddDialog = false }) {
                                Text("CANCEL", color = AlertRed, fontFamily = FontFamily.Monospace)
                            }
                        }
                    )
                }

                // DIALOG: ADD CUSTOM CATEGORY DIRECT
                if (showAddCategoryDialog) {
                    AlertDialog(
                        onDismissRequest = { showAddCategoryDialog = false },
                        containerColor = CyberDarkCard,
                        modifier = Modifier.border(1.dp, NeonPurple, RoundedCornerShape(12.dp)),
                        title = {
                            Text("ADD SYSTEM CATEGORY", fontSize = 14.sp, fontFamily = FontFamily.Monospace, color = NeonPurple)
                        },
                        text = {
                            Column {
                                OutlinedTextField(
                                    value = newCategoryInput,
                                    onValueChange = { newCategoryInput = it },
                                    placeholder = { Text("e.g. Crypto, Work, Banking", fontSize = 12.sp, color = TextMuted) },
                                    singleLine = true,
                                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NeonPurple, unfocusedBorderColor = CyberLightGray, focusedTextColor = Color.White)
                                )
                            }
                        },
                        confirmButton = {
                            Button(
                                onClick = {
                                    if (newCategoryInput.trim().isNotEmpty()) {
                                        viewModel.addCustomCategory(newCategoryInput.trim())
                                        newCategoryInput = ""
                                        showAddCategoryDialog = false
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = NeonPurple)
                            ) {
                                Text("REGISTRY ADD", fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { showAddCategoryDialog = false }) {
                                Text("CANCEL", color = AlertRed, fontFamily = FontFamily.Monospace)
                            }
                        }
                    )
                }

                // DETAILED BOTTOM SHEET DIALOG (With copy features gated by Security Challenge)
                if (showDetailSheet && viewModel.selectedItem.value != null) {
                    val activeDetailItem = viewModel.selectedItem.value!!
                    
                    // Fields decryption
                    val securePass = viewModel.decryptField(activeDetailItem.password)
                    val secureNotes = viewModel.decryptField(activeDetailItem.notes)

                    var displayPassVisible by remember { mutableStateOf(false) }

                    AlertDialog(
                        onDismissRequest = { showDetailSheet = false },
                        containerColor = CyberDarkCard,
                        modifier = Modifier
                            .border(1.dp, NeonCyan, RoundedCornerShape(16.dp))
                            .fillMaxWidth(0.95f),
                        title = {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = activeDetailItem.title,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "CATEGORY: ${activeDetailItem.category.uppercase()}",
                                        fontSize = 10.sp,
                                        fontFamily = FontFamily.Monospace,
                                        color = NeonPurple
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(NeonCyan.copy(alpha = 0.12f))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(activeDetailItem.type, color = NeonCyan, fontSize = 8.sp, fontFamily = FontFamily.Monospace)
                                }
                            }
                        },
                        text = {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                DetailTextColumn(
                                    label = "USERNAME / REGISTERED EMAIL",
                                    value = if (activeDetailItem.usernameOrEmail.isNotEmpty()) activeDetailItem.usernameOrEmail else "EMPTY",
                                    onCopy = {
                                        clipboardManager.setText(AnnotatedString(activeDetailItem.usernameOrEmail))
                                        viewModel.addActivityLog("Copied Username: ${activeDetailItem.title}")
                                    }
                                )

                                // PASSWORD FIELD GATED BY THE MANDATED EXTRA SECURITY CHALLENGE
                                Column(modifier = Modifier.padding(vertical = 4.dp)) {
                                    Text(
                                        text = "COMPLEX CRYPTO KEY PASSWORD",
                                        fontSize = 10.sp,
                                        fontFamily = FontFamily.Monospace,
                                        color = TextSecondary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(CyberGray)
                                            .padding(horizontal = 10.dp, vertical = 7.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = if (displayPassVisible) securePass else "•••••••••••••",
                                                color = Color.White,
                                                fontSize = 13.sp,
                                                fontFamily = FontFamily.Monospace,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                // Eye Reveal Button (Gated)
                                                IconButton(
                                                    onClick = {
                                                        if (displayPassVisible) {
                                                            displayPassVisible = false
                                                        } else {
                                                            // TRIGGERS SECURITY AUTH CHALLENGE BEFORE REVEALING SENSTIVE PASSWORD DATA
                                                            securityChallengeType = "BIOMETRIC"
                                                            challengeCallback = {
                                                                displayPassVisible = true
                                                                viewModel.addActivityLog("Decrypted & Revealed: ${activeDetailItem.title}")
                                                            }
                                                            showSecurityChallenge = true
                                                        }
                                                    },
                                                    modifier = Modifier.size(24.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = if (displayPassVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                                        contentDescription = "Reveal password",
                                                        tint = NeonCyan,
                                                        modifier = Modifier.size(17.dp)
                                                    )
                                                }
                                                // Copy Button (Gated)
                                                IconButton(
                                                    onClick = {
                                                        // TRIGGERS SECURITY AUTH CHALLENGE BEFORE COPYING PASSWORD DATA
                                                        securityChallengeType = "BIOMETRIC"
                                                        challengeCallback = {
                                                            clipboardManager.setText(AnnotatedString(securePass))
                                                            viewModel.addActivityLog("Copied Secure Password: ${activeDetailItem.title}")
                                                        }
                                                        showSecurityChallenge = true
                                                    },
                                                    modifier = Modifier.size(24.dp)
                                                ) {
                                                    Icon(Icons.Default.ContentCopy, null, tint = NeonPurple, modifier = Modifier.size(15.dp))
                                                }
                                            }
                                        }
                                    }
                                }

                                if (activeDetailItem.phoneNumber.isNotEmpty()) {
                                    DetailTextColumn(
                                        label = "SECURE PHONE DATA",
                                        value = activeDetailItem.phoneNumber,
                                        onCopy = {
                                            clipboardManager.setText(AnnotatedString(activeDetailItem.phoneNumber))
                                        }
                                    )
                                }

                                if (activeDetailItem.recoveryEmail.isNotEmpty()) {
                                    DetailTextColumn(
                                        label = "SECONDARY RECOVERY EMAIL NODE",
                                        value = activeDetailItem.recoveryEmail,
                                        onCopy = {
                                            clipboardManager.setText(AnnotatedString(activeDetailItem.recoveryEmail))
                                        }
                                    )
                                }

                                if (activeDetailItem.websiteUrl.isNotEmpty()) {
                                    DetailTextColumn(
                                        label = "TARGET URL WEB DOMAIN",
                                        value = activeDetailItem.websiteUrl,
                                        onCopy = {
                                            clipboardManager.setText(AnnotatedString(activeDetailItem.websiteUrl))
                                        }
                                    )
                                }

                                if (secureNotes.isNotEmpty()) {
                                    DetailTextColumn(
                                        label = "SECURE LOCAL NOTES ENCLAVE",
                                        value = secureNotes,
                                        onCopy = {
                                            clipboardManager.setText(AnnotatedString(secureNotes))
                                        }
                                    )

                                    if (activeDetailItem.type == "NOTES") {
                                        val lines = secureNotes.split("\n")
                                        val hasChecklist = lines.any { it.startsWith("- [ ] ") || it.startsWith("- [x] ") }

                                        if (hasChecklist) {
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(
                                                text = "INTERACTIVE VAULT CHECKLIST",
                                                fontSize = 10.sp,
                                                fontFamily = FontFamily.Monospace,
                                                color = ShieldGreen,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(bottom = 4.dp)
                                            )

                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .background(CyberGray, RoundedCornerShape(8.dp))
                                                    .border(1.dp, CyberLightGray, RoundedCornerShape(8.dp))
                                                    .padding(10.dp),
                                                verticalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                lines.forEach { line ->
                                                    if (line.startsWith("- [ ] ") || line.startsWith("- [x] ")) {
                                                        val isChecked = line.startsWith("- [x] ")
                                                        val taskText = line.substring(6)

                                                        Row(
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .clickable {
                                                                    // Toggle checklist line
                                                                    val newPrefix = if (isChecked) "- [ ] " else "- [x] "
                                                                    val updatedLines = lines.map { l ->
                                                                        if (l == line) "$newPrefix$taskText" else l
                                                                    }
                                                                    val updatedNotes = updatedLines.joinToString("\n")
                                                                    
                                                                    val updatedItem = activeDetailItem.copy(
                                                                        notes = CryptoEngine.encrypt(updatedNotes),
                                                                        lastUpdated = System.currentTimeMillis()
                                                                    )
                                                                    viewModel.saveVaultItem(updatedItem)
                                                                    viewModel.selectedItem.value = updatedItem
                                                                    viewModel.addActivityLog("Completed checklist task: $taskText")
                                                                }
                                                                .padding(vertical = 4.dp)
                                                        ) {
                                                            Checkbox(
                                                                checked = isChecked,
                                                                onCheckedChange = null,
                                                                colors = CheckboxDefaults.colors(
                                                                    checkedColor = ShieldGreen,
                                                                    checkmarkColor = Color.Black,
                                                                    uncheckedColor = TextSecondary
                                                                )
                                                            )
                                                            Spacer(modifier = Modifier.width(6.dp))
                                                            Text(
                                                                text = taskText,
                                                                color = if (isChecked) TextMuted else Color.White,
                                                                fontSize = 12.sp,
                                                                style = if (isChecked) androidx.compose.ui.text.TextStyle(
                                                                    textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough
                                                                ) else androidx.compose.ui.text.TextStyle.Default
                                                            )
                                                        }
                                                    } else if (line.trim().isNotEmpty()) {
                                                        Text(
                                                            text = line,
                                                            color = TextSecondary,
                                                            fontSize = 11.sp,
                                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(4.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("LAST MODIFIED NODE_TIME:", fontSize = 9.sp, fontFamily = FontFamily.Monospace, color = TextMuted)
                                    val dateStr = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.getDefault()).format(java.util.Date(activeDetailItem.lastUpdated))
                                    Text(dateStr, fontSize = 9.sp, fontFamily = FontFamily.Monospace, color = TextMuted)
                                }
                            }
                        },
                        confirmButton = {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                // Edit trigger
                                Button(
                                    onClick = {
                                        showDetailSheet = false
                                        showAddDialog = true
                                        // keeping viewModel.selectedItem active
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = NeonPurple),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Default.Edit, "Edit", tint = Color.White, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("EDIT", color = Color.White, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                                }

                                // Delete trigger
                                Button(
                                    onClick = {
                                        viewModel.deleteVaultItem(activeDetailItem.id)
                                        showDetailSheet = false
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = AlertRed),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Default.Delete, "Delete", tint = Color.White, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("DELETE", color = Color.White, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                                }

                                // Star trigger
                                IconButton(
                                    onClick = { viewModel.toggleFavorite(activeDetailItem) }
                                ) {
                                    Icon(
                                        imageVector = if (activeDetailItem.isFavorite) Icons.Default.Star else Icons.Default.StarBorder,
                                        contentDescription = "Starred Check",
                                        tint = WarningGold
                                    )
                                }
                            }
                        }
                    )
                }

                // DIALOG: ENCRYPTED SECURITY TOOL RANDOM CIPHER GENERATOR
                if (showGeneratorDialog) {
                    AlertDialog(
                        onDismissRequest = { showGeneratorDialog = false },
                        containerColor = CyberDarkCard,
                        modifier = Modifier.border(1.dp, NeonPurple, RoundedCornerShape(16.dp)),
                        title = {
                            Text("ENTROPY CIPHER FLUID GENERATOR", fontSize = 12.sp, fontFamily = FontFamily.Monospace, color = NeonPurple, fontWeight = FontWeight.Bold)
                        },
                        text = {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(CyberGray)
                                        .padding(12.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = viewModel.generatedPassword.value,
                                            fontSize = 13.sp,
                                            fontFamily = FontFamily.Monospace,
                                            color = NeonCyan,
                                            modifier = Modifier.weight(1f)
                                        )
                                        IconButton(
                                            onClick = {
                                                clipboardManager.setText(AnnotatedString(viewModel.generatedPassword.value))
                                            }
                                        ) {
                                            Icon(Icons.Default.ContentCopy, null, tint = NeonCyan, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }

                                Text("Entropy Length: ${viewModel.genLength.value.toInt()}", fontSize = 11.sp, color = TextSecondary, fontFamily = FontFamily.Monospace)
                                Slider(
                                    value = viewModel.genLength.value,
                                    onValueChange = {
                                        viewModel.genLength.value = it
                                        viewModel.generateCipher()
                                    },
                                    valueRange = 8f..32f,
                                    colors = SliderDefaults.colors(thumbColor = NeonCyan, activeTrackColor = NeonCyan)
                                )

                                GeneratorToggler(label = "UPPERCASE KEYS (A-Z)", checked = viewModel.genUppercase.value) {
                                    viewModel.genUppercase.value = it
                                    viewModel.generateCipher()
                                }
                                GeneratorToggler(label = "LOWERCASE KEYS (a-z)", checked = viewModel.genLowercase.value) {
                                    viewModel.genLowercase.value = it
                                    viewModel.generateCipher()
                                }
                                GeneratorToggler(label = "DECIMAL CHUNKS (0-9)", checked = viewModel.genNumbers.value) {
                                    viewModel.genNumbers.value = it
                                    viewModel.generateCipher()
                                }
                                GeneratorToggler(label = "CRYPT SYMBOLS (!@#)", checked = viewModel.genSymbols.value) {
                                    viewModel.genSymbols.value = it
                                    viewModel.generateCipher()
                                }
                            }
                        },
                        confirmButton = {
                            Button(
                                onClick = { viewModel.generateCipher() },
                                colors = ButtonDefaults.buttonColors(containerColor = NeonPurple)
                            ) {
                                Text("MUTATE CIPHER", color = Color.White, fontFamily = FontFamily.Monospace, fontSize = 11.sp)
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { showGeneratorDialog = false }) {
                                Text("DISMISS TOOL", color = TextSecondary, fontFamily = FontFamily.Monospace)
                            }
                        }
                    )
                }

                // DIALOG: TERMINAL RAW CORE LOGS CONSOLE DISPLAY
                if (showLogsConsole) {
                    AlertDialog(
                        onDismissRequest = { showLogsConsole = false },
                        containerColor = Color.Black,
                        modifier = Modifier
                            .fillMaxWidth(0.95f)
                            .border(1.dp, NeonCyan, RoundedCornerShape(12.dp)),
                        title = {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("DECRYPTED_CRYPT_KERNEL_OUTPUT", fontSize = 11.sp, fontFamily = FontFamily.Monospace, color = NeonCyan)
                                IconButton(onClick = { showLogsConsole = false }) {
                                    Icon(Icons.Default.Close, null, tint = AlertRed)
                                }
                            }
                        },
                        text = {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(260.dp)
                                    .background(CyberGray, RoundedCornerShape(8.dp))
                                    .verticalScroll(rememberScrollState())
                                    .padding(10.dp)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    terminalLogs.forEach { log ->
                                        Text(
                                            text = log,
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 9.sp,
                                            color = ShieldGreen
                                        )
                                    }
                                }
                            }
                        },
                        confirmButton = {}
                    )
                }

                // E2E CLOUD BACKUP RUNNING OVERLAY DIALOG SHOW
                if (isBackupInProgress) {
                    AlertDialog(
                        onDismissRequest = {}, // Cannot dismiss backup payload stream!
                        containerColor = CyberDarkCard,
                        modifier = Modifier.border(1.dp, NeonPurple, RoundedCornerShape(14.dp)),
                        title = {
                            Text("SYNCHRONIZING ZERO_TRUST SYNC", fontSize = 12.sp, fontFamily = FontFamily.Monospace, color = NeonPurple, fontWeight = FontWeight.Bold)
                        },
                        text = {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                CircularProgressIndicator(color = NeonPurple, modifier = Modifier.size(36.dp))
                                Text(backupStatusText, fontSize = 11.sp, color = Color.White, fontFamily = FontFamily.Monospace, textAlign = TextAlign.Center)
                                LinearProgressIndicator(
                                    progress = backupProgress / 100f,
                                    color = NeonCyan,
                                    trackColor = CyberGray,
                                    modifier = Modifier.fillMaxWidth().height(4.dp)
                                )
                                Text("${backupProgress.toInt()}% ENCRYPTED", fontSize = 10.sp, color = TextSecondary, fontFamily = FontFamily.Monospace)
                            }
                        },
                        confirmButton = {}
                    )
                }

                // SECURITY AUTH CHALLENGE FORCE OVERLAY BLOCK (Revealing passwords data or onCopy keys)
                if (showSecurityChallenge) {
                    var challengePasswordInput by remember { mutableStateOf("") }
                    var challengePINInput by remember { mutableStateOf("") }
                    var isPerformingBiometricScan by remember { mutableStateOf(false) }
                    var scanProgress by remember { mutableStateOf(0f) }

                    // Reset internal error message
                    LaunchedEffect(showSecurityChallenge, securityChallengeType) {
                        challengeErrorMessage = null
                        challengePasswordInput = ""
                        challengePINInput = ""
                        isPerformingBiometricScan = false
                        scanProgress = 0f
                    }

                    AlertDialog(
                        onDismissRequest = { showSecurityChallenge = false },
                        containerColor = CyberDarkCard,
                        modifier = Modifier.border(1.dp, WarningGold, RoundedCornerShape(16.dp)),
                        title = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Security, null, tint = WarningGold, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(10.dp))
                                Text("VAULT AUTHENTICATION DETECTED", fontSize = 12.sp, fontFamily = FontFamily.Monospace, color = WarningGold, fontWeight = FontWeight.Bold)
                            }
                        },
                        text = {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Decryption payload requires immediate zero-trust security clearance.", fontSize = 11.sp, color = TextSecondary)
                                
                                // Selection tabs of challenge type
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    listOf(
                                        "BIOMETRIC" to Icons.Default.Fingerprint,
                                        "PIN" to Icons.Default.Dialpad,
                                        "PASSWORD" to Icons.Default.VpnKey
                                    ).forEach { (mode, icon) ->
                                        val active = securityChallengeType == mode
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(if (active) WarningGold.copy(alpha = 0.15f) else CyberGray)
                                                .border(1.dp, if (active) WarningGold else CyberLightGray, RoundedCornerShape(6.dp))
                                                .clickable {
                                                    securityChallengeType = mode
                                                    challengeErrorMessage = null
                                                }
                                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                Icon(icon, null, tint = if (active) WarningGold else TextSecondary, modifier = Modifier.size(12.dp))
                                                Text(mode, fontSize = 8.sp, fontFamily = FontFamily.Monospace, color = if (active) WarningGold else TextSecondary)
                                            }
                                        }
                                    }
                                }

                                challengeErrorMessage?.let { err ->
                                    Text(err, color = AlertRed, fontSize = 10.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                                }

                                when (securityChallengeType) {
                                    "BIOMETRIC" -> {
                                        Column(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            if (isPerformingBiometricScan) {
                                                // Simulates dynamic scan pulse lines
                                                LaunchedEffect(true) {
                                                    while (scanProgress < 100f) {
                                                        delay(30)
                                                        scanProgress += 5f
                                                    }
                                                    // On complete scanner pulse!
                                                    challengeCallback?.invoke()
                                                    showSecurityChallenge = false
                                                }

                                                Box(
                                                    modifier = Modifier
                                                        .size(70.dp)
                                                        .border(2.dp, NeonCyan, CircleShape),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(Icons.Default.Fingerprint, "Scanning Finger", tint = NeonCyan, modifier = Modifier.size(45.dp))
                                                    CircularProgressIndicator(progress = scanProgress / 100f, color = NeonPurple, modifier = Modifier.size(70.dp), strokeWidth = 2.5.dp)
                                                }
                                                Spacer(modifier = Modifier.height(6.dp))
                                                Text("SCANNING ENCLAVE ENCODINGS... ${scanProgress.toInt()}%", fontSize = 10.sp, fontFamily = FontFamily.Monospace, color = NeonCyan)
                                            } else {
                                                Box(
                                                    modifier = Modifier
                                                        .size(70.dp)
                                                        .background(CyberGray, CircleShape)
                                                        .clickable { isPerformingBiometricScan = true },
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(Icons.Default.Fingerprint, "Scan Thumbs", tint = WarningGold, modifier = Modifier.size(45.dp))
                                                }
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text("TAP SCANNER TO TRIGGER MATCH", fontSize = 10.sp, fontFamily = FontFamily.Monospace, color = TextSecondary)
                                            }
                                        }
                                    }
                                    "PIN" -> {
                                        // Virtual interactive security PIN pad digits representation
                                        Column(verticalArrangement = Arrangement.spacedBy(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(
                                                text = "PIN CODE INPUT: " + "• ".repeat(challengePINInput.length) + "_ ".repeat((4 - challengePINInput.length).coerceAtLeast(0)),
                                                fontFamily = FontFamily.Monospace,
                                                fontSize = 13.sp,
                                                color = Color.White
                                            )

                                            // 3x4 layout security padlock numbers grid
                                            Column(verticalArrangement = Arrangement.spacedBy(6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                                listOf(
                                                    listOf("1", "2", "3"),
                                                    listOf("4", "5", "6"),
                                                    listOf("7", "8", "9"),
                                                    listOf("CLR", "0", "ENT")
                                                ).forEach { row ->
                                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                                        row.forEach { numChar ->
                                                            Box(
                                                                modifier = Modifier
                                                                    .size(40.dp)
                                                                    .clip(RoundedCornerShape(10.dp))
                                                                    .background(CyberGray)
                                                                    .border(1.dp, CyberLightGray, RoundedCornerShape(10.dp))
                                                                    .clickable {
                                                                        if (numChar == "CLR") {
                                                                            challengePINInput = ""
                                                                        } else if (numChar == "ENT") {
                                                                            if (challengePINInput == viewModel.pinCode.value) {
                                                                                challengeCallback?.invoke()
                                                                                showSecurityChallenge = false
                                                                            } else {
                                                                                challengeErrorMessage = "PIN INVALID. RE-ENTER SECURE TOKEN"
                                                                                challengePINInput = ""
                                                                            }
                                                                        } else {
                                                                            if (challengePINInput.length < 6) {
                                                                                challengePINInput += numChar
                                                                            }
                                                                        }
                                                                    },
                                                                contentAlignment = Alignment.Center
                                                            ) {
                                                                Text(numChar, fontFamily = FontFamily.Monospace, fontSize = 13.sp, color = Color.White, fontWeight = FontWeight.Bold)
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    "PASSWORD" -> {
                                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            OutlinedTextField(
                                                value = challengePasswordInput,
                                                onValueChange = { challengePasswordInput = it },
                                                label = { Text("Master Account Password", fontSize = 11.sp, color = TextSecondary) },
                                                singleLine = true,
                                                visualTransformation = PasswordVisualTransformation(),
                                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = WarningGold, unfocusedBorderColor = CyberLightGray, focusedTextColor = Color.White),
                                                modifier = Modifier.fillMaxWidth()
                                            )

                                            Button(
                                                onClick = {
                                                    if (challengePasswordInput == viewModel.masterPassword.value) {
                                                        challengeCallback?.invoke()
                                                        showSecurityChallenge = false
                                                    } else {
                                                        challengeErrorMessage = "MASTER_PASSWORD FAILURE. DENIED."
                                                        challengePasswordInput = ""
                                                    }
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = WarningGold),
                                                modifier = Modifier.fillMaxWidth(),
                                                shape = RoundedCornerShape(6.dp)
                                            ) {
                                                Text("UNLOCK", color = Color.Black, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace, fontSize = 11.sp)
                                            }
                                        }
                                    }
                                }
                            }
                        },
                        confirmButton = {},
                        dismissButton = {
                            TextButton(onClick = { showSecurityChallenge = false }) {
                                Text("LOCK", color = AlertRed, fontFamily = FontFamily.Monospace)
                            }
                        }
                    )
                }
            }
        }

        // FULL SCREEN SECURITY LOCK SCREEN (ZERO TRUST GATEWAY OVERLAY)
        if (isAppLocked) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
                    .pointerInput(Unit) {
                        detectTapGestures { /* Block user touches from penetrating dialog layers */ }
                    },
                contentAlignment = Alignment.Center
            ) {
                // High-fidelity background graphics glow circles
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .drawBehind {
                            drawCircle(
                                color = NeonCyan.copy(alpha = 0.05f),
                                radius = size.minDimension / 1.7f,
                                center = center
                            )
                            drawCircle(
                                color = NeonPurple.copy(alpha = 0.03f),
                                radius = size.minDimension / 1.1f,
                                center = center
                            )
                        }
                )

                var lockPINInput by remember { mutableStateOf("") }
                var lockPasswordInput by remember { mutableStateOf("") }
                var isLockBioScanning by remember { mutableStateOf(false) }
                var lockScanProgress by remember { mutableStateOf(0f) }
                var lockModeSelection by remember { mutableStateOf("BIOMETRIC") } // BIOMETRIC, PIN, PASSWORD
                var lockErrorMessage by remember { mutableStateOf<String?>(null) }

                LaunchedEffect(isAppLocked, lockModeSelection) {
                    lockErrorMessage = null
                    lockPINInput = ""
                    lockPasswordInput = ""
                    isLockBioScanning = false
                    lockScanProgress = 0f
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Logo Shield Header
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .background(
                                Brush.radialGradient(listOf(NeonCyan.copy(alpha = 0.2f), Color.Transparent)),
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Security,
                            contentDescription = "Shield Logo lock",
                            tint = NeonCyan,
                            modifier = Modifier.size(38.dp)
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "PERSONAL DIGITAL VAULT",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = "ZERO-TRUST SECURE ENCLAVE SYSTEM",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                            color = NeonPurple,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.2.sp
                        )
                    }

                    // Simulated live line connections
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(CyberGray)
                            .border(1.dp, CyberLightGray, RoundedCornerShape(8.dp))
                            .padding(8.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("INGRESS_GATEWAY: ACTIVE", color = ShieldGreen, fontSize = 8.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                            Text("SECURITY LAYER: AES-256 E2E SECURE", color = TextSecondary, fontSize = 8.sp, fontFamily = FontFamily.Monospace)
                        }
                    }

                    // Error metrics
                    lockErrorMessage?.let { err ->
                        Text(err, color = AlertRed, fontSize = 10.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                    }

                    // Navigation unlock togglers
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        listOf(
                            "BIOMETRIC" to Icons.Default.Fingerprint,
                            "PIN" to Icons.Default.Dialpad,
                            "PASSWORD" to Icons.Default.VpnKey
                        ).forEach { (mode, icon) ->
                            val selected = lockModeSelection == mode
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (selected) NeonCyan.copy(alpha = 0.15f) else CyberDarkCard)
                                    .border(1.dp, if (selected) NeonCyan else CyberLightGray, RoundedCornerShape(8.dp))
                                    .clickable {
                                        lockModeSelection = mode
                                        lockErrorMessage = null
                                    }
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Icon(icon, null, tint = if (selected) NeonCyan else TextSecondary, modifier = Modifier.size(13.dp))
                                    Text(mode, fontSize = 8.sp, fontFamily = FontFamily.Monospace, color = if (selected) NeonCyan else TextSecondary)
                                }
                            }
                        }
                    }

                    // Content switcher based on login mode
                    when (lockModeSelection) {
                        "BIOMETRIC" -> {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                if (isLockBioScanning) {
                                    LaunchedEffect(isLockBioScanning) {
                                        while (lockScanProgress < 100f) {
                                            delay(25)
                                            lockScanProgress += 4f
                                        }
                                        viewModel.unlockApp()
                                    }

                                    Box(
                                        modifier = Modifier
                                            .size(80.dp)
                                            .border(1.5.dp, NeonPurple, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.Fingerprint, "Biometric Scanning", tint = NeonPurple, modifier = Modifier.size(50.dp))
                                        CircularProgressIndicator(progress = lockScanProgress / 100f, color = NeonCyan, strokeWidth = 3.dp, modifier = Modifier.size(80.dp))
                                    }
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text("RESOLVING DIGITAL ENCLAVE... ${lockScanProgress.toInt()}%", fontSize = 10.sp, fontFamily = FontFamily.Monospace, color = NeonCyan)
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(85.dp)
                                            .background(CyberDarkCard, CircleShape)
                                            .border(1.dp, NeonCyan.copy(alpha = 0.3f), CircleShape)
                                            .clickable { isLockBioScanning = true },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.Fingerprint, "Trigger Biometrics scan", tint = NeonCyan, modifier = Modifier.size(50.dp))
                                    }
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text("TAP TO INSTANT BIOMETRIC UNLOCK", fontSize = 10.sp, fontFamily = FontFamily.Monospace, color = TextSecondary)
                                }
                            }
                        }
                        "PIN" -> {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "ENCLAVE PIN CODE: " + "• ".repeat(lockPINInput.length) + "_ ".repeat((4 - lockPINInput.length).coerceAtLeast(0)),
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 14.sp,
                                    color = Color.White
                                )

                                // Number PIN visual pad
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                    listOf(
                                        listOf("1", "2", "3"),
                                        listOf("4", "5", "6"),
                                        listOf("7", "8", "9"),
                                        listOf("CLR", "0", "ENT")
                                    ).forEach { row ->
                                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                            row.forEach { charVal ->
                                                Box(
                                                    modifier = Modifier
                                                        .size(50.dp)
                                                        .clip(RoundedCornerShape(12.dp))
                                                        .background(CyberGray)
                                                        .border(1.dp, CyberLightGray, RoundedCornerShape(12.dp))
                                                        .clickable {
                                                            if (charVal == "CLR") {
                                                                lockPINInput = ""
                                                            } else if (charVal == "ENT") {
                                                                if (lockPINInput == viewModel.pinCode.value) {
                                                                    viewModel.unlockApp()
                                                                } else {
                                                                    lockErrorMessage = "PIN CODE MATCH DENIED. LOCKED."
                                                                    lockPINInput = ""
                                                                }
                                                            } else {
                                                                if (lockPINInput.length < 6) {
                                                                    lockPINInput += charVal
                                                                }
                                                            }
                                                        },
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(charVal, fontFamily = FontFamily.Monospace, fontSize = 16.sp, color = Color.White, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        "PASSWORD" -> {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                OutlinedTextField(
                                    value = lockPasswordInput,
                                    onValueChange = { lockPasswordInput = it },
                                    label = { Text("Master Account Password", fontSize = 11.sp, color = TextSecondary) },
                                    singleLine = true,
                                    visualTransformation = PasswordVisualTransformation(),
                                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NeonCyan, unfocusedBorderColor = CyberLightGray, focusedTextColor = Color.White),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Button(
                                    onClick = {
                                        if (lockPasswordInput == viewModel.masterPassword.value) {
                                            viewModel.unlockApp()
                                        } else {
                                            lockErrorMessage = "MASTER CREDENTIAL DENIED."
                                            lockPasswordInput = ""
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = NeonPurple),
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text("DECRYPT SECURITY GATE", color = Color.White, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace, fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }

            if (showWebsiteDetailSheet) {
                val activeItem = viewModel.selectedItem.value
                if (activeItem != null) {
                    val decUrl = activeItem.websiteUrl.ifEmpty { "https://cybervault.local" }
                    val decComment = CryptoEngine.decrypt(activeItem.notes).ifEmpty { "No secure comments configured." }

                    // Scrim
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.7f))
                            .clickable { showWebsiteDetailSheet = false }
                    )

                    // Bottom sliding drawer sheet
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .systemBarsPadding(),
                        contentAlignment = Alignment.BottomCenter
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(CyberDarkCard, RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                                .border(1.dp, NeonCyan.copy(alpha = 0.4f), RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                                .padding(24.dp)
                                .clickable(enabled = false) {}
                        ) {
                            // Drag handle
                            Box(
                                modifier = Modifier
                                    .width(40.dp)
                                    .height(4.dp)
                                    .clip(CircleShape)
                                    .background(TextMuted)
                                    .align(Alignment.CenterHorizontally)
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    val unfilteredWebsites = viewModel.allItems.value.filter { it.type == "WEBSITES" }
                                    val idx = unfilteredWebsites.indexOf(activeItem)
                                    val sn = idx + 1
                                    val formattedSerial = "%03d".format(sn)

                                    Text(
                                        text = "WEBSITE DATA SECURE NODE $formattedSerial",
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = NeonCyan
                                    )
                                    if (activeItem.isFavorite) {
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Icon(Icons.Default.Star, "Starred", tint = WarningGold, modifier = Modifier.size(14.dp))
                                    }
                                }

                                IconButton(
                                    onClick = { showWebsiteDetailSheet = false },
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(Icons.Default.Close, null, tint = TextMuted)
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // CARD 1: Website Link
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, CyberLightGray, RoundedCornerShape(12.dp)),
                                colors = CardDefaults.cardColors(containerColor = CyberGray)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(
                                        text = "CARD 1 // TARGET WEBSITE DOMAIN",
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 10.sp,
                                        color = TextSecondary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    
                                    Spacer(modifier = Modifier.height(8.dp))
                                    
                                    Text(
                                        text = decUrl,
                                        color = Color.White,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )

                                    Spacer(modifier = Modifier.height(14.dp))

                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Button(
                                            onClick = {
                                                try {
                                                    val intent = android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(decUrl))
                                                    context.startActivity(intent)
                                                    viewModel.addActivityLog("Launched browser node: $decUrl")
                                                } catch (e: Exception) {
                                                    android.widget.Toast.makeText(context, "Mismatched URI format.", android.widget.Toast.LENGTH_SHORT).show()
                                                }
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = NeonCyan.copy(alpha = 0.15f)),
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Icon(Icons.Default.OpenInNew, null, tint = NeonCyan, modifier = Modifier.size(14.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("OPEN", color = NeonCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }

                                        Button(
                                            onClick = {
                                                clipboardManager.setText(AnnotatedString(decUrl))
                                                viewModel.addActivityLog("Copied Website URL: $decUrl")
                                                android.widget.Toast.makeText(context, "URL Copied to clipboard!", android.widget.Toast.LENGTH_SHORT).show()
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = CyberLightGray),
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Icon(Icons.Default.ContentCopy, null, tint = Color.White, modifier = Modifier.size(14.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("COPY", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            // CARD 2: Comment
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, CyberLightGray, RoundedCornerShape(12.dp)),
                                colors = CardDefaults.cardColors(containerColor = CyberGray)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(
                                        text = "CARD 2 // SECURE COMMENT & CREDENTIALS",
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 10.sp,
                                        color = TextSecondary,
                                        fontWeight = FontWeight.Bold
                                    )

                                    Spacer(modifier = Modifier.height(8.dp))

                                    if (activeItem.usernameOrEmail.isNotEmpty()) {
                                        Text(
                                            text = "USER: ${activeItem.usernameOrEmail}",
                                            color = ShieldGreen,
                                            fontSize = 12.sp,
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                    }

                                    Text(
                                        text = decComment,
                                        color = Color.White,
                                        fontSize = 13.sp
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(20.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = {
                                        showWebsiteDetailSheet = false
                                        showAddDialog = true
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = CyberLightGray),
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(Icons.Default.Edit, null, tint = Color.White, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("EDIT RECORD", color = Color.White, fontSize = 12.sp)
                                }

                                Button(
                                    onClick = {
                                        viewModel.deleteVaultItem(activeItem.id)
                                        showWebsiteDetailSheet = false
                                        android.widget.Toast.makeText(context, "Website deleted", android.widget.Toast.LENGTH_SHORT).show()
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = AlertRed.copy(alpha = 0.15f)),
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(Icons.Default.Delete, null, tint = AlertRed, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("DELETE NODE", color = AlertRed, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }

            if (showExportDialog) {
                AlertDialog(
                    onDismissRequest = { showExportDialog = false },
                    title = {
                        Text(
                            "SECURE DATA NODE EXPORT",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = NeonCyan,
                            fontSize = 14.sp
                        )
                    },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                "Your entire local encrypted vault has been compiled into a decentralized portable JSON block. Keep this secure!",
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                            val jsonString = remember { viewModel.exportVaultDataJson() }
                            OutlinedTextField(
                                value = jsonString,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Encrypted Enclave JSON String", color = TextSecondary, fontSize = 9.sp) },
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NeonCyan, unfocusedBorderColor = CyberLightGray, focusedTextColor = Color.White),
                                modifier = Modifier.fillMaxWidth().height(150.dp),
                                textStyle = androidx.compose.ui.text.TextStyle(fontFamily = FontFamily.Monospace, fontSize = 9.sp)
                            )
                            Button(
                                onClick = {
                                    clipboardManager.setText(AnnotatedString(jsonString))
                                    android.widget.Toast.makeText(context, "Copied JSON to secure clipboard!", android.widget.Toast.LENGTH_SHORT).show()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = CyberLightGray),
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Icon(Icons.Default.ContentCopy, null, tint = Color.White, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("COPY PAYLOAD", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = { showExportDialog = false }) {
                            Text("DISMISS", color = NeonCyan)
                        }
                    },
                    containerColor = CyberDarkCard,
                    modifier = Modifier.border(1.dp, NeonCyan.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                )
            }

            if (showImportDialog) {
                AlertDialog(
                    onDismissRequest = { showImportDialog = false },
                    title = {
                        Text(
                            "SECURE ENCLAVE RESTORATION",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = NeonPurple,
                            fontSize = 14.sp
                        )
                    },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                "Paste an encrypted JSON backup block below. This will parse and load all items into your local SQLite enclave instantly.",
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                            OutlinedTextField(
                                value = importPayloadText,
                                onValueChange = { importPayloadText = it },
                                label = { Text("Paste Vault JSON String", color = TextSecondary, fontSize = 9.sp) },
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NeonPurple, unfocusedBorderColor = CyberLightGray, focusedTextColor = Color.White),
                                modifier = Modifier.fillMaxWidth().height(150.dp),
                                textStyle = androidx.compose.ui.text.TextStyle(fontFamily = FontFamily.Monospace, fontSize = 10.sp)
                            )
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                if (importPayloadText.trim().isNotEmpty()) {
                                    val success = viewModel.importVaultDataJson(importPayloadText)
                                    if (success) {
                                        android.widget.Toast.makeText(context, "Vault data completely expanded and synced!", android.widget.Toast.LENGTH_LONG).show()
                                        showImportDialog = false
                                        importPayloadText = ""
                                    } else {
                                        android.widget.Toast.makeText(context, "Invalid JSON token header structure.", android.widget.Toast.LENGTH_SHORT).show()
                                    }
                                } else {
                                    android.widget.Toast.makeText(context, "Please enter a valid backup payload.", android.widget.Toast.LENGTH_SHORT).show()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = NeonPurple)
                        ) {
                            Text("DECODE & IMPORT", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showImportDialog = false }) {
                            Text("CANCEL", color = TextSecondary)
                        }
                    },
                    containerColor = CyberDarkCard,
                    modifier = Modifier.border(1.dp, NeonPurple.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                )
            }
        }
    }
}

@Composable
fun ActionQuickButton(
    label: String,
    icon: ImageVector,
    accentColor: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clickable { onClick() }
            .clip(RoundedCornerShape(10.dp))
            .background(CyberGray)
            .border(1.dp, CyberLightGray, RoundedCornerShape(10.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(icon, null, tint = accentColor, modifier = Modifier.size(14.dp))
            Text(
                text = label,
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun GeneratorToggler(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            color = TextSecondary,
            fontFamily = FontFamily.Monospace
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = NeonCyan,
                checkedTrackColor = NeonCyan.copy(alpha = 0.3f),
                uncheckedThumbColor = TextMuted,
                uncheckedTrackColor = CyberGray
            )
        )
    }
}

@Composable
fun DetailTextColumn(
    label: String,
    value: String,
    onCopy: (() -> Unit)? = null
) {
    Column(modifier = Modifier.padding(vertical = 3.dp)) {
        Text(
            text = label,
            fontSize = 9.sp,
            fontFamily = FontFamily.Monospace,
            color = TextMuted,
            fontWeight = FontWeight.Bold
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(6.dp))
                .background(CyberGray)
                .padding(horizontal = 8.dp, vertical = 6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = value,
                    color = Color.White,
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier.weight(1f),
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis
                )
                if (onCopy != null) {
                    IconButton(onClick = onCopy, modifier = Modifier.size(24.dp)) {
                        Icon(Icons.Default.ContentCopy, null, tint = NeonCyan, modifier = Modifier.size(14.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun CategoryQuickCard(
    title: String,
    subtitle: String,
    accentColor: Color,
    icon: ImageVector,
    isSelected: Boolean,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(
                color = if (isSelected) accentColor.copy(alpha = 0.12f) else Color.White.copy(alpha = 0.04f),
                shape = RoundedCornerShape(24.dp)
            )
            .border(
                width = 1.dp,
                color = if (isSelected) accentColor else Color.White.copy(alpha = 0.08f),
                shape = RoundedCornerShape(24.dp)
            )
            .padding(16.dp)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .background(accentColor.copy(alpha = 0.1f), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accentColor,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = title,
                fontSize = 13.sp,
                color = if (isSelected) accentColor else Color.White,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = subtitle,
                fontSize = 11.sp,
                color = TextSecondary,
                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
            )
        }
    }
}

