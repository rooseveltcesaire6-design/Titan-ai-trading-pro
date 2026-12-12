package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.SignalHistoryEntity
import com.example.data.local.TerminalSettings
import com.example.domain.model.AccountMode
import com.example.domain.model.SignalDirection
import com.example.domain.model.SignalOutcome
import com.example.i18n.AppLanguage
import com.example.i18n.LocalizedStrings
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.SignalCallGreen
import com.example.ui.theme.SignalPutRed
import com.example.ui.theme.SignalWaitYellow
import com.example.ui.theme.SubtleBorderBlue
import com.example.ui.theme.TerminalSurface
import com.example.ui.theme.TerminalSurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.PerformanceStats
import com.example.ui.viewmodel.TerminalUiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Page 6: Signal History & Trading Journal
@Composable
fun SignalHistoryScreen(
    history: List<SignalHistoryEntity>,
    nowMs: Long,
    strings: LocalizedStrings,
    onVerifyOutcome: (SignalHistoryEntity) -> Unit,
    onSaveJournalNote: (Long, String) -> Unit,
    onDelete: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val fmt = remember { SimpleDateFormat("MM/dd HH:mm:ss", Locale.getDefault()) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(strings.historyTitle, style = MaterialTheme.typography.titleLarge, color = NeonCyan)

        if (history.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(14.dp))
                    .background(TerminalSurface)
                    .border(1.dp, SubtleBorderBlue, RoundedCornerShape(14.dp))
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No signals recorded yet. Tap '${strings.logSignal}' on the AI Signal Panel to log and verify trades against real market outcomes.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(history, key = { it.id }) { item ->
                    var noteText by remember(item.id, item.journalNote) { mutableStateOf(item.journalNote) }
                    val dirColor = when (item.directionEnum()) {
                        SignalDirection.CALL -> SignalCallGreen
                        SignalDirection.PUT -> SignalPutRed
                        SignalDirection.WAIT -> SignalWaitYellow
                    }
                    val outcomeColor = when (item.outcomeEnum()) {
                        SignalOutcome.WIN -> SignalCallGreen
                        SignalOutcome.LOSS -> SignalPutRed
                        SignalOutcome.PENDING -> NeonCyan
                        SignalOutcome.UNVERIFIED -> SignalWaitYellow
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(TerminalSurface)
                            .border(1.dp, SubtleBorderBlue, RoundedCornerShape(14.dp))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("${item.flags} ${item.marketName}", style = MaterialTheme.typography.titleSmall, color = TextPrimary, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.width(8.dp))
                                Text("${item.direction} (${item.confidence}%)", style = MaterialTheme.typography.labelMedium, color = dirColor)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(outcomeColor.copy(alpha = 0.16f))
                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                ) {
                                    Text(item.outcome, style = MaterialTheme.typography.labelSmall, color = outcomeColor)
                                }
                                IconButton(onClick = { onDelete(item.id) }, modifier = Modifier.size(34.dp)) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = TextMuted, modifier = Modifier.size(16.dp))
                                }
                            }
                        }

                        Text(
                            text = "Duration: ${item.durationMinutes}m • Entry: ${item.entryPrice} • Exit: ${item.exitPrice?.toString() ?: "—"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        Text(
                            text = "Gen: ${fmt.format(Date(item.generatedAtMs))} • Exp: ${fmt.format(Date(item.expiresAtMs))}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )

                        if (item.outcomeEnum() == SignalOutcome.PENDING && nowMs >= item.expiresAtMs) {
                            Button(
                                onClick = { onVerifyOutcome(item) },
                                colors = ButtonDefaults.buttonColors(containerColor = NeonCyan.copy(alpha = 0.2f), contentColor = NeonCyan),
                                modifier = Modifier.height(38.dp)
                            ) {
                                Icon(Icons.Default.Verified, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(strings.verifyExpired, style = MaterialTheme.typography.labelSmall)
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = noteText,
                                onValueChange = { noteText = it },
                                label = { Text(strings.tradingJournal, style = MaterialTheme.typography.labelSmall) },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = NeonCyan,
                                    unfocusedBorderColor = SubtleBorderBlue,
                                    focusedTextColor = TextPrimary,
                                    unfocusedTextColor = TextPrimary
                                ),
                                modifier = Modifier.weight(1f)
                            )
                            Button(
                                onClick = { onSaveJournalNote(item.id, noteText) },
                                colors = ButtonDefaults.buttonColors(containerColor = TerminalSurfaceElevated, contentColor = NeonCyan),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Text(strings.saveNote, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        }
    }
}

// Page 7: Performance Statistics
@Composable
fun PerformanceScreen(
    stats: PerformanceStats,
    strings: LocalizedStrings,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(strings.performanceTitle, style = MaterialTheme.typography.titleLarge, color = NeonCyan)

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PerfKpiCard(
                title = strings.accuracyRate,
                value = stats.accuracyPercent?.let { "%.1f%%".format(it) } ?: "N/A",
                color = NeonCyan,
                modifier = Modifier.weight(1f)
            )
            PerfKpiCard(
                title = strings.winsLabel,
                value = "${stats.verifiedWins}",
                color = SignalCallGreen,
                modifier = Modifier.weight(1f)
            )
            PerfKpiCard(
                title = strings.lossesLabel,
                value = "${stats.verifiedLosses}",
                color = SignalPutRed,
                modifier = Modifier.weight(1f)
            )
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PerfKpiCard(strings.dailyPerf, stats.dailyAccuracy?.let { "%.1f%%".format(it) } ?: "—", TextPrimary, Modifier.weight(1f))
            PerfKpiCard(strings.weeklyPerf, stats.weeklyAccuracy?.let { "%.1f%%".format(it) } ?: "—", TextPrimary, Modifier.weight(1f))
            PerfKpiCard(strings.monthlyPerf, stats.monthlyAccuracy?.let { "%.1f%%".format(it) } ?: "—", TextPrimary, Modifier.weight(1f))
        }

        // Visual Accuracy Distribution Bar
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(TerminalSurface)
                .border(1.dp, SubtleBorderBlue, RoundedCornerShape(14.dp))
                .padding(14.dp)
        ) {
            Text("VERIFIED WIN / LOSS / PENDING BREAKDOWN", style = MaterialTheme.typography.labelMedium, color = NeonCyan)
            Spacer(Modifier.height(10.dp))
            Canvas(modifier = Modifier.fillMaxWidth().height(28.dp).clip(RoundedCornerShape(8.dp))) {
                val total = (stats.verifiedWins + stats.verifiedLosses + stats.pendingCount).coerceAtLeast(1)
                val winW = size.width * (stats.verifiedWins.toFloat() / total)
                val lossW = size.width * (stats.verifiedLosses.toFloat() / total)
                val pendW = size.width - winW - lossW
                drawRect(SignalCallGreen, Offset(0f, 0f), Size(winW, size.height))
                drawRect(SignalPutRed, Offset(winW, 0f), Size(lossW, size.height))
                drawRect(SignalWaitYellow.copy(alpha = 0.5f), Offset(winW + lossW, 0f), Size(pendW, size.height))
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Total Logged: ${stats.totalLogged} • Pending Verification: ${stats.pendingCount}",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }

        stats.bestSignalOfDay?.let { best ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(TerminalSurfaceElevated)
                    .border(1.dp, SignalCallGreen.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                    .padding(14.dp)
            ) {
                Text(strings.bestSignalOfDay.uppercase(), style = MaterialTheme.typography.labelSmall, color = SignalCallGreen)
                Spacer(Modifier.height(4.dp))
                Text("${best.flags} ${best.marketName} • ${best.direction} (${best.confidence}%)", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Text("Entry: ${best.entryPrice} • Duration: ${best.durationMinutes}m • Outcome: ${best.outcome}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
        }
    }
}

@Composable
private fun PerfKpiCard(title: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(TerminalSurface)
            .border(1.dp, SubtleBorderBlue, RoundedCornerShape(12.dp))
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, style = MaterialTheme.typography.headlineMedium, color = color, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(2.dp))
        Text(title, style = MaterialTheme.typography.labelSmall, color = TextSecondary, maxLines = 1)
    }
}

// Page 8: Account Connection (Demo / Real Pocket Option Account Section)
@Composable
fun AccountConnectionScreen(
    settings: TerminalSettings,
    state: TerminalUiState,
    strings: LocalizedStrings,
    onSelectAccountMode: (AccountMode) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("POCKET OPTION ACCOUNT", style = MaterialTheme.typography.titleLarge, color = NeonCyan)

        // Connection Status Card (Never claims false connection)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(TerminalSurface)
                .border(1.5.dp, SignalWaitYellow.copy(alpha = 0.7f), RoundedCornerShape(14.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Security, contentDescription = null, tint = SignalWaitYellow)
                Spacer(Modifier.width(8.dp))
                Text("${strings.labelStatus}: ${strings.accountUnconnected}", style = MaterialTheme.typography.titleSmall, color = SignalWaitYellow)
            }
            Text(strings.accountAuthorizedNotice, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            Text(
                text = "Selected Mode Preference: ${if (settings.accountMode == AccountMode.DEMO) strings.accountDemo else strings.accountReal}",
                style = MaterialTheme.typography.labelMedium,
                color = NeonCyan
            )
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            AccountModeCard(
                title = strings.accountDemo,
                subtitle = "Practice & signal validation mode",
                selected = settings.accountMode == AccountMode.DEMO,
                accent = NeonCyan,
                onClick = { onSelectAccountMode(AccountMode.DEMO) },
                modifier = Modifier.weight(1f).testTag("select_demo_account")
            )
            AccountModeCard(
                title = strings.accountReal,
                subtitle = "Authorized live broker bridge",
                selected = settings.accountMode == AccountMode.REAL,
                accent = SignalCallGreen,
                onClick = { onSelectAccountMode(AccountMode.REAL) },
                modifier = Modifier.weight(1f).testTag("select_real_account")
            )
        }
    }
}

