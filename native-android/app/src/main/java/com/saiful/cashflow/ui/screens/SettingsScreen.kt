package com.saiful.cashflow.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.saiful.cashflow.data.local.PrefsManager
import com.saiful.cashflow.ui.i18n.AppStrings
import kotlinx.coroutines.launch

data class ThemeMeta(
    val id: String,
    val name: String,
    val badge: String,
    val desc: String,
    val bg: Color,
    val surface: Color,
    val accent: Color
)

val RICH_THEMES = listOf(
    ThemeMeta("forest", "Forest Sheet", "Dribbble", "Deep forest emerald header & warm canvas", Color(0xFFF0FDF4), Color.White, Color(0xFF15803D)),
    ThemeMeta("volt", "Volt Neon", "Dribbble", "High-contrast dark slate with electric lime", Color(0xFF090D16), Color(0xFF131A26), Color(0xFF84CC16)),
    ThemeMeta("dark", "Dark Mode", "OLED", "Sleek dark fintech surfaces for night use", Color(0xFF080C14), Color(0xFF111827), Color(0xFF10B981)),
    ThemeMeta("light", "Light (Emerald)", "Classic", "Clean alabaster canvas with crisp borders", Color(0xFFF3F5F8), Color.White, Color(0xFF059669)),
    ThemeMeta("ocean", "Midnight Ocean", "Deep Blue", "Deep navy canvas with sky blue accents", Color(0xFF061523), Color(0xFF0C2338), Color(0xFF38BDF8)),
    ThemeMeta("amethyst", "Royal Amethyst", "Luxury", "Velvet violet surfaces & purple glow", Color(0xFF130B24), Color(0xFF1E1238), Color(0xFFA855F7)),
    ThemeMeta("sunset", "Sunset Coral", "Warm", "Warm peach backdrop with vibrant coral", Color(0xFFFFF7ED), Color.White, Color(0xFFEA580C)),
    ThemeMeta("system", "System Auto", "Adaptive", "Automatically matches device light/dark", Color(0xFFE2E8F0), Color.White, Color(0xFF059669))
)

data class NavStyleMeta(
    val id: String,
    val name: String,
    val badge: String,
    val desc: String
)

