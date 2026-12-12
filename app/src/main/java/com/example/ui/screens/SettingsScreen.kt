package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.DudiPdfViewModel
import com.example.util.AppLanguage
import com.example.ui.components.DonationDialog
import com.example.ui.components.PrivacyDialog
import com.example.ui.theme.DudiRedBorder
import com.example.ui.theme.DudiRedContainer
import com.example.ui.theme.DudiRedPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: DudiPdfViewModel,
    onOpenArticle: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    // State bindings
    val isDark by viewModel.isDarkTheme.collectAsState()
    val appLang by viewModel.appLanguage.collectAsState()
    val isLockEnabled by viewModel.isAppLockEnabled.collectAsState()
    val currentPasscode by viewModel.appLockPasscode.collectAsState()
    val isBiometricPreferred by viewModel.isBiometricPreferred.collectAsState()
    val isBiometricAvailable = remember(context) { com.example.util.BiometricHelper.isBiometricAvailable(context) }

    var showDonateDialog by remember { mutableStateOf(false) }
    var showPasscodeEditor by remember { mutableStateOf(false) }
    var newPasscodeInput by remember { mutableStateOf("") }

    var langDropdownExpanded by remember { mutableStateOf(false) }
    var themeDropdownExpanded by remember { mutableStateOf(false) }

    // Multi-Language translation map helper
    fun t(en: String, hi: String, ru: String): String {
        return viewModel.getTranslated(en, hi, ru)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(t("App Settings & Security", "सेटिंग्स और सुरक्षा", "Настройки и Безопасность"), fontWeight = FontWeight.Black, fontSize = 18.sp, color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DudiRedPrimary)
            )
        },
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(scrollState)
                .padding(16.dp)
        ) {
            // --- 2. SECURITY HUB SECTION (APP LOCK) ---
            Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.2.dp, DudiRedBorder, RoundedCornerShape(16.dp))
                .padding(bottom = 16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Security, contentDescription = null, tint = DudiRedPrimary, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = t("Privacy App Lock Center", "गोपनीयता ऐप लॉक केंद्र", "Центр защиты конфиденциальности"),
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = DudiRedPrimary
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Toggle Lock Enable
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = t("Enable Security Passcode", "सुरक्षा पासकोड चालू करें", "Включить пароль безопасности"),
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp
                        )
                        Text(
                            text = t("Requires 4-digit PIN upon app start", "ऐप खुलने पर ४-अंकों का पिन मांगेगा", "Требовать 4-значный PIN при запуске"),
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = isLockEnabled,
                        onCheckedChange = { viewModel.setAppLockEnabled(it) },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = DudiRedPrimary)
                    )
                }

                if (isLockEnabled) {
                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

                    // Change PIN Settings
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column {
                            Text(
                                text = t("App Lock Passcode PIN", "ऐप लॉक सुरक्षा पिन", "PIN-код блокировки приложения"),
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp
                            )
                            Text(
                                text = "${t("Current PIN", "वर्तमान पिन", "Текущий PIN")}: $currentPasscode",
                                fontSize = 11.sp,
                                color = Color(0xFF15803D),
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Button(
                            onClick = { showPasscodeEditor = true },
                            colors = ButtonDefaults.buttonColors(containerColor = DudiRedPrimary),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(t("Change PIN 🔑", "पिन बदलें 🔑", "Изменить PIN 🔑"), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

                    // Biometric Preference Row
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = t("Biometric Fingerprint Unlock", "बायोमेट्रिक फिंगरप्रिंट लॉक", "Биометрическая разблокировка"),
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp
                            )
                            Text(
                                text = if (isBiometricAvailable) {
                                    t("Use finger sensors or device credentials to unlock instantly", "तुरंत अनलॉक करने के लिए फिंगर सेंसर या पिन का उपयोग करें", "Использовать сканер пальца или PIN-код для входа")
                                } else {
                                    t("No biometric sensors enrolled or available on this phone", "इस फ़ोन पर कोई बायोमेट्रिक सेंसर नामांकित नहीं है", "Биометрические датчики отсутствуют или не настроены")
                                },
                                fontSize = 11.sp,
                                color = if (isBiometricAvailable) MaterialTheme.colorScheme.onSurfaceVariant else DudiRedPrimary
                            )
                        }
                        Switch(
                            checked = isBiometricPreferred && isBiometricAvailable,
                            onCheckedChange = { viewModel.setBiometricPreferred(it) },
                            enabled = isBiometricAvailable,
                            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = DudiRedPrimary)
                        )
                    }
                }
            }
        }

        // --- 3. MULTI-LANGUAGE SELECTOR SECTION (Dropdown Selector) ---
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
                .padding(bottom = 16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Language, contentDescription = null, tint = DudiRedPrimary, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = t("App Language", "ऐप की भाषा", "Язык Приложения"),
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Box(modifier = Modifier.fillMaxWidth()) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { langDropdownExpanded = true }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                        ) {
                            Text(
                                text = appLang.displayName,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Icon(
                                imageVector = Icons.Default.ArrowDropDown,
                                contentDescription = "Expand",
                                tint = DudiRedPrimary
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = langDropdownExpanded,
                        onDismissRequest = { langDropdownExpanded = false },
                        modifier = Modifier.fillMaxWidth(0.85f).background(MaterialTheme.colorScheme.surface)
                    ) {
                        AppLanguage.values().forEach { lang ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = lang.displayName,
                                        fontSize = 13.5.sp,
                                        fontWeight = if (appLang == lang) FontWeight.ExtraBold else FontWeight.Medium,
                                        color = if (appLang == lang) DudiRedPrimary else MaterialTheme.colorScheme.onSurface
                                    )
                                },
                                onClick = {
                                    viewModel.changeLanguage(lang)
                                    langDropdownExpanded = false
                                }
                            )
                        }
                    }
                }
            }
        }

        // --- 4. THEME & APPEARANCE HUB (Dropdown Selector) ---
        val themeMode by viewModel.themeMode.collectAsState()
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.2.dp, DudiRedBorder, RoundedCornerShape(16.dp))
                .padding(bottom = 16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Palette, contentDescription = null, tint = DudiRedPrimary, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = t("Select Color Theme", "रंग थीम चुनें", "Выберите Тему Оформления"),
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = t("Choose your favorite accent color and dark mode styling:", "अपनी पसंदीदा थीम और डार्क मोड चुनें:", "Выберите акцентный цвет и темную тему:"),
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(12.dp))

                Box(modifier = Modifier.fillMaxWidth()) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { themeDropdownExpanded = true }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(18.dp)
                                        .clip(CircleShape)
                                        .background(themeMode.primaryColor)
                                        .border(1.dp, Color.White, CircleShape)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = when (appLang) {
                                        AppLanguage.EN -> themeMode.titleEn
                                        AppLanguage.HI -> themeMode.titleHi
                                        AppLanguage.RU -> themeMode.titleRu
                                        else -> themeMode.titleEn
                                    },
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Icon(
                                imageVector = Icons.Default.ArrowDropDown,
                                contentDescription = "Expand",
                                tint = DudiRedPrimary
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = themeDropdownExpanded,
                        onDismissRequest = { themeDropdownExpanded = false },
                        modifier = Modifier.fillMaxWidth(0.85f).background(MaterialTheme.colorScheme.surface)
                    ) {
                        for (tm in com.example.ui.theme.AppThemeMode.entries) {
                            DropdownMenuItem(
                                leadingIcon = {
                                    Box(
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clip(CircleShape)
                                            .background(tm.primaryColor)
                                            .border(1.dp, Color.White, CircleShape)
                                    )
                                },
                                text = {
                                    val name = when (appLang) {
                                        AppLanguage.EN -> tm.titleEn
                                        AppLanguage.HI -> tm.titleHi
                                        AppLanguage.RU -> tm.titleRu
                                        else -> tm.titleEn
                                    }
                                    Text(
                                        text = "$name (${if (tm.isDark) "Dark" else "Light"})",
                                        fontSize = 13.5.sp,
                                        fontWeight = if (themeMode == tm) FontWeight.ExtraBold else FontWeight.Medium,
                                        color = if (themeMode == tm) DudiRedPrimary else MaterialTheme.colorScheme.onSurface
                                    )
                                },
                                onClick = {
                                    viewModel.setThemeMode(tm)
                                    themeDropdownExpanded = false
                                }
                            )
                        }
                    }
                }
            }
        }

        // --- 5. DONATE & SUPPORT HUB ---
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF2F2)),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.5.dp, DudiRedPrimary, RoundedCornerShape(16.dp))
                .padding(bottom = 16.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(16.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Favorite,
                    contentDescription = null,
                    tint = DudiRedPrimary,
                    modifier = Modifier.size(32.dp)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = t("Support Dudi PDF Development", "Dudi PDF विकास का समर्थन करें", "Поддержите развитие Dudi PDF"),
                    fontWeight = FontWeight.Black,
                    fontSize = 15.sp,
                    color = Color(0xFF991B1B)
                )
                Button(
                    onClick = { showDonateDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = DudiRedPrimary),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                ) {
                    Text(t("❤️ Donate / Support Development", "❤️ डोनेट और सपोर्ट करें", "❤️ Поддержать Проект"), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }
        
        // --- CONTACT SUPPORT ---
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp)).padding(bottom = 20.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(t("Contact Support", "संपर्क करें", "Связаться с поддержкой"), fontWeight = FontWeight.Bold, fontSize = 15.sp, color = DudiRedPrimary)
                Spacer(modifier = Modifier.height(8.dp))
                Text("info@dudipdfeditor.in", fontSize = 12.sp)
                Text("contact@dudipdfeditor.in", fontSize = 12.sp)
                Text("+91 8278667192", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }

        // --- 6. PRIVACY POLICY INFO BOX (Routes to Full-screen Article!) ---
        Button(
            onClick = { onOpenArticle("privacy") },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF1F5F9)),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.padding(4.dp)
            ) {
                Icon(Icons.Default.Shield, contentDescription = null, tint = Color(0xFF1E293B), modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = t("View Privacy & Guard Guarantees", "गोपनीयता नीति देखें", "Посмотреть Гарантии Конфиденциальности"),
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = Color(0xFF1E293B)
                )
            }
        }

        // Dialog Popups
        if (showDonateDialog) {
            DonationDialog(onDismiss = { showDonateDialog = false })
        }

        // PIN Change Editor Modal Dialog
        if (showPasscodeEditor) {
            AlertDialog(
                onDismissRequest = { showPasscodeEditor = false; newPasscodeInput = "" },
                title = { Text(t("Set Custom Passcode PIN", "कस्टम सुरक्षा पासकोड सेट करें", "Установить свой PIN-код"), fontWeight = FontWeight.Bold, fontSize = 16.sp) },
                text = {
                    Column {
                        Text(
                            text = t("Enter any 4-digit number PIN passcode to secure your PDF engines:", "अपने सुरक्षा लॉक के लिए कोई भी ४-अंकों का पिन दर्ज करें:", "Введите любой 4-значный PIN-код для защиты движка:"),
                            fontSize = 11.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        OutlinedTextField(
                            value = newPasscodeInput,
                            onValueChange = {
                                if (it.length <= 4 && it.all { char -> char.isDigit() }) {
                                    newPasscodeInput = it
                                }
                            },
                            label = { Text("4-Digit PIN") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (newPasscodeInput.length == 4) {
                                viewModel.setAppLockPasscode(newPasscodeInput)
                                showPasscodeEditor = false
                                newPasscodeInput = ""
                                Toast.makeText(context, t("Passcode Updated Successfully! 🔐", "पासकोड सफलतापूर्वक बदला गया! 🔐", "PIN-код успешно изменен! 🔐"), Toast.LENGTH_SHORT).show()
                            } else {
                                Toast.makeText(context, t("Please enter exactly 4 digits!", "कृपया ठीक ४ अंक दर्ज करें!", "Пожалуйста, введите ровно 4 цифры!"), Toast.LENGTH_SHORT).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = DudiRedPrimary)
                    ) {
                        Text(t("Save PIN", "पिन सहेजें", "Сохранить PIN"))
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showPasscodeEditor = false; newPasscodeInput = "" }) {
                        Text(t("Cancel", "रद्द करें", "Отмена"), color = MaterialTheme.colorScheme.outline)
                    }
                }
            )
        }
    }
}
}