@Composable
private fun AccountModeCard(
    title: String,
    subtitle: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) accent.copy(alpha = 0.14f) else TerminalSurface)
            .border(if (selected) 1.5.dp else 1.dp, if (selected) accent else SubtleBorderBlue, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.AccountBalanceWallet, contentDescription = null, tint = accent)
            if (selected) Icon(Icons.Default.CheckCircle, contentDescription = "Selected", tint = accent)
        }
        Text(title, style = MaterialTheme.typography.titleMedium, color = TextPrimary, fontWeight = FontWeight.Bold)
        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
    }
}

// Page 9: Notifications, Economic Calendar & Market News
@Composable
fun NotificationsAndNewsScreen(
    state: TerminalUiState,
    strings: LocalizedStrings,
    onMarkAllRead: () -> Unit,
    onRefreshNews: () -> Unit,
    modifier: Modifier = Modifier
) {
    val fmt = remember { SimpleDateFormat("HH:mm:ss", Locale.getDefault()) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = NeonCyan)
                Spacer(Modifier.width(8.dp))
                Text(strings.notificationsTitle, style = MaterialTheme.typography.titleMedium, color = NeonCyan)
            }
            if (state.notifications.isNotEmpty()) {
                Text(
                    text = "Mark Read",
                    style = MaterialTheme.typography.labelSmall,
                    color = NeonCyan,
                    modifier = Modifier.clickable(onClick = onMarkAllRead)
                )
            }
        }

        if (state.notifications.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(TerminalSurface)
                    .border(1.dp, SubtleBorderBlue, RoundedCornerShape(12.dp))
                    .padding(14.dp)
            ) {
                Text("High-confidence signals exceeding your threshold will appear here automatically.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
        } else {
            state.notifications.take(8).forEach { alert ->
                val c = if (alert.direction == SignalDirection.CALL) SignalCallGreen else SignalPutRed
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(TerminalSurface)
                        .border(1.dp, c.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${alert.flags} ${alert.marketName} • ${alert.direction.name} (${alert.confidence}%)", style = MaterialTheme.typography.titleSmall, color = c)
                        Text(alert.message, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                    Text(fmt.format(Date(alert.timestampMs)), style = MaterialTheme.typography.labelSmall, color = TextMuted)
                }
            }
        }

        // Economic Calendar / Liquidity Sessions
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Event, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(strings.economicCalendar.uppercase(), style = MaterialTheme.typography.titleSmall, color = NeonCyan)
        }
        state.economicEvents.forEach { ev ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(TerminalSurface)
                    .border(1.dp, SubtleBorderBlue, RoundedCornerShape(10.dp))
                    .padding(10.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("${ev.flag} ${ev.title}", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                    Text(ev.impact, style = MaterialTheme.typography.labelSmall, color = if (ev.impact == "HIGH") SignalPutRed else SignalWaitYellow)
                }
                Text("${ev.timeUtc} • ${ev.currency}", style = MaterialTheme.typography.labelSmall, color = NeonCyan)
                Text(ev.note, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
        }

        // Verified Market News
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Newspaper, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(strings.marketNews.uppercase(), style = MaterialTheme.typography.titleSmall, color = NeonCyan)
            }
            Text("Refresh", style = MaterialTheme.typography.labelSmall, color = NeonCyan, modifier = Modifier.clickable(onClick = onRefreshNews))
        }

        if (state.newsError != null) {
            Text(state.newsError, style = MaterialTheme.typography.bodySmall, color = SignalWaitYellow)
        }
        state.marketNews.forEach { news ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(TerminalSurface)
                    .border(1.dp, SubtleBorderBlue, RoundedCornerShape(10.dp))
                    .padding(10.dp)
            ) {
                Text(news.title, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                Text("${news.source} • ${news.publishedAt}", style = MaterialTheme.typography.labelSmall, color = TextMuted)
            }
        }
    }
}

