package com.example.ui.components

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.ui.theme.DudiRedBorder
import com.example.ui.theme.DudiRedContainer
import com.example.ui.theme.DudiRedPrimary

@Composable
fun DudiHeader(
    onOpenRemoteConfig: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenPrivacy: () -> Unit,
    onOpenProfile: () -> Unit,
    historyCount: Int,
    isCloudSynced: Boolean,
    devModeUnlocked: Boolean,
    onDevModeChanged: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var logoTapCount by remember { mutableStateOf(0) }
    var lastTapTimestamp by remember { mutableStateOf(0L) }
    var showPasswordDialog by remember { mutableStateOf(false) }
    var emailInput by remember { mutableStateOf("") }
    var passwordInput by remember { mutableStateOf("") }
    var showDonateDialog by remember { mutableStateOf(false) }

    val infiniteTransition = rememberInfiniteTransition(label = "HeaderBorder")
    val borderRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sweepRotation"
    )

    val sweepBrush = remember {
        Brush.sweepGradient(
            colors = listOf(
                Color(0xFFDC2626), // Deep Dudi Red
                Color(0xFFFCA5A5), // Glowing Pastel Rose
                Color(0xFFFEF2F2), // Pure Light Glow
                Color(0xFFDC2626)  // Close loop
            )
        )
    }

    if (showPasswordDialog) {
        AlertDialog(
            onDismissRequest = { 
                showPasswordDialog = false
                emailInput = ""
                passwordInput = "" 
            },
            title = {
                Text(
                    text = "Unlock Admin Developer Panel 🔒",
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = DudiRedPrimary
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Authorized Admin Verification Required:",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = emailInput,
                        onValueChange = { emailInput = it },
                        label = { Text("Developer Email") },
                        singleLine = true,
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                            keyboardType = androidx.compose.ui.text.input.KeyboardType.Email
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = passwordInput,
                        onValueChange = { passwordInput = it },
                        label = { Text("Developer Password") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val sanitizedEmail = emailInput.trim().lowercase()
                        if (sanitizedEmail == "vikramdudi99505@gmail.com" && passwordInput == "dudi99505") {
                            onDevModeChanged(true)
                            showPasswordDialog = false
                            emailInput = ""
                            passwordInput = ""
                            Toast.makeText(context, "Admin Developer Mode Unlocked! 🔓", Toast.LENGTH_LONG).show()
                        } else {
                            Toast.makeText(context, "Unauthorized Credentials!", Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DudiRedPrimary)
                ) {
                    Text("Unlock")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { 
                        showPasswordDialog = false
                        emailInput = ""
                        passwordInput = "" 
                    }
                ) {
                    Text("Cancel", color = MaterialTheme.colorScheme.outline)
                }
            }
        )
    }

    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        shadowElevation = 2.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            // Official Luxury 3D Logo + App Name + Pro Offline Badge (ALL STYLED PREMIUM RED)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(38.dp)
                        .clickable {
                            val now = System.currentTimeMillis()
                            if (now - lastTapTimestamp > 2500) {
                                logoTapCount = 1
                            } else {
                                logoTapCount++
                            }
                            lastTapTimestamp = now

                            if (logoTapCount >= 5) {
                                logoTapCount = 0
                                if (!devModeUnlocked) {
                                    showPasswordDialog = true
                                } else {
                                    onDevModeChanged(false)
                                    Toast.makeText(context, "Developer Mode Locked 🔒", Toast.LENGTH_SHORT).show()
                                }
                            }
                        }
                ) {
                    DudiOfficialLogo(
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Animated Glowing "Running Line Border" Box for App Title Name
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .drawBehind {
                            rotate(borderRotation) {
                                drawCircle(
                                    brush = sweepBrush,
                                    radius = size.maxDimension
                                )
                            }
                        }
                        .padding(1.5.dp) // Glow line thickness
                        .background(MaterialTheme.colorScheme.surface) // Mask middle
                        .clip(RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Dudi",
                            fontWeight = FontWeight.Black,
                            fontSize = 13.5.sp,
                            color = DudiRedPrimary
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "PDF",
                            fontWeight = FontWeight.Black,
                            fontSize = 13.5.sp,
                            color = DudiRedPrimary
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "Editor",
                            fontWeight = FontWeight.Black,
                            fontSize = 13.5.sp,
                            color = DudiRedPrimary
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        // Premium PRO badge in solid red
                        Surface(
                            color = DudiRedPrimary,
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = "PRO",
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                            )
                        }
                    }
                }
            }

            // Top-Bar Actions: Beautiful Premium Donate Button & Profile Details
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // Header Donate Button ❤️ (As requested: "upr donate butotn ho header pe donate aur vo logo")
                Button(
                    onClick = { showDonateDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = DudiRedPrimary),
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                    modifier = Modifier
                        .height(30.dp)
                        .testTag("btn_header_donate")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Favorite,
                            contentDescription = "Donate",
                            tint = Color.White,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Donate", fontSize = 11.sp, fontWeight = FontWeight.Black, color = Color.White)
                    }
                }

                // Profile Dialog Icon (Allows guest statistics check & has donation inside!)
                IconButton(
                    onClick = onOpenProfile,
                    modifier = Modifier
                        .size(32.dp)
                        .testTag("btn_header_profile")
                ) {
                    Icon(
                        imageVector = Icons.Default.AccountCircle,
                        contentDescription = "Profile",
                        tint = DudiRedPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                }

                // Dev Remote Config Toggle
                if (devModeUnlocked) {
                    IconButton(
                        onClick = onOpenRemoteConfig,
                        modifier = Modifier
                            .size(32.dp)
                            .testTag("btn_header_remote_config")
                    ) {
                        Icon(
                            imageVector = Icons.Default.CloudSync,
                            contentDescription = "Firebase Remote Config",
                            tint = if (isCloudSynced) DudiRedPrimary else MaterialTheme.colorScheme.outline,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }
    }

    // Modal Donation dialog trigger
    if (showDonateDialog) {
        DonationDialog(onDismiss = { showDonateDialog = false })
    }
}
