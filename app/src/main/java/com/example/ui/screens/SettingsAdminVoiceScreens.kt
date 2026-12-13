package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.ai.VoiceAiState
import com.example.data.LocalAppSettings
import com.example.ui.components.PhotoAsset
import com.example.ui.components.ThulirBadgeChip
import com.example.ui.components.ThulirCard
import com.example.ui.components.ThulirDestructivePillButton
import com.example.ui.components.ThulirOutlinedPillButton
import com.example.ui.components.ThulirPrimaryPillButton
import com.example.ui.components.ThulirSproutMark
import com.example.ui.components.ThulirTopBar
import com.example.ui.theme.CanvasWhite
import com.example.ui.theme.ForestGreenDeep
import com.example.ui.theme.LimeAccent
import com.example.ui.theme.LocalLanguage
import com.example.ui.theme.LocalThulirColors
import com.example.ui.theme.LocalTtsSpeaker
import com.example.ui.theme.TextCharcoal
import com.example.viewmodel.AdminQueueItem
import com.example.viewmodel.AdminReportItem

// -----------------------------------------------------------------------------
// 32a & 33 — Settings (+ Log out confirmation ModalBottomSheet)
// -----------------------------------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    settings: LocalAppSettings,
    isAdminUser: Boolean,
    onBack: () -> Unit,
    onToggleLanguage: () -> Unit,
    onToggleNotifications: (Boolean) -> Unit,
    onToggleDarkMode: (Boolean) -> Unit,
    onOpenOfflineData: () -> Unit,
    onOpenAdmin: () -> Unit,
    onReportProblem: (String) -> Unit,
    onConfirmLogout: () -> Unit
) {
    BackHandler(onBack = onBack)
    val colors = LocalThulirColors.current
    val lang = LocalLanguage.current
    val context = LocalContext.current

    var showLogoutSheet by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showHelpDialog by remember { mutableStateOf(false) }
    var showReportDialog by remember { mutableStateOf(false) }
    var reportText by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.warmSurface)
    ) {
        ThulirTopBar(
            title = if (lang == "ta") "அமைப்புகள்" else "Settings",
            onBack = onBack,
            listenText = "Settings. Change language between English and Tamil, turn on dark mode, manage offline data, or call the agriculture helpline."
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Group 1: Preferences
            item {
                ThulirCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(vertical = 4.dp)) {
                        SettingsNavRow(
                            icon = Icons.Rounded.Translate,
                            title = if (lang == "ta") "மொழி" else "Language",
                            subtitle = if (settings.language == "ta") "தமிழ் · English" else "English · தமிழ்",
                            onClick = onToggleLanguage,
                            testTag = "settings_language_row"
                        )
                        HorizontalDivider(color = colors.cardBorder, modifier = Modifier.padding(horizontal = 16.dp))
                        SettingsToggleRow(
                            icon = Icons.Rounded.NotificationsNone,
                            title = if (lang == "ta") "அறிவிப்புகள்" else "Notifications",
                            subtitle = null,
                            checked = settings.notificationsEnabled,
                            onCheckedChange = onToggleNotifications,
                            testTag = "settings_notifications_toggle"
                        )
                        HorizontalDivider(color = colors.cardBorder, modifier = Modifier.padding(horizontal = 16.dp))
                        SettingsToggleRow(
                            icon = Icons.Rounded.DarkMode,
                            title = if (lang == "ta") "இருண்ட பயன்முறை" else "Dark mode",
                            subtitle = null,
                            checked = settings.darkMode,
                            onCheckedChange = onToggleDarkMode,
                            testTag = "settings_dark_mode_toggle"
                        )
                        HorizontalDivider(color = colors.cardBorder, modifier = Modifier.padding(horizontal = 16.dp))
                        SettingsNavRow(
                            icon = Icons.Rounded.CloudDone,
                            title = if (lang == "ta") "ஆஃப்லைன் தரவு" else "Offline data",
                            subtitle = "Synced ${settings.lastSyncLabel.lowercase()}",
                            onClick = onOpenOfflineData,
                            testTag = "settings_offline_data_row"
                        )
                    }
                }
            }

            // Group 2: Privacy, Help, Helpline, Report
            item {
                ThulirCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(vertical = 4.dp)) {
                        SettingsNavRow(
                            icon = Icons.Rounded.Shield,
                            title = "Privacy",
                            subtitle = null,
                            onClick = { showPrivacyDialog = true },
                            testTag = "settings_privacy_row"
                        )
                        HorizontalDivider(color = colors.cardBorder, modifier = Modifier.padding(horizontal = 16.dp))
                        SettingsNavRow(
                            icon = Icons.AutoMirrored.Rounded.MenuBook,
                            title = "Help & tutorials",
                            subtitle = null,
                            onClick = { showHelpDialog = true },
                            testTag = "settings_help_row"
                        )
                        HorizontalDivider(color = colors.cardBorder, modifier = Modifier.padding(horizontal = 16.dp))
                        SettingsNavRow(
                            icon = Icons.Rounded.Call,
                            title = "Agriculture helpline",
                            subtitle = "Kisan Call Centre · 1800-180-1551",
                            onClick = {
                                context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:18001801551")))
                            },
                            testTag = "settings_helpline_row"
                        )
                        HorizontalDivider(color = colors.cardBorder, modifier = Modifier.padding(horizontal = 16.dp))
                        SettingsNavRow(
                            icon = Icons.Rounded.Flag,
                            title = "Report a problem",
                            subtitle = null,
                            onClick = { showReportDialog = true },
                            testTag = "settings_report_row"
                        )
                    }
                }
            }

            if (isAdminUser) {
                item {
                    ThulirCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                        SettingsNavRow(
                            icon = Icons.Rounded.AdminPanelSettings,
                            title = "Admin dashboard",
                            subtitle = "Verify sellers, shops & reports",
                            onClick = onOpenAdmin,
                            testTag = "settings_admin_row"
                        )
                    }
                }
            }

            // Group 3: Red Log out row (only red action on screen)
            item {
                ThulirCard(
                    onClick = { showLogoutSheet = true },
                    cornerRadius = 20.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_logout_row")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 56.dp)
                            .padding(horizontal = 18.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.AutoMirrored.Rounded.Logout,
                            contentDescription = "Log out",
                            tint = colors.error,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(14.dp))
                        Text(
                            text = if (lang == "ta") "வெளியேறு" else "Log out",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = colors.error
                        )
                    }
                }
            }
        }
    }

    // 33 — Log out confirmation ModalBottomSheet
    if (showLogoutSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showLogoutSheet = false },
            sheetState = sheetState,
            containerColor = colors.card,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(colors.selectedCard),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, tint = colors.forest, modifier = Modifier.size(22.dp))
                }
                Text(
                    text = if (lang == "ta") "வெளியேறவா?" else "Log out?",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = colors.textPrimary
                )
                Text(
                    text = "You'll need to sign in again with your Google account. Your synced farm records will still be there.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )
                Spacer(Modifier.height(4.dp))
                ThulirDestructivePillButton(
                    text = if (lang == "ta") "வெளியேறு" else "Log out",
                    icon = Icons.AutoMirrored.Rounded.Logout,
                    onClick = {
                        showLogoutSheet = false
                        onConfirmLogout()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "confirm_logout_button"
                )
                ThulirOutlinedPillButton(
                    text = if (lang == "ta") "தொடர்ந்து இருக்கவும்" else "Stay signed in",
                    icon = Icons.AutoMirrored.Rounded.ArrowBack,
                    onClick = { showLogoutSheet = false },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "stay_signed_in_button"
                )
                Spacer(Modifier.height(18.dp))
            }
        }
    }

    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            title = { Text("Privacy & farm data safety") },
            text = {
                Text("Your phone number stays private until you explicitly choose to call or share it. Drafts, farm expenses, and scheme checklists are stored securely under your private account.")
            },
            confirmButton = {
                TextButton(onClick = { showPrivacyDialog = false }) { Text("Got it", color = colors.forest) }
            }
        )
    }

    if (showHelpDialog) {
        AlertDialog(
            onDismissRequest = { showHelpDialog = false },
            title = { Text("Quick guide to Thulir") },
            text = {
                Text("• Tap Listen on any screen for Tamil or English voice readout.\n• Use the Lime Speak button on Home to ask about paddy prices, rain, or schemes.\n• Save schemes & drafts so they work smoothly even in weak field networks.")
            },
            confirmButton = {
                TextButton(onClick = { showHelpDialog = false }) { Text("Close", color = colors.forest) }
            }
        )
    }

    if (showReportDialog) {
        AlertDialog(
            onDismissRequest = { showReportDialog = false },
            title = { Text("Report a problem") },
            text = {
                OutlinedTextField(
                    value = reportText,
                    onValueChange = { reportText = it },
                    label = { Text("Describe the issue") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (reportText.isNotBlank()) {
                            onReportProblem(reportText.trim())
                            reportText = ""
                            showReportDialog = false
                        }
                    }
                ) {
                    Text("Send report", color = colors.forest, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showReportDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun SettingsNavRow(
    icon: ImageVector,
    title: String,
    subtitle: String?,
    onClick: () -> Unit,
    testTag: String
) {
    val colors = LocalThulirColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .defaultMinSize(minHeight = 56.dp)
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(colors.selectedCard),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = colors.forest, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold), color = colors.textPrimary)
            if (!subtitle.isNullOrBlank()) {
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
            }
        }
        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = colors.textSecondary)
    }
}

