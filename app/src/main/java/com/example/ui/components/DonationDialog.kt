package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Coffee
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.DudiRedPrimary

@Composable
fun DonationDialog(
    onDismiss: () -> Unit
) {
    val context = LocalContext.current

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(20.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Support Dudi PDF Editor ❤️",
                    fontWeight = FontWeight.Black,
                    fontSize = 18.sp,
                    color = DudiRedPrimary
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close")
                }
            }
        },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
            ) {
                Text(
                    text = "We build 100% offline, privacy-first, open utilities with zero cloud tracking and zero subscription fees. If Dudi PDF has helped your workflow, consider supporting our ongoing development!",
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Option 1: Buy Me a Coffee (Web Link)
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFDD00)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            try {
                                val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://buymeacoffee.com/dudipdfeditor.in"))
                                context.startActivity(browserIntent)
                            } catch (e: Exception) {
                                Toast.makeText(context, "Could not open browser", Toast.LENGTH_SHORT).show()
                            }
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp).fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Coffee,
                            contentDescription = "Buy Me A Coffee",
                            tint = Color.Black,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Buy Me A Coffee ☕",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = Color.Black
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Option 2: UPI Payment App Launch Intent
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF0FDF4)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.5.dp, Color(0xFF22C55E), RoundedCornerShape(12.dp))
                        .clickable {
                            val upiId = "jagdishdudi995051@ybl"
                            val upiUri = "upi://pay?pa=$upiId&pn=Dudi%20PDF%20Editor&tn=Donate%20to%20Dudi%20PDF&cu=INR"
                            try {
                                val upiIntent = Intent(Intent.ACTION_VIEW, Uri.parse(upiUri))
                                context.startActivity(upiIntent)
                            } catch (e: Exception) {
                                // Fallback: copy to clipboard
                                try {
                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? android.content.ClipboardManager
                                    if (clipboard != null) {
                                        val clip = android.content.ClipData.newPlainText("UPI ID", upiId)
                                        clipboard.setPrimaryClip(clip)
                                        Toast.makeText(context, "No UPI apps found! UPI ID copied to clipboard: $upiId", Toast.LENGTH_LONG).show()
                                    } else {
                                        Toast.makeText(context, "UPI ID: $upiId", Toast.LENGTH_LONG).show()
                                    }
                                } catch (_: Exception) {
                                    Toast.makeText(context, "UPI ID: $upiId", Toast.LENGTH_LONG).show()
                                }
                            }
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp).fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.QrCode,
                            contentDescription = "UPI Payment",
                            tint = Color(0xFF15803D),
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Pay via UPI App (GPay/PhonePe) ⚡",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = Color(0xFF166534)
                            )
                            Text(
                                text = "ID: jagdishdudi995051@ybl",
                                fontSize = 10.5.sp,
                                color = Color(0xFF15803D)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = DudiRedPrimary, fontWeight = FontWeight.Bold)
            }
        }
    )
}
