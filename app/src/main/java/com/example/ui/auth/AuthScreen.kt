package com.example.ui.auth

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.localization.AppLanguage
import com.example.ui.localization.LocalLanguage
import com.example.ui.localization.LocalStrings
import com.example.ui.theme.*
import com.example.ui.vault.VaultViewModel

@Composable
fun CyberVaultLogo(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "logo_pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )
    
    val rotationAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )

    Box(
        modifier = modifier
            .size(140.dp)
            .padding(10.dp),
        contentAlignment = Alignment.Center
    ) {
        // Outer glowing shadows and canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2, size.height / 2)
            val radiusOuter = size.width / 2 - 4.dp.toPx()
            
            // Draw neon purple ring
            drawCircle(
                color = NeonPurple.copy(alpha = 0.4f * pulseScale),
                radius = radiusOuter,
                style = Stroke(width = 4.dp.toPx())
            )
            
            // Draw secondary dashed cyan lock ring
            drawArc(
                color = NeonCyan,
                startAngle = rotationAngle,
                sweepAngle = 280f,
                useCenter = false,
                topLeft = Offset(center.x - radiusOuter + 10.dp.toPx(), center.y - radiusOuter + 10.dp.toPx()),
                size = androidx.compose.ui.geometry.Size((radiusOuter - 10.dp.toPx()) * 2, (radiusOuter - 10.dp.toPx()) * 2),
                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
            )

            // Draw primary security shield path
            val shieldWidth = size.width * 0.45f
            val shieldHeight = size.height * 0.55f
            val startX = center.x - shieldWidth / 2
            val startY = center.y - shieldHeight * 0.45f

            val shieldPath = Path().apply {
                moveTo(center.x, startY) // Top center
                quadraticTo(center.x + shieldWidth * 0.45f, startY - 4.dp.toPx(), center.x + shieldWidth * 0.5f, startY + shieldHeight * 0.15f) // top-right peak
                quadraticTo(center.x + shieldWidth * 0.5f, startY + shieldHeight * 0.55f, center.x, startY + shieldHeight) // slope right to bottom crest
                quadraticTo(center.x - shieldWidth * 0.5f, startY + shieldHeight * 0.55f, center.x - shieldWidth * 0.5f, startY + shieldHeight * 0.15f) // slope bottom to left peak
                quadraticTo(center.x - shieldWidth * 0.45f, startY - 4.dp.toPx(), center.x, startY) // left back to center
                close()
            }

            // Shield inner fill
            drawPath(
                path = shieldPath,
                brush = Brush.verticalGradient(
                    colors = listOf(CyberGray, CyberBlack),
                    startY = startY,
                    endY = startY + shieldHeight
                )
            )

            // Neon cyan border glow
            drawPath(
                path = shieldPath,
                color = NeonCyan.copy(alpha = 0.8f),
                style = Stroke(width = 2.5.dp.toPx())
            )
        }

        // Lock Icon centered
        Icon(
            imageVector = Icons.Filled.Lock,
            contentDescription = "Shield Lock",
            tint = NeonCyan,
            modifier = Modifier
                .size(32.dp)
                .align(Alignment.Center)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AuthScreen(
    viewModel: VaultViewModel,
    onAuthSuccess: () -> Unit
) {
    val currentLang = LocalLanguage.current
    val strings = LocalStrings.current
    val systemDirection = if (currentLang == AppLanguage.ARABIC) LayoutDirection.Rtl else LayoutDirection.Ltr
    
    val currentUser by viewModel.currentUser.collectAsState()
    
    // Auth Mode: 0 = LOG_IN, 1 = SIGN_UP, 2 = FORGOT_PASSWORD, 3 = MOBILE_SIGN_IN
    val authMode = remember { mutableStateOf(0) }
    
    val showPasswordState = remember { mutableStateOf(false) }
    
    // Trigger callback on change of currentUser
    LaunchedEffect(currentUser) {
        if (currentUser != null && currentUser?.isVerified == true) {
            onAuthSuccess()
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = CyberBlack
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(NeonPurple.copy(alpha = 0.12f), Color.Transparent),
                        center = Offset(100f, 100f),
                        radius = 800f
                    )
                )
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 480.dp)
            ) {
                // Header Language Selection
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "SECURITY INTEGRITY: ENCRYPTED",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            color = ShieldGreen,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = "PROV_ID: PDV_v1.0.2",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 9.sp,
                            color = TextMuted,
                            letterSpacing = 0.5.sp
                        )
                    }

                    // Multi language selector buttons row
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        AppLanguage.values().forEach { lang ->
                            val isSelected = lang == currentLang
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (isSelected) NeonCyan.copy(alpha = 0.15f) else Color.Transparent)
                                    .border(
                                        width = 1.dp,
                                        color = if (isSelected) NeonCyan else CyberLightGray,
                                        shape = RoundedCornerShape(6.dp)
                                    )
                                    .clickable { viewModel.setLanguage(lang) }
                                    .padding(vertical = 4.dp, horizontal = 10.dp)
                            ) {
                                Text(
                                    text = lang.displayName,
                                    fontSize = 11.sp,
                                    color = if (isSelected) NeonCyan else TextSecondary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Vault glowing shield
                CyberVaultLogo()

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = strings.appName.uppercase(),
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.5.sp,
                    textAlign = TextAlign.Center
                )
                
                Text(
                    text = "NEON PROTOCOL ACTIVATE",
                    fontFamily = FontFamily.Monospace,
                    color = NeonCyan,
                    fontSize = 11.sp,
                    letterSpacing = 2.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(top = 4.dp)
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Error feedback or Success feedback
                AnimatedVisibility(
                    visible = viewModel.authError.value != null || viewModel.authSuccessMessage.value != null,
                    enter = slideInVertically() + fadeIn(),
                    exit = slideOutVertically() + fadeOut()
                ) {
                    val isError = viewModel.authError.value != null
                    val msg = viewModel.authError.value ?: viewModel.authSuccessMessage.value ?: ""
                    
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isError) AlertRed.copy(alpha = 0.08f) else ShieldGreen.copy(alpha = 0.08f))
                            .border(1.dp, if (isError) AlertRed else ShieldGreen, RoundedCornerShape(8.dp))
                            .padding(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (isError) Icons.Outlined.ErrorOutline else Icons.Outlined.CheckCircle,
                                contentDescription = "Feedback Status",
                                tint = if (isError) AlertRed else ShieldGreen,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = msg,
                                color = if (isError) AlertRed else ShieldGreen,
                                fontSize = 12.sp,
                                fontFamily = FontFamily.Monospace,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // Core authentication forms glassmorphic surface
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            1.dp,
                            Brush.verticalGradient(listOf(NeonCyan.copy(alpha = 0.4f), NeonPurple.copy(alpha = 0.05f))),
                            RoundedCornerShape(16.dp)
                        ),
                    colors = CardDefaults.cardColors(containerColor = CyberDarkCard),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Title Indicator
                        val headerText = when (authMode.value) {
                            0 -> strings.loginHeader
                            1 -> strings.signUpHeader
                            2 -> strings.forgotTitle
                            else -> strings.phoneVerify.uppercase()
                        }
                        
                        Text(
                            text = "[ $headerText ]",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = NeonPurple,
                            letterSpacing = 2.sp,
                            fontSize = 15.sp,
                            modifier = Modifier.padding(bottom = 20.dp)
                        )

                        // If verification/OTP is required
                        if (viewModel.otpRequired.value) {
                            Text(
                                text = if (authMode.value == 1) strings.otpSentMessage else "A verification challenge has been transmitted.",
                                color = TextSecondary,
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(bottom = 16.dp)
                            )

                            OutlinedTextField(
                                value = viewModel.otpCode.value,
                                onValueChange = { if (it.length <= 6) viewModel.otpCode.value = it },
                                label = { Text(strings.enterOtp, fontFamily = FontFamily.Monospace) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = NeonCyan,
                                    unfocusedBorderColor = CyberLightGray,
                                    focusedLabelColor = NeonCyan,
                                    unfocusedLabelColor = TextSecondary,
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("otp_input")
                            )

                            Spacer(modifier = Modifier.height(20.dp))

                            Button(
                                onClick = { viewModel.verifyEnteredOtp() },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("otp_verify_button"),
                                colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                if (viewModel.isAuthLoading.value) {
                                    CircularProgressIndicator(color = CyberBlack, modifier = Modifier.size(24.dp))
                                } else {
                                    Text(
                                        text = strings.verifyProceed,
                                        color = CyberBlack,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Monospace,
                                        letterSpacing = 1.sp
                                    )
                                }
                            }
                        } else {
                            // Render Form based on Mode
                            when (authMode.value) {
                                0 -> { // LOG_IN
                                    OutlinedTextField(
                                        value = viewModel.authEmail.value,
                                        onValueChange = { viewModel.authEmail.value = it },
                                        label = { Text(strings.emailOrPhone, fontSize = 13.sp) },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                        leadingIcon = { Icon(Icons.Default.AlternateEmail, null, tint = NeonCyan) },
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = NeonCyan,
                                            unfocusedBorderColor = CyberLightGray,
                                            focusedTextColor = Color.White,
                                            unfocusedTextColor = Color.White
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("login_email_input")
                                    )

                                    Spacer(modifier = Modifier.height(14.dp))

                                    OutlinedTextField(
                                        value = viewModel.authPassword.value,
                                        onValueChange = { viewModel.authPassword.value = it },
                                        label = { Text(strings.password, fontSize = 13.sp) },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                        visualTransformation = if (showPasswordState.value) VisualTransformation.None else PasswordVisualTransformation(),
                                        leadingIcon = { Icon(Icons.Default.LockOpen, null, tint = NeonPurple) },
                                        trailingIcon = {
                                            IconButton(onClick = { showPasswordState.value = !showPasswordState.value }) {
                                                Icon(
                                                    imageVector = if (showPasswordState.value) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                                    contentDescription = "Toggle Visibility",
                                                    tint = TextSecondary
                                                )
                                            }
                                        },
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = NeonPurple,
                                            unfocusedBorderColor = CyberLightGray,
                                            focusedTextColor = Color.White,
                                            unfocusedTextColor = Color.White
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("login_password_input")
                                    )

                                    Spacer(modifier = Modifier.height(10.dp))

                                    // Forgot and login helpers
                                    Box(
                                        modifier = Modifier.fillMaxWidth(),
                                        contentAlignment = if (systemDirection == LayoutDirection.Rtl) Alignment.CenterStart else Alignment.CenterEnd
                                    ) {
                                        Text(
                                            text = strings.forgotPassword,
                                            color = NeonCyan,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Medium,
                                            fontFamily = FontFamily.Monospace,
                                            modifier = Modifier
                                                .clickable {
                                                    viewModel.authError.value = null
                                                    authMode.value = 2
                                                }
                                                .padding(6.dp)
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(16.dp))

                                    Button(
                                        onClick = { viewModel.handleEmailLogin() },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(50.dp)
                                            .testTag("login_button"),
                                        colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        if (viewModel.isAuthLoading.value) {
                                            CircularProgressIndicator(color = CyberBlack, modifier = Modifier.size(24.dp))
                                        } else {
                                            Text(
                                                text = strings.loginButton,
                                                color = CyberBlack,
                                                fontWeight = FontWeight.Bold,
                                                fontFamily = FontFamily.Monospace,
                                                letterSpacing = 1.sp
                                            )
                                        }
                                    }
                                }
                                1 -> { // SIGN_UP
                                    OutlinedTextField(
                                        value = viewModel.authName.value,
                                        onValueChange = { viewModel.authName.value = it },
                                        label = { Text(strings.fullName, fontSize = 13.sp) },
                                        singleLine = true,
                                        leadingIcon = { Icon(Icons.Default.Person, null, tint = NeonCyan) },
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = NeonCyan,
                                            unfocusedBorderColor = CyberLightGray,
                                            focusedTextColor = Color.White,
                                            unfocusedTextColor = Color.White
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("register_name_input")
                                    )

                                    Spacer(modifier = Modifier.height(12.dp))

                                    OutlinedTextField(
                                        value = viewModel.authEmail.value,
                                        onValueChange = { viewModel.authEmail.value = it },
                                        label = { Text(strings.emailOrPhone, fontSize = 13.sp) },
                                        singleLine = true,
                                        leadingIcon = { Icon(Icons.Default.AlternateEmail, null, tint = NeonCyan) },
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = NeonCyan,
                                            unfocusedBorderColor = CyberLightGray,
                                            focusedTextColor = Color.White,
                                            unfocusedTextColor = Color.White
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("register_email_input")
                                    )

                                    Spacer(modifier = Modifier.height(12.dp))

                                    OutlinedTextField(
                                        value = viewModel.authPassword.value,
                                        onValueChange = { viewModel.authPassword.value = it },
                                        label = { Text(strings.password, fontSize = 13.sp) },
                                        singleLine = true,
                                        visualTransformation = if (showPasswordState.value) VisualTransformation.None else PasswordVisualTransformation(),
                                        leadingIcon = { Icon(Icons.Default.LockOpen, null, tint = NeonPurple) },
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = NeonPurple,
                                            unfocusedBorderColor = CyberLightGray,
                                            focusedTextColor = Color.White,
                                            unfocusedTextColor = Color.White
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("register_password_input")
                                    )

                                    Spacer(modifier = Modifier.height(12.dp))

                                    OutlinedTextField(
                                        value = viewModel.authConfirmPassword.value,
                                        onValueChange = { viewModel.authConfirmPassword.value = it },
                                        label = { Text(strings.confirmPassword, fontSize = 13.sp) },
                                        singleLine = true,
                                        visualTransformation = if (showPasswordState.value) VisualTransformation.None else PasswordVisualTransformation(),
                                        leadingIcon = { Icon(Icons.Default.Security, null, tint = NeonPurple) },
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = NeonPurple,
                                            unfocusedBorderColor = CyberLightGray,
                                            focusedTextColor = Color.White,
                                            unfocusedTextColor = Color.White
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("register_confirm_password_input")
                                    )

                                    Spacer(modifier = Modifier.height(20.dp))

                                    Button(
                                        onClick = { viewModel.handleEmailSignUp() },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(50.dp)
                                            .testTag("register_button"),
                                        colors = ButtonDefaults.buttonColors(containerColor = NeonPurple),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        if (viewModel.isAuthLoading.value) {
                                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                                        } else {
                                            Text(
                                                text = strings.signUpButton,
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold,
                                                fontFamily = FontFamily.Monospace,
                                                letterSpacing = 1.sp
                                            )
                                        }
                                    }
                                }
                                2 -> { // FORGOT_PASSWORD
                                    Text(
                                        text = "Restore authentication cipher keys below.",
                                        color = TextSecondary,
                                        fontSize = 12.sp,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(bottom = 16.dp)
                                    )

                                    OutlinedTextField(
                                        value = viewModel.authEmail.value,
                                        onValueChange = { viewModel.authEmail.value = it },
                                        label = { Text(strings.emailOrPhone, fontSize = 13.sp) },
                                        singleLine = true,
                                        leadingIcon = { Icon(Icons.Default.AlternateEmail, null, tint = NeonCyan) },
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = NeonCyan,
                                            unfocusedBorderColor = CyberLightGray,
                                            focusedTextColor = Color.White,
                                            unfocusedTextColor = Color.White
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("forgot_email_input")
                                    )

                                    Spacer(modifier = Modifier.height(20.dp))

                                    Button(
                                        onClick = { viewModel.handleForgotPassword() },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(50.dp)
                                            .testTag("reset_button"),
                                        colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        if (viewModel.isAuthLoading.value) {
                                            CircularProgressIndicator(color = CyberBlack, modifier = Modifier.size(24.dp))
                                        } else {
                                            Text(
                                                text = strings.sendResetLink,
                                                color = CyberBlack,
                                                fontWeight = FontWeight.Bold,
                                                fontFamily = FontFamily.Monospace,
                                                letterSpacing = 1.sp
                                            )
                                        }
                                    }
                                }
                                3 -> { // MOBILE_SIGN_IN
                                    OutlinedTextField(
                                        value = viewModel.authPhone.value,
                                        onValueChange = { viewModel.authPhone.value = it },
                                        label = { Text("Enter Mobile Phone Number", fontSize = 13.sp) },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                        leadingIcon = { Icon(Icons.Default.PhoneAndroid, null, tint = NeonCyan) },
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = NeonCyan,
                                            unfocusedBorderColor = CyberLightGray,
                                            focusedTextColor = Color.White,
                                            unfocusedTextColor = Color.White
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("login_phone_input")
                                    )

                                    Spacer(modifier = Modifier.height(20.dp))

                                    Button(
                                        onClick = { viewModel.handleMobileVerificationInit() },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(50.dp)
                                            .testTag("phone_ingress_button"),
                                        colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        if (viewModel.isAuthLoading.value) {
                                            CircularProgressIndicator(color = CyberBlack, modifier = Modifier.size(24.dp))
                                        } else {
                                            Text(
                                                text = "SEND EXPIRE LOCK SMS",
                                                color = CyberBlack,
                                                fontWeight = FontWeight.Bold,
                                                fontFamily = FontFamily.Monospace,
                                                letterSpacing = 1.sp
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(24.dp))

                            // Separator
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Spacer(modifier = Modifier.weight(1f).height(1.dp).background(CyberLightGray))
                                Text(
                                    text = " OAUTH KEYRING ",
                                    fontSize = 10.sp,
                                    color = TextMuted,
                                    fontFamily = FontFamily.Monospace
                                )
                                Spacer(modifier = Modifier.weight(1f).height(1.dp).background(CyberLightGray))
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // Google / Microsoft Integration Row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                // Google Sign In option
                                OutlinedButton(
                                    onClick = { viewModel.handleProviderLogin("GOOGLE") },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp)
                                        .testTag("google_login_button"),
                                    border = BorderStroke(1.dp, CyberLightGray),
                                    shape = RoundedCornerShape(8.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Hexagon,
                                        contentDescription = "Google Secure",
                                        tint = NeonCyan,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("GOOGLE", fontSize = 11.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                                }

                                // Microsoft Sign In option
                                OutlinedButton(
                                    onClick = { viewModel.handleProviderLogin("MICROSOFT") },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp)
                                        .testTag("microsoft_login_button"),
                                    border = BorderStroke(1.dp, CyberLightGray),
                                    shape = RoundedCornerShape(8.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.VpnKey,
                                        contentDescription = "Microsoft Secure",
                                        tint = NeonPurple,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("MICROSOFT", fontSize = 11.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // Bottom Navigation helpers to toggle forms
                            Box(
                                modifier = Modifier.fillMaxWidth(),
                                contentAlignment = Alignment.Center
                            ) {
                                when (authMode.value) {
                                    0 -> { // LOG_IN
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(
                                                text = strings.createAccount,
                                                color = NeonPurple,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                fontFamily = FontFamily.Monospace,
                                                modifier = Modifier
                                                    .clickable {
                                                        viewModel.authError.value = null
                                                        authMode.value = 1
                                                    }
                                                    .padding(6.dp)
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = "LOG IN VIA MOBILE SMS",
                                                color = TextSecondary,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                fontFamily = FontFamily.Monospace,
                                                modifier = Modifier
                                                    .clickable {
                                                        viewModel.authError.value = null
                                                        authMode.value = 3
                                                    }
                                                    .padding(6.dp)
                                            )
                                        }
                                    }
                                    1 -> { // SIGN_UP
                                        Text(
                                            text = strings.alreadyHaveAccount,
                                            color = NeonCyan,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = FontFamily.Monospace,
                                            modifier = Modifier
                                                .clickable {
                                                    viewModel.authError.value = null
                                                    authMode.value = 0
                                                }
                                                .padding(6.dp)
                                        )
                                    }
                                    2 -> { // FORGOT_PASSWORD
                                        Text(
                                            text = strings.backToLogin,
                                            color = TextSecondary,
                                            fontSize = 13.sp,
                                            fontFamily = FontFamily.Monospace,
                                            modifier = Modifier
                                                .clickable {
                                                    viewModel.authError.value = null
                                                    authMode.value = 0
                                                }
                                                .padding(6.dp)
                                        )
                                    }
                                    3 -> { // MOBILE_SIGN_IN
                                        Text(
                                            text = "BACK TO TERMINAL PORTAL",
                                            color = TextSecondary,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = FontFamily.Monospace,
                                            modifier = Modifier
                                                .clickable {
                                                    viewModel.authError.value = null
                                                    authMode.value = 0
                                                }
                                                .padding(6.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Footer decoration
                Text(
                    text = "VAULT SECURED BY AES-GCM 256 BIT KEY SPECIFICATION",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.sp,
                    color = TextMuted,
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            }
        }
    }
}