@Composable
private fun SettingsToggleRow(
    icon: ImageVector,
    title: String,
    subtitle: String?,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    val colors = LocalThulirColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 58.dp)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(colors.selectedCard),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = colors.forest, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold), color = colors.textPrimary)
            if (!subtitle.isNullOrBlank()) {
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = CanvasWhite,
                checkedTrackColor = colors.forest
            ),
            modifier = Modifier.testTag(testTag)
        )
    }
}

// -----------------------------------------------------------------------------
// 32b — Offline Data Management
// -----------------------------------------------------------------------------
@Composable
fun OfflineDataScreen(
    settings: LocalAppSettings,
    isOfflineMode: Boolean,
    draftsCount: Int,
    onBack: () -> Unit,
    onUpdateOfflineFlags: (schemes: Boolean, guides: Boolean, drafts: Boolean, wifiOnly: Boolean) -> Unit,
    onToggleOfflinePreview: () -> Unit,
    onSyncNow: () -> Unit
) {
    BackHandler(onBack = onBack)
    val colors = LocalThulirColors.current
    val totalMb = (if (settings.offlineSchemes) 2 else 0) +
        (if (settings.offlineGuides) 18 else 0) +
        (if (settings.offlineDrafts) 4 else 0)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.warmSurface)
    ) {
        ThulirTopBar(
            title = "Offline data",
            onBack = onBack,
            listenText = "Saved on this device: $totalMb megabytes. Last sync ${settings.lastSyncLabel}. Saved schemes, crop guides, and listing drafts stay ready offline."
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Dark-green photographic storage hero card
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(126.dp)
                        .clip(RoundedCornerShape(24.dp))
                ) {
                    PhotoAsset(
                        imageKey = "farm_banner",
                        contentDescription = "Offline storage",
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        ForestGreenDeep.copy(alpha = 0.94f),
                                        ForestGreenDeep.copy(alpha = 0.78f),
                                        ForestGreenDeep.copy(alpha = 0.36f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "SAVED ON THIS DEVICE",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp),
                            color = LimeAccent
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "$totalMb MB",
                            style = MaterialTheme.typography.headlineLarge.copy(fontSize = 32.sp, fontWeight = FontWeight.Bold),
                            color = CanvasWhite
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "Last sync · ${settings.lastSyncLabel}",
                            style = MaterialTheme.typography.bodySmall,
                            color = CanvasWhite.copy(alpha = 0.86f)
                        )
                    }
                }
            }

            item {
                Text(
                    text = "Available offline",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = colors.textPrimary
                )
            }

            item {
                ThulirCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(vertical = 4.dp)) {
                        SettingsToggleRow(
                            icon = Icons.Rounded.BookmarkBorder,
                            title = "Saved schemes",
                            subtitle = "8 schemes · 2 MB",
                            checked = settings.offlineSchemes,
                            onCheckedChange = {
                                onUpdateOfflineFlags(it, settings.offlineGuides, settings.offlineDrafts, settings.wifiOnlySync)
                            },
                            testTag = "offline_schemes_toggle"
                        )
                        HorizontalDivider(color = colors.cardBorder, modifier = Modifier.padding(horizontal = 16.dp))
                        SettingsToggleRow(
                            icon = Icons.AutoMirrored.Rounded.MenuBook,
                            title = "Crop guides",
                            subtitle = "4 guides · 18 MB",
                            checked = settings.offlineGuides,
                            onCheckedChange = {
                                onUpdateOfflineFlags(settings.offlineSchemes, it, settings.offlineDrafts, settings.wifiOnlySync)
                            },
                            testTag = "offline_guides_toggle"
                        )
                        HorizontalDivider(color = colors.cardBorder, modifier = Modifier.padding(horizontal = 16.dp))
                        SettingsToggleRow(
                            icon = Icons.Rounded.Description,
                            title = "Listing drafts",
                            subtitle = "${maxOf(draftsCount, 1)} draft · 4 MB",
                            checked = settings.offlineDrafts,
                            onCheckedChange = {
                                onUpdateOfflineFlags(settings.offlineSchemes, settings.offlineGuides, it, settings.wifiOnlySync)
                            },
                            testTag = "offline_drafts_toggle"
                        )
                    }
                }
            }

            item {
                ThulirCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(vertical = 4.dp)) {
                        SettingsToggleRow(
                            icon = Icons.Rounded.Wifi,
                            title = "Sync on Wi-Fi only",
                            subtitle = "Reduce mobile data use.",
                            checked = settings.wifiOnlySync,
                            onCheckedChange = {
                                onUpdateOfflineFlags(settings.offlineSchemes, settings.offlineGuides, settings.offlineDrafts, it)
                            },
                            testTag = "offline_wifi_toggle"
                        )
                        HorizontalDivider(color = colors.cardBorder, modifier = Modifier.padding(horizontal = 16.dp))
                        SettingsToggleRow(
                            icon = Icons.Rounded.CloudOff,
                            title = "Offline cache preview",
                            subtitle = "View cached Weather, Saved items & draft recovery.",
                            checked = isOfflineMode,
                            onCheckedChange = { onToggleOfflinePreview() },
                            testTag = "offline_preview_toggle"
                        )
                    }
                }
            }

            item {
                Text(
                    text = "Drafts stay private until you publish them.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary
                )
            }

            item {
                ThulirPrimaryPillButton(
                    text = "Sync now",
                    icon = Icons.Rounded.Sync,
                    onClick = onSyncNow,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "offline_sync_now_button"
                )
            }
        }
    }
}