// Page 10: Settings (Language EN/FR/HT, Sound, TTS Voice, Vibration, Auto-Refresh, Confidence Threshold)
@Composable
fun SettingsScreen(
    settings: TerminalSettings,
    strings: LocalizedStrings,
    onSetLanguage: (AppLanguage) -> Unit,
    onSetSoundAlerts: (Boolean) -> Unit,
    onSetVoiceAlerts: (Boolean) -> Unit,
    onSetVibrationAlerts: (Boolean) -> Unit,
    onSetAutoRefresh: (Boolean) -> Unit,
    onSetConfidenceThreshold: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { _ -> }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(strings.settingsTitle, style = MaterialTheme.typography.titleLarge, color = NeonCyan)

        // Language Selector: English, French, Haitian Creole
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(TerminalSurface)
                .border(1.dp, SubtleBorderBlue, RoundedCornerShape(14.dp))
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(strings.languageLabel, style = MaterialTheme.typography.titleSmall, color = NeonCyan)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AppLanguage.entries.forEach { lang ->
                    val sel = lang == settings.language
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (sel) NeonCyan.copy(alpha = 0.2f) else ObsidianNight)
                            .border(1.dp, if (sel) NeonCyan else SubtleBorderBlue, RoundedCornerShape(10.dp))
                            .clickable { onSetLanguage(lang) }
                            .padding(vertical = 10.dp, horizontal = 6.dp)
                            .testTag("lang_btn_${lang.code}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${lang.nativeFlag} ${lang.displayName}",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (sel) NeonCyan else TextPrimary
                        )
                    }
                }
            }
        }

        // Alert Toggles
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(TerminalSurface)
                .border(1.dp, SubtleBorderBlue, RoundedCornerShape(14.dp))
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SettingToggleRow(strings.soundAlerts, settings.soundAlertsEnabled, onSetSoundAlerts)
            SettingToggleRow(strings.voiceAnnouncements, settings.voiceAnnouncementsEnabled, onSetVoiceAlerts)
            SettingToggleRow(strings.vibrationAlerts, settings.vibrationAlertsEnabled, onSetVibrationAlerts)
            SettingToggleRow(strings.autoRefresh, settings.autoRefreshEnabled, onSetAutoRefresh)

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                Button(
                    onClick = { notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                    colors = ButtonDefaults.buttonColors(containerColor = TerminalSurfaceElevated, contentColor = NeonCyan),
                    modifier = Modifier.fillMaxWidth().height(44.dp)
                ) {
                    Text("Enable Android System Notifications", style = MaterialTheme.typography.labelMedium)
                }
            }
        }

        // Confidence Threshold Slider
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(TerminalSurface)
                .border(1.dp, SubtleBorderBlue, RoundedCornerShape(14.dp))
                .padding(12.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(strings.confidenceThreshold, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                Text("${settings.confidenceThreshold}%", style = MaterialTheme.typography.titleMedium, color = NeonCyan)
            }
            Slider(
                value = settings.confidenceThreshold.toFloat(),
                onValueChange = { onSetConfidenceThreshold(it.toInt()) },
                valueRange = 60f..95f,
                colors = SliderDefaults.colors(thumbColor = NeonCyan, activeTrackColor = NeonCyan)
            )
        }
    }
}

@Composable
private fun SettingToggleRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = TextPrimary, modifier = Modifier.weight(1f))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedThumbColor = ObsidianNight, checkedTrackColor = NeonCyan)
        )
    }
}
