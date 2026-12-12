package com.example.ui.components

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.RemoteConfigData
import com.example.ui.theme.DudiRedBorder
import com.example.ui.theme.DudiRedPrimary

@Composable
fun RemoteConfigInspectorDialog(
    config: RemoteConfigData,
    onSyncFromCloud: ((Boolean, String) -> Unit) -> Unit,
    onApplyOverride: (
        announcement: String,
        bannerEnabled: Boolean,
        adProvider: String,
        bannerAdId: String,
        interstitialAdId: String,
        monetization: Boolean,
        showAd: Boolean,
        buttonText: String
    ) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var isSyncing by remember { mutableStateOf(false) }
    var syncResultMsg by remember { mutableStateOf<String?>(null) }

    // Editable fields for simulation
    var editAnnouncement by remember(config.bannerAnnouncement) { mutableStateOf(config.bannerAnnouncement) }
    var editBannerEnabled by remember(config.bannerEnabled) { mutableStateOf(config.bannerEnabled) }
    var editAdProvider by remember(config.adNetworkProvider) { mutableStateOf(config.adNetworkProvider) }
    var editBannerAdId by remember(config.adBannerUnitId) { mutableStateOf(config.adBannerUnitId) }
    var editInterstitialAdId by remember(config.adInterstitialUnitId) { mutableStateOf(config.adInterstitialUnitId) }
    var editMonetization by remember(config.monetizationEnabled) { mutableStateOf(config.monetizationEnabled) }
    var editShowAd by remember(config.showAd) { mutableStateOf(config.showAd) }
    var editButtonText by remember(config.buttonText) { mutableStateOf(config.buttonText) }

    var isEditMode by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.5.dp, DudiRedBorder, RoundedCornerShape(18.dp))
                .testTag("dialog_remote_config_inspector")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                // Header
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(DudiRedPrimary.copy(alpha = 0.12f))
                        ) {
                            Icon(
                                imageVector = Icons.Default.CloudSync,
                                contentDescription = null,
                                tint = DudiRedPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Firebase Auto-Update",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Cloud Remote Config Machine",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // Cloud state badge
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (config.isCloudConnected) Color(0xFFDCFCE7) else Color(0xFFFEF3C7))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = if (config.isCloudConnected) "LIVE CLOUD" else "LOCAL CACHE",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (config.isCloudConnected) Color(0xFF15803D) else Color(0xFFB45309)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Firebase Cloud Project Card
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFFEFF6FF),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFBFDBFE)),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.CloudDone,
                                contentDescription = null,
                                tint = Color(0xFF1D4ED8),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Firebase Project: dudi-pdf-editor",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1E40AF)
                            )
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = "Project # 1022694396732 • Package: com.dudipdf.editor",
                            fontSize = 10.5.sp,
                            color = Color(0xFF2563EB)
                        )
                        Text(
                            text = "google-services.json verified & active in app",
                            fontSize = 10.sp,
                            color = Color(0xFF15803D),
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                // Sync Status Box
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            text = "Status: ${config.lastSyncStatus}",
                            fontSize = 11.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (syncResultMsg != null) {
                            Text(
                                text = syncResultMsg!!,
                                fontSize = 11.sp,
                                color = DudiRedPrimary,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Section 1: UI Text & Announcement Banner
                Text(
                    text = "DYNAMIC UI CONFIGURATION",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = DudiRedPrimary,
                    letterSpacing = 0.6.sp
                )
                Spacer(modifier = Modifier.height(8.dp))

                if (isEditMode) {
                    OutlinedTextField(
                        value = editAnnouncement,
                        onValueChange = { editAnnouncement = it },
                        label = { Text("Announcement Banner Text") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Show Announcement Banner", fontSize = 13.sp)
                        Switch(
                            checked = editBannerEnabled,
                            onCheckedChange = { editBannerEnabled = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = DudiRedPrimary)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = editButtonText,
                        onValueChange = { editButtonText = it },
                        label = { Text("Main Action Button Text (button_text)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Show Automatic AdMob Ad (show_ad)", fontSize = 13.sp)
                        Switch(
                            checked = editShowAd,
                            onCheckedChange = { editShowAd = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = DudiRedPrimary)
                        )
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = "Announcement Text:",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = config.bannerAnnouncement,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Banner Display: ${if (config.bannerEnabled) "Visible" else "Hidden"}",
                                fontSize = 11.sp,
                                color = DudiRedPrimary
                            )
                            HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
                            Text(
                                text = "Main Action Button Text (button_text):",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = config.buttonText,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = DudiRedPrimary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Automatic AdMob Ad (show_ad): ${if (config.showAd) "ENABLED (Ad Auto-Displays)" else "DISABLED (Ad Hidden)"}",
                                fontSize = 11.sp,
                                color = if (config.showAd) Color(0xFF15803D) else Color(0xFF64748B),
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Section 2: Ad Network Monetization Placement
                Text(
                    text = "AD NETWORK MONETIZATION (CLOUD SWAP)",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = DudiRedPrimary,
                    letterSpacing = 0.6.sp
                )
                Spacer(modifier = Modifier.height(8.dp))

                if (isEditMode) {
                    OutlinedTextField(
                        value = editAdProvider,
                        onValueChange = { editAdProvider = it },
                        label = { Text("Ad Network Provider") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = editBannerAdId,
                        onValueChange = { editBannerAdId = it },
                        label = { Text("Banner Placement ID") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = editInterstitialAdId,
                        onValueChange = { editInterstitialAdId = it },
                        label = { Text("Interstitial Placement ID") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Monetization Active", fontSize = 13.sp)
                        Switch(
                            checked = editMonetization,
                            onCheckedChange = { editMonetization = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = DudiRedPrimary)
                        )
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Provider:", fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(config.adNetworkProvider, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                            }
                            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Banner ID:", fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(config.adBannerUnitId.take(20) + "...", fontSize = 11.5.sp)
                            }
                            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Interstitial ID:", fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(config.adInterstitialUnitId.take(20) + "...", fontSize = 11.5.sp)
                            }
                            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Monetization State:", fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(if (config.monetizationEnabled) "Active" else "Standby / Test", fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = DudiRedPrimary)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Actions: Fetch from Cloud / Edit Simulation
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (!isEditMode) {
                        Button(
                            onClick = {
                                isSyncing = true
                                onSyncFromCloud { success, msg ->
                                    isSyncing = false
                                    syncResultMsg = msg
                                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                }
                            },
                            enabled = !isSyncing,
                            colors = ButtonDefaults.buttonColors(containerColor = DudiRedPrimary),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .testTag("btn_fetch_remote_config")
                        ) {
                            if (isSyncing) {
                                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Connecting to Firebase Cloud...")
                            } else {
                                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Fetch & Activate Cloud Config")
                            }
                        }

                        OutlinedButton(
                            onClick = { isEditMode = true },
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp)
                                .testTag("btn_edit_remote_config_simulation")
                        ) {
                            Icon(Icons.Default.Tune, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Test Live Parameter Swap (Simulate Console)")
                        }
                    } else {
                        Button(
                            onClick = {
                                onApplyOverride(
                                    editAnnouncement,
                                    editBannerEnabled,
                                    editAdProvider,
                                    editBannerAdId,
                                    editInterstitialAdId,
                                    editMonetization,
                                    editShowAd,
                                    editButtonText
                                )
                                isEditMode = false
                                Toast.makeText(context, "Parameters applied instantly!", Toast.LENGTH_SHORT).show()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = DudiRedPrimary),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                        ) {
                            Icon(Icons.Default.CloudDone, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Save & Apply Hot-Update Now")
                        }

                        OutlinedButton(
                            onClick = { isEditMode = false },
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp)
                        ) {
                            Text("Cancel")
                        }
                    }

                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                    ) {
                        Text("Close")
                    }
                }
            }
        }
    }
}