// -----------------------------------------------------------------------------
// A — Admin Dashboard
// -----------------------------------------------------------------------------
@Composable
fun AdminDashboardScreen(
    queue: List<AdminQueueItem>,
    reports: List<AdminReportItem>,
    onBack: () -> Unit,
    onApproveItem: (String) -> Unit,
    onResolveReport: (String) -> Unit,
    onOpenSchemes: () -> Unit
) {
    BackHandler(onBack = onBack)
    val colors = LocalThulirColors.current
    var reviewingItem by remember { mutableStateOf<AdminQueueItem?>(null) }
    var showReportsDialog by remember { mutableStateOf(false) }
    var showHistoryDialog by remember { mutableStateOf(false) }

    val pendingSellers = queue.count { it.type == "SELLER" && it.status == "PENDING" } + 11
    val pendingShops = queue.count { it.type == "SHOP" && it.status == "PENDING" } + 3
    val openReportsCount = reports.count { it.status == "OPEN" }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.warmSurface)
    ) {
        // Branded Admin Top Bar matching Sheet 08 (A)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ThulirSproutMark(size = 34.dp, cornerRadius = 10.dp)
            Spacer(Modifier.width(10.dp))
            Text(
                text = "Thulir",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = colors.textPrimary,
                modifier = Modifier.weight(1f)
            )
            Surface(
                shape = CircleShape,
                color = colors.selectedCard,
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(onClick = onBack)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Verified, contentDescription = null, tint = colors.forest, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(5.dp))
                    Text("Admin · Exit", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = colors.forest)
                }
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text(
                    text = "Review queue",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = colors.textPrimary
                )
            }

            // Stat cards: SELLERS 12 | SHOPS 05
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ThulirCard(cornerRadius = 22.dp, modifier = Modifier.weight(1f)) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("SELLERS", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = colors.textSecondary)
                            Spacer(Modifier.height(4.dp))
                            Text(pendingSellers.toString().padStart(2, '0'), style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold), color = colors.textPrimary)
                            Spacer(Modifier.height(6.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = colors.forest, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Verify sellers", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold), color = colors.forest)
                            }
                        }
                    }
                    ThulirCard(cornerRadius = 22.dp, modifier = Modifier.weight(1f)) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("SHOPS", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = colors.textSecondary)
                            Spacer(Modifier.height(4.dp))
                            Text(pendingShops.toString().padStart(2, '0'), style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold), color = colors.textPrimary)
                            Spacer(Modifier.height(6.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Storefront, contentDescription = null, tint = colors.forest, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Verify shops", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold), color = colors.forest)
                            }
                        }
                    }
                }
            }

            // Pending verification list
            item {
                Text(
                    text = "Pending verification",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = colors.textPrimary
                )
            }

            items(queue, key = { it.id }) { item ->
                ThulirCard(cornerRadius = 20.dp, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PhotoAsset(
                            imageKey = item.avatarKey,
                            contentDescription = item.name,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.name, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = colors.textPrimary)
                            Text(
                                text = "${if (item.type == "SELLER") "Seller" else "Shop"} · ${item.location}",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary
                            )
                        }
                        if (item.status == "APPROVED") {
                            Surface(shape = CircleShape, color = colors.selectedCard) {
                                Text(
                                    text = "Verified",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = colors.forest,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        } else {
                            TextButton(
                                onClick = { reviewingItem = item },
                                modifier = Modifier.testTag("admin_review_${item.id}")
                            ) {
                                Text("Review", color = colors.forest, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Content management
            item {
                Text(
                    text = "Content management",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = colors.textPrimary
                )
            }

            item {
                ThulirCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(vertical = 4.dp)) {
                        SettingsNavRow(
                            icon = Icons.Rounded.AccountBalance,
                            title = "Update schemes",
                            subtitle = "3 deadlines to review",
                            onClick = onOpenSchemes,
                            testTag = "admin_update_schemes"
                        )
                        HorizontalDivider(color = colors.cardBorder, modifier = Modifier.padding(horizontal = 16.dp))
                        SettingsNavRow(
                            icon = Icons.Rounded.Flag,
                            title = "Moderate reports",
                            subtitle = "$openReportsCount open reports",
                            onClick = { showReportsDialog = true },
                            testTag = "admin_moderate_reports"
                        )
                        HorizontalDivider(color = colors.cardBorder, modifier = Modifier.padding(horizontal = 16.dp))
                        SettingsNavRow(
                            icon = Icons.Rounded.History,
                            title = "Review history",
                            subtitle = "Last action · 8:15 am",
                            onClick = { showHistoryDialog = true },
                            testTag = "admin_review_history"
                        )
                    }
                }
            }
        }
    }

    reviewingItem?.let { item ->
        AlertDialog(
            onDismissRequest = { reviewingItem = null },
            title = { Text("Verify ${item.name}") },
            text = {
                Text("${if (item.type == "SELLER") "Seller" else "Agro shop"} in ${item.location}. Approve verification badge so farmers see trusted status across Thulir?")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onApproveItem(item.id)
                        reviewingItem = null
                    }
                ) {
                    Text("Approve badge", color = colors.forest, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { reviewingItem = null }) { Text("Cancel") }
            }
        )
    }

    if (showReportsDialog) {
        AlertDialog(
            onDismissRequest = { showReportsDialog = false },
            title = { Text("Moderation reports") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    reports.forEach { rep ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(rep.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                Text(rep.reason, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
                            }
                            if (rep.status == "OPEN") {
                                TextButton(onClick = { onResolveReport(rep.id) }) {
                                    Text("Resolve", color = colors.forest, fontWeight = FontWeight.Bold)
                                }
                            } else {
                                Text("Resolved", style = MaterialTheme.typography.labelSmall, color = colors.forest)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showReportsDialog = false }) { Text("Done", color = colors.forest) }
            }
        )
    }

    if (showHistoryDialog) {
        AlertDialog(
            onDismissRequest = { showHistoryDialog = false },
            title = { Text("Recent admin actions") },
            text = {
                Text("• 8:15 am — Verified Paddy seed support deadline\n• Yesterday — Approved Cauvery Agro price list\n• Yesterday — Dismissed duplicate listing flag")
            },
            confirmButton = {
                TextButton(onClick = { showHistoryDialog = false }) { Text("Close", color = colors.forest) }
            }
        )
    }
}

// -----------------------------------------------------------------------------
// S6 — Voice Assistant (Bilingual Tamil & English Gemini AI + SpeechRecognizer + TTS)
// -----------------------------------------------------------------------------
@Composable
fun VoiceAssistantScreen(
    transcript: String,
    aiState: VoiceAiState,
    onTranscriptChange: (String) -> Unit,
    onListeningChange: (Boolean) -> Unit,
    onAskGemini: (query: String, language: String) -> Unit,
    onStopTts: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler {
        onStopTts()
        onBack()
    }
    val colors = LocalThulirColors.current
    val appLang = LocalLanguage.current
    val speak = LocalTtsSpeaker.current
    val context = LocalContext.current

    var voiceLang by remember { mutableStateOf(if (appLang == "ta") "ta" else "ta") } // Defaults to Tamil matching S6, switchable to English
    var isEditingText by remember { mutableStateOf(false) }
    var micError by remember { mutableStateOf<String?>(null) }

    val speechRecognizer = remember {
        if (SpeechRecognizer.isRecognitionAvailable(context)) {
            SpeechRecognizer.createSpeechRecognizer(context)
        } else null
    }

    DisposableEffect(Unit) {
        onDispose {
            speechRecognizer?.destroy()
            onStopTts()
        }
    }

    fun startSpeechCapture() {
        micError = null
        val recognizer = speechRecognizer
        if (recognizer == null) {
            micError = "Voice mic unavailable on this device — edit or tap a quick question below."
            isEditingText = true
            return
        }
        recognizer.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                onListeningChange(true)
            }
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {
                onListeningChange(false)
            }
            override fun onError(error: Int) {
                onListeningChange(false)
                micError = if (voiceLang == "ta") {
                    "குரல் தெளிவாகக் கேட்கவில்லை — மீண்டும் பேசவும் அல்லது தட்டச்சு செய்யவும்."
                } else {
                    "Didn't catch that — tap the mic again or edit text below."
                }
            }
            override fun onResults(results: Bundle?) {
                onListeningChange(false)
                val heard = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
                if (!heard.isNullOrBlank()) {
                    onTranscriptChange(heard)
                    onAskGemini(heard, voiceLang)
                }
            }
            override fun onPartialResults(partialResults: Bundle?) {
                val partial = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
                if (!partial.isNullOrBlank()) {
                    onTranscriptChange(partial)
                }
            }
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, if (voiceLang == "ta") "ta-IN" else "en-IN")
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
        }
        try {
            recognizer.startListening(intent)
        } catch (_: Exception) {
            onListeningChange(false)
            micError = "Unable to start microphone. You can edit the question directly."
            isEditingText = true
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startSpeechCapture()
        } else {
            micError = "Microphone permission is needed for voice input. You can still type or tap a sample question."
            isEditingText = true
        }
    }

    fun triggerMic() {
        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            startSpeechCapture()
        } else {
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    // Pulsing animation for concentric Lime rings
    val infiniteTransition = rememberInfiniteTransition(label = "voice_pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )
    val isListening = aiState is VoiceAiState.Listening

    val samplePrompts = if (voiceLang == "ta") {
        listOf(
            "இன்றைய நெல் விலை என்ன?" to "What is today's paddy price?",
            "இன்று மழை பெய்யுமா?" to "Will it rain today?",
            "நெல் விதை மானியம் எப்போது முடியும்?" to "When does paddy seed subsidy close?"
        )
    } else {
        listOf(
            "What is today's paddy price in Thanjavur?" to "Mandi rate",
            "Will it rain this afternoon in Kandiyur?" to "Weather advice",
            "Which schemes match my 2-acre paddy farm?" to "Scheme check"
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.warmSurface)
    ) {
        ThulirTopBar(
            title = if (voiceLang == "ta") "Voice assistant" else "Voice assistant",
            onBack = {
                onStopTts()
                onBack()
            },
            trailing = {
                Surface(
                    shape = CircleShape,
                    color = colors.selectedCard,
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable {
                            voiceLang = if (voiceLang == "ta") "en" else "ta"
                            onTranscriptChange(
                                if (voiceLang == "ta") "இன்றைய நெல் விலை என்ன?" else "What is today's paddy price in Thanjavur?"
                            )
                        }
                        .testTag("voice_lang_toggle")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Translate, contentDescription = null, tint = colors.forest, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = if (voiceLang == "ta") "தமிழ்" else "English",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = colors.forest
                        )
                    }
                }
            }
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Headline status matching S6
            item {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = when {
                            isListening && voiceLang == "ta" -> "கேட்கிறேன்..."
                            isListening -> "Listening..."
                            aiState is VoiceAiState.Loading -> if (voiceLang == "ta") "பதில் தேடுகிறேன்..." else "Thinking..."
                            voiceLang == "ta" -> "கேளுங்கள்..."
                            else -> "Ask Thulir"
                        },
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                        color = colors.textPrimary
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = if (voiceLang == "ta") "Listening in Tamil" else "Listening in English",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary
                    )
                }
            }

            // Concentric pulsing Lime mic orb
            item {
                Box(
                    modifier = Modifier
                        .size(164.dp)
                        .clickable { triggerMic() }
                        .testTag("voice_mic_orb"),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(156.dp)
                            .scale(if (isListening) pulseScale * 1.06f else pulseScale)
                            .clip(CircleShape)
                            .background(LimeAccent.copy(alpha = 0.16f))
                    )
                    Box(
                        modifier = Modifier
                            .size(122.dp)
                            .scale(if (isListening) pulseScale else 1f)
                            .clip(CircleShape)
                            .background(LimeAccent.copy(alpha = 0.34f))
                    )
                    Box(
                        modifier = Modifier
                            .size(86.dp)
                            .clip(CircleShape)
                            .background(LimeAccent),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Mic,
                            contentDescription = "Speak question",
                            tint = TextCharcoal,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                }
            }

            // Quick tappable Tamil/English prompts
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    samplePrompts.forEach { (queryText, _) ->
                        ThulirBadgeChip(
                            text = queryText,
                            selected = transcript == queryText,
                            onClick = {
                                onTranscriptChange(queryText)
                                isEditingText = false
                            }
                        )
                    }
                }
            }

            // YOU SAID card matching S6
            item {
                ThulirCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "YOU SAID",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.6.sp),
                            color = colors.textSecondary
                        )
                        Spacer(Modifier.height(8.dp))
                        if (isEditingText) {
                            OutlinedTextField(
                                value = transcript,
                                onValueChange = onTranscriptChange,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("voice_edit_input"),
                                shape = RoundedCornerShape(16.dp),
                                singleLine = false,
                                maxLines = 3
                            )
                        } else {
                            Text(
                                text = transcript,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = colors.textPrimary
                            )
                            if (transcript == "இன்றைய நெல் விலை என்ன?") {
                                Spacer(Modifier.height(3.dp))
                                Text(
                                    text = "What is today's paddy price?",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textSecondary
                                )
                            }
                        }

                        if (!micError.isNullOrBlank()) {
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = micError!!,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.harvestText
                            )
                        }

                        Spacer(Modifier.height(12.dp))
                        HorizontalDivider(color = colors.cardBorder)
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable { isEditingText = !isEditingText }
                                    .padding(horizontal = 6.dp, vertical = 4.dp)
                                    .testTag("voice_edit_toggle"),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.Edit, contentDescription = null, tint = colors.textPrimary, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(5.dp))
                                Text(if (isEditingText) "Done editing" else "Edit text", style = MaterialTheme.typography.labelMedium, color = colors.textPrimary)
                            }
                            Row(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable { triggerMic() }
                                    .padding(horizontal = 6.dp, vertical = 4.dp)
                                    .testTag("voice_speak_again"),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = null, tint = colors.forest, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(5.dp))
                                Text("Speak again", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = colors.forest)
                            }
                        }
                    }
                }
            }

            // Live Gemini AI Streaming / Success / Error Response Card
            when (aiState) {
                is VoiceAiState.Loading -> {
                    item {
                        ThulirCard(selected = true, cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.padding(18.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(
                                    color = colors.forest,
                                    strokeWidth = 2.5.dp,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(Modifier.width(12.dp))
                                Text(
                                    text = if (voiceLang == "ta") "துளிர் உதவியாளர் பதிலளிக்கிறார்..." else "Thulir AI is preparing your answer...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.textPrimary
                                )
                            }
                        }
                    }
                }
                is VoiceAiState.Streaming, is VoiceAiState.Success -> {
                    val answer = if (aiState is VoiceAiState.Streaming) aiState.answer else (aiState as VoiceAiState.Success).answer
                    val done = aiState is VoiceAiState.Success
                    item {
                        ThulirCard(selected = true, cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (voiceLang == "ta") "துளிர் பதில்" else "THULIR ANSWER",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = colors.forest
                                    )
                                    if (done) {
                                        Row(
                                            modifier = Modifier
                                                .clip(CircleShape)
                                                .clickable { speak(answer) }
                                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                                .testTag("voice_replay_tts"),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "Read aloud", tint = colors.forest, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Listen", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = colors.forest)
                                        }
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = answer,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = colors.textPrimary
                                )
                            }
                        }
                    }
                }
                is VoiceAiState.Error -> {
                    item {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = colors.errorSoft,
                            border = BorderStroke(1.dp, colors.error.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text("Could not reach assistant", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = colors.error)
                                Spacer(Modifier.height(4.dp))
                                Text(aiState.message, style = MaterialTheme.typography.bodySmall, color = colors.textPrimary)
                            }
                        }
                    }
                }
                else -> {}
            }

            // Primary Forest Green Search / Ask CTA + Cancel button
            item {
                Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Check the question before searching.",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textSecondary,
                        textAlign = TextAlign.Start,
                        modifier = Modifier.fillMaxWidth()
                    )
                    ThulirPrimaryPillButton(
                        text = if (voiceLang == "ta") "விலை தேடு / கேள்" else "Ask Thulir",
                        icon = Icons.Rounded.Search,
                        enabled = transcript.isNotBlank() && aiState !is VoiceAiState.Loading,
                        onClick = {
                            isEditingText = false
                            onAskGemini(transcript.trim(), voiceLang)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "voice_submit_button"
                    )
                    ThulirOutlinedPillButton(
                        text = "Cancel",
                        icon = Icons.Rounded.Close,
                        onClick = {
                            onStopTts()
                            onBack()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "voice_cancel_button"
                    )
                }
            }
        }
    }
}
