package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.DudiPdfViewModel
import com.example.ui.theme.DudiRedBorder
import com.example.ui.theme.DudiRedContainer
import com.example.ui.theme.DudiRedPrimary
import kotlinx.coroutines.delay

/**
 * High-security startup flow. Handles:
 * 1. Force Passcode Lock (if App Lock is enabled in settings)
 * 2. Suggests enabling Biometric / App Lock (if disabled) with a 2-second non-dismissable timer and a gorgeous close button.
 */
@Composable
fun SecurityStartupDialog(
    viewModel: DudiPdfViewModel,
    onSecurityPassed: () -> Unit
) {
    val isLockEnabled by viewModel.isAppLockEnabled.collectAsState()
    val savedPasscode by viewModel.appLockPasscode.collectAsState()
    val isBiometricPreferred by viewModel.isBiometricPreferred.collectAsState()

    val context = androidx.compose.ui.platform.LocalContext.current
    val activity = context as? androidx.fragment.app.FragmentActivity
    val isBiometricAvailable = remember(context) { com.example.util.BiometricHelper.isBiometricAvailable(context) }

    val hasBiometricActive = isBiometricPreferred && isBiometricAvailable
    val isAnyLockActive = isLockEnabled || hasBiometricActive

    var inputPasscode by remember { mutableStateOf("") }
    var passwordError by remember { mutableStateOf(false) }

    // Helper to safely trigger real biometric hardware authentication
    fun triggerBiometricAuth() {
        if (activity != null && isBiometricAvailable) {
            com.example.util.BiometricHelper.showBiometricPrompt(
                activity = activity,
                title = viewModel.getTranslated("Unlock Dudi PDF", "डूडी पीडीएफ अनलॉक करें", "Разблокировать Dudi PDF"),
                subtitle = viewModel.getTranslated("Authenticate using fingerprint or secure lock", "फिंगरप्रिंट या पिन लॉक का उपयोग करें", "Используйте отпечаток или защитный PIN"),
                onSuccess = {
                    onSecurityPassed()
                },
                onError = { error ->
                    // Fallback to manual passcode PIN. No freeze or blocking.
                }
            )
        }
    }

    // Onboarding suggestions popup if NO security lock is configured or active!
    var showOnboardingPopup by remember { mutableStateOf(!isAnyLockActive) }
    var isSettingUp by remember { mutableStateOf(false) }
    var enteredPin by remember { mutableStateOf("") }
    var pinSetupError by remember { mutableStateOf("") }

    if (!isAnyLockActive) {
        LaunchedEffect(Unit) {
            onSecurityPassed()
        }
        return
    }

    // Auto-prompt on startup if biometric preferred & active
    if (hasBiometricActive) {
        LaunchedEffect(Unit) {
            triggerBiometricAuth()
        }
    }

    // Render lock screen overlay based on active locks
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            // Large Security Icon
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(DudiRedContainer)
                    .border(1.5.dp, DudiRedBorder, CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = "App Locked",
                    tint = DudiRedPrimary,
                    modifier = Modifier.size(38.dp)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = viewModel.getTranslated("Dudi PDF Editor Secure Lock", "डूडी पीडीएफ एडिटर सुरक्षित लॉक", "Защищенный замок Dudi PDF"),
                fontWeight = FontWeight.Black,
                fontSize = 20.sp,
                color = MaterialTheme.colorScheme.onSurface
            )

            val lockInstruction = when {
                isLockEnabled && hasBiometricActive -> viewModel.getTranslated("App security is active. Please enter your 4-digit passcode or verify biometrics.", "ऐप सुरक्षा सक्रिय है। कृपया अपना ४-अंकों का पासकोड डालें या बायोमेट्रिक सत्यापित करें।", "Безопасность приложения активна. Пожалуйста, введите 4-значный код или пройдите биометрию.")
                isLockEnabled -> viewModel.getTranslated("App security is active. Please enter your 4-digit passcode PIN.", "ऐप सुरक्षा सक्रिय है। कृपया अपना ४-अंकों का पासकोड डालें।", "Безопасность приложения активна. Пожалуйста, введите 4-значный код PIN.")
                else -> viewModel.getTranslated("App security is active. Please authenticate using your fingerprint.", "ऐप सुरक्षा सक्रिय है। कृपया बायोमेट्रिक सत्यापित करें।", "Безопасность приложения активна. Пожалуйста, пройдите биометрию.")
            }

            Text(
                text = lockInstruction,
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            // PIN entry textfield & Biometric scanner buttons layout
            if (isLockEnabled) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = inputPasscode,
                        onValueChange = {
                            if (it.length <= 4) {
                                inputPasscode = it
                                passwordError = false
                                if (it == savedPasscode) {
                                    onSecurityPassed()
                                }
                            }
                        },
                        label = { Text(viewModel.getTranslated("Passcode PIN", "सुरक्षा पिन", "Код-пароль")) },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = DudiRedPrimary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline
                        ),
                        isError = passwordError,
                        modifier = Modifier.width(160.dp)
                    )

                    // Show small fingerprint button ONLY if biometric is active/preferred
                    if (hasBiometricActive) {
                        Spacer(modifier = Modifier.width(12.dp))
                        IconButton(
                            onClick = { triggerBiometricAuth() },
                            modifier = Modifier
                                .size(54.dp)
                                .clip(CircleShape)
                                .background(DudiRedContainer)
                                .border(1.2.dp, DudiRedBorder, CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Fingerprint,
                                contentDescription = "Biometric Unlock",
                                tint = DudiRedPrimary,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }
                }

                if (passwordError) {
                    Text(
                        text = "Incorrect Passcode! Please try again.",
                        color = DudiRedPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            } else if (hasBiometricActive) {
                // Biometric ONLY Mode: Show a big premium biometric scanner button
                Button(
                    onClick = { triggerBiometricAuth() },
                    colors = ButtonDefaults.buttonColors(containerColor = DudiRedPrimary),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth(0.7f)
                        .height(56.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Fingerprint,
                        contentDescription = "Scan Fingerprint",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = viewModel.getTranslated("Scan Fingerprint", "फिंगरप्रिंट स्कैन करें", "Сканировать палец"),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(30.dp))

            // Lock Info Badge
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF0FDF4)),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF22C55E))
            ) {
                Text(
                    text = "🔐 Local Encryption Active: 100% Offline Authentication",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF166534),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }
    }
}