val NAV_STYLES = listOf(
    NavStyleMeta("floating", "Floating Pill", "Dribbble", "Elevated rounded floating dock with center (+)"),
    NavStyleMeta("curved_hole", "Curved Hole", "Flutter Nav", "Organic curved cutout cradling floating (+) orb"),
    NavStyleMeta("fab", "Raised FAB", "Classic", "Standard bottom tabs with raised center (+) orb"),
    NavStyleMeta("pill", "Active Pill", "Modern", "Capsule highlight around the active tab"),
    NavStyleMeta("indicator", "Top Indicator", "Linear", "Crisp emerald bar above the active tab"),
    NavStyleMeta("dot", "Minimal Dot", "Clean", "Icons only with a dot below the active tab"),
    NavStyleMeta("inout", "In / Out Dock", "Quick Entry", "Full-width Cash In & Cash Out action buttons"),
    NavStyleMeta("compact", "Compact Slim", "Minimal", "Ultra-slim bar for maximum screen space")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    prefs: PrefsManager,
    themeMode: String,
    bottomBarStyle: String,
    languageCode: String,
    isPro: Boolean,
    pendingSyncCount: Int,
    isSyncing: Boolean,
    onThemeChange: (String) -> Unit,
    onBottomBarStyleChange: (String) -> Unit,
    onLanguageChange: (String) -> Unit,
    onCurrencyChange: (String) -> Unit,
    onApiUrlChange: (String) -> Unit,
    onSetPin: (String?) -> Unit,
    onSyncNow: () -> Unit,
    onOpenProModal: () -> Unit,
    onExportJson: suspend () -> String,
    onLogout: () -> Unit
) {
    var apiUrlInput by remember { mutableStateOf(prefs.apiBaseUrl) }
    var showPinDialog by remember { mutableStateOf(false) }
    var showThemeSheet by remember { mutableStateOf(false) }
    var showNavStyleSheet by remember { mutableStateOf(false) }
    var pinInput by remember { mutableStateOf("") }
    var hasPin by remember { mutableStateOf(!prefs.securityPin.isNullOrBlank()) }
    var selectedCurrency by remember { mutableStateOf(prefs.currencyCode) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val activeThemeMeta = remember(themeMode) {
        RICH_THEMES.find { it.id == themeMode } ?: RICH_THEMES.last()
    }
    val activeNavMeta = remember(bottomBarStyle) {
        NAV_STYLES.find { it.id == bottomBarStyle } ?: NAV_STYLES.first()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // CashFlow Pro Banner
        Card(
            onClick = onOpenProModal,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A))
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Icon(Icons.Rounded.Star, contentDescription = null, tint = Color(0xFFF59E0B))
                    Column {
                        Text("CashFlow Pro", color = Color.White, fontWeight = FontWeight.ExtraBold)
                        Text(
                            text = if (isPro) "Active • Zero Ads" else "Full financial control, cloud sync & zero ads",
                            color = Color(0xFF94A3B8),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
                Text(
                    text = if (isPro) "ACTIVE" else "UPGRADE",
                    color = Color(0xFFFBBF24),
                    fontWeight = FontWeight.Black,
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }

        // Account Summary Card
        Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(prefs.userFullName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(
                    text = if (prefs.isGuestMode) "Guest Mode (Offline SQLite)" else prefs.userEmail,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Appearance Theme Card with Live Mini Preview Trigger (matching /settings#theme)
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .clickable { showThemeSheet = true },
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f))
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.weight(1f)) {
                    ThemeMiniThumbnail(activeThemeMeta, compact = true)
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.Palette, contentDescription = null, tint = Color(0xFF9333EA), modifier = Modifier.size(16.dp))
                            Text("Appearance Theme", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                        Text(activeThemeMeta.name, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
                        Text("8 Themes • Tap for live preview", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        // Bottom Navigation Style Card
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .clickable { showNavStyleSheet = true },
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f))
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier
                            .size(56.dp, 40.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.ViewCarousel, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    }
                    Column {
                        Text("Bottom Navigation Style", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(activeNavMeta.name, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
                        Text("8 Styles • Tap to customize dock", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        // Multi-language Selector
        Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Language & Native Numerals", fontWeight = FontWeight.Bold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(AppStrings.LANGUAGES) { (code, label) ->
                        FilterChip(selected = languageCode == code, onClick = { onLanguageChange(code) }, label = { Text(label) })
                    }
                }
            }
        }

        // Currency Selector
        Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Display Currency", fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("USD" to "$ USD", "BDT" to "৳ BDT", "EUR" to "€ EUR", "INR" to "₹ INR").forEach { (code, label) ->
                        FilterChip(
                            selected = selectedCurrency.equals(code, ignoreCase = true),
                            onClick = { selectedCurrency = code; onCurrencyChange(code) },
                            label = { Text(label) }
                        )
                    }
                }
            }
        }

        // Security PIN Lock
        Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(Icons.Rounded.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Column {
                        Text("4-Digit PIN Lock", fontWeight = FontWeight.Bold)
                        Text(if (hasPin) "Enabled" else "Off", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                if (hasPin) {
                    TextButton(onClick = { hasPin = false; onSetPin(null) }) { Text("Disable") }
                } else {
                    Button(onClick = { showPinDialog = true }) { Text("Set PIN") }
                }
            }
        }

        // Backup Export + Go Backend URL & Cloud Sync
        Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Cloud Sync & Backup", fontWeight = FontWeight.Bold)
                OutlinedTextField(value = apiUrlInput, onValueChange = { apiUrlInput = it }, label = { Text("Go API Base URL") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { onApiUrlChange(apiUrlInput.trim()) }) { Text("Save URL") }
                    Button(onClick = onSyncNow, enabled = !isSyncing) {
                        Icon(Icons.Rounded.CloudSync, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isSyncing) "Syncing..." else "Sync ($pendingSyncCount)")
                    }
                }
                OutlinedButton(
                    onClick = {
                        scope.launch {
                            val json = onExportJson()
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                putExtra(Intent.EXTRA_TEXT, json)
                                type = "application/json"
                            }
                            context.startActivity(Intent.createChooser(sendIntent, "Export CashFlow Backup"))
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Export JSON Backup")
                }
            }
        }

        OutlinedButton(
            onClick = onLogout,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
        ) {
            Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Sign Out", fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(92.dp))
    }

    if (showThemeSheet) {
        ModalBottomSheet(
            onDismissRequest = { showThemeSheet = false },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 24.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Appearance Theme", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                        Text("Live previews & instant switching", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    TextButton(onClick = { showThemeSheet = false }) { Text("Done", fontWeight = FontWeight.Bold) }
                }
                Spacer(Modifier.height(10.dp))
                LazyColumn(
                    modifier = Modifier.heightIn(max = 460.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(RICH_THEMES, key = { it.id }) { item ->
                        val selected = themeMode == item.id
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onThemeChange(item.id) },
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.09f) else MaterialTheme.colorScheme.background,
                            border = BorderStroke(
                                width = if (selected) 1.5.dp else 1.dp,
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
                            )
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                ThemeMiniThumbnail(item, compact = false)
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(item.name, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        Surface(shape = RoundedCornerShape(4.dp), color = item.accent.copy(alpha = 0.15f)) {
                                            Text(item.badge, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = item.accent, modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp))
                                        }
                                    }
                                    Text(item.desc, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                                    Spacer(Modifier.height(4.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                                        listOf(item.accent, item.surface, item.bg).forEach { c ->
                                            Box(Modifier.size(12.dp).clip(CircleShape).background(c).border(0.5.dp, Color.Gray.copy(alpha = 0.4f), CircleShape))
                                        }
                                        if (selected) {
                                            Spacer(Modifier.width(6.dp))
                                            Text("Active ✓", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showNavStyleSheet) {
        ModalBottomSheet(
            onDismissRequest = { showNavStyleSheet = false },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 24.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Bottom Navigation Style", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                        Text("Instant live dock switching", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    TextButton(onClick = { showNavStyleSheet = false }) { Text("Done", fontWeight = FontWeight.Bold) }
                }
                Spacer(Modifier.height(10.dp))
                LazyColumn(
                    modifier = Modifier.heightIn(max = 460.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(NAV_STYLES, key = { it.id }) { item ->
                        val selected = bottomBarStyle == item.id
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onBottomBarStyleChange(item.id) },
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.09f) else MaterialTheme.colorScheme.background,
                            border = BorderStroke(
                                width = if (selected) 1.5.dp else 1.dp,
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
                            )
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(item.name, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        Surface(shape = RoundedCornerShape(4.dp), color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)) {
                                            Text(item.badge, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp))
                                        }
                                    }
                                    Text(item.desc, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                if (selected) {
                                    Text("Active ✓", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showPinDialog) {
        AlertDialog(
            onDismissRequest = { showPinDialog = false },
            title = { Text("Set 4-Digit PIN") },
            text = {
                OutlinedTextField(
                    value = pinInput,
                    onValueChange = { if (it.length <= 4 && it.all { c -> c.isDigit() }) pinInput = it },
                    label = { Text("4-digit PIN") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (pinInput.length == 4) {
                            onSetPin(pinInput); hasPin = true; pinInput = ""; showPinDialog = false
                        }
                    },
                    enabled = pinInput.length == 4
                ) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showPinDialog = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun ThemeMiniThumbnail(theme: ThemeMeta, compact: Boolean) {
    val w = if (compact) 56.dp else 64.dp
    val h = if (compact) 40.dp else 54.dp
    Column(
        modifier = Modifier
            .size(w, h)
            .clip(RoundedCornerShape(8.dp))
            .background(theme.bg)
            .border(1.dp, Color.Gray.copy(alpha = 0.35f), RoundedCornerShape(8.dp))
            .padding(4.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(theme.accent)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(vertical = 3.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(theme.surface)
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            Box(Modifier.size(8.dp).clip(CircleShape).background(theme.accent))
        }
    }
}
