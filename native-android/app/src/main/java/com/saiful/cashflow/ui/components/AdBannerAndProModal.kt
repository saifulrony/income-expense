package com.saiful.cashflow.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.saiful.cashflow.data.remote.AdDto
import kotlinx.coroutines.delay

@Composable
fun NativeAdSlot(
    ad: AdDto?,
    onDismiss: () -> Unit
) {
    if (ad == null) return
    val context = LocalContext.current

    if (ad.displayFormat == "fullscreen_overlay" || ad.displayFormat == "popup_modal") {
        val totalSecs = (ad.autoCloseSeconds ?: 0).let { if (it > 0) it else 6 }
        var secsLeft by remember(ad.id) { mutableIntStateOf(totalSecs) }
        var skipWait by remember(ad.id) { mutableIntStateOf(ad.closeDelaySeconds ?: 0) }

        LaunchedEffect(ad.id) {
            while (secsLeft > 0) {
                delay(1000)
                secsLeft--
                if (skipWait > 0) skipWait--
            }
            onDismiss()
        }

        val progress = ((totalSecs - secsLeft).toFloat() / totalSecs.toFloat()).coerceIn(0f, 1f)

        Dialog(
            onDismissRequest = { if (skipWait <= 0) onDismiss() },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xEE020617))
            ) {
                // Top Progress Bar Loader indicating duration
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .align(Alignment.TopCenter),
                    color = Color(0xFF6366F1),
                    trackColor = Color.White.copy(alpha = 0.2f)
                )

                // Top Control Bar with Countdown & High-Contrast Close Icon
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 24.dp, start = 16.dp, end = 16.dp)
                        .align(Alignment.TopCenter),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = Color.Black.copy(alpha = 0.7f),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Text(
                            text = "Closes in ${secsLeft}s",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }

                    Button(
                        onClick = onDismiss,
                        enabled = skipWait <= 0,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = Color.Black
                        ),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        if (skipWait > 0) {
                            Text("Wait ${skipWait}s")
                        } else {
                            Text("Close", fontWeight = FontWeight.Bold)
                            Spacer(Modifier.width(4.dp))
                            Icon(Icons.Default.Close, contentDescription = "Close", modifier = Modifier.size(16.dp))
                        }
                    }
                }

                // Ad Card Content
                Card(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(24.dp)
                        .fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("SPONSORED", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFFD97706))
                        Text(ad.headline ?: ad.name ?: "Special Offer", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        if (!ad.description.isNullOrBlank()) {
                            Text(ad.description, style = MaterialTheme.typography.bodySmall)
                        }
                        if (!ad.targetUrl.isNullOrBlank()) {
                            Button(
                                onClick = {
                                    runCatching {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(ad.targetUrl)))
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(ad.buttonText ?: "Learn More")
                            }
                        }
                    }
                }
            }
        }
    } else {
        // Inline Banner
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("SPONSORED", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFFD97706))
                    Text(ad.headline ?: ad.name ?: "Sponsored Ad", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    if (!ad.description.isNullOrBlank()) {
                        Text(ad.description, fontSize = 11.sp, color = Color.Gray, maxLines = 2)
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Dismiss")
                }
            }
        }
    }
}

@Composable
fun UpgradeProDialog(
    isPro: Boolean,
    onActivatePro: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFFF59E0B)) },
        title = { Text("CashFlow Pro", fontWeight = FontWeight.ExtraBold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Full financial control, cloud sync & zero ads.")
                Text("• Zero Ads & Sponsored Banners")
                Text("• Unlimited Sub-Accounts & Budgets")
                Text("• All 8 Premium Themes & Export")
                if (isPro) {
                    Text("Status: PRO ACTIVE", fontWeight = FontWeight.Bold, color = Color(0xFF059669))
                }
            }
        },
        confirmButton = {
            if (!isPro) {
                Button(onClick = {
                    onActivatePro()
                    onDismiss()
                }) {
                    Text("Unlock Pro")
                }
            } else {
                Button(onClick = onDismiss) { Text("Done") }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}
